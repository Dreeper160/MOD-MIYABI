package com.miyabi.companions.entity.ai;

import net.minecraft.entity.ai.EntityAIBase;

import com.miyabi.companions.entity.EntityCompanion;

/**
 * Va vers un point fixe : « venir » et « rentrer au foyer ».
 *
 * <p>
 * La cible est fournie par l'exécuteur ({@link #setTarget(int, int, int)}) ; la tâche ne décide
 * jamais <b>où</b> aller, seulement <b>comment</b> y aller. C'est ce qui permet de réutiliser la même
 * tâche pour deux ordres différents.
 * </p>
 *
 * <p>
 * Deux garde-fous : arrêt à {@value #ARRIVAL_BLOCKS} blocs (on ne cherche pas à se superposer au
 * point) et abandon après {@value #TIMEOUT_TICKS} ticks (30 s) — un chemin impossible doit échouer
 * proprement, pas tourner indéfiniment.
 * </p>
 */
public class EntityAIGoToPoint extends EntityAIBase {

    private static final double ARRIVAL_BLOCKS = 2.0D;
    private static final int TIMEOUT_TICKS = 600;
    private static final int REPATH_INTERVAL_TICKS = 20;

    private final EntityCompanion companion;
    private final double speed;

    private int targetX;
    private int targetY;
    private int targetZ;
    private boolean hasTarget;
    private int ticks;
    private int repathCooldown;

    public EntityAIGoToPoint(EntityCompanion companion, double speed) {
        this.companion = companion;
        this.speed = speed;
        setMutexBits(1); // MOVE
    }

    /** Fixe la cible ; elle reste valable jusqu'à l'arrivée, l'abandon ou un nouvel appel. */
    public void setTarget(int x, int y, int z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.hasTarget = true;
    }

    /** Oublie la cible (ordre remplacé). */
    public void clearTarget() {
        this.hasTarget = false;
    }

    /**
     * Vrai si la cible est encore armée. L'exécuteur s'en sert pour savoir s'il peut installer la
     * tâche : {@link #resetTask()} efface la cible, et une cible effacée ne doit pas être réarmée
     * sans nouvel ordre.
     */

    public boolean hasTarget() {
        return this.hasTarget;
    }

    @Override
    public boolean shouldExecute() {
        return this.hasTarget && distanceSqToTarget() > ARRIVAL_BLOCKS * ARRIVAL_BLOCKS;
    }

    @Override
    public boolean continueExecuting() {
        return this.hasTarget && this.ticks < TIMEOUT_TICKS && distanceSqToTarget() > ARRIVAL_BLOCKS * ARRIVAL_BLOCKS;
    }

    @Override
    public void startExecuting() {
        this.ticks = 0;
        this.repathCooldown = 0;
        navigate();
    }

    @Override
    public void updateTask() {
        this.ticks++;
        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = REPATH_INTERVAL_TICKS;
        navigate();
    }

    @Override
    public void resetTask() {
        this.hasTarget = false;
        this.companion.getNavigator()
            .clearPathEntity();
    }

    private void navigate() {
        // En 1.7.10, le calcul de chemin lit les blocs via World.getBlock, qui charge le chunk
        // manquant. On refuse donc de naviguer vers un chunk non chargé : le compagnon attend sur
        // place, et l'ordre finira par expirer au lieu de générer du terrain.
        if (!this.companion.worldObj.blockExists(this.targetX, this.targetY, this.targetZ)) {
            this.companion.getNavigator()
                .clearPathEntity();
            return;
        }
        // Mesure sans coût hors fenêtre : beginNanos et end testent un booléen et n'allouent rien.
        long start = PathfindingStats.INSTANCE.beginNanos();
        this.companion.getNavigator()
            .tryMoveToXYZ(this.targetX + 0.5D, this.targetY, this.targetZ + 0.5D, this.speed);
        PathfindingStats.INSTANCE.end(start);
    }

    private double distanceSqToTarget() {
        return this.companion.getDistanceSq(this.targetX + 0.5D, this.targetY, this.targetZ + 0.5D);
    }
}
