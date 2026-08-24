package com.solochef.app.domain;

/**
 * Serving scaling and quantity rounding (IDEA.md section 5).
 *
 * <p>Multiplying every quantity by N produces nonsense: four servings of a dish do not need four
 * times the garlic and certainly not four times the base oil. Every recipe line therefore
 * declares a scaling class.
 *
 * <table>
 *   <tr><th>class</th><th>behaviour</th><th>examples</th></tr>
 *   <tr><td>linear</td><td>qty * N</td><td>meat, fish, rice, pasta, pulses, vegetables</td></tr>
 *   <tr><td>sublinear</td><td>ceil(qty * N^0.75)</td><td>garlic, onion, chilli, ginger</td></tr>
 *   <tr><td>fixed</td><td>unchanged until N &gt;= 4, then doubled</td><td>spices, oil, vinegar</td></tr>
 * </table>
 */
public final class Scaling {

    public static final String LINEAR = "linear";
    public static final String SUBLINEAR = "sublinear";
    public static final String FIXED = "fixed";

    /** Units you buy as whole things, so a fractional amount is meaningless. */
    private static final String UNIT_PIECE = "unit";
    private static final String UNIT_CLOVE = "clove";

    /** Weighed and measured units, rounded to something a kitchen scale can show. */
    private static final String UNIT_GRAM = "g";
    private static final String UNIT_MILLILITRE = "ml";

    /** Spoon measures. Rounded to quarters, because "0.37 tsp" is fake precision. */
    private static final String UNIT_TEASPOON = "tsp";

    private static final double WEIGHED_STEP = 25.0;
    private static final double SPOON_STEP = 0.25;

    private Scaling() {
    }

    /**
     * Scales one recipe quantity from its per-person value to {@code servings} people.
     *
     * <p>The result is deliberately <em>not</em> rounded: rounding belongs at the end of the
     * pipeline, once quantities from several recipes have been added together
     * (see {@link #roundToReality}). Rounding here and again after aggregation would compound
     * the error.
     *
     * @param scaling one of {@link #LINEAR}, {@link #SUBLINEAR}, {@link #FIXED}; anything
     *                unrecognised is treated as linear, which is the safe default because it
     *                never under-buys.
     */
    public static double scale(double qty, String scaling, int servings) {
        if (servings <= 0) {
            return 0;
        }
        if (SUBLINEAR.equals(scaling)) {
            // Aromatics grow, but nothing like 1:1. Ceil because you cannot buy 1.7 cloves.
            return Math.ceil(qty * Math.pow(servings, 0.75));
        }
        if (FIXED.equals(scaling)) {
            // One pan of four servings needs the same teaspoon of paprika as one of two.
            // Past four you are cooking a different-sized dish, so the seasoning doubles.
            return servings >= 4 ? qty * 2 : qty;
        }
        return qty * servings;
    }

    /**
     * Rounds an aggregated quantity to something a person can actually measure or buy.
     *
     * <p>Nobody buys 1.6 eggs or weighs 263 g of chickpeas. Countable things round up, weighed
     * things round to the nearest 25 g or ml, spoons round to the nearest quarter.
     *
     * <p>Rounding up is the only safe direction for countables: half a clove of garlic is not
     * purchasable and under-buying is what sends you back to the shop. Weighed amounts round to
     * nearest rather than up, since 5 g either way changes nothing in the pan, but they never
     * round down to zero.
     *
     * <p>The shopping list rounds a second time, to package sizes, in v0.2 (IDEA.md section 7,
     * step 4). This is the human-readable amount, not the buyable one.
     */
    public static double roundToReality(double qty, String unit) {
        if (qty <= 0) {
            return 0;
        }
        if (UNIT_PIECE.equals(unit) || UNIT_CLOVE.equals(unit)) {
            return Math.ceil(qty);
        }
        if (UNIT_GRAM.equals(unit) || UNIT_MILLILITRE.equals(unit)) {
            double rounded = Math.round(qty / WEIGHED_STEP) * WEIGHED_STEP;
            // A 10 g bunch of parsley must not round away to nothing.
            return rounded < WEIGHED_STEP ? WEIGHED_STEP : rounded;
        }
        if (UNIT_TEASPOON.equals(unit)) {
            double rounded = Math.round(qty / SPOON_STEP) * SPOON_STEP;
            return rounded < SPOON_STEP ? SPOON_STEP : rounded;
        }
        // An unknown unit is left alone rather than mangled by a rule that was not written
        // for it. Formatting still trims the trailing zeros.
        return qty;
    }

    /**
     * Formats a quantity for display: no trailing {@code .0}, at most two decimals.
     * Kept here next to the rounding rules so the two stay consistent.
     */
    public static String format(double qty) {
        if (Math.abs(qty - Math.rint(qty)) < 0.001) {
            return String.valueOf((long) Math.rint(qty));
        }
        String s = String.format(java.util.Locale.US, "%.2f", qty);
        // Trim a single trailing zero, so 0.50 reads as 0.5 but 0.25 is untouched.
        if (s.endsWith("0")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
