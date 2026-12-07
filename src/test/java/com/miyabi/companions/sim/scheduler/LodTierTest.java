package com.miyabi.companions.sim.scheduler;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class LodTierTest {

    @Test
    public void nearIsKeptAtAnyDistance() {
        assertEquals(LodTier.FULL, LodTier.forDistanceSq(0.0D, 96.0D, 256.0D));
        assertEquals(LodTier.FULL, LodTier.forDistanceSq(96.0D * 96.0D, 96.0D, 256.0D));
        assertEquals(LodTier.NEAR, LodTier.forDistanceSq(96.0D * 96.0D + 1.0D, 96.0D, 256.0D));
        assertEquals(LodTier.NEAR, LodTier.forDistanceSq(256.0D * 256.0D, 96.0D, 256.0D));
    }

    @Test
    public void distanceNeverStopsTheSimulation() {
        // Un compagnon chargé à 2 000 blocs continue de vieillir : NEAR, jamais DORMANT.
        assertEquals(LodTier.NEAR, LodTier.forDistanceSq(2000.0D * 2000.0D, 96.0D, 512.0D));
    }

    @Test
    public void needsKeepTheSameCadenceInFullAndNear() {
        assertEquals(20, LodTier.FULL.needsIntervalTicks());
        assertEquals(20, LodTier.NEAR.needsIntervalTicks());
        assertEquals(0, LodTier.DORMANT.needsIntervalTicks());
    }

    @Test
    public void nearSlowsEmotionsAndDecisionsOnly() {
        assertEquals(20, LodTier.FULL.emotionIntervalTicks());
        assertEquals(40, LodTier.NEAR.emotionIntervalTicks());
        assertEquals(20, LodTier.FULL.decisionIntervalTicks());
        assertEquals(100, LodTier.NEAR.decisionIntervalTicks());
    }

    @Test
    public void dormantRunsNothing() {
        for (WorkKind kind : WorkKind.values()) {
            assertEquals(0, LodTier.DORMANT.intervalTicks(kind));
        }
    }
}
