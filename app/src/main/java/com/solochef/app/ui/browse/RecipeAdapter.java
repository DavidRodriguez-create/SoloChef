package com.solochef.app.ui.browse;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.solochef.app.R;
import com.solochef.app.data.entity.RecipeEntity;
import com.solochef.app.databinding.ItemRecipeBinding;
import com.solochef.app.util.Localized;

/**
 * The browse list: one card per recipe, with the three numbers that decide whether you cook it
 * (minutes, cost, heat) and a button to drop it into the week.
 */
public class RecipeAdapter extends ListAdapter<RecipeEntity, RecipeAdapter.Holder> {

    /** What happens when a card, or its add button, is tapped. */
    public interface Listener {
        void onOpen(RecipeEntity recipe);

        void onAdd(RecipeEntity recipe);
    }

    private final Listener listener;

    public RecipeAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<RecipeEntity> DIFF =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull RecipeEntity a, @NonNull RecipeEntity b) {
                    return a.id.equals(b.id);
                }

                @Override
                public boolean areContentsTheSame(@NonNull RecipeEntity a,
                                                  @NonNull RecipeEntity b) {
                    // Content is read-only after seeding, so identity is the whole comparison.
                    return a.id.equals(b.id);
                }
            };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemRecipeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {

        private final ItemRecipeBinding views;

        Holder(ItemRecipeBinding views) {
            super(views.getRoot());
            this.views = views;
        }

        void bind(RecipeEntity recipe) {
            views.name.setText(Localized.get(recipe.name));
            views.meta.setText(views.getRoot().getContext().getString(
                    R.string.recipe_meta,
                    recipe.activeMinutes,
                    String.format(java.util.Locale.US, "%.2f", recipe.costEurPerServing)));
            views.heat.setText(RecipeFormat.heatLabel(views.getRoot().getContext(), recipe));
            views.heat.setVisibility(recipe.heat > 0 ? android.view.View.VISIBLE
                    : android.view.View.GONE);
            views.tags.setText(RecipeFormat.tagLine(views.getRoot().getContext(), recipe));

            views.getRoot().setOnClickListener(v -> listener.onOpen(recipe));
            views.add.setOnClickListener(v -> listener.onAdd(recipe));
        }
    }
}
