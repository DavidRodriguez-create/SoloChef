package com.solochef.app.data.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * One dish placed in this week's plan (IDEA.md section 4, PLAN).
 *
 * <p>v0.1 carries only the two things step 1 and step 2 of the flow produce: which dish, and for
 * how many people. Day, slot, {@code eatAt}, {@code cooksFor} and {@code leftoverOf} arrive in
 * v0.3 and v0.5 together with the screens that set them, rather than sitting here unused.
 */
@Entity(
        tableName = "plan_entries",
        foreignKeys = @ForeignKey(
                entity = RecipeEntity.class,
                parentColumns = "id",
                childColumns = "recipeId",
                // Deleting a recipe that is in the plan should take the plan entry with it,
                // rather than leaving a row that renders as a blank card.
                onDelete = ForeignKey.CASCADE),
        indices = @Index("recipeId"))
public class PlanEntryEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String recipeId = "";

    /** How many people eat this dish. Defaults to 1, so sizing is skippable. */
    public int servings;

    /**
     * Insertion order, so the week list stays in the order dishes were picked instead of
     * reshuffling under the user every time a serving count changes.
     */
    public long addedAt;

    public PlanEntryEntity() {
    }

    /** Convenience constructor for new entries. @Ignore so Room uses the no-arg one. */
    @Ignore
    public PlanEntryEntity(@NonNull String recipeId, int servings, long addedAt) {
        this.recipeId = recipeId;
        this.servings = servings;
        this.addedAt = addedAt;
    }
}
