package com.miyabi.companions.sim.intent;

/**
 * Intention courante d'un compagnon.
 *
 * <p>
 * Deux familles : les intentions <b>autonomes</b> (choisies par {@link IntentDirector}) et les
 * intentions d'<b>ordre</b> (installées par le gardien, une par commande). Les ordres portent leur
 * propre nom (`ORDER_FOLLOW`, …) pour que la trace et l'interface puissent distinguer « il suit
 * parce qu'il en a envie » de « il suit parce qu'on le lui a demandé » — sans quoi un ordre accepté
 * serait indiscernable d'une décision spontanée.
 * </p>
 *
 * <p>
 * {@code FLEE} est un réflexe : il ne passe pas par la fonction d'utilité, il s'impose. Les autres
 * intentions sont des candidates, notées par le directeur.
 * </p>
 */
public enum IntentKind {

    /** Ne rien faire de particulier. */
    IDLE(IntentPriority.AUTONOMY),

    /** Suivre le gardien spontanément. */
    FOLLOW(IntentPriority.AUTONOMY),

    /** Rester sur place spontanément. */
    STAY(IntentPriority.AUTONOMY),

    /** Rentrer au foyer spontanément. */
    GO_HOME(IntentPriority.AUTONOMY),

    /** Se reposer. */
    REST(IntentPriority.AUTONOMY),

    /** Manger (autonome en Phase 4b). */
    EAT(IntentPriority.AUTONOMY),

    /** Flâner autour du point d'ancrage. */
    WANDER(IntentPriority.AUTONOMY),

    /** Fuir un danger immédiat : réflexe, jamais noté, jamais refusé. */
    FLEE(IntentPriority.REFLEX),

    /** Ordre : suivre le gardien. */
    ORDER_FOLLOW(IntentPriority.ORDER),

    /** Ordre : rester sur place. */
    ORDER_STAY(IntentPriority.ORDER),

    /** Ordre : venir au gardien. */
    ORDER_COME(IntentPriority.ORDER),

    /** Ordre : rentrer au foyer. */
    ORDER_GO_HOME(IntentPriority.ORDER),

    /** Ordre : se reposer. */
    ORDER_REST(IntentPriority.ORDER),

    /** Ordre : flâner. */
    ORDER_WANDER(IntentPriority.ORDER);

    private final IntentPriority priority;

    IntentKind(IntentPriority priority) {
        this.priority = priority;
    }

    public IntentPriority getPriority() {
        return this.priority;
    }

    /** Vrai si l'intention vient d'un ordre du gardien. */
    public boolean isOrder() {
        return this.priority == IntentPriority.ORDER;
    }

    /** Vrai si l'intention est un réflexe. */
    public boolean isReflex() {
        return this.priority == IntentPriority.REFLEX;
    }

    /**
     * Une intention autonome, donc une candidate du directeur.
     *
     * <p>
     * Utile au directeur pour ne pas proposer un ordre ou un réflexe comme résultat de son calcul.
     * </p>
     */
    public boolean isAutonomous() {
        return this.priority == IntentPriority.AUTONOMY;
    }
}
