package com.miyabi.companions.entity.ai;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.AxisAlignedBB;

import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.sim.danger.DangerSensor;

/**
 * Fuit la créature hostile la plus proche.
 *
 * <p>
 * En jeu, la cible vient du snapshot du {@link DangerSensor} : la tâche ne balaie pas les entités.
 * La décision et l'IA lisent donc le même résultat, et un compagnon qui fuit ne déclenche aucun
 * second scan. Le constructeur à deux arguments garde un scan de secours pour un appel direct hors
 * du flux normal ; ce chemin n'est pas utilisé par {@code BehaviorExecutor}.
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
    private final Supplier<DangerSensor.Snapshot> snapshotSource;

    /** Menace du chemin de secours ; {@code null} quand la cible vient du senseur. */
    private EntityLivingBase threat;
    private boolean sensorBacked;
    private double threatX;
    private double threatY;
    private double threatZ;
    private int repathCooldown;

    /** Chemin de secours : appel direct sans senseur, avec un scan à l'installation. */
    public EntityAIFleeDanger(EntityCompanion companion, double speed) {
        this(companion, speed, null);
    }

    EntityAIFleeDanger(EntityCompanion companion, double speed, Supplier<DangerSensor.Snapshot> snapshotSource) {
        this.companion = companion;
        this.speed = speed;
        this.snapshotSource = snapshotSource;
        setMutexBits(1); // MOVE
    }

    @Override
    public boolean shouldExecute() {
        if (this.snapshotSource != null) {
            DangerSensor.Snapshot snapshot = this.snapshotSource.get();
            if (snapshot == null || !snapshot.isDanger() || !snapshot.hasThreatPosition()) {
                return false;
            }
            this.sensorBacked = true;
            this.threat = null;
            setThreatPosition(snapshot);
            return true;
        }

        EntityLivingBase found = nearestThreat();
        if (found == null) {
            return false;
        }
        this.sensorBacked = false;
        this.threat = found;
        setThreatPosition(found);
        return true;
    }

    @Override
    public boolean continueExecuting() {
        if (this.sensorBacked) {
            DangerSensor.Snapshot snapshot = this.snapshotSource == null ? null : this.snapshotSource.get();
            if (snapshot == null || !snapshot.isDanger() || !snapshot.hasThreatPosition()) {
                return false;
            }
            setThreatPosition(snapshot);
            return distanceSqToThreat() <= STOP_DISTANCE_BLOCKS * STOP_DISTANCE_BLOCKS;
        }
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
        this.sensorBacked = false;
        this.threatX = 0.0D;
        this.threatY = 0.0D;
        this.threatZ = 0.0D;
        this.companion.getNavigator()
            .clearPathEntity();
    }

    /** Recalcule un point opposé à la menace et demande le chemin. */
    private void flee() {
        if (Double.isNaN(this.threatX) || Double.isNaN(this.threatZ)) {
            return;
        }
        double dx = this.companion.posX - this.threatX;
        double dz = this.companion.posZ - this.threatZ;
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

    private void setThreatPosition(DangerSensor.Snapshot snapshot) {
        this.threatX = snapshot.getThreatX();
        this.threatY = snapshot.getThreatY();
        this.threatZ = snapshot.getThreatZ();
    }

    private void setThreatPosition(EntityLivingBase living) {
        this.threatX = living.posX;
        this.threatY = living.posY;
        this.threatZ = living.posZ;
    }

    private double distanceSqToThreat() {
        return this.companion.getDistanceSq(this.threatX, this.threatY, this.threatZ);
    }

    /** Chemin de secours uniquement : aucun snapshot n'est disponible. */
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
