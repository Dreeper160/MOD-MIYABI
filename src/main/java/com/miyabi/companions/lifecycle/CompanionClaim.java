package com.miyabi.companions.lifecycle;

import java.util.UUID;

/**
 * Revendication d'un profil par une entité vivante.
 *
 * <p>
 * Une revendication est la seule preuve qu'une entité est la projection officielle d'un profil.
 * Elle est volontairement immuable : pour changer d'entité ou de dimension, il faut libérer
 * l'ancienne revendication avant d'en créer une nouvelle.
 * </p>
 */
public final class CompanionClaim {

    private final UUID profileUuid;
    private final int entityId;
    private final int dimension;

    public CompanionClaim(UUID profileUuid, int entityId, int dimension) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        this.profileUuid = profileUuid;
        this.entityId = entityId;
        this.dimension = dimension;
    }

    public UUID getProfileUuid() {
        return this.profileUuid;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public int getDimension() {
        return this.dimension;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CompanionClaim)) {
            return false;
        }
        CompanionClaim claim = (CompanionClaim) other;
        return this.entityId == claim.entityId && this.dimension == claim.dimension
            && this.profileUuid.equals(claim.profileUuid);
    }

    @Override
    public int hashCode() {
        int result = this.profileUuid.hashCode();
        result = 31 * result + this.entityId;
        result = 31 * result + this.dimension;
        return result;
    }

    @Override
    public String toString() {
        return "CompanionClaim{" + this.profileUuid
            + ", entityId="
            + this.entityId
            + ", dimension="
            + this.dimension
            + '}';
    }
}
