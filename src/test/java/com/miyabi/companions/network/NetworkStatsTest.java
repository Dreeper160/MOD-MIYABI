package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NetworkStatsTest {

    /** Horloge factice, en nanosecondes : aucun appel système. */
    private long nowNanos = 5000L;

    private NetworkStats stats() {
        return new NetworkStats(() -> this.nowNanos);
    }

    @Test
    public void countsPacketsAndPayload() {
        NetworkStats stats = stats();
        stats.recordSend(18);
        stats.recordSend(18);

        assertEquals(2L, stats.packets());
        assertEquals(36L, stats.payloadBytes());
        String line = stats.lines()[0];
        assertTrue(line.contains("2 paquet(s)"));
        assertTrue(line.contains("charge utile 18 o"));
        // 2 × 15 octets d'encapsulation sur 66 octets au total : 45 %.
        assertTrue(line.contains("encapsulation 45 %"));
    }

    @Test
    public void bytesPerSecondUsesTheWindow() {
        NetworkStats stats = stats();
        stats.recordSend(18);
        this.nowNanos += 2000000000L;

        // 18 + 15 = 33 octets en 2 s, arrondi : 17 o/s.
        assertTrue(stats.lines()[0].contains("17 o/s"));
    }

    @Test
    public void resetRestartsWindowAndCounters() {
        NetworkStats stats = stats();
        stats.recordSend(30);
        this.nowNanos += 1000000000L;

        stats.reset();

        assertEquals(0L, stats.packets());
        assertEquals(0L, stats.payloadBytes());
        assertTrue(stats.lines()[0].contains("0 paquet(s)"));

        stats.recordSend(16);
        this.nowNanos += 1000000000L;
        // 16 + 15 = 31 octets en 1 s.
        assertTrue(stats.lines()[0].contains("31 o/s"));
        assertTrue(stats.lines()[0].contains("encapsulation 48 %"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativePayload() {
        stats().recordSend(-1);
    }
}
