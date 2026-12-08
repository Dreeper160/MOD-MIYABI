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

        public ScanResult(boolean danger, double distanceSq) {
            this.danger = danger;
            this.distanceSq = distanceSq;
        }

        public boolean isDanger() {
            return this.danger;
        }

        /** Distance au carré de la menace la plus proche, ou valeur négative si aucune. */
        public double getDistanceSq() {
            return this.distanceSq;
        }
    }

    /** Résultat daté, conservé jusqu'à expiration. */
    public static final class Snapshot {

        private final boolean danger;
        private final double distanceSq;
        private final long validUntilTick;

        private Snapshot(ScanResult result, long validUntilTick) {
            this.danger = result.isDanger();
            this.distanceSq = result.getDistanceSq();
            this.validUntilTick = validUntilTick;
        }

        public boolean isDanger() {
            return this.danger;
        }

        public double getDistanceSq() {
            return this.distanceSq;
        }

        public long getValidUntilTick() {
            return this.validUntilTick;
        }
    }

    private final Map<UUID, Long> nextScans = new HashMap<>();
    private final Map<UUID, Snapshot> snapshots = new HashMap<>();
    /** Position de départ du prochain tick : évite qu'un profil affamé attende indéfiniment. */
    private int cursor;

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
            spentMicros += Math.max(0L, (clock.getAsLong() - start) / 1000L);
            scanned++;
            int interval = intervalTicks(lod);
            this.nextScans.put(profileUuid, tick + interval);
            if (result == null) {
                this.snapshots.remove(profileUuid);
            } else {
                this.snapshots.put(profileUuid, new Snapshot(result, tick + interval + EXPIRY_SLACK_TICKS));
            }
        }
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
        if (tick > snapshot.getValidUntilTick()) {
            return snapshot.isDanger() ? Status.DANGER : Status.UNKNOWN;
        }
        return snapshot.isDanger() ? Status.DANGER : Status.SAFE;
    }

    /** Dernier snapshot, même périmé, pour le diagnostic ; {@code null} si aucun scan. */
    public Snapshot snapshot(UUID profileUuid) {
        return this.snapshots.get(profileUuid);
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
