package com.miyabi.companions.lifecycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.miyabi.companions.Config;
import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.NeedType;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.persistence.CompanionWorldData;
import com.miyabi.companions.sim.CompanionEvent;
import com.miyabi.companions.sim.CompanionEventBus;
import com.miyabi.companions.sim.EmotionSystem;
import com.miyabi.companions.sim.NeedNotificationService;
import com.miyabi.companions.sim.NeedsSystem;
import com.miyabi.companions.sim.SimulationPilot;
import com.miyabi.companions.sim.scheduler.CompanionScheduler;
import com.miyabi.companions.sim.scheduler.CostEstimator;
import com.miyabi.companions.sim.scheduler.LodTier;
import com.miyabi.companions.sim.scheduler.PerfSnapshot;
import com.miyabi.companions.sim.scheduler.TickBudget;
import com.miyabi.companions.sim.scheduler.WorkKind;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Adaptateur serveur du pilote de simulation.
 *
 * <p>
 * Toutes les 20 ticks, il parcourt les profils revendiqués dont l'entité est réellement chargée,
 * puis applique une passe du {@link SimulationPilot}. Il ne charge aucun chunk, ne prend aucune
 * décision d'action et n'envoie aucun paquet : il ne lit que des entités déjà présentes et le
 * temps du monde.
 * </p>
 *
 * <p>
 * Les producteurs d'événements de la Phase 3 sont branchés ici : clic droit sur un compagnon
 * ({@code INTERACTED}) et dégâts réels ({@code DANGER}). Les autres événements restent des
 * injections de diagnostic.
 * </p>
 */
public final class SimulationHandler {

    public static final SimulationHandler INSTANCE = new SimulationHandler();

    /** Intervalle d'une passe, en ticks serveur. */
    public static final int PASS_INTERVAL_TICKS = 20;

    /** Rayon, en blocs, dans lequel le propriétaire est considéré comme présent. */
    private static final double OWNER_NEARBY_DISTANCE = 16.0D;

    private final NeedNotificationService notifications = new NeedNotificationService(Config.needWarningIntervalTicks);
    private final SimulationPilot pilot;

    private CompanionWorldData data;
    private int ticks;
    /** Temps du monde de la passe en cours, lu par le travail ordonnancé. */
    private long worldTick;
    /** Serveur de la passe en cours ; le résolveur de LOD en a besoin. */
    private MinecraftServer currentServer;
    /** Ordonnanceur de la 4b ; nul tant qu'aucun monde n'est chargé. */
    private CompanionScheduler scheduler;
    /** Événements drainés par la passe de besoins, à transmettre à celle des émotions. */
    private final Map<UUID, List<CompanionEvent>> pendingEmotions = new HashMap<>();
    /**
     * Entité revendiquée par profil, résolue une seule fois par tick.
     *
     * <p>
     * Le résolveur de LOD et le travail ordonnancé demandent la même entité au même tick. Sans ce
     * cache, chaque profil coûtait deux recherches pour rien. Le cache est vidé à chaque passe et
     * au déchargement du monde.
     * </p>
     */
    private final Map<UUID, EntityCompanion> entityCache = new HashMap<>();

    private SimulationHandler() {
        this.pilot = new SimulationPilot(
            new NeedsSystem(),
            new EmotionSystem(),
            new CompanionEventBus(
                (event, error) -> MiyabiCompanions.LOG
                    .error("Miyabi Companions : abonné en échec pour " + event, error)),
            new SimulationPilot.Listener() {

                @Override
                public void onIgnoredLongTime(CompanionProfile profile) {
                    notifyOwner(profile);
                }

                @Override
                public void onClockRewind(CompanionProfile profile, long now) {
                    MiyabiCompanions.LOG.warn(
                        "Miyabi Companions : horloge en recul pour " + profile.getUuid()
                            + " ; horodatages en avance resynchronisés sur "
                            + now
                            + ".");
                }

                @Override
                public void onEventOverflow(UUID profileUuid, CompanionEvent event) {
                    MiyabiCompanions.LOG.warn(
                        "Miyabi Companions : tampon plein pour " + profileUuid + " ; événement " + event + " ignoré.");
                }
            });
    }

    /** Enregistre l'adaptateur sur les deux bus Forge 1.7.10. */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(INSTANCE);
        FMLCommonHandler.instance()
            .bus()
            .register(INSTANCE);
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event == null || event.world == null || event.world.isRemote) {
            return;
        }
        if (event.world.provider == null || event.world.provider.dimensionId != 0) {
            return;
        }
        try {
            this.data = CompanionWorldData.get(event.world);
            this.ticks = 0;
            this.worldTick = 0L;
            this.notifications.clear();
            this.pilot.reset();
            this.pendingEmotions.clear();
            // Budget recréé à chaque monde : une valeur de configuration modifiée entre deux
            // parties doit s'appliquer sans redémarrer la JVM.
            this.scheduler = new CompanionScheduler(
                new TickBudget(Math.max(Config.MIN_TICK_BUDGET_MICROS, Config.tickBudgetMicros)),
                new CostEstimator(),
                System::nanoTime);
            if (!this.data.isSafeToWrite()) {
                MiyabiCompanions.LOG.error(
                    "Miyabi Companions : fichier de profils illisible ; simulation désactivée pour ne pas l'écraser.");
            }
        } catch (RuntimeException e) {
            this.data = null;
            MiyabiCompanions.LOG.error("Miyabi Companions : simulation désactivée, données du monde illisibles.", e);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event == null || event.world == null || event.world.isRemote) {
            return;
        }
        if (event.world.provider != null && event.world.provider.dimensionId == 0) {
            this.data = null;
            this.ticks = 0;
            this.worldTick = 0L;
            this.currentServer = null;
            this.scheduler = null;
            this.notifications.clear();
            this.pendingEmotions.clear();
            this.entityCache.clear();
            this.pilot.reset();
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event == null || event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!isActive()) {
            return;
        }
        this.ticks++;
        if (this.ticks % PASS_INTERVAL_TICKS != 0) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            pass(server);
        }
    }

    /** Dégâts réels : produit un événement {@code DANGER} borné. */
    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event == null || event.entityLiving == null
            || event.entityLiving.worldObj == null
            || event.entityLiving.worldObj.isRemote) {
            return;
        }
        if (!(event.entityLiving instanceof EntityCompanion)) {
            return;
        }
        EntityCompanion companion = (EntityCompanion) event.entityLiving;
        if (companion.getProfileUuid() == null) {
            return;
        }
        int intensity = Math.max(1, Math.min(CompanionEvent.MAX_INTENSITY, (int) Math.ceil(event.ammount * 10.0F)));
        publish(new CompanionEvent(companion.getProfileUuid(), CompanionEventType.DANGER, intensity));
    }

    /** Clic droit réel sur un compagnon : produit un événement {@code INTERACTED}. */
    public void publishInteracted(EntityCompanion companion) {
        if (companion == null || companion.getProfileUuid() == null) {
            return;
        }
        publish(
            new CompanionEvent(
                companion.getProfileUuid(),
                CompanionEventType.INTERACTED,
                CompanionEvent.MAX_INTENSITY));
    }

    /** Publie un événement de domaine ; il est appliqué à la prochaine passe. */
    public boolean publish(CompanionEvent event) {
        if (event == null || !isActive() || this.data.get(event.getProfileUuid()) == null) {
            return false;
        }
        this.pilot.publish(event);
        return true;
    }

    /**
     * Vrai si une entité revendiquée est actuellement chargée pour ce profil.
     *
     * <p>
     * Sert aux commandes de diagnostic : un événement publié pour un profil sans entité chargée
     * reste en attente, il ne sera pas appliqué à la passe suivante.
     * </p>
     *
     * @throws IllegalArgumentException si l'identité est nulle
     */
    public boolean isEntityLoaded(UUID profileUuid) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        MinecraftServer server = MinecraftServer.getServer();
        return server != null && findClaimedEntity(server, profileUuid) != null;
    }

    /**
     * Applique {@code ticks} ticks de simulation à un profil, sans attendre le tick serveur.
     *
     * @return vrai si le profil a changé
     */
    public boolean simulate(CompanionProfile profile, long ticks) {
        if (!isActive()) {
            return false;
        }
        WorldServer overworld = overworld();
        if (overworld == null) {
            return false;
        }
        boolean changed = this.pilot.simulate(profile, ticks, overworld.getTotalWorldTime());
        if (changed) {
            this.data.markChanged(profile);
        }
        return changed;
    }

    /** Restaure un besoin pour le diagnostic ; la valeur reste bornée par le profil. */
    public boolean restore(CompanionProfile profile, NeedType type, int amount) {
        if (!isActive()) {
            return false;
        }
        boolean changed = this.pilot.restore(profile, type, amount);
        if (changed) {
            this.data.markChanged(profile);
        }
        return changed;
    }

    /**
     * Une passe : les profils connus sont déclarés à l'ordonnanceur, qui décide ce qui tourne.
     *
     * <p>
     * Depuis la 4b, la boucle fixe de 20 ticks est remplacée par {@link CompanionScheduler} : les
     * besoins restent à 20 ticks en {@code FULL} comme en {@code NEAR}, les émotions ralentissent
     * en {@code NEAR}, et le budget borne le temps passé. Aucun chunk n'est chargé : un profil sans
     * entité chargée est simplement ignoré par le travail.
     * </p>
     */
    private void pass(MinecraftServer server) {
        if (!isActive() || this.scheduler == null) {
            return;
        }
        WorldServer overworld = server.worldServerForDimension(0);
        if (overworld == null) {
            return;
        }
        long now = overworld.getTotalWorldTime();
        List<CompanionProfile> snapshot = new ArrayList<>(this.data.all());
        if (snapshot.isEmpty()) {
            return;
        }

        List<UUID> known = new ArrayList<>(snapshot.size());
        for (CompanionProfile profile : snapshot) {
            known.add(profile.getUuid());
        }
        this.scheduler.retainOnly(known);
        for (UUID profileUuid : known) {
            this.scheduler.register(profileUuid);
        }

        this.worldTick = now;
        this.currentServer = server;
        this.entityCache.clear();
        try {
            this.scheduler.tick(now, this::runWork, this::resolveLod);
        } catch (RuntimeException e) {
            MiyabiCompanions.LOG.error("Miyabi Companions : ordonnanceur en échec au tick " + now, e);
        }
    }

    /** Travail exécuté par l'ordonnanceur : une seule couche à la fois. */
    private void runWork(UUID profileUuid, WorkKind kind) {
        CompanionProfile profile = this.data == null ? null : this.data.get(profileUuid);
        if (profile == null || this.currentServer == null) {
            return;
        }
        EntityCompanion entity = cachedEntity(profileUuid);
        if (entity == null) {
            return;
        }
        try {
            if (kind == WorkKind.NEEDS) {
                SimulationPilot.NeedsPass pass = this.pilot.tickNeeds(
                    profile,
                    this.worldTick,
                    isOwnerNearby(this.currentServer, profile.getOwnerUuid(), entity));
                this.pendingEmotions.put(profileUuid, pass.events());
                if (pass.changed()) {
                    this.data.markChanged(profile);
                }
                if (profile.getNeed(NeedType.ATTENTION) <= NeedType.CRITICAL_THRESHOLD) {
                    notifyOwner(profile);
                }
            } else if (kind == WorkKind.EMOTIONS) {
                List<CompanionEvent> events = this.pendingEmotions.remove(profileUuid);
                if (this.pilot.tickEmotions(profile, this.worldTick, events)) {
                    this.data.markChanged(profile);
                }
            }
        } catch (RuntimeException e) {
            MiyabiCompanions.LOG
                .error("Miyabi Companions : travail " + kind.label() + " en échec pour " + profileUuid, e);
        }
    }

    /**
     * Niveau de simulation d'un profil, calculé depuis le joueur le plus proche de son entité.
     *
     * <p>
     * <b>La distance ne produit jamais {@code DORMANT}.</b> Un compagnon chargé mais loin d'un
     * joueur reste {@code NEAR} : ses besoins continuent de s'intégrer en temps de monde, sinon sa
     * satiété se figerait pendant l'absence puis s'effondrerait au retour. {@code DORMANT} ne
     * s'applique que si aucune entité n'est chargée — le profil attend alors sans être simulé.
     * </p>
     */
    @SuppressWarnings("unchecked")
    private LodTier resolveLod(UUID profileUuid) {
        if (!Config.enableLod || this.currentServer == null) {
            return LodTier.FULL;
        }
        EntityCompanion entity = cachedEntity(profileUuid);
        if (entity == null) {
            return LodTier.DORMANT;
        }
        List<EntityPlayerMP> players = this.currentServer.getConfigurationManager().playerEntityList;
        double nearest = Double.MAX_VALUE;
        for (EntityPlayerMP player : players) {
            if (player == null || player.dimension != entity.dimension) {
                continue;
            }
            nearest = Math.min(nearest, player.getDistanceSq(entity.posX, entity.posY, entity.posZ));
        }
        if (nearest == Double.MAX_VALUE) {
            // Aucun joueur dans cette dimension : chunk chargé par un autre moyen, on simule
            // quand même, au niveau le plus léger.
            return LodTier.NEAR;
        }
        return LodTier.forDistanceSq(nearest, Config.lodFullDistance, Config.lodNearDistance);
    }

    /** Entité d'un profil, cherchée au plus une fois par tick. */
    private EntityCompanion cachedEntity(UUID profileUuid) {
        if (this.entityCache.containsKey(profileUuid)) {
            return this.entityCache.get(profileUuid);
        }
        EntityCompanion entity = this.currentServer == null ? null : findClaimedEntity(this.currentServer, profileUuid);
        this.entityCache.put(profileUuid, entity);
        return entity;
    }

    /** Photographie des compteurs de l'ordonnanceur ; vide s'il n'est pas encore actif. */
    public PerfSnapshot perfSnapshot() {
        return this.scheduler == null ? PerfSnapshot.empty() : this.scheduler.snapshot();
    }

    /** Remet les compteurs à zéro pour ouvrir une fenêtre de mesure. */
    public void resetPerfCounters() {
        if (this.scheduler != null) {
            this.scheduler.resetCounters();
        }
    }

    private EntityCompanion findClaimedEntity(MinecraftServer server, UUID profileUuid) {
        CompanionClaim claim = CompanionLifecycleHandler.INSTANCE.getClaim(profileUuid);
        if (claim == null) {
            return null;
        }
        EntityCompanion entity = CompanionLifecycleHandler.INSTANCE.findLoadedEntity(server, profileUuid);
        if (entity == null || entity.isDead
            || entity.getEntityId() != claim.getEntityId()
            || entity.dimension != claim.getDimension()) {
            return null;
        }
        return entity;
    }

    @SuppressWarnings("unchecked")
    private boolean isOwnerNearby(MinecraftServer server, UUID ownerUuid, EntityCompanion entity) {
        if (ownerUuid == null) {
            return false;
        }
        List<EntityPlayerMP> players = server.getConfigurationManager().playerEntityList;
        for (EntityPlayerMP player : players) {
            if (player != null && ownerUuid.equals(player.getUniqueID()) && player.dimension == entity.dimension) {
                double distanceSq = player.getDistanceSq(entity.posX, entity.posY, entity.posZ);
                return distanceSq <= OWNER_NEARBY_DISTANCE * OWNER_NEARBY_DISTANCE;
            }
        }
        return false;
    }

    private void notifyOwner(CompanionProfile profile) {
        if (!Config.enableNeedWarnings) {
            return;
        }
        if (profile == null || profile.getOwnerUuid() == null) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            return;
        }
        EntityPlayerMP owner = findOnlinePlayer(server, profile.getOwnerUuid());
        if (owner == null) {
            return;
        }
        WorldServer overworld = server.worldServerForDimension(0);
        if (overworld == null) {
            return;
        }
        long now = overworld.getTotalWorldTime();
        if (!this.notifications.shouldNotify(profile.getOwnerUuid(), NeedType.ATTENTION, now)) {
            return;
        }
        try {
            owner.addChatMessage(
                new ChatComponentText(NeedNotificationService.message(profile.getName(), NeedType.ATTENTION)));
        } catch (RuntimeException e) {
            MiyabiCompanions.LOG.warn("Miyabi Companions : notification impossible pour " + profile.getUuid(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private EntityPlayerMP findOnlinePlayer(MinecraftServer server, UUID ownerUuid) {
        List<EntityPlayerMP> players = server.getConfigurationManager().playerEntityList;
        for (EntityPlayerMP player : players) {
            if (player != null && ownerUuid.equals(player.getUniqueID())) {
                return player;
            }
        }
        return null;
    }

    private WorldServer overworld() {
        MinecraftServer server = MinecraftServer.getServer();
        return server == null ? null : server.worldServerForDimension(0);
    }

    /** Vrai si les données du monde sont chargées, lisibles et que la simulation peut agir. */
    public boolean isActive() {
        return this.data != null && this.data.isSafeToWrite();
    }
}
