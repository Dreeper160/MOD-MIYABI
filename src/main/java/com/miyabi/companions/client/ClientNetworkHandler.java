package com.miyabi.companions.client;

import com.miyabi.companions.client.state.ClientCommandFeedback;
import com.miyabi.companions.client.state.ClientIdentity;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

/**
 * Remise à zéro de l'état réseau client quand la connexion au serveur se termine.
 *
 * <p>
 * Classe cliente uniquement : elle est référencée par {@code ClientProxy}, jamais par le code
 * commun. L'événement est posté par {@code NetworkDispatcher} sur le bus FML, côté client, à la
 * fermeture du canal ({@code disconnect} et {@code close}) ; il peut donc arriver deux fois, ce qui
 * est sans conséquence puisque la remise à zéro est idempotente.
 * </p>
 *
 * <p>
 * Sans cela, l'UUID du serveur précédent resterait en mémoire : reconnecté à un autre serveur (ou
 * au même en mode en ligne), la liste des compagnons filtrerait sur une identité périmée jusqu'à
 * l'arrivée du nouveau paquet. Le compteur d'acquittements, lui, doit repartir de zéro pour que la
 * GUI distingue deux sessions (voir {@code GuiCompanionOrders.syncAck}).
 * </p>
 */
public final class ClientNetworkHandler {

    private static final ClientNetworkHandler INSTANCE = new ClientNetworkHandler();

    private ClientNetworkHandler() {
        // Singleton enregistré par ClientProxy.
    }

    /** Enregistre l'écouteur sur le bus FML. Appelé une seule fois, au preInit du client. */
    public static void register() {
        FMLCommonHandler.instance()
            .bus()
            .register(INSTANCE);
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        ClientIdentity.INSTANCE.reset();
        ClientCommandFeedback.INSTANCE.reset();
    }
}
