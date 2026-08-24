package com.solochef.app.data;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.solochef.app.data.entity.BoughtItemEntity;
import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.PlanEntryEntity;
import com.solochef.app.data.entity.RecipeEntity;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The single door to SoloChef's data.
 *
 * <p>Content (recipes, ingredients) is read once into memory: 15 recipes and 41 ingredients are
 * a few hundred kilobytes, they never change while the app runs, and holding them means the
 * shopping list can be recomputed synchronously from a plan change without a round trip to
 * SQLite. Mutable state (the plan, the ticks) stays in Room and is observed.
 */
public final class Repository {

    private static volatile Repository instance;

    private final Context context;
    private final AppDatabase database;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<RecipeEntity>> recipes = new MutableLiveData<>();
    private final MutableLiveData<Map<String, IngredientEntity>> ingredients =
            new MutableLiveData<>();

    private Repository(Context context) {
        this.context = context.getApplicationContext();
        this.database = AppDatabase.get(this.context);
    }

    public static Repository get(Context context) {
        if (instance == null) {
            synchronized (Repository.class) {
                if (instance == null) {
                    instance = new Repository(context);
                }
            }
        }
        return instance;
    }

    /**
     * Seeds the bundled content if needed and publishes it. Called once from
     * {@link com.solochef.app.SoloChefApp}; the UI observes and shows an empty state until this
     * lands.
     */
    public void warmUp() {
        io.execute(() -> {
            Seeder.seedIfEmpty(context, database);

            List<RecipeEntity> loaded = database.contentDao().loadRecipes();
            Map<String, IngredientEntity> byId = new LinkedHashMap<>();
            for (IngredientEntity ingredient : database.contentDao().loadIngredients()) {
                byId.put(ingredient.id, ingredient);
            }
            recipes.postValue(loaded);
            ingredients.postValue(byId);
        });
    }

    public LiveData<List<RecipeEntity>> observeRecipes() {
        return recipes;
    }

    public LiveData<Map<String, IngredientEntity>> observeIngredients() {
        return ingredients;
    }

    public LiveData<List<PlanEntryEntity>> observePlan() {
        return database.planDao().observeEntries();
    }

    /** The ticked shopping lines, as a set because the list screen only ever asks "is this in?". */
    public LiveData<Set<String>> observeBought() {
        return Transformations.map(database.planDao().observeBoughtIds(), HashSet::new);
    }

    /** Adds a dish to the week at the default of one serving (IDEA.md section 3: sizing is skippable). */
    public void addToPlan(String recipeId) {
        io.execute(() -> database.planDao()
                .insert(new PlanEntryEntity(recipeId, 1, System.currentTimeMillis())));
    }

    public void removeFromPlan(PlanEntryEntity entry) {
        io.execute(() -> database.planDao().delete(entry));
    }

    /** Clamped to 1..12: a plan entry for zero people is a deletion, and 12 is past batch cooking. */
    public void setServings(long entryId, int servings) {
        int clamped = Math.max(1, Math.min(12, servings));
        io.execute(() -> database.planDao().updateServings(entryId, clamped));
    }

    /**
     * Clears the week. Also clears the ticks, since a tick means "already in the trolley for
     * this plan" and would otherwise hide lines of the next one.
     */
    public void clearWeek() {
        io.execute(() -> database.runInTransaction(() -> {
            database.planDao().clearPlan();
            database.planDao().clearBought();
        }));
    }

    public void setBought(String ingredientId, boolean bought) {
        io.execute(() -> {
            if (bought) {
                database.planDao().markBought(new BoughtItemEntity(ingredientId));
            } else {
                database.planDao().markNotBought(ingredientId);
            }
        });
    }
}
