package com.miyabi.companions.sim.scheduler;

/**
 * Niveau de simulation d'un compagnon.
 *
 * <p>
 * Les intervalles sont ceux de {@code PERFORMANCE.md} §4 : les besoins restent à 20 ticks dans
 * {@link #FULL} et {@link #NEAR} (intégration par {@code dt}, donc même résultat), les émotions
 * ralentissent à 40 ticks en {@code NEAR}, les décisions passent à 100 ticks. {@code NEAR} n'a
 * <b>pas de rayon propre</b> : c'est le niveau de tout compagnon chargé au-delà du rayon
 * {@code FULL}. {@link #DORMANT}
 * n'exécute rien : le profil reste en mémoire, la tâche en cours est terminée proprement par
 * l'appelant.
 * </p>
 *
 * <p>
 * Un intervalle nul signifie « jamais dû » ; il n'est jamais utilisé pour diviser.
 * </p>
 */
public enum LodTier {

    /** Proche d'un joueur : tout tourne. */
    FULL(20, 20, 20),

    /** Chunk chargé mais joueur éloigné : besoins identiques, émotions et décisions ralenties. */
    NEAR(20, 40, 100),

    /** Aucune entité chargée : rien ne tourne, le profil attend en mémoire. */
    DORMANT(0, 0, 0);

    private final int needsIntervalTicks;
    private final int emotionIntervalTicks;
    private final int decisionIntervalTicks;

    LodTier(int needsIntervalTicks, int emotionIntervalTicks, int decisionIntervalTicks) {
        this.needsIntervalTicks = needsIntervalTicks;
        this.emotionIntervalTicks = emotionIntervalTicks;
        this.decisionIntervalTicks = decisionIntervalTicks;
    }

    /** Intervalle de passe des besoins, en ticks ; 0 = jamais. */
    public int needsIntervalTicks() {
        return this.needsIntervalTicks;
    }

    /** Intervalle de passe des émotions, en ticks ; 0 = jamais. */
    public int emotionIntervalTicks() {
        return this.emotionIntervalTicks;
    }

    /** Intervalle de réévaluation de l'intention, en ticks ; 0 = jamais. */
    public int decisionIntervalTicks() {
        return this.decisionIntervalTicks;
    }

    /** Intervalle applicable à un type de travail, en ticks ; 0 = jamais. */
    public int intervalTicks(WorkKind kind) {
        switch (kind) {
            case NEEDS:
                return this.needsIntervalTicks;
            case EMOTIONS:
                return this.emotionIntervalTicks;
            case DECISION:
                return this.decisionIntervalTicks;
            default:
                return 0;
        }
    }

    /** Vrai si ce niveau exécute au moins un travail. */
    public boolean isActive() {
        return this != DORMANT;
    }

    /**
     * Choisit un niveau à partir d'une distance au carré et des deux rayons de référence.
     *
     * <p>
     * Le carré évite une racine carrée par compagnon et par passe.
     * </p>
     *
     * <p>
     * <b>Cette méthode ne renvoie jamais {@link #DORMANT}.</b> Un compagnon chargé continue de
     * vieillir : ses besoins s'intègrent par {@code dt}, à 20 ticks en {@code FULL} comme en
     * {@code NEAR}. Un {@code DORMANT} choisi sur la distance gèlerait la satiété d'un compagnon
     * simplement éloigné, puis la ferait chuter d'un coup à son retour — exactement le « tick
     * fantôme » que la conception refuse. {@code DORMANT} est décidé par l'appelant, quand aucune
     * entité n'est chargée.
     * </p>
     *
     * @param distanceSq   distance au carré au joueur le plus proche
     * @param fullDistance rayon dans lequel on reste {@code FULL}
     */
    public static LodTier forDistanceSq(double distanceSq, double fullDistance) {
        if (distanceSq <= fullDistance * fullDistance) {
            return FULL;
        }
        return NEAR;
    }
}
