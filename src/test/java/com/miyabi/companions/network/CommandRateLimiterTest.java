package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.Test;

/**
 * Débit par joueur : rafale de 10, remplissage à 10/s, isolation, et purge qui ne remet jamais le
 * quota d'un joueur actif.
 */
public class CommandRateLimiterTest {

    private static final UUID ALICE = new UUID(1L, 1L);
    private static final UUID BOB = new UUID(2L, 2L);

    @Test
    public void allowsTenOrdersThenRefuses() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        for (int i = 0; i < CommandRateLimiter.BURST; i++) {
            assertTrue("ordre " + i, limiter.tryAcquire(ALICE, 0L));
        }
        assertFalse(limiter.tryAcquire(ALICE, 0L));
    }

    @Test
    public void refillsAfterOneSecond() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        for (int i = 0; i < CommandRateLimiter.BURST; i++) {
            limiter.tryAcquire(ALICE, 0L);
        }
        assertFalse(limiter.tryAcquire(ALICE, 0L));
        // 10 jetons/s : 100 ms suffisent pour un ordre.
        assertTrue(limiter.tryAcquire(ALICE, 100L));
    }

    @Test
    public void playersAreIsolated() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        for (int i = 0; i < CommandRateLimiter.BURST; i++) {
            limiter.tryAcquire(ALICE, 0L);
        }
        assertFalse(limiter.tryAcquire(ALICE, 0L));
        assertTrue(limiter.tryAcquire(BOB, 0L));
        assertEquals(2, limiter.size());
    }

    @Test
    public void removeRestoresTheQuota() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        for (int i = 0; i < CommandRateLimiter.BURST; i++) {
            limiter.tryAcquire(ALICE, 0L);
        }
        limiter.remove(ALICE);
        assertEquals(0, limiter.size());
        assertTrue(limiter.tryAcquire(ALICE, 0L));
    }

    @Test
    public void nullPlayerIsRefused() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        assertFalse(limiter.tryAcquire(null, 0L));
    }

    @Test
    public void purgeRemovesOnlyTheIdleBucket() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        long ttl = CommandRateLimiter.IDLE_TTL_MILLIS;

        limiter.tryAcquire(ALICE, 0L);
        for (int i = 0; i < CommandRateLimiter.BURST; i++) {
            limiter.tryAcquire(BOB, ttl);
        }

        assertEquals(1, limiter.purgeIdle(ttl + 1L, null));
        assertEquals(1, limiter.size());
        // Bob est conservé épuisé : sa purge n'a pas remis son quota à neuf.
        assertFalse(limiter.tryAcquire(BOB, ttl + 1L));
    }

    @Test
    public void growingMapDoesNotResetActivePlayers() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        List<UUID> players = new ArrayList<>();
        for (int i = 0; i <= CommandRateLimiter.MAX_ENTRIES; i++) {
            UUID player = new UUID(1000L + i, 7L);
            players.add(player);
            limiter.tryAcquire(player, 0L);
        }
        assertEquals(CommandRateLimiter.MAX_ENTRIES + 1, limiter.size());

        // 100 ms plus tard, personne n'est inactif depuis 60 s : rien ne doit être retiré, et
        // surtout pas le quota des joueurs présents.
        assertTrue(limiter.tryAcquire(players.get(0), 100L));
        assertEquals(CommandRateLimiter.MAX_ENTRIES + 1, limiter.size());
    }

    @Test
    public void idleBucketsAreEvictedWhenTheMapGrows() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        List<UUID> players = new ArrayList<>();
        for (int i = 0; i <= CommandRateLimiter.MAX_ENTRIES; i++) {
            UUID player = new UUID(2000L + i, 7L);
            players.add(player);
            limiter.tryAcquire(player, 0L);
        }

        long late = CommandRateLimiter.IDLE_TTL_MILLIS + 1L;
        assertTrue(limiter.tryAcquire(players.get(0), late));
        assertEquals(1, limiter.size());
    }

    @Test
    public void backwardsClockKeepsTheBuckets() {
        CommandRateLimiter limiter = new CommandRateLimiter();
        limiter.tryAcquire(ALICE, 5000L);

        assertEquals(0, limiter.purgeIdle(1000L, null));
        assertEquals(1, limiter.size());
    }
}
