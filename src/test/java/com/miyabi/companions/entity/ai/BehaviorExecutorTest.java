package com.miyabi.companions.entity.ai;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.miyabi.companions.sim.behavior.BehaviorAction;
import com.miyabi.companions.sim.intent.IntentKind;

/**
 * Réinstallation de la tâche : l'intention compte autant que l'action.
 *
 * <p>
 * Régression visée : deux ordres distincts partageant {@code GO_TO_POINT} (« venir » puis
 * « rentrer ») doivent provoquer un redémarrage, sinon la cible reste celle du premier ordre.
 * </p>
 */
public class BehaviorExecutorTest {

    @Test
    public void sameIntentAndActionKeepTheTask() {
        assertFalse(
            BehaviorExecutor.requiresRestart(
                BehaviorAction.FOLLOW,
                IntentKind.ORDER_FOLLOW,
                4L,
                BehaviorAction.FOLLOW,
                IntentKind.ORDER_FOLLOW,
                4L));
    }

    @Test
    public void twoOrdersSharingTheActionRestart() {
        assertTrue(
            BehaviorExecutor.requiresRestart(
                BehaviorAction.GO_TO_POINT,
                IntentKind.ORDER_COME,
                4L,
                BehaviorAction.GO_TO_POINT,
                IntentKind.ORDER_GO_HOME,
                5L));
    }

    @Test
    public void differentActionRestarts() {
        assertTrue(
            BehaviorExecutor.requiresRestart(
                BehaviorAction.FOLLOW,
                IntentKind.ORDER_FOLLOW,
                4L,
                BehaviorAction.STAY,
                IntentKind.ORDER_STAY,
                5L));
    }

    @Test
    public void losingTheIntentRestarts() {
        assertTrue(
            BehaviorExecutor
                .requiresRestart(BehaviorAction.STAY, IntentKind.ORDER_STAY, 4L, BehaviorAction.NONE, null, 0L));
    }

    @Test
    public void firstIntentRestarts() {
        assertTrue(
            BehaviorExecutor
                .requiresRestart(BehaviorAction.NONE, null, 0L, BehaviorAction.WANDER, IntentKind.ORDER_WANDER, 5L));
    }

    @Test
    public void aReissuedIdenticalOrderRestarts() {
        assertTrue(
            BehaviorExecutor.requiresRestart(
                BehaviorAction.GO_TO_POINT,
                IntentKind.ORDER_COME,
                7L,
                BehaviorAction.GO_TO_POINT,
                IntentKind.ORDER_COME,
                8L));
    }

    @Test
    public void anUnchangedAutonomousIntentKeepsTheTask() {
        assertFalse(
            BehaviorExecutor.requiresRestart(
                BehaviorAction.WANDER,
                IntentKind.WANDER,
                0L,
                BehaviorAction.WANDER,
                IntentKind.WANDER,
                0L));
    }

    @Test
    public void aPendingActionIsRetriedWhileNoTaskRuns() {
        assertTrue(BehaviorExecutor.shouldAttemptStart(BehaviorAction.FOLLOW, false, false));
    }

    @Test
    public void noRetryWhileATaskIsActive() {
        assertFalse(BehaviorExecutor.shouldAttemptStart(BehaviorAction.FOLLOW, true, false));
    }

    @Test
    public void nothingToAttemptWithoutAction() {
        assertFalse(BehaviorExecutor.shouldAttemptStart(BehaviorAction.NONE, false, false));
    }

    @Test
    public void aFinishedGoToPointIsNotRearmed() {
        assertFalse(BehaviorExecutor.shouldAttemptStart(BehaviorAction.GO_TO_POINT, false, true));
    }

    @Test
    public void aPendingGoToPointIsInstalled() {
        assertTrue(BehaviorExecutor.shouldAttemptStart(BehaviorAction.GO_TO_POINT, false, false));
    }

    @Test
    public void theTerminalFlagOnlyAppliesToGoToPoint() {
        assertTrue(BehaviorExecutor.shouldAttemptStart(BehaviorAction.WANDER, false, true));
    }
}
