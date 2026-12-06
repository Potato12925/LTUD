package com.example.ltud;

import android.app.Application;

import com.example.ltud.core.preferences.AppPreferences;
import com.example.ltud.core.ui.LocaleHelper;
import com.example.ltud.core.ui.ThemeModeHelper;

/** Initializes application-wide saved theme mode and locale before any Activity renders. */
public class LearnGraphApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppPreferences preferences = new AppPreferences(this);
        ThemeModeHelper.applySavedThemeMode(preferences);
        LocaleHelper.applySavedLocale(preferences);
    }
}
