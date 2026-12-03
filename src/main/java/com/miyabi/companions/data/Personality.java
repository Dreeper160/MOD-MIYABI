package com.miyabi.companions.data;

import java.util.Arrays;
import java.util.UUID;

/**
 * Personnalité immuable d'un compagnon : neuf traits bornés.
 *
 * <p>
 * La personnalité d'un profil neuf est dérivée de son UUID par une fonction déterministe, sans
 * {@code Random} global. Deux lectures du même UUID produisent donc exactement les mêmes valeurs,
 * même après un rechargement ou une migration.
 * </p>
 */
public final class Personality {

    /** Valeur minimale attribuée par {@link #defaultFor(UUID)}. */
    public static final int DEFAULT_MIN = 30;

    /** Valeur maximale attribuée par {@link #defaultFor(UUID)}. */
    public static final int DEFAULT_MAX = 70;

    private static final int DEFAULT_SPAN = DEFAULT_MAX - DEFAULT_MIN + 1;
    private static final long TRAIT_SALT = 0x9E3779B97F4A7C15L;

    private final int[] values;

    private Personality(int[] values) {
        this.values = values;
    }

    /**
     * Construit une personnalité à partir de neuf valeurs.
     *
     * @throws IllegalArgumentException si le tableau est nul, de mauvaise longueur ou hors bornes
     */
    public static Personality of(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        if (values.length != PersonalityTrait.values().length) {
            throw new IllegalArgumentException(
                "personality must have " + PersonalityTrait.values().length + " traits, got " + values.length);
        }
        int[] copy = values.clone();
        for (int i = 0; i < copy.length; i++) {
            if (copy[i] < PersonalityTrait.MIN_VALUE || copy[i] > PersonalityTrait.MAX_VALUE) {
                throw new IllegalArgumentException(
                    "trait " + PersonalityTrait.values()[i] + " out of range: " + copy[i]);
            }
        }
        return new Personality(copy);
    }

    /**
     * Décode le tableau persisté {@code personality}.
     *
     * @throws IllegalArgumentException si le tableau est nul, de mauvaise longueur ou hors bornes
     */
    public static Personality fromBytes(byte[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        if (values.length != PersonalityTrait.values().length) {
            throw new IllegalArgumentException(
                "personality must have " + PersonalityTrait.values().length + " traits, got " + values.length);
        }
        int[] converted = new int[values.length];
        for (int i = 0; i < values.length; i++) {
            int value = values[i];
            if (value < PersonalityTrait.MIN_VALUE || value > PersonalityTrait.MAX_VALUE) {
                throw new IllegalArgumentException("trait " + PersonalityTrait.values()[i] + " out of range: " + value);
            }
            converted[i] = value;
        }
        return new Personality(converted);
    }

    /**
     * Génère la personnalité par défaut d'un UUID.
     *
     * <p>
     * La fonction est stable : elle ne dépend que des deux moitiés de l'UUID. Les valeurs produites
     * restent dans l'intervalle {@link #DEFAULT_MIN}–{@link #DEFAULT_MAX}.
     * </p>
     *
     * @throws IllegalArgumentException si {@code uuid} est nul
     */
    public static Personality defaultFor(UUID uuid) {
        if (uuid == null) {
            throw new IllegalArgumentException("uuid must not be null");
        }
        long seed = mix(uuid.getMostSignificantBits() ^ mix(uuid.getLeastSignificantBits()));
        int[] values = new int[PersonalityTrait.values().length];
        for (int i = 0; i < values.length; i++) {
            long hash = mix(seed + TRAIT_SALT * (i + 1));
            values[i] = DEFAULT_MIN + (int) Math.floorMod(hash, (long) DEFAULT_SPAN);
        }
        return new Personality(values);
    }

    /** Valeur d'un trait. */
    public int get(PersonalityTrait trait) {
        if (trait == null) {
            throw new IllegalArgumentException("trait must not be null");
        }
        return this.values[trait.ordinal()];
    }

    /** Vérifie que les neuf valeurs sont présentes et bornées. */
    public boolean isValid() {
        if (this.values.length != PersonalityTrait.values().length) {
            return false;
        }
        for (int value : this.values) {
            if (value < PersonalityTrait.MIN_VALUE || value > PersonalityTrait.MAX_VALUE) {
                return false;
            }
        }
        return true;
    }

    /** Copie du tableau persisté {@code personality}. */
    public byte[] toBytes() {
        byte[] result = new byte[this.values.length];
        for (int i = 0; i < this.values.length; i++) {
            result[i] = (byte) this.values[i];
        }
        return result;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Personality)) {
            return false;
        }
        return Arrays.equals(this.values, ((Personality) other).values);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.values);
    }

    @Override
    public String toString() {
        return "Personality" + Arrays.toString(this.values);
    }

    /** Mélange déterministe de type SplitMix64, sans état global. */
    private static long mix(long value) {
        long mixed = value + 0x9E3779B97F4A7C15L;
        mixed = (mixed ^ (mixed >>> 30)) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D049BB133111EBL;
        return mixed ^ (mixed >>> 31);
    }
}
