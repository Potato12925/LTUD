package com.example.ltud.feature.home;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.feature.graph.KnowledgeGraphFragment;
import com.example.ltud.feature.profile.ProfileActivity;
import com.example.ltud.feature.review.CreateFlashcardFragment;
import com.example.ltud.feature.review.ReviewAnalyticsFragment;
import com.example.ltud.feature.review.SpacedRepetitionFragment;
import com.example.ltud.feature.subjects.SubjectsFragment;
import com.example.ltud.feature.tutor.AiTutorChatActivity;
import com.example.ltud.feature.tutor.MicroSessionActivity;
import com.example.ltud.feature.welcome.WelcomeActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_TAB = "extra_selected_tab";
    public static final String EXTRA_TARGET_TAB = "com.example.ltud.EXTRA_TARGET_TAB";
    private static final String STATE_SELECTED_TAB = "state_selected_tab";

    private BottomNavigationView bottomNavigation;
    private int selectedTabId = R.id.nav_home;
    private boolean updatingSelectionProgrammatically;

    @NonNull
    public static Intent createTabIntent(@NonNull Context context, @IdRes int tabId) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_TARGET_TAB, tabId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return intent;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        View main = findViewById(R.id.main);
        SystemBarInsets.applyToPadding(main);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        int initialRequestedTab = 0;
        if (savedInstanceState != null) {
            selectedTabId = savedInstanceState.getInt(STATE_SELECTED_TAB, R.id.nav_home);
        } else {
            initialRequestedTab = getRequestedTab(getIntent());
            if (initialRequestedTab != 0 && initialRequestedTab != R.id.nav_profile) {
                selectedTabId = initialRequestedTab;
            }
        }

        setupNavigation(savedInstanceState == null);
        if (savedInstanceState == null && initialRequestedTab == R.id.nav_profile) {
            openProfileSettings();
        }
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        int requestedTab = getRequestedTab(intent);
        if (requestedTab != 0 && bottomNavigation != null) {
            selectTab(requestedTab);
        }
    }

    private static int getRequestedTab(@Nullable Intent intent) {
        if (intent == null) {
            return 0;
        }
        int targetTab = intent.getIntExtra(EXTRA_TARGET_TAB, 0);
        if (targetTab != 0) {
            return targetTab;
        }
        return intent.getIntExtra(EXTRA_SELECTED_TAB, 0);
    }

    private void setupNavigation(boolean isInitialCreate) {
        bottomNavigation.setOnItemSelectedListener(item -> {
            if (updatingSelectionProgrammatically) {
                return true;
            }
            int itemId = item.getItemId();
            if (itemId == R.id.nav_profile) {
                openProfileSettings();
                return false;
            }
            switchToTab(itemId);
            return true;
        });

        bottomNavigation.setOnItemReselectedListener(item -> {
            if (item.getItemId() == R.id.nav_profile) {
                openProfileSettings();
                return;
            }
            getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            switchToTab(item.getItemId());
        });

        if (isInitialCreate) {
            selectTab(selectedTabId);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SELECTED_TAB, selectedTabId);
    }

    public void selectTab(@IdRes int menuItemId) {
        if (menuItemId == R.id.nav_profile) {
            openProfileSettings();
            return;
        }
        selectedTabId = menuItemId;
        updatingSelectionProgrammatically = true;
        bottomNavigation.setSelectedItemId(menuItemId);
        updatingSelectionProgrammatically = false;
        switchToTab(menuItemId);
    }

    private void switchToTab(@IdRes int menuItemId) {
        selectedTabId = menuItemId;
        FragmentManager fm = getSupportFragmentManager();
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        Fragment target;
        if (menuItemId == R.id.nav_subjects) {
            target = new SubjectsFragment();
        } else if (menuItemId == R.id.nav_review) {
            target = new ReviewAnalyticsFragment();
        } else {
            target = new HomeFragment();
        }

        fm.beginTransaction()
                .replace(R.id.fragmentContainer, target)
                .commit();
    }

    public void openProfileSettings() {
        startActivity(new Intent(this, ProfileActivity.class));
    }

    public void openKnowledgeGraph(@Nullable String subjectName) {
        setBottomNavChecked(R.id.nav_subjects);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, KnowledgeGraphFragment.newInstance(subjectName))
                .addToBackStack(null)
                .commit();
    }

    public void openCreateFlashcard() {
        setBottomNavChecked(R.id.nav_review);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, new CreateFlashcardFragment())
                .addToBackStack(null)
                .commit();
    }

    public void openSpacedRepetition() {
        setBottomNavChecked(R.id.nav_review);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, new SpacedRepetitionFragment())
                .addToBackStack(null)
                .commit();
    }

    public void openAiTutor() {
        startActivity(new Intent(this, AiTutorChatActivity.class));
    }

    public void openMicroSession() {
        startActivity(new Intent(this, MicroSessionActivity.class));
    }

    public void replayWelcome() {
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.putExtra(WelcomeActivity.EXTRA_FORCE_SHOW, true);
        startActivity(intent);
    }

    public void showUiPreviewNotice(@NonNull View anchor) {
        Snackbar.make(anchor, R.string.common_ui_preview_notice, Snackbar.LENGTH_SHORT).show();
    }

    private void setBottomNavChecked(@IdRes int menuItemId) {
        selectedTabId = menuItemId;
        updatingSelectionProgrammatically = true;
        bottomNavigation.setSelectedItemId(menuItemId);
        updatingSelectionProgrammatically = false;
    }
}
