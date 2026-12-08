package com.miyabi.companions.sim.danger;

/**
 * Politique pure de réaction au snapshot de danger.
 *
 * <p>
 * Elle traduit un état du senseur en action sur l'arbitre, sans dépendance à Minecraft : c'est la
 * règle que {@code SimulationHandler.decide} applique. Elle est extraite pour être testable,
 * notamment avec un état {@code DANGER} périmé : cet état reste conservateur.
 * </p>
 */
public final class DangerDecision {

    /** Action à appliquer sur l'intention courante. */
    public enum Action {
        /** Rien à faire : aucun danger et aucun réflexe actif. */
        NONE,
        /** Installer le réflexe {@code FLEE}. */
        INSTALL_FLEE,
        /** Conserver le réflexe actif, sans nouvelle décision. */
        KEEP_FLEE,
        /** Libérer le réflexe et reprendre la décision normale. */
        RELEASE_FLEE
    }

    /**
     * Choisit l'action à partir de l'état du senseur et de la présence du réflexe.
     *
     * <p>
     * Un {@code DANGER} périmé est encore un danger : il installe ou conserve le réflexe. Seul un
     * {@code SAFE} frais autorise la libération ; {@code UNKNOWN} conserve un réflexe déjà actif.
     * </p>
     */
    public static Action choose(DangerSensor.Status status, boolean fleeing) {
        if (status == DangerSensor.Status.DANGER) {
            return fleeing ? Action.KEEP_FLEE : Action.INSTALL_FLEE;
        }
        if (!fleeing) {
            return Action.NONE;
        }
        if (status == DangerSensor.Status.SAFE) {
            return Action.RELEASE_FLEE;
        }
        return Action.KEEP_FLEE;
    }

    private DangerDecision() {}
}
