package com.solochef.app.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;
import java.util.Map;

/**
 * An ingredient, as defined in IDEA.md section 4.
 *
 * <p>Names are localised once, here. Recipes reference ingredients by {@link #id}, so a
 * translation is written a single time and every recipe that uses the ingredient gets it.
 *
 * <p>France appears only as {@link #packages}: price and availability, never names.
 */
@Entity(tableName = "ingredients")
public class IngredientEntity {

    @PrimaryKey
    @NonNull
    public String id = "";

    /** Localised. English required. */
    public Map<String, String> name;

    /** Key into {@link com.solochef.app.domain.Aisle}. Drives the shopping-list grouping. */
    public String aisle;

    /**
     * Something you are assumed to already own. v0.1 stores the flag but buys everything;
     * subtracting the pantry from the list is v0.2 (IDEA.md section 7, step 3).
     */
    public boolean pantryStaple;

    /** How the thing is sold here. Used for package rounding and the euro total in v0.2. */
    public List<PackageOption> packages;

    /**
     * Optional hint showing what a local supermarket prints on the shelf, for things that are
     * genuinely hard to find. Off by default and shown only on the shopping list; it is not part
     * of the app's language (IDEA.md section 2).
     */
    public Map<String, String> localStoreName;

    /**
     * Localised. Honest notes about the ingredient, e.g. that a 400 g can drains to 240 g.
     * Shown on the shopping list, where it is the thing that stops you buying wrong.
     */
    public Map<String, String> note;
}
