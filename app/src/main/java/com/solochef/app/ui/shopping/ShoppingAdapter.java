package com.solochef.app.ui.shopping;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.solochef.app.databinding.ItemAisleHeaderBinding;
import com.solochef.app.databinding.ItemShoppingLineBinding;
import com.solochef.app.domain.Aisle;
import com.solochef.app.domain.ShoppingLine;
import com.solochef.app.domain.ShoppingListEngine;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The shopping list: aisle headings interleaved with checkable lines.
 *
 * <p>A flat list of two view types rather than nested RecyclerViews, so the whole list scrolls as
 * one thing in the shop.
 */
public class ShoppingAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_LINE = 1;

    public interface Listener {
        void onToggle(ShoppingLine line, boolean bought);
    }

    /** Either an aisle heading or a line; exactly one field is set. */
    private static final class Row {
        final Aisle header;
        final ShoppingLine line;

        Row(Aisle header, ShoppingLine line) {
            this.header = header;
            this.line = line;
        }
    }

    private final Listener listener;
    private final List<Row> rows = new ArrayList<>();
    private Set<String> bought = java.util.Collections.emptySet();

    public ShoppingAdapter(Listener listener) {
        this.listener = listener;
        setHasStableIds(false);
    }

    /** Flattens the engine's sections into rows. */
    public void submit(List<ShoppingListEngine.Section> sections, Set<String> boughtIds) {
        rows.clear();
        bought = boughtIds == null ? java.util.Collections.emptySet() : boughtIds;
        if (sections != null) {
            for (ShoppingListEngine.Section section : sections) {
                rows.add(new Row(section.aisle, null));
                for (ShoppingLine line : section.lines) {
                    rows.add(new Row(null, line));
                }
            }
        }
        // The list is rebuilt wholesale whenever the plan changes, and a supermarket list is a
        // few dozen rows, so a full redraw is cheaper than diffing it.
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).header != null ? TYPE_HEADER : TYPE_LINE;
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(ItemAisleHeaderBinding.inflate(inflater, parent, false));
        }
        return new LineHolder(ItemShoppingLineBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);
        if (holder instanceof HeaderHolder) {
            ((HeaderHolder) holder).bind(row.header);
        } else {
            ((LineHolder) holder).bind(row.line);
        }
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        private final ItemAisleHeaderBinding views;

        HeaderHolder(ItemAisleHeaderBinding views) {
            super(views.getRoot());
            this.views = views;
        }

        void bind(Aisle aisle) {
            views.aisle.setText(aisle.labelRes);
        }
    }

    class LineHolder extends RecyclerView.ViewHolder {
        private final ItemShoppingLineBinding views;

        LineHolder(ItemShoppingLineBinding views) {
            super(views.getRoot());
            this.views = views;
        }

        void bind(ShoppingLine line) {
            views.name.setText(line.name);
            views.qty.setText(line.formattedQuantity());

            String detail = line.note.isEmpty()
                    ? String.join(", ", line.usedBy)
                    : line.note;
            views.detail.setText(detail);
            views.detail.setVisibility(detail.isEmpty() ? View.GONE : View.VISIBLE);

            boolean ticked = bought.contains(line.ingredientId);
            // Set the state before attaching the listener, or restoring a ticked list would
            // fire a toggle for every row and immediately untick it again.
            views.check.setOnCheckedChangeListener(null);
            views.check.setChecked(ticked);
            strikeThrough(ticked);
            views.check.setOnCheckedChangeListener((button, isChecked) -> {
                strikeThrough(isChecked);
                listener.onToggle(line, isChecked);
            });
            views.getRoot().setOnClickListener(v -> views.check.toggle());
        }

        private void strikeThrough(boolean on) {
            int flags = views.name.getPaintFlags();
            views.name.setPaintFlags(on
                    ? flags | Paint.STRIKE_THRU_TEXT_FLAG
                    : flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            views.getRoot().setAlpha(on ? 0.45f : 1f);
        }
    }
}
