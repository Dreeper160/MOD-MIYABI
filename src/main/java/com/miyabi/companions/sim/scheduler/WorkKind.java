package com.miyabi.companions.sim.scheduler;

/**
 * Type de travail ordonnançable.
 *
 * <p>
 * Chaque type porte son <b>pire cas déclaré</b>, en microsecondes. Cette valeur n'est pas une
 * mesure : c'est une borne de conception qui sert à deux choses — l'admission (on n'entame pas un
 * travail dont le coût estimé ne tient pas dans le budget restant) et la quarantaine (un travail
 * qui la dépasse deux fois est écarté jusqu'à investigation).
 * </p>
 *
 * <p>
 * Les valeurs sont volontairement larges : une passe de besoins sur un profil est un calcul pur en
 * O(1), une passe d'émotions l'est aussi. Un dépassement du double signale un défaut, pas une
 * charge normale.
 * </p>
 */
public enum WorkKind {

    /** Passe de besoins d'un profil : événements, décroissance, restauration passive. */
    NEEDS("besoins", 60L),

    /** Passe d'émotions d'un profil : intensités, valence, humeur dominante. */
    EMOTIONS("émotions", 40L),

    /**
     * Réévaluation de l'intention autonome d'un profil, proposée ensuite à l'arbitre.
     *
     * <p>
     * La décision ne balaie plus les entités : le danger est détecté par le senseur dédié
     * ({@code DangerSensor}) et lu sous forme de snapshot. La borne de 200 µs est conservée par
     * prudence jusqu'à une nouvelle mesure ; elle n'est plus justifiée par un parcours du monde.
     * </p>
     */
    DECISION("décision", 200L);

    private final String label;
    private final long worstCaseMicros;

    WorkKind(String label, long worstCaseMicros) {
        this.label = label;
        this.worstCaseMicros = worstCaseMicros;
    }

    /** Nom lisible pour les commandes de diagnostic. */
    public String label() {
        return this.label;
    }

    /** Pire cas déclaré, en microsecondes. */
    public long worstCaseMicros() {
        return this.worstCaseMicros;
    }

    /** Seuil de quarantaine : deux fois le pire cas déclaré. */
    public long quarantineThresholdMicros() {
        return this.worstCaseMicros * 2L;
    }
}
