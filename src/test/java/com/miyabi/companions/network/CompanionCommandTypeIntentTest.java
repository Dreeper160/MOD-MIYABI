package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.miyabi.companions.sim.intent.IntentKind;

/** Correspondance entre les six ordres réseau et les intentions d'ordre. */
public class CompanionCommandTypeIntentTest {

    @Test
    public void everyCommandMapsToAnOrderIntent() {
        assertEquals(IntentKind.ORDER_FOLLOW, CompanionCommandType.FOLLOW.toIntent());
        assertEquals(IntentKind.ORDER_STAY, CompanionCommandType.STAY.toIntent());
        assertEquals(IntentKind.ORDER_COME, CompanionCommandType.COME.toIntent());
        assertEquals(IntentKind.ORDER_GO_HOME, CompanionCommandType.GO_HOME.toIntent());
        assertEquals(IntentKind.ORDER_REST, CompanionCommandType.REST.toIntent());
        assertEquals(IntentKind.ORDER_WANDER, CompanionCommandType.WANDER.toIntent());
    }

    @Test
    public void everyMappedIntentIsAnOrder() {
        for (CompanionCommandType type : CompanionCommandType.values()) {
            assertTrue(
                type.name(),
                type.toIntent()
                    .isOrder());
        }
    }
}
