package com.solochef.app.domain;

import java.util.List;

/**
 * One line of the shopping list: an ingredient, a quantity, and enough context to decide whether
 * it is worth buying.
 *
 * <p>Immutable value type produced by {@link ShoppingListEngine}. It carries display strings
 * rather than ids because it is derived state, recomputed from scratch whenever the plan
 * changes, and nothing downstream needs to look anything up again.
 */
public final class ShoppingLine {

    /** Kept so the "bought" tick can be persisted against a stable id. */
    public final String ingredientId;

    /** Already localised. */
    public final String name;

    public final Aisle aisle;

    /** Aggregated across every dish in the plan, then rounded once (IDEA.md section 5). */
    public final double qty;

    public final String unit;

    /** Localised ingredient note, e.g. drained weights. Empty when there is nothing to say. */
    public final String note;

    /** Localised names of the dishes that need this, in plan order. Never empty. */
    public final List<String> usedBy;

    public ShoppingLine(String ingredientId, String name, Aisle aisle, double qty, String unit,
                        String note, List<String> usedBy) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.aisle = aisle;
        this.qty = qty;
        this.unit = unit;
        this.note = note;
        this.usedBy = usedBy;
    }

    /** e.g. {@code "400 g"}. */
    public String formattedQuantity() {
        return Scaling.format(qty) + " " + unit;
    }
}
