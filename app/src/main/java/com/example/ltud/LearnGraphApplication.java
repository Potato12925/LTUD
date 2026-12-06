package com.example.ltud;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import com.example.ltud.core.preferences.AppPreferences;
import com.example.ltud.core.ui.LocaleHelper;
import com.example.ltud.core.ui.ThemeModeHelper;
import com.example.ltud.data.remote.ApiConfig;

/** Initializes application-wide saved theme mode and locale before any Activity renders. */
public class LearnGraphApplication extends Application {
    private boolean localNetworkPermissionRequested;

    @Override
    public void onCreate() {
        super.onCreate();
        AppPreferences preferences = new AppPreferences(this);
        ThemeModeHelper.applySavedThemeMode(preferences);
        LocaleHelper.applySavedLocale(preferences);
        if (Build.VERSION.SDK_INT >= 37 && ApiConfig.USES_LOCAL_NETWORK_BACKEND
                && (getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity activity) {
                    if (localNetworkPermissionRequested || activity.checkSelfPermission(
                            Manifest.permission.ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED)
                        return;
                    localNetworkPermissionRequested = true;
                    activity.requestPermissions(
                            new String[]{Manifest.permission.ACCESS_LOCAL_NETWORK}, 1);
                }

                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }
                @Override public void onActivityPaused(Activity activity) { }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                @Override public void onActivityDestroyed(Activity activity) { }
            });
        }
    }
}
