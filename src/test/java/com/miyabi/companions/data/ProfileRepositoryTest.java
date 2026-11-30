package com.miyabi.companions.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

public class ProfileRepositoryTest {

    @Test
    public void addIndexesByIdOwnerAndChunk() {
        ProfileRepository repository = new ProfileRepository();
        UUID owner = new UUID(10L, 11L);
        CompanionProfile profile = profile(1L, 2L, owner, 32, 64);

        assertTrue(repository.add(profile));

        assertSame(profile, repository.get(profile.getUuid()));
        assertEquals(1, repository.size());
        assertEquals(
            profile.getUuid(),
            repository.getByOwner(owner)
                .iterator()
                .next());
        assertEquals(
            profile.getUuid(),
            repository.getByChunk(0, 2, 4)
                .iterator()
                .next());
    }

    @Test
    public void duplicateUuidIsRejected() {
        ProfileRepository repository = new ProfileRepository();
        CompanionProfile first = profile(1L, 2L, null, 0, 0);
        CompanionProfile duplicate = profile(1L, 2L, null, 0, 0);

        assertTrue(repository.add(first));
        assertFalse(repository.add(duplicate));
        assertEquals(1, repository.size());
        assertSame(first, repository.get(first.getUuid()));
    }

    @Test
    public void unownedProfilesAreIndexedSeparately() {
        ProfileRepository repository = new ProfileRepository();
        CompanionProfile profile = profile(1L, 2L, null, 0, 0);

        repository.add(profile);

        assertTrue(
            repository.getByOwner(new UUID(99L, 99L))
                .isEmpty());
        assertEquals(
            profile.getUuid(),
            repository.getByOwner(null)
                .iterator()
                .next());
    }

    @Test
    public void negativeChunksAreIndexedWithoutCollision() {
        ProfileRepository repository = new ProfileRepository();
        CompanionProfile profile = profile(1L, 2L, null, -1, 0);

        repository.add(profile);

        assertEquals(
            profile.getUuid(),
            repository.getByChunk(0, -1, 0)
                .iterator()
                .next());
        assertNotEquals(ProfileRepository.chunkKey(0, -1, 0), ProfileRepository.chunkKey(0, 0, -1));
    }

    @Test
    public void reindexMovesOwnerAndChunk() {
        ProfileRepository repository = new ProfileRepository();
        UUID firstOwner = new UUID(1L, 1L);
        UUID secondOwner = new UUID(2L, 2L);
        CompanionProfile profile = profile(5L, 6L, firstOwner, 32, 64);
        repository.add(profile);

        profile.setOwnerUuid(secondOwner);
        profile.setLastKnown(-1, -1, 70, 0, 90.0F);
        assertTrue(repository.reindex(profile));

        assertTrue(
            repository.getByOwner(firstOwner)
                .isEmpty());
        assertEquals(
            profile.getUuid(),
            repository.getByOwner(secondOwner)
                .iterator()
                .next());
        assertTrue(
            repository.getByChunk(0, 2, 4)
                .isEmpty());
        assertEquals(
            profile.getUuid(),
            repository.getByChunk(-1, -1, 0)
                .iterator()
                .next());
    }

    @Test
    public void removeUpdatesAllIndexes() {
        ProfileRepository repository = new ProfileRepository();
        UUID owner = new UUID(7L, 8L);
        CompanionProfile profile = profile(9L, 10L, owner, 0, 0);
        repository.add(profile);

        assertSame(profile, repository.remove(profile.getUuid()));

        assertNull(repository.get(profile.getUuid()));
        assertTrue(
            repository.getByOwner(owner)
                .isEmpty());
        assertTrue(
            repository.getByChunk(0, 0, 0)
                .isEmpty());
        assertTrue(repository.isEmpty());
    }

    @Test
    public void clearRemovesEverything() {
        ProfileRepository repository = new ProfileRepository();
        repository.add(profile(1L, 2L, null, 0, 0));
        repository.add(profile(3L, 4L, null, 16, 16));

        repository.clear();

        assertTrue(repository.isEmpty());
        assertTrue(
            repository.getByChunk(0, 0, 0)
                .isEmpty());
    }

    @Test
    public void reindexUnknownProfileReturnsFalse() {
        ProfileRepository repository = new ProfileRepository();
        assertFalse(repository.reindex(profile(1L, 2L, null, 0, 0)));
    }

    private static CompanionProfile profile(long uuidMost, long uuidLeast, UUID owner, int x, int z) {
        CompanionProfile profile = new CompanionProfile(new UUID(uuidMost, uuidLeast));
        profile.setOwnerUuid(owner);
        profile.setHome(0, x, 64, z);
        profile.setLastKnown(0, x, 64, z, 0.0F);
        return profile;
    }
}
