package com.solochef.app.ui.browse;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.solochef.app.R;
import com.solochef.app.data.entity.RecipeEntity;
import com.solochef.app.databinding.FragmentListBinding;
import com.solochef.app.ui.PlannerViewModel;
import com.solochef.app.util.Localized;

/**
 * Step 1 of the flow: browse the recipes and tap dishes into the week (IDEA.md section 3).
 *
 * <p>This is the only mandatory step. Everything after it is optional, which is why adding a dish
 * takes one tap and defaults to one serving rather than opening a dialog.
 */
public class BrowseFragment extends Fragment implements RecipeAdapter.Listener {

    private FragmentListBinding binding;
    private PlannerViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // Activity-scoped: the week and shopping tabs share this instance, so a dish added here
        // is already in their state by the time the user switches tab.
        viewModel = new ViewModelProvider(requireActivity()).get(PlannerViewModel.class);

        RecipeAdapter adapter = new RecipeAdapter(this);
        binding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.list.setAdapter(adapter);
        binding.empty.setText(R.string.browse_empty);

        viewModel.getRecipes().observe(getViewLifecycleOwner(), recipes -> {
            adapter.submitList(recipes);
            boolean isEmpty = recipes == null || recipes.isEmpty();
            // Only true for the moment before the first-run seed lands, or if the bundled
            // content failed to parse.
            binding.empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.list.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });
    }

    @Override
    public void onOpen(RecipeEntity recipe) {
        RecipeSheet.open(getParentFragmentManager(), recipe.id);
    }

    @Override
    public void onAdd(RecipeEntity recipe) {
        viewModel.addToWeek(recipe.id);
        Snackbar.make(binding.getRoot(),
                        getString(R.string.browse_added, Localized.get(recipe.name)),
                        Snackbar.LENGTH_SHORT)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
