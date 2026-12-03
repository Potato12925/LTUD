package com.example.ltud.feature.home;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.core.components.KnowledgeGraph3DView;
import com.example.ltud.core.components.KnowledgeGraphFullscreenDialog;
import com.example.ltud.core.preferences.AppPreferences;
import com.example.ltud.feature.profile.ProfileAvatarStorage;
import com.example.ltud.feature.scanner.SlideScannerActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

public final class HomeFragment extends Fragment {

    private View homeRoot;
    private View btnSearch;
    private ImageView ivAvatar;
    private View btnViewGraphDetails;
    private View btnStartPath;
    private View cardQuickScan;
    private View cardQuickTutor;
    private TextView btnManageSubjects;
    private LinearLayout layoutSubjects;
    private KnowledgeGraph3DView miniGraphView;
    private TextView tvHomeGraphStatus;
    private View btnExpandHomeGraph;
    private View fabScanSlide;
    private KnowledgeGraph3DView.GraphData currentGraphData;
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

    @Override
    public void onResume() {
        super.onResume();
        if (ivAvatar != null && getContext() != null) {
            ProfileAvatarStorage.bindAvatarAsync(
                    ivAvatar,
                    new AppPreferences(getContext()).getProfileAvatarPath(),
                    R.drawable.img_avatar_student
            );
        }
    }

    private void initViews(@NonNull View view) {
        homeRoot = view.findViewById(R.id.homeRoot);
        btnSearch = view.findViewById(R.id.btnSearch);
        ivAvatar = view.findViewById(R.id.ivAvatar);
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
            String subjectTitle = titles[i];
            View itemView = inflater.inflate(R.layout.item_home_subject, layoutSubjects, false);
            TextView tvTitle = itemView.findViewById(R.id.tvSubjectTitle);
            TextView tvGpa = itemView.findViewById(R.id.tvSubjectGpa);
            TextView tvPercent = itemView.findViewById(R.id.tvSubjectPercent);
            LinearProgressIndicator progressBar = itemView.findViewById(R.id.progressSubjectCoverage);

            tvTitle.setText(subjectTitle);
            tvGpa.setText(getString(R.string.home_subject_gpa_format, gpas[i]));
            tvPercent.setText(getString(R.string.home_subject_percent_format, coverages[i]));
            progressBar.setProgress(coverages[i]);

            itemView.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openKnowledgeGraph(subjectTitle);
                }
            });
            layoutSubjects.addView(itemView);
        }

        // Temporary mock payload; replace with mapped backend MiniGraphData response when API is wired.
        currentGraphData = MockHomeMiniGraphData.getDefaultGraph(requireContext());
        miniGraphView.setGraphData(currentGraphData);
    }

    private void setupListeners() {
        View.OnClickListener openScannerListener = v -> openSlideScanner();
        fabScanSlide.setOnClickListener(openScannerListener);
        cardQuickScan.setOnClickListener(openScannerListener);
        cardQuickTutor.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openAiTutor();
            }
        });

        btnViewGraphDetails.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openKnowledgeGraph(getString(R.string.graph_subject_pill));
            }
        });
        btnManageSubjects.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectTab(R.id.nav_subjects);
            }
        });
        btnStartPath.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openMicroSession();
            }
        });
        btnSearch.setOnClickListener(v -> showInDevelopmentMessage());

        miniGraphView.setOnNodeSelectedListener(node -> {
            if (tvHomeGraphStatus != null) {
                tvHomeGraphStatus.setText(getString(R.string.home_graph_selected_node_format, node.label));
            }
        });
        btnExpandHomeGraph.setOnClickListener(v -> showFullscreenGraphDialog());

        ivAvatar.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openProfileSettings();
            }
        });
    }

    private void showFullscreenGraphDialog() {
        if (currentGraphData == null || !isAdded()) {
            return;
        }
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }
        String focusedId = miniGraphView != null ? miniGraphView.getFocusedNodeId() : null;
        int statusFilter = miniGraphView != null ? miniGraphView.getStatusFilter() : KnowledgeGraph3DView.STATUS_ALL;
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
        btnSearch = null;
        ivAvatar = null;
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
