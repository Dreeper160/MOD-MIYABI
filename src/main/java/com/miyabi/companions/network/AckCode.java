package com.miyabi.companions.network;

/**
 * Codes de résultat d'un ordre, transportés par {@link MessageAck}.
 *
 * <p>
 * Le contrat est simple : <b>un ordre reçoit toujours exactement un code</b>, jamais un silence
 * (critère V4-02). Un code inconnu reçu du réseau ne doit jamais faire échouer le décodage : il est
 * converti en {@link #INVALID}.
 * </p>
 *
 * <p>
 * Les valeurs numériques sont stables et font partie du protocole : ne pas les réordonner, ne pas
 * en réutiliser une. Un nouveau code s'ajoute à la fin.
 * </p>
 */
public enum AckCode {

    /** Ordre accepté et transmis au comportement. */
    OK(0),

    /** Le demandeur n'est pas le propriétaire du compagnon. */
    NOT_OWNER(1),

    /** Aucun compagnon chargé ne porte cet UUID de profil. */
    NOT_FOUND(2),

    /** Compagnon dans une autre dimension, ou au-delà de la distance maximale. */
    OUT_OF_RANGE(3),

    /** La cible demandée se trouve dans un chunk non chargé. */
    UNLOADED(4),

    /** Trop tôt après le dernier ordre sur ce compagnon. */
    COOLDOWN(5),

    /** Trop d'ordres envoyés par ce joueur (token bucket). */
    LIMIT_REACHED(6),

    /** Paquet endommagé, UUID nul, type d'ordre inconnu ou coordonnées hors bornes. */
    INVALID(7),

    /** Le compagnon est déjà occupé par une action non interruptible. */
    BUSY(8),

    /** Refus administratif explicite (permissions, configuration). */
    DENIED(9);

    private final byte id;

    AckCode(int id) {
        this.id = (byte) id;
    }

    /** Identifiant transmis sur le réseau. */
    public byte getId() {
        return this.id;
    }

    /**
     * Convertit un identifiant reçu du réseau.
     *
     * <p>
     * Ne lève jamais d'exception : une valeur inconnue devient {@link #INVALID}, ce qui permet de
     * répondre proprement au demandeur au lieu de couper la connexion.
     * </p>
     */
    public static AckCode fromId(int id) {
        for (AckCode code : values()) {
            if (code.id == (byte) id) {
                return code;
            }
        }
        return INVALID;
    }
}
