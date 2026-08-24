package com.solochef.app.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;
import java.util.Map;

/**
 * A recipe, as defined in IDEA.md section 4.
 *
 * <p>One class serves as both the Gson shape for {@code assets/recipes.json} and the Room row.
 * That is deliberate: recipes are authored as content and shipped as data, so keeping a single
 * declaration means a new field is added in one place rather than three. Room ignores what it
 * does not understand about the collection fields; those go through
 * {@link com.solochef.app.data.Converters}.
 *
 * <p>Quantities in {@link #ingredients} are always for <em>one</em> person.
 */
@Entity(tableName = "recipes")
public class RecipeEntity {

    @PrimaryKey
    @NonNull
    public String id = "";

    /** Localised. English required, everything else optional (IDEA.md section 2). */
    public Map<String, String> name;

    /** Free text, e.g. "spanish", "japanese". Becomes a browse filter in v0.5. */
    public String cuisine;

    /** 0 none, 1 mild, 2 medium, 3 hot. A first-class field, not a tag (IDEA.md section 6). */
    public int heat;

    /**
     * True when the chilli goes in at the end or is served on the side, so the dish stays
     * visible above the user's heat limit and can honestly be marked "can be made mild".
     */
    public boolean heatAdjustable;

    /** Minutes of hands-on work. This is the number that decides whether you cook or order in. */
    public int activeMinutes;

    /** Wall-clock minutes including anything passive, such as an oven or a pot of water. */
    public int totalMinutes;

    /** Soaking, marinating or defrosting. Drives the night-before reminder in v0.3. */
    public int prepAheadMinutes;

    /** Localised. What to actually do the night before, e.g. "Take the cod out of the freezer". */
    public Map<String, String> prepAheadNote;

    /** Approximate, and labelled as approximate wherever it is shown. */
    public double costEurPerServing;

    /** Whether cooking extra portions is worth it. The planner leans on this in v0.5. */
    public boolean batchFriendly;

    /** How many days the cooked dish keeps. 0 means eat it now. */
    public int keepsDays;

    public List<String> tags;

    /** Ingredient lines, per person. */
    public List<RecipeLine> ingredients;

    /** Localised, list-valued: language tag to ordered steps. */
    public Map<String, List<String>> steps;

    /** Localised. An honest word about what the leftovers are actually like. */
    public Map<String, String> leftoverNote;
}
