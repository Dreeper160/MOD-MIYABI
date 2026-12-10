package com.miyabi.companions.entity.ai;

import java.util.Arrays;

/**
 * Compteurs des calculs de chemin réellement demandés par les tâches d'IA.
 *
 * <p>
 * Le service de pathfinding de {@code PERFORMANCE.md} §3.4 — un calcul par tick, deux en réflexe,
 * quota de 0,15 ms, étalement, cache — n'existe pas encore : les tâches appellent directement
 * {@code PathNavigate}. Ces compteurs mesurent donc les appels réels, sans rien plafonner. La ligne
 * affiche le quota prévu et zéro refus : sans service, aucun refus ne peut exister.
 * </p>
 *
 * <p>
 * Aucun coût quand la fenêtre est fermée : {@link #beginNanos()} et {@link #end(long)} ne lisent pas
 * l'horloge et n'allouent rien, elles testent un booléen. La fenêtre s'ouvre par
 * {@code /miyabi debug perf reset}, comme celle de l'ordonnanceur.
 * </p>
 *
 * <p>
 * Un calcul de chemin coûte typiquement des centaines de microsecondes : les seaux font 64 µs et
 * couvrent 0 à 8 192 µs. Au-delà, le seau de débordement s'affiche {@code ≥ 8 192 µs}.
 * </p>
 */
public final class PathfindingStats {

    /** Instance du jeu, alimentée par les tâches d'IA et lue par {@code /miyabi debug perf}. */
    public static final PathfindingStats INSTANCE = new PathfindingStats();

    /** Quota prévu par {@code PERFORMANCE.md} §3.4, en microsecondes par tick. */
    public static final long QUOTA_MICROS = 150L;

    /** Largeur d'un seau de l'histogramme, en microsecondes. */
    static final long BUCKET_MICROS = 64L;

    /** Nombre de seaux avant celui du débordement. */
    static final int BUCKETS = 128;

    /** Plafond affiché, en microsecondes. */
    static final long MAX_MICROS = BUCKETS * BUCKET_MICROS;

    /** Histogramme des durées : un seau de plus pour le débordement. */
    private final long[] histogram = new long[BUCKETS + 1];

    private boolean windowOpen;
    private long calculations;
    private long worstMicros;

    /** Constructeur de test ; le jeu utilise {@link #INSTANCE}. */
    PathfindingStats() {
        // Aucun état à initialiser en dehors des valeurs par défaut.
    }

    /** Vrai si une fenêtre de mesure est ouverte. */
    public boolean windowOpen() {
        return this.windowOpen;
    }

    /** Horodatage de début d'un calcul, en nanosecondes ; 0 si la fenêtre est fermée. */
    public long beginNanos() {
        return this.windowOpen ? System.nanoTime() : 0L;
    }

    /** Enregistre la durée d'un calcul commencé par {@link #beginNanos()}. */
    public void end(long startNanos) {
        if (!this.windowOpen) {
            return;
        }
        this.recordMicros(Math.max(0L, (System.nanoTime() - startNanos) / 1000L));
    }

    /** Enregistre une durée déjà mesurée, en microsecondes. */
    public void recordMicros(long micros) {
        if (micros < 0L) {
            throw new IllegalArgumentException("micros must not be negative");
        }
        if (!this.windowOpen) {
            return;
        }
        this.calculations++;
        this.worstMicros = Math.max(this.worstMicros, micros);
        int bucket = (int) Math.min(micros / BUCKET_MICROS, BUCKETS);
        this.histogram[bucket]++;
    }

    /** 95e percentile, arrondi au seau supérieur ; {@code -1} si aucune mesure. */
    public long p95Micros() {
        if (!this.windowOpen || this.calculations == 0L) {
            return -1L;
        }
        long target = (long) Math.ceil(this.calculations * 0.95D);
        long seen = 0L;
        for (int bucket = 0; bucket <= BUCKETS; bucket++) {
            seen += this.histogram[bucket];
            if (seen >= target) {
                return Math.min((bucket + 1) * BUCKET_MICROS, MAX_MICROS);
            }
        }
        return -1L;
    }

    /** Nombre de calculs mesurés depuis le reset. */
    public long calculations() {
        return this.calculations;
    }

    /** Calcul le plus long observé, en microsecondes. */
    public long worstMicros() {
        return this.worstMicros;
    }

    /** Vide les compteurs et ouvre la fenêtre. */
    public void reset() {
        Arrays.fill(this.histogram, 0L);
        this.calculations = 0L;
        this.worstMicros = 0L;
        this.windowOpen = true;
    }

    /** Ligne stable pour {@code /miyabi debug perf}. */
    public String[] lines() {
        if (!this.windowOpen) {
            return new String[] { "  pathfinding        : n/d (reset requis)" };
        }
        if (this.calculations == 0L) {
            return new String[] { "  pathfinding        : n/d (aucun calcul depuis le reset)" };
        }
        long p95 = this.p95Micros();
        return new String[] {
            "  pathfinding        : calculs " + this.calculations
                + " | p95 "
                + (p95 >= MAX_MICROS ? "≥" : "")
                + p95
                + " µs | pic "
                + this.worstMicros
                + " µs | quota "
                + QUOTA_MICROS
                + " µs (prévu, non appliqué) | refusés 0 (aucun service)" };
    }
}
