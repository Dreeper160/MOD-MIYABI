package com.miyabi.companions.sim.behavior;

import com.miyabi.companions.sim.intent.IntentKind;

/**
 * Action d'exécution qu'un comportement sait jouer.
 *
 * <p>
 * Énumération <b>pure</b>, sans Minecraft : elle répond à une seule question, « quelle tâche pour
 * cette intention ? ». Cette séparation permet de tester la couverture de toutes les intentions sans
 * lancer un monde, et empêche que l'exécuteur devienne un `switch` enfoui dans du code de mouvement.
 * </p>
 *
 * <p>
 * Phase 4a : quatre actions. {@code FLEE} a reçu la sienne en 4b (P4b-04) ; {@code EAT} reste sans
 * tâche tant que la règle d'accès à la nourriture n'est pas tranchée ; {@code IDLE} ne fait rien par
 * construction.
 * </p>
 */
public enum BehaviorAction {

    /** Aucune tâche : le compagnon reste immobile, sans pathfinding. */
    NONE,

    /** Suivre le gardien. */
    FOLLOW,

    /** Aller à un point précis (venir, rentrer au foyer). */
    GO_TO_POINT,

    /** Rester sur place, sans déplacement. */
    STAY,

    /** Flâner dans un rayon borné autour du point d'ancrage. */
    WANDER,

    /** Fuir une créature hostile proche. */
    FLEE;

    /**
     * Choisit l'action correspondant à une intention.
     *
     * @param kind intention courante, ou {@code null} si aucune
     * @return toujours une action, {@link #NONE} par défaut
     */
    public static BehaviorAction forIntent(IntentKind kind) {
        if (kind == null) {
            return NONE;
        }
        switch (kind) {
            case FOLLOW:
            case ORDER_FOLLOW:
                return FOLLOW;
            case ORDER_COME:
            case ORDER_GO_HOME:
                return GO_TO_POINT;
            case STAY:
            case ORDER_STAY:
            case REST:
            case ORDER_REST:
                // En 4a, se reposer signifie rester sur place ; l'animation `sleep` arrive avec
                // les clips du placeholder (D-P4-2) puis l'exécuteur complet en 4b.
                return STAY;
            case WANDER:
            case ORDER_WANDER:
                return WANDER;
            case FLEE:
                return FLEE;
            default:
                // IDLE, EAT : aucune tâche (EAT dépend de la règle d'accès à la nourriture).
                return NONE;
        }
    }
}
