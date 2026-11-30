package com.miyabi.companions.data;

import java.util.UUID;

/**
 * Données durables d'un compagnon.
 *
 * <p>
 * Cette classe est volontairement indépendante du monde et des entités Minecraft : elle peut être
 * testée sans lancer un serveur. L'entité {@code EntityCompanion} n'est qu'une projection de ce
 * profil dans un monde chargé.
 * </p>
 *
 * <p>
 * Le schéma de la Phase 2 est volontairement minimal. Les besoins, émotions, souvenirs et relations
 * seront ajoutés en Phase 3 avec un nouveau {@code schemaVersion}.
 * </p>
 */
public class CompanionProfile {

    /** Version du schéma produite par cette phase. */
    public static final byte CURRENT_SCHEMA_VERSION = 1;

    /** Longueur maximale du nom affiché. */
    public static final int MAX_NAME_LENGTH = 64;

    /** Le profil a été créé depuis une entité de la Phase 1. */
    public static final int FLAG_LEGACY_ADOPTED = 1;

    /** Le propriétaire est hors ligne et le retour au foyer attend la Phase 4. */
    public static final int FLAG_RETURN_HOME_PENDING = 1 << 1;

    private final UUID uuid;
    private UUID ownerUuid;
    private String name;
    private byte variant;

    private int homeDimension;
    private int homeX;
    private int homeY;
    private int homeZ;

    private int lastKnownDimension;
    private int lastKnownX;
    private int lastKnownY;
    private int lastKnownZ;
    private float lastKnownYaw;

    private DespawnReason despawnReason;
    private int flags;
    private final byte schemaVersion;

    /**
     * Crée un profil vide avec son identité définitive.
     *
     * @throws IllegalArgumentException si {@code uuid} est nul
     */
    public CompanionProfile(UUID uuid) {
        if (uuid == null) {
            throw new IllegalArgumentException("uuid must not be null");
        }
        this.uuid = uuid;
        this.name = "";
        this.despawnReason = DespawnReason.NONE;
        this.schemaVersion = CURRENT_SCHEMA_VERSION;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    public String getName() {
        return this.name;
    }

    /**
     * Définit le nom affiché en appliquant la limite de 64 caractères sans couper une paire de
     * surrogats UTF-16.
     */
    public void setName(String name) {
        this.name = sanitizeName(name);
    }

    public byte getVariant() {
        return this.variant;
    }

    public void setVariant(byte variant) {
        this.variant = variant;
    }

    public int getHomeDimension() {
        return this.homeDimension;
    }

    public int getHomeX() {
        return this.homeX;
    }

    public int getHomeY() {
        return this.homeY;
    }

    public int getHomeZ() {
        return this.homeZ;
    }

    public void setHome(int dimension, int x, int y, int z) {
        this.homeDimension = dimension;
        this.homeX = x;
        this.homeY = y;
        this.homeZ = z;
    }

    public int getLastKnownDimension() {
        return this.lastKnownDimension;
    }

    public int getLastKnownX() {
        return this.lastKnownX;
    }

    public int getLastKnownY() {
        return this.lastKnownY;
    }

    public int getLastKnownZ() {
        return this.lastKnownZ;
    }

    public float getLastKnownYaw() {
        return this.lastKnownYaw;
    }

    public void setLastKnown(int dimension, int x, int y, int z, float yaw) {
        this.lastKnownDimension = dimension;
        this.lastKnownX = x;
        this.lastKnownY = y;
        this.lastKnownZ = z;
        this.lastKnownYaw = yaw;
    }

    public DespawnReason getDespawnReason() {
        return this.despawnReason;
    }

    public void setDespawnReason(DespawnReason despawnReason) {
        this.despawnReason = despawnReason == null ? DespawnReason.NONE : despawnReason;
    }

    public int getFlags() {
        return this.flags;
    }

    public void setFlags(int flags) {
        this.flags = flags;
    }

    public boolean hasFlag(int flag) {
        return (this.flags & flag) != 0;
    }

    public void setFlag(int flag) {
        this.flags |= flag;
    }

    public void clearFlag(int flag) {
        this.flags &= ~flag;
    }

    public byte getSchemaVersion() {
        return this.schemaVersion;
    }

    /**
     * Normalise un nom : {@code null} devient une chaîne vide, et la longueur est plafonnée à
     * {@link #MAX_NAME_LENGTH} sans séparer une paire de surrogats.
     */
    static String sanitizeName(String name) {
        String safe = name == null ? "" : name;
        if (safe.length() > MAX_NAME_LENGTH) {
            int end = MAX_NAME_LENGTH;
            if (Character.isHighSurrogate(safe.charAt(end - 1))) {
                end--;
            }
            safe = safe.substring(0, end);
        }
        return safe;
    }
}
