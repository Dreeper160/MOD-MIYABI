package com.miyabi.companions.lifecycle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.DespawnReason;

public class LegacyProfileFactoryTest {

    @Test
    public void createsAProfileFromPersistedEntityFacts() {
        UUID profileUuid = new UUID(1L, 2L);
        UUID ownerUuid = new UUID(3L, 4L);

        CompanionProfile profile = LegacyProfileFactory
            .create(profileUuid, ownerUuid, "Ancien compagnon", (byte) 3, -1, -30, 70, 40, 90.0F);

        assertEquals(profileUuid, profile.getUuid());
        assertEquals(ownerUuid, profile.getOwnerUuid());
        assertEquals("Ancien compagnon", profile.getName());
        assertEquals((byte) 3, profile.getVariant());
        assertEquals(-1, profile.getHomeDimension());
        assertEquals(-30, profile.getHomeX());
        assertEquals(70, profile.getHomeY());
        assertEquals(40, profile.getHomeZ());
        assertEquals(-1, profile.getLastKnownDimension());
        assertEquals(-30, profile.getLastKnownX());
        assertEquals(70, profile.getLastKnownY());
        assertEquals(40, profile.getLastKnownZ());
        assertEquals(90.0F, profile.getLastKnownYaw(), 0.0F);
        assertEquals(DespawnReason.NONE, profile.getDespawnReason());
        assertTrue(profile.hasFlag(CompanionProfile.FLAG_LEGACY_ADOPTED));
    }

    private static final UUID OWNER = new UUID(3L, 4L);

    @Test
    public void ownerIsRequired() {
        assertThrows(
            IllegalArgumentException.class,
            () -> LegacyProfileFactory.create(new UUID(1L, 2L), null, "", (byte) 0, 0, 0, 64, 0, 0.0F));
    }

    @Test
    public void nullUuidIsRejected() {
        assertThrows(
            IllegalArgumentException.class,
            () -> LegacyProfileFactory.create(null, OWNER, "", (byte) 0, 0, 0, 64, 0, 0.0F));
    }

    @Test
    public void nilUuidIsRejected() {
        assertThrows(
            IllegalArgumentException.class,
            () -> LegacyProfileFactory.create(new UUID(0L, 0L), OWNER, "", (byte) 0, 0, 0, 64, 0, 0.0F));
    }
}
