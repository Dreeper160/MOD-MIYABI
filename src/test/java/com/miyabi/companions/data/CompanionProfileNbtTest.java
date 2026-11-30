package com.miyabi.companions.data;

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
    public void futureSchemaIsRejected() {
        NBTTagCompound root = CompanionProfileNbt.writeData(Collections.<CompanionProfile>emptyList());
        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) (CompanionProfile.CURRENT_SCHEMA_VERSION + 1));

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
}
