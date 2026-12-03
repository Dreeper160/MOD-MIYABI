package com.miyabi.companions.entity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

public class InteractionGateTest {

    private static final UUID ALICE = new UUID(1L, 2L);
    private static final UUID BOB = new UUID(3L, 4L);

    @Test
    public void samePlayerSameTickIsAcceptedOnce() {
        InteractionGate gate = new InteractionGate();

        assertTrue(gate.allow(ALICE, 100L));
        assertFalse(gate.allow(ALICE, 100L));
    }

    @Test
    public void samePlayerNextTickIsAcceptedAgain() {
        InteractionGate gate = new InteractionGate();

        assertTrue(gate.allow(ALICE, 100L));
        assertFalse(gate.allow(ALICE, 100L));
        assertTrue(gate.allow(ALICE, 101L));
    }

    @Test
    public void differentPlayersInSameTickAreIndependent() {
        InteractionGate gate = new InteractionGate();

        assertTrue(gate.allow(ALICE, 100L));
        assertTrue(gate.allow(BOB, 100L));
        assertFalse(gate.allow(ALICE, 100L));
        assertFalse(gate.allow(BOB, 100L));
    }

    @Test
    public void nullPlayerAndNegativeTickAreRejected() {
        InteractionGate gate = new InteractionGate();

        assertFalse(gate.allow(null, 100L));
        assertFalse(gate.allow(ALICE, -1L));
        assertTrue(gate.allow(ALICE, 0L));
    }
}
