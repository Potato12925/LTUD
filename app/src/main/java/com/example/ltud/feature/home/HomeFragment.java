package com.example.ltud.feature.home;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.ltud.R;
import com.example.ltud.feature.scanner.SlideScannerActivity;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;

public final class HomeFragment extends Fragment {

    private View homeRoot;
    private View btnSearch;
    private View ivAvatar;
    private View btnViewGraphDetails;
    private View btnStartPath;
    private View cardQuickScan;
    private TextView btnManageSubjects;
    private LinearLayout layoutSubjects;
    private HomeMiniGraphView miniGraphView;
    private TextView tvHomeGraphStatus;
    private View btnExpandHomeGraph;
    private View fabScanSlide;
    private HomeMiniGraphView.MiniGraphData currentGraphData;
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
        btnSearch = view.findViewById(R.id.btnSearch);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        btnViewGraphDetails = view.findViewById(R.id.btnViewGraphDetails);
        btnStartPath = view.findViewById(R.id.btnStartPath);
        cardQuickScan = view.findViewById(R.id.cardQuickScan);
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
                ((MainActivity) getActivity()).openSpacedRepetition();
            }
        });
        btnSearch.setOnClickListener(v -> showInDevelopmentMessage());

        miniGraphView.setOnNodeSelectedListener(node -> {
            if (tvHomeGraphStatus != null) {
                tvHomeGraphStatus.setText(getString(R.string.home_graph_selected_node_format, node.label));
            }
        });
        btnExpandHomeGraph.setOnClickListener(v -> showFullscreenGraphDialog());

        ivAvatar.setOnClickListener(v -> showReplayWelcomePrompt());
    }

    private void showFullscreenGraphDialog() {
        if (currentGraphData == null || !isAdded()) {
            return;
        }
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }

        Dialog dialog = new Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_home_graph_fullscreen);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        HomeMiniGraphView fullscreenGraph = dialog.findViewById(R.id.fullscreenMiniGraphView);
        View topBar = dialog.findViewById(R.id.fullscreenGraphTopBar);
        View controls = dialog.findViewById(R.id.fullscreenGraphControls);
        TextView tvSelected = dialog.findViewById(R.id.tvFullscreenGraphSelected);
        View btnClose = dialog.findViewById(R.id.btnCloseFullscreenGraph);
        View btnZoomIn = dialog.findViewById(R.id.btnFullscreenZoomIn);
        View btnZoomOut = dialog.findViewById(R.id.btnFullscreenZoomOut);
        View btnRecenter = dialog.findViewById(R.id.btnFullscreenRecenter);

        int topLeft = topBar.getPaddingLeft();
        int topTop = topBar.getPaddingTop();
        int topRight = topBar.getPaddingRight();
        int topBottom = topBar.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(topBar, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(topLeft + bars.left, topTop + bars.top, topRight + bars.right, topBottom);
            return insets;
        });

        ViewGroup.MarginLayoutParams controlParams = (ViewGroup.MarginLayoutParams) controls.getLayoutParams();
        int baseRightMargin = controlParams.rightMargin;
        int baseBottomMargin = controlParams.bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(controls, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.rightMargin = baseRightMargin + bars.right;
            lp.bottomMargin = baseBottomMargin + bars.bottom;
            v.setLayoutParams(lp);
            return insets;
        });

        fullscreenGraph.setGraphData(currentGraphData);
        if (miniGraphView != null) {
            fullscreenGraph.setFocusedNodeId(miniGraphView.getFocusedNodeId());
        }
        fullscreenGraph.setOnNodeSelectedListener(node -> {
            String selectedText = getString(R.string.home_graph_selected_node_format, node.label);
            tvSelected.setText(selectedText);
            if (tvHomeGraphStatus != null) {
                tvHomeGraphStatus.setText(selectedText);
            }
            if (miniGraphView != null) {
                miniGraphView.setFocusedNodeId(node.id);
            }
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnZoomIn.setOnClickListener(v -> fullscreenGraph.zoomIn());
        btnZoomOut.setOnClickListener(v -> fullscreenGraph.zoomOut());
        btnRecenter.setOnClickListener(v -> fullscreenGraph.recenter());

        fullscreenGraphDialog = dialog;
        dialog.show();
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

    private void showReplayWelcomePrompt() {
        if (homeRoot == null) {
            return;
        }
        Snackbar.make(homeRoot, R.string.home_profile_replay_prompt, Snackbar.LENGTH_LONG)
                .setAnchorView(fabScanSlide)
                .setAction(R.string.home_replay_welcome, v -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).replayWelcome();
                    }
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        if (fullscreenGraphDialog != null && fullscreenGraphDialog.isShowing()) {
            fullscreenGraphDialog.dismiss();
        }
        fullscreenGraphDialog = null;
        homeRoot = null;
        btnSearch = null;
        ivAvatar = null;
        btnViewGraphDetails = null;
        btnStartPath = null;
        cardQuickScan = null;
        btnManageSubjects = null;
        layoutSubjects = null;
        miniGraphView = null;
        tvHomeGraphStatus = null;
        btnExpandHomeGraph = null;
        fabScanSlide = null;
        super.onDestroyView();
    }
}
