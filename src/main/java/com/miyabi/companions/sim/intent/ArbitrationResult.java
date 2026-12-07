package com.miyabi.companions.sim.intent;

/**
 * Verdict de l'arbitre pour un ordre du gardien.
 *
 * <p>
 * Le type vit dans `sim.intent` et n'importe pas {@code AckCode} : le domaine ne doit pas dépendre
 * du protocole. C'est le handler réseau qui traduit ce verdict en code d'acquittement — un seul
 * endroit à modifier si un code change.
 * </p>
 */
public enum ArbitrationResult {

    /** L'ordre remplace l'intention courante. */
    ACCEPTED,

    /**
     * Un réflexe est en cours : l'ordre n'est pas installé maintenant. Il est mémorisé et
     * s'appliquera à la fin du réflexe, sauf si un ordre plus récent le remplace.
     */
    REFUSED_BUSY,

    /** L'ordre est inexploitable (type nul). */
    REFUSED_INVALID
}
