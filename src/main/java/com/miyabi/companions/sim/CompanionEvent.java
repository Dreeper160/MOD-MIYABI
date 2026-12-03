package com.miyabi.companions.sim;

import java.util.Objects;
import java.util.UUID;

import com.miyabi.companions.data.CompanionEventType;

/**
 * Événement de domaine concernant un compagnon.
 *
 * <p>
 * L'objet est immuable et ne contient aucun type Minecraft : il peut traverser le bus, les tests
 * headless et, plus tard, la couche de persistance sans dépendre du monde.
 * </p>
 */
public final class CompanionEvent {

    /** Intensité minimale d'un événement. */
    public static final int MIN_INTENSITY = 0;

    /** Intensité maximale d'un événement. */
    public static final int MAX_INTENSITY = 100;

    private final UUID profileUuid;
    private final CompanionEventType type;
    private final int intensity;

    /**
     * Crée un événement borné.
     *
     * @throws IllegalArgumentException si l'identité, le type ou l'intensité sont invalides
     */
    public CompanionEvent(UUID profileUuid, CompanionEventType type, int intensity) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        if (intensity < MIN_INTENSITY || intensity > MAX_INTENSITY) {
            throw new IllegalArgumentException("intensity out of range: " + intensity);
        }
        this.profileUuid = profileUuid;
        this.type = type;
        this.intensity = intensity;
    }

    /** Crée un événement d'intensité maximale. */
    public static CompanionEvent of(UUID profileUuid, CompanionEventType type) {
        return new CompanionEvent(profileUuid, type, MAX_INTENSITY);
    }

    public UUID getProfileUuid() {
        return this.profileUuid;
    }

    public CompanionEventType getType() {
        return this.type;
    }

    public int getIntensity() {
        return this.intensity;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CompanionEvent)) {
            return false;
        }
        CompanionEvent event = (CompanionEvent) other;
        return this.intensity == event.intensity && this.profileUuid.equals(event.profileUuid)
            && this.type == event.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.profileUuid, this.type, this.intensity);
    }

    @Override
    public String toString() {
        return "CompanionEvent{" + this.profileUuid + ", " + this.type + ", " + this.intensity + '}';
    }
}
