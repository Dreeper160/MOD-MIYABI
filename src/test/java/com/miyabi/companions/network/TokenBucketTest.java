package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Seau à jetons : rafale bornée, remplissage au temps simulé, horloge qui recule.
 */
public class TokenBucketTest {

    @Test
    public void allowsTheBurstThenRefuses() {
        TokenBucket bucket = new TokenBucket(3, 1.0D, 0L);

        assertTrue(bucket.tryAcquire(0L));
        assertTrue(bucket.tryAcquire(0L));
        assertTrue(bucket.tryAcquire(0L));
        assertFalse(bucket.tryAcquire(0L));
    }

    @Test
    public void refillsAtTheConfiguredRate() {
        TokenBucket bucket = new TokenBucket(10, 10.0D, 0L);
        for (int i = 0; i < 10; i++) {
            assertTrue(bucket.tryAcquire(0L));
        }
        assertFalse(bucket.tryAcquire(0L));

        // 100 ms à 10 jetons/s = 1 jeton.
        assertTrue(bucket.tryAcquire(100L));
        assertFalse(bucket.tryAcquire(100L));
    }

    @Test
    public void partialRefillIsKeptAsAFraction() {
        TokenBucket bucket = new TokenBucket(10, 10.0D, 0L);
        for (int i = 0; i < 10; i++) {
            bucket.tryAcquire(0L);
        }
        assertEquals(5, bucket.availableTokens(500L));
        assertEquals(10, bucket.availableTokens(5000L));
    }

    @Test
    public void neverExceedsCapacity() {
        TokenBucket bucket = new TokenBucket(4, 1000.0D, 0L);
        bucket.tryAcquire(0L);
        assertEquals(4, bucket.availableTokens(60000L));
    }

    @Test
    public void clockGoingBackwardsDoesNotGrantTokens() {
        TokenBucket bucket = new TokenBucket(2, 1.0D, 10000L);
        assertTrue(bucket.tryAcquire(10000L));
        assertTrue(bucket.tryAcquire(10000L));
        // Horloge revenue en arrière : aucun jeton rendu, aucun blocage.
        assertEquals(0, bucket.availableTokens(5000L));
        assertFalse(bucket.tryAcquire(5000L));
    }

    @Test
    public void resetFillsTheBucket() {
        TokenBucket bucket = new TokenBucket(2, 1.0D, 0L);
        bucket.tryAcquire(0L);
        bucket.tryAcquire(0L);
        bucket.reset(0L);
        assertEquals(2, bucket.availableTokens(0L));
    }

    @Test
    public void lastUsedTracksAcquisitionsOnly() {
        TokenBucket bucket = new TokenBucket(2, 1.0D, 100L);
        assertEquals(100L, bucket.getLastUsedMillis());

        bucket.tryAcquire(250L);
        assertEquals(250L, bucket.getLastUsedMillis());

        // Une lecture de diagnostic n'est pas un usage : elle ne doit pas prolonger la vie du seau.
        bucket.availableTokens(900L);
        assertEquals(250L, bucket.getLastUsedMillis());
    }
}
