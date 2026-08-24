package com.solochef.app.domain;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * IDEA.md section 5 calls scaling "the part everyone gets wrong", so it is the part with tests.
 */
public class ScalingTest {

    private static final double EPSILON = 1e-9;

    @Test
    public void linearScalesWithServings() {
        assertEquals(200, Scaling.scale(200, Scaling.LINEAR, 1), EPSILON);
        assertEquals(400, Scaling.scale(200, Scaling.LINEAR, 2), EPSILON);
        assertEquals(800, Scaling.scale(200, Scaling.LINEAR, 4), EPSILON);
    }

    @Test
    public void unknownScalingClassIsTreatedAsLinear() {
        // Safe default: linear never under-buys, and a typo in the JSON should not silently
        // halve an ingredient.
        assertEquals(400, Scaling.scale(200, "not-a-class", 2), EPSILON);
    }

    @Test
    public void zeroServingsProducesNothing() {
        assertEquals(0, Scaling.scale(200, Scaling.LINEAR, 0), EPSILON);
    }

    @Test
    public void aromaticsGrowMoreSlowlyThanServings() {
        assertEquals(2, Scaling.scale(2, Scaling.SUBLINEAR, 1), EPSILON);
        assertEquals(4, Scaling.scale(2, Scaling.SUBLINEAR, 2), EPSILON);
        // The whole point: four servings need six cloves, not eight.
        assertEquals(6, Scaling.scale(2, Scaling.SUBLINEAR, 4), EPSILON);
    }

    @Test
    public void spicesHoldUntilFourServingsThenDouble() {
        assertEquals(1, Scaling.scale(1, Scaling.FIXED, 1), EPSILON);
        assertEquals(1, Scaling.scale(1, Scaling.FIXED, 3), EPSILON);
        assertEquals(2, Scaling.scale(1, Scaling.FIXED, 4), EPSILON);
        assertEquals(2, Scaling.scale(1, Scaling.FIXED, 8), EPSILON);
    }

    @Test
    public void countablesRoundUp() {
        assertEquals(2, Scaling.roundToReality(1.6, "unit"), EPSILON);
        assertEquals(3, Scaling.roundToReality(3.0, "clove"), EPSILON);
    }

    @Test
    public void weighedAmountsRoundToNearestTwentyFive() {
        assertEquals(275, Scaling.roundToReality(263, "g"), EPSILON);
        assertEquals(250, Scaling.roundToReality(260, "g"), EPSILON);
    }

    @Test
    public void aSmallWeighedAmountNeverRoundsAwayToNothing() {
        // A 10 g bunch of parsley must still appear on the list.
        assertEquals(25, Scaling.roundToReality(10, "g"), EPSILON);
        assertEquals(0, Scaling.roundToReality(0, "g"), EPSILON);
    }

    @Test
    public void spoonsRoundToQuarters() {
        assertEquals(0.5, Scaling.roundToReality(0.4, "tsp"), EPSILON);
        assertEquals(0.25, Scaling.roundToReality(0.1, "tsp"), EPSILON);
    }

    @Test
    public void unknownUnitsAreLeftAlone() {
        // Better an odd-looking number than one mangled by a rule not written for it.
        assertEquals(3.7, Scaling.roundToReality(3.7, "pinch"), EPSILON);
    }

    @Test
    public void formatDropsTrailingZeroesWithoutFakingPrecision() {
        assertEquals("2", Scaling.format(2.0));
        assertEquals("275", Scaling.format(275));
        assertEquals("0.5", Scaling.format(0.5));
        assertEquals("0.25", Scaling.format(0.25));
    }
}
