package com.miyabi.companions.network;

import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/**
 * Libère les états de quota quand une session se termine.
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

    /** Arrêt du serveur : aucune donnée de quota ne doit survivre à la session. */
    @SubscribeEvent
    public void onServerStopped(FMLServerStoppedEvent event) {
        CompanionNetwork.rateLimiter()
            .clear();
        CompanionNetwork.cooldowns()
            .clear();
    }
}
