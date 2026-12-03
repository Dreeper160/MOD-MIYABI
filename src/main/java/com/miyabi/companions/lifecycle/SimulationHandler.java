package com.miyabi.companions.lifecycle;

import java.util.ArrayList;
import java.util.List;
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

    /** Nombre maximal de profils traités par passe, pour borner le coût. */
    private static final int MAX_PROFILES_PER_PASS = 64;

    /** Rayon, en blocs, dans lequel le propriétaire est considéré comme présent. */
    private static final double OWNER_NEARBY_DISTANCE = 16.0D;

    private final NeedNotificationService notifications = new NeedNotificationService(Config.needWarningIntervalTicks);
    private final SimulationPilot pilot;

    private CompanionWorldData data;
    private int ticks;
    private int cursor;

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
            this.cursor = 0;
            this.notifications.clear();
            this.pilot.reset();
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
            this.cursor = 0;
            this.notifications.clear();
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

    private void pass(MinecraftServer server) {
        if (!isActive()) {
            return;
        }
        WorldServer overworld = server.worldServerForDimension(0);
        if (overworld == null) {
            return;
        }
        long now = overworld.getTotalWorldTime();
        List<CompanionProfile> snapshot = new ArrayList<>(this.data.all());
        int size = snapshot.size();
        if (size == 0) {
            return;
        }

        int count = Math.min(size, MAX_PROFILES_PER_PASS);
        for (int i = 0; i < count; i++) {
            CompanionProfile profile = snapshot.get((this.cursor + i) % size);
            try {
                EntityCompanion entity = findClaimedEntity(server, profile.getUuid());
                if (entity == null) {
                    continue;
                }
                boolean ownerNearby = isOwnerNearby(server, profile.getOwnerUuid(), entity);
                if (this.pilot.tick(profile, now, ownerNearby)) {
                    this.data.markChanged(profile);
                }
                if (profile.getNeed(NeedType.ATTENTION) <= NeedType.CRITICAL_THRESHOLD) {
                    notifyOwner(profile);
                }
            } catch (RuntimeException e) {
                MiyabiCompanions.LOG.error("Miyabi Companions : passe en échec pour " + profile.getUuid(), e);
            }
        }
        this.cursor = (this.cursor + count) % size;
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
