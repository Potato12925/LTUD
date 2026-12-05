package com.example.ltud.feature.scanner;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;
import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.core.ui.SystemBarInsets;
import com.example.ltud.core.ui.TextSpanHelper;
import com.example.ltud.feature.home.BottomNavHelper;
import com.example.ltud.feature.profile.ProfileAvatarStorage;
import com.google.android.material.snackbar.Snackbar;

public class SlideScannerActivity extends AppCompatActivity {

    private static final String STATE_SELECTED_IMAGE_URI = "state_selected_image_uri";
    private static final String IMAGE_MIME_TYPE = "image/*";

    private View rootScanner;
    private AppHeaderView headerScanner;
    private View bottomCtaBar;
    private TextView tvBannerPageSubject;
    private ImageView ivSlidePreview;
    private View chipRetakeAngle;
    private View chipUploadSlide;
    private View chipCropRotate;
    private LinearLayout layoutConceptNodes;
    private TextView tvWarningBody;
    private View btnPickImage;
    private View btnAnalyzeAi;

    @Nullable
    private Uri selectedImageUri;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivSlidePreview.setImageURI(uri);
                    Snackbar.make(rootScanner, R.string.scanner_image_selected, Snackbar.LENGTH_SHORT)
                            .setAnchorView(bottomCtaBar)
                            .show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_slide_scanner);
        initViews();
        applyInsets();
        if (savedInstanceState != null) {
            selectedImageUri = savedInstanceState.getParcelable(STATE_SELECTED_IMAGE_URI);
        }
        setupData();
        setupListeners();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedImageUri != null) {
            outState.putParcelable(STATE_SELECTED_IMAGE_URI, selectedImageUri);
        }
    }

    private void initViews() {
        rootScanner = findViewById(R.id.rootScanner);
        headerScanner = findViewById(R.id.headerScanner);
        bottomCtaBar = findViewById(R.id.bottomCtaBar);
        tvBannerPageSubject = findViewById(R.id.tvBannerPageSubject);
        ivSlidePreview = findViewById(R.id.ivSlidePreview);
        chipRetakeAngle = findViewById(R.id.chipRetakeAngle);
        chipUploadSlide = findViewById(R.id.chipUploadSlide);
        chipCropRotate = findViewById(R.id.chipCropRotate);
        layoutConceptNodes = findViewById(R.id.layoutConceptNodes);
        tvWarningBody = findViewById(R.id.tvWarningBody);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnAnalyzeAi = findViewById(R.id.btnAnalyzeAi);
    }

    private void applyInsets() {
        headerScanner.applyTopBarInsets();
        SystemBarInsets.applyBottomBarPadding(bottomCtaBar);
    }

    private void setupData() {
        if (selectedImageUri != null) {
            ivSlidePreview.setImageURI(selectedImageUri);
        }

        String prefix = getString(R.string.scanner_banner_page_prefix);
        String subject = getString(R.string.scanner_banner_subject);
        SpannableString bannerText = new SpannableString(prefix + subject);
        TextSpanHelper.setRangeSpans(
                bannerText,
                prefix.length(),
                bannerText.length(),
                new StyleSpan(Typeface.BOLD),
                new ForegroundColorSpan(ContextCompat.getColor(this, R.color.home_text_primary))
        );
        tvBannerPageSubject.setText(bannerText);

        bindConceptNodes();
        bindWarningBody();
    }

    private void bindConceptNodes() {
        String[] titles = getResources().getStringArray(R.array.scanner_concept_titles);
        String[] descriptions = getResources().getStringArray(R.array.scanner_concept_descriptions);
        String[] badges = getResources().getStringArray(R.array.scanner_concept_badges);

        int[] dotColors = {
                R.color.status_indigo_dot,
                R.color.status_emerald_dot,
                R.color.status_rose_text,
                R.color.status_amber_dot
        };
        int[] badgeBackgrounds = {
                R.drawable.bg_badge_indigo_outlined,
                R.drawable.bg_badge_emerald_outlined,
                R.drawable.bg_badge_rose_outlined,
                R.drawable.bg_badge_amber_outlined
        };
        int[] badgeTextColors = {
                R.color.welcome_primary,
                R.color.status_emerald_text,
                R.color.status_rose_text,
                R.color.status_amber_text
        };

        layoutConceptNodes.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        int count = Math.min(titles.length, Math.min(descriptions.length, badges.length));
        for (int i = 0; i < count; i++) {
            View row = inflater.inflate(R.layout.item_scanner_concept_node, layoutConceptNodes, false);
            View dot = row.findViewById(R.id.viewConceptDot);
            TextView tvTitle = row.findViewById(R.id.tvConceptTitle);
            TextView tvDescription = row.findViewById(R.id.tvConceptDescription);
            TextView tvBadge = row.findViewById(R.id.tvConceptBadge);

            int styleIndex = i % dotColors.length;
            dot.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, dotColors[styleIndex])));
            tvTitle.setText(titles[i]);
            tvDescription.setText(descriptions[i]);
            tvBadge.setText(badges[i]);
            tvBadge.setBackgroundResource(badgeBackgrounds[styleIndex]);
            tvBadge.setTextColor(ContextCompat.getColor(this, badgeTextColors[styleIndex]));

            layoutConceptNodes.addView(row);
        }
    }

    private void bindWarningBody() {
        String fullText = getString(R.string.scanner_warning_body);
        SpannableString styled = new SpannableString(fullText);
        TextSpanHelper.applyBoldUnderlineColor(
                styled,
                fullText,
                getString(R.string.scanner_warning_highlight_algo),
                ContextCompat.getColor(this, R.color.status_rose_strong)
        );
        TextSpanHelper.applyBold(
                styled,
                fullText,
                getString(R.string.scanner_warning_highlight_duration)
        );
        tvWarningBody.setText(styled);
    }

    private void setupListeners() {
        ProfileAvatarStorage.bindHeaderOnResume(this, headerScanner);
        headerScanner.setOnBackClickListener(v -> finish());
        BottomNavHelper.bindSecondaryProfileAvatar(this, headerScanner);

        View.OnClickListener pickImageListener = v -> pickImageLauncher.launch(IMAGE_MIME_TYPE);
        btnPickImage.setOnClickListener(pickImageListener);
        chipUploadSlide.setOnClickListener(pickImageListener);

        View.OnClickListener unavailableListener = v -> Snackbar.make(
                        rootScanner, R.string.scanner_ai_unavailable, Snackbar.LENGTH_SHORT)
                .setAnchorView(bottomCtaBar)
                .show();
        chipRetakeAngle.setOnClickListener(unavailableListener);
        chipCropRotate.setOnClickListener(unavailableListener);
        btnAnalyzeAi.setOnClickListener(unavailableListener);
    }
}
