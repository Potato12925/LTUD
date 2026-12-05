package com.example.ltud.feature.home;

import android.app.Activity;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.core.components.AppHeaderView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Configures shared bottom navigation behavior and tab routing for secondary Activities
 * outside {@link MainActivity}.
 */
public final class BottomNavHelper {

    private BottomNavHelper() {
    }

    /**
     * Binds {@link ProfileActivity}'s bottom navigation bar: reselecting Profile is a no-op,
     * while tapping any other main tab navigates back to {@link MainActivity}.
     */
    public static void bindProfileActivity(
            @NonNull AppCompatActivity activity,
            @NonNull BottomNavigationView bottomNav
    ) {
        bind(activity, bottomNav, R.id.nav_profile, false);
    }

    /**
     * Binds a sub-screen Activity that sits inside a main tab section (such as AI Tutor under
     * Review): tapping another tab or reselecting {@code parentTabId} routes back to
     * {@link MainActivity} on that tab.
     */
    public static void bindSectionSubActivity(
            @NonNull AppCompatActivity activity,
            @NonNull BottomNavigationView bottomNav,
            @IdRes int parentTabId
    ) {
        bind(activity, bottomNav, parentTabId, true);
    }

    /**
     * Navigates to the Profile tab on {@link MainActivity} and finishes the current Activity.
     */
    public static void openProfileTab(@NonNull Activity activity) {
        openMainTab(activity, R.id.nav_profile);
    }

    /**
     * Wires {@code header}'s avatar click in a secondary Activity to open Profile and finish.
     */
    public static void bindSecondaryProfileAvatar(
            @NonNull Activity activity,
            @NonNull AppHeaderView header
    ) {
        header.setOnAvatarClickListener(v -> openProfileTab(activity));
    }

    /**
     * Wires {@code header}'s avatar click in a {@link MainActivity}-hosted Fragment to open Profile.
     */
    public static void bindFragmentProfileAvatar(
            @NonNull Fragment fragment,
            @NonNull AppHeaderView header
    ) {
        header.setOnAvatarClickListener(v -> {
            if (fragment.getActivity() instanceof MainActivity) {
                ((MainActivity) fragment.getActivity()).selectTab(R.id.nav_profile);
            }
        });
    }

    /**
     * Navigates to {@code tabId} on {@link MainActivity} and finishes the current Activity.
     */
    public static void openMainTab(@NonNull Activity activity, @IdRes int tabId) {
        activity.startActivity(MainActivity.createTabIntent(activity, tabId));
        activity.finish();
    }

    public static boolean isMainTab(@IdRes int itemId) {
        return itemId == R.id.nav_home
                || itemId == R.id.nav_subjects
                || itemId == R.id.nav_review
                || itemId == R.id.nav_profile;
    }

    private static void bind(
            @NonNull AppCompatActivity activity,
            @NonNull BottomNavigationView bottomNav,
            @IdRes int currentTabId,
            boolean returnToRootOnReselect
    ) {
        bottomNav.setSelectedItemId(currentTabId);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == currentTabId) {
                return true;
            }
            if (isMainTab(itemId)) {
                openMainTab(activity, itemId);
                return true;
            }
            return false;
        });
        bottomNav.setOnItemReselectedListener(item -> {
            if (returnToRootOnReselect && item.getItemId() == currentTabId) {
                openMainTab(activity, currentTabId);
            }
        });
    }
}
