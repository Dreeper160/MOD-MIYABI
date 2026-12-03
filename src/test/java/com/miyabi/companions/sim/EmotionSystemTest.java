package com.miyabi.companions.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionEventType;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.EmotionType;
import com.miyabi.companions.data.NeedType;
import com.miyabi.companions.data.Personality;
import com.miyabi.companions.data.PersonalityTrait;

public class EmotionSystemTest {

    private final EmotionSystem system = new EmotionSystem();

    @Test
    public void dominanceUsesTheFixedEmotionOrderOnTies() {
        CompanionProfile profile = profile();
        for (EmotionType emotion : EmotionType.values()) {
            profile.setEmotion(emotion, 50);
        }

        assertEquals(EmotionType.JOY, system.dominant(profile));

        profile.setEmotion(EmotionType.SADNESS, 51);
        assertEquals(EmotionType.SADNESS, system.dominant(profile));
    }

    @Test
    public void courageReducesFearGain() {
        CompanionProfile lowCourage = profile();
        CompanionProfile highCourage = profile();
        lowCourage.setPersonality(Personality.of(traitsWith(PersonalityTrait.COURAGE, 20)));
        highCourage.setPersonality(Personality.of(traitsWith(PersonalityTrait.COURAGE, 80)));

        system.applyEvent(lowCourage, event(lowCourage, CompanionEventType.DANGER, 100));
        system.applyEvent(highCourage, event(highCourage, CompanionEventType.DANGER, 100));

        assertTrue(lowCourage.getEmotion(EmotionType.FEAR) > highCourage.getEmotion(EmotionType.FEAR));
    }

    @Test
    public void lowSafetyRaisesTheFearBaseline() {
        CompanionProfile profile = profile();
        profile.setNeed(NeedType.SATIETY, 1000);
        profile.setNeed(NeedType.ENERGY, 1000);
        profile.setNeed(NeedType.COMFORT, 1000);
        profile.setNeed(NeedType.ATTENTION, 1000);
        profile.setNeed(NeedType.SAFETY, 0);
        profile.setLastMoodTick(1000L);

        for (int pass = 1; pass <= 12; pass++) {
            system.advance(profile, 1000L + pass * 20L, noEvents());
        }

        assertTrue(profile.getEmotion(EmotionType.FEAR) > 0);
        assertEquals(EmotionType.FEAR, system.dominant(profile));
    }

    @Test
    public void impulseDecaysMonotonicallyWithoutOvershoot() {
        CompanionProfile profile = profile();
        profile.setEmotion(EmotionType.JOY, 100);
        profile.setLastMoodTick(1000L);
        int previous = 100;

        for (int pass = 1; pass <= 10; pass++) {
            system.advance(profile, 1000L + pass * 20L, noEvents());
            int current = profile.getEmotion(EmotionType.JOY);
            assertTrue(current <= previous);
            assertTrue(current >= 0);
            previous = current;
        }

        assertTrue(previous < 100);
    }

    @Test
    public void emotionsStayBoundedAfterRepeatedEventsAndPasses() {
        CompanionProfile profile = profile();
        profile.setLastMoodTick(1000L);

        for (int i = 0; i < 500; i++) {
            profile.setNeed(NeedType.SATIETY, (i * 137) % 1001);
            profile.setNeed(NeedType.ENERGY, (i * 211) % 1001);
            profile.setNeed(NeedType.COMFORT, (i * 307) % 1001);
            profile.setNeed(NeedType.ATTENTION, (i * 401) % 1001);
            profile.setNeed(NeedType.SAFETY, (i * 503) % 1001);
            profile.setEmotion(EmotionType.JOY, (i * 17) % 101);
            profile.setEmotion(EmotionType.FEAR, (i * 29) % 101);

            CompanionEventType type = i % 3 == 0 ? CompanionEventType.DANGER
                : (i % 3 == 1 ? CompanionEventType.RETURNED_HOME : CompanionEventType.FED);
            system.applyEvent(profile, event(profile, type, i % 101));
            system.advance(profile, 1020L + i * 20L, noEvents());

            for (EmotionType emotion : EmotionType.values()) {
                int intensity = profile.getEmotion(emotion);
                assertTrue("emotion " + emotion, intensity >= EmotionType.MIN_INTENSITY);
                assertTrue("emotion " + emotion, intensity <= EmotionType.MAX_INTENSITY);
            }
            assertTrue(profile.getValence() >= EmotionType.MIN_VALENCE);
            assertTrue(profile.getValence() <= EmotionType.MAX_VALENCE);
            assertTrue(profile.getArousal() >= EmotionType.MIN_AROUSAL);
            assertTrue(profile.getArousal() <= EmotionType.MAX_AROUSAL);
        }
    }

    @Test
    public void eventForAnotherProfileIsIgnored() {
        CompanionProfile profile = profile();
        CompanionProfile other = new CompanionProfile(new UUID(9L, 10L));
        for (EmotionType emotion : EmotionType.values()) {
            profile.setEmotion(emotion, 0);
        }

        system.applyEvent(profile, event(other, CompanionEventType.FED, 100));

        for (EmotionType emotion : EmotionType.values()) {
            assertEquals(0, profile.getEmotion(emotion));
        }
    }

    private static CompanionProfile profile() {
        return new CompanionProfile(new UUID(1L, 2L));
    }

    private static CompanionEvent event(CompanionProfile profile, CompanionEventType type, int intensity) {
        return new CompanionEvent(profile.getUuid(), type, intensity);
    }

    private static List<CompanionEvent> noEvents() {
        return Collections.emptyList();
    }

    private static int[] traitsWith(PersonalityTrait changed, int value) {
        int[] traits = new int[PersonalityTrait.values().length];
        for (int i = 0; i < traits.length; i++) {
            traits[i] = 50;
        }
        traits[changed.ordinal()] = value;
        return traits;
    }
}
