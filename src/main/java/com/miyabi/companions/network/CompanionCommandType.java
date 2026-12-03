package com.miyabi.companions.network;

import com.miyabi.companions.sim.intent.IntentKind;

/**
 * Ordres qu'un joueur peut donner à son compagnon (Phase 4a).
 *
 * <p>
 * Six ordres seulement : suivre, rester, venir, rentrer, se reposer, flâner. {@code manger} et
 * {@code fuir} ne sont volontairement <b>pas</b> ici : ce sont des comportements autonomes, pas des
 * ordres (décision D-P4-4).
 * </p>
 *
 * <p>
 * Un identifiant inconnu reçu du réseau donne {@code null} : le validateur le transforme en
 * {@link AckCode#INVALID}. Encore une fois, aucune exception sur une donnée venue du client.
 * </p>
 */
public enum CompanionCommandType {

    /** Suivre le gardien. */
    FOLLOW(0),

    /** Rester sur place, à l'endroit courant. */
    STAY(1),

    /** Rejoindre le gardien. */
    COME(2),

    /** Rentrer au foyer enregistré dans le profil. */
    GO_HOME(3),

    /** Se reposer (assis ou endormi selon l'heure et l'énergie). */
    REST(4),

    /** Flâner autour du point d'ancrage. */
    WANDER(5);

    private final byte id;

    CompanionCommandType(int id) {
        this.id = (byte) id;
    }

    /** Identifiant transmis sur le réseau. */
    public byte getId() {
        return this.id;
    }

    /**
     * Intention correspondante, telle qu'installée par l'arbitre.
     *
     * <p>
     * La correspondance vit ici, dans le paquet réseau, et non dans `sim.intent` : le domaine ne
     * doit pas dépendre du protocole. Un ordre donne toujours une intention de niveau
     * {@link com.miyabi.companions.sim.intent.IntentPriority#ORDER ORDER}.
     * </p>
     */
    public IntentKind toIntent() {
        switch (this) {
            case FOLLOW:
                return IntentKind.ORDER_FOLLOW;
            case STAY:
                return IntentKind.ORDER_STAY;
            case COME:
                return IntentKind.ORDER_COME;
            case GO_HOME:
                return IntentKind.ORDER_GO_HOME;
            case REST:
                return IntentKind.ORDER_REST;
            case WANDER:
                return IntentKind.ORDER_WANDER;
            default:
                throw new IllegalStateException("Ordre sans intention : " + this);
        }
    }

    /** Convertit un identifiant reçu, ou {@code null} si la valeur n'existe pas. */
    public static CompanionCommandType fromId(int id) {
        for (CompanionCommandType type : values()) {
            if (type.id == (byte) id) {
                return type;
            }
        }
        return null;
    }
}
