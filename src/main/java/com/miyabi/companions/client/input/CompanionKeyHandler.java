package com.miyabi.companions.client.input;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import com.miyabi.companions.client.gui.GuiCompanionOrders;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

/**
 * Touche d'ouverture de la liste d'ordres.
 *
 * <p>
 * Classe cliente uniquement : elle est référencée par {@code ClientProxy}, jamais par le code
 * commun. Sur un serveur dédié, aucune de ces classes n'est chargée.
 * </p>
 *
 * <p>
 * La touche n'agit que depuis le HUD : si un écran est déjà ouvert, l'événement est ignoré pour ne
 * pas empêcher la saisie dans le chat ou l'inventaire.
 * </p>
 */
public final class CompanionKeyHandler {

    /** Touche par défaut ; l'utilisateur peut la changer dans Options → Commandes. */
    public static final KeyBinding OPEN_ORDERS = new KeyBinding(
        "key.miyabi.open_orders",
        Keyboard.KEY_M,
        "key.categories.miyabi");

    /** Enregistre la touche auprès de Forge (appelé par le proxy client). */
    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_ORDERS);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (!OPEN_ORDERS.getIsKeyPressed()) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.thePlayer == null || minecraft.currentScreen != null) {
            return;
        }
        minecraft.displayGuiScreen(new GuiCompanionOrders());
    }
}
