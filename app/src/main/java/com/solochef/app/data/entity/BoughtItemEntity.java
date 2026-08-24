package com.solochef.app.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * A shopping-list line that has been ticked off (IDEA.md section 4, {@code boughtItems}).
 *
 * <p>Its own table rather than a flag on the computed list, because the list is derived state
 * that is recomputed whenever the plan changes, while a tick is a fact about the trip you are
 * currently on. Persisted so the list survives the supermarket's bad wifi and a killed process
 * (IDEA.md section 7, step 7).
 */
@Entity(tableName = "bought_items")
public class BoughtItemEntity {

    /** The {@link IngredientEntity#id} that was picked up. */
    @PrimaryKey
    @NonNull
    public String ingredientId = "";

    public BoughtItemEntity() {
    }

    /** Convenience constructor. @Ignore so Room uses the no-arg one. */
    @Ignore
    public BoughtItemEntity(@NonNull String ingredientId) {
        this.ingredientId = ingredientId;
    }
}
