package com.miyabi.companions.lifecycle;

import java.util.UUID;

import com.miyabi.companions.data.CompanionProfile;
import com.miyabi.companions.data.DespawnReason;

/**
 * Construit le profil d'une entité de la Phase 1 qui n'en avait pas.
 *
 * <p>
 * La fabrique est pure : elle ne lit ni le monde ni l'entité, et reçoit tous les faits déjà
 * observés. La migration n'invente aucune identité : l'UUID de profil et le propriétaire viennent
 * du NBT de l'entité. Le foyer et la dernière position sont la position courante, faute d'historique.
 * </p>
 */
public final class LegacyProfileFactory {

    private LegacyProfileFactory() {
        // Classe utilitaire.
    }

    /**
     * Crée un profil marqué {@link CompanionProfile#FLAG_LEGACY_ADOPTED}.
     *
     * @param profileUuid UUID persisté de l'entité, ni nul ni nul (0,0)
     * @param ownerUuid   propriétaire obligatoire (invariant I9), jamais {@code null}
     * @param name        nom affiché, éventuellement vide
     * @param variant     variante visuelle
     * @param dimension   dimension courante
     * @param x           position X du foyer et de la dernière position
     * @param y           position Y du foyer et de la dernière position
     * @param z           position Z du foyer et de la dernière position
     * @param yaw         orientation conservée
     * @throws IllegalArgumentException si l'UUID est nul, si la valeur (0,0) est utilisée ou si le
     *                                  propriétaire est absent
     */
    public static CompanionProfile create(UUID profileUuid, UUID ownerUuid, String name, byte variant, int dimension,
        int x, int y, int z, float yaw) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        if (profileUuid.getMostSignificantBits() == 0L && profileUuid.getLeastSignificantBits() == 0L) {
            throw new IllegalArgumentException("profileUuid must not be nil");
        }
        if (ownerUuid == null) {
            throw new IllegalArgumentException("ownerUuid must not be null");
        }

        CompanionProfile profile = new CompanionProfile(profileUuid);
        profile.setOwnerUuid(ownerUuid);
        profile.setName(name);
        profile.setVariant(variant);
        profile.setHome(dimension, x, y, z);
        profile.setLastKnown(dimension, x, y, z, yaw);
        profile.setDespawnReason(DespawnReason.NONE);
        profile.setFlag(CompanionProfile.FLAG_LEGACY_ADOPTED);
        return profile;
    }
}
