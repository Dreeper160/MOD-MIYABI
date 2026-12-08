package com.miyabi.companions.sim.danger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.Test;

import com.miyabi.companions.sim.scheduler.LodTier;

public class DangerSensorTest {

    private static final UUID A = new UUID(0L, 1L);
    private static final UUID B = new UUID(0L, 2L);
    private static final UUID C = new UUID(0L, 3L);
    private static final UUID D = new UUID(0L, 4L);
    private static final UUID E = new UUID(0L, 5L);
    private static final UUID F = new UUID(0L, 6L);

    @Test
    public void scansAtMostFourCompanionsPerTick() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Arrays.asList(A, B, C, D, E, F), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);

        assertEquals(DangerSensor.MAX_SCANS_PER_TICK, scans[0]);
        assertEquals(DangerSensor.Status.SAFE, sensor.status(A, 1L));
        assertEquals(DangerSensor.Status.UNKNOWN, sensor.status(E, 1L));
    }

    @Test
    public void nextTickFinishesTheRemainingCompanions() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Arrays.asList(A, B, C, D, E, F), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);
        sensor.tick(2L, Arrays.asList(A, B, C, D, E, F), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);

        assertEquals(6, scans[0]);
        assertEquals(DangerSensor.Status.SAFE, sensor.status(F, 2L));
    }

    @Test
    public void snapshotExpiresAfterTheIntervalPlusSlack() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);

        assertEquals(
            DangerSensor.Status.SAFE,
            sensor.status(A, 1L + DangerSensor.FULL_INTERVAL_TICKS + DangerSensor.EXPIRY_SLACK_TICKS));
        assertEquals(
            DangerSensor.Status.UNKNOWN,
            sensor.status(A, 2L + DangerSensor.FULL_INTERVAL_TICKS + DangerSensor.EXPIRY_SLACK_TICKS));
    }

    @Test
    public void dangerSnapshotCarriesTheNearestDistance() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.FULL), result(scans, true, 9.0D), () -> 0L);

        assertEquals(DangerSensor.Status.DANGER, sensor.status(A, 1L));
        assertTrue(
            sensor.snapshot(A)
                .isDanger());
        assertEquals(
            9.0D,
            sensor.snapshot(A)
                .getDistanceSq(),
            0.0D);
    }

    @Test
    public void aStaleDangerStaysConservative() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.FULL), result(scans, true, 4.0D), () -> 0L);

        long stale = 2L + DangerSensor.FULL_INTERVAL_TICKS + DangerSensor.EXPIRY_SLACK_TICKS;
        assertEquals(DangerSensor.Status.DANGER, sensor.status(A, stale));
    }

    @Test
    public void sixtyFourProfilesKeepTheThreatVisibleDespiteTheScanCap() {
        List<UUID> subjects = new ArrayList<>(64);
        for (int i = 0; i < 64; i++) {
            subjects.add(new UUID(0L, i + 1L));
        }
        UUID target = subjects.get(0);
        DangerSensor sensor = new DangerSensor();
        int[] targetScans = new int[1];

        java.util.function.Function<UUID, DangerSensor.ScanResult> scanner = profileUuid -> {
            if (profileUuid.equals(target)) {
                targetScans[0]++;
                return new DangerSensor.ScanResult(true, 4.0D);
            }
            return new DangerSensor.ScanResult(false, 100.0D);
        };

        // Le premier tick scanne les quatre premiers profils ; le curseur met 16 ticks à revenir
        // sur la cible, alors que son snapshot expire au tick 11.
        sensor.tick(1L, subjects, lod(LodTier.FULL), scanner, () -> 0L);
        for (long tick = 2L; tick <= 16L; tick++) {
            sensor.tick(tick, subjects, lod(LodTier.FULL), scanner, () -> 0L);
        }

        assertEquals(1, targetScans[0]);
        assertEquals(DangerSensor.Status.DANGER, sensor.status(target, 16L));
        assertEquals(DangerDecision.Action.INSTALL_FLEE, DangerDecision.choose(sensor.status(target, 16L), false));
    }

    @Test
    public void quotaStopsTheServiceAfterOneExpensiveScan() {
        DangerSensor sensor = new DangerSensor();
        AtomicLong nanos = new AtomicLong();
        int[] scans = new int[1];
        DangerSensor.ScanResult safe = new DangerSensor.ScanResult(false, 100.0D);

        sensor.tick(1L, Arrays.asList(A, B, C, D), lod(LodTier.FULL), profileUuid -> {
            scans[0]++;
            nanos.addAndGet(200_000L);
            return safe;
        }, nanos::get);

        assertEquals(1, scans[0]);
    }

    @Test
    public void nearCompanionsAreScannedLessOften() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.NEAR), result(scans, false, 100.0D), () -> 0L);
        sensor.tick(5L, Collections.singletonList(A), lod(LodTier.NEAR), result(scans, false, 100.0D), () -> 0L);
        assertEquals(1, scans[0]);

        sensor.tick(
            1L + DangerSensor.NEAR_INTERVAL_TICKS,
            Collections.singletonList(A),
            lod(LodTier.NEAR),
            result(scans, false, 100.0D),
            () -> 0L);
        assertEquals(2, scans[0]);
    }

    @Test
    public void dormantCompanionsAreNotScannedAndAbsentResultsClearTheSnapshot() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.DORMANT), result(scans, true, 4.0D), () -> 0L);
        assertEquals(0, scans[0]);

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.FULL), result(scans, true, 4.0D), () -> 0L);
        assertEquals(DangerSensor.Status.DANGER, sensor.status(A, 1L));

        sensor.tick(6L, Collections.singletonList(A), lod(LodTier.FULL), profileUuid -> {
            scans[0]++;
            return null;
        }, () -> 0L);
        assertEquals(DangerSensor.Status.UNKNOWN, sensor.status(A, 6L));
        assertNull(sensor.snapshot(A));
    }

    @Test
    public void retainForgetsProfilesThatNoLongerExist() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Arrays.asList(A, B), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);
        sensor.retain(Collections.singletonList(A));

        assertNull(sensor.snapshot(B));
        assertEquals(DangerSensor.Status.SAFE, sensor.status(A, 1L));
        assertEquals(DangerSensor.Status.UNKNOWN, sensor.status(B, 1L));
    }

    private static java.util.function.Function<UUID, LodTier> lod(LodTier tier) {
        return profileUuid -> tier;
    }

    private static java.util.function.Function<UUID, DangerSensor.ScanResult> result(int[] scans, boolean danger,
        double distanceSq) {
        DangerSensor.ScanResult result = new DangerSensor.ScanResult(danger, distanceSq);
        return profileUuid -> {
            scans[0]++;
            return result;
        };
    }

}
