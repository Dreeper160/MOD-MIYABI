package com.miyabi.companions.data;

/**
 * Besoin suivi par un compagnon.
 *
 * <p>
 * Les identifiants numériques sont persistés et ne doivent jamais être réordonnés ni réutilisés. Ils
 * correspondent à l'ordre du schéma 2 : satiété, énergie, confort, attention, sécurité.
 * </p>
 */
public enum NeedType {

    /** Faim : restaurée par {@code FED}. */
    SATIETY(0),

    /** Fatigue et sommeil : restaurée par {@code SLEPT}. */
    ENERGY(1),

    /** Environnement et abri : restauré par {@code FED}, {@code SLEPT} et {@code INTERACTED}. */
    COMFORT(2),

    /** Lien social avec le propriétaire. */
    ATTENTION(3),

    /** Danger perçu : perdue par {@code DANGER}, récupérée lentement hors danger. */
    SAFETY(4);

    /** Valeur minimale d'un besoin : besoin critique. */
    public static final int MIN_VALUE = 0;

    /** Valeur maximale d'un besoin : besoin pleinement satisfait. */
    public static final int MAX_VALUE = 1000;

    /** Seuil sous lequel un besoin est considéré comme critique. */
    public static final int CRITICAL_THRESHOLD = 200;

    /** Seuil sous lequel un besoin déclenche une alerte. */
    public static final int ALERT_THRESHOLD = 350;

    private final int id;

    NeedType(int id) {
        this.id = id;
    }

    /** Identifiant stable utilisé dans le schéma persistant. */
    public int getId() {
        return this.id;
    }

    /**
     * Retourne le besoin correspondant à l'identifiant.
     *
     * @return le besoin, ou {@code null} si l'identifiant est inconnu
     */
    public static NeedType fromIdOrNull(int id) {
        for (NeedType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return null;
    }
}
