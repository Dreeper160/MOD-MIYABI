package com.miyabi.companions.entity.ai;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.AxisAlignedBB;

import com.miyabi.companions.entity.EntityCompanion;

/**
 * Fuit la créature hostile la plus proche.
 *
 * <p>
 * Le danger est détecté <b>ici</b>, dans le monde, et non dans le directeur : celui-ci ne reçoit
 * qu'un booléen aplati. La tâche choisit donc sa cible elle-même, ce qui la rend autonome même si
 * l'intention `FLEE` a été installée pour une autre raison.
 * </p>
 *
 * <p>
 * Trois distances : détection à {@value #DANGER_RADIUS_BLOCKS} blocs, fuite de
 * {@value #ESCAPE_DISTANCE_BLOCKS} blocs dans la direction opposée, arrêt à
 * {@value #STOP_DISTANCE_BLOCKS} blocs. Le chemin est recalculé toutes les
 * {@value #REPATH_INTERVAL_TICKS} ticks seulement : une fuite dure quelques secondes, recalculer
 * chaque tick coûterait vingt fois plus cher pour un trajet presque identique.
 * </p>
 *
 * <p>
 * Seules les créatures {@link IMob} comptent : un mouton ou un villageois ne doit pas faire fuir un
 * compagnon. Aucun chunk n'est chargé : le point de fuite est vérifié par {@code blockExists} avant
 * tout calcul de chemin, comme pour les autres tâches.
 * </p>
 */
public class EntityAIFleeDanger extends EntityAIBase {

    /** Rayon de détection d'une créature hostile, en blocs. */
    public static final double DANGER_RADIUS_BLOCKS = 12.0D;

    /** Distance de retrait visée, en blocs. */
    private static final double ESCAPE_DISTANCE_BLOCKS = 10.0D;

    /** Distance au-delà de laquelle la fuite s'arrête, en blocs. */
    private static final double STOP_DISTANCE_BLOCKS = 20.0D;

    /** Intervalle de recalcul du chemin, en ticks. */
    private static final int REPATH_INTERVAL_TICKS = 10;

    private final EntityCompanion companion;
    private final double speed;

    private EntityLivingBase threat;
    private int repathCooldown;

    public EntityAIFleeDanger(EntityCompanion companion, double speed) {
        this.companion = companion;
        this.speed = speed;
        setMutexBits(1); // MOVE
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase found = nearestThreat();
        if (found == null) {
            return false;
        }
        this.threat = found;
        return true;
    }

    @Override
    public boolean continueExecuting() {
        if (this.threat == null || !this.threat.isEntityAlive()) {
            return false;
        }
        if (this.threat.dimension != this.companion.dimension) {
            return false;
        }
        return this.companion.getDistanceSqToEntity(this.threat) <= STOP_DISTANCE_BLOCKS * STOP_DISTANCE_BLOCKS;
    }

    @Override
    public void startExecuting() {
        this.repathCooldown = 0;
        flee();
    }

    @Override
    public void updateTask() {
        if (--this.repathCooldown > 0) {
            return;
        }
        this.repathCooldown = REPATH_INTERVAL_TICKS;
        flee();
    }

    @Override
    public void resetTask() {
        this.threat = null;
        this.companion.getNavigator()
            .clearPathEntity();
    }

    /** Recalcule un point opposé à la menace et demande le chemin. */
    private void flee() {
        if (this.threat == null) {
            return;
        }
        double dx = this.companion.posX - this.threat.posX;
        double dz = this.companion.posZ - this.threat.posZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.01D) {
            // Menace à la même position : direction arbitraire mais déterministe.
            dx = 1.0D;
            dz = 0.0D;
            length = 1.0D;
        }
        double targetX = this.companion.posX + dx / length * ESCAPE_DISTANCE_BLOCKS;
        double targetZ = this.companion.posZ + dz / length * ESCAPE_DISTANCE_BLOCKS;
        if (!this.companion.worldObj
            .blockExists((int) Math.floor(targetX), (int) Math.floor(this.companion.posY), (int) Math.floor(targetZ))) {
            this.companion.getNavigator()
                .clearPathEntity();
            return;
        }
        this.companion.getNavigator()
            .tryMoveToXYZ(targetX, this.companion.posY, targetZ, this.speed);
    }

    /** Créature hostile la plus proche, ou {@code null}. */
    @SuppressWarnings("unchecked")
    private EntityLivingBase nearestThreat() {
        AxisAlignedBB box = this.companion.boundingBox.expand(DANGER_RADIUS_BLOCKS, 4.0D, DANGER_RADIUS_BLOCKS);
        List<IMob> mobs = this.companion.worldObj.getEntitiesWithinAABB(IMob.class, box);
        EntityLivingBase nearest = null;
        double best = Double.MAX_VALUE;
        for (IMob mob : mobs) {
            if (!(mob instanceof EntityLivingBase)) {
                continue;
            }
            EntityLivingBase living = (EntityLivingBase) mob;
            if (!living.isEntityAlive()) {
                continue;
            }
            double distanceSq = this.companion.getDistanceSqToEntity(living);
            if (distanceSq < best) {
                best = distanceSq;
                nearest = living;
            }
        }
        return nearest;
    }
}
