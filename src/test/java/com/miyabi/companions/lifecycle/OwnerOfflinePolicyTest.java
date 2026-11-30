package com.miyabi.companions.lifecycle;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.lang.reflect.Field;

import net.minecraftforge.common.config.Configuration;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.miyabi.companions.Config;

import cpw.mods.fml.relauncher.FMLInjectionData;

public class OwnerOfflinePolicyTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void configurationPersistsNormalizedPolicy() throws Exception {
        File file = temporaryFolder.newFile("miyabi.cfg");
        Field minecraftHome = FMLInjectionData.class.getDeclaredField("minecraftHome");
        minecraftHome.setAccessible(true);
        Object previousHome = minecraftHome.get(null);
        minecraftHome.set(null, temporaryFolder.getRoot());
        String previousPolicy = Config.ownerOfflinePolicy;
        int previousDelay = Config.ownerOfflineGoHomeDelayTicks;
        boolean previousMigration = Config.legacyMigrationEnabled;
        String previousGreeting = Config.greeting;
        try {
            Config.synchronizeConfiguration(file);
            for (String[] example : new String[][] { { "BOGUS", "GO_HOME" }, { "stay", "STAY" },
                { "STORE", "STORE" } }) {
                Configuration editor = new Configuration(file);
                editor.load();
                editor.get(Configuration.CATEGORY_GENERAL, "ownerOfflinePolicy", "GO_HOME")
                    .set(example[0]);
                editor.save();

                Config.synchronizeConfiguration(file);
                Configuration reloaded = new Configuration(file);
                reloaded.load();
                assertEquals(example[1], Config.ownerOfflinePolicy);
                assertEquals(
                    example[1],
                    reloaded.get(Configuration.CATEGORY_GENERAL, "ownerOfflinePolicy", "missing")
                        .getString());
            }
        } finally {
            Config.ownerOfflinePolicy = previousPolicy;
            Config.ownerOfflineGoHomeDelayTicks = previousDelay;
            Config.legacyMigrationEnabled = previousMigration;
            Config.greeting = previousGreeting;
            minecraftHome.set(null, previousHome);
        }
    }

    @Test
    public void parserAcceptsTheThreeDocumentedValues() {
        assertEquals(OwnerOfflinePolicy.STAY, OwnerOfflinePolicy.fromConfig("STAY"));
        assertEquals(OwnerOfflinePolicy.GO_HOME, OwnerOfflinePolicy.fromConfig("GO_HOME"));
        assertEquals(OwnerOfflinePolicy.STORE, OwnerOfflinePolicy.fromConfig("STORE"));
    }

    @Test
    public void parserIgnoresCaseAndSurroundingSpaces() {
        assertEquals(OwnerOfflinePolicy.STAY, OwnerOfflinePolicy.fromConfig("  stay "));
        assertEquals(OwnerOfflinePolicy.GO_HOME, OwnerOfflinePolicy.fromConfig("go_home"));
        assertEquals(OwnerOfflinePolicy.STORE, OwnerOfflinePolicy.fromConfig("Store"));
    }

    @Test
    public void parserFallsBackToGoHomeForMissingOrUnknownValues() {
        assertEquals(OwnerOfflinePolicy.GO_HOME, OwnerOfflinePolicy.fromConfig(null));
        assertEquals(OwnerOfflinePolicy.GO_HOME, OwnerOfflinePolicy.fromConfig(""));
        assertEquals(OwnerOfflinePolicy.GO_HOME, OwnerOfflinePolicy.fromConfig("   "));
        assertEquals(OwnerOfflinePolicy.GO_HOME, OwnerOfflinePolicy.fromConfig("TELEPORT"));
    }

    @Test
    public void stayNeverActs() {
        assertEquals(OwnerOfflinePolicy.Action.NONE, OwnerOfflinePolicy.STAY.decide(true, false));
        assertEquals(OwnerOfflinePolicy.Action.NONE, OwnerOfflinePolicy.STAY.decide(true, true));
        assertEquals(OwnerOfflinePolicy.Action.NONE, OwnerOfflinePolicy.STAY.decide(false, false));
        assertEquals(OwnerOfflinePolicy.Action.NONE, OwnerOfflinePolicy.STAY.decide(false, true));
    }

    @Test
    public void storeAlwaysStoresImmediately() {
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.STORE.decide(true, false));
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.STORE.decide(true, true));
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.STORE.decide(false, false));
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.STORE.decide(false, true));
    }

    @Test
    public void goHomeSchedulesOnlyALivingCompanionAwayFromHome() {
        assertEquals(OwnerOfflinePolicy.Action.SCHEDULE, OwnerOfflinePolicy.GO_HOME.decide(true, false));
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.GO_HOME.decide(true, true));
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.GO_HOME.decide(false, false));
        assertEquals(OwnerOfflinePolicy.Action.STORE, OwnerOfflinePolicy.GO_HOME.decide(false, true));
    }
}
