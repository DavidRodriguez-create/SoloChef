package com.solochef.app.util;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves the localised content maps used throughout {@code recipes.json} and
 * {@code ingredients.json} (IDEA.md section 2).
 *
 * <p>The contract is deliberately narrow: English is the only <em>required</em> locale, and a
 * missing translation falls back to English silently. It never falls back to a blank string or
 * to a raw key, because a blank recipe name on the plan screen is worse than an untranslated
 * one.
 *
 * <p>v0.1 ships English only. This class exists now so that adding {@code "es"} in v0.4 is a
 * content change rather than a code change.
 */
public final class Localized {

    /** The one locale every piece of content must have. */
    public static final String FALLBACK = "en";

    private Localized() {
    }

    /**
     * The language tag SoloChef should render content in: the device language when we have
     * content for it, English otherwise.
     */
    public static String currentLanguage() {
        String lang = Locale.getDefault().getLanguage();
        return SUPPORTED.contains(lang) ? lang : FALLBACK;
    }

    /** Locales the app has content for. Grows in v0.4 when the Spanish locale is written. */
    private static final List<String> SUPPORTED = Collections.singletonList(FALLBACK);

    /**
     * @return the value for the current language, falling back to English, then to any locale
     *         present, then to {@code ""} for content that is entirely absent.
     */
    public static String get(Map<String, String> field) {
        return get(field, currentLanguage());
    }

    /** Same as {@link #get(Map)} but for an explicitly chosen language. */
    public static String get(Map<String, String> field, String language) {
        if (field == null || field.isEmpty()) {
            return "";
        }
        String value = field.get(language);
        if (isPresent(value)) {
            return value;
        }
        value = field.get(FALLBACK);
        if (isPresent(value)) {
            return value;
        }
        // Content that exists in some locale but neither the requested one nor English. Showing
        // it is still better than showing nothing.
        for (String any : field.values()) {
            if (isPresent(any)) {
                return any;
            }
        }
        return "";
    }

    /** {@link #get(Map)} for list-valued content such as a recipe's steps. */
    public static List<String> getList(Map<String, List<String>> field) {
        return getList(field, currentLanguage());
    }

    /** Same as {@link #getList(Map)} but for an explicitly chosen language. */
    public static List<String> getList(Map<String, List<String>> field, String language) {
        if (field == null || field.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> value = field.get(language);
        if (isPresent(value)) {
            return value;
        }
        value = field.get(FALLBACK);
        if (isPresent(value)) {
            return value;
        }
        for (List<String> any : field.values()) {
            if (isPresent(any)) {
                return any;
            }
        }
        return Collections.emptyList();
    }

    private static boolean isPresent(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static boolean isPresent(List<String> l) {
        return l != null && !l.isEmpty();
    }
}
