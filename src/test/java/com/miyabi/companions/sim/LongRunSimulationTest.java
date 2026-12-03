package com.miyabi.companions.sim;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.EmotionType;
import com.miyabi.companions.data.NeedType;

/**
 * Simulation headless de trois jours Minecraft (72 000 ticks).
 *
 * <p>
 * Le test ne crée ni monde, ni entité, ni serveur : il n'utilise que {@link NeedsSystem},
 * {@link EmotionSystem}, {@link CompanionEventBus} et {@link SimulationPilot}, tous indépendants de
 * Minecraft. Il reproduit la séquence du §7.2 de {@code PHASE3_PREPARATION.md} : un compagnon suivi
 * (nourri et couché chaque jour, caressé toutes les 6 000 ticks, propriétaire proche) et un
 * compagnon ignoré (aucun événement, propriétaire absent).
 * </p>
 *
 * <p>
 * Il comble le constat R3-05 : {@code debug simulate} appelle {@code advance} sans passe, sans
 * restauration passive et sans proximité, alors que le pilote réel passe par {@code tick}.
 * </p>
 */
public class LongRunSimulationTest {

    /** Un jour Minecraft, en ticks. */
    private static final long DAY_TICKS = 24000L;

    /** Durée simulée : trois jours. */
    private static final long TOTAL_TICKS = 3L * DAY_TICKS;

    /** Intervalle des interactions du compagnon suivi. */
    private static final long INTERACTION_INTERVAL_TICKS = 6000L;

    /** Plancher exigé pour chaque besoin du compagnon suivi en fin de test. */
    private static final int HEALTHY_FLOOR = 350;

    /** Tolérance couvrant la décroissance appliquée dans la même passe qu'une restauration. */
    private static final int RESTORE_TOLERANCE = 2;

    /** Propriétaire des profils ; seul son UUID est utilisé, aucun joueur n'est créé. */
    private static final UUID OWNER_UUID = UUID.fromString("b7944779-8098-3f12-b544-82a1b32a256c");

    @Test
    public void followedProfileStaysWithinHealthyRangeForThreeDays() {
        Run run = simulate(true);

        assertEquals(TOTAL_TICKS, run.lastTick);
        assertEquals(0, run.alerts);
        assertEquals(0, run.rewinds);
        assertEquals(0, run.overflows);
        for (NeedType type : NeedType.values()) {
            int value = run.finalNeeds[type.ordinal()];
            assertTrue(type + " trop bas en fin de test : " + value, value >= HEALTHY_FLOOR);
        }
    }

    @Test
    public void ignoredProfileRaisesExactlyOneAlertAndFallsToCriticalNeeds() {
        Run run = simulate(false);

        assertEquals(TOTAL_TICKS, run.lastTick);
        assertEquals("un seul IGNORED_LONG_TIME attendu", 1, run.alerts);
        assertEquals(0, run.rewinds);
        assertEquals(0, run.overflows);
        assertEquals(0, run.finalNeeds[NeedType.SATIETY.ordinal()]);
        assertEquals(0, run.finalNeeds[NeedType.ENERGY.ordinal()]);
        assertEquals(0, run.finalNeeds[NeedType.COMFORT.ordinal()]);
        assertEquals(0, run.finalNeeds[NeedType.ATTENTION.ordinal()]);
        assertEquals(800, run.finalNeeds[NeedType.SAFETY.ordinal()]);
    }

    @Test
    public void dominanceMatchesTheHighestEmotionForBothProfiles() {
        assertDominanceIsTheMaximum(simulate(true));
        assertDominanceIsTheMaximum(simulate(false));
    }

    @Test
    public void simulationIsDeterministicWithAFixedEventSequence() {
        Run firstFollowed = simulate(true);
        Run secondFollowed = simulate(true);
        assertArrayEquals(firstFollowed.finalNeeds, secondFollowed.finalNeeds);
        assertArrayEquals(firstFollowed.finalEmotions, secondFollowed.finalEmotions);
        assertEquals(firstFollowed.dominant, secondFollowed.dominant);
        assertEquals(firstFollowed.alerts, secondFollowed.alerts);

        Run firstIgnored = simulate(false);
        Run secondIgnored = simulate(false);
        assertArrayEquals(firstIgnored.finalNeeds, secondIgnored.finalNeeds);
        assertArrayEquals(firstIgnored.finalEmotions, secondIgnored.finalEmotions);
        assertEquals(firstIgnored.dominant, secondIgnored.dominant);
    }

    private static void assertDominanceIsTheMaximum(Run run) {
        int maximum = 0;
        for (int intensity : run.finalEmotions) {
            maximum = Math.max(maximum, intensity);
        }
        assertEquals(maximum, run.finalEmotions[run.dominant.ordinal()]);
    }

    /**
     * Joue trois jours pour un profil.
     *
     * @param followed vrai pour le compagnon suivi, faux pour le compagnon ignoré
     * @return les valeurs finales et les compteurs du pilote
     */
    private static Run simulate(boolean followed) {
        Harness harness = new Harness();
        CompanionProfile profile = new CompanionProfile(new UUID(0x5EED0000L, followed ? 1L : 2L));
        profile.setOwnerUuid(OWNER_UUID);
        Run run = new Run();

        for (long now = 0L; now <= TOTAL_TICKS; now += NeedsSystem.PASS_TICKS) {
            int satietyBefore = profile.getNeed(NeedType.SATIETY);
            int energyBefore = profile.getNeed(NeedType.ENERGY);
            int attentionBefore = profile.getNeed(NeedType.ATTENTION);

            if (followed) {
                publishScheduled(harness.pilot, profile, now);
            }

            harness.pilot.tick(profile, now, followed);

            if (followed) {
                assertScheduledEffects(now, profile, satietyBefore, energyBefore, attentionBefore);
            }
            run.record(profile, now);
        }

        run.dominant = harness.emotions.dominant(profile);
        run.alerts = harness.alerts;
        run.rewinds = harness.rewinds;
        run.overflows = harness.overflows;
        return run;
    }

    /** Publie les événements dus à cet instant, dans l'ordre FED, SLEPT, INTERACTED. */
    private static void publishScheduled(SimulationPilot pilot, CompanionProfile profile, long now) {
        if (now % DAY_TICKS == 0L) {
            pilot.publish(CompanionEvent.of(profile.getUuid(), CompanionEventType.FED));
            pilot.publish(CompanionEvent.of(profile.getUuid(), CompanionEventType.SLEPT));
        }
        if (now % INTERACTION_INTERVAL_TICKS == 0L) {
            pilot.publish(CompanionEvent.of(profile.getUuid(), CompanionEventType.INTERACTED));
        }
    }

    /** Vérifie que l'événement publié à cet instant a bien remonté le besoin attendu. */
    private static void assertScheduledEffects(long now, CompanionProfile profile, int satietyBefore, int energyBefore,
        int attentionBefore) {
        if (now % DAY_TICKS == 0L) {
            assertRestored("FED", satietyBefore, 300, profile.getNeed(NeedType.SATIETY));
            assertRestored("SLEPT", energyBefore, 500, profile.getNeed(NeedType.ENERGY));
        }
        if (now % INTERACTION_INTERVAL_TICKS == 0L) {
            assertRestored("INTERACTED", attentionBefore, 150, profile.getNeed(NeedType.ATTENTION));
        }
    }

    /**
     * Vérifie qu'une restauration a produit au moins le gain minimal attendu.
     *
     * <p>
     * L'effet de l'événement est appliqué avant la décroissance de la même passe : le gain observé
     * peut donc être inférieur de un ou deux points au gain nominal.
     * </p>
     */
    private static void assertRestored(String label, int before, int minimumGain, int after) {
        int expected = Math.min(NeedType.MAX_VALUE, before + minimumGain);
        assertTrue(label + " : " + before + " -> " + after, after >= expected - RESTORE_TOLERANCE);
    }

    /** Compteurs et valeurs finales d'une exécution. */
    private static final class Run {

        private final int[] finalNeeds = new int[NeedType.values().length];
        private final int[] finalEmotions = new int[EmotionType.values().length];
        private EmotionType dominant = EmotionType.JOY;
        private long lastTick = -1L;
        private int alerts;
        private int rewinds;
        private int overflows;

        /** Enregistre l'état courant et vérifie les bornes du schéma à chaque passe. */
        private void record(CompanionProfile profile, long now) {
            this.lastTick = now;
            for (NeedType type : NeedType.values()) {
                int value = profile.getNeed(type);
                assertTrue(
                    "besoin " + type + " hors bornes à t=" + now + " : " + value,
                    value >= NeedType.MIN_VALUE && value <= NeedType.MAX_VALUE);
                this.finalNeeds[type.ordinal()] = value;
            }
            for (EmotionType type : EmotionType.values()) {
                int value = profile.getEmotion(type);
                assertTrue(
                    "émotion " + type + " hors bornes à t=" + now + " : " + value,
                    value >= EmotionType.MIN_INTENSITY && value <= EmotionType.MAX_INTENSITY);
                this.finalEmotions[type.ordinal()] = value;
            }
            int valence = profile.getValence();
            int arousal = profile.getArousal();
            assertTrue(
                "valence hors bornes à t=" + now + " : " + valence,
                valence >= EmotionType.MIN_VALENCE && valence <= EmotionType.MAX_VALENCE);
            assertTrue(
                "arousal hors bornes à t=" + now + " : " + arousal,
                arousal >= EmotionType.MIN_AROUSAL && arousal <= EmotionType.MAX_AROUSAL);
        }
    }

    /** Collaborateurs du pilote et compteurs du {@link SimulationPilot.Listener}. */
    private static final class Harness implements SimulationPilot.Listener {

        private final NeedsSystem needs = new NeedsSystem();
        private final EmotionSystem emotions = new EmotionSystem();
        private final CompanionEventBus bus = new CompanionEventBus((event, error) -> {});
        private final SimulationPilot pilot;
        private int alerts;
        private int rewinds;
        private int overflows;

        private Harness() {
            this.pilot = new SimulationPilot(this.needs, this.emotions, this.bus, this);
        }

        @Override
        public void onIgnoredLongTime(CompanionProfile profile) {
            this.alerts++;
        }

        @Override
        public void onClockRewind(CompanionProfile profile, long now) {
            this.rewinds++;
        }

        @Override
        public void onEventOverflow(UUID profileUuid, CompanionEvent event) {
            this.overflows++;
        }
    }
}
