package com.solochef.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.solochef.app.data.dao.ContentDao;
import com.solochef.app.data.dao.PlanDao;
import com.solochef.app.data.entity.BoughtItemEntity;
import com.solochef.app.data.entity.IngredientEntity;
import com.solochef.app.data.entity.PlanEntryEntity;
import com.solochef.app.data.entity.RecipeEntity;

/**
 * Room is the durable store SoloChef needs (IDEA.md section 11): a plan you spent Sunday evening
 * making must not be evictable.
 */
@Database(
        entities = {
                RecipeEntity.class,
                IngredientEntity.class,
                PlanEntryEntity.class,
                BoughtItemEntity.class
        },
        version = 1,
        exportSchema = true)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    private static final String NAME = "solochef.db";

    private static volatile AppDatabase instance;

    public abstract ContentDao contentDao();

    public abstract PlanDao planDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(), AppDatabase.class, NAME)
                            .build();
                }
            }
        }
        return instance;
    }
}
