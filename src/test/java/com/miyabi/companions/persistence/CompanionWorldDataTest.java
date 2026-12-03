package com.miyabi.companions.persistence;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.UUID;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;

import org.junit.Test;

import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.CompanionProfileNbt;
import com.miyabi.companions.data.DespawnReason;
import com.miyabi.companions.data.NeedType;
import com.miyabi.companions.data.Personality;

public class CompanionWorldDataTest {

    @Test
    public void writesAndReadsProfilesWithIndexes() {
        CompanionWorldData source = new CompanionWorldData();
        CompanionProfile profile = profile(1L, 2L, new UUID(10L, 11L));
        profile.setName("Miyabi");
        profile.setHome(0, 10, 64, -20);
        profile.setLastKnown(-1, -30, 70, 5, 45.5F);
        profile.setDespawnReason(DespawnReason.UNLOAD);
        assertTrue(source.add(profile));

        NBTTagCompound nbt = new NBTTagCompound();
        source.writeToNBT(nbt);

        CompanionWorldData restored = new CompanionWorldData();
        restored.readFromNBT(nbt);

        assertEquals(1, restored.size());
        CompanionProfile decoded = restored.get(profile.getUuid());
        assertNotNull(decoded);
        assertEquals("Miyabi", decoded.getName());
        assertEquals(-1, decoded.getLastKnownDimension());
        assertEquals(-30, decoded.getLastKnownX());
        assertEquals(70, decoded.getLastKnownY());
        assertEquals(5, decoded.getLastKnownZ());
        assertEquals(45.5F, decoded.getLastKnownYaw(), 0.0F);
        assertEquals(DespawnReason.UNLOAD, decoded.getDespawnReason());
        assertEquals(
            profile.getUuid(),
            restored.getByOwner(profile.getOwnerUuid())
                .iterator()
                .next());
        assertEquals(
            profile.getUuid(),
            restored.getByChunk(-1, -2, 0)
                .iterator()
                .next());
        assertFalse(restored.isDirty());
    }

    @Test
    public void emptyDataRoundTrips() {
        CompanionWorldData source = new CompanionWorldData();
        NBTTagCompound nbt = new NBTTagCompound();
        source.writeToNBT(nbt);

        CompanionWorldData restored = new CompanionWorldData();
        restored.readFromNBT(nbt);

        assertTrue(restored.isEmpty());
        assertFalse(restored.isDirty());
    }

    @Test
    public void mutationsMarkDataDirty() {
        CompanionWorldData data = new CompanionWorldData();
        CompanionProfile profile = profile(1L, 2L, null);

        assertFalse(data.isDirty());
        assertTrue(data.add(profile));
        assertTrue(data.isDirty());

        data.setDirty(false);
        assertFalse(data.add(profile));
        assertFalse(data.isDirty());

        data.setDirty(false);
        profile.setLastKnown(0, 32, 64, 32, 0.0F);
        assertTrue(data.reindex(profile));
        assertTrue(data.isDirty());

        data.setDirty(false);
        assertSame(profile, data.remove(profile.getUuid()));
        assertTrue(data.isDirty());
        assertTrue(data.isEmpty());
    }

    @Test
    public void readingReplacesPreviousContents() {
        CompanionWorldData data = new CompanionWorldData();
        data.add(profile(1L, 2L, null));

        CompanionWorldData replacement = new CompanionWorldData();
        replacement.add(profile(3L, 4L, null));
        NBTTagCompound nbt = new NBTTagCompound();
        replacement.writeToNBT(nbt);

        data.readFromNBT(nbt);

        assertEquals(1, data.size());
        assertNull(data.get(new UUID(1L, 2L)));
        assertNotNull(data.get(new UUID(3L, 4L)));
        assertFalse(data.isDirty());
    }

    @Test
    public void duplicateProfilesInNbtAreRejected() {
        CompanionProfile first = profile(1L, 2L, null);
        CompanionProfile duplicate = profile(1L, 2L, new UUID(9L, 9L));
        NBTTagCompound nbt = CompanionProfileNbt.writeData(Collections.singletonList(first));
        nbt.getTagList(CompanionProfileNbt.KEY_PROFILES, 10)
            .appendTag(CompanionProfileNbt.write(duplicate));

        CompanionWorldData data = new CompanionWorldData();
        assertThrows(IllegalArgumentException.class, () -> data.readFromNBT(nbt));
        assertFalse(data.isSafeToWrite());
    }

    @Test
    public void futureDataIsNotOverwritten() {
        CompanionWorldData data = new CompanionWorldData();
        CompanionProfile original = profile(1L, 2L, null);
        data.add(original);

        NBTTagCompound future = CompanionProfileNbt.writeData(Collections.singletonList(original));
        future.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) (CompanionProfile.CURRENT_SCHEMA_VERSION + 1));

        assertThrows(IllegalArgumentException.class, () -> data.readFromNBT(future));
        assertFalse(data.isSafeToWrite());
        assertNotNull(data.get(original.getUuid()));
        assertThrows(IllegalStateException.class, () -> data.writeToNBT(new NBTTagCompound()));
    }

    @Test
    public void corruptDataIsNotOverwritten() {
        CompanionWorldData data = new CompanionWorldData();
        CompanionProfile original = profile(1L, 2L, null);
        data.add(original);

        NBTTagCompound corrupt = CompanionProfileNbt.writeData(Collections.singletonList(original));
        NBTTagList profiles = corrupt.getTagList(CompanionProfileNbt.KEY_PROFILES, 10);
        profiles.getCompoundTagAt(0)
            .removeTag("uuidLeast");

        assertThrows(IllegalArgumentException.class, () -> data.readFromNBT(corrupt));
        assertFalse(data.isSafeToWrite());
        assertNotNull(data.get(original.getUuid()));
        assertThrows(IllegalStateException.class, () -> data.writeToNBT(new NBTTagCompound()));
    }

    @Test
    public void existingUnreadableFileIsQuarantined() throws IOException {
        File directory = Files.createTempDirectory("miyabi-quarantine-")
            .toFile();
        try {
            TempSaveHandler saveHandler = new TempSaveHandler(directory);
            File file = saveHandler.getMapFileFromName(CompanionWorldData.DATA_NAME);
            Files.write(file.toPath(), new byte[] { 1, 2, 3, 4 });
            byte[] before = Files.readAllBytes(file.toPath());

            MapStorage storage = new MapStorage(saveHandler);
            CompanionWorldData data = CompanionWorldData.get(storage, file);

            assertFalse(data.isSafeToWrite());
            assertThrows(IllegalStateException.class, () -> data.writeToNBT(new NBTTagCompound()));

            data.markDirty();
            storage.saveAllData();

            assertArrayEquals(before, Files.readAllBytes(file.toPath()));
        } finally {
            deleteRecursively(directory);
        }
    }

    @Test
    public void absentFileCreatesWritableData() throws IOException {
        File directory = Files.createTempDirectory("miyabi-absent-")
            .toFile();
        try {
            TempSaveHandler saveHandler = new TempSaveHandler(directory);
            File file = saveHandler.getMapFileFromName(CompanionWorldData.DATA_NAME);

            MapStorage storage = new MapStorage(saveHandler);
            CompanionWorldData data = CompanionWorldData.get(storage, file);

            assertTrue(data.isSafeToWrite());
            assertTrue(data.isEmpty());
        } finally {
            deleteRecursively(directory);
        }
    }

    @Test
    public void persistsThroughARealTemporaryFile() throws IOException {
        File directory = Files.createTempDirectory("miyabi-world-")
            .toFile();
        try {
            TempSaveHandler saveHandler = new TempSaveHandler(directory);
            MapStorage storage = new MapStorage(saveHandler);
            CompanionWorldData source = CompanionWorldData.get(storage);
            CompanionProfile profile = profile(5L, 6L, new UUID(7L, 8L));
            profile.setName("Fichier");
            assertTrue(source.add(profile));

            storage.saveAllData();
            File file = saveHandler.getMapFileFromName(CompanionWorldData.DATA_NAME);
            assertTrue(file.isFile());
            assertTrue(file.length() > 0);

            MapStorage reopenedStorage = new MapStorage(saveHandler);
            CompanionWorldData restored = CompanionWorldData.get(reopenedStorage);
            assertEquals(1, restored.size());
            assertEquals(
                "Fichier",
                restored.get(profile.getUuid())
                    .getName());
        } finally {
            deleteRecursively(directory);
        }
    }

    @Test
    public void futureFileIsNotOverwritten() throws IOException {
        File directory = Files.createTempDirectory("miyabi-future-")
            .toFile();
        try {
            TempSaveHandler saveHandler = new TempSaveHandler(directory);
            File file = saveHandler.getMapFileFromName(CompanionWorldData.DATA_NAME);
            NBTTagCompound future = CompanionProfileNbt.writeData(Collections.<CompanionProfile>emptyList());
            future
                .setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) (CompanionProfile.CURRENT_SCHEMA_VERSION + 1));
            writeDataFile(file, future);
            byte[] before = Files.readAllBytes(file.toPath());

            MapStorage storage = new MapStorage(saveHandler);
            CompanionWorldData data = CompanionWorldData.get(storage);
            assertFalse(data.isSafeToWrite());
            data.markDirty();
            storage.saveAllData();

            assertArrayEquals(before, Files.readAllBytes(file.toPath()));
            assertThrows(IllegalStateException.class, () -> data.writeToNBT(new NBTTagCompound()));
        } finally {
            deleteRecursively(directory);
        }
    }

    @Test
    public void corruptFileIsNotOverwritten() throws IOException {
        File directory = Files.createTempDirectory("miyabi-corrupt-")
            .toFile();
        try {
            TempSaveHandler saveHandler = new TempSaveHandler(directory);
            File file = saveHandler.getMapFileFromName(CompanionWorldData.DATA_NAME);
            CompanionProfile profile = profile(9L, 10L, null);
            NBTTagCompound corrupt = CompanionProfileNbt.writeData(Collections.singletonList(profile));
            corrupt.getTagList(CompanionProfileNbt.KEY_PROFILES, 10)
                .getCompoundTagAt(0)
                .removeTag("uuidLeast");
            writeDataFile(file, corrupt);
            byte[] before = Files.readAllBytes(file.toPath());

            MapStorage storage = new MapStorage(saveHandler);
            CompanionWorldData data = CompanionWorldData.get(storage);
            assertFalse(data.isSafeToWrite());
            data.markDirty();
            storage.saveAllData();

            assertArrayEquals(before, Files.readAllBytes(file.toPath()));
            assertThrows(IllegalStateException.class, () -> data.writeToNBT(new NBTTagCompound()));
        } finally {
            deleteRecursively(directory);
        }
    }

    @Test
    public void mapStorageReturnsAndReusesTheSameInstance() {
        MapStorage storage = new MapStorage((ISaveHandler) null);

        CompanionWorldData first = CompanionWorldData.get(storage);
        CompanionWorldData second = CompanionWorldData.get(storage);

        assertNotNull(first);
        assertSame(first, second);
        assertEquals(CompanionWorldData.DATA_NAME, first.mapName);
        assertTrue(first.isEmpty());
    }

    @Test
    public void classHasTheStringConstructorRequiredByMapStorage() throws Exception {
        assertNotNull(CompanionWorldData.class.getConstructor(String.class));
        assertEquals("custom_name", new CompanionWorldData("custom_name").mapName);
    }

    @Test
    public void markChangedSignalsOnlyActualSimulationChanges() {
        CompanionWorldData data = new CompanionWorldData();
        CompanionProfile profile = profile(1L, 2L, null);
        assertTrue(data.add(profile));
        assertFalse(profile.isDirty());
        data.setDirty(false);

        profile.setNeed(NeedType.SATIETY, 900);
        assertTrue(data.markChanged(profile));
        assertTrue(data.isDirty());
        assertFalse(profile.isDirty());

        data.setDirty(false);
        assertFalse(data.markChanged(profile));
        assertFalse(data.isDirty());

        CompanionProfile unknown = profile(7L, 8L, null);
        unknown.setNeed(NeedType.SATIETY, 900);
        assertFalse(data.markChanged(unknown));
        assertFalse(data.isDirty());
    }

    @Test
    public void schemaOneDataIsMigratedOnRead() {
        CompanionProfile original = profile(5L, 6L, new UUID(7L, 8L));
        original.setName("Ancien");
        original.setLastKnown(-1, -30, 70, 5, 45.5F);
        NBTTagCompound nbt = CompanionProfileNbt.writeData(Collections.singletonList(original));
        makeSchemaOne(nbt);

        CompanionWorldData data = new CompanionWorldData();
        data.readFromNBT(nbt);

        CompanionProfile migrated = data.get(original.getUuid());
        assertNotNull(migrated);
        assertEquals("Ancien", migrated.getName());
        assertEquals(original.getOwnerUuid(), migrated.getOwnerUuid());
        assertEquals(-1, migrated.getLastKnownDimension());
        assertEquals(Personality.defaultFor(original.getUuid()), migrated.getPersonality());
        assertEquals(CompanionProfile.defaultNeeds()[NeedType.SATIETY.ordinal()], migrated.getNeed(NeedType.SATIETY));
        assertEquals(0L, migrated.getLastNeedsTick());
        assertFalse(migrated.isDirty());
    }

    private static CompanionProfile profile(long uuidMost, long uuidLeast, UUID owner) {
        CompanionProfile profile = new CompanionProfile(new UUID(uuidMost, uuidLeast));
        profile.setOwnerUuid(owner != null ? owner : new UUID(900L + uuidMost, 800L + uuidLeast));
        profile.setHome(0, 0, 64, 0);
        profile.setLastKnown(0, 0, 64, 0, 0.0F);
        return profile;
    }

    private static void makeSchemaOne(NBTTagCompound nbt) {
        nbt.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) 1);
        NBTTagList profiles = nbt.getTagList(CompanionProfileNbt.KEY_PROFILES, 10);
        for (int i = 0; i < profiles.tagCount(); i++) {
            NBTTagCompound tag = profiles.getCompoundTagAt(i);
            tag.removeTag("needs");
            tag.removeTag("personality");
            tag.removeTag("mood");
            tag.removeTag("lastNeedsTick");
            tag.removeTag("lastMoodTick");
        }
    }

    private static void writeDataFile(File file, NBTTagCompound data) throws IOException {
        NBTTagCompound wrapper = new NBTTagCompound();
        wrapper.setTag("data", data);
        try (FileOutputStream output = new FileOutputStream(file)) {
            CompressedStreamTools.writeCompressed(wrapper, output);
        }
    }

    private static void deleteRecursively(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }

    private static final class TempSaveHandler implements ISaveHandler {

        private final File directory;

        private TempSaveHandler(File directory) {
            this.directory = directory;
        }

        @Override
        public WorldInfo loadWorldInfo() {
            return null;
        }

        @Override
        public void checkSessionLock() throws MinecraftException {
            // Pas de verrou pour un monde temporaire de test.
        }

        @Override
        public IChunkLoader getChunkLoader(WorldProvider provider) {
            return null;
        }

        @Override
        public void saveWorldInfoWithPlayer(WorldInfo info, NBTTagCompound player) {
            // Aucune métadonnée de monde à sauvegarder dans ce test.
        }

        @Override
        public void saveWorldInfo(WorldInfo info) {
            // Aucune métadonnée de monde à sauvegarder dans ce test.
        }

        @Override
        public IPlayerFileData getSaveHandler() {
            return null;
        }

        @Override
        public void flush() {
            // Les flux de MapStorage sont déjà fermés par saveAllData.
        }

        @Override
        public File getWorldDirectory() {
            return this.directory;
        }

        @Override
        public File getMapFileFromName(String name) {
            return new File(this.directory, name + ".dat");
        }

        @Override
        public String getWorldDirectoryName() {
            return this.directory.getName();
        }
    }
}
