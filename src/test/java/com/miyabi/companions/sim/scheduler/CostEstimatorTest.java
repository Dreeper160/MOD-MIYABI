package com.miyabi.companions.sim.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CostEstimatorTest {

    @Test
    public void warmupKeepsThePrudentEstimate() {
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 20L);

        // Le premier échantillon ne remplace plus l'estimation prudente.
        assertEquals(WorkKind.NEEDS.worstCaseMicros() / 4L, estimator.estimateMicros(WorkKind.NEEDS));
        assertEquals(1, estimator.samples(WorkKind.NEEDS));
    }

    @Test
    public void ewmaMovesGraduallyAfterTheWarmup() {
        CostEstimator estimator = new CostEstimator();
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES; i++) {
            estimator.record(WorkKind.NEEDS, 20L);
        }
        assertEquals(WorkKind.NEEDS.worstCaseMicros() / 4L, estimator.estimateMicros(WorkKind.NEEDS));

        estimator.record(WorkKind.NEEDS, 100L);

        // Chauffe : 15 µs ; quatrième mesure : 0,75 x 15 + 0,25 x 100 = 36,25 → 37.
        assertEquals(37L, estimator.estimateMicros(WorkKind.NEEDS));
    }

    @Test
    public void coldMeasurementsDoNotPoisonTheDecisionEstimate() {
        CostEstimator estimator = new CostEstimator();

        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES; i++) {
            assertFalse(estimator.record(WorkKind.DECISION, 26128L));
        }
        // 26 128 µs mesurés à froid ne doivent pas devenir l'estimation.
        assertEquals(50L, estimator.estimateMicros(WorkKind.DECISION));
        assertEquals(CostEstimator.WARMUP_SAMPLES, estimator.samples(WorkKind.DECISION));

        estimator.record(WorkKind.DECISION, 146L);
        // 0,75 x 50 + 0,25 x 146 = 74.
        assertEquals(74L, estimator.estimateMicros(WorkKind.DECISION));
    }

    @Test
    public void windowStatsStayUnavailableBeforeReset() {
        CostEstimator estimator = new CostEstimator();
        for (int i = 0; i < 10; i++) {
            estimator.record(WorkKind.EMOTIONS, 20L);
        }

        // Sans beginWindow, rien n'est collecté ni affichable.
        assertEquals(-1L, estimator.p95Micros(WorkKind.EMOTIONS));
        assertEquals(0, estimator.longestStreak(WorkKind.EMOTIONS));
        assertEquals(0, estimator.windowSamples(WorkKind.EMOTIONS));
        assertFalse(estimator.windowOpen());
    }

    @Test
    public void p95AndLongestStreakAreMeasuredInsideTheWindow() {
        CostEstimator estimator = new CostEstimator();
        // Chauffe consommée avant l'ouverture : les 200 mesures suivantes comptent.
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES + 1; i++) {
            estimator.record(WorkKind.EMOTIONS, 20L);
        }
        estimator.beginWindow();
        for (int i = 0; i < 100; i++) {
            estimator.record(WorkKind.EMOTIONS, 20L);
        }
        for (int i = 0; i < 100; i++) {
            // Sous le seuil de quarantaine (80 µs) : la série ne coupe pas la collecte.
            estimator.record(WorkKind.EMOTIONS, 60L);
        }

        // 95e percentile sur 200 mesures : 10e mesure depuis le haut, dans le seau 48–64.
        assertEquals(64L, estimator.p95Micros(WorkKind.EMOTIONS));
        assertEquals(200, estimator.windowSamples(WorkKind.EMOTIONS));

        // Quatre dépassements (après chauffe) puis retour sous le seuil : série max 4.
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES; i++) {
            estimator.record(WorkKind.NEEDS, 20L);
        }
        for (int i = 0; i < 4; i++) {
            estimator.record(WorkKind.NEEDS, 200L);
        }
        estimator.record(WorkKind.NEEDS, 20L);
        assertEquals(4, estimator.longestStreak(WorkKind.NEEDS));
        assertFalse(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void aSingleColdStartMeasureIsNotEnoughToQuarantine() {
        CostEstimator estimator = new CostEstimator();

        assertFalse(estimator.record(WorkKind.DECISION, WorkKind.DECISION.quarantineThresholdMicros() + 1L));
        assertFalse(estimator.isQuarantined(WorkKind.DECISION));
    }

    @Test
    public void aSustainedCostBeyondTwiceTheWorstCaseQuarantinesTheKind() {
        CostEstimator estimator = new CostEstimator();
        long heavy = WorkKind.NEEDS.quarantineThresholdMicros() + 1L;
        int streak = CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK;

        for (int i = 1; i < streak; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, heavy));
        }
        assertTrue(estimator.record(WorkKind.NEEDS, heavy));
        assertTrue(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void aSpikeAfterWarmupFollowedByNormalCostsDoesNotQuarantine() {
        CostEstimator estimator = new CostEstimator();
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES; i++) {
            estimator.record(WorkKind.NEEDS, 10L);
        }

        // Mesure aberrante en régime stable, puis retour immédiat à la normale : le compteur
        // consécutif retombe à zéro et la quarantaine ne doit pas être déclenchée.
        assertFalse(estimator.record(WorkKind.NEEDS, WorkKind.NEEDS.quarantineThresholdMicros() * 10L));
        for (int i = 0; i < CostEstimator.QUARANTINE_STREAK; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, 10L));
        }
        assertFalse(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void anInterruptedStreakDoesNotQuarantine() {
        CostEstimator estimator = new CostEstimator();
        long heavy = WorkKind.NEEDS.quarantineThresholdMicros() + 1L;
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, 10L));
        }

        for (int i = 0; i < CostEstimator.QUARANTINE_STREAK - 1; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, heavy));
        }
        // Une mesure normale coupe la série : les quatre suivantes ne suffisent pas.
        assertFalse(estimator.record(WorkKind.NEEDS, 10L));
        for (int i = 0; i < CostEstimator.QUARANTINE_STREAK - 1; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, heavy));
        }
        assertFalse(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void clearQuarantineResetsTheConsecutiveCounter() {
        CostEstimator estimator = new CostEstimator();
        long heavy = WorkKind.NEEDS.quarantineThresholdMicros() + 1L;
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK; i++) {
            estimator.record(WorkKind.NEEDS, heavy);
        }
        assertTrue(estimator.isQuarantined(WorkKind.NEEDS));

        estimator.clearQuarantine(WorkKind.NEEDS);

        // Si l'ancien compteur survivait, la première mesure lourde redéclencherait la quarantaine.
        int streak = CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK;
        for (int i = 1; i < streak; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, heavy));
        }
        assertTrue(estimator.record(WorkKind.NEEDS, heavy));
        assertTrue(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void aSingleSpikeFollowedByNormalCostsDoesNotQuarantine() {
        CostEstimator estimator = new CostEstimator();

        estimator.record(WorkKind.NEEDS, WorkKind.NEEDS.quarantineThresholdMicros() * 10L);
        for (int i = 0; i < CostEstimator.QUARANTINE_STREAK; i++) {
            assertFalse(estimator.record(WorkKind.NEEDS, 10L));
        }
        assertFalse(estimator.isQuarantined(WorkKind.NEEDS));
    }

    @Test
    public void quarantineIsNotLiftedByANormalMeasure() {
        CostEstimator estimator = new CostEstimator();
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK; i++) {
            estimator.record(WorkKind.EMOTIONS, 1000L);
        }

        assertFalse(estimator.record(WorkKind.EMOTIONS, 10L));
        assertTrue(estimator.isQuarantined(WorkKind.EMOTIONS));
    }

    @Test
    public void explicitClearRestoresThePrudentDefault() {
        CostEstimator estimator = new CostEstimator();
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK; i++) {
            estimator.record(WorkKind.NEEDS, 1000L);
        }
        estimator.clearQuarantine(WorkKind.NEEDS);

        assertFalse(estimator.isQuarantined(WorkKind.NEEDS));
        assertEquals(WorkKind.NEEDS.worstCaseMicros() / 4L, estimator.estimateMicros(WorkKind.NEEDS));
    }

    @Test
    public void resetClearsEveryKind() {
        CostEstimator estimator = new CostEstimator();
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK; i++) {
            estimator.record(WorkKind.NEEDS, 1000L);
        }
        estimator.reset();

        for (WorkKind kind : WorkKind.values()) {
            assertFalse(estimator.isQuarantined(kind));
            assertEquals(0, estimator.samples(kind));
        }
    }
}
