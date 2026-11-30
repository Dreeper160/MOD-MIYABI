package com.miyabi.companions.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * Codec NBT des profils.
 *
 * <p>
 * Le format racine contient une version de schéma et une liste de profils. La lecture d'un fichier
 * de monde est stricte : une version inconnue, un champ absent ou supplémentaire, un UUID dupliqué
 * ou une valeur d'énumération inconnue est refusé. La méthode {@link #read(NBTTagCompound)} reste
 * tolérante pour un profil isolé, mais elle n'est pas utilisée pour charger le monde.
 * </p>
 */
public final class CompanionProfileNbt {

    public static final String KEY_SCHEMA_VERSION = "schemaVersion";
    public static final String KEY_PROFILES = "profiles";

    static final String KEY_UUID_MOST = "uuidMost";
    static final String KEY_UUID_LEAST = "uuidLeast";
    static final String KEY_OWNER_MOST = "ownerMost";
    static final String KEY_OWNER_LEAST = "ownerLeast";
    static final String KEY_NAME = "name";
    static final String KEY_VARIANT = "variant";
    static final String KEY_HOME_DIMENSION = "homeDimension";
    static final String KEY_HOME_X = "homeX";
    static final String KEY_HOME_Y = "homeY";
    static final String KEY_HOME_Z = "homeZ";
    static final String KEY_LAST_DIMENSION = "lastKnownDimension";
    static final String KEY_LAST_X = "lastKnownX";
    static final String KEY_LAST_Y = "lastKnownY";
    static final String KEY_LAST_Z = "lastKnownZ";
    static final String KEY_LAST_YAW = "lastKnownYaw";
    static final String KEY_DESPAWN_REASON = "despawnReason";
    static final String KEY_FLAGS = "flags";

    private static final int TAG_BYTE = 1;
    private static final int TAG_INT = 3;
    private static final int TAG_LONG = 4;
    private static final int TAG_FLOAT = 5;
    private static final int TAG_STRING = 8;
    private static final int TAG_LIST = 9;
    private static final int TAG_COMPOUND = 10;

    private static final Set<String> ROOT_KEYS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList(KEY_SCHEMA_VERSION, KEY_PROFILES)));
    private static final Set<String> PROFILE_KEYS = Collections.unmodifiableSet(
        new HashSet<>(
            Arrays.asList(
                KEY_UUID_MOST,
                KEY_UUID_LEAST,
                KEY_OWNER_MOST,
                KEY_OWNER_LEAST,
                KEY_NAME,
                KEY_VARIANT,
                KEY_HOME_DIMENSION,
                KEY_HOME_X,
                KEY_HOME_Y,
                KEY_HOME_Z,
                KEY_LAST_DIMENSION,
                KEY_LAST_X,
                KEY_LAST_Y,
                KEY_LAST_Z,
                KEY_LAST_YAW,
                KEY_DESPAWN_REASON,
                KEY_FLAGS)));

    private CompanionProfileNbt() {
        // Classe utilitaire : pas d'instance.
    }

    /** Sérialise un profil individuel. */
    public static NBTTagCompound write(CompanionProfile profile) {
        if (profile == null) {
            throw new IllegalArgumentException("profile must not be null");
        }
        if (profile.getOwnerUuid() == null) {
            throw new IllegalArgumentException("profile owner must not be null");
        }

        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong(
            KEY_UUID_MOST,
            profile.getUuid()
                .getMostSignificantBits());
        tag.setLong(
            KEY_UUID_LEAST,
            profile.getUuid()
                .getLeastSignificantBits());

        if (profile.getOwnerUuid() != null) {
            tag.setLong(
                KEY_OWNER_MOST,
                profile.getOwnerUuid()
                    .getMostSignificantBits());
            tag.setLong(
                KEY_OWNER_LEAST,
                profile.getOwnerUuid()
                    .getLeastSignificantBits());
        }

        tag.setString(KEY_NAME, profile.getName());
        tag.setByte(KEY_VARIANT, profile.getVariant());
        tag.setInteger(KEY_HOME_DIMENSION, profile.getHomeDimension());
        tag.setInteger(KEY_HOME_X, profile.getHomeX());
        tag.setInteger(KEY_HOME_Y, profile.getHomeY());
        tag.setInteger(KEY_HOME_Z, profile.getHomeZ());
        tag.setInteger(KEY_LAST_DIMENSION, profile.getLastKnownDimension());
        tag.setInteger(KEY_LAST_X, profile.getLastKnownX());
        tag.setInteger(KEY_LAST_Y, profile.getLastKnownY());
        tag.setInteger(KEY_LAST_Z, profile.getLastKnownZ());
        tag.setFloat(KEY_LAST_YAW, profile.getLastKnownYaw());
        tag.setByte(
            KEY_DESPAWN_REASON,
            profile.getDespawnReason()
                .getId());
        tag.setInteger(KEY_FLAGS, profile.getFlags());
        return tag;
    }

    /** Sérialise la collection complète dans une nouvelle racine NBT versionnée. */
    public static NBTTagCompound writeData(Collection<CompanionProfile> profiles) {
        NBTTagCompound root = new NBTTagCompound();
        writeData(root, profiles);
        return root;
    }

    /** Écrit la collection complète dans une racine NBT existante. */
    public static void writeData(NBTTagCompound root, Collection<CompanionProfile> profiles) {
        if (root == null) {
            throw new IllegalArgumentException("root must not be null");
        }
        if (profiles == null) {
            throw new IllegalArgumentException("profiles must not be null");
        }

        NBTTagList list = new NBTTagList();
        Set<UUID> written = new HashSet<>();
        for (CompanionProfile profile : profiles) {
            if (profile == null) {
                throw new IllegalArgumentException("profile must not be null");
            }
            if (!written.add(profile.getUuid())) {
                throw new IllegalArgumentException("duplicate profile uuid: " + profile.getUuid());
            }
            list.appendTag(write(profile));
        }

        root.setByte(KEY_SCHEMA_VERSION, CompanionProfile.CURRENT_SCHEMA_VERSION);
        root.setTag(KEY_PROFILES, list);
    }

    /**
     * Lit une racine NBT en mode strict.
     *
     * <p>
     * Toute donnée non comprise est refusée : schéma absent ou futur, profil incomplet, UUID
     * dupliqué ou valeur d'énumération inconnue. Ce mode est utilisé pour les fichiers du monde
     * afin qu'une donnée anormale ne soit jamais réécrite sous un schéma normalisé.
     * </p>
     *
     * @throws IllegalArgumentException si la racine n'est pas entièrement lisible
     */
    public static List<CompanionProfile> readData(NBTTagCompound root) {
        if (root == null) {
            throw new IllegalArgumentException("root must not be null");
        }
        if (!root.hasKey(KEY_SCHEMA_VERSION, TAG_BYTE)) {
            throw new IllegalArgumentException("missing or invalid schemaVersion");
        }
        requireOnly(root, ROOT_KEYS, "root");

        int version = root.getByte(KEY_SCHEMA_VERSION);
        if (version > CompanionProfile.CURRENT_SCHEMA_VERSION) {
            throw new IllegalArgumentException("unsupported schema version: " + version);
        }
        if (version < CompanionProfile.CURRENT_SCHEMA_VERSION) {
            ProfileMigrations.migrate(
                root,
                version,
                CompanionProfile.CURRENT_SCHEMA_VERSION,
                Collections.<ProfileMigrations.Step>emptyList());
        }

        if (!root.hasKey(KEY_PROFILES, TAG_LIST)) {
            throw new IllegalArgumentException("missing or invalid profiles list");
        }

        NBTTagList list = root.getTagList(KEY_PROFILES, TAG_COMPOUND);
        List<CompanionProfile> profiles = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (int i = 0; i < list.tagCount(); i++) {
            CompanionProfile profile = readStrict(list.getCompoundTagAt(i));
            if (!seen.add(profile.getUuid())) {
                throw new IllegalArgumentException("duplicate profile uuid: " + profile.getUuid());
            }
            profiles.add(profile);
        }
        return profiles;
    }

    /**
     * Lit un profil individuel.
     *
     * @return le profil, ou {@code null} si l'UUID est absent ou nul
     */
    public static CompanionProfile read(NBTTagCompound tag) {
        if (tag == null || !tag.hasKey(KEY_UUID_MOST, TAG_LONG) || !tag.hasKey(KEY_UUID_LEAST, TAG_LONG)) {
            return null;
        }

        UUID uuid = toUuid(tag.getLong(KEY_UUID_MOST), tag.getLong(KEY_UUID_LEAST));
        if (uuid == null) {
            return null;
        }

        CompanionProfile profile = new CompanionProfile(uuid);
        profile.setOwnerUuid(readUuid(tag, KEY_OWNER_MOST, KEY_OWNER_LEAST));
        profile.setName(tag.hasKey(KEY_NAME, TAG_STRING) ? tag.getString(KEY_NAME) : "");
        profile.setVariant(tag.hasKey(KEY_VARIANT, TAG_BYTE) ? tag.getByte(KEY_VARIANT) : 0);
        profile.setHome(
            readInt(tag, KEY_HOME_DIMENSION, 0),
            readInt(tag, KEY_HOME_X, 0),
            readInt(tag, KEY_HOME_Y, 0),
            readInt(tag, KEY_HOME_Z, 0));
        profile.setLastKnown(
            readInt(tag, KEY_LAST_DIMENSION, 0),
            readInt(tag, KEY_LAST_X, 0),
            readInt(tag, KEY_LAST_Y, 0),
            readInt(tag, KEY_LAST_Z, 0),
            tag.hasKey(KEY_LAST_YAW, TAG_FLOAT) ? tag.getFloat(KEY_LAST_YAW) : 0.0F);
        profile.setDespawnReason(
            DespawnReason.fromId(tag.hasKey(KEY_DESPAWN_REASON, TAG_BYTE) ? tag.getByte(KEY_DESPAWN_REASON) : 0));
        profile.setFlags(readInt(tag, KEY_FLAGS, 0));
        return profile;
    }

    private static CompanionProfile readStrict(NBTTagCompound tag) {
        if (tag == null) {
            throw new IllegalArgumentException("profile entry is not a compound");
        }
        requireOnly(tag, PROFILE_KEYS, "profile");

        require(tag, KEY_UUID_MOST, TAG_LONG);
        require(tag, KEY_UUID_LEAST, TAG_LONG);

        require(tag, KEY_OWNER_MOST, TAG_LONG);
        require(tag, KEY_OWNER_LEAST, TAG_LONG);

        require(tag, KEY_NAME, TAG_STRING);
        if (tag.getString(KEY_NAME)
            .length() > CompanionProfile.MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("profile name exceeds " + CompanionProfile.MAX_NAME_LENGTH);
        }
        require(tag, KEY_VARIANT, TAG_BYTE);
        require(tag, KEY_HOME_DIMENSION, TAG_INT);
        require(tag, KEY_HOME_X, TAG_INT);
        require(tag, KEY_HOME_Y, TAG_INT);
        require(tag, KEY_HOME_Z, TAG_INT);
        require(tag, KEY_LAST_DIMENSION, TAG_INT);
        require(tag, KEY_LAST_X, TAG_INT);
        require(tag, KEY_LAST_Y, TAG_INT);
        require(tag, KEY_LAST_Z, TAG_INT);
        require(tag, KEY_LAST_YAW, TAG_FLOAT);
        require(tag, KEY_DESPAWN_REASON, TAG_BYTE);
        require(tag, KEY_FLAGS, TAG_INT);

        if (DespawnReason.fromIdOrNull(tag.getByte(KEY_DESPAWN_REASON)) == null) {
            throw new IllegalArgumentException("unknown despawn reason: " + tag.getByte(KEY_DESPAWN_REASON));
        }

        CompanionProfile profile = read(tag);
        if (profile == null) {
            throw new IllegalArgumentException("profile has an invalid or absent uuid");
        }
        return profile;
    }

    private static void require(NBTTagCompound tag, String key, int type) {
        if (!tag.hasKey(key, type)) {
            throw new IllegalArgumentException("missing or invalid profile field: " + key);
        }
    }

    private static void requireOnly(NBTTagCompound tag, Set<String> allowed, String kind) {
        for (String key : tag.func_150296_c()) {
            if (!allowed.contains(key)) {
                throw new IllegalArgumentException("unknown " + kind + " field: " + key);
            }
        }
    }

    private static UUID readUuid(NBTTagCompound tag, String mostKey, String leastKey) {
        if (!tag.hasKey(mostKey, TAG_LONG) || !tag.hasKey(leastKey, TAG_LONG)) {
            return null;
        }
        return toUuid(tag.getLong(mostKey), tag.getLong(leastKey));
    }

    private static UUID toUuid(long most, long least) {
        if (most == 0L && least == 0L) {
            return null;
        }
        return new UUID(most, least);
    }

    private static int readInt(NBTTagCompound tag, String key, int fallback) {
        return tag.hasKey(key, TAG_INT) ? tag.getInteger(key) : fallback;
    }
}
