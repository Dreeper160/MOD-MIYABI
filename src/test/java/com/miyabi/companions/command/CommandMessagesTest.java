package com.miyabi.companions.command;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Tests des messages d'acquittement de {@code debug event} (R3-04) et {@code debug simulate}
 * (R3-05). Aucun type Minecraft n'est chargé.
 */
public class CommandMessagesTest {

    @Test
    public void eventMessagePromisesAPassWhenAnEntityIsLoaded() {
        String message = CommandMessages.eventPublished("FED", 100, 20, true);

        assertTrue(message, message.contains("prochaine passe"));
        assertTrue(message, message.contains("≤ 20 ticks"));
        assertFalse(message, message.contains("attente"));
    }

    @Test
    public void eventMessageDoesNotPromiseAPassWithoutLoadedEntity() {
        String message = CommandMessages.eventPublished("FED", 100, 20, false);

        assertTrue(message, message.contains("attente du chargement"));
        assertFalse(message, message.contains("prochaine passe"));
    }

    @Test
    public void simulatedMessageStatesThatNoPassIsApplied() {
        String message = CommandMessages.simulated(6000, true);

        assertTrue(message, message.contains("sans passe ni restauration passive"));
        assertTrue(message, message.contains("profil modifié"));
    }

    @Test
    public void simulatedMessageReportsAnUnchangedProfile() {
        assertEquals(
            "0 tick(s) simulés (avance directe, sans passe ni restauration passive) ; aucun changement.",
            CommandMessages.simulated(0, false));
    }
}
