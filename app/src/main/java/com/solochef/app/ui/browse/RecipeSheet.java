package com.solochef.app.ui.browse;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.solochef.app.R;
import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.RecipeEntity;
import com.solochef.app.data.entity.RecipeLine;
import com.solochef.app.databinding.SheetRecipeBinding;
import com.solochef.app.domain.Scaling;
import com.solochef.app.ui.PlannerViewModel;
import com.solochef.app.util.Localized;

import java.util.List;
import java.util.Map;

/**
 * The full recipe: ingredients for one person, the steps, and an honest note about leftovers.
 *
 * <p>A bottom sheet rather than a screen, because reading a recipe is a glance in the middle of
 * picking dishes, not a destination.
 */
public class RecipeSheet extends BottomSheetDialogFragment {

    private static final String TAG = "recipe-sheet";
    private static final String ARG_RECIPE_ID = "recipeId";

    private SheetRecipeBinding binding;

    /**
     * Named {@code open} rather than {@code show}: a static {@code show(FragmentManager,
     * String)} would clash with the instance method inherited from DialogFragment.
     */
    public static void open(FragmentManager manager, String recipeId) {
        RecipeSheet sheet = new RecipeSheet();
        Bundle args = new Bundle();
        args.putString(ARG_RECIPE_ID, recipeId);
        sheet.setArguments(args);
        sheet.show(manager, TAG);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = SheetRecipeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        PlannerViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(PlannerViewModel.class);
        String recipeId = requireArguments().getString(ARG_RECIPE_ID);

        // Both sources are already in memory by the time a card can be tapped, but they are
        // observed rather than read so the sheet cannot render blank if it somehow is not.
        viewModel.getRecipes().observe(getViewLifecycleOwner(), recipes -> {
            for (RecipeEntity recipe : recipes) {
                if (recipe.id.equals(recipeId)) {
                    bind(recipe);
                    viewModel.getIngredients().observe(getViewLifecycleOwner(),
                            ingredients -> bindIngredients(recipe, ingredients));
                    return;
                }
            }
        });
    }

    private void bind(RecipeEntity recipe) {
        binding.name.setText(Localized.get(recipe.name));
        binding.meta.setText(getString(R.string.recipe_meta,
                recipe.activeMinutes,
                String.format(java.util.Locale.US, "%.2f", recipe.costEurPerServing)));
        binding.tags.setText(RecipeFormat.tagLine(requireContext(), recipe));

        String heat = RecipeFormat.heatLabel(requireContext(), recipe);
        binding.heat.setText(heat);
        binding.heat.setVisibility(heat.isEmpty() ? View.GONE : View.VISIBLE);

        StringBuilder steps = new StringBuilder();
        List<String> localised = Localized.getList(recipe.steps);
        for (int i = 0; i < localised.size(); i++) {
            if (i > 0) {
                steps.append("\n\n");
            }
            steps.append(i + 1).append(". ").append(localised.get(i));
        }
        binding.steps.setText(steps.toString());

        String leftovers = Localized.get(recipe.leftoverNote);
        binding.leftovers.setText(leftovers);
        binding.leftovers.setVisibility(leftovers.isEmpty() ? View.GONE : View.VISIBLE);

        String prepAhead = Localized.get(recipe.prepAheadNote);
        binding.prepAhead.setText(prepAhead);
        binding.prepAhead.setVisibility(prepAhead.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /** Quantities are shown per person, which is how they are authored (IDEA.md section 4). */
    private void bindIngredients(RecipeEntity recipe, Map<String, IngredientEntity> ingredients) {
        StringBuilder lines = new StringBuilder();
        if (recipe.ingredients != null) {
            for (RecipeLine line : recipe.ingredients) {
                IngredientEntity ingredient = ingredients.get(line.item);
                String name = ingredient == null ? line.item : Localized.get(ingredient.name);
                if (lines.length() > 0) {
                    lines.append('\n');
                }
                lines.append(Scaling.format(line.qty))
                        .append(' ').append(line.unit)
                        .append("  ").append(name);
            }
        }
        binding.ingredients.setText(lines.toString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
