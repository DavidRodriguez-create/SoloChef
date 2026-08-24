package com.solochef.app.ui.week;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.solochef.app.R;
import com.solochef.app.databinding.ItemWeekEntryBinding;
import com.solochef.app.ui.PlannerViewModel.WeekRow;
import com.solochef.app.util.Localized;

/**
 * This week's dishes, each with the servings stepper that is step 2 of the flow
 * (IDEA.md section 3).
 */
public class WeekAdapter extends ListAdapter<WeekRow, WeekAdapter.Holder> {

    public interface Listener {
        void onServingsChanged(WeekRow row, int servings);

        void onRemove(WeekRow row);
    }

    private final Listener listener;

    public WeekAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<WeekRow> DIFF = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull WeekRow a, @NonNull WeekRow b) {
            return a.entry.id == b.entry.id;
        }

        @Override
        public boolean areContentsTheSame(@NonNull WeekRow a, @NonNull WeekRow b) {
            // Servings is the only mutable field, so it is the only thing worth rebinding for.
            return a.entry.servings == b.entry.servings && a.recipe.id.equals(b.recipe.id);
        }
    };

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemWeekEntryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(getItem(position));
    }

    class Holder extends RecyclerView.ViewHolder {

        private final ItemWeekEntryBinding views;

        Holder(ItemWeekEntryBinding views) {
            super(views.getRoot());
            this.views = views;
        }

        void bind(WeekRow row) {
            views.name.setText(Localized.get(row.recipe.name));
            views.minutes.setText(views.getRoot().getContext()
                    .getString(R.string.week_minutes, row.recipe.activeMinutes));
            views.servings.setText(String.valueOf(row.entry.servings));

            views.decrease.setOnClickListener(v ->
                    listener.onServingsChanged(row, row.entry.servings - 1));
            views.increase.setOnClickListener(v ->
                    listener.onServingsChanged(row, row.entry.servings + 1));
            views.remove.setOnClickListener(v -> listener.onRemove(row));

            // One serving is the floor: removing the dish is what "zero" means, and that is the
            // bin button next to it.
            views.decrease.setEnabled(row.entry.servings > 1);
        }
    }
}
