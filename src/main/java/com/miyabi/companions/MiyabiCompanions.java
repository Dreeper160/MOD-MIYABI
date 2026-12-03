package com.miyabi.companions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;

@Mod(
    modid = MiyabiCompanions.MODID,
    version = Tags.VERSION,
    name = "MiyabiCompanions",
    // GeckoLib est obligatoire des deux côtés (client et serveur) : sans lui, EntityCompanion ne peut pas
    // être chargée (NoClassDefFoundError sur IAnimatable). Déclarer la dépendance fait afficher par FML
    // un refus explicite « Missing mods: geckolib3 » au lieu d'un plantage au chargement de l'entité.
    dependencies = "required-after:geckolib3",
    acceptedMinecraftVersions = "[1.7.10]")
public class MiyabiCompanions {

    public static final String MODID = "miyabicompanions";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.miyabi.companions.ClientProxy", serverSide = "com.miyabi.companions.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    // preInit "Run before anything else. Read your config, create blocks, items, etc, and register them with the
    // GameRegistry." (Remove if not needed)
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    // load "Do your mod setup. Build whatever data structures you care about. Register recipes." (Remove if not needed)
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    // postInit "Handle interaction with other mods, complete your setup based on this." (Remove if not needed)
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    // register server commands in this event handler (Remove if not needed)
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }

    @Mod.EventHandler
    // Arrêt du serveur : FML remet cet événement d'état à la classe du mod, il n'est pas abonné
    // sur le bus (EventBus.register refuse un argument qui n'est pas un Event).
    public void serverStopped(FMLServerStoppedEvent event) {
        proxy.serverStopped(event);
    }
}
