package com.miyabi.companions.entity.ai;

import java.util.Random;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

import com.miyabi.companions.entity.EntityCompanion;

/**
 * Flâne autour d'un point d'ancrage, dans un rayon borné.
 *
 * <p>
 * L'ancre est capturée au démarrage de la tâche : le compagnon ne dérive donc pas, il tourne autour
 * d'un point fixe au lieu de s'éloigner progressivement. Le rayon de
 * {@value #RADIUS_BLOCKS} blocs respecte la limite du plan (16 blocs).
 * </p>
 *
 * <p>
 * Les destinations sont tirées depuis {@code world.rand} : aucun générateur parallèle, aucun état
 * supplémentaire. Une flânerie n'a pas besoin d'être reproductible — contrairement à une décision,
 * qui est testée.
 * </p>
 */
public class EntityAIWanderAroundAnchor extends EntityAIBase {

    private static final int RADIUS_BLOCKS = 16;
    private static final int MIN_DELAY_TICKS = 60;
    private static final int RANDOM_DELAY_TICKS = 60;

    private final EntityCompanion companion;
    private final double speed;

    private double anchorX;
    private double anchorY;
    private double anchorZ;
    private int cooldown;

    public EntityAIWanderAroundAnchor(EntityCompanion companion, double speed) {
        this.companion = companion;
        this.speed = speed;
        setMutexBits(1); // MOVE
    }

    @Override
    public boolean shouldExecute() {
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return true;
    }

    @Override
    public void startExecuting() {
        this.anchorX = this.companion.posX;
        this.anchorY = this.companion.posY;
        this.anchorZ = this.companion.posZ;
        this.cooldown = 0;
        this.companion.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void updateTask() {
        if (--this.cooldown > 0) {
            return;
        }
        Random random = this.companion.worldObj.rand;
        this.cooldown = MIN_DELAY_TICKS + random.nextInt(RANDOM_DELAY_TICKS);

        double targetX = this.anchorX + (random.nextDouble() * 2.0D - 1.0D) * RADIUS_BLOCKS;
        double targetZ = this.anchorZ + (random.nextDouble() * 2.0D - 1.0D) * RADIUS_BLOCKS;

        // Un calcul de chemin charge les chunks qu'il traverse : on ne flâne que dans du terrain
        // déjà chargé. Sinon on saute ce tour (le cooldown est déjà posé, on retentera).
        if (!this.companion.worldObj.blockExists(
            MathHelper.floor_double(targetX),
            MathHelper.floor_double(this.anchorY),
            MathHelper.floor_double(targetZ))) {
            return;
        }
        long start = PathfindingStats.INSTANCE.beginNanos();
        this.companion.getNavigator()
            .tryMoveToXYZ(targetX, this.anchorY, targetZ, this.speed);
        PathfindingStats.INSTANCE.end(start);
    }

    @Override
    public void resetTask() {
        this.companion.getNavigator()
            .clearPathEntity();
    }
}
