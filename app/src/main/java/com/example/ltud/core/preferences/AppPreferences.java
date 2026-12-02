package com.example.ltud.core.preferences;

import android.content.Context;
import android.content.SharedPreferences;

/** Stores entry choices without changing keys used by existing installations. */
public final class AppPreferences {
    private static final String PREFS_NAME = "learngraph_entry";
    private static final String KEY_GUEST_SELECTED = "guest_selected";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";

    private final SharedPreferences preferences;

    public AppPreferences(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isGuestSelected() {
        return preferences.getBoolean(KEY_GUEST_SELECTED, false);
    }

    public void selectGuest() {
        preferences.edit()
                .putBoolean(KEY_ONBOARDING_COMPLETED, true)
                .putBoolean(KEY_GUEST_SELECTED, true)
                .apply();
    }

    public boolean isOnboardingCompleted() {
        return preferences.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }

    public void completeOnboarding() {
        preferences.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply();
    }
}
