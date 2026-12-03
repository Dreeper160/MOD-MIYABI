package com.miyabi.companions.data;

import java.util.Objects;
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
 * Le schéma 2 ajoute les besoins, la personnalité, l'humeur et les deux horodatages de simulation.
 * Les setters sont bornés : une valeur hors plage est ramenée dans sa plage au lieu de faire échouer
 * la simulation. La lecture stricte du fichier de monde, elle, refuse une valeur hors bornes.
 * </p>
 */
public class CompanionProfile {

    /** Version du schéma produite par cette phase. */
    public static final byte CURRENT_SCHEMA_VERSION = 2;

    /** Longueur maximale du nom affiché. */
    public static final int MAX_NAME_LENGTH = 64;

    /** Le profil a été créé depuis une entité de la Phase 1. */
    public static final int FLAG_LEGACY_ADOPTED = 1;

    /** Le propriétaire est hors ligne et le retour au foyer attend la Phase 4. */
    public static final int FLAG_RETURN_HOME_PENDING = 1 << 1;

    private static final int[] DEFAULT_NEEDS = { 800, 800, 700, 600, 800 };
    private static final int[] DEFAULT_MOOD = { 0, 40, 0, 0, 40, 0, 0, 0, 50, 0 };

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

    private final int[] needs;
    private Personality personality;
    private final int[] mood;
    private long lastNeedsTick;
    private long lastMoodTick;

    /** Vrai lorsqu'une valeur persistante a changé depuis le dernier ajout ou flush. */
    private boolean dirty;

    /**
     * Crée un profil vide avec son identité définitive et les valeurs par défaut du schéma 2.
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
        this.needs = defaultNeeds();
        this.personality = Personality.defaultFor(uuid);
        this.mood = defaultMood();
    }

    /** Besoins initiaux d'un compagnon fraîchement créé. */
    public static int[] defaultNeeds() {
        return DEFAULT_NEEDS.clone();
    }

    /** Humeur initiale : neutre, légèrement calme et éveillée. */
    public static int[] defaultMood() {
        return DEFAULT_MOOD.clone();
    }

    public UUID getUuid() {
        return this.uuid;
    }

    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        if (!Objects.equals(this.ownerUuid, ownerUuid)) {
            this.ownerUuid = ownerUuid;
            markDirty();
        }
    }

    public String getName() {
        return this.name;
    }

    /**
     * Définit le nom affiché en appliquant la limite de 64 caractères sans couper une paire de
     * surrogats UTF-16.
     */
    public void setName(String name) {
        String sanitized = sanitizeName(name);
        if (!this.name.equals(sanitized)) {
            this.name = sanitized;
            markDirty();
        }
    }

    public byte getVariant() {
        return this.variant;
    }

    public void setVariant(byte variant) {
        if (this.variant != variant) {
            this.variant = variant;
            markDirty();
        }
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
        if (this.homeDimension != dimension || this.homeX != x || this.homeY != y || this.homeZ != z) {
            this.homeDimension = dimension;
            this.homeX = x;
            this.homeY = y;
            this.homeZ = z;
            markDirty();
        }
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
        if (this.lastKnownDimension != dimension || this.lastKnownX != x
            || this.lastKnownY != y
            || this.lastKnownZ != z
            || Float.compare(this.lastKnownYaw, yaw) != 0) {
            this.lastKnownDimension = dimension;
            this.lastKnownX = x;
            this.lastKnownY = y;
            this.lastKnownZ = z;
            this.lastKnownYaw = yaw;
            markDirty();
        }
    }

    public DespawnReason getDespawnReason() {
        return this.despawnReason;
    }

    public void setDespawnReason(DespawnReason despawnReason) {
        DespawnReason normalized = despawnReason == null ? DespawnReason.NONE : despawnReason;
        if (this.despawnReason != normalized) {
            this.despawnReason = normalized;
            markDirty();
        }
    }

    public int getFlags() {
        return this.flags;
    }

    public void setFlags(int flags) {
        if (this.flags != flags) {
            this.flags = flags;
            markDirty();
        }
    }

    public boolean hasFlag(int flag) {
        return (this.flags & flag) != 0;
    }

    public void setFlag(int flag) {
        if ((this.flags & flag) == 0) {
            this.flags |= flag;
            markDirty();
        }
    }

    public void clearFlag(int flag) {
        if ((this.flags & flag) != 0) {
            this.flags &= ~flag;
            markDirty();
        }
    }

    public byte getSchemaVersion() {
        return this.schemaVersion;
    }

    /** Valeur bornée d'un besoin. */
    public int getNeed(NeedType type) {
        return this.needs[indexOf(type)];
    }

    /** Fixe un besoin en le ramenant dans l'intervalle 0–1000. */
    public void setNeed(NeedType type, int value) {
        int index = indexOf(type);
        int clamped = clamp(value, NeedType.MIN_VALUE, NeedType.MAX_VALUE);
        if (this.needs[index] != clamped) {
            this.needs[index] = clamped;
            markDirty();
        }
    }

    public Personality getPersonality() {
        return this.personality;
    }

    /** Remplace la personnalité ; {@code null} rétablit celle dérivée de l'UUID. */
    public void setPersonality(Personality personality) {
        Personality next = personality == null ? Personality.defaultFor(this.uuid) : personality;
        if (!next.equals(this.personality)) {
            this.personality = next;
            markDirty();
        }
    }

    /** Valence de l'humeur, entre −100 et +100. */
    public int getValence() {
        return this.mood[EmotionType.VALENCE_INDEX];
    }

    public void setValence(int value) {
        setMoodComponent(EmotionType.VALENCE_INDEX, value, EmotionType.MIN_VALENCE, EmotionType.MAX_VALENCE);
    }

    /** Arousal de l'humeur, entre 0 et 100. */
    public int getArousal() {
        return this.mood[EmotionType.AROUSAL_INDEX];
    }

    public void setArousal(int value) {
        setMoodComponent(EmotionType.AROUSAL_INDEX, value, EmotionType.MIN_AROUSAL, EmotionType.MAX_AROUSAL);
    }

    /** Intensité d'une émotion, entre 0 et 100. */
    public int getEmotion(EmotionType type) {
        return this.mood[emotionIndexOf(type)];
    }

    /** Fixe une intensité en la ramenant dans l'intervalle 0–100. */
    public void setEmotion(EmotionType type, int intensity) {
        setMoodComponent(emotionIndexOf(type), intensity, EmotionType.MIN_INTENSITY, EmotionType.MAX_INTENSITY);
    }

    /** Dernier tick d'intégration des besoins ; {@code 0} signifie « jamais initialisé ». */
    public long getLastNeedsTick() {
        return this.lastNeedsTick;
    }

    /**
     * Fixe l'horodatage des besoins.
     *
     * @throws IllegalArgumentException si {@code tick} est négatif
     */
    public void setLastNeedsTick(long tick) {
        if (tick < 0L) {
            throw new IllegalArgumentException("lastNeedsTick must not be negative: " + tick);
        }
        if (this.lastNeedsTick != tick) {
            this.lastNeedsTick = tick;
            markDirty();
        }
    }

    /** Dernier tick d'intégration des émotions ; {@code 0} signifie « jamais initialisé ». */
    public long getLastMoodTick() {
        return this.lastMoodTick;
    }

    /**
     * Fixe l'horodatage des émotions.
     *
     * @throws IllegalArgumentException si {@code tick} est négatif
     */
    public void setLastMoodTick(long tick) {
        if (tick < 0L) {
            throw new IllegalArgumentException("lastMoodTick must not be negative: " + tick);
        }
        if (this.lastMoodTick != tick) {
            this.lastMoodTick = tick;
            markDirty();
        }
    }

    /** Vrai lorsqu'une valeur persistante a changé depuis le dernier flush. */
    public boolean isDirty() {
        return this.dirty;
    }

    /** Acquitte les modifications après un ajout, une réindexation ou une sauvegarde. */
    public void markClean() {
        this.dirty = false;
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

    private void setMoodComponent(int index, int value, int min, int max) {
        int clamped = clamp(value, min, max);
        if (this.mood[index] != clamped) {
            this.mood[index] = clamped;
            markDirty();
        }
    }

    private static int indexOf(NeedType type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        return type.ordinal();
    }

    private static int emotionIndexOf(EmotionType type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        return type.getMoodIndex();
    }

    private static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        return value > max ? max : value;
    }

    private void markDirty() {
        this.dirty = true;
    }
}
