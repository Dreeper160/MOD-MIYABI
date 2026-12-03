package com.miyabi.companions.network;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Priorité des refus d'un ordre. Aucune dépendance à Minecraft : la classe testée est pure.
 */
public class CommandValidatorTest {

    @Test
    public void acceptsWhenEveryCheckPasses() {
        assertEquals(AckCode.OK, CommandValidator.validate(new CommandChecks()));
    }

    @Test
    public void nullChecksIsInvalid() {
        assertEquals(AckCode.INVALID, CommandValidator.validate(null));
    }

    @Test
    public void damagedCommandIsInvalid() {
        assertEquals(AckCode.INVALID, CommandValidator.validate(new CommandChecks().commandValid(false)));
    }

    @Test
    public void quotaIsCheckedBeforeTheEntity() {
        CommandChecks checks = new CommandChecks().rateAllowed(false)
            .entityFound(false);
        assertEquals(AckCode.LIMIT_REACHED, CommandValidator.validate(checks));
    }

    @Test
    public void quotaIsCheckedAfterThePayload() {
        CommandChecks checks = new CommandChecks().commandValid(false)
            .rateAllowed(false);
        assertEquals(AckCode.INVALID, CommandValidator.validate(checks));
    }

    @Test
    public void unknownCompanionIsNotFound() {
        assertEquals(AckCode.NOT_FOUND, CommandValidator.validate(new CommandChecks().entityFound(false)));
    }

    @Test
    public void ownershipWinsOverRange() {
        CommandChecks checks = new CommandChecks().ownerMatches(false)
            .withinRange(false);
        assertEquals(AckCode.NOT_OWNER, CommandValidator.validate(checks));
    }

    @Test
    public void anotherDimensionIsOutOfRange() {
        assertEquals(AckCode.OUT_OF_RANGE, CommandValidator.validate(new CommandChecks().sameDimension(false)));
    }

    @Test
    public void distanceIsOutOfRange() {
        assertEquals(AckCode.OUT_OF_RANGE, CommandValidator.validate(new CommandChecks().withinRange(false)));
    }

    @Test
    public void unloadedChunkIsReported() {
        assertEquals(AckCode.UNLOADED, CommandValidator.validate(new CommandChecks().chunkLoaded(false)));
    }

    @Test
    public void cooldownIsReported() {
        assertEquals(AckCode.COOLDOWN, CommandValidator.validate(new CommandChecks().cooldownReady(false)));
    }

    @Test
    public void everyCodeIsReachable() {
        // Un code qui n'est jamais produit est un bug de contrat : chaque refus doit être testé.
        assertEquals(AckCode.INVALID, CommandValidator.validate(new CommandChecks().commandValid(false)));
        assertEquals(AckCode.LIMIT_REACHED, CommandValidator.validate(new CommandChecks().rateAllowed(false)));
        assertEquals(AckCode.NOT_FOUND, CommandValidator.validate(new CommandChecks().entityFound(false)));
        assertEquals(AckCode.NOT_OWNER, CommandValidator.validate(new CommandChecks().ownerMatches(false)));
        assertEquals(AckCode.OUT_OF_RANGE, CommandValidator.validate(new CommandChecks().sameDimension(false)));
        assertEquals(AckCode.UNLOADED, CommandValidator.validate(new CommandChecks().chunkLoaded(false)));
        assertEquals(AckCode.COOLDOWN, CommandValidator.validate(new CommandChecks().cooldownReady(false)));
    }
}
