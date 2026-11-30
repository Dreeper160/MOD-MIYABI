package com.miyabi.companions.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.util.CompanionSpawn;

/**
 * Objet de création « Miyabi Keepsake » : un clic droit invoque un compagnon devant le joueur.
 *
 * <p>
 * La classe reste dans le code commun : aucun import client. Le spawn est décidé par le serveur,
 * le client ne fait que demander l'action.
 * </p>
 */
public class ItemKeepsake extends Item {

    /** Nom d'enregistrement Forge, sans préfixe de mod. */
    public static final String NAME = "keepsake";

    public ItemKeepsake() {
        super();

        // Clé de traduction : item.miyabi_keepsake.name (voir assets/miyabicompanions/lang/).
        this.setUnlocalizedName("miyabi_" + NAME);

        // Chemin résolu dans assets/miyabicompanions/textures/items/keepsake.png
        this.setTextureName(MiyabiCompanions.MODID + ":" + NAME);

        this.setMaxStackSize(16);
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    /**
     * Appelée sur les deux côtés : le serveur crée l'entité, le client ne fait que jouer le geste.
     *
     * <p>
     * Sans la garde {@code isRemote}, le client créerait une entité fantôme locale, qui
     * disparaîtrait à la synchronisation suivante.
     * </p>
     */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            EntityCompanion spawned = CompanionSpawn.spawnFor(player);
            if (spawned == null) {
                player.addChatMessage(
                    new ChatComponentText(
                        "Miyabi Companions : création refusée ; vérifier les données du monde et les logs."));
                return stack;
            }

            // Consommé hors créatif : un objet de création ne doit pas être un distributeur infini.
            if (!player.capabilities.isCreativeMode) {
                stack.stackSize--;
            }
        }

        return stack;
    }
}
