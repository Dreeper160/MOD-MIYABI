package com.miyabi.companions.sim.scheduler;

/**
 * Photographie immuable des compteurs de l'ordonnanceur.
 *
 * <p>
 * Elle est produite par {@link CompanionScheduler#snapshot()} et consommée par
 * {@code /miyabi debug perf}. Aucune méthode ne modifie l'ordonnanceur : une mesure ne doit pas
 * changer ce qu'elle mesure.
 * </p>
 */
public final class PerfSnapshot {

    private final long ticks;
    private final long runs;
    private final long totalMicros;
    private final long deferred;
    private final long forced;
    private final long quarantinedSkips;
    private final long overruns;
    private final long maxOvershootMicros;
    private final long debtMicros;
    private final long maxWorkMicros;
    private final long maxTickMicros;
    private final long lastTickMicros;
    private final int lastTickItems;
    private final int entries;
    private final int lodFull;
    private final int lodNear;
    private final int lodDormant;
    private final String quarantined;
    private final String[] workStats;

    PerfSnapshot(long ticks, long runs, long totalMicros, long deferred, long forced, long quarantinedSkips,
        long overruns, long maxOvershootMicros, long debtMicros, long maxWorkMicros, long maxTickMicros,
        long lastTickMicros, int lastTickItems, int entries, int lodFull, int lodNear, int lodDormant,
        String quarantined, String[] workStats) {
        this.ticks = ticks;
        this.runs = runs;
        this.totalMicros = totalMicros;
        this.deferred = deferred;
        this.forced = forced;
        this.quarantinedSkips = quarantinedSkips;
        this.overruns = overruns;
        this.maxOvershootMicros = maxOvershootMicros;
        this.debtMicros = debtMicros;
        this.maxWorkMicros = maxWorkMicros;
        this.maxTickMicros = maxTickMicros;
        this.lastTickMicros = lastTickMicros;
        this.lastTickItems = lastTickItems;
        this.entries = entries;
        this.lodFull = lodFull;
        this.lodNear = lodNear;
        this.lodDormant = lodDormant;
        this.quarantined = quarantined;
        this.workStats = workStats == null ? new String[0] : workStats;
    }

    /** Photographie vide, utilisée quand l'ordonnanceur n'est pas encore actif. */
    public static PerfSnapshot empty() {
        return new PerfSnapshot(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0, 0, 0, 0, 0, "", new String[0]);
    }

    /** Ticks ordonnancés depuis la remise à zéro. */
    public long ticks() {
        return this.ticks;
    }

    /** Travaux exécutés depuis la remise à zéro. */
    public long runs() {
        return this.runs;
    }

    /** Travaux refusés faute de budget (ils seront retentés). */
    public long deferred() {
        return this.deferred;
    }

    /** Travaux exécutés de force après famine. */
    public long forced() {
        return this.forced;
    }

    /** Travaux sautés parce que leur type est en quarantaine. */
    public long quarantinedSkips() {
        return this.quarantinedSkips;
    }

    /** Ticks ayant dépassé le budget nominal. */
    public long overruns() {
        return this.overruns;
    }

    /** Plus gros dépassement observé, en microsecondes. */
    public long maxOvershootMicros() {
        return this.maxOvershootMicros;
    }

    /** Dette reportée au tick suivant, en microsecondes. */
    public long debtMicros() {
        return this.debtMicros;
    }

    /** Travail isolé le plus coûteux observé, en microsecondes. */
    public long maxWorkMicros() {
        return this.maxWorkMicros;
    }

    /** Tick le plus coûteux observé, en microsecondes. */
    public long maxTickMicros() {
        return this.maxTickMicros;
    }

    /** Durée du dernier tick, en microsecondes. */
    public long lastTickMicros() {
        return this.lastTickMicros;
    }

    /** Nombre de travaux du dernier tick. */
    public int lastTickItems() {
        return this.lastTickItems;
    }

    /** Profils suivis. */
    public int entries() {
        return this.entries;
    }

    /** Profils en {@code FULL} au dernier tick. */
    public int lodFull() {
        return this.lodFull;
    }

    /** Profils en {@code NEAR} au dernier tick. */
    public int lodNear() {
        return this.lodNear;
    }

    /** Profils en {@code DORMANT} au dernier tick. */
    public int lodDormant() {
        return this.lodDormant;
    }

    /** Types en quarantaine, séparés par des virgules, ou chaîne vide. */
    public String quarantined() {
        return this.quarantined;
    }

    /** Coût moyen par tick, en microsecondes ; 0 avant le premier tick. */
    public long averageTickMicros() {
        return this.ticks == 0L ? 0L : this.totalMicros / this.ticks;
    }

    /** Temps total mesuré sur les travaux, en microsecondes. */
    public long totalMicros() {
        return this.totalMicros;
    }

    /** Résumé lisible pour la commande de diagnostic. */
    public String[] lines() {
        String[] base = new String[] {
            "  profils suivis     : " + this.entries
                + " (FULL "
                + this.lodFull
                + " | NEAR "
                + this.lodNear
                + " | DORMANT "
                + this.lodDormant
                + ")",
            "  ticks ordonnancés  : " + this.ticks
                + " | travaux : "
                + this.runs
                + " | dernier tick : "
                + this.lastTickItems
                + " travail(x), "
                + this.lastTickMicros
                + " µs",
            "  plafond            : tick max " + this.maxTickMicros
                + " µs | travail max "
                + this.maxWorkMicros
                + " µs | dépassements "
                + this.overruns
                + " (max "
                + this.maxOvershootMicros
                + " µs)",
            "  budget             : dette " + this.debtMicros
                + " µs | refusés "
                + this.deferred
                + " | forcés "
                + this.forced
                + " | quarantaine "
                + this.quarantinedSkips,
            "  quarantaine        : " + (this.quarantined.isEmpty() ? "aucune" : this.quarantined) };
        String[] all = new String[base.length + this.workStats.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(this.workStats, 0, all, base.length, this.workStats.length);
        return all;
    }
}
