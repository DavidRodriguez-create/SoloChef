package com.solochef.app.data;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.solochef.app.data.entity.PackageOption;
import com.solochef.app.data.entity.RecipeLine;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Stores the collection-valued fields of {@link com.solochef.app.data.entity.RecipeEntity} and
 * {@link com.solochef.app.data.entity.IngredientEntity} as JSON text columns.
 *
 * <p>These fields are never queried or joined on: the app reads a whole recipe or nothing. A
 * normalised schema would buy nothing and cost four extra tables, so the same JSON that ships in
 * {@code assets/} is what sits in the column.
 */
public final class Converters {

    private static final Gson GSON = new Gson();

    private static final Type STRING_MAP = new TypeToken<Map<String, String>>() {
    }.getType();
    private static final Type STRING_LIST_MAP = new TypeToken<Map<String, List<String>>>() {
    }.getType();
    private static final Type STRING_LIST = new TypeToken<List<String>>() {
    }.getType();
    private static final Type RECIPE_LINE_LIST = new TypeToken<List<RecipeLine>>() {
    }.getType();
    private static final Type PACKAGE_LIST = new TypeToken<List<PackageOption>>() {
    }.getType();

    @TypeConverter
    public static String fromStringMap(Map<String, String> value) {
        return value == null ? null : GSON.toJson(value);
    }

    @TypeConverter
    public static Map<String, String> toStringMap(String json) {
        return json == null ? null : GSON.fromJson(json, STRING_MAP);
    }

    @TypeConverter
    public static String fromStringListMap(Map<String, List<String>> value) {
        return value == null ? null : GSON.toJson(value);
    }

    @TypeConverter
    public static Map<String, List<String>> toStringListMap(String json) {
        return json == null ? null : GSON.fromJson(json, STRING_LIST_MAP);
    }

    @TypeConverter
    public static String fromStringList(List<String> value) {
        return value == null ? null : GSON.toJson(value);
    }

    @TypeConverter
    public static List<String> toStringList(String json) {
        return json == null ? null : GSON.fromJson(json, STRING_LIST);
    }

    @TypeConverter
    public static String fromRecipeLines(List<RecipeLine> value) {
        return value == null ? null : GSON.toJson(value);
    }

    @TypeConverter
    public static List<RecipeLine> toRecipeLines(String json) {
        return json == null ? null : GSON.fromJson(json, RECIPE_LINE_LIST);
    }

    @TypeConverter
    public static String fromPackages(List<PackageOption> value) {
        return value == null ? null : GSON.toJson(value);
    }

    @TypeConverter
    public static List<PackageOption> toPackages(String json) {
        return json == null ? null : GSON.fromJson(json, PACKAGE_LIST);
    }

    private Converters() {
    }
}
