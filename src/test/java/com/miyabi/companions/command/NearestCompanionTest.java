package com.miyabi.companions.command;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Règle de sélection du compagnon le plus proche : limite inclusive, égalité stable, valeurs
 * aberrantes ignorées.
 */
public class NearestCompanionTest {

    /** 48 blocs au carré, comme {@code MessageCompanionCommand.MAX_COMMAND_DISTANCE}. */
    private static final double MAX_SQ = 48.0D * 48.0D;

    @Test
    public void emptyListHasNoNearest() {
        assertEquals(-1, NearestCompanion.indexOfNearest(new double[0], MAX_SQ));
    }

    @Test
    public void singleCandidateInsideRangeIsChosen() {
        assertEquals(0, NearestCompanion.indexOfNearest(new double[] { 4.0D }, MAX_SQ));
    }

    @Test
    public void closestOfSeveralIsChosen() {
        double[] distancesSq = { 900.0D, 25.0D, 400.0D };

        assertEquals(1, NearestCompanion.indexOfNearest(distancesSq, MAX_SQ));
    }

    @Test
    public void candidatesOutOfRangeAreIgnored() {
        assertEquals(-1, NearestCompanion.indexOfNearest(new double[] { MAX_SQ + 1.0D, 5000.0D }, MAX_SQ));
        assertEquals(1, NearestCompanion.indexOfNearest(new double[] { 5000.0D, 25.0D }, MAX_SQ));
    }

    @Test
    public void rangeBoundaryIsInclusive() {
        // Le serveur accepte distanceSq <= max^2 : la sélection doit accepter la même borne.
        assertEquals(0, NearestCompanion.indexOfNearest(new double[] { MAX_SQ }, MAX_SQ));
    }

    @Test
    public void tieKeepsTheFirstCandidate() {
        assertEquals(0, NearestCompanion.indexOfNearest(new double[] { 100.0D, 100.0D }, MAX_SQ));
    }

    @Test
    public void nanAndNegativeDistancesAreIgnored() {
        double nan = Double.NaN;

        assertEquals(-1, NearestCompanion.indexOfNearest(new double[] { nan, -1.0D }, MAX_SQ));
        assertEquals(1, NearestCompanion.indexOfNearest(new double[] { nan, 9.0D }, MAX_SQ));
    }

    @Test
    public void nearestCandidateWinsEvenWhenTheFirstIsInvalid() {
        assertEquals(2, NearestCompanion.indexOfNearest(new double[] { Double.NaN, MAX_SQ + 1.0D, 1.0D }, MAX_SQ));
    }
}
