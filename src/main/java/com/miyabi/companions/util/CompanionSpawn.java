package com.miyabi.companions.util;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.persistence.CompanionWorldData;

/**
 * Création d'un compagnon pour un joueur, partagée par l'objet et la commande.
 *
 * <p>
 * Le spawn doit être décidé par le côté qui fait autorité sur le monde. Cette classe ne vérifie
 * donc pas le côté : c'est à l'appelant de ne l'invoquer que côté serveur ({@code !world.isRemote}),
 * faute de quoi l'entité serait créée deux fois.
 * </p>
 *
 * <p>
 * Depuis le Lot 3, une création crée d'abord un {@link CompanionProfile} dans les données de
 * l'Overworld, puis l'entité qui le référence. Sans ce profil, l'entité serait retirée par le
 * protocole I2 après son délai de grâce.
 * </p>
 */
public final class CompanionSpawn {

    /** Distance devant le joueur, en blocs. */
    private static final double DISTANCE = 1.5D;

    private CompanionSpawn() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Fait apparaître un compagnon devant le joueur, crée son profil et lui attribue ce joueur.
     *
     * @return l'entité créée, ou {@code null} si les données du monde ne permettent pas une création
     *         sûre (fichier illisible, serveur absent)
     */
    public static EntityCompanion spawnFor(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return null;
        }

        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            MiyabiCompanions.LOG.error("Miyabi Companions : serveur absent, création impossible.");
            return null;
        }
        WorldServer overworld = server.worldServerForDimension(0);
        if (overworld == null) {
            MiyabiCompanions.LOG.error("Miyabi Companions : Overworld absent, création impossible.");
            return null;
        }

        CompanionWorldData data;
        try {
            data = CompanionWorldData.get(overworld);
        } catch (RuntimeException e) {
            MiyabiCompanions.LOG.error("Miyabi Companions : données du monde indisponibles.", e);
            return null;
        }
        if (!data.isSafeToWrite()) {
            MiyabiCompanions.LOG.error(
                "Miyabi Companions : fichier de profils illisible ; création refusée pour ne pas "
                    + "perdre les données existantes.");
            return null;
        }

        World world = player.worldObj;
        int dimension = world.provider.dimensionId;

        // Convention de yaw de Minecraft : l'avant vaut (-sin(yaw), cos(yaw)).
        double yawRadians = player.rotationYaw * Math.PI / 180.0D;
        double x = player.posX - Math.sin(yawRadians) * DISTANCE;
        double z = player.posZ + Math.cos(yawRadians) * DISTANCE;

        CompanionProfile profile = new CompanionProfile(UUID.randomUUID());
        profile.setOwnerUuid(player.getUniqueID());
        profile.setHome(
            dimension,
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.posY),
            MathHelper.floor_double(player.posZ));
        profile.setLastKnown(
            dimension,
            MathHelper.floor_double(x),
            MathHelper.floor_double(player.posY),
            MathHelper.floor_double(z),
            player.rotationYaw);

        if (!data.add(profile)) {
            MiyabiCompanions.LOG.error("Miyabi Companions : collision d'UUID lors de la création du profil.");
            return null;
        }

        try {
            EntityCompanion companion = spawnFromProfile(profile, world);
            if (companion == null) {
                data.remove(profile.getUuid());
            }
            return companion;
        } catch (RuntimeException e) {
            data.remove(profile.getUuid());
            throw e;
        }
    }

    /**
     * Ajoute au monde l'entité projection d'un profil existant.
     *
     * <p>
     * Cette méthode ne crée aucun profil et ne décide pas de la réconciliation : elle est utilisée
     * par le coordinateur après que la file a confirmé qu'aucune entité vivante ne porte déjà cet
     * UUID.
     * </p>
     *
     * @return l'entité ajoutée, ou {@code null} sur un monde client
     */
    public static EntityCompanion spawnFromProfile(CompanionProfile profile, World world) {
        if (profile == null || world == null || world.isRemote) {
            return null;
        }

        EntityCompanion companion = new EntityCompanion(world);
        companion.setProfileUuid(profile.getUuid());
        companion.setOwnerUuid(profile.getOwnerUuid());
        companion.setName(profile.getName());
        companion.setVariant(profile.getVariant());
        companion.setLocationAndAngles(
            profile.getLastKnownX() + 0.5D,
            profile.getLastKnownY(),
            profile.getLastKnownZ() + 0.5D,
            profile.getLastKnownYaw(),
            0.0F);

        world.spawnEntityInWorld(companion);
        return companion;
    }
}
