package com.miyabi.companions.sim.scheduler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TickBudgetTest {

    @Test
    public void admissionRefusesWhatDoesNotFit() {
        TickBudget budget = new TickBudget(100L);
        budget.begin();

        assertTrue(budget.tryAdmit(60L));
        assertFalse(budget.tryAdmit(60L));
        assertEquals(40L, budget.remainingMicros());
    }

    @Test
    public void unusedTimeIsReturnedToTheTick() {
        TickBudget budget = new TickBudget(100L);
        budget.begin();
        assertTrue(budget.tryAdmit(80L));
        budget.settle(80L, 20L);
        assertEquals(80L, budget.remainingMicros());
        budget.end();
        assertEquals(0L, budget.debtMicros());
    }

    @Test
    public void overshootBecomesDebt() {
        TickBudget budget = new TickBudget(100L);
        budget.begin();
        assertTrue(budget.tryAdmit(60L));
        budget.settle(60L, 160L);
        budget.end();

        // 100 µs de budget, 160 µs consommées : le solde négatif vaut 60 µs de dette.
        assertEquals(60L, budget.debtMicros());
    }

    @Test
    public void debtIsCappedByTheFloor() {
        TickBudget budget = new TickBudget(100L);
        budget.begin();
        budget.settle(0L, 500L);
        budget.end();

        budget.begin();
        // Dette 400 µs mais plancher à 25 % de 100 µs : le tick suivant travaille encore.
        assertEquals(25L, budget.remainingMicros());
    }

    @Test(expected = IllegalStateException.class)
    public void settlingWithoutBeginIsRefused() {
        new TickBudget(100L).settle(0L, 10L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nominalBudgetMustBePositive() {
        new TickBudget(0L);
    }
}
