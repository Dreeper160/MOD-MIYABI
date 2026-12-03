package com.miyabi.companions;

import net.minecraft.item.Item;

import com.miyabi.companions.command.CommandMiyabi;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.item.ItemKeepsake;
import com.miyabi.companions.item.ItemMiyabiDebugger;
import com.miyabi.companions.lifecycle.CompanionLifecycleHandler;
import com.miyabi.companions.lifecycle.SimulationHandler;
import com.miyabi.companions.network.CommandQuotaHandler;
import com.miyabi.companions.network.CompanionNetwork;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;

public class CommonProxy {

    /**
     * Objet de création « Miyabi Keepsake ». Construit au chargement de la classe et enregistré
     * en preInit : c'est le moment où Forge attend les objets du mod.
     */
    public static final Item KEEPSAKE = new ItemKeepsake();

    /** Outil de diagnostic réservé aux OP : clic droit sur une entité pour afficher ses données. */
    public static final Item DEBUGGER = new ItemMiyabiDebugger();

    // preInit "Run before anything else. Read your config, create blocks, items, etc, and register them with the
    // GameRegistry." (Remove if not needed)
    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());

        MiyabiCompanions.LOG.info(Config.greeting);
        MiyabiCompanions.LOG.info("I am MiyabiCompanions at version " + Tags.VERSION);

        // Réseau : canal et paquets de la Phase 4a. Enregistré des deux côtés (ClientProxy hérite
        // de cette méthode), et avant l'entité : un client peut recevoir un paquet dès sa connexion.
        CompanionNetwork.register();

        // Enregistrement de l'entité EntityCompanion auprès de Forge.
        // Cette méthode est héritée par ClientProxy et s'exécute donc des deux côtés : le serveur
        // en a besoin pour créer l'entité, le client pour l'instancier à la réception du paquet de spawn.
        // Toute redéfinition future de preInit dans ClientProxy devra appeler super.preInit(event).
        ModContainer container = Loader.instance()
            .activeModContainer();
        if (container == null || container.getMod() == null) {
            throw new IllegalStateException(
                "Miyabi Companions: no active mod container during preInit. " + "Cannot register EntityCompanion.");
        }
        Object modInstance = container.getMod();

        // Attention : findGlobalUniqueEntityId() renvoie le premier identifiant libre SANS le réserver.
        // Un second appel renverrait la même valeur ; comme le client résout l'entité par (modId, id),
        // deux types d'entité Miyabi partageraient le même enregistrement. À l'ajout d'autres entités,
        // remplacer cet appel par des constantes locales au mod (0, 1, ...).
        int entityId = EntityRegistry.findGlobalUniqueEntityId();

        // Nom d'enregistrement : FML ajoute le préfixe du mod, soit "miyabicompanions.MiyabiCompanion",
        // qui est aussi la chaîne utilisée par /summon et stockée dans les NBT de chunks.
        EntityRegistry.registerModEntity(
            EntityCompanion.class,
            "MiyabiCompanion",
            entityId,
            modInstance,
            80, // trackingRange (blocs, plafonné par la view-distance du serveur)
            3, // updateFrequency (ticks)
            true // sendsVelocityUpdates
        );

        // Objet de création : enregistré après l'entité qu'il utilise au clic droit.
        // Le nom Forge « keepsake » devient l'identifiant complet « miyabicompanions:keepsake ».
        GameRegistry.registerItem(KEEPSAKE, ItemKeepsake.NAME);

        // Outil de diagnostic : même cycle d'enregistrement que le keepsake, sans recette.
        GameRegistry.registerItem(DEBUGGER, ItemMiyabiDebugger.NAME);
    }

    // load "Do your mod setup. Build whatever data structures you care about. Register recipes." (Remove if not needed)
    public void init(FMLInitializationEvent event) {
        // Enregistrement commun : l'événement lui-même décide du côté et ne touche qu'aux mondes
        // serveur. Aucun import client n'est nécessaire dans le code commun.
        CompanionLifecycleHandler.register();
        SimulationHandler.register();
        // Quotas réseau : libérés à la déconnexion et à l'arrêt du serveur.
        CommandQuotaHandler.register();
    }

    // postInit "Handle interaction with other mods, complete your setup based on this." (Remove if not needed)
    public void postInit(FMLPostInitializationEvent event) {}

    // register server commands in this event handler (Remove if not needed)
    public void serverStarting(FMLServerStartingEvent event) {
        // Commande serveur : elle crée une entité, donc elle ne peut pas vivre côté client.
        // Ce gestionnaire est appelé par MiyabiCompanions (délégué au proxy), sur le serveur
        // intégré comme sur un serveur dédié.
        event.registerServerCommand(new CommandMiyabi());
    }

    // Arrêt du serveur : relais vers le gestionnaire de quotas, qui ne peut pas s'abonner lui-même
    // à FMLServerStoppedEvent (événement d'état, pas un Event du bus).
    public void serverStopped(FMLServerStoppedEvent event) {
        CommandQuotaHandler.onServerStopped();
    }
}
