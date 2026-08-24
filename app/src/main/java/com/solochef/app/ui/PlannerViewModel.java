package com.solochef.app.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.solochef.app.data.Repository;
import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.PlanEntryEntity;
import com.solochef.app.data.entity.RecipeEntity;
import com.solochef.app.domain.ShoppingListEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Shared by all three tabs, scoped to {@link MainActivity}, so that adding a dish on the browse
 * screen updates the week and the shopping list without the screens referring to one another.
 */
public class PlannerViewModel extends AndroidViewModel {

    /** A week row: the plan entry plus the recipe it points at, resolved once here. */
    public static final class WeekRow {
        public final PlanEntryEntity entry;
        public final RecipeEntity recipe;

        WeekRow(PlanEntryEntity entry, RecipeEntity recipe) {
            this.entry = entry;
            this.recipe = recipe;
        }
    }

    private final Repository repository;

    private final MediatorLiveData<List<WeekRow>> week = new MediatorLiveData<>();
    private final MediatorLiveData<List<ShoppingListEngine.Section>> shoppingList =
            new MediatorLiveData<>();

    private Map<String, RecipeEntity> recipesById = Collections.emptyMap();
    private Map<String, IngredientEntity> ingredients = Collections.emptyMap();
    private List<PlanEntryEntity> plan = Collections.emptyList();

    public PlannerViewModel(@NonNull Application application) {
        super(application);
        repository = Repository.get(application);

        // Both outputs need content plus plan, and either can arrive first: content is seeded
        // asynchronously on the first launch, while the plan comes back immediately on later
        // ones. Recomputing on every source keeps that ordering out of the screens.
        LiveData<List<RecipeEntity>> recipeSource = repository.observeRecipes();
        LiveData<Map<String, IngredientEntity>> ingredientSource = repository.observeIngredients();
        LiveData<List<PlanEntryEntity>> planSource = repository.observePlan();

        week.addSource(recipeSource, value -> {
            setRecipes(value);
            recompute();
        });
        week.addSource(planSource, value -> {
            plan = value == null ? Collections.emptyList() : value;
            recompute();
        });
        // The shopping list additionally depends on ingredients, for aisles and names.
        shoppingList.addSource(ingredientSource, value -> {
            ingredients = value == null ? Collections.emptyMap() : value;
            recompute();
        });
        // MediatorLiveData only observes its sources while it is itself observed, and the
        // shopping tab is not always on screen. Chaining it to `week` means one recompute
        // drives both, whichever tab happens to be visible.
        shoppingList.addSource(week, value -> recomputeShoppingList());
    }

    private void setRecipes(List<RecipeEntity> value) {
        Map<String, RecipeEntity> byId = new LinkedHashMap<>();
        if (value != null) {
            for (RecipeEntity recipe : value) {
                byId.put(recipe.id, recipe);
            }
        }
        recipesById = byId;
    }

    /**
     * Rebuilds the week. The shopping list follows on its own, because it observes {@code week}:
     * recomputing it here as well would just run the engine twice per change.
     */
    private void recompute() {
        List<WeekRow> rows = new ArrayList<>(plan.size());
        for (PlanEntryEntity entry : plan) {
            RecipeEntity recipe = recipesById.get(entry.recipeId);
            if (recipe != null) {
                rows.add(new WeekRow(entry, recipe));
            }
        }
        week.setValue(rows);
    }

    private void recomputeShoppingList() {
        shoppingList.setValue(ShoppingListEngine.build(plan, recipesById, ingredients));
    }

    /** Every seeded recipe, for the browse tab. */
    public LiveData<List<RecipeEntity>> getRecipes() {
        return repository.observeRecipes();
    }

    /** This week's dishes, each already joined to its recipe. */
    public LiveData<List<WeekRow>> getWeek() {
        return week;
    }

    /** The consolidated list, grouped into aisles in walking order. */
    public LiveData<List<ShoppingListEngine.Section>> getShoppingList() {
        return shoppingList;
    }

    public LiveData<Set<String>> getBought() {
        return repository.observeBought();
    }

    public LiveData<Map<String, IngredientEntity>> getIngredients() {
        return repository.observeIngredients();
    }

    public void addToWeek(String recipeId) {
        repository.addToPlan(recipeId);
    }

    public void removeFromWeek(PlanEntryEntity entry) {
        repository.removeFromPlan(entry);
    }

    public void setServings(long entryId, int servings) {
        repository.setServings(entryId, servings);
    }

    public void clearWeek() {
        repository.clearWeek();
    }

    public void setBought(String ingredientId, boolean bought) {
        repository.setBought(ingredientId, bought);
    }
}
