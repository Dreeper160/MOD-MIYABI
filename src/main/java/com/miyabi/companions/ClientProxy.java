package com.miyabi.companions;

import com.miyabi.companions.client.render.RenderCompanion;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    // Override CommonProxy methods here, if you want a different behaviour on the client (e.g. registering renders).
    // Don't forget to call the super methods as well.

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        // Indispensable : enregistre l'entité via CommonProxy ; sans cela, le rendu n'aurait
        // aucune classe à associer et l'entité resterait invisible.
        super.preInit(event);

        RenderCompanion.register();
    }
}
