package com.miyabi.companions.sim;

/**
 * Origine d'une restauration ou d'une perte de besoin.
 *
 * <p>
 * Cette valeur sert au diagnostic et aux tests ; elle n'est pas persistée et ne modifie pas le
 * calcul des besoins.
 * </p>
 */
public enum NeedSource {

    /** Nourrissage. */
    FED,

    /** Sommeil. */
    SLEPT,

    /** Interaction avec le propriétaire. */
    INTERACTED,

    /** Socialisation. */
    SOCIALIZED,

    /** Retour au foyer. */
    RETURNED_HOME,

    /** Danger. */
    DANGER,

    /** Présence passive du propriétaire. */
    PROXIMITY,

    /** Récupération passive hors danger. */
    SAFE_RECOVERY,

    /** Injection de diagnostic, sans producteur de jeu. */
    DEBUG
}
