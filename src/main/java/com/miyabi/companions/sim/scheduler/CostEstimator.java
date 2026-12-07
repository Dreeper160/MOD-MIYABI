package com.miyabi.companions.sim.scheduler;

/**
 * Estimation du coût d'un travail par type, et quarantaine des types pathologiques.
 *
 * <p>
 * Chaque mesure alimente une moyenne mobile exponentielle (EWMA) : {@code estimation = (1 - α) ×
 * estimation + α × mesure}. Elle sert à l'admission : on n'entame pas un travail dont le coût
 * estimé ne tient pas dans le budget restant du tick, ce qui borne le dépassement au pire cas d'un
 * seul travail déjà commencé.
 * </p>
 *
 * <p>
 * Un type dont une mesure dépasse <b>deux fois</b> son pire cas déclaré est mis en quarantaine : il
 * n'est plus ordonnancé, un seul avertissement est émis par l'appelant. Une régression de coût ne
 * s'installe donc pas silencieusement.
 * </p>
 *
 * <p>
 * Classe pure, sans horloge : elle ne fait aucun appel système et se teste avec des valeurs fixes.
 * </p>
 */
public final class CostEstimator {

    /** Poids de la dernière mesure dans la moyenne mobile. */
    public static final double ALPHA = 0.25D;

    private final long[] estimatesMicros;
    private final int[] samples;
    private final boolean[] quarantined;

    public CostEstimator() {
        WorkKind[] kinds = WorkKind.values();
        this.estimatesMicros = new long[kinds.length];
        this.samples = new int[kinds.length];
        this.quarantined = new boolean[kinds.length];
        for (WorkKind kind : kinds) {
            // Départ prudent : le quart du pire cas. Trop haut, il refuserait à tort ; trop bas, il
            // laisserait passer un travail qui déborde. Le quart laisse trois mesures pour ajuster.
            this.estimatesMicros[kind.ordinal()] = Math.max(1L, kind.worstCaseMicros() / 4L);
        }
    }

    /**
     * Enregistre une mesure réelle.
     *
     * @return vrai si ce type vient d'être mis en quarantaine par cette mesure
     * @throws IllegalArgumentException si la mesure est négative
     */
    public boolean record(WorkKind kind, long micros) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        if (micros < 0L) {
            throw new IllegalArgumentException("micros must not be negative");
        }
        int index = kind.ordinal();
        if (micros > kind.quarantineThresholdMicros()) {
            boolean first = !this.quarantined[index];
            this.quarantined[index] = true;
            return first;
        }
        if (this.quarantined[index]) {
            // Une mesure redevenue normale ne lève pas la quarantaine : elle exige une décision
            // explicite, sinon la pathologie revient au tick suivant sans que personne ne le sache.
            return false;
        }
        int observed = this.samples[index];
        long estimate = this.estimatesMicros[index];
        if (observed == 0) {
            this.estimatesMicros[index] = micros;
        } else {
            this.estimatesMicros[index] = (long) Math.ceil((1.0D - ALPHA) * estimate + ALPHA * micros);
        }
        this.samples[index] = observed + 1;
        return false;
    }

    /** Coût estimé, en microsecondes. */
    public long estimateMicros(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        return this.estimatesMicros[kind.ordinal()];
    }

    /** Nombre de mesures prises pour ce type. */
    public int samples(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        return this.samples[kind.ordinal()];
    }

    /** Vrai si ce type est mis en quarantaine. */
    public boolean isQuarantined(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        return this.quarantined[kind.ordinal()];
    }

    /** Lève explicitement une quarantaine, après investigation. */
    public void clearQuarantine(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        this.quarantined[kind.ordinal()] = false;
        this.samples[kind.ordinal()] = 0;
        this.estimatesMicros[kind.ordinal()] = Math.max(1L, kind.worstCaseMicros() / 4L);
    }

    /** Remet toutes les estimations à leur valeur prudente. */
    public void reset() {
        for (WorkKind kind : WorkKind.values()) {
            int index = kind.ordinal();
            this.estimatesMicros[index] = Math.max(1L, kind.worstCaseMicros() / 4L);
            this.samples[index] = 0;
            this.quarantined[index] = false;
        }
    }
}
