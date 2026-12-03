package com.miyabi.companions.data;

/**
 * Trait de personnalité d'un compagnon.
 *
 * <p>
 * Les identifiants numériques sont persistés dans le tableau {@code personality} du schéma 2 et ne
 * doivent jamais être réordonnés ni réutilisés.
 * </p>
 */
public enum PersonalityTrait {

    /** Curiosité. */
    CURIOSITY(0),

    /** Discipline. */
    DISCIPLINE(1),

    /** Courage. */
    COURAGE(2),

    /** Intelligence. */
    INTELLIGENCE(3),

    /** Sociabilité. */
    SOCIABILITY(4),

    /** Affection. */
    AFFECTION(5),

    /** Patience. */
    PATIENCE(6),

    /** Motivation. */
    MOTIVATION(7),

    /** Indépendance. */
    INDEPENDENCE(8);

    /** Valeur minimale d'un trait. */
    public static final int MIN_VALUE = 0;

    /** Valeur maximale d'un trait. */
    public static final int MAX_VALUE = 100;

    private final int id;

    PersonalityTrait(int id) {
        this.id = id;
    }

    /** Identifiant stable utilisé dans le schéma persistant. */
    public int getId() {
        return this.id;
    }

    /**
     * Retourne le trait correspondant à l'identifiant.
     *
     * @return le trait, ou {@code null} si l'identifiant est inconnu
     */
    public static PersonalityTrait fromIdOrNull(int id) {
        for (PersonalityTrait trait : values()) {
            if (trait.id == id) {
                return trait;
            }
        }
        return null;
    }
}
