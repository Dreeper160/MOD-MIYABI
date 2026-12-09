package com.miyabi.companions.sim.danger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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
    public void dangerSnapshotCarriesTheNearestDistanceAndPosition() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Collections.singletonList(A), lod(LodTier.FULL), profileUuid -> {
            scans[0]++;
            return new DangerSensor.ScanResult(true, 9.0D, 3.0D, 64.0D, 4.0D, 1);
        }, () -> 0L);

        assertEquals(DangerSensor.Status.DANGER, sensor.status(A, 1L));
        DangerSensor.Snapshot snapshot = sensor.snapshot(A);
        assertTrue(snapshot.isDanger());
        assertEquals(9.0D, snapshot.getDistanceSq(), 0.0D);
        assertEquals(3.0D, snapshot.getThreatX(), 0.0D);
        assertEquals(64.0D, snapshot.getThreatY(), 0.0D);
        assertEquals(4.0D, snapshot.getThreatZ(), 0.0D);
        assertTrue(snapshot.hasThreatPosition());
    }

    @Test
    public void severalFleeConsumersReuseSnapshotsWithoutScanning() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(
            1L,
            Arrays.asList(A, B, C, D),
            lod(LodTier.FULL),
            result(scans, true, 4.0D, 4.0D, 64.0D, 5.0D),
            () -> 0L);
        assertEquals(
            4,
            sensor.stats()
                .scans());

        for (int i = 0; i < 100; i++) {
            assertNotNull(sensor.readSnapshot(A));
        }
        for (UUID profileUuid : Arrays.asList(A, B, C, D)) {
            assertNotNull(sensor.readSnapshot(profileUuid));
        }

        assertEquals(
            4,
            sensor.stats()
                .scans());
        assertEquals(
            4,
            sensor.stats()
                .cachedResults());
        assertEquals(
            104,
            sensor.stats()
                .reusedResults());
    }

    @Test
    public void countersReportScansEntitiesDurationCacheAndPeaks() {
        DangerSensor sensor = new DangerSensor();
        AtomicLong nanos = new AtomicLong();
        DangerSensor.ScanResult result = new DangerSensor.ScanResult(
            false,
            100.0D,
            Double.NaN,
            Double.NaN,
            Double.NaN,
            3);

        sensor.tick(1L, Arrays.asList(A, B, C, D), lod(LodTier.FULL), profileUuid -> {
            nanos.addAndGet(2_000L);
            return result;
        }, nanos::get);

        DangerSensor.Stats stats = sensor.stats();
        assertEquals(4, stats.scans());
        assertEquals(12, stats.entitiesExamined());
        assertEquals(4, stats.cachedResults());
        assertEquals(0, stats.reusedResults());
        assertEquals(2, stats.lastScanMicros());
        assertEquals(2, stats.maxScanMicros());
        assertEquals(4, stats.maxScansPerTick());
        assertEquals(3, stats.maxEntitiesPerScan());
        assertEquals(12, stats.maxEntitiesPerTick());

        assertNotNull(sensor.readSnapshot(A));
        sensor.status(B, 1L);
        assertEquals(
            2,
            sensor.stats()
                .reusedResults());
        assertEquals(
            4,
            sensor.stats()
                .scans());

        String[] lines = sensor.stats()
            .lines();
        assertEquals(3, lines.length);
        assertTrue(lines[0].contains("scans 4"));
        assertTrue(lines[1].contains("réutilisés 2"));
        assertTrue(lines[2].contains("4 scan(s)/tick"));

        sensor.resetCounters();
        assertEquals(
            0,
            sensor.stats()
                .scans());
        assertEquals(
            0,
            sensor.stats()
                .entitiesExamined());
        assertEquals(
            0,
            sensor.stats()
                .cachedResults());
        assertEquals(
            0,
            sensor.stats()
                .reusedResults());
        assertEquals(
            0,
            sensor.stats()
                .lastScanMicros());
        assertEquals(
            0,
            sensor.stats()
                .maxScansPerTick());
    }

    @Test
    public void repeatedTickDoesNotScanTheSameCompanionTwice() {
        DangerSensor sensor = new DangerSensor();
        int[] scans = new int[1];

        sensor.tick(1L, Arrays.asList(A, B, C, D), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);
        sensor.tick(1L, Arrays.asList(A, B, C, D), lod(LodTier.FULL), result(scans, false, 100.0D), () -> 0L);

        assertEquals(4, scans[0]);
        assertEquals(
            4,
            sensor.stats()
                .maxScansPerTick());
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
    public void freshDangerIsUsable() {
        DangerSensor sensor = new DangerSensor();
        scanDanger(sensor, 1L, A, 7, 4.0D, 64.0D, 5.0D);

        DangerSensor.Snapshot snapshot = sensor.snapshot(A);
        assertTrue(DangerSensor.isUsable(snapshot, 1L, 0.0D, 64.0D, 0.0D, true));
        assertTrue(DangerSensor.isUsable(snapshot, 1L + DangerSensor.MAX_DANGER_AGE_TICKS, 0.0D, 64.0D, 0.0D, true));
    }

    @Test
    public void tooOldDangerIsRejected() {
        DangerSensor sensor = new DangerSensor();
        scanDanger(sensor, 1L, A, 7, 4.0D, 64.0D, 5.0D);

        DangerSensor.Snapshot snapshot = sensor.snapshot(A);
        assertFalse(DangerSensor.isUsable(snapshot, 2L + DangerSensor.MAX_DANGER_AGE_TICKS, 0.0D, 64.0D, 0.0D, true));
    }

    @Test
    public void deadThreatIsRejected() {
        DangerSensor sensor = new DangerSensor();
        scanDanger(sensor, 1L, A, 7, 4.0D, 64.0D, 5.0D);

        DangerSensor.Snapshot snapshot = sensor.snapshot(A);
        assertTrue(DangerSensor.isUsable(snapshot, 2L, 0.0D, 64.0D, 0.0D, true));
        assertFalse(DangerSensor.isUsable(snapshot, 2L, 0.0D, 64.0D, 0.0D, false));
    }

    @Test
    public void threatOutsideTheRadiusIsRejected() {
        DangerSensor sensor = new DangerSensor();
        scanDanger(sensor, 1L, A, 7, 4.0D, 64.0D, 5.0D);

        DangerSensor.Snapshot snapshot = sensor.snapshot(A);
        // Menace à (4, 64, 5) : le compagnon s'éloigne sur X.
        assertTrue(
            DangerSensor.isUsable(snapshot, 2L, 4.0D + DangerSensor.MAX_DANGER_DISTANCE_BLOCKS, 64.0D, 5.0D, true));
        assertFalse(
            DangerSensor.isUsable(snapshot, 2L, 5.0D + DangerSensor.MAX_DANGER_DISTANCE_BLOCKS, 64.0D, 5.0D, true));
    }

    @Test
    public void snapshotRefreshedJustInTimeStaysUsable() {
        DangerSensor sensor = new DangerSensor();
        scanDanger(sensor, 1L, A, 7, 4.0D, 64.0D, 5.0D);

        DangerSensor.Snapshot first = sensor.snapshot(A);
        long lastUsableTick = 1L + DangerSensor.MAX_DANGER_AGE_TICKS;
        assertTrue(DangerSensor.isUsable(first, lastUsableTick, 0.0D, 64.0D, 0.0D, true));
        assertFalse(DangerSensor.isUsable(first, lastUsableTick + 1L, 0.0D, 64.0D, 0.0D, true));

        // Nouveau scan avant l'échéance : le même tick, qui rejetait l'ancien, accepte le frais.
        scanDanger(sensor, lastUsableTick - 1L, A, 7, 4.0D, 64.0D, 5.0D);
        assertTrue(DangerSensor.isUsable(sensor.snapshot(A), lastUsableTick + 1L, 0.0D, 64.0D, 0.0D, true));
    }

    @Test
    public void snapshotWithoutThreatPositionIsRejected() {
        DangerSensor sensor = new DangerSensor();
        scanDanger(sensor, 1L, A, 7, 4.0D, 64.0D, 5.0D);

        DangerSensor.Snapshot snapshot = sensor.snapshot(A);
        assertTrue(snapshot.hasThreatPosition());
        assertEquals(7, snapshot.getThreatEntityId());
        assertFalse(DangerSensor.isUsable(null, 1L, 0.0D, 64.0D, 0.0D, true));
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

    /** Un scan de danger à position et identifiant connus. */
    private static void scanDanger(DangerSensor sensor, long tick, UUID profileUuid, int threatEntityId, double threatX,
        double threatY, double threatZ) {
        sensor.tick(
            tick,
            Collections.singletonList(profileUuid),
            lod(LodTier.FULL),
            ignored -> new DangerSensor.ScanResult(true, 9.0D, threatX, threatY, threatZ, threatEntityId, 1),
            () -> 0L);
    }

    private static java.util.function.Function<UUID, LodTier> lod(LodTier tier) {
        return profileUuid -> tier;
    }

    private static java.util.function.Function<UUID, DangerSensor.ScanResult> result(int[] scans, boolean danger,
        double distanceSq) {
        return result(scans, danger, distanceSq, Double.NaN, Double.NaN, Double.NaN);
    }

    private static java.util.function.Function<UUID, DangerSensor.ScanResult> result(int[] scans, boolean danger,
        double distanceSq, double threatX, double threatY, double threatZ) {
        DangerSensor.ScanResult result = new DangerSensor.ScanResult(danger, distanceSq, threatX, threatY, threatZ, 1);
        return profileUuid -> {
            scans[0]++;
            return result;
        };
    }

}
