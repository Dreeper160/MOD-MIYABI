package com.miyabi.companions.sim.intent;

import com.miyabi.companions.data.Personality;
import com.miyabi.companions.data.PersonalityTrait;

/**
 * Entrées d'une décision : profil, position relative, contexte immédiat.
 *
 * <p>
 * Aucune référence au monde : le directeur ne doit jamais appeler {@code getBlock}. Tout ce dont il
 * a besoin est aplati ici, en nombres bornés, ce qui rend une décision reproductible et testable
 * sans serveur. C'est la traduction de l'exigence « décision = aucun accès monde »
 * (`ARCHITECTURE.md` §5.2, item 43 du plan).
 * </p>
 *
 * <p>
 * Le danger n'y figure pas : c'est un <b>réflexe</b>, traité avant la fonction d'utilité et installé
 * par {@code offerReflex}. Un booléen ici aurait laissé croire que le directeur arbitre les
 * réflexes, alors qu'il ne note que les intentions autonomes.
 * </p>
 */
public final class DecisionInput {

    private final double satiety;
    private final double energy;
    private final double attention;
    private final double safety;
    private final Personality personality;
    private final double ownerDistance;
    private final boolean night;

    /**
     * @param satiety       satisfaction de la faim, 0 (affamé) à 1 (rassasié)
     * @param energy        énergie, 0 (épuisé) à 1 (reposé)
     * @param attention     lien social, 0 (délaissé) à 1 (comblé)
     * @param safety        sécurité perçue, 0 (en danger) à 1 (serein)
     * @param personality   personnalité du profil, jamais {@code null}
     * @param ownerDistance distance au gardien en blocs (valeur négative ramenée à 0)
     * @param night         vrai s'il fait nuit dans le monde du compagnon
     */
    public DecisionInput(double satiety, double energy, double attention, double safety, Personality personality,
        double ownerDistance, boolean night) {
        if (personality == null) {
            throw new IllegalArgumentException("personality must not be null");
        }
        this.satiety = clamp01(satiety);
        this.energy = clamp01(energy);
        this.attention = clamp01(attention);
        this.safety = clamp01(safety);
        this.personality = personality;
        this.ownerDistance = Math.max(0.0D, ownerDistance);
        this.night = night;
    }

    public double getSatiety() {
        return this.satiety;
    }

    public double getEnergy() {
        return this.energy;
    }

    public double getAttention() {
        return this.attention;
    }

    public double getSafety() {
        return this.safety;
    }

    public Personality getPersonality() {
        return this.personality;
    }

    /** Valeur d'un trait, ramenée dans l'intervalle 0–1. */
    public double trait(PersonalityTrait trait) {
        return this.personality.get(trait) / 100.0D;
    }

    public double getOwnerDistance() {
        return this.ownerDistance;
    }

    public boolean isNight() {
        return this.night;
    }

    private static double clamp01(double value) {
        if (value < 0.0D) {
            return 0.0D;
        }
        return value > 1.0D ? 1.0D : value;
    }
}
