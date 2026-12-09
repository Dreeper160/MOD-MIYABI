package com.miyabi.companions.sim.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.Test;

public class CompanionSchedulerTest {

    private static final UUID A = new UUID(0L, 1L);
    private static final UUID B = new UUID(0L, 2L);
    private static final UUID C = new UUID(0L, 3L);

    /** Horloge factice : le travail avance le temps, aucun appel système. */
    /** Compte les notifications de quarantaine, sans journal ni chaîne. */
    private static final class CountingListener implements CompanionScheduler.QuarantineListener {

        private int calls;
        private WorkKind kind;
        private long micros = -1L;

        @Override
        public void onQuarantine(WorkKind kind, long micros) {
            this.calls++;
            this.kind = kind;
            this.micros = micros;
        }
    }

    private static final class FakeClock implements CompanionScheduler.NanoClock {

        private long nanos;

        @Override
        public long nanoTime() {
            return this.nanos;
        }

        private void advanceMicros(long micros) {
            this.nanos += micros * 1000L;
        }
    }

    @Test
    public void budgetStopsTheTickAfterOneItem() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(100L);
        CostEstimator estimator = new CostEstimator();
        recordSamples(estimator, WorkKind.NEEDS, 60L, 6);
        quarantineEmotions(estimator);
        quarantineDecisions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);
        scheduler.register(B);

        scheduler.tick(1L, costing(clock, 60L), full());

        // 60 µs admis, il reste 40 : le second profil n'entre pas et sera retenté.
        assertEquals(
            1L,
            scheduler.snapshot()
                .runs());
        assertEquals(
            1L,
            scheduler.snapshot()
                .deferred());
    }

    @Test
    public void overshootIsCarriedAsDebtToTheNextTick() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(100L);
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 60L);
        quarantineEmotions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);

        scheduler.tick(1L, costing(clock, 160L), full());

        // 100 µs de budget, 160 µs consommées : 60 µs de dette pour le tick suivant.
        assertEquals(60L, budget.debtMicros());
        assertEquals(
            160L,
            scheduler.snapshot()
                .maxWorkMicros());
    }

    @Test
    public void starvationForcesTheWorkAfterTheLimit() {
        FakeClock clock = new FakeClock();
        // Budget trop petit pour l'estimation : chaque tick refuse, jusqu'à la limite de famine.
        TickBudget budget = new TickBudget(50L);
        CostEstimator estimator = new CostEstimator();
        recordSamples(estimator, WorkKind.NEEDS, 1000L, 4);
        quarantineEmotions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);

        for (long tick = 1L; tick <= CompanionScheduler.STARVATION_LIMIT_TICKS; tick++) {
            scheduler.tick(tick, costing(clock, 60L), full());
        }

        PerfSnapshot snapshot = scheduler.snapshot();
        assertEquals(1L, snapshot.runs());
        assertEquals(1L, snapshot.forced());
        assertTrue(
            "la famine doit être visible",
            snapshot.deferred() >= CompanionScheduler.STARVATION_LIMIT_TICKS - 1L);
    }

    @Test
    public void forcedWorkResetsTheStarvationCounter() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(50L);
        CostEstimator estimator = new CostEstimator();
        recordSamples(estimator, WorkKind.NEEDS, 1000L, 4);
        quarantineEmotions(estimator);
        quarantineDecisions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);

        for (long tick = 1L; tick <= CompanionScheduler.STARVATION_LIMIT_TICKS; tick++) {
            scheduler.tick(tick, costing(clock, 60L), full());
        }
        assertEquals(
            1L,
            scheduler.snapshot()
                .forced());

        // Le travail forcé remet la série à zéro. La tentative suivante (tick 120) doit être
        // refusée normalement, pas forcée une seconde fois.
        for (long tick = CompanionScheduler.STARVATION_LIMIT_TICKS + 1L; tick <= 121L; tick++) {
            scheduler.tick(tick, costing(clock, 60L), full());
        }

        assertEquals(
            1L,
            scheduler.snapshot()
                .forced());
    }

    @Test
    public void admissionEstimateIsCappedAtTheWorstCase() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(250L);
        CostEstimator estimator = new CostEstimator();
        recordSamples(estimator, WorkKind.DECISION, 1000L, 4);
        assertTrue(estimator.estimateMicros(WorkKind.DECISION) > WorkKind.DECISION.worstCaseMicros());
        quarantineNeeds(estimator);
        quarantineEmotions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);
        int[] decisions = new int[1];

        scheduler.tick(1L, new CompanionScheduler.Work() {

            @Override
            public void run(UUID profileUuid, WorkKind kind) {
                clock.advanceMicros(10L);
                if (kind == WorkKind.DECISION) {
                    decisions[0]++;
                }
            }
        }, full());

        // Sans le plafond, 288 µs ne tiendraient pas dans 250 µs. Le plafond à 200 µs admet.
        assertEquals(1, decisions[0]);
        assertEquals(
            0L,
            scheduler.snapshot()
                .deferred());
    }

    @Test
    public void quarantineNotifiesOncePerEpisode() {
        FakeClock clock = new FakeClock();
        CostEstimator estimator = new CostEstimator();
        quarantineNeeds(estimator);
        quarantineDecisions(estimator);
        CountingListener listener = new CountingListener();
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), estimator, clock, listener);
        scheduler.register(A);

        // 8e passe d'émotions (3 de chauffe + 5 au-dessus de 80 µs) : quarantaine.
        for (long tick = 1L; tick <= 200L; tick++) {
            scheduler.tick(tick, costing(clock, 100L), full());
        }

        assertEquals(1, listener.calls);
        assertEquals(WorkKind.EMOTIONS, listener.kind);
        assertEquals(100L, listener.micros);
        assertTrue(estimator.isQuarantined(WorkKind.EMOTIONS));
        // La liste de /miyabi debug perf garde son nom de type.
        assertTrue(
            scheduler.snapshot()
                .quarantined()
                .contains(WorkKind.EMOTIONS.label()));
    }

    @Test
    public void anIsolatedOvershootDoesNotNotify() {
        FakeClock clock = new FakeClock();
        CostEstimator estimator = new CostEstimator();
        CountingListener listener = new CountingListener();
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), estimator, clock, listener);
        scheduler.register(A);
        int[] emotions = new int[1];

        CompanionScheduler.Work work = new CompanionScheduler.Work() {

            @Override
            public void run(UUID profileUuid, WorkKind kind) {
                // Chauffe à 20 µs, un seul dépassement juste après, puis retour à la normale.
                long micros = kind == WorkKind.EMOTIONS && emotions[0]++ == CostEstimator.WARMUP_SAMPLES ? 100L : 20L;
                clock.advanceMicros(micros);
            }
        };
        for (long tick = 1L; tick <= 200L; tick++) {
            scheduler.tick(tick, work, full());
        }

        assertEquals(0, listener.calls);
        assertEquals(
            0L,
            scheduler.snapshot()
                .quarantinedSkips());
        assertFalse(estimator.isQuarantined(WorkKind.EMOTIONS));
    }

    @Test
    public void workStatsAreHiddenUntilReset() {
        FakeClock clock = new FakeClock();
        CostEstimator estimator = new CostEstimator();
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), estimator, clock);
        scheduler.register(A);
        scheduler.tick(1L, costing(clock, 20L), full());

        boolean pending = false;
        boolean p95Shown = false;
        for (String line : scheduler.snapshot()
            .lines()) {
            pending |= line.contains("reset requis");
            p95Shown |= line.contains("p95");
        }
        assertTrue("valeurs cachées avant reset", pending);
        assertFalse("aucun p95 avant reset", p95Shown);
    }

    @Test
    public void forcedQuarantineWarnsOnceAndResetClearsIt() {
        FakeClock clock = new FakeClock();
        CostEstimator estimator = new CostEstimator();
        CountingListener listener = new CountingListener();
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), estimator, clock, listener);
        scheduler.register(A);
        // La fenêtre doit être ouverte par un reset avant que le compteur soit affiché.
        scheduler.resetCounters();

        assertTrue(scheduler.forceQuarantine(WorkKind.EMOTIONS));
        assertFalse("un second appel ne doit pas notifier", scheduler.forceQuarantine(WorkKind.EMOTIONS));
        assertEquals(1, listener.calls);
        assertEquals(-1L, listener.micros);
        assertTrue(estimator.isQuarantined(WorkKind.EMOTIONS));
        String lastLine = scheduler.snapshot()
            .lines()[scheduler.snapshot()
                .lines().length - 1];
        assertTrue("compteur de WARN à 1 : " + lastLine, lastLine.contains("1 (depuis le dernier reset)"));

        scheduler.resetCounters();
        assertFalse(estimator.isQuarantined(WorkKind.EMOTIONS));
        lastLine = scheduler.snapshot()
            .lines()[scheduler.snapshot()
                .lines().length - 1];
        assertTrue("compteur remis à zéro : " + lastLine, lastLine.contains("0 (depuis le dernier reset)"));
    }

    @Test
    public void nearSlowsEmotionsButKeepsThemRunning() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(2000L);
        CostEstimator estimator = new CostEstimator();
        quarantineNeeds(estimator);
        quarantineDecisions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);

        for (long tick = 1L; tick <= 41L; tick++) {
            scheduler.tick(tick, costing(clock, 10L), new CompanionScheduler.LodResolver() {

                @Override
                public LodTier resolve(UUID profileUuid) {
                    return LodTier.NEAR;
                }
            });
        }

        // Émotions NEAR : une passe au tick 1, la suivante 40 ticks plus tard.
        assertEquals(
            2L,
            scheduler.snapshot()
                .runs());
        assertEquals(
            1,
            scheduler.snapshot()
                .lodNear());
    }

    @Test
    public void decisionsRunEveryTwentyTicksInFull() {
        FakeClock clock = new FakeClock();
        CostEstimator estimator = new CostEstimator();
        quarantineNeeds(estimator);
        quarantineEmotions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), estimator, clock);
        scheduler.register(A);
        int[] decisions = new int[1];

        CompanionScheduler.Work work = new CompanionScheduler.Work() {

            @Override
            public void run(UUID profileUuid, WorkKind kind) {
                clock.advanceMicros(10L);
                if (kind == WorkKind.DECISION) {
                    decisions[0]++;
                }
            }
        };
        for (long tick = 1L; tick <= 101L; tick++) {
            scheduler.tick(tick, work, full());
        }

        // FULL : décision aux ticks 1, 21, 41, 61, 81 et 101.
        assertEquals(6, decisions[0]);
    }

    @Test
    public void decisionsSlowToEveryHundredTicksInNear() {
        FakeClock clock = new FakeClock();
        CostEstimator estimator = new CostEstimator();
        quarantineNeeds(estimator);
        quarantineEmotions(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), estimator, clock);
        scheduler.register(A);
        int[] decisions = new int[1];

        CompanionScheduler.Work work = new CompanionScheduler.Work() {

            @Override
            public void run(UUID profileUuid, WorkKind kind) {
                clock.advanceMicros(10L);
                if (kind == WorkKind.DECISION) {
                    decisions[0]++;
                }
            }
        };
        for (long tick = 1L; tick <= 101L; tick++) {
            scheduler.tick(tick, work, near());
        }

        // NEAR : décision aux ticks 1 et 101, soit 1 par 5 s.
        assertEquals(2, decisions[0]);
    }

    @Test
    public void dormantIsNeverScheduled() {
        FakeClock clock = new FakeClock();
        CompanionScheduler scheduler = new CompanionScheduler(new TickBudget(2000L), new CostEstimator(), clock);
        scheduler.register(A);

        for (long tick = 1L; tick <= 10L; tick++) {
            scheduler.tick(tick, costing(clock, 10L), new CompanionScheduler.LodResolver() {

                @Override
                public LodTier resolve(UUID profileUuid) {
                    return LodTier.DORMANT;
                }
            });
        }

        assertEquals(
            0L,
            scheduler.snapshot()
                .runs());
        assertEquals(
            1,
            scheduler.snapshot()
                .lodDormant());
        assertEquals(LodTier.DORMANT, scheduler.lodOf(A));
    }

    @Test
    public void lodIsResolvedPerProfile() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(2000L);
        CostEstimator estimator = new CostEstimator();
        quarantineNeeds(estimator);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        scheduler.register(A);
        scheduler.register(B);
        scheduler.register(C);

        scheduler.tick(1L, costing(clock, 10L), new CompanionScheduler.LodResolver() {

            @Override
            public LodTier resolve(UUID profileUuid) {
                if (profileUuid.equals(A)) {
                    return LodTier.FULL;
                }
                return profileUuid.equals(B) ? LodTier.NEAR : LodTier.DORMANT;
            }
        });

        PerfSnapshot snapshot = scheduler.snapshot();
        assertEquals(1, snapshot.lodFull());
        assertEquals(1, snapshot.lodNear());
        assertEquals(1, snapshot.lodDormant());
    }

    @Test
    public void tenThousandTicksStayWithinTheBudget() {
        FakeClock clock = new FakeClock();
        TickBudget budget = new TickBudget(2000L);
        CostEstimator estimator = new CostEstimator();
        estimator.record(WorkKind.NEEDS, 40L);
        estimator.record(WorkKind.EMOTIONS, 20L);
        CompanionScheduler scheduler = new CompanionScheduler(budget, estimator, clock);
        Map<UUID, Integer> runs = new HashMap<>();
        for (int i = 0; i < 16; i++) {
            UUID uuid = new UUID(0L, 100L + i);
            scheduler.register(uuid);
            runs.put(uuid, 0);
        }

        CompanionScheduler.Work work = new CompanionScheduler.Work() {

            @Override
            public void run(UUID profileUuid, WorkKind kind) {
                clock.advanceMicros(kind == WorkKind.NEEDS ? 40L : 20L);
                if (profileUuid != null) {
                    runs.put(profileUuid, runs.get(profileUuid) + 1);
                }
            }
        };

        for (long tick = 1L; tick <= 10000L; tick++) {
            scheduler.tick(tick, work, full());
        }

        PerfSnapshot snapshot = scheduler.snapshot();
        assertTrue("tick maximal " + snapshot.maxTickMicros(), snapshot.maxTickMicros() <= 2000L);
        assertTrue("moyenne " + snapshot.averageTickMicros(), snapshot.averageTickMicros() <= 2000L);
        // 16 profils x une passe de besoins toutes les 20 ticks = 8000 passes au minimum.
        assertTrue("travaux " + snapshot.runs(), snapshot.runs() >= 8000L);
        for (Map.Entry<UUID, Integer> entry : runs.entrySet()) {
            assertTrue("profil affamé : " + entry.getKey() + " = " + entry.getValue(), entry.getValue() >= 500);
        }
    }

    private static void recordSamples(CostEstimator estimator, WorkKind kind, long micros, int count) {
        for (int i = 0; i < count; i++) {
            estimator.record(kind, micros);
        }
    }

    private static void quarantineEmotions(CostEstimator estimator) {
        quarantine(estimator, WorkKind.EMOTIONS);
    }

    private static void quarantineNeeds(CostEstimator estimator) {
        quarantine(estimator, WorkKind.NEEDS);
    }

    private static void quarantineDecisions(CostEstimator estimator) {
        quarantine(estimator, WorkKind.DECISION);
    }

    /** Le seuil doit être dépassé sur une série consécutive, pas sur une seule mesure. */
    private static void quarantine(CostEstimator estimator, WorkKind kind) {
        for (int i = 0; i < CostEstimator.WARMUP_SAMPLES + CostEstimator.QUARANTINE_STREAK; i++) {
            estimator.record(kind, kind.quarantineThresholdMicros() + 1L);
        }
        assertTrue("quarantaine attendue pour " + kind, estimator.isQuarantined(kind));
    }

    private static CompanionScheduler.Work costing(final FakeClock clock, final long micros) {
        return new CompanionScheduler.Work() {

            @Override
            public void run(UUID profileUuid, WorkKind kind) {
                clock.advanceMicros(micros);
            }
        };
    }

    private static CompanionScheduler.LodResolver full() {
        return new CompanionScheduler.LodResolver() {

            @Override
            public LodTier resolve(UUID profileUuid) {
                return LodTier.FULL;
            }
        };
    }

    private static CompanionScheduler.LodResolver near() {
        return new CompanionScheduler.LodResolver() {

            @Override
            public LodTier resolve(UUID profileUuid) {
                return LodTier.NEAR;
            }
        };
    }
}
