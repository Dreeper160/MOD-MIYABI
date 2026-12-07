package com.miyabi.companions.sim.intent;

import java.util.EnumMap;
import java.util.Map;

import com.miyabi.companions.data.PersonalityTrait;

/**
 * Choisit l'intention autonome d'un compagnon par fonction d'utilité.
 *
 * <p>
 * Le calcul est <b>pur</b> : aucun accès au monde, aucun aléatoire, aucune horloge. Deux appels avec
 * les mêmes entrées donnent exactement la même sortie, ce qui est la condition d'un test
 * reproductible et d'un comportement explicable.
 * </p>
 *
 * <p>
 * Le barème ci-dessous est une <b>première calibration</b> de Phase 4a, volontairement lisible
 * plutôt que fine : chaque score est une somme de termes entre 0 et 1. Il sera remplacé par les
 * poids mesurés en 4b, quand les besoins réels et les durées d'activité seront observés. Les tests
 * vérifient des <b>comportements</b> (faim → manger, nuit + fatigue → dormir, curiosité → flâner),
 * pas les décimales.
 * </p>
 *
 * <p>
 * Hystérésis : si l'intention courante est autonome et que son score est à moins de
 * {@value #HYSTERESIS_MARGIN} du meilleur, elle est conservée. C'est ce qui empêche le yo-yo entre
 * deux activités de scores presque égaux, sans introduire de mémoire supplémentaire.
 * </p>
 *
 * <p>
 * <b>Le directeur ne produit jamais de réflexe.</b> {@code FLEE} est installé par l'appelant via
 * {@code IntentArbiter.offerReflex}, avant toute notation : un danger ne se met pas en concurrence
 * avec une envie de flâner. C'est la traduction de la règle « réflexe, ordre, autonomie » de
 * {@code ARCHITECTURE.md} §5.2.
 * </p>
 */
public final class IntentDirector {

    /** Écart minimal pour remplacer une intention autonome en cours. */
    public static final double HYSTERESIS_MARGIN = 0.10D;

    /**
     * Décide de l'intention autonome.
     *
     * @param input   entrées bornées, jamais {@code null}
     * @param current intention courante, ou {@code null}
     * @return la décision avec sa trace (intention retenue, score, second)
     */
    public IntentDecision decide(DecisionInput input, IntentKind current) {
        if (input == null) {
            throw new IllegalArgumentException("input must not be null");
        }

        Map<IntentKind, Double> scores = new EnumMap<>(IntentKind.class);
        scores.put(IntentKind.EAT, scoreEat(input));
        scores.put(IntentKind.REST, scoreRest(input));
        scores.put(IntentKind.FOLLOW, scoreFollow(input));
        scores.put(IntentKind.STAY, scoreStay(input));
        scores.put(IntentKind.WANDER, scoreWander(input));
        scores.put(IntentKind.IDLE, 0.25D);

        IntentKind best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Map.Entry<IntentKind, Double> entry : scores.entrySet()) {
            // Comparaison stricte : à score égal, l'ordre de l'énumération tranche. Déterministe.
            if (entry.getValue() > bestScore) {
                best = entry.getKey();
                bestScore = entry.getValue();
            }
        }

        IntentKind chosen = best;
        double chosenScore = bestScore;
        String reason = "meilleur score";

        if (current != null && current.isAutonomous() && scores.containsKey(current)) {
            double currentScore = scores.get(current);
            if (currentScore >= bestScore - HYSTERESIS_MARGIN) {
                chosen = current;
                chosenScore = currentScore;
                reason = "hysteresis";
            }
        }

        IntentKind runnerUp = null;
        double runnerUpScore = 0.0D;
        for (Map.Entry<IntentKind, Double> entry : scores.entrySet()) {
            if (entry.getKey() == chosen) {
                continue;
            }
            if (entry.getValue() > runnerUpScore) {
                runnerUp = entry.getKey();
                runnerUpScore = entry.getValue();
            }
        }

        return new IntentDecision(chosen, chosenScore, runnerUp, runnerUpScore, reason);
    }

    private static double scoreEat(DecisionInput input) {
        return 0.10D + 0.90D * (1.0D - input.getSatiety());
    }

    private static double scoreRest(DecisionInput input) {
        double score = 0.05D + 0.75D * (1.0D - input.getEnergy());
        return input.isNight() ? score + 0.15D : score;
    }

    private static double scoreFollow(DecisionInput input) {
        return 0.15D + 0.45D * (1.0D - input.getAttention())
            + 0.20D * input.trait(PersonalityTrait.SOCIABILITY)
            - 0.10D * input.trait(PersonalityTrait.INDEPENDENCE);
    }

    private static double scoreStay(DecisionInput input) {
        return 0.15D + 0.20D * input.trait(PersonalityTrait.INDEPENDENCE) + 0.10D * input.getEnergy();
    }

    private static double scoreWander(DecisionInput input) {
        return 0.15D + 0.45D * input.trait(PersonalityTrait.CURIOSITY)
            + 0.20D * input.getEnergy()
            - 0.15D * (1.0D - input.getSafety());
    }
}
