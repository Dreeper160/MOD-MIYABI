package com.miyabi.companions.sim.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CostEstimatorTest {

    @Test
    public void firstSampleBecomesTheEstimate() {
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 20L);

        assertEquals(20L, estimator.estimateMicros(WorkKind.NEEDS));
        assertEquals(1, estimator.samples(WorkKind.NEEDS));
    }

    @Test
    public void ewmaMovesGraduallyTowardsTheMeasurement() {
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 20L);
        estimator.record(WorkKind.NEEDS, 100L);

        // 0,75 x 20 + 0,25 x 100 = 40
        assertEquals(40L, estimator.estimateMicros(WorkKind.NEEDS));
    }

    @Test
    public void aMeasureBeyondTwiceTheWorstCaseQuarantinesTheKind() {
        CostEstimator estimator = new CostEstimator();

        assertTrue(estimator.record(WorkKind.NEEDS, WorkKind.NEEDS.quarantineThresholdMicros() + 1L));
        assertTrue(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void quarantineIsNotLiftedByANormalMeasure() {
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.EMOTIONS, 1000L);

        assertFalse(estimator.record(WorkKind.EMOTIONS, 10L));
        assertTrue(estimator.isQuarantined(WorkKind.EMOTIONS));
    }

    @Test
    public void explicitClearRestoresThePrudentDefault() {
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 1000L);
        estimator.clearQuarantine(WorkKind.NEEDS);

        assertFalse(estimator.isQuarantined(WorkKind.NEEDS));
        assertEquals(WorkKind.NEEDS.worstCaseMicros() / 4L, estimator.estimateMicros(WorkKind.NEEDS));
    }

    @Test
    public void resetClearsEveryKind() {
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 1000L);
        estimator.reset();

        for (WorkKind kind : WorkKind.values()) {
            assertFalse(estimator.isQuarantined(kind));
            assertEquals(0, estimator.samples(kind));
        }
    }
}
