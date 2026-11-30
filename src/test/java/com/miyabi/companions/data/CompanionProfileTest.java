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

    private static String repeat(char character, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(character);
        }
        return builder.toString();
    }
}
