package com.miyabi.companions.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.lifecycle.CompanionClaim;
import com.miyabi.companions.lifecycle.CompanionLifecycleHandler;

/**
 * Outil de diagnostic : un clic droit sur une entité vivante affiche dans le chat les informations
 * utiles aux tests (santé, air, eau, position, mouvement, blocs, profil éventuel).
 *
 * <p>
 * L'outil ne modifie aucun état de jeu. L'interaction est traitée côté serveur uniquement : le client
 * ne fait qu'envoyer le clic droit. Il est réservé aux OP de niveau 2 et n'est pas nécessaire au
 * fonctionnement normal du mod.
 * </p>
 */
public class ItemMiyabiDebugger extends Item {

    /** Nom d'enregistrement Forge, sans préfixe de mod. */
    public static final String NAME = "debugger";

    /** Niveau de permission requis pour consulter les informations. */
    private static final int REQUIRED_PERMISSION = 2;

    public ItemMiyabiDebugger() {
        super();

        // Clé de traduction : item.miyabi_debugger.name.
        this.setUnlocalizedName("miyabi_" + NAME);

        // Chemin résolu dans assets/miyabicompanions/textures/items/debugger.png.
        this.setTextureName(MiyabiCompanions.MODID + ":" + NAME);

        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabMisc);
    }

    /**
     * Appelée côté serveur quand le joueur fait un clic droit sur une entité vivante avec cet objet.
     *
     * <p>
     * Le retour {@code true} empêche l'interaction vanilla de l'entité de s'exécuter ensuite : un
     * clic de diagnostic ne doit pas déclencher un {@code INTERACTED} sur un compagnon.
     * </p>
     */
    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || target == null) {
            return false;
        }

        if (player instanceof EntityPlayerMP
            && !((EntityPlayerMP) player).canCommandSenderUseCommand(REQUIRED_PERMISSION, "miyabi")) {
            player.addChatMessage(
                new ChatComponentText("Miyabi Debug : outil réservé aux OP de niveau " + REQUIRED_PERMISSION + "."));
            return true;
        }

        List<String> lines = buildLines(target);
        for (String line : lines) {
            player.addChatMessage(new ChatComponentText(line));
        }
        for (String line : lines) {
            MiyabiCompanions.LOG.info("[DEBUG-ITEM] " + line);
        }
        return true;
    }

    /** Construit les lignes de diagnostic, sans toucher au monde. */
    private static List<String> buildLines(EntityLivingBase target) {
        List<String> lines = new ArrayList<String>();

        lines.add(
            "[Miyabi Debug] " + target.getClass()
                .getSimpleName() + " #" + target.getEntityId());
        lines.add(
            "  classe=" + target.getClass()
                .getName());
        lines.add("  uuid=" + target.getUniqueID() + " | nom=\"" + target.getCommandSenderName() + "\"");

        if (target instanceof EntityCompanion) {
            EntityCompanion companion = (EntityCompanion) target;
            CompanionClaim claim = CompanionLifecycleHandler.INSTANCE.getClaim(companion.getProfileUuid());
            boolean claimed = claim != null && claim.getEntityId() == companion.getEntityId()
                && claim.getDimension() == companion.dimension;
            lines.add(
                "  profil=" + companion.getProfileUuid()
                    + " | propriétaire="
                    + (companion.getOwnerUuid() == null ? "aucun" : companion.getOwnerUuid())
                    + " | revendiqué="
                    + claimed);
            lines.add(
                "  variante=" + companion.getVariant()
                    + " | pose="
                    + companion.getPoseId()
                    + " | nomMod=\""
                    + companion.getName()
                    + "\" | uuidNBT="
                    + companion.hasStoredProfileUuid());
        }

        lines.add(
            "  santé=" + fmt(target.getHealth())
                + "/"
                + fmt(target.getMaxHealth())
                + " | air="
                + target.getAir()
                + " | eau="
                + target.isInWater()
                + " | dansBloc="
                + target.isEntityInsideOpaqueBlock());
        lines.add(
            "  pos=(" + fmt(target.posX)
                + ","
                + fmt(target.posY)
                + ","
                + fmt(target.posZ)
                + ") | motion=("
                + fmt(target.motionX)
                + ","
                + fmt(target.motionY)
                + ","
                + fmt(target.motionZ)
                + ")");
        lines.add(
            "  sol=" + target.onGround
                + " | collH="
                + target.isCollidedHorizontally
                + " | collV="
                + target.isCollidedVertically
                + " | dim="
                + target.dimension
                + " | mort="
                + target.isDead);

        int x = MathHelper.floor_double(target.posX);
        int z = MathHelper.floor_double(target.posZ);
        int eyeY = MathHelper.floor_double(target.posY + target.getEyeHeight());
        int feetY = MathHelper.floor_double(target.posY);
        lines.add(
            "  œil=" + blockName(target.worldObj, x, eyeY, z) + " | pieds=" + blockName(target.worldObj, x, feetY, z));
        lines.add("  boîte=" + target.boundingBox);
        return lines;
    }

    /** Description courte d'un bloc, pour le chat. */
    private static String blockName(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block.getUnlocalizedName() + "[id="
            + Block.getIdFromBlock(block)
            + ",meta="
            + world.getBlockMetadata(x, y, z)
            + "]";
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.3f", Double.valueOf(value));
    }

    private static String fmt(float value) {
        return String.format(Locale.ROOT, "%.2f", Float.valueOf(value));
    }
}
