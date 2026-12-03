package com.miyabi.companions.data;

/**
 * Émotion suivie par un compagnon.
 *
 * <p>
 * Les identifiants numériques sont persistés et ne doivent jamais être réordonnés ni réutilisés. Le
 * tableau d'humeur du schéma 2 contient d'abord la valence et l'arousal, puis les huit intensités
 * dans l'ordre de cette énumération.
 * </p>
 */
public enum EmotionType {

    /** Joie. */
    JOY(0),

    /** Tristesse. */
    SADNESS(1),

    /** Curiosité. */
    CURIOSITY(2),

    /** Peur. */
    FEAR(3),

    /** Frustration. */
    FRUSTRATION(4),

    /** Excitation. */
    EXCITEMENT(5),

    /** Calme. */
    CALM(6),

    /** Fierté. */
    PRIDE(7);

    /** Intensité minimale d'une émotion. */
    public static final int MIN_INTENSITY = 0;

    /** Intensité maximale d'une émotion. */
    public static final int MAX_INTENSITY = 100;

    /** Valence minimale. */
    public static final int MIN_VALENCE = -100;

    /** Valence maximale. */
    public static final int MAX_VALENCE = 100;

    /** Arousal minimal. */
    public static final int MIN_AROUSAL = 0;

    /** Arousal maximal. */
    public static final int MAX_AROUSAL = 100;

    /** Longueur du tableau d'humeur persisté : valence, arousal et huit émotions. */
    public static final int MOOD_LENGTH = 10;

    /** Indice de la valence dans le tableau d'humeur. */
    public static final int VALENCE_INDEX = 0;

    /** Indice de l'arousal dans le tableau d'humeur. */
    public static final int AROUSAL_INDEX = 1;

    /** Indice de la première émotion dans le tableau d'humeur. */
    public static final int EMOTION_INDEX_OFFSET = 2;

    private final int id;

    EmotionType(int id) {
        this.id = id;
    }

    /** Identifiant stable utilisé dans le schéma persistant. */
    public int getId() {
        return this.id;
    }

    /** Indice de cette émotion dans le tableau d'humeur persisté. */
    public int getMoodIndex() {
        return EMOTION_INDEX_OFFSET + ordinal();
    }

    /**
     * Retourne l'émotion correspondant à l'identifiant.
     *
     * @return l'émotion, ou {@code null} si l'identifiant est inconnu
     */
    public static EmotionType fromIdOrNull(int id) {
        for (EmotionType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return null;
    }
}
