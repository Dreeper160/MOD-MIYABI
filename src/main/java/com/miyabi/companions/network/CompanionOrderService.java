package com.miyabi.companions.network;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import com.miyabi.companions.MiyabiCompanions;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.lifecycle.CompanionLifecycleHandler;
import com.miyabi.companions.sim.intent.ArbitrationResult;
import com.miyabi.companions.sim.intent.IntentArbiter;

/**
 * Application serveur d'un ordre, partagée par le réseau et la commande de test.
 *
 * <p>
 * Le paquet client et {@code /miyabi order} doivent produire exactement les mêmes contrôles et le
 * même effet ; sans ce point unique, la commande de test pourrait accepter ce que le réseau refuse,
 * et la campagne de tests ne prouverait plus rien sur le chemin réel.
 * </p>
 *
 * <p>
 * À appeler sur le thread serveur uniquement. Aucune référence cliente, aucune exception sur une
 * donnée invalide : le résultat est toujours un {@link AckCode}.
 * </p>
 */
public final class CompanionOrderService {

    private CompanionOrderService() {
        // Classe utilitaire.
    }

    /**
     * Valide puis installe un ordre pour un joueur.
     *
     * @param hasPosition vrai si l'ordre porte une cible ; les coordonnées sont alors vérifiées
     * @return le code d'acquittement, {@link AckCode#OK} seulement si l'intention est installée
     */
    public static AckCode submit(EntityPlayerMP player, UUID profileUuid, CompanionCommandType type,
        boolean hasPosition, int x, int y, int z) {
        if (player == null || profileUuid == null || type == null) {
            return AckCode.INVALID;
        }
        // Le joueur a pu se déconnecter entre la réception et ce tick.
        if (player.playerNetServerHandler == null || player.worldObj == null || player.isDead) {
            return AckCode.INVALID;
        }

        long worldTick = player.worldObj.getTotalWorldTime();
        CommandChecks checks = new CommandChecks();
        applyServerChecks(checks, player, profileUuid, hasPosition, x, y, z, worldTick);

        AckCode code = CommandValidator.validate(checks);
        if (code == AckCode.OK) {
            code = installOrder(profileUuid, type, worldTick);
        }
        if (code == AckCode.OK) {
            CompanionNetwork.cooldowns()
                .mark(profileUuid, worldTick);
        } else {
            MiyabiCompanions.LOG
                .debug("[NET] Ordre refuse (" + code.name() + ") pour " + player.getCommandSenderName());
        }
        return code;
    }

    /**
     * Vérifications qui ont besoin du monde : existence, propriété, dimension, distance, chunk,
     * intervalle. L'ordre des affectations n'a pas d'importance : c'est
     * {@link CommandValidator} qui décide quel refus prime.
     */
    private static void applyServerChecks(CommandChecks checks, EntityPlayerMP player, UUID profileUuid,
        boolean hasPosition, int x, int y, int z, long worldTick) {
        MinecraftServer server = MinecraftServer.getServer();
        EntityCompanion companion = server == null ? null
            : CompanionLifecycleHandler.INSTANCE.findLoadedEntity(server, profileUuid);

        boolean alive = companion != null && !companion.isDead && companion.isEntityAlive();
        checks.entityFound(alive);
        if (!alive) {
            return;
        }

        UUID ownerUuid = companion.getOwnerUuid();
        checks.ownerMatches(ownerUuid != null && ownerUuid.equals(player.getUniqueID()));
        checks.sameDimension(companion.dimension == player.dimension);
        checks.withinRange(
            companion.getDistanceSqToEntity(player)
                <= MessageCompanionCommand.MAX_COMMAND_DISTANCE * MessageCompanionCommand.MAX_COMMAND_DISTANCE);
        checks.chunkLoaded(!hasPosition || player.worldObj.blockExists(x, y, z));
        checks.cooldownReady(
            CompanionNetwork.cooldowns()
                .isReady(profileUuid, worldTick));
    }

    /**
     * Traduit un ordre validé en intention.
     *
     * <p>
     * L'arbitre peut encore le refuser : un réflexe en cours rend le compagnon indisponible
     * ({@link AckCode#BUSY}). L'ordre est alors mémorisé par l'arbitre et s'appliquera à la fin du
     * réflexe, sauf si un ordre plus récent le remplace ; le gardien n'a donc pas besoin de le
     * répéter, le répéter reste sans danger.
     * </p>
     */
    private static AckCode installOrder(UUID profileUuid, CompanionCommandType type, long worldTick) {
        ArbitrationResult result = IntentArbiter.INSTANCE.submitOrder(profileUuid, type.toIntent(), worldTick);
        if (result == ArbitrationResult.REFUSED_BUSY) {
            // L'ordre n'est pas installé, mais l'arbitre le garde pour la fin du réflexe : la trace
            // le dit, sinon un ordre appliqué plus tard semblerait sortir de nulle part.
            MiyabiCompanions.LOG.debug(
                "[INTENT] " + type.toIntent()
                    .name() + " memorise pendant un reflexe (profil " + profileUuid + ")");
            return AckCode.BUSY;
        }
        if (result != ArbitrationResult.ACCEPTED) {
            return AckCode.DENIED;
        }
        // Trace de décision (P4a-02) : une ligne par ordre accepté, sans coût mesurable.
        MiyabiCompanions.LOG.info(
            "[INTENT] " + type.toIntent()
                .name() + " installe a " + worldTick + " (profil " + profileUuid + ")");
        return AckCode.OK;
    }
}
