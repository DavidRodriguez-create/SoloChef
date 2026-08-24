package com.solochef.app.domain;

import androidx.annotation.StringRes;

import com.solochef.app.R;

/**
 * Supermarket sections, declared in the order you actually walk a shop
 * (IDEA.md section 7, step 5). The shopping list is grouped and sorted by
 * {@link #ordinal()}, so the order of these constants is the order of the list.
 *
 * <p>An aisle with nothing in it is simply not rendered, which is why {@link #FISH} can stay
 * here even though the v0.1 seed set buys its fish frozen.
 */
public enum Aisle {
    PRODUCE("produce", R.string.aisle_produce),
    BUTCHER("butcher", R.string.aisle_butcher),
    FISH("fish", R.string.aisle_fish),
    DAIRY("dairy", R.string.aisle_dairy),
    CANNED("canned", R.string.aisle_canned),
    DRY_GOODS("dry-goods", R.string.aisle_dry_goods),
    WORLD_FOODS("world-foods", R.string.aisle_world_foods),
    FROZEN("frozen", R.string.aisle_frozen),
    BAKERY("bakery", R.string.aisle_bakery),
    /** Anything whose aisle is unset or unrecognised, so a typo never hides an item. */
    OTHER("other", R.string.aisle_other);

    /** The value stored in {@code ingredients.json}. */
    public final String key;

    /** UI label. Aisle names are interface, not content, so they live in strings.xml. */
    @StringRes
    public final int labelRes;

    Aisle(String key, @StringRes int labelRes) {
        this.key = key;
        this.labelRes = labelRes;
    }

    /** Never throws: an unknown key lands in {@link #OTHER} rather than dropping the item. */
    public static Aisle fromKey(String key) {
        if (key != null) {
            for (Aisle aisle : values()) {
                if (aisle.key.equalsIgnoreCase(key)) {
                    return aisle;
                }
            }
        }
        return OTHER;
    }
}
