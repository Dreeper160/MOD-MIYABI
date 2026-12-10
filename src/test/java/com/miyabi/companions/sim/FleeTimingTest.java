package com.miyabi.companions.sim;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.function.LongSupplier;

import org.junit.Test;

public class FleeTimingTest {

    @Test
    public void installAndReleaseReadTheSameInjectedClock() {
        final long[] now = { 1000L };
        FleeTiming timing = new FleeTiming(new LongSupplier() {

            @Override
            public long getAsLong() {
                return now[0];
            }
        });

        // Le scan vient de la même horloge : 2 ticks avant l'installation.
        now[0] = 1002L;
        timing.install(1000L);
        assertEquals(1002L, timing.installTick());
        assertEquals(2L, timing.installDelayTicks());

        // La levée lit la même source, pas le temps du monde.
        now[0] = 1042L;
        timing.release(1040L);
        assertEquals(1042L, timing.releaseTick());
        assertEquals(2L, timing.releaseDelayTicks());
    }

    @Test
    public void releaseWithoutInstallIsIgnored() {
        final long[] now = { 50L };
        FleeTiming timing = new FleeTiming(new LongSupplier() {

            @Override
            public long getAsLong() {
                return now[0];
            }
        });

        timing.release(49L);

        assertEquals(-1L, timing.installTick());
        assertEquals(-1L, timing.releaseTick());
        assertTrue(
            timing.line()
                .contains("aucune fuite"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullClockIsRejected() {
        new FleeTiming(null);
    }
}
