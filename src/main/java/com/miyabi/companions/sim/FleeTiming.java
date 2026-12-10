package com.miyabi.companions.sim;

import java.util.function.LongSupplier;

/**
 * Bornes de la dernière fuite, lues sur une seule horloge.
 *
 * <p>
 * L'installation et la levée prennent leur tick d'événement dans la même source, fournie à la
 * construction. Le tick du scan est fourni par l'appelant et doit venir de cette même source :
 * c'est le cas du senseur, alimenté par {@code SimulationHandler.currentTicks()}. Mélanger l'âge
 * du monde et le compteur de session produisait un écart de plusieurs milliers de ticks.
 * </p>
 */
public final class FleeTiming {

    private final LongSupplier clock;
    private long installTick = -1L;
    private long installScanTick = -1L;
    private long releaseTick = -1L;
    private long releaseScanTick = -1L;

    /**
     * @throws IllegalArgumentException si l'horloge est nulle
     */
    public FleeTiming(LongSupplier clock) {
        if (clock == null) {
            throw new IllegalArgumentException("clock must not be null");
        }
        this.clock = clock;
    }

    /** Enregistre une installation ; la durée de la fuite précédente est oubliée. */
    public void install(long scanTick) {
        this.installTick = this.clock.getAsLong();
        this.installScanTick = scanTick;
        this.releaseTick = -1L;
        this.releaseScanTick = -1L;
    }

    /** Enregistre une levée si une installation existe ; sinon ne fait rien. */
    public void release(long safeScanTick) {
        if (this.installTick < 0L) {
            return;
        }
        this.releaseTick = this.clock.getAsLong();
        this.releaseScanTick = safeScanTick;
    }

    /** Oublie les quatre bornes. */
    public void clear() {
        this.installTick = -1L;
        this.installScanTick = -1L;
        this.releaseTick = -1L;
        this.releaseScanTick = -1L;
    }

    /** Tick d'installation, ou -1. */
    public long installTick() {
        return this.installTick;
    }

    /** Tick de levée, ou -1. */
    public long releaseTick() {
        return this.releaseTick;
    }

    /** Écart installation − scan, ou -1 si l'une des deux bornes manque. */
    public long installDelayTicks() {
        return this.installTick < 0L || this.installScanTick < 0L ? -1L : this.installTick - this.installScanTick;
    }

    /** Écart levée − scan sûr, ou -1 si l'une des deux bornes manque. */
    public long releaseDelayTicks() {
        return this.releaseTick < 0L || this.releaseScanTick < 0L ? -1L : this.releaseTick - this.releaseScanTick;
    }

    /** Ligne de diagnostic, sans horloge murale et sans allocation en dehors de l'affichage. */
    public String line() {
        if (this.installTick < 0L) {
            return "  danger fuite       : aucune fuite depuis le dernier reset";
        }
        StringBuilder text = new StringBuilder("  danger fuite       : installée au tick ");
        text.append(this.installTick);
        long installDelay = installDelayTicks();
        if (installDelay >= 0L) {
            text.append(" (scan ")
                .append(this.installScanTick)
                .append(", +")
                .append(installDelay)
                .append(" tick(s))");
        }
        if (this.releaseTick < 0L) {
            text.append(" | levée : pas encore");
        } else {
            text.append(" | levée au tick ")
                .append(this.releaseTick);
            long releaseDelay = releaseDelayTicks();
            if (releaseDelay >= 0L) {
                text.append(" (scan sûr ")
                    .append(this.releaseScanTick)
                    .append(", +")
                    .append(releaseDelay)
                    .append(" tick(s))");
            }
        }
        return text.toString();
    }
}
