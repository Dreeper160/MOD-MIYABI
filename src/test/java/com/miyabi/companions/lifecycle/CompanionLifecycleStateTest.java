package com.miyabi.companions.lifecycle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldServer;

import org.junit.Test;

import com.miyabi.companions.Config;
import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.DespawnReason;
import com.miyabi.companions.entity.EntityCompanion;
import com.miyabi.companions.persistence.CompanionWorldData;

public class CompanionLifecycleStateTest {

    private static final UUID OWNER = new UUID(1L, 1L);
    private static final UUID PROFILE = new UUID(2L, 2L);

    /** Doubles sans constructeur Minecraft : aucun monde ni serveur réel n'est ouvert. */
    private static Object allocate(Class<?> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field singleton = unsafeClass.getDeclaredField("theUnsafe");
        singleton.setAccessible(true);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return allocateInstance.invoke(singleton.get(null), type);
    }

    private static class TestWorld extends WorldServer {

        public TestWorld() {
            super(null, null, "test", 0, null, null);
        }

        @Override
        public Entity getEntityByID(int id) {
            for (Entity entity : this.loadedEntityList) {
                if (entity.getEntityId() == id) {
                    return entity;
                }
            }
            return null;
        }
    }

    private static class TestServer extends DedicatedServer {

        public TestServer() {
            super(new File("."));
        }

        @Override
        public WorldServer worldServerForDimension(int dimension) {
            for (WorldServer world : this.worldServers) {
                if (world.provider.dimensionId == dimension) {
                    return world;
                }
            }
            return null;
        }
    }

    private static class Fixture {

        final CompanionLifecycle lifecycle = new CompanionLifecycle();
        final CompanionWorldData data = new CompanionWorldData();
        final CompanionProfile profile = new CompanionProfile(PROFILE);
        final TestWorld world;
        final TestServer server;
        final CompanionRuntimeRegistry claims;

        Fixture() throws Exception {
            this.world = (TestWorld) allocate(TestWorld.class);
            this.world.loadedEntityList = new ArrayList<>();
            Field provider = net.minecraft.world.World.class.getDeclaredField("provider");
            provider.setAccessible(true);
            provider.set(this.world, new WorldProviderSurface());
            this.world.provider.dimensionId = 0;
            this.server = (TestServer) allocate(TestServer.class);
            this.server.worldServers = new WorldServer[] { this.world };
            this.profile.setOwnerUuid(OWNER);
            this.profile.setHome(0, 0, 64, 0);
            this.profile.setLastKnown(0, 0, 64, 0, 0);
            this.data.add(this.profile);
            Field dataField = CompanionLifecycle.class.getDeclaredField("data");
            dataField.setAccessible(true);
            dataField.set(this.lifecycle, this.data);
            Field writable = CompanionLifecycle.class.getDeclaredField("writable");
            writable.setAccessible(true);
            writable.setBoolean(this.lifecycle, true);
            Field claimsField = CompanionLifecycle.class.getDeclaredField("claims");
            claimsField.setAccessible(true);
            this.claims = (CompanionRuntimeRegistry) claimsField.get(this.lifecycle);
            this.lifecycle.onOwnerLoggedIn(OWNER);
        }

        EntityCompanion entity(int id, int x) throws Exception {
            EntityCompanion entity = (EntityCompanion) allocate(EntityCompanion.class);
            entity.setEntityId(id);
            entity.setProfileUuid(PROFILE);
            entity.worldObj = this.world;
            entity.posX = x;
            entity.posY = 64;
            this.world.loadedEntityList.add(entity);
            return entity;
        }
    }

    @Test
    public void logoutUsesClaimNotDuplicateAndDeadlineRemovesBoth() throws Exception {
        String previousPolicy = Config.ownerOfflinePolicy;
        int previousDelay = Config.ownerOfflineGoHomeDelayTicks;
        try {
            Config.ownerOfflinePolicy = "GO_HOME";
            Config.ownerOfflineGoHomeDelayTicks = 1;
            Fixture fixture = new Fixture();
            EntityCompanion duplicate = fixture.entity(1, 0);
            EntityCompanion official = fixture.entity(2, 12);
            fixture.claims.claim(PROFILE, 2, 0);
            fixture.lifecycle.onOwnerLoggedOut(OWNER, fixture.server);
            assertEquals(12, fixture.profile.getLastKnownX());
            assertEquals(DespawnReason.NONE, fixture.profile.getDespawnReason());
            assertEquals(1, fixture.lifecycle.getStoreCountdown(OWNER));
            assertFalse(duplicate.isDead);
            assertFalse(official.isDead);

            fixture.lifecycle.tick(fixture.server);
            assertEquals(DespawnReason.OWNER_OFFLINE, fixture.profile.getDespawnReason());
            assertEquals(0, fixture.profile.getLastKnownX());
            assertTrue(duplicate.isDead);
            assertTrue(official.isDead);
            assertNull(fixture.lifecycle.getClaim(PROFILE));
            assertEquals(-1, fixture.lifecycle.getStoreCountdown(OWNER));
        } finally {
            Config.ownerOfflinePolicy = previousPolicy;
            Config.ownerOfflineGoHomeDelayTicks = previousDelay;
        }
    }

    @Test
    public void logoutWithoutClaimChoosesSmallestIdAndReconnectCancelsDeadline() throws Exception {
        String previousPolicy = Config.ownerOfflinePolicy;
        try {
            Config.ownerOfflinePolicy = "GO_HOME";
            Fixture fixture = new Fixture();
            EntityCompanion duplicate = fixture.entity(20, 0);
            EntityCompanion candidate = fixture.entity(10, 12);
            fixture.lifecycle.onOwnerLoggedOut(OWNER, fixture.server);
            assertEquals(12, fixture.profile.getLastKnownX());
            assertEquals(DespawnReason.NONE, fixture.profile.getDespawnReason());
            assertTrue(fixture.lifecycle.getStoreCountdown(OWNER) >= 0);
            fixture.lifecycle.onOwnerLoggedIn(OWNER);
            assertEquals(-1, fixture.lifecycle.getStoreCountdown(OWNER));
            assertFalse(candidate.isDead);
            assertFalse(duplicate.isDead);
        } finally {
            Config.ownerOfflinePolicy = previousPolicy;
        }
    }

    @Test
    public void logoutAtHomeClearsOfficialClaimAndAllDuplicates() throws Exception {
        String previousPolicy = Config.ownerOfflinePolicy;
        try {
            Config.ownerOfflinePolicy = "GO_HOME";
            Fixture fixture = new Fixture();
            EntityCompanion duplicate = fixture.entity(1, 12);
            EntityCompanion official = fixture.entity(2, 0);
            fixture.claims.claim(PROFILE, 2, 0);
            assertNotNull(fixture.lifecycle.getClaim(PROFILE));
            fixture.lifecycle.onOwnerLoggedOut(OWNER, fixture.server);
            assertEquals(DespawnReason.OWNER_OFFLINE, fixture.profile.getDespawnReason());
            assertTrue(duplicate.isDead);
            assertTrue(official.isDead);
            assertNull(fixture.lifecycle.getClaim(PROFILE));
        } finally {
            Config.ownerOfflinePolicy = previousPolicy;
        }
    }

    @Test
    public void logoutReleasesStaleClaimAndStoresWhenNoProjectionIsLoaded() throws Exception {
        String previousPolicy = Config.ownerOfflinePolicy;
        try {
            Config.ownerOfflinePolicy = "GO_HOME";
            Fixture fixture = new Fixture();
            fixture.claims.claim(PROFILE, 42, 0);
            fixture.lifecycle.onOwnerLoggedOut(OWNER, fixture.server);
            assertEquals(DespawnReason.OWNER_OFFLINE, fixture.profile.getDespawnReason());
            assertNull(fixture.lifecycle.getClaim(PROFILE));
            assertEquals(-1, fixture.lifecycle.getStoreCountdown(OWNER));
        } finally {
            Config.ownerOfflinePolicy = previousPolicy;
        }
    }

    @Test
    public void stayKeepsOfficialProjectionAndDoesNotScheduleStore() throws Exception {
        String previousPolicy = Config.ownerOfflinePolicy;
        try {
            Config.ownerOfflinePolicy = "STAY";
            Fixture fixture = new Fixture();
            EntityCompanion official = fixture.entity(2, 12);
            fixture.claims.claim(PROFILE, 2, 0);
            fixture.lifecycle.onOwnerLoggedOut(OWNER, fixture.server);
            assertEquals(12, fixture.profile.getLastKnownX());
            assertEquals(DespawnReason.NONE, fixture.profile.getDespawnReason());
            assertFalse(official.isDead);
            assertNotNull(fixture.lifecycle.getClaim(PROFILE));
            assertEquals(-1, fixture.lifecycle.getStoreCountdown(OWNER));
        } finally {
            Config.ownerOfflinePolicy = previousPolicy;
        }
    }

    @Test
    public void movingProjectionUpdatesIndexAndOfflineDecision() {
        CompanionWorldData data = new CompanionWorldData();
        CompanionProfile profile = new CompanionProfile(new UUID(1L, 2L));
        profile.setHome(0, 550, 168, -343);
        profile.setLastKnown(0, 550, 168, -343, 0.0F);
        data.add(profile);
        data.setDirty(false);

        assertTrue(CompanionLifecycle.isAtHome(profile));
        CompanionLifecycle.updateLastKnown(data, profile, 0, 550, 161, -343, 15.0F);
        assertFalse(CompanionLifecycle.isAtHome(profile));
        assertEquals(
            OwnerOfflinePolicy.Action.SCHEDULE,
            OwnerOfflinePolicy.GO_HOME.decide(true, CompanionLifecycle.isAtHome(profile)));
        assertTrue(data.isDirty());

        data.setDirty(false);
        CompanionLifecycle.updateLastKnown(data, profile, 0, 550, 161, -343, 15.0F);
        assertFalse(data.isDirty());

        CompanionLifecycle.updateLastKnown(data, profile, -1, -1, 64, 32, 30.0F);
        assertFalse(
            data.getByChunk(0, 34, -22)
                .contains(profile.getUuid()));
        assertTrue(
            data.getByChunk(-1, -1, 2)
                .contains(profile.getUuid()));
        assertFalse(CompanionLifecycle.isAtHome(profile));

        CompanionLifecycle.updateLastKnown(data, profile, 0, 550, 168, -343, 0.0F);
        assertTrue(CompanionLifecycle.isAtHome(profile));
        assertEquals(
            OwnerOfflinePolicy.Action.STORE,
            OwnerOfflinePolicy.GO_HOME.decide(true, CompanionLifecycle.isAtHome(profile)));
    }

    @Test
    public void storedProfileSurvivesAChunkUnload() {
        assertTrue(CompanionLifecycle.shouldKeepStored(DespawnReason.OWNER_OFFLINE, DespawnReason.UNLOAD));
    }

    @Test
    public void otherStatesCanBecomeUnloaded() {
        assertFalse(CompanionLifecycle.shouldKeepStored(DespawnReason.NONE, DespawnReason.UNLOAD));
        assertFalse(CompanionLifecycle.shouldKeepStored(DespawnReason.UNLOAD, DespawnReason.UNLOAD));
    }

    @Test
    public void terminalStatesAreNotResurrectedByAChunkUnload() {
        assertFalse(CompanionLifecycle.shouldKeepStored(DespawnReason.DEATH, DespawnReason.UNLOAD));
        assertFalse(CompanionLifecycle.shouldKeepStored(DespawnReason.ADMIN, DespawnReason.UNLOAD));
    }

    @Test
    public void storedProfileCanStillBeMarkedByDeathOrAdmin() {
        assertFalse(CompanionLifecycle.shouldKeepStored(DespawnReason.OWNER_OFFLINE, DespawnReason.DEATH));
        assertFalse(CompanionLifecycle.shouldKeepStored(DespawnReason.OWNER_OFFLINE, DespawnReason.ADMIN));
    }
}
