package com.example.ltud.feature.scanner;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;
import com.google.android.material.snackbar.Snackbar;

public class ScanSlideActivity extends AppCompatActivity {
    private static final int EDGE_COUNT = 2;
    private static final int[] NODE_DOT_COLORS = {
            R.color.scan_accent,
            R.color.scan_success_dot,
            R.color.home_gap_dot,
            R.color.scan_amber_dot
    };
    private static final int[] NODE_BADGE_BACKGROUNDS = {
            R.drawable.bg_scan_badge_indigo,
            R.drawable.bg_scan_badge_emerald,
            R.drawable.bg_scan_badge_rose,
            R.drawable.bg_scan_badge_amber
    };
    private static final int[] NODE_BADGE_TEXT_COLORS = {
            R.color.welcome_primary,
            R.color.scan_success_text,
            R.color.scan_rose_badge_text,
            R.color.scan_amber_badge_text
    };

    private View rootScanSlide;
    private View bottomCtaBar;
    private LinearLayout layoutConceptNodes;
    private TextView tvNewNodesCount;
    private TextView tvEdgesCount;
    private TextView tvAlertBody;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scan_slide);
        initViews();
        renderConceptNodes();
        renderAlertBody();
        setupListeners();
    }

    private void initViews() {
        rootScanSlide = findViewById(R.id.rootScanSlide);
        bottomCtaBar = findViewById(R.id.bottomCtaBar);
        layoutConceptNodes = findViewById(R.id.layoutConceptNodes);
        tvNewNodesCount = findViewById(R.id.tvNewNodesCount);
        tvEdgesCount = findViewById(R.id.tvEdgesCount);
        tvAlertBody = findViewById(R.id.tvAlertBody);
        SystemBarInsets.applyToPadding(rootScanSlide);
    }

    private void renderConceptNodes() {
        String[] titles = getResources().getStringArray(R.array.scan_concept_titles);
        String[] subtitles = getResources().getStringArray(R.array.scan_concept_subtitles);
        String[] badges = getResources().getStringArray(R.array.scan_concept_badges);
        int count = Math.min(titles.length, Math.min(subtitles.length, badges.length));

        tvNewNodesCount.setText(getString(R.string.scan_nodes_new_count, count));
        tvEdgesCount.setText(getString(R.string.scan_edges_count, EDGE_COUNT));

        layoutConceptNodes.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (int index = 0; index < count; index++) {
            final String nodeTitle = titles[index];
            View row = inflater.inflate(R.layout.item_scan_concept_node, layoutConceptNodes, false);
            int styleIndex = index % NODE_DOT_COLORS.length;

            View dot = row.findViewById(R.id.viewNodeDot);
            ViewCompat.setBackgroundTintList(dot,
                    ColorStateList.valueOf(ContextCompat.getColor(this, NODE_DOT_COLORS[styleIndex])));

            ((TextView) row.findViewById(R.id.tvNodeTitle)).setText(nodeTitle);
            ((TextView) row.findViewById(R.id.tvNodeSubtitle)).setText(subtitles[index]);

            TextView badgeView = row.findViewById(R.id.tvNodeBadge);
            badgeView.setText(badges[index]);
            badgeView.setBackgroundResource(NODE_BADGE_BACKGROUNDS[styleIndex]);
            badgeView.setTextColor(ContextCompat.getColor(this, NODE_BADGE_TEXT_COLORS[styleIndex]));

            row.setOnClickListener(view -> showFeatureUnavailable(nodeTitle));
            layoutConceptNodes.addView(row);
        }
    }

    private void renderAlertBody() {
        String fullText = getString(R.string.scan_alert_body);
        String algoHighlight = getString(R.string.scan_alert_highlight_algo);
        String durationHighlight = getString(R.string.scan_alert_highlight_duration);
        SpannableStringBuilder builder = new SpannableStringBuilder(fullText);

        int algoStart = fullText.indexOf(algoHighlight);
        if (algoStart >= 0) {
            int algoEnd = algoStart + algoHighlight.length();
            builder.setSpan(new StyleSpan(Typeface.BOLD), algoStart, algoEnd,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new UnderlineSpan(), algoStart, algoEnd,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.scan_alert_strong)),
                    algoStart, algoEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        int durationStart = fullText.indexOf(durationHighlight);
        if (durationStart >= 0) {
            int durationEnd = durationStart + durationHighlight.length();
            builder.setSpan(new StyleSpan(Typeface.BOLD), durationStart, durationEnd,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        tvAlertBody.setText(builder);
    }

    private void setupListeners() {
        findViewById(R.id.ibBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnRetakeAngle).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.scan_action_retake_angle)));
        findViewById(R.id.btnUploadSlide).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.scan_action_upload)));
        findViewById(R.id.btnCropRotate).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.scan_action_crop_rotate)));
        findViewById(R.id.btnRetakeBottom).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.scan_cta_retake)));
        findViewById(R.id.btnSaveToGraph).setOnClickListener(
                view -> showFeatureUnavailable(getString(R.string.scan_cta_save_graph)));
    }

    private void showFeatureUnavailable(String featureName) {
        Snackbar.make(rootScanSlide,
                        getString(R.string.home_feature_coming_soon, featureName),
                        Snackbar.LENGTH_SHORT)
                .setAnchorView(bottomCtaBar)
                .show();
    }
}
