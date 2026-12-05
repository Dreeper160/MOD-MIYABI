package com.miyabi.companions;

import com.miyabi.companions.client.ClientNetworkHandler;
import com.miyabi.companions.client.input.CompanionKeyHandler;
import com.miyabi.companions.client.render.RenderCompanion;
import com.miyabi.companions.client.state.ClientCommandFeedback;
import com.miyabi.companions.client.state.ClientIdentity;
import com.miyabi.companions.network.CompanionNetwork;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    // Override CommonProxy methods here, if you want a different behaviour on the client (e.g. registering renders).
    // Don't forget to call the super methods as well.

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        // Indispensable : enregistre l'entité via CommonProxy ; sans cela, le rendu n'aurait
        // aucune classe à associer et l'entité resterait invisible.
        super.preInit(event);

        // Acquittements : le client conserve le dernier résultat pour l'interface (P4a-04).
        // Un serveur dédié garde l'implémentation par défaut, qui se contente de journaliser.
        CompanionNetwork.setAckSink(ClientCommandFeedback.INSTANCE);

        // Identité serveur du joueur : indispensable en mode hors-ligne, où l'UUID du serveur
        // diffère de celui de la session (A16). Le serveur l'annonce à la connexion.
        CompanionNetwork.setIdentitySink(ClientIdentity.INSTANCE);

        // Déconnexion : aucune identité ni acquittement d'une session ne doit survivre.
        ClientNetworkHandler.register();

        RenderCompanion.register();

        // Touche d'ouverture de la liste d'ordres et son écouteur (bus FML des entrées).
        CompanionKeyHandler.register();
        FMLCommonHandler.instance()
            .bus()
            .register(new CompanionKeyHandler());
    }
}
