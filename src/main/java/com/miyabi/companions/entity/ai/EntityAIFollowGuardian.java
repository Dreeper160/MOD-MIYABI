package com.miyabi.companions.entity.ai;

import java.util.UUID;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

import com.miyabi.companions.entity.EntityCompanion;

/**
 * Suit le gardien tant qu'il reste à portée.
 *
 * <p>
 * Trois distances, volontairement distinctes :
 * </p>
 * <ul>
 * <li>{@value #START_DISTANCE_BLOCKS} blocs : en deçà, inutile de démarrer (évite le sur-place) ;</li>
 * <li>{@value #STOP_DISTANCE_BLOCKS} blocs : en deçà, la tâche s'arrête ;</li>
 * <li>{@value #MAX_DISTANCE_BLOCKS} blocs : au-delà, la tâche s'arrête aussi — un chemin de 200 blocs
 * n'est pas une poursuite, c'est un calcul coûteux qui échouera.</li>
 * </ul>
 *
 * <p>
 * Le chemin est recalculé toutes les {@value #REPATH_INTERVAL_TICKS} ticks seulement, et uniquement
 * si le gardien s'est éloigné : recalculer chaque tick coûterait 20 fois plus cher pour un résultat
 * identique.
 * </p>
 */
public class EntityAIFollowGuardian extends EntityAIBase {

    private static final double START_DISTANCE_BLOCKS = 6.0D;
    private static final double STOP_DISTANCE_BLOCKS = 3.0D;
    /**
     * Doit rester égal à {@code MessageCompanionCommand.MAX_COMMAND_DISTANCE} (48) : un ordre
     * accepté par le réseau doit produire un déplacement, pas un acquittement sans effet.
     */
    private static final double MAX_DISTANCE_BLOCKS = 48.0D;
    private static final int REPATH_INTERVAL_TICKS = 20;
    private static final double REPATH_DISTANCE_SQ = 16.0D;

    private final EntityCompanion companion;
    private final double speed;

    private EntityPlayer guardian;
    private int repathCooldown;

    public EntityAIFollowGuardian(EntityCompanion companion, double speed) {
        this.companion = companion;
        this.speed = speed;
        setMutexBits(1); // MOVE
    }

    @Override
    public boolean shouldExecute() {
        EntityPlayer candidate = findGuardian();
        if (candidate == null) {
            return false;
        }
        double distanceSq = this.companion.getDistanceSqToEntity(candidate);
        if (distanceSq <= START_DISTANCE_BLOCKS * START_DISTANCE_BLOCKS
            || distanceSq > MAX_DISTANCE_BLOCKS * MAX_DISTANCE_BLOCKS) {
            return false;
        }
        this.guardian = candidate;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        if (this.guardian == null || !this.guardian.isEntityAlive()) {
            return false;
        }
        if (this.guardian.dimension != this.companion.dimension) {
            return false;
        }
        double distanceSq = this.companion.getDistanceSqToEntity(this.guardian);
        return distanceSq > STOP_DISTANCE_BLOCKS * STOP_DISTANCE_BLOCKS
            && distanceSq <= MAX_DISTANCE_BLOCKS * MAX_DISTANCE_BLOCKS;
    }

    @Override
    public void startExecuting() {
        this.repathCooldown = 0;
        navigate();
    }

    @Override
    public void resetTask() {
        this.guardian = null;
        this.companion.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void updateTask() {
        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = REPATH_INTERVAL_TICKS;
        if (this.companion.getDistanceSqToEntity(this.guardian) > REPATH_DISTANCE_SQ) {
            navigate();
        }
    }

    private void navigate() {
        // Même garde que pour un point fixe : pas de calcul de chemin vers un chunk non chargé.
        if (!this.companion.worldObj.blockExists(
            (int) Math.floor(this.guardian.posX),
            (int) Math.floor(this.guardian.posY),
            (int) Math.floor(this.guardian.posZ))) {
            this.companion.getNavigator()
                .clearPathEntity();
            return;
        }
        long start = PathfindingStats.INSTANCE.beginNanos();
        this.companion.getNavigator()
            .tryMoveToEntityLiving(this.guardian, this.speed);
        PathfindingStats.INSTANCE.end(start);
    }

    private EntityPlayer findGuardian() {
        UUID ownerUuid = this.companion.getOwnerUuid();
        if (ownerUuid == null || this.companion.worldObj == null) {
            return null;
        }
        // func_152378_a = getPlayerEntityByUUID, non mappé dans cette distribution.
        EntityPlayer player = this.companion.worldObj.func_152378_a(ownerUuid);
        if (player == null || player.dimension != this.companion.dimension) {
            return null;
        }
        return player;
    }
}
