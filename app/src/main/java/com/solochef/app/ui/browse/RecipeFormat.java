package com.solochef.app.ui.browse;

import android.content.Context;

import com.solochef.app.R;
import com.solochef.app.data.entity.RecipeEntity;

/**
 * The small pieces of recipe presentation that both the browse card and the recipe sheet need.
 */
public final class RecipeFormat {

    /** One mark per heat level. A dot, not an emoji, so it sits on the text baseline. */
    private static final String CHILLI = "·";

    private RecipeFormat() {
    }

    /**
     * The heat badge (IDEA.md section 6). A dish whose chilli goes in at the end says so, because
     * hiding those is the mistake that makes a whole cuisine look off-limits.
     */
    public static String heatLabel(Context context, RecipeEntity recipe) {
        StringBuilder chillies = new StringBuilder();
        for (int i = 0; i < recipe.heat; i++) {
            chillies.append(CHILLI);
        }
        int level;
        switch (recipe.heat) {
            case 1:
                level = R.string.heat_mild;
                break;
            case 2:
                level = R.string.heat_medium;
                break;
            case 3:
                level = R.string.heat_hot;
                break;
            default:
                return "";
        }
        String label = chillies + " " + context.getString(level);

        return recipe.heatAdjustable
                ? label + " " + context.getString(R.string.heat_adjustable)
                : label;
    }

    /** Cuisine first, then the recipe's own tags: "spanish - legume - one-pan - vegetarian". */
    public static String tagLine(Context context, RecipeEntity recipe) {
        StringBuilder line = new StringBuilder();
        if (recipe.cuisine != null && !recipe.cuisine.isEmpty()) {
            line.append(recipe.cuisine);
        }
        if (recipe.tags != null) {
            for (String tag : recipe.tags) {
                if (line.length() > 0) {
                    line.append(" · ");
                }
                line.append(tag);
            }
        }
        return line.toString();
    }
}
