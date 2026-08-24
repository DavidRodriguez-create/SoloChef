package com.solochef.app.domain;

import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.PlanEntryEntity;
import com.solochef.app.data.entity.RecipeEntity;
import com.solochef.app.data.entity.RecipeLine;
import com.solochef.app.util.Localized;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Turns a week's plan into one consolidated shopping list (IDEA.md section 7).
 *
 * <p>v0.1 implements steps 1, 2 and 5 of that pipeline:
 * <ol>
 *   <li><b>Expand</b> each plan entry into scaled ingredient lines.</li>
 *   <li><b>Aggregate</b> by ingredient, so the three dishes that each want garlic produce one
 *       line rather than three.</li>
 *   <li><i>(v0.2)</i> subtract the pantry.</li>
 *   <li><i>(v0.2)</i> round up to purchasable packages.</li>
 *   <li><b>Group by aisle</b>, in the order you walk a supermarket.</li>
 *   <li><i>(v0.2)</i> total the cost.</li>
 * </ol>
 *
 * <p>Pure and static: no Android types, no database, no state. The whole engine is a function of
 * (plan, recipes, ingredients), which is what makes it testable and what will make it portable
 * if the desktop planner of IDEA.md section 11 is ever built.
 */
public final class ShoppingListEngine {

    private ShoppingListEngine() {
    }

    /** An aisle heading plus the lines under it. Empty aisles are never emitted. */
    public static final class Section {
        public final Aisle aisle;
        public final List<ShoppingLine> lines;

        Section(Aisle aisle, List<ShoppingLine> lines) {
            this.aisle = aisle;
            this.lines = lines;
        }
    }

    /**
     * Builds the list.
     *
     * @param plan        this week's entries, in plan order
     * @param recipesById every seeded recipe
     * @param ingredients every seeded ingredient
     * @return aisle sections in walking order, each sorted by ingredient name
     */
    public static List<Section> build(List<PlanEntryEntity> plan,
                                      Map<String, RecipeEntity> recipesById,
                                      Map<String, IngredientEntity> ingredients) {
        if (plan == null || plan.isEmpty()) {
            return Collections.emptyList();
        }

        // Keyed by ingredient AND unit. In practice an ingredient is measured the same way
        // everywhere in the seed set, but keying on both means a recipe that measures garlic in
        // grams can never be silently added to a total counted in cloves. Cross-unit conversion
        // is step 2's job in v0.2, once package sizes make it necessary.
        Map<String, Aggregate> totals = new LinkedHashMap<>();

        for (PlanEntryEntity entry : plan) {
            RecipeEntity recipe = recipesById.get(entry.recipeId);
            if (recipe == null || recipe.ingredients == null) {
                // A plan entry whose recipe vanished. Skipping beats crashing the shopping list.
                continue;
            }
            String dish = Localized.get(recipe.name);
            int servings = Math.max(1, entry.servings);

            for (RecipeLine line : recipe.ingredients) {
                if (line == null || line.item == null) {
                    continue;
                }
                double scaled = Scaling.scale(line.qty, line.scaling, servings);
                if (scaled <= 0) {
                    continue;
                }
                totals.computeIfAbsent(line.item + "|" + line.unit,
                                key -> new Aggregate(line.item, line.unit))
                        .add(scaled, dish);
            }
        }

        // Group into aisles. LinkedHashMap keyed by the enum keeps insertion order out of it;
        // the sort below is what puts the aisles in walking order.
        Map<Aisle, List<ShoppingLine>> byAisle = new LinkedHashMap<>();
        for (Aggregate aggregate : totals.values()) {
            IngredientEntity ingredient = ingredients.get(aggregate.ingredientId);

            Aisle aisle = ingredient == null ? Aisle.OTHER : Aisle.fromKey(ingredient.aisle);
            // An ingredient missing from ingredients.json still has to be bought, so fall back
            // to its id rather than dropping the line.
            String name = ingredient == null
                    ? aggregate.ingredientId
                    : Localized.get(ingredient.name);
            String note = ingredient == null ? "" : Localized.get(ingredient.note);

            // Rounded once, here, on the aggregated total. Rounding each recipe's contribution
            // first and adding the results afterwards would compound the error: three dishes
            // needing 10 g each would become 75 g instead of 25 g.
            double qty = Scaling.roundToReality(aggregate.total, aggregate.unit);

            List<String> usedBy =
                    Collections.unmodifiableList(new ArrayList<>(aggregate.usedBy));
            byAisle.computeIfAbsent(aisle, key -> new ArrayList<>())
                    .add(new ShoppingLine(aggregate.ingredientId, name, aisle, qty,
                            aggregate.unit, note, usedBy));
        }

        List<Section> sections = new ArrayList<>(byAisle.size());
        for (Map.Entry<Aisle, List<ShoppingLine>> aisle : byAisle.entrySet()) {
            List<ShoppingLine> lines = aisle.getValue();
            lines.sort(Comparator.comparing(line -> line.name.toLowerCase(Locale.ROOT)));
            sections.add(new Section(aisle.getKey(), Collections.unmodifiableList(lines)));
        }
        sections.sort(Comparator.comparingInt(section -> section.aisle.ordinal()));
        return Collections.unmodifiableList(sections);
    }

    /** Running total for one (ingredient, unit) pair while the plan is being expanded. */
    private static final class Aggregate {
        final String ingredientId;
        final String unit;
        final List<String> usedBy = new ArrayList<>();
        double total;

        Aggregate(String ingredientId, String unit) {
            this.ingredientId = ingredientId;
            this.unit = unit;
        }

        void add(double qty, String dish) {
            total += qty;
            // The same dish planned twice should read as one entry in "used by", not two.
            if (!usedBy.contains(dish)) {
                usedBy.add(dish);
            }
        }
    }
}
