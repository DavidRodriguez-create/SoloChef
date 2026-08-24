package com.solochef.app.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.RecipeEntity;

import java.util.List;

/**
 * Reads and seeds the shipped content: recipes and ingredients.
 *
 * <p>Content is read-only at runtime and small enough to hold in memory, so these are plain
 * blocking queries rather than {@code LiveData}. The repository loads them once on a background
 * thread at startup.
 */
@Dao
public interface ContentDao {

    @Query("SELECT * FROM recipes ORDER BY id")
    List<RecipeEntity> loadRecipes();

    @Query("SELECT * FROM ingredients ORDER BY id")
    List<IngredientEntity> loadIngredients();

    @Query("SELECT COUNT(*) FROM recipes")
    int countRecipes();

    /**
     * Only ever called into an empty table by {@link com.solochef.app.data.Seeder}.
     *
     * <p>Do not repurpose this to refresh existing content: SQLite implements REPLACE as
     * DELETE-then-INSERT, and {@code plan_entries} has a CASCADE foreign key onto
     * {@code recipes}, so replacing a recipe row would take this week's plan with it. Shipping
     * edited recipes to an installed app needs a Room migration, not a re-seed.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRecipes(List<RecipeEntity> recipes);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertIngredients(List<IngredientEntity> ingredients);
}
