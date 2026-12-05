package com.example.ltud.core.components;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ltud.R;
import com.example.ltud.core.ui.SystemBarInsets;

/**
 * Shared fullscreen dialog host for {@link KnowledgeGraph3DView} with inset-aware top bar and zoom controls.
 */
public final class KnowledgeGraphFullscreenDialog {

    private KnowledgeGraphFullscreenDialog() {
    }

    @NonNull
    public static Dialog show(
            @NonNull Context context,
            @Nullable String title,
            @NonNull KnowledgeGraph3DView.GraphData data,
            @Nullable String focusedNodeId,
            int statusFilter,
            @Nullable KnowledgeGraph3DView.OnNodeSelectedListener onNodeSelected
    ) {
        Dialog dialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_home_graph_fullscreen);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        KnowledgeGraph3DView fullscreenGraph = dialog.findViewById(R.id.fullscreenMiniGraphView);
        View topBar = dialog.findViewById(R.id.fullscreenGraphTopBar);
        View controls = dialog.findViewById(R.id.fullscreenGraphControls);
        TextView tvTitle = dialog.findViewById(R.id.tvFullscreenGraphTitle);
        TextView tvSelected = dialog.findViewById(R.id.tvFullscreenGraphSelected);
        View btnClose = dialog.findViewById(R.id.btnCloseFullscreenGraph);
        View btnZoomIn = dialog.findViewById(R.id.btnFullscreenZoomIn);
        View btnZoomOut = dialog.findViewById(R.id.btnFullscreenZoomOut);
        View btnRecenter = dialog.findViewById(R.id.btnFullscreenRecenter);

        if (title != null && !title.isEmpty()) {
            tvTitle.setText(title);
        }

        SystemBarInsets.applyTopBarPadding(topBar);
        SystemBarInsets.applyBottomEndMargin(controls);

        fullscreenGraph.setGraphData(data);
        fullscreenGraph.setStatusFilter(statusFilter);
        if (focusedNodeId != null) {
            fullscreenGraph.setFocusedNodeId(focusedNodeId);
        }
        fullscreenGraph.setOnNodeSelectedListener(node -> {
            tvSelected.setText(context.getString(R.string.home_graph_selected_node_format, node.label));
            if (onNodeSelected != null) {
                onNodeSelected.onNodeSelected(node);
            }
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnZoomIn.setOnClickListener(v -> fullscreenGraph.zoomIn());
        btnZoomOut.setOnClickListener(v -> fullscreenGraph.zoomOut());
        btnRecenter.setOnClickListener(v -> fullscreenGraph.recenter());

        dialog.show();
        return dialog;
    }
}
