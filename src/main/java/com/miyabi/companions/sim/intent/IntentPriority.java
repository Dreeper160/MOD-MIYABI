package com.miyabi.companions.sim.intent;

/**
 * Niveau de priorité d'une intention.
 *
 * <p>
 * Trois niveaux pour la Phase 4a : un réflexe interrompt tout, un ordre du gardien prime sur
 * l'autonomie, et l'autonomie regroupe les activités choisies par le directeur. Les niveaux
 * intermédiaires de `ARCHITECTURE.md` §5.2 (survie, travail, social) seront introduits avec les
 * systèmes qui les produisent (Phase 4b) : leur donner un rang maintenant sans émetteur serait une
 * coquille vide.
 * </p>
 *
 * <p>
 * Le rang est un entier : plus il est grand, plus l'intention est prioritaire. Une comparaison
 * numérique suffit, aucun `switch` à maintenir.
 * </p>
 */
public enum IntentPriority {

    /** Activité choisie par le directeur : suivre, rester, flâner, manger, se reposer, idle. */
    AUTONOMY(1),

    /** Ordre explicite du gardien : prioritaire sur l'autonomie et non interruptible. */
    ORDER(2),

    /** Réflexe immédiat (danger) : interrompt tout, toujours. */
    REFLEX(3);

    private final int rank;

    IntentPriority(int rank) {
        this.rank = rank;
    }

    /** Rang de comparaison ; un rang plus élevé l'emporte. */
    public int getRank() {
        return this.rank;
    }
}
