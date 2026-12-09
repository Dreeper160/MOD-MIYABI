package com.miyabi.companions.lifecycle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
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
import com.miyabi.companions.entity.ai.EntityAIFleeDanger;
import com.miyabi.companions.persistence.CompanionWorldData;
import com.miyabi.companions.sim.CompanionEvent;
import com.miyabi.companions.sim.CompanionEventBus;
import com.miyabi.companions.sim.EmotionSystem;
import com.miyabi.companions.sim.NeedNotificationService;
import com.miyabi.companions.sim.NeedsSystem;
import com.miyabi.companions.sim.SimulationPilot;
import com.miyabi.companions.sim.danger.DangerDecision;
import com.miyabi.companions.sim.danger.DangerSensor;
import com.miyabi.companions.sim.intent.ActiveIntent;
import com.miyabi.companions.sim.intent.DecisionInput;
import com.miyabi.companions.sim.intent.IntentArbiter;
import com.miyabi.companions.sim.intent.IntentDecision;
import com.miyabi.companions.sim.intent.IntentDirector;
import com.miyabi.companions.sim.intent.IntentKind;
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
    /** Tick de la dernière fuite installée et du scan qui l'a vue, ou -1. */
    private long lastFleeInstallTick = -1L;
    private long lastFleeScanTick = -1L;
    /** Tick de la dernière fuite levée et du premier scan sûr qui l'a permis, ou -1. */
    private long lastFleeReleaseTick = -1L;
    private long lastSafeScanTick = -1L;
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
    /**
     * Profils connus, dans l'ordre de la dernière passe : le senseur de danger y fait son tour.
     * Vidé au déchargement du monde.
     */
    private final List<UUID> activeProfiles = new ArrayList<>();
    /**
     * Senseur de danger hors budget : il balaie les entités à la place de la décision, qui ne lit
     * plus qu'un snapshot. Voir {@code PERFORMANCE.md} §3.5.
     */
    private final DangerSensor dangerSensor = new DangerSensor();
    /** Directeur d'intentions, sans état : il ne lit que l'entrée aplatie qu'on lui passe. */
    private final IntentDirector intentDirector = new IntentDirector();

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
            this.activeProfiles.clear();
            this.dangerSensor.clear();
            clearFleeTiming();
            // Budget recréé à chaque monde : une valeur de configuration modifiée entre deux
            // parties doit s'appliquer sans redémarrer la JVM.
            this.scheduler = new CompanionScheduler(
                new TickBudget(Math.max(Config.MIN_TICK_BUDGET_MICROS, Config.tickBudgetMicros)),
                new CostEstimator(),
                System::nanoTime,
                this::warnQuarantine);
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
            this.activeProfiles.clear();
            this.dangerSensor.clear();
            clearFleeTiming();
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
        MinecraftServer server = MinecraftServer.getServer();
        if (this.ticks % PASS_INTERVAL_TICKS == 0) {
            if (server != null) {
                pass(server);
            }
        } else if (server != null) {
            // Hors passe, le senseur continue son service : scans plafonnés et quota séparé.
            this.dangerSensor
                .tick(this.ticks, this.activeProfiles, this::resolveLod, this::scanDanger, System::nanoTime);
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
            this.activeProfiles.clear();
            this.dangerSensor.clear();
            clearFleeTiming();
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
        this.activeProfiles.clear();
        this.activeProfiles.addAll(known);
        this.dangerSensor.retain(this.activeProfiles);

        this.worldTick = now;
        this.currentServer = server;
        this.entityCache.clear();
        // Avant l'ordonnanceur : les décisions de cette passe lisent les snapshots frais.
        this.dangerSensor.tick(this.ticks, this.activeProfiles, this::resolveLod, this::scanDanger, System::nanoTime);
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
            } else if (kind == WorkKind.DECISION) {
                decide(profile, entity);
            }
        } catch (RuntimeException e) {
            MiyabiCompanions.LOG
                .error("Miyabi Companions : travail " + kind.label() + " en échec pour " + profileUuid, e);
        }
    }

    /**
     * Signale une quarantaine une seule fois par épisode, avec son type et sa raison.
     *
     * <p>
     * La mise en forme n'a lieu qu'au passage à l'état quarantiné : un tick ordinaire ne paie ni
     * concaténation ni allocation. Le type reste coupé jusqu'à l'investigation, donc la ligne ne se
     * répète pas ; une relance du monde réarme le compteur avec une nouvelle instance de
     * l'ordonnanceur.
     * </p>
     */
    private void warnQuarantine(WorkKind kind, long micros) {
        MiyabiCompanions.LOG.warn(
            "Miyabi Companions : travail « " + kind.label()
                + " » en quarantaine : "
                + CostEstimator.QUARANTINE_STREAK
                + " mesures consécutives au-dessus de "
                + kind.quarantineThresholdMicros()
                + " µs (2 × pire cas "
                + kind.worstCaseMicros()
                + " µs"
                + (micros < 0L ? " ; quarantaine forcée pour le test" : ", dernière " + micros + " µs")
                + "). Il n'est plus ordonné jusqu'à investigation ; voir /miyabi debug perf.");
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
            // quand même, au niveau le plus léger. `NEAR` n'a pas de rayon : c'est le niveau de
            // tout compagnon chargé au-delà du rayon FULL.
            return LodTier.NEAR;
        }
        return LodTier.forDistanceSq(nearest, Config.lodFullDistance);
    }

    /**
     * Réévalue l'intention autonome d'un profil et la propose à l'arbitre.
     *
     * <p>
     * Tout ce dont le directeur a besoin est aplati dans {@link DecisionInput} : aucun accès au
     * monde depuis le calcul, comme l'exige l'architecture. L'arbitre applique ensuite sa règle :
     * un ordre du gardien et un réflexe ne sont jamais remplacés par une intention autonome ; une
     * intention autonome ne remplace qu'une autonome de priorité strictement inférieure.
     * </p>
     *
     * <p>
     * La décision n'est pas un travail de simulation du profil : elle n'écrit rien dans la
     * sauvegarde, elle ne modifie ni besoin ni émotion. C'est pourquoi elle ne marque pas les
     * données du monde comme modifiées.
     * </p>
     */
    private void decide(CompanionProfile profile, EntityCompanion entity) {
        IntentArbiter arbiter = IntentArbiter.INSTANCE;
        ActiveIntent current = arbiter.current(profile.getUuid());
        IntentKind currentKind = current == null ? null : current.getKind();

        DangerSensor.Status danger = this.dangerSensor.status(profile.getUuid(), this.ticks);
        DangerDecision.Action action = DangerDecision.choose(danger, currentKind == IntentKind.FLEE);
        if (action == DangerDecision.Action.INSTALL_FLEE) {
            // Un réflexe s'installe par offerReflex : offer() refuserait de remplacer un ordre,
            // alors qu'un danger doit toujours passer (règle de l'arbitre).
            arbiter.offerReflex(profile.getUuid(), IntentKind.FLEE, this.worldTick);
            this.lastFleeInstallTick = this.worldTick;
            DangerSensor.Snapshot dangerSnapshot = this.dangerSensor.snapshot(profile.getUuid());
            this.lastFleeScanTick = dangerSnapshot == null ? -1L : dangerSnapshot.getScannedAtTick();
            return;
        }
        if (action == DangerDecision.Action.KEEP_FLEE) {
            // Danger encore présent, ou snapshot manquant/périmé : conserver le réflexe. Le
            // senseur reprendra au prochain scan, dans son quota.
            return;
        }
        if (action == DangerDecision.Action.RELEASE_FLEE) {
            // Danger terminé : sans cette libération, l'arbitre refuserait tout ordre ensuite
            // (REFUSED_BUSY) et le compagnon resterait bloqué dans un réflexe sans objet. La
            // libération peut restaurer un ordre : on relit l'intention réelle avant de décider,
            // pour que l'hystérésis du directeur parte du bon état courant.
            if (arbiter.releaseReflex(profile.getUuid())) {
                this.lastFleeReleaseTick = this.worldTick;
                DangerSensor.Snapshot safeSnapshot = this.dangerSensor.snapshot(profile.getUuid());
                this.lastSafeScanTick = safeSnapshot == null ? -1L : safeSnapshot.getScannedAtTick();
            }
            ActiveIntent restored = arbiter.current(profile.getUuid());
            currentKind = restored == null ? null : restored.getKind();
        }

        DecisionInput input = new DecisionInput(
            ratio(profile, NeedType.SATIETY),
            ratio(profile, NeedType.ENERGY),
            ratio(profile, NeedType.ATTENTION),
            ratio(profile, NeedType.SAFETY),
            profile.getPersonality(),
            ownerDistance(profile, entity),
            !entity.worldObj.isDaytime());
        IntentDecision decision = this.intentDirector.decide(input, currentKind);
        arbiter.offer(profile.getUuid(), decision, this.worldTick);
    }

    /**
     * Scanne le danger d'un profil pour le senseur ; {@code null} si l'entité n'est pas chargée.
     *
     * <p>
     * Cette méthode est le seul chemin de recherche d'entité du danger. Elle est appelée par
     * {@link DangerSensor}, hors du budget de décision.
     * </p>
     */
    private DangerSensor.ScanResult scanDanger(UUID profileUuid) {
        EntityCompanion entity = cachedEntity(profileUuid);
        if (entity == null || entity.isDead) {
            return null;
        }
        HostileScan scan = scanHostiles(entity);
        double radius = EntityAIFleeDanger.DANGER_RADIUS_BLOCKS;
        if (scan.nearest == null) {
            return new DangerSensor.ScanResult(false, -1.0D, Double.NaN, Double.NaN, Double.NaN, scan.examined);
        }
        double distanceSq = entity.getDistanceSqToEntity(scan.nearest);
        return new DangerSensor.ScanResult(
            distanceSq <= radius * radius,
            distanceSq,
            scan.nearest.posX,
            scan.nearest.posY,
            scan.nearest.posZ,
            scan.nearest.getEntityId(),
            scan.examined);
    }

    /** Créature hostile la plus proche et nombre d'entités parcourues. */
    @SuppressWarnings("unchecked")
    private static HostileScan scanHostiles(EntityCompanion entity) {
        // Un seul rayon fait foi : celui de la tâche qui devra fuir. Deux constantes séparées
        // pourraient diverger, et l'intention serait alors installée sans qu'aucune tâche ne trouve
        // la menace — ou l'inverse.
        AxisAlignedBB box = entity.boundingBox
            .expand(EntityAIFleeDanger.DANGER_RADIUS_BLOCKS, 4.0D, EntityAIFleeDanger.DANGER_RADIUS_BLOCKS);
        List<IMob> mobs = entity.worldObj.getEntitiesWithinAABB(IMob.class, box);
        EntityLivingBase nearest = null;
        double best = Double.MAX_VALUE;
        for (IMob mob : mobs) {
            if (!(mob instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) mob;
            if (!living.isEntityAlive()) {
                continue;
            }
            double distanceSq = entity.getDistanceSqToEntity(living);
            if (distanceSq < best) {
                best = distanceSq;
                nearest = living;
            }
        }
        return new HostileScan(nearest, mobs.size());
    }

    /** Résultat interne d'un parcours d'entités, sans dépendance au senseur. */
    private static final class HostileScan {

        private final EntityLivingBase nearest;
        private final int examined;

        private HostileScan(EntityLivingBase nearest, int examined) {
            this.nearest = nearest;
            this.examined = examined;
        }
    }

    /** Besoin normalisé en 0–1, la seule échelle que le directeur connaisse. */
    private static double ratio(CompanionProfile profile, NeedType type) {
        return profile.getNeed(type) / (double) NeedType.MAX_VALUE;
    }

    /** Distance au gardien en blocs, ou valeur négative s'il n'est pas dans la même dimension. */
    @SuppressWarnings("unchecked")
    private double ownerDistance(CompanionProfile profile, EntityCompanion entity) {
        UUID ownerUuid = profile.getOwnerUuid();
        if (ownerUuid == null) {
            return -1.0D;
        }
        List<EntityPlayerMP> players = this.currentServer.getConfigurationManager().playerEntityList;
        for (EntityPlayerMP player : players) {
            if (player != null && ownerUuid.equals(player.getUniqueID()) && player.dimension == entity.dimension) {
                return Math.sqrt(player.getDistanceSq(entity.posX, entity.posY, entity.posZ));
            }
        }
        return -1.0D;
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

    /** Tick courant du senseur : la même horloge que celle qui date les snapshots. */
    public long currentTicks() {
        return this.ticks;
    }

    /** Snapshot du senseur lu par l'IA de fuite, sans nouveau scan. */
    public DangerSensor.Snapshot dangerSnapshot(UUID profileUuid) {
        return this.dangerSensor.readSnapshot(profileUuid);
    }

    /** Compteurs du senseur pour le diagnostic. */
    public DangerSensor.Stats dangerStats() {
        return this.dangerSensor.stats();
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
        this.dangerSensor.resetCounters();
        clearFleeTiming();
    }

    /** Force la quarantaine d'un type de travail, pour le diagnostic en jeu. */
    public boolean forceQuarantine(WorkKind kind) {
        return this.scheduler != null && this.scheduler.forceQuarantine(kind);
    }

    /**
     * Ligne de diagnostic du délai de fuite, au tick près.
     *
     * <p>
     * Le tick du scan qui a vu la menace (ou le premier scan sûr) et le tick de la décision sont
     * exposés séparément : la différence est lisible sans sonde et sans horloge murale. Les valeurs
     * sont remises à zéro par {@code /miyabi debug perf reset}.
     * </p>
     */
    public String fleeTimingLine() {
        if (this.lastFleeInstallTick < 0L) {
            return "  danger fuite       : aucune fuite depuis le dernier reset";
        }
        StringBuilder line = new StringBuilder("  danger fuite       : installée au tick ");
        line.append(this.lastFleeInstallTick);
        if (this.lastFleeScanTick >= 0L) {
            line.append(" (scan ")
                .append(this.lastFleeScanTick)
                .append(", +")
                .append(this.lastFleeInstallTick - this.lastFleeScanTick)
                .append(" tick(s))");
        }
        if (this.lastFleeReleaseTick < 0L) {
            line.append(" | levée : pas encore");
        } else {
            line.append(" | levée au tick ")
                .append(this.lastFleeReleaseTick);
            if (this.lastSafeScanTick >= 0L) {
                line.append(" (scan sûr ")
                    .append(this.lastSafeScanTick)
                    .append(", +")
                    .append(this.lastFleeReleaseTick - this.lastSafeScanTick)
                    .append(" tick(s))");
            }
        }
        return line.toString();
    }

    private void clearFleeTiming() {
        this.lastFleeInstallTick = -1L;
        this.lastFleeScanTick = -1L;
        this.lastFleeReleaseTick = -1L;
        this.lastSafeScanTick = -1L;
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
