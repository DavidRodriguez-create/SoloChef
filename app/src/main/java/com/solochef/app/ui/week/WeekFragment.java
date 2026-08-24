package com.solochef.app.ui.week;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.solochef.app.R;
import com.solochef.app.databinding.FragmentWeekBinding;
import com.solochef.app.ui.PlannerViewModel;
import com.solochef.app.ui.PlannerViewModel.WeekRow;
import com.solochef.app.util.Localized;

/**
 * Step 2 of the flow: the dishes picked for this week, and how many people eat each one
 * (IDEA.md section 3).
 *
 * <p>Days and slots are not here. That is step 3, and it arrives in v0.3 along with the reminders
 * that give it a point.
 */
public class WeekFragment extends Fragment implements WeekAdapter.Listener {

    private FragmentWeekBinding binding;
    private PlannerViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWeekBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(PlannerViewModel.class);

        WeekAdapter adapter = new WeekAdapter(this);
        binding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.list.setAdapter(adapter);

        viewModel.getWeek().observe(getViewLifecycleOwner(), rows -> {
            adapter.submitList(rows);
            boolean isEmpty = rows == null || rows.isEmpty();
            binding.empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            binding.list.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            binding.clear.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

            if (!isEmpty) {
                int dishes = rows.size();
                int portions = 0;
                for (WeekRow row : rows) {
                    portions += row.entry.servings;
                }
                binding.summary.setText(getResources().getQuantityString(
                        R.plurals.week_summary, dishes, dishes, portions));
                binding.summary.setVisibility(View.VISIBLE);
            } else {
                binding.summary.setVisibility(View.GONE);
            }
        });

        binding.clear.setOnClickListener(v -> confirmClear());
    }

    @Override
    public void onServingsChanged(WeekRow row, int servings) {
        viewModel.setServings(row.entry.id, servings);
    }

    @Override
    public void onRemove(WeekRow row) {
        viewModel.removeFromWeek(row.entry);
        Snackbar.make(binding.getRoot(),
                        getString(R.string.week_removed, Localized.get(row.recipe.name)),
                        Snackbar.LENGTH_SHORT)
                .show();
    }

    /**
     * Clearing throws away the Sunday session and the shopping ticks with it, so it asks first.
     * There is no undo in v0.1.
     */
    private void confirmClear() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.week_clear_title)
                .setMessage(R.string.week_clear_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.week_clear_confirm,
                        (dialog, which) -> viewModel.clearWeek())
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
