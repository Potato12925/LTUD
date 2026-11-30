package com.example.ltud.feature.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.widget.NestedScrollView;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.feature.scanner.ScanSlideActivity;
import com.example.ltud.feature.welcome.WelcomeActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

public class MainActivity extends AppCompatActivity {
    private View rootMain;
    private NestedScrollView scrollHomeContent;
    private LinearLayout layoutSubjects;
    private TextView btnManageSubjects;
    private ExtendedFloatingActionButton fabScanSlide;
    private BottomNavigationView bottomNavHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        initViews();
        renderSubjects();
        setupListeners();
    }

    private void initViews() {
        rootMain = findViewById(R.id.main);
        scrollHomeContent = findViewById(R.id.scrollHomeContent);
        layoutSubjects = findViewById(R.id.layoutSubjects);
        btnManageSubjects = findViewById(R.id.btnManageSubjects);
        fabScanSlide = findViewById(R.id.fabScanSlide);
        bottomNavHome = findViewById(R.id.bottomNavHome);
        SystemBarInsets.applyToPadding(rootMain);
    }

    private void renderSubjects() {
        String[] titles = getResources().getStringArray(R.array.home_subject_titles);
        String[] gpas = getResources().getStringArray(R.array.home_subject_gpas);
        int[] coverages = getResources().getIntArray(R.array.home_subject_coverages);
        int count = Math.min(titles.length, Math.min(gpas.length, coverages.length));

        btnManageSubjects.setText(getString(R.string.home_manage_subjects, count));
        layoutSubjects.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int index = 0; index < count; index++) {
            final String subjectTitle = titles[index];
            View card = inflater.inflate(R.layout.item_home_subject, layoutSubjects, false);
            ((TextView) card.findViewById(R.id.tvSubjectTitle)).setText(subjectTitle);
            ((TextView) card.findViewById(R.id.tvSubjectGpa)).setText(gpas[index]);
            ((TextView) card.findViewById(R.id.tvSubjectCoverage))
                    .setText(getString(R.string.home_coverage_percent, coverages[index]));
            ((LinearProgressIndicator) card.findViewById(R.id.progressSubjectCoverage))
                    .setProgress(coverages[index]);
            card.setOnClickListener(view -> showFeatureUnavailable(subjectTitle));
            layoutSubjects.addView(card);
        }
    }

    private void setupListeners() {
        findViewById(R.id.ibSearch).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.home_search_description)));
        findViewById(R.id.btnAvatar).setOnClickListener(this::showAvatarMenu);
        findViewById(R.id.btnGraphDetail).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.home_graph_title)));
        findViewById(R.id.btnStartStudy).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.home_plan_title)));
        findViewById(R.id.cardQuickScan).setOnClickListener(view -> openScanSlide());
        btnManageSubjects.setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.home_subjects_section_title)));
        fabScanSlide.setOnClickListener(view -> openScanSlide());

        bottomNavHome.setItemActiveIndicatorEnabled(false);
        bottomNavHome.setSelectedItemId(R.id.navHome);
        bottomNavHome.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.navHome) {
                scrollHomeContent.smoothScrollTo(0, 0);
                return true;
            }
            CharSequence title = item.getTitle();
            if (title != null) {
                showFeatureUnavailable(title.toString());
            }
            return false;
        });
    }

    private void showAvatarMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.menu_home_avatar, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.actionReplayWelcome) {
                Intent intent = new Intent(this, WelcomeActivity.class);
                intent.putExtra(WelcomeActivity.EXTRA_FORCE_SHOW, true);
                startActivity(intent);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    private void openScanSlide() {
        startActivity(new Intent(this, ScanSlideActivity.class));
    }

    private void showFeatureUnavailable(String featureName) {
        Snackbar.make(rootMain,
                        getString(R.string.home_feature_coming_soon, featureName),
                        Snackbar.LENGTH_SHORT)
                .setAnchorView(fabScanSlide)
                .show();
    }
}
