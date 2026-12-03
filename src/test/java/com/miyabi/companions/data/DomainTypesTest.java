package com.miyabi.companions.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DomainTypesTest {

    @Test
    public void needIdsAndThresholdsAreStable() {
        assertEquals(5, NeedType.values().length);
        assertEquals(0, NeedType.SATIETY.getId());
        assertEquals(1, NeedType.ENERGY.getId());
        assertEquals(2, NeedType.COMFORT.getId());
        assertEquals(3, NeedType.ATTENTION.getId());
        assertEquals(4, NeedType.SAFETY.getId());

        assertEquals(0, NeedType.MIN_VALUE);
        assertEquals(1000, NeedType.MAX_VALUE);
        assertEquals(200, NeedType.CRITICAL_THRESHOLD);
        assertEquals(350, NeedType.ALERT_THRESHOLD);

        for (NeedType type : NeedType.values()) {
            assertSame(type, NeedType.fromIdOrNull(type.getId()));
        }
        assertNull(NeedType.fromIdOrNull(99));
    }

    @Test
    public void emotionIdsAndMoodLayoutAreStable() {
        assertEquals(8, EmotionType.values().length);
        assertEquals(0, EmotionType.JOY.getId());
        assertEquals(1, EmotionType.SADNESS.getId());
        assertEquals(2, EmotionType.CURIOSITY.getId());
        assertEquals(3, EmotionType.FEAR.getId());
        assertEquals(4, EmotionType.FRUSTRATION.getId());
        assertEquals(5, EmotionType.EXCITEMENT.getId());
        assertEquals(6, EmotionType.CALM.getId());
        assertEquals(7, EmotionType.PRIDE.getId());

        assertEquals(10, EmotionType.MOOD_LENGTH);
        assertEquals(0, EmotionType.VALENCE_INDEX);
        assertEquals(1, EmotionType.AROUSAL_INDEX);
        assertEquals(2, EmotionType.EMOTION_INDEX_OFFSET);
        assertEquals(-100, EmotionType.MIN_VALENCE);
        assertEquals(100, EmotionType.MAX_VALENCE);
        assertEquals(0, EmotionType.MIN_AROUSAL);
        assertEquals(100, EmotionType.MAX_AROUSAL);
        assertEquals(0, EmotionType.MIN_INTENSITY);
        assertEquals(100, EmotionType.MAX_INTENSITY);

        for (EmotionType emotion : EmotionType.values()) {
            assertEquals(2 + emotion.ordinal(), emotion.getMoodIndex());
            assertSame(emotion, EmotionType.fromIdOrNull(emotion.getId()));
        }
        assertNull(EmotionType.fromIdOrNull(99));
    }

    @Test
    public void personalityTraitIdsAreStable() {
        assertEquals(9, PersonalityTrait.values().length);
        assertEquals(0, PersonalityTrait.CURIOSITY.getId());
        assertEquals(1, PersonalityTrait.DISCIPLINE.getId());
        assertEquals(2, PersonalityTrait.COURAGE.getId());
        assertEquals(3, PersonalityTrait.INTELLIGENCE.getId());
        assertEquals(4, PersonalityTrait.SOCIABILITY.getId());
        assertEquals(5, PersonalityTrait.AFFECTION.getId());
        assertEquals(6, PersonalityTrait.PATIENCE.getId());
        assertEquals(7, PersonalityTrait.MOTIVATION.getId());
        assertEquals(8, PersonalityTrait.INDEPENDENCE.getId());

        for (PersonalityTrait trait : PersonalityTrait.values()) {
            assertSame(trait, PersonalityTrait.fromIdOrNull(trait.getId()));
        }
        assertNull(PersonalityTrait.fromIdOrNull(99));
    }

    @Test
    public void eventIdsAreStable() {
        assertEquals(9, CompanionEventType.values().length);
        assertEquals(0, CompanionEventType.INTERACTED.getId());
        assertEquals(1, CompanionEventType.FED.getId());
        assertEquals(2, CompanionEventType.SLEPT.getId());
        assertEquals(3, CompanionEventType.TASK_DONE.getId());
        assertEquals(4, CompanionEventType.TASK_FAILED.getId());
        assertEquals(5, CompanionEventType.DANGER.getId());
        assertEquals(6, CompanionEventType.SOCIALIZED.getId());
        assertEquals(7, CompanionEventType.IGNORED_LONG_TIME.getId());
        assertEquals(8, CompanionEventType.RETURNED_HOME.getId());

        for (CompanionEventType type : CompanionEventType.values()) {
            assertSame(type, CompanionEventType.fromIdOrNull(type.getId()));
        }
        assertNull(CompanionEventType.fromIdOrNull(99));
    }

    @Test
    public void defaultNeedAndMoodLengthsMatchTheirEnums() {
        assertTrue(CompanionProfile.defaultNeeds().length == NeedType.values().length);
        assertTrue(CompanionProfile.defaultMood().length == EmotionType.MOOD_LENGTH);
    }
}
