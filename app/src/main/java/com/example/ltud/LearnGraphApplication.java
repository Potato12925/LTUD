package com.example.ltud;

import android.app.Application;

import com.example.ltud.core.preferences.AppPreferences;
import com.example.ltud.core.ui.ThemeModeHelper;

/** Initializes application-wide saved theme mode before any Activity renders. */
public class LearnGraphApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ThemeModeHelper.applySavedThemeMode(new AppPreferences(this));
    }
}
