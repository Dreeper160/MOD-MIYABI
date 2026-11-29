package com.miyabi.companions.command;

import java.util.List;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.util.CompanionSpawn;

/**
 * Commande {@code /miyabi}, réservée aux OP (niveau 2).
 *
 * <p>
 * Sous-commandes :
 * </p>
 * <ul>
 * <li>{@code spawn [joueur]} : invoque un compagnon devant le joueur ;</li>
 * <li>{@code despawn [rayon]} : retire les compagnons autour de l'expéditeur (16 blocs par défaut,
 * 128 au maximum). Nécessaire car, en 1.7.10, {@code /kill} ignore ses arguments et ne tue que
 * l'expéditeur : les sélecteurs {@code @e} n'existent qu'à partir de 1.8.</li>
 * </ul>
 *
 * <p>
 * Contrairement à {@code /summon} en 1.7.10, la commande implémente
 * {@link #addTabCompletionOptions}.
 * </p>
 */
public class CommandMiyabi extends CommandBase {

    /** Sous-commande d'invocation. */
    private static final String SUB_SPAWN = "spawn";

    /** Sous-commande de retrait. */
    private static final String SUB_DESPAWN = "despawn";

    /** Rayon appliqué quand l'argument est omis. */
    private static final int DEFAULT_RADIUS = 16;

    /** Plafond du rayon, pour éviter un balayage déraisonnable. */
    private static final int MAX_RADIUS = 128;

    @Override
    public String getCommandName() {
        return "miyabi";
    }

    @Override
    public int getRequiredPermissionLevel() {
        // 2 = OP : la commande crée ou retire des entités, donc elle modifie le monde.
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/miyabi <" + SUB_SPAWN + " [joueur] | " + SUB_DESPAWN + " [rayon]>";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        if (SUB_SPAWN.equalsIgnoreCase(args[0])) {
            spawn(sender, args);
        } else if (SUB_DESPAWN.equalsIgnoreCase(args[0])) {
            int radius = args.length >= 2 ? parseIntBounded(sender, args[1], 1, MAX_RADIUS) : DEFAULT_RADIUS;
            despawn(sender, radius);
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    /** {@code /miyabi spawn [joueur]} */
    private void spawn(ICommandSender sender, String[] args) {
        EntityPlayer target;
        if (args.length >= 2) {
            // getPlayer() lève une CommandException si le nom est inconnu ou ambigu.
            target = getPlayer(sender, args[1]);
        } else if (sender instanceof EntityPlayer) {
            target = (EntityPlayer) sender;
        } else {
            // Console : pas de position ni de monde propre, il faut nommer un joueur.
            throw new WrongUsageException(getCommandUsage(sender));
        }

        CompanionSpawn.spawnFor(target);
        sender.addChatMessage(
            new ChatComponentText("Miyabi Companions : compagnon invoqué pour " + target.getCommandSenderName()));
    }

    /**
     * {@code /miyabi despawn [rayon]}
     *
     * <p>
     * {@code getEntitiesWithinAABB} filtre déjà sur la classe : aucune autre entité n'est touchée.
     * {@code setDead()} retire immédiatement l'entité, côté serveur, et le client reçoit le paquet
     * de destruction correspondant.
     * </p>
     */
    private void despawn(ICommandSender sender, int radius) {
        ChunkCoordinates origin = sender.getPlayerCoordinates();
        World world = sender.getEntityWorld();

        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
            origin.posX - radius,
            origin.posY - radius,
            origin.posZ - radius,
            origin.posX + radius,
            origin.posY + radius,
            origin.posZ + radius);

        @SuppressWarnings("unchecked")
        List<EntityCompanion> companions = world.getEntitiesWithinAABB(EntityCompanion.class, box);

        int removed = 0;
        for (EntityCompanion companion : companions) {
            if (!companion.isDead) {
                companion.setDead();
                removed++;
            }
        }

        sender.addChatMessage(
            new ChatComponentText(
                "Miyabi Companions : " + removed + " compagnon(s) retiré(s) dans un rayon de " + radius + " blocs."));
    }

    /**
     * Complétion à la tabulation : sous-commande au premier argument, joueurs ou rayons ensuite.
     *
     * <p>
     * {@code getListOfStringsMatchingLastWord} compare le dernier mot saisi au début de chaque
     * candidat, sans tenir compte de la casse.
     * </p>
     */
    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, SUB_SPAWN, SUB_DESPAWN);
        }
        if (args.length == 2) {
            if (SUB_SPAWN.equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(
                    args,
                    MinecraftServer.getServer()
                        .getAllUsernames());
            }
            if (SUB_DESPAWN.equalsIgnoreCase(args[0])) {
                return getListOfStringsMatchingLastWord(args, "8", "16", "32", "64");
            }
        }
        return null;
    }
}
