package com.miyabi.companions.sim.scheduler;

/**
 * Budget de temps d'un tick serveur, avec dette reportée.
 *
 * <p>
 * Un ordonnanceur coopératif ne peut pas interrompre un travail commencé : le dépassement maximal
 * vaut donc le pire cas d'<b>un</b> travail, jamais la somme de plusieurs. C'est pourquoi
 * l'admission refuse d'entamer ce qui ne tient pas dans le temps restant, et pourquoi la dette
 * mesurée est retirée du tick suivant.
 * </p>
 *
 * <p>
 * Un plancher de 25 % du budget nominal empêche la famine : même après un gros dépassement, le
 * tick suivant exécute encore quelque chose.
 * </p>
 */
public final class TickBudget {

    /** Part du budget nominal toujours disponible, même avec une dette importante. */
    public static final double FLOOR_RATIO = 0.25D;

    private final long nominalMicros;
    private long remainingMicros;
    private long debtMicros;
    private boolean open;

    /**
     * @throws IllegalArgumentException si le budget nominal n'est pas strictement positif
     */
    public TickBudget(long nominalMicros) {
        if (nominalMicros <= 0L) {
            throw new IllegalArgumentException("nominalMicros must be positive");
        }
        this.nominalMicros = nominalMicros;
    }

    /** Ouvre un tick : le budget disponible est le nominal moins la dette, jamais sous le plancher. */
    public void begin() {
        long floor = (long) (this.nominalMicros * FLOOR_RATIO);
        this.remainingMicros = Math.max(floor, this.nominalMicros - this.debtMicros);
        this.open = true;
    }

    /** Vrai si un travail de ce coût estimé peut être entamé maintenant. */
    public boolean tryAdmit(long estimatedMicros) {
        if (!this.open) {
            throw new IllegalStateException("begin() must be called first");
        }
        if (estimatedMicros < 0L) {
            throw new IllegalArgumentException("estimatedMicros must not be negative");
        }
        if (estimatedMicros > this.remainingMicros) {
            return false;
        }
        this.remainingMicros -= estimatedMicros;
        return true;
    }

    /**
     * Clôture un travail admis : remplace l'estimation par la mesure réelle.
     *
     * <p>
     * Un travail plus court que prévu rend du temps au tick courant ; plus long, il en consomme.
     * Le solde négatif devient la dette du tick suivant.
     * </p>
     */
    public void settle(long estimatedMicros, long actualMicros) {
        if (!this.open) {
            throw new IllegalStateException("begin() must be called first");
        }
        if (actualMicros < 0L) {
            throw new IllegalArgumentException("actualMicros must not be negative");
        }
        this.remainingMicros += estimatedMicros - actualMicros;
    }

    /** Ferme le tick et calcule la dette reportée. */
    public void end() {
        if (!this.open) {
            throw new IllegalStateException("begin() must be called first");
        }
        this.debtMicros = this.remainingMicros < 0L ? -this.remainingMicros : 0L;
        this.open = false;
    }

    /** Budget nominal d'un tick, en microsecondes. */
    public long nominalMicros() {
        return this.nominalMicros;
    }

    /** Temps encore disponible dans le tick courant. */
    public long remainingMicros() {
        return this.remainingMicros;
    }

    /** Dette reportée au tick suivant, en microsecondes. */
    public long debtMicros() {
        return this.debtMicros;
    }
}
