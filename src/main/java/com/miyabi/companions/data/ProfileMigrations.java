package com.miyabi.companions.data;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * Mécanisme de migration des données persistantes versionnées.
 *
 * <p>
 * Le schéma 2 ajoute les besoins, la personnalité, l'humeur et les horodatages de simulation. La
 * migration {@code 1 -> 2} est branchée sur {@link CompanionProfileNbt#readData(NBTTagCompound)} et
 * s'applique à chaque profil avant la lecture stricte. Elle ne remplace jamais un champ déjà
 * présent, ce qui la rend idempotente en cas de relecture.
 * </p>
 */
public final class ProfileMigrations {

    /** Une étape de migration, appliquée à la racine NBT complète. */
    public interface Step {

        void apply(NBTTagCompound root);
    }

    /**
     * Migration réelle {@code 1 -> 2} : ajoute les champs du schéma 2 uniquement lorsqu'ils
     * manquent.
     */
    private static final Step V1_TO_V2 = new Step() {

        @Override
        public void apply(NBTTagCompound root) {
            NBTTagList list = root.getTagList(CompanionProfileNbt.KEY_PROFILES, CompanionProfileNbt.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound profile = list.getCompoundTagAt(i);
                if (!profile.hasKey(CompanionProfileNbt.KEY_NEEDS, CompanionProfileNbt.TAG_INT_ARRAY)) {
                    profile.setIntArray(CompanionProfileNbt.KEY_NEEDS, CompanionProfile.defaultNeeds());
                }
                if (!profile.hasKey(CompanionProfileNbt.KEY_PERSONALITY, CompanionProfileNbt.TAG_BYTE_ARRAY)) {
                    UUID uuid = CompanionProfileNbt.readUuidOrNull(profile);
                    if (uuid == null) {
                        throw new IllegalArgumentException("cannot migrate profile without uuid at index " + i);
                    }
                    profile.setByteArray(
                        CompanionProfileNbt.KEY_PERSONALITY,
                        Personality.defaultFor(uuid)
                            .toBytes());
                }
                if (!profile.hasKey(CompanionProfileNbt.KEY_MOOD, CompanionProfileNbt.TAG_BYTE_ARRAY)) {
                    profile.setByteArray(
                        CompanionProfileNbt.KEY_MOOD,
                        CompanionProfileNbt.toBytes(CompanionProfile.defaultMood()));
                }
                if (!profile.hasKey(CompanionProfileNbt.KEY_LAST_NEEDS_TICK, CompanionProfileNbt.TAG_LONG)) {
                    profile.setLong(CompanionProfileNbt.KEY_LAST_NEEDS_TICK, 0L);
                }
                if (!profile.hasKey(CompanionProfileNbt.KEY_LAST_MOOD_TICK, CompanionProfileNbt.TAG_LONG)) {
                    profile.setLong(CompanionProfileNbt.KEY_LAST_MOOD_TICK, 0L);
                }
            }
        }
    };

    private ProfileMigrations() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Applique les étapes réelles pour passer d'une version lue à la version courante.
     *
     * @param root        racine NBT, modifiée sur place
     * @param fromVersion version lue dans le fichier
     * @throws IllegalArgumentException si la version n'a pas de migration connue
     */
    public static void migrateToCurrent(NBTTagCompound root, int fromVersion) {
        migrate(root, fromVersion, CompanionProfile.CURRENT_SCHEMA_VERSION, stepsFor(fromVersion));
    }

    /**
     * Applique les étapes nécessaires pour passer de {@code fromVersion} à {@code toVersion}.
     *
     * @param root        racine NBT, modifiée sur place
     * @param fromVersion version lue dans le fichier
     * @param toVersion   version cible
     * @param steps       étapes ordonnées, une par version intermédiaire
     * @throws IllegalArgumentException si les versions sont incohérentes
     * @throws IllegalStateException    si une étape manque
     */
    public static void migrate(NBTTagCompound root, int fromVersion, int toVersion, List<Step> steps) {
        if (root == null) {
            throw new IllegalArgumentException("root must not be null");
        }
        if (fromVersion < 0 || toVersion < fromVersion) {
            throw new IllegalArgumentException("invalid migration range: " + fromVersion + " -> " + toVersion);
        }
        if (toVersion > Byte.MAX_VALUE) {
            throw new IllegalArgumentException("schema version does not fit in a byte: " + toVersion);
        }

        List<Step> effectiveSteps = steps == null ? Collections.<Step>emptyList() : steps;
        int stepIndex = 0;
        for (int version = fromVersion; version < toVersion; version++) {
            if (stepIndex >= effectiveSteps.size()) {
                throw new IllegalStateException("missing migration step for version " + version);
            }
            Step step = effectiveSteps.get(stepIndex++);
            if (step == null) {
                throw new IllegalStateException("null migration step for version " + version);
            }
            step.apply(root);
        }

        root.setByte(CompanionProfileNbt.KEY_SCHEMA_VERSION, (byte) toVersion);
    }

    private static List<Step> stepsFor(int fromVersion) {
        if (fromVersion == CompanionProfile.CURRENT_SCHEMA_VERSION) {
            return Collections.emptyList();
        }
        if (fromVersion == 1) {
            return Collections.singletonList(V1_TO_V2);
        }
        throw new IllegalArgumentException("unsupported schema version: " + fromVersion);
    }
}
