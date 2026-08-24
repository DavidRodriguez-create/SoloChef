package com.solochef.app.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.PlanEntryEntity;
import com.solochef.app.data.entity.RecipeEntity;
import com.solochef.app.data.entity.RecipeLine;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The consolidation rules of IDEA.md section 7: expand, aggregate, group by aisle.
 */
public class ShoppingListEngineTest {

    private static RecipeLine line(String item, double qty, String unit, String scaling) {
        RecipeLine recipeLine = new RecipeLine();
        recipeLine.item = item;
        recipeLine.qty = qty;
        recipeLine.unit = unit;
        recipeLine.scaling = scaling;
        return recipeLine;
    }

    private static RecipeEntity recipe(String id, String name, RecipeLine... lines) {
        RecipeEntity recipe = new RecipeEntity();
        recipe.id = id;
        recipe.name = new HashMap<>();
        recipe.name.put("en", name);
        recipe.ingredients = new ArrayList<>(Arrays.asList(lines));
        return recipe;
    }

    private static IngredientEntity ingredient(String id, String name, String aisle) {
        IngredientEntity ingredient = new IngredientEntity();
        ingredient.id = id;
        ingredient.name = new HashMap<>();
        ingredient.name.put("en", name);
        ingredient.aisle = aisle;
        return ingredient;
    }

    private static PlanEntryEntity entry(long id, String recipeId, int servings) {
        PlanEntryEntity entry = new PlanEntryEntity(recipeId, servings, id);
        entry.id = id;
        return entry;
    }

    private static ShoppingLine find(List<ShoppingListEngine.Section> sections, String id) {
        for (ShoppingListEngine.Section section : sections) {
            for (ShoppingLine line : section.lines) {
                if (line.ingredientId.equals(id)) {
                    return line;
                }
            }
        }
        throw new AssertionError("no line for " + id);
    }

    @Test
    public void anEmptyPlanBuysNothing() {
        assertTrue(ShoppingListEngine.build(
                Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap())
                .isEmpty());
    }

    @Test
    public void twoDishesNeedingTheSameThingProduceOneLine() {
        Map<String, RecipeEntity> recipes = new HashMap<>();
        recipes.put("a", recipe("a", "Dish A", line("garlic", 2, "clove", Scaling.SUBLINEAR)));
        recipes.put("b", recipe("b", "Dish B", line("garlic", 1, "clove", Scaling.SUBLINEAR)));

        Map<String, IngredientEntity> ingredients = new HashMap<>();
        ingredients.put("garlic", ingredient("garlic", "Garlic", "produce"));

        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Arrays.asList(entry(1, "a", 1), entry(2, "b", 1)), recipes, ingredients);

        assertEquals(1, sections.size());
        assertEquals(1, sections.get(0).lines.size());
        ShoppingLine garlic = sections.get(0).lines.get(0);
        assertEquals(3, garlic.qty, 1e-9);
        // And it says which dishes wanted it, so a line is never mysterious in the shop.
        assertEquals(Arrays.asList("Dish A", "Dish B"), garlic.usedBy);
    }

    @Test
    public void quantitiesScaleWithServingsBeforeBeingAdded() {
        Map<String, RecipeEntity> recipes = new HashMap<>();
        recipes.put("a", recipe("a", "Dish A",
                line("chickpeas-can", 200, "g", Scaling.LINEAR)));
        Map<String, IngredientEntity> ingredients = new HashMap<>();
        ingredients.put("chickpeas-can", ingredient("chickpeas-can", "Chickpeas", "canned"));

        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Collections.singletonList(entry(1, "a", 3)), recipes, ingredients);

        assertEquals(600, find(sections, "chickpeas-can").qty, 1e-9);
    }

    @Test
    public void roundingHappensOnceOnTheTotalNotPerDish() {
        // Three dishes wanting 10 g each need 25 g of parsley, not 75 g. Rounding each
        // contribution first would triple the buy.
        Map<String, RecipeEntity> recipes = new HashMap<>();
        for (String id : Arrays.asList("a", "b", "c")) {
            recipes.put(id, recipe(id, "Dish " + id,
                    line("parsley", 10, "g", Scaling.FIXED)));
        }
        Map<String, IngredientEntity> ingredients = new HashMap<>();
        ingredients.put("parsley", ingredient("parsley", "Parsley", "produce"));

        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Arrays.asList(entry(1, "a", 1), entry(2, "b", 1), entry(3, "c", 1)),
                recipes, ingredients);

        assertEquals(25, find(sections, "parsley").qty, 1e-9);
    }

    @Test
    public void aislesComeBackInWalkingOrder() {
        Map<String, RecipeEntity> recipes = new HashMap<>();
        recipes.put("a", recipe("a", "Dish A",
                line("bread", 100, "g", Scaling.LINEAR),
                line("tomato", 100, "g", Scaling.LINEAR),
                line("beans", 100, "g", Scaling.LINEAR)));

        Map<String, IngredientEntity> ingredients = new HashMap<>();
        ingredients.put("bread", ingredient("bread", "Bread", "bakery"));
        ingredients.put("tomato", ingredient("tomato", "Tomato", "produce"));
        ingredients.put("beans", ingredient("beans", "Beans", "canned"));

        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Collections.singletonList(entry(1, "a", 1)), recipes, ingredients);

        assertEquals(Arrays.asList(Aisle.PRODUCE, Aisle.CANNED, Aisle.BAKERY),
                Arrays.asList(sections.get(0).aisle, sections.get(1).aisle,
                        sections.get(2).aisle));
    }

    @Test
    public void anIngredientMissingFromTheMasterListIsStillBought() {
        // Dropping the line silently would send you home without it.
        Map<String, RecipeEntity> recipes = new HashMap<>();
        recipes.put("a", recipe("a", "Dish A", line("mystery", 50, "g", Scaling.LINEAR)));

        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Collections.singletonList(entry(1, "a", 1)), recipes, Collections.emptyMap());

        assertEquals(Aisle.OTHER, sections.get(0).aisle);
        assertEquals("mystery", sections.get(0).lines.get(0).name);
    }

    @Test
    public void aPlanEntryWithNoRecipeIsSkippedRatherThanCrashing() {
        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Collections.singletonList(entry(1, "gone", 1)),
                Collections.emptyMap(), Collections.emptyMap());
        assertTrue(sections.isEmpty());
    }

    @Test
    public void theSameIngredientInDifferentUnitsStaysOnSeparateLines() {
        // Adding cloves to grams would be nonsense; cross-unit conversion is a v0.2 concern.
        Map<String, RecipeEntity> recipes = new HashMap<>();
        recipes.put("a", recipe("a", "Dish A", line("garlic", 2, "clove", Scaling.LINEAR)));
        recipes.put("b", recipe("b", "Dish B", line("garlic", 10, "g", Scaling.LINEAR)));

        Map<String, IngredientEntity> ingredients = new HashMap<>();
        ingredients.put("garlic", ingredient("garlic", "Garlic", "produce"));

        List<ShoppingListEngine.Section> sections = ShoppingListEngine.build(
                Arrays.asList(entry(1, "a", 1), entry(2, "b", 1)), recipes, ingredients);

        assertEquals(1, sections.size());
        assertEquals(2, sections.get(0).lines.size());
    }
}
