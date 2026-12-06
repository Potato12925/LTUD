package com.example.ltud.core.ui;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.example.ltud.core.preferences.AppPreferences;

/** Applies and persists the user's selected application locale across restarts. */
public final class LocaleHelper {

    private LocaleHelper() {
    }

    public static void applySavedLocale(@NonNull AppPreferences preferences) {
        applyLocale(preferences.getLanguageTag());
    }

    public static void applyAndSaveLocale(
            @NonNull AppPreferences preferences,
            @NonNull String languageTag
    ) {
        String normalized = AppPreferences.normalizeLanguageTag(languageTag);
        preferences.setLanguageTag(normalized);
        applyLocale(normalized);
    }

    public static void applyLocale(@NonNull String languageTag) {
        String normalized = AppPreferences.normalizeLanguageTag(languageTag);
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(normalized));
    }
}
