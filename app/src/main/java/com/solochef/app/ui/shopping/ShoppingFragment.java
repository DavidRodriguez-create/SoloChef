package com.solochef.app.ui.shopping;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.solochef.app.R;
import com.solochef.app.databinding.FragmentShoppingBinding;
import com.solochef.app.domain.ShoppingLine;
import com.solochef.app.domain.ShoppingListEngine;
import com.solochef.app.ui.PlannerViewModel;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * The output that makes the week real: one consolidated list, in the order you walk a shop
 * (IDEA.md section 7).
 *
 * <p>Everything is local, so it works on supermarket wifi. The ticks survive the app being
 * killed mid-aisle, and "copy as text" hands the list to WhatsApp or anything else.
 */
public class ShoppingFragment extends Fragment implements ShoppingAdapter.Listener {

    private FragmentShoppingBinding binding;
    private PlannerViewModel viewModel;

    private List<ShoppingListEngine.Section> sections = Collections.emptyList();
    private Set<String> bought = Collections.emptySet();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentShoppingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(PlannerViewModel.class);

        ShoppingAdapter adapter = new ShoppingAdapter(this);
        binding.list.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.list.setAdapter(adapter);
        binding.empty.setText(R.string.shopping_empty);

        // The list and the ticks arrive separately, and a row needs both to render correctly.
        viewModel.getShoppingList().observe(getViewLifecycleOwner(), value -> {
            sections = value == null ? Collections.emptyList() : value;
            render(adapter);
        });
        viewModel.getBought().observe(getViewLifecycleOwner(), value -> {
            bought = value == null ? Collections.emptySet() : value;
            render(adapter);
        });

        binding.share.setOnClickListener(v -> share());
    }

    private void render(ShoppingAdapter adapter) {
        adapter.submit(sections, bought);

        boolean isEmpty = sections.isEmpty();
        binding.empty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        binding.list.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.share.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        if (!isEmpty) {
            int items = 0;
            for (ShoppingListEngine.Section section : sections) {
                items += section.lines.size();
            }
            binding.summary.setText(getResources().getQuantityString(
                    R.plurals.shopping_summary, items, items, sections.size()));
            binding.summary.setVisibility(View.VISIBLE);
        } else {
            binding.summary.setVisibility(View.GONE);
        }
    }

    @Override
    public void onToggle(ShoppingLine line, boolean isBought) {
        viewModel.setBought(line.ingredientId, isBought);
    }

    /** Plain text, aisle by aisle, which is what pastes usefully into a message. */
    private void share() {
        StringBuilder text = new StringBuilder(getString(R.string.shopping_share_title));
        for (ShoppingListEngine.Section section : sections) {
            text.append("\n\n").append(getString(section.aisle.labelRes).toUpperCase(
                    java.util.Locale.getDefault()));
            for (ShoppingLine line : section.lines) {
                text.append("\n- ").append(line.formattedQuantity())
                        .append("  ").append(line.name);
            }
        }

        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, text.toString());
        startActivity(Intent.createChooser(send, getString(R.string.shopping_share)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
