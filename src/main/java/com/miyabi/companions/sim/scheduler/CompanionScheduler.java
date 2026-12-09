package com.miyabi.companions.sim.scheduler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Ordonnanceur budgété des travaux de simulation.
 *
 * <p>
 * Un seul passage par tick serveur, comme le demande {@code PERFORMANCE.md} §3 : les travaux sont
 * admis un par un tant que le budget restant le permet, puis le tick s'arrête. Un travail commencé
 * n'est jamais interrompu ; le dépassement est donc borné à son pire cas, et la dette mesurée est
 * retirée du tick suivant par {@link TickBudget}.
 * </p>
 *
 * <p>
 * Équité : le point de départ de la tournée avance d'un cran à chaque tick, et un travail refusé
 * depuis {@value #STARVATION_LIMIT_TICKS} ticks est exécuté de force (son coût devient de la dette).
 * Aucun profil ne peut donc attendre indéfiniment derrière un voisin plus lourd.
 * </p>
 *
 * <p>
 * Aucune référence Minecraft : l'horloge et le travail sont injectés. C'est ce qui permet de
 * simuler 10 000 ticks dans un test, sans monde ni serveur.
 * </p>
 */
public final class CompanionScheduler {

    /** Nombre de tours sans admission après lequel un travail est exécuté de force. */
    public static final int STARVATION_LIMIT_TICKS = 100;

    /** Horloge monotone, en nanosecondes. */
    public interface NanoClock {

        /** Temps courant, en nanosecondes. */
        long nanoTime();
    }

    /** Travail à exécuter pour un profil. */
    public interface Work {

        /** Exécute le travail demandé ; les exceptions sont laissées à l'appelant. */
        void run(UUID profileUuid, WorkKind kind);
    }

    /** Résolution du niveau de simulation d'un profil, évaluée au plus une fois par tick. */
    public interface LodResolver {

        /** Niveau applicable à ce profil. */
        LodTier resolve(UUID profileUuid);
    }

    /**
     * Notification d'une mise en quarantaine.
     *
     * <p>
     * Elle n'est appelée qu'une fois par épisode : au passage à l'état quarantiné, jamais à chaque
     * tick ni à chaque mesure au-dessus du seuil. L'appelant peut donc y écrire une ligne de
     * journal sans bruit. Le coût de la mise en forme reste hors du chemin chaud.
     * </p>
     */
    public interface QuarantineListener {

        /**
         * Un type vient d'être mis en quarantaine.
         *
         * @param kind   type de travail coupé
         * @param micros dernière mesure qui a déclenché la quarantaine
         */
        void onQuarantine(WorkKind kind, long micros);
    }

    private static final WorkKind[] SCHEDULED = { WorkKind.NEEDS, WorkKind.EMOTIONS, WorkKind.DECISION };

    /** Borne haute affichée pour le seau de débordement de l'histogramme. */
    private static final long STATS_MAX_MICROS = CostEstimator.STATS_BUCKETS * CostEstimator.STATS_BUCKET_MICROS;

    private final TickBudget budget;
    private final CostEstimator estimator;
    private final NanoClock clock;
    private final QuarantineListener quarantineListener;
    private final Map<UUID, Entry> entries = new LinkedHashMap<>();
    private final List<UUID> order = new ArrayList<>();

    private int cursor;
    private long ticks;
    private long runs;
    private long deferred;
    private long forced;
    private long quarantinedSkips;
    private long quarantineWarnings;
    private long totalMicros;
    private long maxWorkMicros;
    private long maxTickMicros;
    private long overruns;
    private long maxOvershootMicros;
    private long lastTickMicros;
    private int lastTickItems;
    private int lodFull;
    private int lodNear;
    private int lodDormant;

    /**
     * @throws IllegalArgumentException si un collaborateur est nul
     */
    public CompanionScheduler(TickBudget budget, CostEstimator estimator, NanoClock clock) {
        this(budget, estimator, clock, null);
    }

    /**
     * @param quarantineListener receveur de la notification unique par épisode, ou {@code null}
     * @throws IllegalArgumentException si un collaborateur est nul
     */
    public CompanionScheduler(TickBudget budget, CostEstimator estimator, NanoClock clock,
        QuarantineListener quarantineListener) {
        if (budget == null) {
            throw new IllegalArgumentException("budget must not be null");
        }
        if (estimator == null) {
            throw new IllegalArgumentException("estimator must not be null");
        }
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        this.budget = budget;
        this.estimator = estimator;
        this.clock = clock;
        this.quarantineListener = quarantineListener;
    }

    /** Déclare un profil ; un profil déjà connu conserve son échéancier. */
    public void register(UUID profileUuid) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        if (!this.entries.containsKey(profileUuid)) {
            this.entries.put(profileUuid, new Entry(profileUuid));
            this.order.add(profileUuid);
        }
    }

    /** Oublie un profil et son échéancier. */
    public void unregister(UUID profileUuid) {
        if (profileUuid != null && this.entries.remove(profileUuid) != null) {
            this.order.remove(profileUuid);
            if (this.cursor >= this.order.size()) {
                this.cursor = 0;
            }
        }
    }

    /** Nombre de profils suivis. */
    public int size() {
        return this.entries.size();
    }

    /**
     * Oublie les profils absents de la collection, sans toucher aux autres.
     *
     * <p>
     * Appelé à chaque passe avec les profils réellement présents dans les données du monde : un
     * profil supprimé ne doit pas garder une entrée d'ordonnanceur. L'opération est en O(n) sur les
     * entrées, une fois par passe.
     * </p>
     */
    public void retainOnly(java.util.Collection<UUID> keep) {
        if (keep == null) {
            throw new IllegalArgumentException("keep must not be null");
        }
        java.util.Iterator<UUID> iterator = this.order.iterator();
        while (iterator.hasNext()) {
            UUID uuid = iterator.next();
            if (!keep.contains(uuid)) {
                iterator.remove();
                this.entries.remove(uuid);
            }
        }
        if (this.cursor >= this.order.size()) {
            this.cursor = 0;
        }
    }

    /** Force un travail à être dû au prochain tick (diagnostic et tests). */
    public void makeDue(UUID profileUuid) {
        Entry entry = entry(profileUuid);
        for (WorkKind kind : SCHEDULED) {
            entry.nextTicks[kind.ordinal()] = 0L;
        }
    }

    /** Niveau de simulation retenu au dernier tick pour ce profil. */
    public LodTier lodOf(UUID profileUuid) {
        return entry(profileUuid).lod;
    }

    /**
     * Exécute un tick d'ordonnancement.
     *
     * @param worldTick   temps du monde, en ticks
     * @param work        travail à exécuter
     * @param lodResolver résolution du LOD, ou {@code null} pour garder {@code FULL}
     */
    public void tick(long worldTick, Work work, LodResolver lodResolver) {
        if (worldTick < 0L) {
            throw new IllegalArgumentException("worldTick must not be negative");
        }
        if (work == null) {
            throw new IllegalArgumentException("work must not be null");
        }

        this.budget.begin();
        this.ticks++;
        long tickStart = this.clock.nanoTime();
        int items = 0;
        int full = 0;
        int near = 0;
        int dormant = 0;
        boolean stop = false;

        for (int i = 0; i < this.order.size() && !stop; i++) {
            Entry entry = this.entries.get(this.order.get((this.cursor + i) % this.order.size()));
            if (entry == null) {
                continue;
            }
            entry.lod = lodResolver == null ? LodTier.FULL : lodResolver.resolve(entry.profileUuid);
            if (entry.lod == null) {
                entry.lod = LodTier.FULL;
            }
            if (entry.lod == LodTier.FULL) {
                full++;
            } else if (entry.lod == LodTier.NEAR) {
                near++;
            } else {
                dormant++;
            }
            if (!entry.lod.isActive()) {
                continue;
            }

            for (WorkKind kind : SCHEDULED) {
                int interval = entry.lod.intervalTicks(kind);
                if (interval <= 0 || entry.nextTicks[kind.ordinal()] > worldTick) {
                    continue;
                }
                if (this.estimator.isQuarantined(kind)) {
                    this.quarantinedSkips++;
                    entry.nextTicks[kind.ordinal()] = worldTick + interval;
                    continue;
                }

                long estimate = Math.min(this.estimator.estimateMicros(kind), kind.worstCaseMicros());
                boolean admitted = this.budget.tryAdmit(estimate);
                if (!admitted) {
                    entry.starved[kind.ordinal()]++;
                    this.deferred++;
                    if (entry.starved[kind.ordinal()] < STARVATION_LIMIT_TICKS) {
                        // Rien d'autre n'entrera : on rend le tick au serveur et on reprendra au
                        // prochain, en commençant par le profil suivant.
                        stop = true;
                        break;
                    }
                    this.forced++;
                    // Une exécution forcée consomme la famine : la tentative suivante repart d'une
                    // série neuve, sinon chaque échéance resterait forcée.
                    entry.starved[kind.ordinal()] = 0;
                } else {
                    entry.starved[kind.ordinal()] = 0;
                }

                long start = this.clock.nanoTime();
                try {
                    work.run(entry.profileUuid, kind);
                } finally {
                    // L'horloge est en nanosecondes, les compteurs en microsecondes.
                    long cost = Math.max(0L, (this.clock.nanoTime() - start) / 1000L);
                    this.budget.settle(admitted ? estimate : 0L, cost);
                    // record ne rend vrai qu'au passage à l'état quarantiné : un seul appel par
                    // épisode, aucun formatage ni allocation quand rien ne se passe.
                    if (this.estimator.record(kind, cost) && this.quarantineListener != null) {
                        this.quarantineWarnings++;
                        this.quarantineListener.onQuarantine(kind, cost);
                    }
                    this.runs++;
                    items++;
                    this.totalMicros += cost;
                    this.maxWorkMicros = Math.max(this.maxWorkMicros, cost);
                    entry.nextTicks[kind.ordinal()] = worldTick + interval;
                }
            }
        }

        this.budget.end();
        long tickMicros = Math.max(0L, (this.clock.nanoTime() - tickStart) / 1000L);
        this.lastTickMicros = tickMicros;
        this.lastTickItems = items;
        this.maxTickMicros = Math.max(this.maxTickMicros, tickMicros);
        if (tickMicros > this.budget.nominalMicros()) {
            this.overruns++;
            this.maxOvershootMicros = Math.max(this.maxOvershootMicros, tickMicros - this.budget.nominalMicros());
        }
        this.lodFull = full;
        this.lodNear = near;
        this.lodDormant = dormant;

        if (!this.order.isEmpty()) {
            this.cursor = (this.cursor + 1) % this.order.size();
        }
    }

    /**
     * Force la quarantaine d'un type, pour le diagnostic en jeu.
     *
     * <p>
     * Une seule notification est émise : un second appel sur un type déjà coupé ne produit ni
     * `WARN` ni incrément du compteur d'avertissements.
     * </p>
     *
     * @return vrai si cette quarantaine est nouvelle
     */
    public boolean forceQuarantine(WorkKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("kind must not be null");
        }
        if (!this.estimator.forceQuarantine(kind)) {
            return false;
        }
        if (this.quarantineListener != null) {
            this.quarantineWarnings++;
            this.quarantineListener.onQuarantine(kind, -1L);
        }
        return true;
    }

    /** Photographie des compteurs, sans remise à zéro. */
    public PerfSnapshot snapshot() {
        StringBuilder quarantined = new StringBuilder();
        for (WorkKind kind : WorkKind.values()) {
            if (this.estimator.isQuarantined(kind)) {
                if (quarantined.length() > 0) {
                    quarantined.append(", ");
                }
                quarantined.append(kind.label());
            }
        }
        String[] workStats = new String[WorkKind.values().length + 1];
        boolean window = this.estimator.windowOpen();
        for (WorkKind kind : WorkKind.values()) {
            String line;
            if (!window) {
                line = "  travail " + kind.label() + " : n/d (reset requis)";
            } else if (this.estimator.windowSamples(kind) == 0) {
                line = "  travail " + kind.label() + " : n/d (aucune mesure)";
            } else {
                long p95 = this.estimator.p95Micros(kind);
                line = "  travail " + kind.label()
                    + " : p95 "
                    + (p95 >= STATS_MAX_MICROS ? "≥" : "")
                    + p95
                    + " µs | série max "
                    + this.estimator.longestStreak(kind)
                    + " | mesures "
                    + this.estimator.windowSamples(kind)
                    + " | seuil "
                    + kind.quarantineThresholdMicros()
                    + " µs";
            }
            workStats[kind.ordinal()] = line;
        }
        workStats[WorkKind.values().length] = window
            ? "  quarantaine WARN    : " + this.quarantineWarnings + " (depuis le dernier reset)"
            : "  quarantaine WARN    : n/d (reset requis)";
        return new PerfSnapshot(
            this.ticks,
            this.runs,
            this.totalMicros,
            this.deferred,
            this.forced,
            this.quarantinedSkips,
            this.overruns,
            this.maxOvershootMicros,
            this.budget.debtMicros(),
            this.maxWorkMicros,
            this.maxTickMicros,
            this.lastTickMicros,
            this.lastTickItems,
            this.entries.size(),
            this.lodFull,
            this.lodNear,
            this.lodDormant,
            quarantined.toString(),
            workStats);
    }

    /**
     * Remet les compteurs à zéro, rouvre la fenêtre de mesure et lève les quarantaines.
     *
     * <p>
     * Les échéanciers des profils sont conservés. Lever les quarantaines donne le seul chemin de
     * retour en jeu après un faux positif ; le compteur de `WARN` repart de zéro avec la fenêtre.
     * </p>
     */
    public void resetCounters() {
        this.quarantineWarnings = 0L;
        this.estimator.reset();
        this.estimator.beginWindow();
        this.ticks = 0L;
        this.runs = 0L;
        this.deferred = 0L;
        this.forced = 0L;
        this.quarantinedSkips = 0L;
        this.totalMicros = 0L;
        this.maxWorkMicros = 0L;
        this.maxTickMicros = 0L;
        this.overruns = 0L;
        this.maxOvershootMicros = 0L;
        this.lastTickMicros = 0L;
        this.lastTickItems = 0;
    }

    private Entry entry(UUID profileUuid) {
        if (profileUuid == null) {
            throw new IllegalArgumentException("profileUuid must not be null");
        }
        Entry entry = this.entries.get(profileUuid);
        if (entry == null) {
            throw new IllegalArgumentException("profil inconnu : " + profileUuid);
        }
        return entry;
    }

    /** État ordonnançable d'un profil. */
    private static final class Entry {

        private final UUID profileUuid;
        private final long[] nextTicks = new long[WorkKind.values().length];
        private final int[] starved = new int[WorkKind.values().length];
        private LodTier lod = LodTier.FULL;

        private Entry(UUID profileUuid) {
            this.profileUuid = profileUuid;
        }
    }
}
