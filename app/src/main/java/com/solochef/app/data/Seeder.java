package com.solochef.app.data;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.solochef.app.data.dao.ContentDao;
import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.RecipeEntity;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Loads the bundled content into Room on first run (IDEA.md section 11).
 *
 * <p>Recipes ship as {@code assets/recipes.json} rather than as Java so that content stays
 * editable as data: adding the remaining 25 recipes of the seed set is a JSON edit and a
 * reinstall, not a code change.
 */
public final class Seeder {

    private static final String TAG = "Seeder";
    private static final String RECIPES_ASSET = "recipes.json";
    private static final String INGREDIENTS_ASSET = "ingredients.json";

    private Seeder() {
    }

    /** Gson shape of {@code recipes.json}. The leading {@code _comment} key is ignored. */
    private static final class RecipeFile {
        List<RecipeEntity> recipes;
    }

    /** Gson shape of {@code ingredients.json}. */
    private static final class IngredientFile {
        List<IngredientEntity> ingredients;
    }

    /**
     * Seeds the content tables if they are empty. Safe to call on every launch: it is a single
     * COUNT once the database is populated.
     *
     * <p>Blocking. Call it off the main thread.
     */
    public static void seedIfEmpty(Context context, AppDatabase database) {
        ContentDao dao = database.contentDao();
        if (dao.countRecipes() > 0) {
            return;
        }
        try {
            IngredientFile ingredients =
                    read(context, INGREDIENTS_ASSET, IngredientFile.class);
            RecipeFile recipes = read(context, RECIPES_ASSET, RecipeFile.class);

            if (ingredients == null || ingredients.ingredients == null
                    || recipes == null || recipes.recipes == null) {
                Log.e(TAG, "Bundled content is missing its top-level array; nothing seeded.");
                return;
            }

            // One transaction: a half-seeded database would show recipes whose ingredients
            // cannot be resolved, and the empty-table check would never run again to fix it.
            database.runInTransaction(() -> {
                dao.insertIngredients(ingredients.ingredients);
                dao.insertRecipes(recipes.recipes);
            });
            Log.i(TAG, "Seeded " + recipes.recipes.size() + " recipes and "
                    + ingredients.ingredients.size() + " ingredients.");
        } catch (IOException | JsonSyntaxException e) {
            // A broken asset is a build-time mistake, not something the user can act on. Log it
            // and leave the tables empty so the browse screen shows its empty state.
            Log.e(TAG, "Could not seed bundled content", e);
        }
    }

    private static <T> T read(Context context, String asset, Class<T> type) throws IOException {
        try (Reader reader = new InputStreamReader(
                context.getAssets().open(asset), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, type);
        }
    }
}
