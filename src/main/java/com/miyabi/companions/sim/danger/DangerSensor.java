package com.miyabi.companions.sim.danger;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.LongSupplier;

import com.miyabi.companions.sim.scheduler.LodTier;

/**
 * Senseur de danger : planifie des balayages d'entités hors du budget de décision.
 *
 * <p>
 * Une décision ne doit pas parcourir le monde : son coût dépendrait du nombre d'entités chargées,
 * pas du budget. Le senseur prend en charge cette opération, à la manière du service de pathfinding
 * ({@code PERFORMANCE.md} §3.4) : un nombre de scans plafonné par tick, un quota de temps, et un
 * résultat mis en cache que la décision consulte sans toucher au monde.
 * </p>
 *
 * <p>
 * Le senseur ne connaît ni Minecraft ni les entités : il reçoit la liste des profils actifs, un
 * résolveur de niveau de simulation, un scanner et une horloge. Il est donc testable avec des
 * valeurs fixes. Un scan coûte cher : il est plafonné à {@value #MAX_SCANS_PER_TICK} par tick et le
 * service s'arrête dès que le quota de {@value #BUDGET_MICROS} microsecondes est atteint. Un scan
 * déjà commencé n'est jamais interrompu, comme tout travail coopératif.
 * </p>
 *
 * <p>
 * Les intervalles sont ceux du danger : {@value #FULL_INTERVAL_TICKS} ticks en {@code FULL},
 * {@value #NEAR_INTERVAL_TICKS} en {@code NEAR}. Un snapshot reste valide pendant l'intervalle plus
 * {@value #EXPIRY_SLACK_TICKS} ticks de marge : la marge absorbe un scan retardé par le quota. Passé
 * ce délai, un {@code SAFE} devient {@link Status#UNKNOWN}, mais un {@code DANGER} reste
 * {@code DANGER} : l'absence de scan frais ne prouve pas la fin du danger, et un plafond de scans
 * peut retarder la confirmation. L'appelant ne libère donc un réflexe que sur un {@code SAFE} frais.
 * </p>
 *
 * <p>
 * Cette conservation n'est pas sans limite. Le consommateur qui agit sur le danger, l'IA de fuite,
 * ne s'appuie jamais sur un snapshot au-delà de {@value #MAX_DANGER_AGE_TICKS} ticks, ni sur une
 * menace morte, retirée du monde ou située à plus de {@value #MAX_DANGER_DISTANCE_BLOCKS} blocs :
 * la règle est portée par {@link #isUsable}. Le {@link Status} reste, lui, conservateur, pour que la
 * décision ne libère pas un réflexe sur une simple absence de scan.
 * </p>
 */
public final class DangerSensor {

    /** Intervalle de scan d'un compagnon proche d'un joueur, en ticks. */
    public static final int FULL_INTERVAL_TICKS = 5;

    /** Intervalle de scan d'un compagnon éloigné, en ticks. */
    public static final int NEAR_INTERVAL_TICKS = 20;

    /** Nombre maximal de scans par tick. */
    public static final int MAX_SCANS_PER_TICK = 4;

    /** Quota indicatif du service, en microsecondes par tick. */
    public static final long BUDGET_MICROS = 100L;

    /** Marge de validité d'un snapshot, en ticks. */
    public static final int EXPIRY_SLACK_TICKS = 5;

    /**
     * Âge maximal d'un danger consommé par l'IA, en ticks. Deux cycles {@code NEAR} complets avec
     * leur marge (2 × (20 + 5)) : un scan retardé par le quota ne périme pas le danger, et une
     * fuite fondée sur une menace qui ne se confirme plus s'arrête au plus tard après 2,5 s.
     */
    public static final int MAX_DANGER_AGE_TICKS = 2 * (NEAR_INTERVAL_TICKS + EXPIRY_SLACK_TICKS);

    /**
     * Distance maximale entre la menace mémorisée et le compagnon, en blocs. Le double du rayon de
     * détection (12) : une fuite normale s'arrête à 20 blocs, donc elle ne se coupe pas elle-même,
     * et une menace qui s'éloigne vraiment n'est plus suivie.
     */
    public static final double MAX_DANGER_DISTANCE_BLOCKS = 24.0D;

    /** État de danger connu pour un profil. */
    public enum Status {
        /** Aucun scan récent, ou dernier scan {@code SAFE} périmé : l'information manque. */
        UNKNOWN,
        /** Dernier scan récent : aucun hostile dans le rayon. */
        SAFE,
        /** Dernier scan dangereux, frais ou conservé par prudence après péremption. */
        DANGER
    }

    /** Résultat brut d'un scan, sans notion de péremption. */
    public static final class ScanResult {

        private final boolean danger;
        private final double distanceSq;
        private final double threatX;
        private final double threatY;
        private final double threatZ;
        private final int threatEntityId;
        private final int entitiesExamined;

        /** Résultat sans position de menace, pour les tests qui ne consomment pas la cible. */
        public ScanResult(boolean danger, double distanceSq) {
            this(danger, distanceSq, Double.NaN, Double.NaN, Double.NaN, 0, 0);
        }

        public ScanResult(boolean danger, double distanceSq, double threatX, double threatY, double threatZ,
            int entitiesExamined) {
            this(danger, distanceSq, threatX, threatY, threatZ, 0, entitiesExamined);
        }

        public ScanResult(boolean danger, double distanceSq, double threatX, double threatY, double threatZ,
            int threatEntityId, int entitiesExamined) {
            this.danger = danger;
            this.distanceSq = distanceSq;
            this.threatX = threatX;
            this.threatY = threatY;
            this.threatZ = threatZ;
            this.threatEntityId = threatEntityId;
            this.entitiesExamined = entitiesExamined;
        }

        public boolean isDanger() {
            return this.danger;
        }

        /** Distance au carré de la menace la plus proche, ou valeur négative si aucune. */
        public double getDistanceSq() {
            return this.distanceSq;
        }

        public double getThreatX() {
            return this.threatX;
        }

        public double getThreatY() {
            return this.threatY;
        }

        public double getThreatZ() {
            return this.threatZ;
        }

        /** Identifiant de la menace, ou 0 si le scan ne l'a pas mémorisé. */
        public int getThreatEntityId() {
            return this.threatEntityId;
        }

        /** Nombre d'entités parcourues par ce scan. */
        public int getEntitiesExamined() {
            return this.entitiesExamined;
        }
    }

    /** Résultat daté, conservé jusqu'à expiration. */
    public static final class Snapshot {

        private final boolean danger;
        private final double distanceSq;
        private final double threatX;
        private final double threatY;
        private final double threatZ;
        private final int threatEntityId;
        private final long scannedAtTick;
        private final long validUntilTick;

        private Snapshot(ScanResult result, long scannedAtTick, long validUntilTick) {
            this.danger = result.isDanger();
            this.distanceSq = result.getDistanceSq();
            this.threatX = result.getThreatX();
            this.threatY = result.getThreatY();
            this.threatZ = result.getThreatZ();
            this.threatEntityId = result.getThreatEntityId();
            this.scannedAtTick = scannedAtTick;
            this.validUntilTick = validUntilTick;
        }

        public boolean isDanger() {
            return this.danger;
        }

        public double getDistanceSq() {
            return this.distanceSq;
        }

        public double getThreatX() {
            return this.threatX;
        }

        public double getThreatY() {
            return this.threatY;
        }

        public double getThreatZ() {
            return this.threatZ;
        }

        /** Identifiant de la menace, ou 0 si le scan ne l'a pas mémorisé. */
        public int getThreatEntityId() {
            return this.threatEntityId;
        }

        /** Tick du scan qui a produit ce snapshot. */
        public long getScannedAtTick() {
            return this.scannedAtTick;
        }

        /** Vrai si le scan a mémorisé une position de menace exploitable. */
        public boolean hasThreatPosition() {
            return !Double.isNaN(this.threatX) && !Double.isNaN(this.threatY) && !Double.isNaN(this.threatZ);
        }

        public long getValidUntilTick() {
            return this.validUntilTick;
        }
    }

    /** Compteurs cumulés du senseur, sans état mutable. */
    public static final class Stats {

        private final long scans;
        private final long entitiesExamined;
        private final long cachedResults;
        private final long reusedResults;
        private final long lastScanMicros;
        private final long maxScanMicros;
        private final int maxScansPerTick;
        private final int maxEntitiesPerScan;
        private final int maxEntitiesPerTick;

        Stats(long scans, long entitiesExamined, long cachedResults, long reusedResults, long lastScanMicros,
            long maxScanMicros, int maxScansPerTick, int maxEntitiesPerScan, int maxEntitiesPerTick) {
            this.scans = scans;
            this.entitiesExamined = entitiesExamined;
            this.cachedResults = cachedResults;
            this.reusedResults = reusedResults;
            this.lastScanMicros = lastScanMicros;
            this.maxScanMicros = maxScanMicros;
            this.maxScansPerTick = maxScansPerTick;
            this.maxEntitiesPerScan = maxEntitiesPerScan;
            this.maxEntitiesPerTick = maxEntitiesPerTick;
        }

        public long scans() {
            return this.scans;
        }

        public long entitiesExamined() {
            return this.entitiesExamined;
        }

        public long cachedResults() {
            return this.cachedResults;
        }

        public long reusedResults() {
            return this.reusedResults;
        }

        public long lastScanMicros() {
            return this.lastScanMicros;
        }

        public long maxScanMicros() {
            return this.maxScanMicros;
        }

        public int maxScansPerTick() {
            return this.maxScansPerTick;
        }

        public int maxEntitiesPerScan() {
            return this.maxEntitiesPerScan;
        }

        public int maxEntitiesPerTick() {
            return this.maxEntitiesPerTick;
        }

        /** Lignes stables pour {@code /miyabi debug perf}. */
        public String[] lines() {
            return new String[] {
                "  danger             : scans " + this.scans
                    + " | entités "
                    + this.entitiesExamined
                    + " | dernier "
                    + this.lastScanMicros
                    + " µs | pic "
                    + this.maxScanMicros
                    + " µs",
                "  danger cache       : stockés " + this.cachedResults + " | réutilisés " + this.reusedResults,
                "  danger pics        : " + this.maxScansPerTick
                    + " scan(s)/tick | "
                    + this.maxEntitiesPerScan
                    + " entité(s)/scan | "
                    + this.maxEntitiesPerTick
                    + " entité(s)/tick" };
        }
    }

    private final Map<UUID, Long> nextScans = new HashMap<>();
    private final Map<UUID, Snapshot> snapshots = new HashMap<>();
    /** Position de départ du prochain tick : évite qu'un profil affamé attende indéfiniment. */
    private int cursor;

    private long statsTick = Long.MIN_VALUE;
    private int scansThisTick;
    private int entitiesThisTick;
    private long scans;
    private long entitiesExamined;
    private long cachedResults;
    private long reusedResults;
    private long lastScanMicros;
    private long maxScanMicros;
    private int maxScansPerTick;
    private int maxEntitiesPerScan;
    private int maxEntitiesPerTick;

    /**
     * Traite les profils éligibles pour ce tick.
     *
     * @param tick      tick serveur courant
     * @param subjects  profils connus, dans un ordre stable
     * @param lodSource niveau de simulation d'un profil
     * @param scanner   scan réel d'un profil ; {@code null} si l'entité a disparu
     * @param clock     horloge en nanosecondes, pour le quota
     */
    public void tick(long tick, List<UUID> subjects, Function<UUID, LodTier> lodSource,
        Function<UUID, ScanResult> scanner, LongSupplier clock) {
        if (subjects == null || subjects.isEmpty() || lodSource == null || scanner == null || clock == null) {
            return;
        }
        if (tick != this.statsTick) {
            this.statsTick = tick;
            this.scansThisTick = 0;
            this.entitiesThisTick = 0;
        }
        int size = subjects.size();
        if (this.cursor >= size) {
            this.cursor = 0;
        }
        long spentMicros = 0L;
        int scanned = 0;
        int visited = 0;
        while (visited < size && scanned < MAX_SCANS_PER_TICK && spentMicros < BUDGET_MICROS) {
            UUID profileUuid = subjects.get(this.cursor);
            this.cursor = (this.cursor + 1) % size;
            visited++;
            Long next = this.nextScans.get(profileUuid);
            if (next != null && tick < next) {
                continue;
            }
            LodTier lod = lodSource.apply(profileUuid);
            if (lod == null || !lod.isActive()) {
                continue;
            }
            long start = clock.getAsLong();
            ScanResult result = scanner.apply(profileUuid);
            long elapsedMicros = Math.max(0L, (clock.getAsLong() - start) / 1000L);
            spentMicros += elapsedMicros;
            scanned++;
            this.scans++;
            this.lastScanMicros = elapsedMicros;
            this.maxScanMicros = Math.max(this.maxScanMicros, elapsedMicros);
            int entities = result == null ? 0 : result.getEntitiesExamined();
            this.entitiesExamined += entities;
            this.maxEntitiesPerScan = Math.max(this.maxEntitiesPerScan, entities);
            this.scansThisTick++;
            this.entitiesThisTick += entities;
            this.maxScansPerTick = Math.max(this.maxScansPerTick, this.scansThisTick);
            this.maxEntitiesPerTick = Math.max(this.maxEntitiesPerTick, this.entitiesThisTick);
            int interval = intervalTicks(lod);
            this.nextScans.put(profileUuid, tick + interval);
            if (result == null) {
                this.snapshots.remove(profileUuid);
            } else {
                this.snapshots.put(profileUuid, new Snapshot(result, tick, tick + interval + EXPIRY_SLACK_TICKS));
                this.cachedResults++;
            }
        }
    }

    /**
     * Règle de péremption d'un danger consommé par l'IA de fuite.
     *
     * <p>
     * Un snapshot est utilisable si et seulement si : c'est un danger avec une position de menace,
     * la menace est encore vivante et présente, l'âge est au plus {@value #MAX_DANGER_AGE_TICKS}
     * ticks, et la menace est encore à {@value #MAX_DANGER_DISTANCE_BLOCKS} blocs au plus du
     * compagnon. Méthode pure : testable sans monde ni entité.
     * </p>
     *
     * @param snapshot    dernier scan du profil, {@code null} si aucun
     * @param tick        tick courant, sur l'horloge qui a daté le scan
     * @param x           position actuelle du compagnon
     * @param y           position actuelle du compagnon
     * @param z           position actuelle du compagnon
     * @param threatAlive vrai si la menace mémorisée est encore vivante et chargée
     */
    public static boolean isUsable(Snapshot snapshot, long tick, double x, double y, double z, boolean threatAlive) {
        if (snapshot == null || !snapshot.isDanger() || !snapshot.hasThreatPosition() || !threatAlive) {
            return false;
        }
        long age = tick - snapshot.getScannedAtTick();
        if (age < 0L || age > MAX_DANGER_AGE_TICKS) {
            return false;
        }
        double dx = snapshot.getThreatX() - x;
        double dy = snapshot.getThreatY() - y;
        double dz = snapshot.getThreatZ() - z;
        return dx * dx + dy * dy + dz * dz <= MAX_DANGER_DISTANCE_BLOCKS * MAX_DANGER_DISTANCE_BLOCKS;
    }

    /**
     * État connu à ce tick. Un snapshot absent ou un {@code SAFE} périmé donne {@link Status#UNKNOWN} ;
     * un {@code DANGER} périmé reste {@link Status#DANGER} jusqu'à un scan frais qui le démentisse.
     */
    public Status status(UUID profileUuid, long tick) {
        Snapshot snapshot = this.snapshots.get(profileUuid);
        if (snapshot == null) {
            return Status.UNKNOWN;
        }
        this.reusedResults++;
        if (tick > snapshot.getValidUntilTick()) {
            return snapshot.isDanger() ? Status.DANGER : Status.UNKNOWN;
        }
        return snapshot.isDanger() ? Status.DANGER : Status.SAFE;
    }

    /** Dernier snapshot, même périmé, pour le diagnostic ; {@code null} si aucun scan. */
    public Snapshot snapshot(UUID profileUuid) {
        return this.snapshots.get(profileUuid);
    }

    /**
     * Snapshot lu par l'IA de fuite. Une lecture réussie compte comme une réutilisation ; elle ne
     * déclenche aucun scan et ne touche pas au monde.
     */
    public Snapshot readSnapshot(UUID profileUuid) {
        Snapshot snapshot = this.snapshots.get(profileUuid);
        if (snapshot != null) {
            this.reusedResults++;
        }
        return snapshot;
    }

    /** Photographie des compteurs, sans remise à zéro. */
    public Stats stats() {
        return new Stats(
            this.scans,
            this.entitiesExamined,
            this.cachedResults,
            this.reusedResults,
            this.lastScanMicros,
            this.maxScanMicros,
            this.maxScansPerTick,
            this.maxEntitiesPerScan,
            this.maxEntitiesPerTick);
    }

    /** Remet les compteurs à zéro sans toucher aux snapshots ni aux échéanciers. */
    public void resetCounters() {
        this.scans = 0L;
        this.entitiesExamined = 0L;
        this.cachedResults = 0L;
        this.reusedResults = 0L;
        this.lastScanMicros = 0L;
        this.maxScanMicros = 0L;
        this.maxScansPerTick = 0;
        this.maxEntitiesPerScan = 0;
        this.maxEntitiesPerTick = 0;
        this.scansThisTick = 0;
        this.entitiesThisTick = 0;
        this.statsTick = Long.MIN_VALUE;
    }

    /** Oublie les profils qui ne sont plus connus. */
    public void retain(Collection<UUID> subjects) {
        if (subjects == null) {
            this.clear();
            return;
        }
        this.nextScans.keySet()
            .removeIf(profileUuid -> !subjects.contains(profileUuid));
        this.snapshots.keySet()
            .removeIf(profileUuid -> !subjects.contains(profileUuid));
    }

    /** Oublie un profil (déchargement, mort, suppression). */
    public void forget(UUID profileUuid) {
        this.nextScans.remove(profileUuid);
        this.snapshots.remove(profileUuid);
    }

    /** Réinitialise le senseur à un changement de monde. */
    public void clear() {
        this.nextScans.clear();
        this.snapshots.clear();
        this.cursor = 0;
        this.resetCounters();
    }

    private static int intervalTicks(LodTier lod) {
        switch (lod) {
            case FULL:
                return FULL_INTERVAL_TICKS;
            case NEAR:
                return NEAR_INTERVAL_TICKS;
            default:
                return 0;
        }
    }
}
