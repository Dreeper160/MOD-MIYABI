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
    private final long orderSequence;

    /** Intention sans numéro d'ordre (autonomie, réflexe, tests). */
    public ActiveIntent(IntentKind kind, long sinceTick, double score) {
        this(kind, sinceTick, score, 0L);
    }

    /**
     * @param orderSequence numéro attribué par l'arbitre à chaque ordre accepté, même identique au
     *                      précédent ; il permet à l'exécuteur de distinguer « le même ordre qui
     *                      continue » d'« un ordre réémis »
     */
    public ActiveIntent(IntentKind kind, long sinceTick, double score, long orderSequence) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        this.kind = kind;
        this.sinceTick = sinceTick;
        this.score = score;
        this.orderSequence = orderSequence;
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

    /** Numéro du dernier ordre accepté, ou 0 pour une intention non ordonnée. */
    public long getOrderSequence() {
        return this.orderSequence;
    }

    /** Durée de l'intention, en ticks, à l'instant donné. */
    public long durationTicks(long nowTick) {
        return Math.max(0L, nowTick - this.sinceTick);
    }
}
