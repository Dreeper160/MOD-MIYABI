package com.miyabi.companions.network;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

/**
 * Intervalle minimal par compagnon, exprimé en ticks de monde.
 */
public class CommandCooldownsTest {

    private static final UUID PROFILE = new UUID(10L, 20L);
    private static final UUID OTHER = new UUID(30L, 40L);

    @Test
    public void firstOrderIsAlwaysReady() {
        assertTrue(new CommandCooldowns().isReady(PROFILE, 100L));
    }

    @Test
    public void secondOrderWaitsTwentyTicks() {
        CommandCooldowns cooldowns = new CommandCooldowns();
        cooldowns.mark(PROFILE, 100L);

        assertFalse(cooldowns.isReady(PROFILE, 100L));
        assertFalse(cooldowns.isReady(PROFILE, 119L));
        assertTrue(cooldowns.isReady(PROFILE, 120L));
    }

    @Test
    public void companionsAreIndependent() {
        CommandCooldowns cooldowns = new CommandCooldowns();
        cooldowns.mark(PROFILE, 100L);
        assertFalse(cooldowns.isReady(PROFILE, 105L));
        assertTrue(cooldowns.isReady(OTHER, 105L));
    }

    @Test
    public void aBackwardsClockIsTreatedAsReady() {
        CommandCooldowns cooldowns = new CommandCooldowns();
        cooldowns.mark(PROFILE, 1000L);
        // Changement de monde : le compteur repart de zéro, on ne bloque pas le joueur.
        assertTrue(cooldowns.isReady(PROFILE, 5L));
    }

    @Test
    public void nullProfileIsNeverReady() {
        assertFalse(new CommandCooldowns().isReady(null, 0L));
    }
}
