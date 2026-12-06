package com.example.ltud.feature.graph;

import android.app.Dialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.core.components.KnowledgeGraph2DView;
import com.example.ltud.core.components.KnowledgeGraphData;
import com.example.ltud.core.components.KnowledgeGraphFullscreenDialog;
import com.example.ltud.core.ui.TextSpanHelper;
import com.example.ltud.feature.home.BottomNavHelper;
import com.example.ltud.feature.home.MainActivity;
import com.example.ltud.feature.profile.ProfileAvatarStorage;

public final class KnowledgeGraphFragment extends Fragment {

    private static final String ARG_SUBJECT_NAME = "arg_subject_name";
    private static final String DEFAULT_FOCUSED_NODE_ID = "n-dp";

    private AppHeaderView headerKnowledgeGraph;
    private KnowledgeGraph2DView canvasView;
    private KnowledgeGraphData.GraphData currentGraphData;
    private Dialog fullscreenGraphDialog;
    private TextView tvSelectedNodeTitle;
    private TextView tvSelectedNodeMeta;
    private TextView tvNodeSeverity;
    private View badgeNodeSeverity;
    private TextView tvDiagnosticSummary;
    private View btnGraphZoomIn;
    private View btnGraphZoomOut;
    private View btnGraphRecenter;
    private View btnExpandKnowledgeGraph;
    private View filterAll;
    private View filterGap;
    private View filterFragile;
    private View filterMastered;
    private View btnAskAiTutor;
    private View btnStudyNow;

    public KnowledgeGraphFragment() {
        super(R.layout.fragment_knowledge_graph);
    }

    public static KnowledgeGraphFragment newInstance(@Nullable String subjectName) {
        KnowledgeGraphFragment fragment = new KnowledgeGraphFragment();
        Bundle args = new Bundle();
        if (subjectName != null) {
            args.putString(ARG_SUBJECT_NAME, subjectName);
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);

        if (getArguments() != null && getArguments().containsKey(ARG_SUBJECT_NAME)) {
            headerKnowledgeGraph.setPillText(
                    getArguments().getString(ARG_SUBJECT_NAME, getString(R.string.graph_subject_pill)));
        }

        // Temporary mock payload; replace with mapped backend GraphData response when API is wired.
        currentGraphData = MockKnowledgeGraphData.getDefaultGraph();
        canvasView.setGraphData(currentGraphData);
        renderDefaultDiagnosticText();
        setupListeners();
    }

    private void initViews(@NonNull View view) {
        headerKnowledgeGraph = view.findViewById(R.id.headerKnowledgeGraph);
        View canvasFrame = view.findViewById(R.id.frameKnowledgeGraphCanvas);
        canvasFrame.setClipToOutline(true);
        canvasView = view.findViewById(R.id.knowledgeGraphCanvas);
        tvSelectedNodeTitle = view.findViewById(R.id.tvSelectedNodeTitle);
        tvSelectedNodeMeta = view.findViewById(R.id.tvSelectedNodeMeta);
        tvNodeSeverity = view.findViewById(R.id.tvNodeSeverity);
        badgeNodeSeverity = view.findViewById(R.id.badgeNodeSeverity);
        tvDiagnosticSummary = view.findViewById(R.id.tvDiagnosticSummary);

        btnGraphZoomIn = view.findViewById(R.id.btnGraphZoomIn);
        btnGraphZoomOut = view.findViewById(R.id.btnGraphZoomOut);
        btnGraphRecenter = view.findViewById(R.id.btnGraphRecenter);
        btnExpandKnowledgeGraph = view.findViewById(R.id.btnExpandKnowledgeGraph);

        filterAll = view.findViewById(R.id.filterAll);
        filterGap = view.findViewById(R.id.filterGap);
        filterFragile = view.findViewById(R.id.filterFragile);
        filterMastered = view.findViewById(R.id.filterMastered);

        btnAskAiTutor = view.findViewById(R.id.btnAskAiTutor);
        btnStudyNow = view.findViewById(R.id.btnStudyNow);
    }

    private void setupListeners() {
        btnGraphZoomIn.setOnClickListener(v -> canvasView.zoomIn());
        btnGraphZoomOut.setOnClickListener(v -> canvasView.zoomOut());
        btnGraphRecenter.setOnClickListener(v -> canvasView.recenter());
        btnExpandKnowledgeGraph.setOnClickListener(v -> showFullscreenGraphDialog());

        filterAll.setOnClickListener(v -> canvasView.setStatusFilter(KnowledgeGraphData.STATUS_ALL));
        filterGap.setOnClickListener(v -> canvasView.setStatusFilter(KnowledgeGraphData.STATUS_GAP));
        filterFragile.setOnClickListener(v -> canvasView.setStatusFilter(KnowledgeGraphData.STATUS_FRAGILE));
        filterMastered.setOnClickListener(v -> canvasView.setStatusFilter(KnowledgeGraphData.STATUS_MASTERED));

        ProfileAvatarStorage.bindHeaderOnResume(getViewLifecycleOwner(), headerKnowledgeGraph);
        headerKnowledgeGraph.setOnPillClickListener(v -> MainActivity.showPreviewNotice(this, v));
        btnAskAiTutor.setOnClickListener(v ->
                MainActivity.withHost(this, MainActivity::openAiTutor));
        btnStudyNow.setOnClickListener(v ->
                MainActivity.withHost(this, MainActivity::openMicroSession));
        BottomNavHelper.bindFragmentProfileAvatar(this, headerKnowledgeGraph);

        canvasView.setOnNodeSelectedListener(this::bindSelectedNode);
    }

    private void showFullscreenGraphDialog() {
        if (currentGraphData == null || !isAdded()) {
            return;
        }
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }
        String title = headerKnowledgeGraph != null
                ? headerKnowledgeGraph.getPillText().toString()
                : null;
        String focusedId = canvasView != null ? canvasView.getFocusedNodeId() : null;
        int statusFilter = canvasView != null ? canvasView.getStatusFilter() : KnowledgeGraphData.STATUS_ALL;
        fullscreenGraphDialog = KnowledgeGraphFullscreenDialog.show(
                requireContext(),
                title,
                currentGraphData,
                focusedId,
                statusFilter,
                node -> {
                    if (canvasView != null) {
                        canvasView.setFocusedNodeId(node.id);
                    }
                    bindSelectedNode(node);
                }
        );
    }

    private void bindSelectedNode(@NonNull KnowledgeGraphData.GraphNode node) {
        if (DEFAULT_FOCUSED_NODE_ID.equals(node.id)) {
            tvSelectedNodeTitle.setText(R.string.graph_node_default_title);
            tvSelectedNodeMeta.setText(R.string.graph_node_default_meta);
            renderDefaultDiagnosticText();
        } else {
            tvSelectedNodeTitle.setText(node.label);
            tvSelectedNodeMeta.setText(node.meta);
            tvDiagnosticSummary.setText(getString(R.string.graph_diag_node_format, node.label));
        }
        applyNodeSeverityBadge(node.status);
    }

    private void applyNodeSeverityBadge(int status) {
        if (status == KnowledgeGraphData.STATUS_GAP) {
            styleSeverityBadge(
                    R.drawable.bg_pill_gap,
                    R.string.graph_severity_priority_gap,
                    R.color.lg_gap_text
            );
        } else if (status == KnowledgeGraphData.STATUS_FRAGILE) {
            styleSeverityBadge(
                    R.drawable.bg_pill_fragile,
                    R.string.graph_severity_fragile,
                    R.color.lg_fragile_text
            );
        } else if (status == KnowledgeGraphData.STATUS_MASTERED) {
            styleSeverityBadge(
                    R.drawable.bg_pill_mastered,
                    R.string.graph_severity_mastered,
                    R.color.lg_mastered_text
            );
        } else {
            styleSeverityBadge(
                    R.drawable.bg_pill_surface,
                    R.string.graph_severity_unexplored,
                    R.color.lg_text_secondary
            );
        }
    }

    private void styleSeverityBadge(
            @DrawableRes int backgroundRes,
            @StringRes int labelRes,
            @ColorRes int textColorRes
    ) {
        badgeNodeSeverity.setBackgroundResource(backgroundRes);
        tvNodeSeverity.setText(labelRes);
        tvNodeSeverity.setTextColor(ContextCompat.getColor(requireContext(), textColorRes));
    }

    private void renderDefaultDiagnosticText() {
        String prefix = getString(R.string.graph_diag_prefix);
        String body = getString(R.string.graph_diag_default_body);
        String fullText = prefix + body;

        SpannableStringBuilder builder = new SpannableStringBuilder(fullText);
        TextSpanHelper.setRangeSpans(
                builder,
                0,
                prefix.length(),
                new StyleSpan(Typeface.BOLD),
                new ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.text_primary))
        );
        TextSpanHelper.applyBoldUnderlineColor(
                builder,
                fullText,
                getString(R.string.graph_diag_default_highlight),
                ContextCompat.getColor(requireContext(), R.color.lg_fragile_text)
        );
        tvDiagnosticSummary.setText(builder);
    }

    @Override
    public void onDestroyView() {
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }
        fullscreenGraphDialog = null;
        if (canvasView != null) {
            canvasView.setOnNodeSelectedListener(null);
        }
        headerKnowledgeGraph = null;
        canvasView = null;
        tvSelectedNodeTitle = null;
        tvSelectedNodeMeta = null;
        tvNodeSeverity = null;
        badgeNodeSeverity = null;
        tvDiagnosticSummary = null;
        btnGraphZoomIn = null;
        btnGraphZoomOut = null;
        btnGraphRecenter = null;
        btnExpandKnowledgeGraph = null;
        filterAll = null;
        filterGap = null;
        filterFragile = null;
        filterMastered = null;
        btnAskAiTutor = null;
        btnStudyNow = null;
        super.onDestroyView();
    }
}
