package com.miyabi.companions.lifecycle;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.UUID;

import org.junit.Test;

public class LegacyMigrationPolicyTest {

    private static final UUID VALID = new UUID(1L, 2L);
    private static final UUID OWNER = new UUID(3L, 4L);

    @Test
    public void validUnknownProfileIsMigratable() {
        assertTrue(CompanionLifecycle.canMigrateLegacy(true, true, VALID, false, OWNER));
    }

    @Test
    public void migrationMustBeEnabled() {
        assertFalse(CompanionLifecycle.canMigrateLegacy(false, true, VALID, false, OWNER));
    }

    @Test
    public void uuidMustComeFromNbt() {
        assertFalse(CompanionLifecycle.canMigrateLegacy(true, false, VALID, false, OWNER));
    }

    @Test
    public void knownProfileIsNotMigratedAgain() {
        assertFalse(CompanionLifecycle.canMigrateLegacy(true, true, VALID, true, OWNER));
    }

    @Test
    public void nullOrNilUuidIsRejected() {
        assertFalse(CompanionLifecycle.canMigrateLegacy(true, true, null, false, OWNER));
        assertFalse(CompanionLifecycle.canMigrateLegacy(true, true, new UUID(0L, 0L), false, OWNER));
    }

    @Test
    public void ownerlessEntityIsNotMigratable() {
        assertFalse(CompanionLifecycle.canMigrateLegacy(true, true, VALID, false, null));
    }
}
