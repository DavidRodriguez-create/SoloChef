package com.solochef.app.data.entity;

/**
 * A way this ingredient is actually sold: the France layer of the data model
 * (IDEA.md section 2).
 *
 * <p>This is the <em>only</em> place a country leaks into the app, and it carries no names, just
 * a size, a price and a shop. Moving country means swapping the package data on the ingredient
 * file; nothing else in the app changes.
 *
 * <p>v0.1 stores this but does not use it. Rounding a needed quantity up to a whole package, and
 * totalling the euros, is v0.2 (IDEA.md section 7, step 4 and 6).
 */
public class PackageOption {

    /** Package size in {@link #unit}, e.g. a 400 g can. */
    public double size;

    public String unit;

    /** Approximate shelf price. Deliberately approximate: the ranking matters, not the cent. */
    public double priceEur;

    /** Where this price was seen, e.g. "Lidl". Free text, not an enum. */
    public String store;
}
