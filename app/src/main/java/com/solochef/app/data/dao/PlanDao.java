package com.solochef.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.solochef.app.data.entity.BoughtItemEntity;
import com.solochef.app.data.entity.PlanEntryEntity;

import java.util.List;

/**
 * The week's plan and the shopping ticks: the only mutable state in v0.1.
 *
 * <p>Everything the UI observes is {@code LiveData}, so adding a dish on the browse screen
 * updates the week list and recomputes the shopping list without either screen knowing the other
 * exists.
 */
@Dao
public interface PlanDao {

    @Query("SELECT * FROM plan_entries ORDER BY addedAt, id")
    LiveData<List<PlanEntryEntity>> observeEntries();

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(PlanEntryEntity entry);

    @Delete
    void delete(PlanEntryEntity entry);

    @Query("UPDATE plan_entries SET servings = :servings WHERE id = :entryId")
    void updateServings(long entryId, int servings);

    @Query("DELETE FROM plan_entries")
    void clearPlan();

    @Query("SELECT ingredientId FROM bought_items")
    LiveData<List<String>> observeBoughtIds();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void markBought(BoughtItemEntity item);

    @Query("DELETE FROM bought_items WHERE ingredientId = :ingredientId")
    void markNotBought(String ingredientId);

    @Query("DELETE FROM bought_items")
    void clearBought();
}
