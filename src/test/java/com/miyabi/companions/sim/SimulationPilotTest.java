package com.miyabi.companions.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.EmotionType;
import com.miyabi.companions.data.NeedType;

public class SimulationPilotTest {

    private final NeedsSystem needs = new NeedsSystem();
    private final EmotionSystem emotions = new EmotionSystem();
    private final Recorder recorder = new Recorder();
    private final SimulationPilot pilot = new SimulationPilot(
        needs,
        emotions,
        new CompanionEventBus((event, error) -> {}),
        recorder);

    @Test
    public void bufferedEventIsAppliedExactlyOnce() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 500);
        profile.setLastNeedsTick(1000L);
        profile.setLastMoodTick(1000L);

        pilot.publish(event(profile, CompanionEventType.FED, 100));
        assertTrue(pilot.tick(profile, 1000L, false));
        assertEquals(900, profile.getNeed(NeedType.SATIETY));

        pilot.tick(profile, 1000L, false);
        assertEquals(900, profile.getNeed(NeedType.SATIETY));
    }

    @Test
    public void eventForAnotherProfileIsNotConsumed() {
        CompanionProfile profile = profile();
        CompanionProfile other = new CompanionProfile(new UUID(9L, 10L));
        profile.setNeed(NeedType.SATIETY, 500);
        profile.setLastNeedsTick(1000L);

        pilot.publish(event(other, CompanionEventType.FED, 100));

        pilot.tick(profile, 1000L, false);
        assertEquals(500, profile.getNeed(NeedType.SATIETY));
    }

    @Test
    public void ignoredLongTimeIsReportedOnce() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.ATTENTION, 200);
        profile.setLastNeedsTick(1000L);
        profile.setLastMoodTick(1000L);

        pilot.tick(profile, 1020L, false);
        pilot.tick(profile, 1040L, false);

        assertEquals(1, recorder.ignoredCount);
        assertEquals(profile.getUuid(), recorder.lastIgnored);
    }

    @Test
    public void clockRewindResynchronizesWithoutDecay() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 800);
        profile.setLastNeedsTick(5000L);
        profile.setLastMoodTick(5000L);

        pilot.tick(profile, 1000L, false);

        assertEquals(1, recorder.rewindCount);
        assertEquals(1000L, profile.getLastNeedsTick());
        assertEquals(1000L, profile.getLastMoodTick());
        assertEquals(800, profile.getNeed(NeedType.SATIETY));
    }

    @Test
    public void clockRewindOnlyResetsTheTimestampThatIsAhead() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 800);
        profile.setLastNeedsTick(1000L);
        profile.setLastMoodTick(5000L);

        pilot.tick(profile, 2000L, false);

        assertTrue(profile.getNeed(NeedType.SATIETY) < 800);
        assertEquals(2000L, profile.getLastMoodTick());
        assertEquals(1, recorder.rewindCount);
    }

    @Test
    public void simulateAppliesElapsedTicksAndLeavesNoFutureTimestamp() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 500);
        profile.setLastNeedsTick(1000L);
        profile.setLastMoodTick(1000L);

        assertTrue(pilot.simulate(profile, 10000L, 12000L));

        assertEquals(361, profile.getNeed(NeedType.SATIETY));
        assertEquals(12000L, profile.getLastNeedsTick());
        assertEquals(12000L, profile.getLastMoodTick());
    }

    @Test
    public void simulateNearWorldStartAppliesAvailableDecay() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 500);
        profile.setLastNeedsTick(0L);
        profile.setLastMoodTick(0L);

        pilot.simulate(profile, 24000L, 500L);

        assertTrue(profile.getNeed(NeedType.SATIETY) < 500);
        assertEquals(500L, profile.getLastNeedsTick());
    }

    @Test
    public void simulateRejectsNonPositiveDurations() {
        CompanionProfile profile = profile();

        assertThrows(IllegalArgumentException.class, () -> pilot.simulate(profile, 0L, 1000L));
        assertThrows(IllegalArgumentException.class, () -> pilot.simulate(profile, -1L, 1000L));
    }

    @Test
    public void restoreDelegatesToTheNeedsSystemAndClamps() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 900);

        assertTrue(pilot.restore(profile, NeedType.SATIETY, 400));
        assertEquals(1000, profile.getNeed(NeedType.SATIETY));
    }

    @Test
    public void fullBufferDropsTheOldestEventAndKeepsTheNewest() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SAFETY, 800);
        profile.setLastNeedsTick(1000L);
        profile.setLastMoodTick(1000L);

        for (int i = 0; i < SimulationPilot.MAX_PENDING_EVENTS_PER_PROFILE; i++) {
            pilot.publish(event(profile, CompanionEventType.INTERACTED, 100));
        }
        pilot.publish(event(profile, CompanionEventType.DANGER, 100));

        pilot.tick(profile, 1000L, false);

        assertEquals(1, recorder.overflowCount);
        assertEquals("le DANGER le plus récent doit être conservé", 400, profile.getNeed(NeedType.SAFETY));
    }

    @Test
    public void eventsDrainedByTheNeedsPassReachTheEmotionsPass() {
        CompanionProfile forwarded = profile();
        forwarded.setLastNeedsTick(1000L);
        forwarded.setLastMoodTick(1000L);
        forwarded.setEmotion(EmotionType.FEAR, 0);

        pilot.publish(event(forwarded, CompanionEventType.DANGER, 100));
        SimulationPilot.NeedsPass pass = pilot.tickNeeds(forwarded, 1000L, false);
        assertEquals(
            "la passe de besoins doit rendre l'événement consommé",
            1,
            pass.events()
                .size());
        assertEquals("les besoins seuls ne touchent pas à la peur", 0, forwarded.getEmotion(EmotionType.FEAR));

        pilot.tickEmotions(forwarded, 1000L, pass.events());
        assertTrue("l'événement rendu doit produire la peur attendue", forwarded.getEmotion(EmotionType.FEAR) > 0);

        // Contrôle : même événement, même passe de besoins, mais liste non transmise. La peur
        // doit rester nulle — sinon le test ne prouverait pas que c'est bien la transmission qui
        // porte l'effet. Les deux profils ont la même graine, donc la même personnalité.
        CompanionProfile lost = profile();
        lost.setLastNeedsTick(1000L);
        lost.setLastMoodTick(1000L);
        lost.setEmotion(EmotionType.FEAR, 0);
        pilot.publish(event(lost, CompanionEventType.DANGER, 100));
        assertEquals(
            1,
            pilot.tickNeeds(lost, 1000L, false)
                .events()
                .size());
        pilot.tickEmotions(lost, 1000L, null);
        assertEquals("sans transmission, la peur ne doit pas bouger", 0, lost.getEmotion(EmotionType.FEAR));
    }

    @Test
    public void nullArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> pilot.tick(null, 0L, false));
        assertThrows(IllegalArgumentException.class, () -> pilot.publish(null));
    }

    private static CompanionProfile profile() {
        return new CompanionProfile(new UUID(1L, 2L));
    }

    private static CompanionEvent event(CompanionProfile profile, CompanionEventType type, int intensity) {
        return new CompanionEvent(profile.getUuid(), type, intensity);
    }

    private static final class Recorder implements SimulationPilot.Listener {

        private int ignoredCount;
        private int rewindCount;
        private int overflowCount;
        private UUID lastIgnored;

        @Override
        public void onIgnoredLongTime(CompanionProfile profile) {
            this.ignoredCount++;
            this.lastIgnored = profile.getUuid();
        }

        @Override
        public void onClockRewind(CompanionProfile profile, long now) {
            this.rewindCount++;
        }

        @Override
        public void onEventOverflow(UUID profileUuid, CompanionEvent droppedEvent) {
            this.overflowCount++;
        }
    }
}
