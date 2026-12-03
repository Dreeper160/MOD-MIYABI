package com.miyabi.companions.sim.intent;

/**
 * Intention actuellement installée pour un compagnon.
 *
 * <p>
 * Valeur immuable : changer d'intention remplace l'objet au lieu de le modifier, ce qui évite qu'un
 * lecteur voie un état à moitié mis à jour et rend l'historique trivial à comparer.
 * </p>
 */
public final class ActiveIntent {

    private final IntentKind kind;
    private final long sinceTick;
    private final double score;

    public ActiveIntent(IntentKind kind, long sinceTick, double score) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        this.kind = kind;
        this.sinceTick = sinceTick;
        this.score = score;
    }

    public IntentKind getKind() {
        return this.kind;
    }

    public long getSinceTick() {
        return this.sinceTick;
    }

    public double getScore() {
        return this.score;
    }

    /** Durée de l'intention, en ticks, à l'instant donné. */
    public long durationTicks(long nowTick) {
        return Math.max(0L, nowTick - this.sinceTick);
    }
}
