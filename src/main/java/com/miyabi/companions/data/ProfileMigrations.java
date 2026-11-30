package com.miyabi.companions.data;

import java.util.Collections;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/**
 * Mécanisme de migration des données persistantes versionnées.
 *
 * <p>
 * La Phase 2 n'a qu'une seule version de production ({@code 1}). Le mécanisme est toutefois testé
 * avec une migration synthétique {@code 1 -> 2} afin de vérifier qu'un futur changement de schéma
 * pourra être appliqué sans perdre les profils existants.
 * </p>
 */
public final class ProfileMigrations {

    /** Une étape de migration, appliquée à la racine NBT complète. */
    public interface Step {

        void apply(NBTTagCompound root);
    }

    private ProfileMigrations() {
        // Classe utilitaire : pas d'instance.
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
}
