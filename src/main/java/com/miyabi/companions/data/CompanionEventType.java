package com.miyabi.companions.data;

/**
 * Événement de domaine pouvant affecter un compagnon.
 *
 * <p>
 * Les identifiants numériques sont persistants et ne doivent jamais être réordonnés ni réutilisés.
 * Ils sont indépendants de Minecraft : le bus, les émotions et la table de restauration s'appuient
 * sur ces valeurs pures.
 * </p>
 */
public enum CompanionEventType {

    /** Interaction avec le propriétaire. */
    INTERACTED(0),

    /** Nourrissage. */
    FED(1),

    /** Sommeil. */
    SLEPT(2),

    /** Tâche terminée. */
    TASK_DONE(3),

    /** Tâche échouée. */
    TASK_FAILED(4),

    /** Danger perçu. */
    DANGER(5),

    /** Socialisation. */
    SOCIALIZED(6),

    /** Attention insuffisante pendant trop longtemps. */
    IGNORED_LONG_TIME(7),

    /** Retour au foyer. */
    RETURNED_HOME(8);

    private final int id;

    CompanionEventType(int id) {
        this.id = id;
    }

    /** Identifiant stable utilisé par le bus et les tables d'effets. */
    public int getId() {
        return this.id;
    }

    /**
     * Retourne l'événement correspondant à l'identifiant.
     *
     * @return l'événement, ou {@code null} si l'identifiant est inconnu
     */
    public static CompanionEventType fromIdOrNull(int id) {
        for (CompanionEventType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return null;
    }
}
