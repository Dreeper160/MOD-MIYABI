package com.miyabi.companions.sim.intent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;

import org.junit.Test;

import com.miyabi.companions.data.Personality;
import com.miyabi.companions.data.PersonalityTrait;

/**
 * Comportements du directeur : choix par besoin, personnalité, danger, hystérésis, déterminisme.
 */
public class IntentDirectorTest {

    private final IntentDirector director = new IntentDirector();

    private static Personality traits(int curiosity, int sociability, int independence) {
        int[] values = new int[9];
        Arrays.fill(values, 50);
        values[PersonalityTrait.CURIOSITY.ordinal()] = curiosity;
        values[PersonalityTrait.SOCIABILITY.ordinal()] = sociability;
        values[PersonalityTrait.INDEPENDENCE.ordinal()] = independence;
        return Personality.of(values);
    }

    private static DecisionInput input(double satiety, double energy, double attention, double safety,
        Personality personality, boolean danger, boolean night) {
        return new DecisionInput(satiety, energy, attention, safety, personality, 3.0D, danger, night);
    }

    @Test
    public void hungryCompanionChoosesToEat() {
        IntentDecision decision = director
            .decide(input(0.05D, 0.9D, 0.9D, 1.0D, traits(50, 50, 50), false, false), null);
        assertEquals(IntentKind.EAT, decision.getKind());
    }

    @Test
    public void tiredCompanionAtNightChoosesToRest() {
        IntentDecision decision = director.decide(input(0.8D, 0.1D, 0.9D, 1.0D, traits(50, 50, 50), false, true), null);
        assertEquals(IntentKind.REST, decision.getKind());
    }

    @Test
    public void dangerForcesFleeWithoutScoring() {
        IntentDecision decision = director.decide(input(1.0D, 1.0D, 1.0D, 1.0D, traits(50, 50, 50), true, false), null);
        assertEquals(IntentKind.FLEE, decision.getKind());
        assertEquals("danger", decision.getReason());
        assertNull(decision.getRunnerUp());
    }

    @Test
    public void curiousCompanionWanders() {
        IntentDecision decision = director
            .decide(input(0.8D, 0.9D, 0.3D, 1.0D, traits(90, 50, 50), false, false), null);
        assertEquals(IntentKind.WANDER, decision.getKind());
    }

    @Test
    public void reservedCompanionFollowsInstead() {
        IntentDecision decision = director
            .decide(input(0.8D, 0.9D, 0.3D, 1.0D, traits(10, 50, 50), false, false), null);
        assertEquals(IntentKind.FOLLOW, decision.getKind());
    }

    @Test
    public void twoPersonalitiesChooseDifferently() {
        DecisionInput sameNeeds = input(0.8D, 0.9D, 0.3D, 1.0D, traits(90, 50, 50), false, false);
        DecisionInput otherNeeds = input(0.8D, 0.9D, 0.3D, 1.0D, traits(10, 50, 50), false, false);
        assertNotEquals(
            director.decide(sameNeeds, null)
                .getKind(),
            director.decide(otherNeeds, null)
                .getKind());
    }

    @Test
    public void hysteresisKeepsACloseCurrentIntent() {
        DecisionInput close = input(0.8D, 0.9D, 0.3D, 1.0D, traits(50, 50, 50), false, false);
        IntentDecision decision = director.decide(close, IntentKind.FOLLOW);
        assertEquals(IntentKind.FOLLOW, decision.getKind());
        assertEquals("hysteresis", decision.getReason());
    }

    @Test
    public void aClearGapReplacesTheCurrentIntent() {
        DecisionInput close = input(0.8D, 0.9D, 0.3D, 1.0D, traits(50, 50, 50), false, false);
        IntentDecision decision = director.decide(close, IntentKind.STAY);
        assertEquals(IntentKind.WANDER, decision.getKind());
    }

    @Test
    public void decisionsAreDeterministic() {
        DecisionInput input = input(0.6D, 0.5D, 0.4D, 0.7D, traits(70, 30, 60), false, false);
        IntentDecision first = director.decide(input, null);
        IntentDecision second = director.decide(input, null);
        assertEquals(first.getKind(), second.getKind());
        assertEquals(first.getScore(), second.getScore(), 0.0D);
        assertEquals(first.getRunnerUp(), second.getRunnerUp());
    }

    @Test
    public void noOscillationOverOneThousandTicks() {
        DecisionInput input = input(0.8D, 0.9D, 0.3D, 1.0D, traits(50, 50, 50), false, false);
        IntentKind current = IntentKind.FOLLOW;
        int switches = 0;
        for (int tick = 0; tick < 1000; tick++) {
            IntentDecision decision = director.decide(input, current);
            if (decision.getKind() != current) {
                switches++;
            }
            current = decision.getKind();
        }
        assertEquals(0, switches);
    }
}
