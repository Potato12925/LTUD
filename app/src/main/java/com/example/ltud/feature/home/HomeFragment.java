package com.example.ltud.feature.home;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.core.components.AppHeaderView;
import com.example.ltud.core.components.KnowledgeGraph2DView;
import com.example.ltud.core.components.KnowledgeGraphData;
import com.example.ltud.core.components.KnowledgeGraphFullscreenDialog;
import com.example.ltud.feature.profile.ProfileAvatarStorage;
import com.example.ltud.feature.scanner.SlideScannerActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

public final class HomeFragment extends Fragment {

    private View homeRoot;
    private AppHeaderView headerHome;
    private View btnViewGraphDetails;
    private View btnStartPath;
    private View cardQuickScan;
    private View cardQuickTutor;
    private TextView btnManageSubjects;
    private LinearLayout layoutSubjects;
    private KnowledgeGraph2DView miniGraphView;
    private TextView tvHomeGraphStatus;
    private View btnExpandHomeGraph;
    private View fabScanSlide;
    private KnowledgeGraphData.GraphData currentGraphData;
    private Dialog fullscreenGraphDialog;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);
        setupData();
        setupListeners();
    }

    private void initViews(@NonNull View view) {
        homeRoot = view.findViewById(R.id.homeRoot);
        headerHome = view.findViewById(R.id.headerHome);
        btnViewGraphDetails = view.findViewById(R.id.btnViewGraphDetails);
        btnStartPath = view.findViewById(R.id.btnStartPath);
        cardQuickScan = view.findViewById(R.id.cardQuickScan);
        cardQuickTutor = view.findViewById(R.id.cardQuickTutor);
        btnManageSubjects = view.findViewById(R.id.btnManageSubjects);
        layoutSubjects = view.findViewById(R.id.layoutSubjects);
        miniGraphView = view.findViewById(R.id.miniGraphView);
        tvHomeGraphStatus = view.findViewById(R.id.tvHomeGraphStatus);
        btnExpandHomeGraph = view.findViewById(R.id.btnExpandHomeGraph);
        fabScanSlide = view.findViewById(R.id.fabScanSlide);
    }

    private void setupData() {
        String[] titles = getResources().getStringArray(R.array.home_subject_titles);
        String[] gpas = getResources().getStringArray(R.array.home_subject_gpas);
        int[] coverages = getResources().getIntArray(R.array.home_subject_coverages);

        int count = Math.min(titles.length, Math.min(gpas.length, coverages.length));
        btnManageSubjects.setText(getString(R.string.home_subjects_manage, count));

        layoutSubjects.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (int i = 0; i < count; i++) {
            layoutSubjects.addView(createSubjectCard(inflater, titles[i], gpas[i], coverages[i]));
        }

        // Temporary mock payload; replace with mapped backend MiniGraphData response when API is wired.
        currentGraphData = MockHomeMiniGraphData.getDefaultGraph(requireContext());
        miniGraphView.setGraphData(currentGraphData);
    }

    @NonNull
    private View createSubjectCard(
            @NonNull LayoutInflater inflater,
            @NonNull String subjectTitle,
            @NonNull String gpa,
            int coverage
    ) {
        View itemView = inflater.inflate(R.layout.item_home_subject, layoutSubjects, false);
        TextView tvTitle = itemView.findViewById(R.id.tvSubjectTitle);
        TextView tvGpa = itemView.findViewById(R.id.tvSubjectGpa);
        TextView tvPercent = itemView.findViewById(R.id.tvSubjectPercent);
        LinearProgressIndicator progressBar = itemView.findViewById(R.id.progressSubjectCoverage);

        tvTitle.setText(subjectTitle);
        tvGpa.setText(getString(R.string.home_subject_gpa_format, gpa));
        tvPercent.setText(getString(R.string.home_subject_percent_format, coverage));
        progressBar.setProgress(coverage);

        itemView.setOnClickListener(v ->
                MainActivity.withHost(this, host -> host.openKnowledgeGraph(subjectTitle)));
        return itemView;
    }

    private void setupListeners() {
        View.OnClickListener openScannerListener = v -> openSlideScanner();
        fabScanSlide.setOnClickListener(openScannerListener);
        cardQuickScan.setOnClickListener(openScannerListener);
        cardQuickTutor.setOnClickListener(v ->
                MainActivity.withHost(this, MainActivity::openAiTutor));
        btnViewGraphDetails.setOnClickListener(v -> MainActivity.withHost(
                this, host -> host.openKnowledgeGraph(getString(R.string.graph_subject_pill))));
        btnManageSubjects.setOnClickListener(v ->
                MainActivity.withHost(this, host -> host.selectTab(R.id.nav_subjects)));
        btnStartPath.setOnClickListener(v ->
                MainActivity.withHost(this, MainActivity::openMicroSession));

        ProfileAvatarStorage.bindHeaderOnResume(getViewLifecycleOwner(), headerHome);
        headerHome.setOnActionClickListener(v -> showInDevelopmentMessage());
        BottomNavHelper.bindFragmentProfileAvatar(this, headerHome);

        miniGraphView.setOnNodeSelectedListener(node -> {
            if (tvHomeGraphStatus != null) {
                tvHomeGraphStatus.setText(getString(R.string.home_graph_selected_node_format, node.label));
            }
        });
        btnExpandHomeGraph.setOnClickListener(v -> showFullscreenGraphDialog());
    }

    private void showFullscreenGraphDialog() {
        if (currentGraphData == null || !isAdded()) {
            return;
        }
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }
        String focusedId = miniGraphView != null ? miniGraphView.getFocusedNodeId() : null;
        int statusFilter = miniGraphView != null ? miniGraphView.getStatusFilter() : KnowledgeGraphData.STATUS_ALL;
        fullscreenGraphDialog = KnowledgeGraphFullscreenDialog.show(
                requireContext(),
                null,
                currentGraphData,
                focusedId,
                statusFilter,
                node -> {
                    if (tvHomeGraphStatus != null) {
                        tvHomeGraphStatus.setText(getString(R.string.home_graph_selected_node_format, node.label));
                    }
                    if (miniGraphView != null) {
                        miniGraphView.setFocusedNodeId(node.id);
                    }
                }
        );
    }

    private void openSlideScanner() {
        startActivity(new Intent(requireContext(), SlideScannerActivity.class));
    }

    private void showInDevelopmentMessage() {
        if (homeRoot == null) {
            return;
        }
        Snackbar.make(homeRoot, R.string.home_feature_in_development, Snackbar.LENGTH_SHORT)
                .setAnchorView(fabScanSlide)
                .show();
    }

    @Override
    public void onDestroyView() {
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }
        fullscreenGraphDialog = null;
        if (miniGraphView != null) {
            miniGraphView.setOnNodeSelectedListener(null);
        }
        homeRoot = null;
        headerHome = null;
        btnViewGraphDetails = null;
        btnStartPath = null;
        cardQuickScan = null;
        cardQuickTutor = null;
        btnManageSubjects = null;
        layoutSubjects = null;
        miniGraphView = null;
        tvHomeGraphStatus = null;
        btnExpandHomeGraph = null;
        fabScanSlide = null;
        super.onDestroyView();
    }
}
