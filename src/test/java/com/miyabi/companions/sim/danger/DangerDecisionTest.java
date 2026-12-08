package com.miyabi.companions.sim.danger;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class DangerDecisionTest {

    @Test
    public void dangerInstallsTheReflexWhenNoneIsActive() {
        assertEquals(DangerDecision.Action.INSTALL_FLEE, DangerDecision.choose(DangerSensor.Status.DANGER, false));
    }

    @Test
    public void dangerKeepsAnActiveReflex() {
        assertEquals(DangerDecision.Action.KEEP_FLEE, DangerDecision.choose(DangerSensor.Status.DANGER, true));
    }

    @Test
    public void aFreshSafeReleasesTheReflex() {
        assertEquals(DangerDecision.Action.RELEASE_FLEE, DangerDecision.choose(DangerSensor.Status.SAFE, true));
    }

    @Test
    public void anUnknownStateKeepsAnActiveReflex() {
        assertEquals(DangerDecision.Action.KEEP_FLEE, DangerDecision.choose(DangerSensor.Status.UNKNOWN, true));
    }

    @Test
    public void safeOrUnknownWithoutReflexDoesNothing() {
        assertEquals(DangerDecision.Action.NONE, DangerDecision.choose(DangerSensor.Status.SAFE, false));
        assertEquals(DangerDecision.Action.NONE, DangerDecision.choose(DangerSensor.Status.UNKNOWN, false));
    }
}
