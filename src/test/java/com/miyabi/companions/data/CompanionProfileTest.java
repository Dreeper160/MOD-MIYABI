package com.miyabi.companions.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

public class CompanionProfileTest {

    @Test
    public void rejectsNullUuid() {
        assertThrows(IllegalArgumentException.class, () -> new CompanionProfile(null));
    }

    @Test
    public void nameIsLimitedTo64Characters() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));

        profile.setName(repeat('a', CompanionProfile.MAX_NAME_LENGTH));
        assertEquals(
            64,
            profile.getName()
                .length());

        profile.setName(repeat('b', CompanionProfile.MAX_NAME_LENGTH + 1));
        assertEquals(
            64,
            profile.getName()
                .length());
        assertEquals(repeat('b', 64), profile.getName());
    }

    @Test
    public void nullNameBecomesEmpty() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));
        profile.setName(null);
        assertEquals("", profile.getName());
    }

    @Test
    public void nameTruncationDoesNotSplitSurrogatePair() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < 63; i++) {
            name.append('a');
        }
        name.append('\uD83D')
            .append('\uDE00')
            .append('x');

        profile.setName(name.toString());

        assertEquals(
            63,
            profile.getName()
                .length());
        assertFalse(
            Character.isHighSurrogate(
                profile.getName()
                    .charAt(
                        profile.getName()
                            .length() - 1)));
    }

    @Test
    public void ownerIsOptional() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));
        assertNull(profile.getOwnerUuid());

        UUID owner = new UUID(2L, 3L);
        profile.setOwnerUuid(owner);
        assertEquals(owner, profile.getOwnerUuid());

        profile.setOwnerUuid(null);
        assertNull(profile.getOwnerUuid());
    }

    @Test
    public void flagsCanBeSetAndClearedIndependently() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));

        profile.setFlag(CompanionProfile.FLAG_LEGACY_ADOPTED);
        profile.setFlag(CompanionProfile.FLAG_RETURN_HOME_PENDING);
        assertTrue(profile.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED));
        assertTrue(profile.hasFlag(CompanionProfile.FLAG_RETURN_HOME_PENDING));

        profile.clearFlag(CompanionProfile.FLAG_LEGACY_ADOPTED);
        assertFalse(profile.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED));
        assertTrue(profile.hasFlag(CompanionProfile.FLAG_RETURN_HOME_PENDING));
    }

    @Test
    public void despawnReasonDefaultsToNoneAndNullIsNormalized() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));
        assertEquals(DespawnReason.NONE, profile.getDespawnReason());

        profile.setDespawnReason(DespawnReason.UNLOAD);
        assertEquals(DespawnReason.UNLOAD, profile.getDespawnReason());

        profile.setDespawnReason(null);
        assertEquals(DespawnReason.NONE, profile.getDespawnReason());
    }

    @Test
    public void positionsAreStoredAsIntegers() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));
        profile.setHome(0, -12, 64, 30000000);
        profile.setLastKnown(-1, -7, 12, 42, -90.5F);

        assertEquals(0, profile.getHomeDimension());
        assertEquals(-12, profile.getHomeX());
        assertEquals(64, profile.getHomeY());
        assertEquals(30000000, profile.getHomeZ());

        assertEquals(-1, profile.getLastKnownDimension());
        assertEquals(-7, profile.getLastKnownX());
        assertEquals(12, profile.getLastKnownY());
        assertEquals(42, profile.getLastKnownZ());
        assertEquals(-90.5F, profile.getLastKnownYaw(), 0.0F);
    }

    @Test
    public void despawnReasonIdsAreStableAndUnknownIdsAreSafe() {
        assertEquals((byte) 0, DespawnReason.NONE.getId());
        assertEquals((byte) 1, DespawnReason.UNLOAD.getId());
        assertEquals((byte) 2, DespawnReason.OWNER_OFFLINE.getId());
        assertEquals((byte) 3, DespawnReason.DEATH.getId());
        assertEquals((byte) 4, DespawnReason.ADMIN.getId());
        assertEquals(DespawnReason.NONE, DespawnReason.fromId((byte) 99));
    }

    @Test
    public void newProfileUsesSchemaTwoDefaults() {
        UUID uuid = new UUID(7L, 8L);
        CompanionProfile profile = new CompanionProfile(uuid);

        assertEquals(2, profile.getSchemaVersion());
        assertEquals(Personality.defaultFor(uuid), profile.getPersonality());

        int[] needs = CompanionProfile.defaultNeeds();
        for (NeedType type : NeedType.values()) {
            assertEquals(needs[type.ordinal()], profile.getNeed(type));
        }

        int[] mood = CompanionProfile.defaultMood();
        assertEquals(mood[EmotionType.VALENCE_INDEX], profile.getValence());
        assertEquals(mood[EmotionType.AROUSAL_INDEX], profile.getArousal());
        for (EmotionType emotion : EmotionType.values()) {
            assertEquals(mood[emotion.getMoodIndex()], profile.getEmotion(emotion));
        }

        assertEquals(0L, profile.getLastNeedsTick());
        assertEquals(0L, profile.getLastMoodTick());
        assertFalse(profile.isDirty());
    }

    @Test
    public void needsAreClampedToTheirBounds() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));

        profile.setNeed(NeedType.SATIETY, -5);
        assertEquals(NeedType.MIN_VALUE, profile.getNeed(NeedType.SATIETY));

        profile.setNeed(NeedType.SATIETY, 1001);
        assertEquals(NeedType.MAX_VALUE, profile.getNeed(NeedType.SATIETY));
    }

    @Test
    public void moodComponentsAreClampedToTheirOwnBounds() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));

        profile.setValence(-101);
        assertEquals(EmotionType.MIN_VALENCE, profile.getValence());
        profile.setValence(101);
        assertEquals(EmotionType.MAX_VALENCE, profile.getValence());

        profile.setArousal(-1);
        assertEquals(EmotionType.MIN_AROUSAL, profile.getArousal());
        profile.setArousal(101);
        assertEquals(EmotionType.MAX_AROUSAL, profile.getArousal());

        profile.setEmotion(EmotionType.JOY, -1);
        assertEquals(EmotionType.MIN_INTENSITY, profile.getEmotion(EmotionType.JOY));
        profile.setEmotion(EmotionType.JOY, 101);
        assertEquals(EmotionType.MAX_INTENSITY, profile.getEmotion(EmotionType.JOY));
    }

    @Test
    public void personalityNullFallsBackToTheUuidDefault() {
        UUID uuid = new UUID(1L, 1L);
        CompanionProfile profile = new CompanionProfile(uuid);
        profile.setPersonality(Personality.of(filledTraits(10)));

        profile.setPersonality(null);

        assertEquals(Personality.defaultFor(uuid), profile.getPersonality());
    }

    @Test
    public void dirtyFlagOnlyTracksActualChanges() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));
        assertFalse(profile.isDirty());

        profile.setNeed(NeedType.SATIETY, profile.getNeed(NeedType.SATIETY));
        assertFalse(profile.isDirty());

        profile.setNeed(NeedType.SATIETY, 900);
        assertTrue(profile.isDirty());

        profile.markClean();
        assertFalse(profile.isDirty());

        profile.setNeed(NeedType.SATIETY, 900);
        assertFalse(profile.isDirty());

        profile.setOwnerUuid(null);
        assertFalse(profile.isDirty());

        profile.setOwnerUuid(new UUID(2L, 3L));
        assertTrue(profile.isDirty());
    }

    @Test
    public void negativeTimestampsAreRejected() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));

        assertThrows(IllegalArgumentException.class, () -> profile.setLastNeedsTick(-1L));
        assertThrows(IllegalArgumentException.class, () -> profile.setLastMoodTick(-1L));
    }

    @Test
    public void timestampsAcceptZeroAndLargeValues() {
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 1L));

        profile.setLastNeedsTick(0L);
        profile.setLastMoodTick(Long.MAX_VALUE);

        assertEquals(0L, profile.getLastNeedsTick());
        assertEquals(Long.MAX_VALUE, profile.getLastMoodTick());
    }

    private static int[] filledTraits(int value) {
        int[] values = new int[PersonalityTrait.values().length];
        for (int i = 0; i < values.length; i++) {
            values[i] = value;
        }
        return values;
    }

    private static String repeat(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }
}
