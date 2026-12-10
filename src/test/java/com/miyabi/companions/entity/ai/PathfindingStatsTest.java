package com.miyabi.companions.entity.ai;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PathfindingStatsTest {

    @Test
    public void closedWindowReportsResetRequired() {
        PathfindingStats stats = new PathfindingStats();

        assertEquals("  pathfinding        : n/d (reset requis)", stats.lines()[0]);
        stats.recordMicros(500L);
        assertEquals(0L, stats.calculations());
    }

    @Test
    public void countsCalculationsAndWorst() {
        PathfindingStats stats = new PathfindingStats();
        stats.reset();

        stats.recordMicros(120L);
        stats.recordMicros(400L);

        assertEquals(2L, stats.calculations());
        assertEquals(400L, stats.worstMicros());
        String line = stats.lines()[0];
        assertTrue(line.contains("calculs 2"));
        assertTrue(line.contains("pic 400 µs"));
        assertTrue(line.contains("quota 150 µs"));
        assertTrue(line.contains("refusés 0"));
    }

    @Test
    public void p95RoundsUpToBucket() {
        PathfindingStats stats = new PathfindingStats();
        stats.reset();
        for (int i = 0; i < 90; i++) {
            stats.recordMicros(64L);
        }
        for (int i = 0; i < 10; i++) {
            stats.recordMicros(1024L);
        }

        // 95e mesure sur 100 : le seau de 1 024 µs, arrondi au seau supérieur (16 × 64 + 64).
        assertEquals(1088L, stats.p95Micros());
        assertEquals(1024L, stats.worstMicros());
    }

    @Test
    public void resetClearsCountersAndReopensWindow() {
        PathfindingStats stats = new PathfindingStats();
        stats.reset();
        stats.recordMicros(300L);

        stats.reset();

        assertEquals(0L, stats.calculations());
        assertEquals(0L, stats.worstMicros());
        assertTrue(stats.lines()[0].contains("n/d (aucun calcul depuis le reset)"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeDurations() {
        PathfindingStats stats = new PathfindingStats();
        stats.reset();
        stats.recordMicros(-1L);
    }
}
