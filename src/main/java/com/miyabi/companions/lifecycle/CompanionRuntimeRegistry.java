package com.miyabi.companions.lifecycle;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Registre des entités officiellement liées à un profil.
 *
 * <p>
 * Il ne conserve aucune référence vers une entité Minecraft : seulement son identifiant numérique
 * et sa dimension. Il est destiné au thread serveur et n'utilise donc aucun verrou.
 * </p>
 *
 * <p>
 * La revendication est unique par profil. Si deux entités se disputent un profil dans la même
 * dimension, le plus petit {@code entityId} gagne. Une revendication déplacée n'est pas
 * automatiquement détruite par ce registre : le balayage de sûreté du cycle de vie devra constater
 * l'absence de revendication et retirer l'ancienne entité.
 * </p>
 */
public final class CompanionRuntimeRegistry {

    private final Map<UUID, CompanionClaim> claims = new LinkedHashMap<>();

    /**
     * Tente de revendiquer un profil.
     *
     * @return {@link ClaimResult#ACCEPTED} pour la première revendication ou pour la même entité,
     *         {@link ClaimResult#DUPLICATE} si une autre entité garde la revendication
     */
    public ClaimResult claim(UUID profileUuid, int entityId, int dimension) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }

        CompanionClaim existing = this.claims.get(profileUuid);
        if (existing == null) {
            this.claims.put(profileUuid, new CompanionClaim(profileUuid, entityId, dimension));
            return ClaimResult.ACCEPTED;
        }

        if (existing.getEntityId() == entityId && existing.getDimension() == dimension) {
            return ClaimResult.ACCEPTED;
        }

        // Le départage ne s'applique qu'à l'intérieur d'une même dimension. Un changement de
        // dimension doit d'abord libérer explicitement l'ancienne revendication.
        if (existing.getDimension() == dimension && entityId < existing.getEntityId()) {
            this.claims.put(profileUuid, new CompanionClaim(profileUuid, entityId, dimension));
            return ClaimResult.ACCEPTED;
        }

        return ClaimResult.DUPLICATE;
    }

    /** Libère la revendication uniquement si l'entité et la dimension correspondent. */
    public boolean release(UUID profileUuid, int entityId, int dimension) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        CompanionClaim existing = this.claims.get(profileUuid);
        if (existing != null && existing.getEntityId() == entityId && existing.getDimension() == dimension) {
            this.claims.remove(profileUuid);
            return true;
        }
        return false;
    }

    public CompanionClaim get(UUID profileUuid) {
        return profileUuid == null ? null : this.claims.get(profileUuid);
    }

    public boolean isClaimedBy(UUID profileUuid, int entityId, int dimension) {
        CompanionClaim claim = get(profileUuid);
        return claim != null && claim.getEntityId() == entityId && claim.getDimension() == dimension;
    }

    /** Retrouve la revendication d'une entité, ou {@code null}. */
    public CompanionClaim findByEntity(int entityId, int dimension) {
        for (CompanionClaim claim : this.claims.values()) {
            if (claim.getEntityId() == entityId && claim.getDimension() == dimension) {
                return claim;
            }
        }
        return null;
    }

    public Collection<CompanionClaim> all() {
        return Collections.unmodifiableCollection(this.claims.values());
    }

    public int size() {
        return this.claims.size();
    }

    public boolean isEmpty() {
        return this.claims.isEmpty();
    }

    public void clear() {
        this.claims.clear();
    }
}
