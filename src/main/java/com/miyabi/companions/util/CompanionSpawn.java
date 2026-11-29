package com.miyabi.companions.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.miyabi.companions.entity.EntityCompanion;

/**
 * Création d'un compagnon pour un joueur, partagée par l'objet et la commande.
 *
 * <p>
 * Le spawn doit être décidé par le côté qui fait autorité sur le monde. Cette classe ne vérifie
 * donc pas le côté : c'est à l'appelant de ne l'invoquer que côté serveur ({@code !world.isRemote}),
 * faute de quoi l'entité serait créée deux fois.
 * </p>
 */
public final class CompanionSpawn {

    /** Distance devant le joueur, en blocs. */
    private static final double DISTANCE = 1.5D;

    private CompanionSpawn() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Fait apparaître un compagnon devant le joueur et lui attribue ce joueur comme propriétaire.
     *
     * @return l'entité créée, déjà ajoutée au monde
     */
    public static EntityCompanion spawnFor(EntityPlayer player) {
        World world = player.worldObj;
        EntityCompanion companion = new EntityCompanion(world);
        companion.setOwnerUuid(player.getUniqueID());

        // Convention de yaw de Minecraft : l'avant vaut (-sin(yaw), cos(yaw)).
        double yawRadians = player.rotationYaw * Math.PI / 180.0D;
        double x = player.posX - Math.sin(yawRadians) * DISTANCE;
        double z = player.posZ + Math.cos(yawRadians) * DISTANCE;

        companion.setLocationAndAngles(x, player.posY, z, player.rotationYaw, 0.0F);
        world.spawnEntityInWorld(companion);
        return companion;
    }
}
