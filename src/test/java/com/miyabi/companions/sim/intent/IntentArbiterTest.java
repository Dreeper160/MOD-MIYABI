package com.miyabi.companions.sim.intent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.UUID;

import org.junit.Test;

/**
 * Priorités de l'arbitre : réflexe, ordre, autonomie.
 */
public class IntentArbiterTest {

    private static final UUID PROFILE = new UUID(11L, 22L);

    private final IntentArbiter arbiter = new IntentArbiter();

    private static IntentDecision decision(IntentKind kind) {
        return new IntentDecision(kind, 0.6D, IntentKind.IDLE, 0.25D, "test");
    }

    @Test
    public void orderOnAnEmptyArbiterIsAccepted() {
        assertEquals(ArbitrationResult.ACCEPTED, arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 100L));
        ActiveIntent current = arbiter.current(PROFILE);
        assertNotNull(current);
        assertEquals(IntentKind.ORDER_FOLLOW, current.getKind());
        assertEquals(100L, current.getSinceTick());
    }

    @Test
    public void orderReplacesAnAutonomousIntent() {
        assertTrue(arbiter.offer(PROFILE, decision(IntentKind.WANDER), 10L));
        assertEquals(ArbitrationResult.ACCEPTED, arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 20L));
        assertEquals(
            IntentKind.ORDER_STAY,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void newestOrderWins() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 10L);
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_GO_HOME, 30L);
        assertEquals(
            IntentKind.ORDER_GO_HOME,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void orderIsRefusedWhileAReflexRuns() {
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 5L);
        assertEquals(ArbitrationResult.REFUSED_BUSY, arbiter.submitOrder(PROFILE, IntentKind.ORDER_COME, 6L));
        assertEquals(
            IntentKind.FLEE,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void reflexPreemptsAnOrder() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_REST, 10L);
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 12L);
        assertEquals(
            IntentKind.FLEE,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void preemptedOrderIsRestoredAfterTheFlee() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 10L);
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 12L);
        assertTrue(arbiter.releaseReflex(PROFILE));
        ActiveIntent restored = arbiter.current(PROFILE);
        assertNotNull(restored);
        assertEquals(IntentKind.ORDER_STAY, restored.getKind());
        assertEquals("l'ordre reprend son ancienneté", 10L, restored.getSinceTick());
    }

    @Test
    public void anOrderEmittedDuringTheFleeWinsOverThePreemptedOne() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 10L);
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 12L);
        // Émis pendant la fuite : refusé maintenant, mémorisé pour la fin.
        assertEquals(ArbitrationResult.REFUSED_BUSY, arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 13L));
        assertEquals(
            IntentKind.FLEE,
            arbiter.current(PROFILE)
                .getKind());
        assertTrue(arbiter.releaseReflex(PROFILE));
        assertEquals(
            IntentKind.ORDER_FOLLOW,
            arbiter.current(PROFILE)
                .getKind());
        assertEquals(
            13L,
            arbiter.current(PROFILE)
                .getSinceTick());
    }

    @Test
    public void theLastOrderEmittedDuringTheFleeWins() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 10L);
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 11L);
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 12L);
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_COME, 13L);
        assertTrue(arbiter.releaseReflex(PROFILE));
        assertEquals(
            IntentKind.ORDER_COME,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void anOrderDuringTheFleeAppliesWithoutAPreemptedOrder() {
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 1L);
        assertEquals(ArbitrationResult.REFUSED_BUSY, arbiter.submitOrder(PROFILE, IntentKind.ORDER_COME, 2L));
        assertTrue(arbiter.releaseReflex(PROFILE));
        assertEquals(
            IntentKind.ORDER_COME,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void reflexWithoutAPreemptedOrderRestoresNothing() {
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 5L);
        assertTrue(arbiter.releaseReflex(PROFILE));
        assertNull(arbiter.current(PROFILE));
    }

    @Test
    public void forgottenProfileDropsPendingOrders() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 1L);
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 2L);
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 3L);
        arbiter.forget(PROFILE);
        assertNull(arbiter.current(PROFILE));
    }

    @Test
    public void releasedReflexFreesTheNextOrder() {
        arbiter.offerReflex(PROFILE, IntentKind.FLEE, 5L);
        assertTrue(arbiter.releaseReflex(PROFILE));
        assertNull(arbiter.current(PROFILE));
        assertEquals(ArbitrationResult.ACCEPTED, arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 6L));
    }

    @Test
    public void releaseReflexLeavesAnOrderAlone() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 1L);
        assertFalse(arbiter.releaseReflex(PROFILE));
        assertEquals(
            IntentKind.ORDER_STAY,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void autonomyIsRefusedWhileAnOrderIsActive() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 10L);
        assertFalse(arbiter.offer(PROFILE, decision(IntentKind.WANDER), 11L));
        assertEquals(
            IntentKind.ORDER_FOLLOW,
            arbiter.current(PROFILE)
                .getKind());
        // La décision reste consultable pour le diagnostic, même refusée.
        assertSame(
            IntentKind.WANDER,
            arbiter.lastDecision(PROFILE)
                .getKind());
    }

    @Test
    public void autonomyDoesNotReplaceTheSamePriority() {
        assertTrue(arbiter.offer(PROFILE, decision(IntentKind.FOLLOW), 1L));
        assertFalse(arbiter.offer(PROFILE, decision(IntentKind.WANDER), 2L));
        assertEquals(
            IntentKind.FOLLOW,
            arbiter.current(PROFILE)
                .getKind());
    }

    @Test
    public void nullOrderIsRejected() {
        assertEquals(ArbitrationResult.REFUSED_INVALID, arbiter.submitOrder(PROFILE, null, 1L));
        assertNull(arbiter.current(PROFILE));
    }

    @Test
    public void nonReflexCannotBeInstalledAsReflex() {
        try {
            arbiter.offerReflex(PROFILE, IntentKind.FOLLOW, 1L);
            fail("un réflexe non réflexe doit être refusé");
        } catch (IllegalArgumentException expected) {
            // Attendu : l'appelant a mal classé l'intention.
        }
    }

    @Test
    public void forgetClearsEverythingForOneCompanion() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_FOLLOW, 1L);
        arbiter.offer(PROFILE, decision(IntentKind.STAY), 2L);
        arbiter.forget(PROFILE);
        assertNull(arbiter.current(PROFILE));
        assertNull(arbiter.lastDecision(PROFILE));
        assertEquals(0, arbiter.size());
    }

    @Test
    public void orderDurationIsMeasuredInTicks() {
        arbiter.submitOrder(PROFILE, IntentKind.ORDER_STAY, 100L);
        assertEquals(
            40L,
            arbiter.current(PROFILE)
                .durationTicks(140L));
    }
}
