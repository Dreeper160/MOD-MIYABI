package com.miyabi.companions.lifecycle;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.network.CompanionNetwork;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Adaptateur Forge du coordinateur de cycle de vie.
 *
 * <p>
 * Cette classe ne contient aucune règle métier : elle traduit les événements Forge en appels à
 * {@link CompanionLifecycle}. Elle est enregistrée sur les deux bus 1.7.10 :
 * </p>
 * <ul>
 * <li>{@link MinecraftForge#EVENT_BUS} pour les événements de monde, chunk et mort ;</li>
 * <li>{@code FMLCommonHandler.instance().bus()} pour les ticks serveur et l'arrêt du serveur.</li>
 * </ul>
 *
 * <p>
 * Aucun événement client n'est traité ici. Les gardes {@code world.isRemote} et l'absence de classes
 * client dans ce fichier garantissent qu'un serveur dédié peut charger la classe.
 * </p>
 */
public final class CompanionLifecycleHandler {

    public static final CompanionLifecycleHandler INSTANCE = new CompanionLifecycleHandler();

    private final CompanionLifecycle lifecycle = new CompanionLifecycle();

    private CompanionLifecycleHandler() {
        // Singleton enregistré par CommonProxy.
    }

    /** Enregistre l'adaptateur sur les deux bus Forge. Appelé une seule fois, en init. */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(INSTANCE);
        FMLCommonHandler.instance()
            .bus()
            .register(INSTANCE);
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        if (event != null && event.world != null && !event.world.isRemote) {
            lifecycle.onWorldLoad(event.world);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && !event.world.isRemote) {
            lifecycle.onWorldUnload(event.world);
        }
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (event == null || event.world == null || event.world.isRemote) {
            return;
        }
        Chunk chunk = event.getChunk();
        lifecycle.onChunkLoad(event.world, chunk);
    }

    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (event == null || event.world == null || event.world.isRemote) {
            return;
        }
        Chunk chunk = event.getChunk();
        lifecycle.onChunkUnload(event.world, chunk);
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (event == null || event.entityLiving == null
            || event.entityLiving.worldObj == null
            || event.entityLiving.worldObj.isRemote) {
            return;
        }
        if (event.entityLiving instanceof EntityCompanion) {
            lifecycle.onDeath((EntityCompanion) event.entityLiving);
        }
    }

    /**
     * Connexion d'un propriétaire : ses compagnons rangés hors-ligne redeviennent réconciliables.
     * L'événement est aussi émis côté client par FML ; la garde {@code isRemote} l'écarte.
     */
    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event == null ? null : event.player;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        // getUniqueID() est l'identité utilisée par CompanionSpawn pour le propriétaire ; il
        // couvre aussi le mode hors-ligne, où le GameProfile peut ne pas porter d'UUID.
        lifecycle.onOwnerLoggedIn(player.getUniqueID());
        // Le client ne peut pas deviner cet UUID (aucun paquet de 1.7.10 ne le transporte) : le
        // serveur le lui annonce une fois, maintenant que le canal FML et la connexion sont ouverts.
        if (player instanceof EntityPlayerMP) {
            CompanionNetwork.sendOwnerIdentity((EntityPlayerMP) player);
        }
    }

    /** Déconnexion d'un propriétaire : la politique hors-ligne est appliquée à ses compagnons. */
    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        EntityPlayer player = event == null ? null : event.player;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        lifecycle.onOwnerLoggedOut(player.getUniqueID(), MinecraftServer.getServer());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event == null || event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server != null) {
            lifecycle.tick(server);
        }
    }

    /** Point d'entrée pour une commande qui retire volontairement un compagnon. */
    public void markAdminDespawn(EntityCompanion companion) {
        lifecycle.onAdminDespawn(companion);
    }

    /** Revendication courante d'un profil, en lecture seule, pour la commande de diagnostic. */
    public CompanionClaim getClaim(UUID profileUuid) {
        return lifecycle.getClaim(profileUuid);
    }

    /** Foyer d'un profil pour une dimension donnée, ou {@code null} (stockage inactif, autre dimension). */
    public HomeLocation findHome(UUID profileUuid, int dimension) {
        return lifecycle.findHome(profileUuid, dimension);
    }

    /** Vrai si le coordinateur a chargé des données exploitables (diagnostic). */
    public boolean isActive() {
        return lifecycle.isActive();
    }

    public int getClaimCount() {
        return lifecycle.getClaimCount();
    }

    public int getQueuedProfileCount() {
        return lifecycle.getQueuedProfileCount();
    }

    public int getOnlineOwnerCount() {
        return lifecycle.getOnlineOwnerCount();
    }

    public int getPendingStoreCount() {
        return lifecycle.getPendingStoreCount();
    }

    public boolean isOwnerOnline(UUID ownerUuid) {
        return lifecycle.isOwnerOnline(ownerUuid);
    }

    public int getStoreCountdown(UUID ownerUuid) {
        return lifecycle.getStoreCountdown(ownerUuid);
    }

    public EntityCompanion findLoadedEntity(MinecraftServer server, UUID profileUuid) {
        return lifecycle.findLoadedEntity(server, profileUuid);
    }

}
