package com.miyabi.companions.data;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import org.junit.Test;

public class CompanionProfileNbtTest {

    @Test
    public void roundTripsAllFields() {
        CompanionProfile profile = profile(1L, 2L);
        profile.setOwnerUuid(new UUID(3L, 4L));
        profile.setName("Miyabi");
        profile.setVariant((byte) 7);
        profile.setHome(0, 10, 64, -20);
        profile.setLastKnown(-1, -30, 70, 5, 45.5F);
        profile.setDespawnReason(DespawnReason.UNLOAD);
        profile.setFlags(CompanionProfile.FLAG_RETURN_HOME_PENDING);
        profile.setNeed(NeedType.SATIETY, 1000);
        profile.setNeed(NeedType.ENERGY, 0);
        profile.setNeed(NeedType.COMFORT, 555);
        profile.setNeed(NeedType.ATTENTION, 321);
        profile.setNeed(NeedType.SAFETY, 999);
        profile.setPersonality(Personality.of(ascendingTraits(10)));
        profile.setValence(-75);
        profile.setArousal(88);
        for (EmotionType emotion : EmotionType.values()) {
            profile.setEmotion(emotion, emotion.ordinal() * 10);
        }
        profile.setLastNeedsTick(123456L);
        profile.setLastMoodTick(120000L);

        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        List<CompanionProfile> result = CompanionProfileNbt.readData(root);

        assertEquals(1, result.size());
        CompanionProfile decoded = result.get(0);
        assertEquals(profile.getUuid(), decoded.getUuid());
        assertEquals(profile.getOwnerUuid(), decoded.getOwnerUuid());
        assertEquals("Miyabi", decoded.getName());
        assertEquals(7, decoded.getVariant());
        assertEquals(0, decoded.getHomeDimension());
        assertEquals(10, decoded.getHomeX());
        assertEquals(64, decoded.getHomeY());
        assertEquals(-20, decoded.getHomeZ());
        assertEquals(-1, decoded.getLastKnownDimension());
        assertEquals(-30, decoded.getLastKnownX());
        assertEquals(70, decoded.getLastKnownY());
        assertEquals(5, decoded.getLastKnownZ());
        assertEquals(45.5F, decoded.getLastKnownYaw(), 0.0F);
        assertEquals(DespawnReason.UNLOAD, decoded.getDespawnReason());
        assertTrue(decoded.hasFlag(CompanionProfile.FLAG_RETURN_HOME_PENDING));
        assertArrayEquals(needsOf(profile), needsOf(decoded));
        assertEquals(profile.getPersonality(), decoded.getPersonality());
        assertArrayEquals(moodOf(profile), moodOf(decoded));
        assertEquals(123456L, decoded.getLastNeedsTick());
        assertEquals(120000L, decoded.getLastMoodTick());
        assertFalse(decoded.isDirty());
    }

    @Test
    public void profileWithoutOwnerCannotBeWritten() {
        CompanionProfile profile = profile(1L, 2L);
        profile.setOwnerUuid(null);

        assertThrows(
            IllegalArgumentException.class,
            () -> CompanionProfileNbt.writeData(Collections.singletonList(profile)));
    }

    @Test
    public void missingOwnerIsRejectedOnStrictRead() {
        CompanionProfile profile = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10)
            .getCompoundTagAt(0)
            .removeTag("ownerMost");

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void negativeCoordinatesAndYawArePreserved() {
        CompanionProfile profile = profile(1L, 2L);
        profile.setLastKnown(-1, -123, 70, -456, -90.5F);

        CompanionProfile decoded = CompanionProfileNbt
            .readData(CompanionProfileNbt.writeData(Collections.singletonList(profile)))
            .get(0);

        assertEquals(-1, decoded.getLastKnownDimension());
        assertEquals(-123, decoded.getLastKnownX());
        assertEquals(70, decoded.getLastKnownY());
        assertEquals(-456, decoded.getLastKnownZ());
        assertEquals(-90.5F, decoded.getLastKnownYaw(), 0.0F);
    }

    @Test
    public void corruptProfileIsRejected() {
        CompanionProfile valid = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(valid));
        NBTTagList list = root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10);

        NBTTagCompound missingLeast = new NBTTagCompound();
        missingLeast.setLong(CompanionProfileNbt.KEY_UUID_MOST, 5L);
        list.appendTag(missingLeast);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void missingOptionalFieldsUseDefaults() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong(CompanionProfileNbt.KEY_UUID_MOST, 5L);
        tag.setLong(CompanionProfileNbt.KEY_UUID_LEAST, 6L);

        CompanionProfile profile = CompanionProfileNbt.read(tag);

        assertEquals("", profile.getName());
        assertEquals(0, profile.getVariant());
        assertEquals(DespawnReason.NONE, profile.getDespawnReason());
        assertEquals(0, profile.getFlags());
        assertEquals(0.0F, profile.getLastKnownYaw(), 0.0F);
        assertArrayEquals(CompanionProfile.defaultNeeds(), needsOf(profile));
        assertEquals(Personality.defaultFor(new UUID(5L, 6L)), profile.getPersonality());
        assertArrayEquals(CompanionProfile.defaultMood(), moodOf(profile));
        assertEquals(0L, profile.getLastNeedsTick());
        assertEquals(0L, profile.getLastMoodTick());
        assertFalse(profile.isDirty());
    }

    @Test
    public void duplicateProfilesCannotBeWritten() {
        CompanionProfile profile = profile(1L, 2L);
        List<CompanionProfile> profiles = new ArrayList<>();
        profiles.add(profile);
        profiles.add(profile);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.writeData(profiles));
    }

    @Test
    public void unknownProfileFieldIsRejected() {
        CompanionProfile profile = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10)
            .getCompoundTagAt(0)
            .setString("futureField", "must not be lost");

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void unknownDespawnReasonIsRejected() {
        CompanionProfile profile = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10)
            .getCompoundTagAt(0)
            .setByte(CompanionProfileNbt.KEY_DESPAWN_REASON, (byte) 99);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void profilesListWithNonCompoundElementsIsRejected() {
        NBTTagCompound root = new NBTTagCompound();
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) 2);
        NBTTagList list = new NBTTagList();
        list.appendTag(new NBTTagString("not-a-compound"));
        root.setTag(CompanionProfileNbt.KEY_PROFILES, list);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void malformedProfilesListIsRejectedBeforeMigration() {
        NBTTagCompound root = new NBTTagCompound();
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) 1);
        NBTTagList list = new NBTTagList();
        list.appendTag(new NBTTagString("not-a-compound"));
        root.setTag(CompanionProfileNbt.KEY_PROFILES, list);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
        assertEquals(1, root.getByte(CompanionProfileNbt.KEY_SCHEMA_VERSION));
    }

    @Test
    public void emptyProfilesListIsStillAccepted() {
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.<CompanionProfile>emptyList());

        assertTrue(
            CompanionProfileNbt.readData(root)
                .isEmpty());
    }

    @Test
    public void zeroOwnerIsRejectedOnStrictRead() {
        CompanionProfile profile = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        NBTTagCompound tag = profileTag(root);
        tag.setLong(CompanionProfileNbt.KEY_OWNER_MOST, 0L);
        tag.setLong(CompanionProfileNbt.KEY_OWNER_LEAST, 0L);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void futureSchemaIsRejected() {
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.<CompanionProfile>emptyList());
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) (CompanionProfile.CURRENT_SCHEMA_VERSION + 1));

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void unknownSchemaZeroIsRejected() {
        CompanionProfile profile = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) 0);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void schemaOneProfileIsMigratedWithDefaultsAndPreservedFields() {
        CompanionProfile original = profile(1L, 2L);
        original.setName("Ancien");
        original.setHome(0, 10, 64, -20);
        original.setLastKnown(-1, -30, 70, 5, 45.5F);
        original.setDespawnReason(DespawnReason.UNLOAD);
        original.setFlags(CompanionProfile.FLAG_LEGACY_ADOPTED);

        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(original));
        stripSchemaTwoFields(root, 1);

        List<CompanionProfile> result = CompanionProfileNbt.readData(root);

        assertEquals(2, root.getByte(CompanionProfileNbt.KEY_SCHEMA_VERSION));
        assertEquals(1, result.size());
        CompanionProfile decoded = result.get(0);
        assertEquals(original.getUuid(), decoded.getUuid());
        assertEquals(original.getOwnerUuid(), decoded.getOwnerUuid());
        assertEquals("Ancien", decoded.getName());
        assertEquals(-1, decoded.getLastKnownDimension());
        assertEquals(-30, decoded.getLastKnownX());
        assertEquals(70, decoded.getLastKnownY());
        assertEquals(5, decoded.getLastKnownZ());
        assertEquals(45.5F, decoded.getLastKnownYaw(), 0.0F);
        assertEquals(DespawnReason.UNLOAD, decoded.getDespawnReason());
        assertTrue(decoded.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED));
        assertArrayEquals(CompanionProfile.defaultNeeds(), needsOf(decoded));
        assertEquals(Personality.defaultFor(original.getUuid()), decoded.getPersonality());
        assertArrayEquals(CompanionProfile.defaultMood(), moodOf(decoded));
        assertEquals(0L, decoded.getLastNeedsTick());
        assertEquals(0L, decoded.getLastMoodTick());
        assertEquals(2, decoded.getSchemaVersion());
        assertFalse(decoded.isDirty());
    }

    @Test
    public void elevenProfilesSurviveSchemaOneMigration() {
        List<CompanionProfile> originals = new ArrayList<>();
        for (int i = 0; i < 11; i++) {
            CompanionProfile profile = profile(100L + i, 200L + i);
            profile.setOwnerUuid(new UUID(1000L + i, 2000L + i));
            profile.setName("Compagnon-" + i);
            originals.add(profile);
        }
        NBTTagCompound root = CompanionProfileNbt.writeData(originals);
        stripSchemaTwoFields(root, 1);

        List<CompanionProfile> migrated = CompanionProfileNbt.readData(root);

        assertEquals(11, migrated.size());
        for (int i = 0; i < 11; i++) {
            CompanionProfile expected = originals.get(i);
            CompanionProfile actual = migrated.get(i);
            assertEquals(expected.getUuid(), actual.getUuid());
            assertEquals(expected.getOwnerUuid(), actual.getOwnerUuid());
            assertEquals(expected.getName(), actual.getName());
            assertArrayEquals(CompanionProfile.defaultNeeds(), needsOf(actual));
            assertEquals(Personality.defaultFor(expected.getUuid()), actual.getPersonality());
            assertArrayEquals(CompanionProfile.defaultMood(), moodOf(actual));
            assertEquals(0L, actual.getLastNeedsTick());
            assertEquals(0L, actual.getLastMoodTick());
        }
    }

    @Test
    public void migrationDoesNotOverwriteExistingSchemaTwoFields() {
        CompanionProfile profile = profile(1L, 2L);
        profile.setNeed(NeedType.SATIETY, 123);
        profile.setPersonality(Personality.of(ascendingTraits(10)));
        profile.setValence(-42);
        profile.setLastNeedsTick(777L);
        profile.setLastMoodTick(888L);

        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) 1);

        CompanionProfile decoded = CompanionProfileNbt.readData(root)
            .get(0);

        assertEquals(2, root.getByte(CompanionProfileNbt.KEY_SCHEMA_VERSION));
        assertEquals(123, decoded.getNeed(NeedType.SATIETY));
        assertEquals(profile.getPersonality(), decoded.getPersonality());
        assertEquals(-42, decoded.getValence());
        assertEquals(777L, decoded.getLastNeedsTick());
        assertEquals(888L, decoded.getLastMoodTick());
    }

    @Test
    public void wrongNeedsLengthIsRejected() {
        NBTTagCompound root = rootWith(profile(1L, 2L));
        profileTag(root).setIntArray(CompanionProfileNbt.KEY_NEEDS, new int[] { 800, 800, 800, 800 });

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void needOutOfRangeIsRejected() {
        NBTTagCompound high = rootWith(profile(1L, 2L));
        profileTag(high).setIntArray(CompanionProfileNbt.KEY_NEEDS, new int[] { 800, 800, 800, 800, 1001 });
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(high));

        NBTTagCompound low = rootWith(profile(1L, 2L));
        profileTag(low).setIntArray(CompanionProfileNbt.KEY_NEEDS, new int[] { 800, 800, 800, 800, -1 });
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(low));
    }

    @Test
    public void invalidPersonalityIsRejected() {
        NBTTagCompound wrongLength = rootWith(profile(1L, 2L));
        profileTag(wrongLength).setByteArray(CompanionProfileNbt.KEY_PERSONALITY, new byte[8]);
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(wrongLength));

        NBTTagCompound tooHigh = rootWith(profile(1L, 2L));
        byte[] high = new byte[PersonalityTrait.values().length];
        high[PersonalityTrait.COURAGE.ordinal()] = (byte) 101;
        profileTag(tooHigh).setByteArray(CompanionProfileNbt.KEY_PERSONALITY, high);
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(tooHigh));

        NBTTagCompound tooLow = rootWith(profile(1L, 2L));
        byte[] low = new byte[PersonalityTrait.values().length];
        low[PersonalityTrait.PATIENCE.ordinal()] = (byte) -1;
        profileTag(tooLow).setByteArray(CompanionProfileNbt.KEY_PERSONALITY, low);
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(tooLow));
    }

    @Test
    public void invalidMoodIsRejected() {
        NBTTagCompound wrongLength = rootWith(profile(1L, 2L));
        profileTag(wrongLength).setByteArray(CompanionProfileNbt.KEY_MOOD, new byte[9]);
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(wrongLength));

        NBTTagCompound valence = rootWith(profile(1L, 2L));
        profileTag(valence).setByteArray(CompanionProfileNbt.KEY_MOOD, moodWith(EmotionType.VALENCE_INDEX, (byte) 101));
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(valence));

        NBTTagCompound arousal = rootWith(profile(1L, 2L));
        profileTag(arousal).setByteArray(CompanionProfileNbt.KEY_MOOD, moodWith(EmotionType.AROUSAL_INDEX, (byte) -1));
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(arousal));

        NBTTagCompound emotion = rootWith(profile(1L, 2L));
        profileTag(emotion)
            .setByteArray(CompanionProfileNbt.KEY_MOOD, moodWith(EmotionType.JOY.getMoodIndex(), (byte) 101));
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(emotion));
    }

    @Test
    public void negativeTimestampIsRejected() {
        NBTTagCompound needs = rootWith(profile(1L, 2L));
        profileTag(needs).setLong(CompanionProfileNbt.KEY_LAST_NEEDS_TICK, -1L);
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(needs));

        NBTTagCompound mood = rootWith(profile(1L, 2L));
        profileTag(mood).setLong(CompanionProfileNbt.KEY_LAST_MOOD_TICK, -1L);
        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(mood));
    }

    @Test
    public void missingSchemaTwoFieldIsRejectedOnStrictRead() {
        NBTTagCompound root = rootWith(profile(1L, 2L));
        profileTag(root).removeTag(CompanionProfileNbt.KEY_NEEDS);

        assertThrows(IllegalArgumentException.class, () -> CompanionProfileNbt.readData(root));
    }

    @Test
    public void syntheticMigrationFrom1To2RunsAndBumpsSchema() {
        CompanionProfile profile = profile(1L, 2L);
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.singletonList(profile));
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) 1);

        ProfileMigrations.Step step = new ProfileMigrations.Step() {

            @Override
            public void apply(NBTTagCompound migrationRoot) {
                NBTTagList list = migrationRoot.getTagList(CompanionProfileNbt.KEY_PROFILES, 10);
                for (int i = 0; i < list.tagCount(); i++) {
                    list.getCompoundTagAt(i)
                        .setBoolean("syntheticPhase3Field", true);
                }
            }
        };

        ProfileMigrations.migrate(root, 1, 2, Collections.singletonList(step));

        assertEquals(2, root.getByte(CompanionProfileNbt.KEY_SCHEMA_VERSION));
        NBTTagList migrated = root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10);
        assertTrue(
            migrated.getCompoundTagAt(0)
                .getBoolean("syntheticPhase3Field"));
    }

    @Test
    public void migrationWithoutStepFailsExplicitly() {
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.<CompanionProfile>emptyList());
        assertThrows(
            IllegalStateException.class,
            () -> ProfileMigrations.migrate(root, 1, 2, Collections.<ProfileMigrations.Step>emptyList()));
    }

    @Test
    public void sixteenProfilesStayUnderSixKilobytes() throws IOException {
        List<CompanionProfile> profiles = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            CompanionProfile profile = profile(i + 1L, i + 100L);
            profile.setName("Compagnon-" + i);
            profile.setHome(0, i * 100, 64, -i * 50);
            profile.setLastKnown(0, i * 100, 64, -i * 50, i * 10.0F);
            profiles.add(profile);
        }

        NBTTagCompound root = CompanionProfileNbt.writeData(profiles);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        CompressedStreamTools.write(root, output);
        output.flush();

        assertTrue("NBT trop volumineux: " + bytes.size() + " octets", bytes.size() <= 16 * 6144);
        assertFalse(
            CompanionProfileNbt.readData(root)
                .isEmpty());
    }

    private static CompanionProfile profile(long uuidMost, long uuidLeast) {
        CompanionProfile profile = new CompanionProfile(new UUID(uuidMost, uuidLeast));
        profile.setOwnerUuid(new UUID(1000L + uuidMost, 2000L + uuidLeast));
        profile.setHome(0, 0, 64, 0);
        profile.setLastKnown(0, 0, 64, 0, 0.0F);
        return profile;
    }

    private static int[] ascendingTraits(int start) {
        int[] values = new int[PersonalityTrait.values().length];
        for (int i = 0; i < values.length; i++) {
            values[i] = start + i;
        }
        return values;
    }

    private static int[] needsOf(CompanionProfile profile) {
        int[] values = new int[NeedType.values().length];
        for (NeedType type : NeedType.values()) {
            values[type.ordinal()] = profile.getNeed(type);
        }
        return values;
    }

    private static int[] moodOf(CompanionProfile profile) {
        int[] values = new int[EmotionType.MOOD_LENGTH];
        values[EmotionType.VALENCE_INDEX] = profile.getValence();
        values[EmotionType.AROUSAL_INDEX] = profile.getArousal();
        for (EmotionType emotion : EmotionType.values()) {
            values[emotion.getMoodIndex()] = profile.getEmotion(emotion);
        }
        return values;
    }

    private static NBTTagCompound rootWith(CompanionProfile profile) {
        return CompanionProfileNbt.writeData(Collections.singletonList(profile));
    }

    private static NBTTagCompound profileTag(NBTTagCompound root) {
        return root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10)
            .getCompoundTagAt(0);
    }

    private static byte[] moodWith(int index, byte value) {
        byte[] mood = CompanionProfileNbt.toBytes(CompanionProfile.defaultMood());
        mood[index] = value;
        return mood;
    }

    private static void stripSchemaTwoFields(NBTTagCompound root, int version) {
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) version);
        NBTTagList list = root.getTagList(CompanionProfileNbt.KEY_PROFILES, 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            tag.removeTag(CompanionProfileNbt.KEY_NEEDS);
            tag.removeTag(CompanionProfileNbt.KEY_PERSONALITY);
            tag.removeTag(CompanionProfileNbt.KEY_MOOD);
            tag.removeTag(CompanionProfileNbt.KEY_LAST_NEEDS_TICK);
            tag.removeTag(CompanionProfileNbt.KEY_LAST_MOOD_TICK);
        }
    }
}
