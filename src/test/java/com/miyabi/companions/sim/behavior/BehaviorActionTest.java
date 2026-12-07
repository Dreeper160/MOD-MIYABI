package com.miyabi.companions.sim.behavior;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import com.miyabi.companions.sim.intent.IntentKind;

/**
 * Couverture : chaque intention a une action, et les ordres rejoignent leur action autonome.
 */
public class BehaviorActionTest {

    @Test
    public void everyIntentMapsToAnAction() {
        for (IntentKind kind : IntentKind.values()) {
            assertNotNull(kind.name(), BehaviorAction.forIntent(kind));
        }
    }

    @Test
    public void noIntentMeansNoAction() {
        assertEquals(BehaviorAction.NONE, BehaviorAction.forIntent(null));
    }

    @Test
    public void followFamilySharesOneTask() {
        assertEquals(BehaviorAction.FOLLOW, BehaviorAction.forIntent(IntentKind.FOLLOW));
        assertEquals(BehaviorAction.FOLLOW, BehaviorAction.forIntent(IntentKind.ORDER_FOLLOW));
    }

    @Test
    public void comeAndHomeUseThePointTask() {
        assertEquals(BehaviorAction.GO_TO_POINT, BehaviorAction.forIntent(IntentKind.ORDER_COME));
        assertEquals(BehaviorAction.GO_TO_POINT, BehaviorAction.forIntent(IntentKind.ORDER_GO_HOME));
    }

    @Test
    public void stayFamilyIncludesRestForNow() {
        assertEquals(BehaviorAction.STAY, BehaviorAction.forIntent(IntentKind.STAY));
        assertEquals(BehaviorAction.STAY, BehaviorAction.forIntent(IntentKind.ORDER_STAY));
        assertEquals(BehaviorAction.STAY, BehaviorAction.forIntent(IntentKind.REST));
        assertEquals(BehaviorAction.STAY, BehaviorAction.forIntent(IntentKind.ORDER_REST));
    }

    @Test
    public void wanderFamilySharesOneTask() {
        assertEquals(BehaviorAction.WANDER, BehaviorAction.forIntent(IntentKind.WANDER));
        assertEquals(BehaviorAction.WANDER, BehaviorAction.forIntent(IntentKind.ORDER_WANDER));
    }

    @Test
    public void fleeHasItsOwnTask() {
        assertEquals(BehaviorAction.FLEE, BehaviorAction.forIntent(IntentKind.FLEE));
    }

    @Test
    public void eatAndIdleStillHaveNoTask() {
        assertEquals(BehaviorAction.NONE, BehaviorAction.forIntent(IntentKind.IDLE));
        assertEquals(BehaviorAction.NONE, BehaviorAction.forIntent(IntentKind.EAT));
    }
}
