package com.miyabi.companions.lifecycle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

public class CompanionRuntimeRegistryTest {

    @Test
    public void firstClaimIsAcceptedAndIsIdempotent() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        UUID profile = new UUID(1L, 2L);

        assertEquals(ClaimResult.ACCEPTED, registry.claim(profile, 10, 0));
        assertEquals(ClaimResult.ACCEPTED, registry.claim(profile, 10, 0));
        assertEquals(1, registry.size());
        assertTrue(registry.isClaimedBy(profile, 10, 0));
        assertEquals(
            profile,
            registry.get(profile)
                .getProfileUuid());
    }

    @Test
    public void anotherEntityCannotClaimTheSameProfile() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        UUID profile = new UUID(1L, 2L);

        registry.claim(profile, 10, 0);

        assertEquals(ClaimResult.DUPLICATE, registry.claim(profile, 20, 0));
        assertEquals(
            10,
            registry.get(profile)
                .getEntityId());
        assertNull(registry.findByEntity(20, 0));
    }

    @Test
    public void smallerEntityIdWinsWithinTheSameDimension() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        UUID profile = new UUID(1L, 2L);

        assertEquals(ClaimResult.ACCEPTED, registry.claim(profile, 20, 0));
        assertEquals(ClaimResult.ACCEPTED, registry.claim(profile, 10, 0));

        assertEquals(
            10,
            registry.get(profile)
                .getEntityId());
        assertNull(registry.findByEntity(20, 0));
        assertEquals(ClaimResult.DUPLICATE, registry.claim(profile, 20, 0));
    }

    @Test
    public void dimensionChangeRequiresAnExplicitRelease() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        UUID profile = new UUID(1L, 2L);

        registry.claim(profile, 10, 0);

        assertEquals(ClaimResult.DUPLICATE, registry.claim(profile, 10, -1));
        assertTrue(registry.release(profile, 10, 0));
        assertEquals(ClaimResult.ACCEPTED, registry.claim(profile, 10, -1));
    }

    @Test
    public void staleReleaseDoesNotFreeTheClaim() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        UUID profile = new UUID(1L, 2L);

        registry.claim(profile, 10, 0);

        assertFalse(registry.release(profile, 20, 0));
        assertFalse(registry.release(profile, 10, -1));
        assertTrue(registry.isClaimedBy(profile, 10, 0));

        assertTrue(registry.release(profile, 10, 0));
        assertFalse(registry.release(profile, 10, 0));
        assertNull(registry.get(profile));
    }

    @Test
    public void claimsCanBeLookedUpByEntity() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        UUID profile = new UUID(1L, 2L);
        registry.claim(profile, 42, 3);

        CompanionClaim claim = registry.findByEntity(42, 3);

        assertNotNull(claim);
        assertEquals(profile, claim.getProfileUuid());
        assertNull(registry.findByEntity(42, 0));
    }

    @Test
    public void nullProfileIsRejected() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        assertThrows(IllegalArgumentException.class, () -> registry.claim(null, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> registry.release(null, 1, 0));
    }

    @Test
    public void clearRemovesAllClaims() {
        CompanionRuntimeRegistry registry = new CompanionRuntimeRegistry();
        registry.claim(new UUID(1L, 2L), 10, 0);
        registry.claim(new UUID(3L, 4L), 20, 0);

        registry.clear();

        assertTrue(registry.isEmpty());
        assertTrue(
            registry.all()
                .isEmpty());
    }

    @Test
    public void claimValueIsImmutableAndComparable() {
        CompanionClaim first = new CompanionClaim(new UUID(1L, 2L), 10, 0);
        CompanionClaim same = new CompanionClaim(new UUID(1L, 2L), 10, 0);
        CompanionClaim other = new CompanionClaim(new UUID(1L, 2L), 11, 0);

        assertEquals(first, same);
        assertEquals(first.hashCode(), same.hashCode());
        assertFalse(first.equals(other));
        assertSame(first, first);
        assertThrows(IllegalArgumentException.class, () -> new CompanionClaim(null, 1, 0));
    }
}
