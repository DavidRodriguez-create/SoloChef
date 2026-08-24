package com.solochef.app.data.entity;

/**
 * One ingredient line of a recipe, always expressed <em>for one person</em>
 * (IDEA.md section 4).
 *
 * <p>Plain POJO rather than a Room entity: recipe lines are never queried on their own, so they
 * are stored as a JSON blob on {@link RecipeEntity} via
 * {@link com.solochef.app.data.Converters}. Field names are the JSON keys, since Gson reads
 * this class straight out of {@code assets/recipes.json}.
 */
public class RecipeLine {

    /** Foreign key into {@code ingredients.json} / {@link IngredientEntity#id}. */
    public String item;

    /** Quantity for a single serving. */
    public double qty;

    /** One of {@code g}, {@code ml}, {@code unit}, {@code clove}, {@code tsp}. */
    public String unit;

    /** One of {@link com.solochef.app.domain.Scaling}'s three classes. */
    public String scaling;
}
