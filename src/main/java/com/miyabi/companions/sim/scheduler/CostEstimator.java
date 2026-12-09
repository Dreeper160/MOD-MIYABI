package com.miyabi.companions.sim.scheduler;

import java.util.Arrays;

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
 * Un type dont {@value #QUARANTINE_STREAK} mesures <b>consécutives</b> dépassent <b>deux fois</b>
 * son pire cas déclaré est mis en quarantaine : il n'est plus ordonné jusqu'à investigation. La
 * moyenne mobile ne sert qu'à l'admission, jamais à cette décision : elle garderait le souvenir d'un
 * pic pendant plusieurs passages et couperait un travail sain.
 * </p>
 *
 * <p>
 * La fenêtre de chauffe ({@value #WARMUP_SAMPLES} mesures ignorées par l'estimation et par la
 * quarantaine) et la série consécutive existent parce que le premier appel d'un type — chargement
 * de classes, interprétation, allocations de démarrage — dépassait à lui seul le seuil et
 * condamnait le type pour toute la session. Un pic isolé (GC, sauvegarde, changement de dimension)
 * ne suffit pas non plus : seule une dérive durable coupe le travail.
 * </p>
 *
 * <p>
 * Classe pure, sans horloge : elle ne fait aucun appel système et se teste avec des valeurs fixes.
 * </p>
 */
public final class CostEstimator {

    /** Poids de la dernière mesure dans la moyenne mobile. */
    public static final double ALPHA = 0.25D;

    /** Mesures ignorées par l'estimation et la quarantaine : démarrage à froid et interprétation. */
    public static final int WARMUP_SAMPLES = 3;

    /**
     * Mesures consécutives au-dessus du seuil avant de couper un travail.
     *
     * <p>
     * Avec les {@value #WARMUP_SAMPLES} mesures de chauffe, un type pathologique s'exécute au plus
     * huit fois (3 + 5) avant la quarantaine ; ensuite il n'est plus ordonné jusqu'à investigation.
     * </p>
     */
    public static final int QUARANTINE_STREAK = 5;

    /** Largeur d'un seau de l'histogramme des mesures, en microsecondes. */
    public static final long STATS_BUCKET_MICROS = 16L;

    /** Nombre de seaux avant celui du débordement. */
    public static final int STATS_BUCKETS = 128;

    private final long[] estimatesMicros;
    private final int[] samples;
    private final int[] consecutiveOverThreshold;
    private final int[] longestStreak;
    private final int[] histogram;
    private final int[] windowSamples;
    private final boolean[] quarantined;
    private boolean windowOpen;

    public CostEstimator() {
        WorkKind[] kinds = WorkKind.values();
        this.estimatesMicros = new long[kinds.length];
        this.samples = new int[kinds.length];
        this.consecutiveOverThreshold = new int[kinds.length];
        this.longestStreak = new int[kinds.length];
        this.histogram = new int[kinds.length * (STATS_BUCKETS + 1)];
        this.windowSamples = new int[kinds.length];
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
        if (this.quarantined[index]) {
            // Une mesure redevenue normale ne lève pas la quarantaine : elle exige une décision
            // explicite, sinon la pathologie revient au tick suivant sans que personne ne le sache.
            return false;
        }
        int observed = this.samples[index];
        long estimate = this.estimatesMicros[index];
        this.samples[index] = observed + 1;

        if (this.samples[index] > WARMUP_SAMPLES) {
            // La moyenne ne démarre qu'après la chauffe : une mesure froide ne doit pas
            // remplacer l'estimation prudente et bloquer durablement l'admission.
            this.estimatesMicros[index] = (long) Math.ceil((1.0D - ALPHA) * estimate + ALPHA * micros);
            if (this.windowOpen) {
                this.windowSamples[index]++;
                int bucket = (int) Math.min(micros / STATS_BUCKET_MICROS, STATS_BUCKETS);
                this.histogram[index * (STATS_BUCKETS + 1) + bucket]++;
            }
            if (micros > kind.quarantineThresholdMicros()) {
                this.consecutiveOverThreshold[index]++;
                if (this.windowOpen && this.consecutiveOverThreshold[index] > this.longestStreak[index]) {
                    this.longestStreak[index] = this.consecutiveOverThreshold[index];
                }
                if (this.consecutiveOverThreshold[index] >= QUARANTINE_STREAK) {
                    this.quarantined[index] = true;
                    return true;
                }
            } else {
                this.consecutiveOverThreshold[index] = 0;
            }
        }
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
        this.consecutiveOverThreshold[kind.ordinal()] = 0;
        this.estimatesMicros[kind.ordinal()] = Math.max(1L, kind.worstCaseMicros() / 4L);
    }

    /**
     * Ouvre une fenêtre de mesure propre : vide l'histogramme et les séries maximales.
     *
     * <p>
     * Aucune statistique n'est collectée avant cet appel : le chemin chaud ne paie qu'un test de
     * booléen. La fenêtre ne se ferme pas seule ; {@link #reset()} ne la vide pas.
     * </p>
     */
    public void beginWindow() {
        Arrays.fill(this.histogram, 0);
        Arrays.fill(this.longestStreak, 0);
        Arrays.fill(this.windowSamples, 0);
        this.windowOpen = true;
    }

    /** Vrai si une fenêtre de mesure a été ouverte par un reset explicite. */
    public boolean windowOpen() {
        return this.windowOpen;
    }

    /** Nombre de mesures retenues dans la fenêtre pour ce type. */
    public int windowSamples(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        return this.windowSamples[kind.ordinal()];
    }

    /**
     * 95e percentile des mesures de la fenêtre, en microsecondes, arrondi au seau supérieur.
     *
     * @return une valeur strictement positive, ou {@code -1} si la fenêtre est fermée ou vide
     */
    public long p95Micros(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        int index = kind.ordinal();
        int total = this.windowSamples[index];
        if (!this.windowOpen || total == 0) {
            return -1L;
        }
        int target = (int) Math.ceil(total * 0.95D);
        int seen = 0;
        int base = index * (STATS_BUCKETS + 1);
        for (int bucket = 0; bucket <= STATS_BUCKETS; bucket++) {
            seen += this.histogram[base + bucket];
            if (seen >= target) {
                return Math.min((bucket + 1) * STATS_BUCKET_MICROS, STATS_BUCKETS * STATS_BUCKET_MICROS);
            }
        }
        return -1L;
    }

    /** Plus longue série de dépassements consécutifs observée dans la fenêtre. */
    public int longestStreak(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        return this.longestStreak[kind.ordinal()];
    }

    /**
     * Force la quarantaine d'un type, pour le diagnostic en jeu.
     *
     * @return vrai si cette quarantaine est nouvelle ; faux si le type était déjà coupé
     */
    public boolean forceQuarantine(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        int index = kind.ordinal();
        if (this.quarantined[index]) {
            return false;
        }
        this.quarantined[index] = true;
        return true;
    }

    /** Remet toutes les estimations à leur valeur prudente. */
    public void reset() {
        for (WorkKind kind : WorkKind.values()) {
            int index = kind.ordinal();
            this.estimatesMicros[index] = Math.max(1L, kind.worstCaseMicros() / 4L);
            this.samples[index] = 0;
            this.consecutiveOverThreshold[index] = 0;
            this.quarantined[index] = false;
        }
    }
}
