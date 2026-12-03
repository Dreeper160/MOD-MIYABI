package com.miyabi.companions.network;

import net.minecraft.entity.player.EntityPlayer;

import com.miyabi.companions.sim.intent.IntentArbiter;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/**
 * Libère les états runtime de session (quotas, intentions) quand le serveur s'arrête.
 *
 * <p>
 * Sans cela, {@link CommandRateLimiter} ne perd jamais un joueur : la map grossit à chaque
 * connexion et, sur un serveur très fréquenté, la purge de sécurité finirait par s'activer — en
 * remettant le quota de joueurs encore connectés si elle était globale. Ce handler supprime la
 * cause plutôt que de compter sur le garde-fou.
 * </p>
 *
 * <p>
 * La classe ne touche ni au monde ni à une entité : elle lit seulement l'UUID du joueur, sur le
 * thread serveur. Le garde {@code isRemote} écarte l'événement émis côté client.
 * </p>
 *
 * <p>
 * L'arrêt du serveur n'est <b>pas</b> traité ici : {@code FMLServerStoppedEvent} est un événement
 * d'<i>état</i> FML, livré à la classe du mod par {@code @Mod.EventHandler} et refusé par
 * {@code EventBus.register} (« takes a argument that is not an Event class »). Il est relayé par
 * {@code MiyabiCompanions.serverStopped} vers {@link #onServerStopped()}.
 * </p>
 */
public final class CommandQuotaHandler {

    public static final CommandQuotaHandler INSTANCE = new CommandQuotaHandler();

    private CommandQuotaHandler() {
        // Singleton enregistré par CommonProxy.
    }

    /** Enregistre l'adaptateur sur le bus FML. Appelé une seule fois, en init. */
    public static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(INSTANCE);
    }

    /** Déconnexion : le joueur repartira d'un seau neuf à sa prochaine session. */
    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        EntityPlayer player = event == null ? null : event.player;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        CompanionNetwork.rateLimiter()
            .remove(player.getUniqueID());
    }

    /**
     * Arrêt du serveur : aucune donnée de session ne doit survivre.
     *
     * <p>
     * Appelée depuis {@code MiyabiCompanions.serverStopped(FMLServerStoppedEvent)} : un événement
     * d'état FML ne peut pas être abonné sur le bus, donc pas de {@code @SubscribeEvent} ici.
     * </p>
     */
    public static void onServerStopped() {
        CompanionNetwork.rateLimiter()
            .clear();
        CompanionNetwork.cooldowns()
            .clear();
        // Les intentions actives sont indexées par profil et portent des ticks de ce monde :
        // les garder après l'arrêt n'aurait aucun sens et retarderait un éventuel redémarrage.
        IntentArbiter.INSTANCE.clear();
    }
}
