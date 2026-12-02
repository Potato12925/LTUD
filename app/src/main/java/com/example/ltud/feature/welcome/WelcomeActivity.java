package com.example.ltud.feature.welcome;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.ltud.R;
import com.example.ltud.core.preferences.AppPreferences;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.feature.auth.LoginActivity;
import com.example.ltud.feature.home.MainActivity;
import com.google.android.material.button.MaterialButton;

public class WelcomeActivity extends AppCompatActivity {
    public static final String EXTRA_FORCE_SHOW = "com.example.ltud.FORCE_SHOW_WELCOME";
    private static final String STATE_STEP = "step";
    private static final int STEP_COUNT = 3;
    private static final int[] DOT_TARGET_IDS = {
            R.id.dotTargetOne, R.id.dotTargetTwo, R.id.dotTargetThree
    };

    private LinearLayout rootWelcome;
    private ScrollView welcomeContent;
    private View knowledgeOrb;
    private View socraticPreview;
    private View roadmapPreview;
    private TextView tvTitle;
    private TextView tvDescription;
    private LinearLayout layoutFeatures;
    private MaterialButton btnNext;
    private MaterialButton btnBack;
    private MaterialButton btnSkip;
    private MaterialButton btnLogin;
    private String[] titles;
    private String[] descriptions;
    private String[] featureTitles;
    private String[] featureDescriptions;
    private final int[] featureIconDrawables = {
            R.drawable.ic_welcome_graph,
            R.drawable.ic_welcome_socratic,
            R.drawable.ic_welcome_spaced_repetition
    };
    private final int[] featureIconBackgroundColors = {
            R.color.welcome_graph_icon_background,
            R.color.welcome_socratic_icon_background,
            R.color.welcome_spaced_icon_background
    };
    private int currentStep;
    private boolean forceShow;
    private AppPreferences appPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appPreferences = new AppPreferences(getApplicationContext());
        forceShow = getIntent().getBooleanExtra(EXTRA_FORCE_SHOW, false);
        if (!forceShow) {
            if (appPreferences.isGuestSelected()) {
                openGuestHome();
                return;
            }
            if (appPreferences.isOnboardingCompleted()) {
                openLogin(true);
                return;
            }
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);
        initViews();
        loadTextResources();
        setupListeners();
        currentStep = savedInstanceState == null ? 0 : savedInstanceState.getInt(STATE_STEP, 0);
        showStep();
    }

    private void initViews() {
        rootWelcome = findViewById(R.id.rootWelcome);
        welcomeContent = findViewById(R.id.welcomeContent);
        knowledgeOrb = findViewById(R.id.knowledgeOrb);
        socraticPreview = findViewById(R.id.socraticPreview);
        roadmapPreview = findViewById(R.id.roadmapPreview);
        socraticPreview.setClipToOutline(true);
        roadmapPreview.setClipToOutline(true);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        layoutFeatures = findViewById(R.id.layoutFeatures);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
        btnSkip = findViewById(R.id.btnSkip);
        btnLogin = findViewById(R.id.btnLogin);
        styleLoginLink();
        SystemBarInsets.applyToPadding(rootWelcome);
    }

    private void styleLoginLink() {
        String prefix = getString(R.string.welcome_login_prefix);
        String action = getString(R.string.welcome_login_action);
        SpannableString spannable = new SpannableString(prefix + action);
        int start = prefix.length();
        int end = spannable.length();
        spannable.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.auth_muted)),
                0, start, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.auth_link)),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new UnderlineSpan(),
                start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        btnLogin.setText(spannable);
    }

    private void loadTextResources() {
        titles = getResources().getStringArray(R.array.welcome_titles);
        descriptions = getResources().getStringArray(R.array.welcome_descriptions);
        featureTitles = getResources().getStringArray(R.array.welcome_feature_titles);
        featureDescriptions = getResources().getStringArray(R.array.welcome_feature_descriptions);
    }

    private void setupListeners() {
        btnNext.setOnClickListener(view -> {
            if (currentStep == STEP_COUNT - 1) {
                appPreferences.completeOnboarding();
                if (forceShow && appPreferences.isGuestSelected()) {
                    finish();
                } else {
                    openLogin(true);
                }
            } else {
                currentStep++;
                showStep();
            }
        });
        btnBack.setOnClickListener(view -> {
            if (currentStep > 0) {
                currentStep--;
                showStep();
            }
        });
        btnSkip.setOnClickListener(view -> {
            currentStep = STEP_COUNT - 1;
            showStep();
        });
        btnLogin.setOnClickListener(view -> {
            appPreferences.completeOnboarding();
            openLogin(false);
        });
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentStep > 0) {
                    currentStep--;
                    showStep();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void showStep() {
        tvTitle.setText(titles[currentStep]);
        tvDescription.setText(descriptions[currentStep]);
        btnNext.setText(currentStep == STEP_COUNT - 1
                ? getString(R.string.welcome_continue_guest)
                : getString(R.string.welcome_continue_step, currentStep + 1, STEP_COUNT));
        btnBack.setVisibility(currentStep == 0 ? View.INVISIBLE : View.VISIBLE);
        btnSkip.setVisibility(currentStep == STEP_COUNT - 1 ? View.INVISIBLE : View.VISIBLE);
        renderVisual();
        renderFeatures();
        renderDots();
        welcomeContent.smoothScrollTo(0, 0);
    }

    private void renderVisual() {
        knowledgeOrb.setVisibility(currentStep == 0 ? View.VISIBLE : View.GONE);
        socraticPreview.setVisibility(currentStep == 1 ? View.VISIBLE : View.GONE);
        roadmapPreview.setVisibility(currentStep == 2 ? View.VISIBLE : View.GONE);
        if (currentStep == 2) {
            String[] routeTitles = getResources().getStringArray(R.array.welcome_route_step_titles);
            String[] routeDescriptions = getResources()
                    .getStringArray(R.array.welcome_route_step_descriptions);
            int[] stepIds = {R.id.routeStepOne, R.id.routeStepTwo, R.id.routeStepThree};
            int[] stepBgColors = {
                    R.color.welcome_roadmap_step1_bg,
                    R.color.welcome_roadmap_step2_bg,
                    R.color.welcome_roadmap_step3_bg
            };
            int[] stepTextColors = {
                    R.color.welcome_roadmap_step1_text,
                    R.color.welcome_primary,
                    R.color.auth_muted
            };
            for (int index = 0; index < stepIds.length; index++) {
                View routeStep = roadmapPreview.findViewById(stepIds[index]);
                TextView stepNumber = routeStep.findViewById(R.id.tvRouteStepNumber);
                stepNumber.setText(String.valueOf(index + 1));
                ViewCompat.setBackgroundTintList(stepNumber, ColorStateList.valueOf(
                        ContextCompat.getColor(this, stepBgColors[index])));
                stepNumber.setTextColor(ContextCompat.getColor(this, stepTextColors[index]));
                ((TextView) routeStep.findViewById(R.id.tvRouteStepTitle))
                        .setText(routeTitles[index]);
                ((TextView) routeStep.findViewById(R.id.tvRouteStepDescription))
                        .setText(routeDescriptions[index]);
            }
        }
    }

    private void renderFeatures() {
        layoutFeatures.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int first = currentStep * STEP_COUNT;
        for (int index = first; index < first + STEP_COUNT; index++) {
            View card = inflater.inflate(R.layout.item_welcome_feature, layoutFeatures, false);
            ImageView featureIcon = card.findViewById(R.id.ivFeatureIcon);
            int iconType = index % STEP_COUNT;
            featureIcon.setImageResource(featureIconDrawables[iconType]);
            ViewCompat.setBackgroundTintList(featureIcon, ColorStateList.valueOf(
                    ContextCompat.getColor(this, featureIconBackgroundColors[iconType])));
            ((TextView) card.findViewById(R.id.tvFeatureTitle)).setText(featureTitles[index]);
            ((TextView) card.findViewById(R.id.tvFeatureDescription))
                    .setText(featureDescriptions[index]);
            layoutFeatures.addView(card);
        }
    }

    private void renderDots() {
        float density = getResources().getDisplayMetrics().density;
        int activeWidth = Math.round(28 * density);
        int inactiveSize = Math.round(10 * density);
        for (int step = 0; step < STEP_COUNT; step++) {
            final int selectedStep = step;
            boolean selected = step == currentStep;
            FrameLayout target = findViewById(DOT_TARGET_IDS[step]);
            View dot = target.getChildAt(0);
            ViewGroup.LayoutParams params = dot.getLayoutParams();
            params.width = selected ? activeWidth : inactiveSize;
            params.height = inactiveSize;
            dot.setLayoutParams(params);
            ViewCompat.setBackgroundTintList(dot, ColorStateList.valueOf(ContextCompat.getColor(this,
                    selected ? R.color.welcome_primary : R.color.welcome_dot_inactive)));
            target.setContentDescription(getString(R.string.welcome_step_description,
                    step + 1, STEP_COUNT));
            target.setOnClickListener(view -> {
                currentStep = selectedStep;
                showStep();
            });
        }
    }

    private void openGuestHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void openLogin(boolean finishCurrent) {
        startActivity(new Intent(this, LoginActivity.class));
        if (finishCurrent) {
            finish();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt(STATE_STEP, currentStep);
        super.onSaveInstanceState(outState);
    }
}
