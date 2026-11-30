package com.example.ltud.feature.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;

/**
 * Renders the static preview of the focus knowledge graph on the home dashboard.
 */
public class FocusGraphPreviewView extends View {
    private static final float CTDL_X_RATIO = 0.21f;
    private static final float CTDL_Y_RATIO = 0.34f;
    private static final float GRAPH_X_RATIO = 0.78f;
    private static final float GRAPH_Y_RATIO = 0.29f;
    private static final float TREE_X_RATIO = 0.31f;
    private static final float TREE_Y_RATIO = 0.68f;
    private static final float DP_X_RATIO = 0.73f;
    private static final float DP_Y_RATIO = 0.66f;

    private final Paint solidEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashedEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dashedRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path edgePath = new Path();

    private float density;
    private int colorMastered;
    private int colorMasteredHalo;
    private int colorProgress;
    private int colorProgressLabel;
    private int colorProgressHalo;
    private int colorTeal;
    private int colorTealLabel;
    private int colorTealHalo;
    private int colorGap;
    private int colorGapLabel;
    private int colorGapHalo;
    private String labelCtdl;
    private String labelGraph;
    private String labelTree;
    private String labelDp;

    public FocusGraphPreviewView(Context context) {
        super(context);
        init(context);
    }

    public FocusGraphPreviewView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public FocusGraphPreviewView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        setClipToOutline(true);
        density = context.getResources().getDisplayMetrics().density;

        colorMastered = ContextCompat.getColor(context, R.color.home_graph_node_mastered);
        colorMasteredHalo = ContextCompat.getColor(context, R.color.home_graph_node_mastered_halo);
        colorProgress = ContextCompat.getColor(context, R.color.home_graph_node_progress);
        colorProgressLabel = ContextCompat.getColor(context, R.color.home_graph_node_progress_label);
        colorProgressHalo = ContextCompat.getColor(context, R.color.home_graph_node_progress_halo);
        colorTeal = ContextCompat.getColor(context, R.color.home_graph_node_teal);
        colorTealLabel = ContextCompat.getColor(context, R.color.home_graph_node_teal_label);
        colorTealHalo = ContextCompat.getColor(context, R.color.home_graph_node_teal_halo);
        colorGap = ContextCompat.getColor(context, R.color.home_graph_node_gap);
        colorGapLabel = ContextCompat.getColor(context, R.color.home_graph_node_gap_label);
        colorGapHalo = ContextCompat.getColor(context, R.color.home_graph_node_gap_halo);

        labelCtdl = context.getString(R.string.home_graph_node_ctdl);
        labelGraph = context.getString(R.string.home_graph_node_graph);
        labelTree = context.getString(R.string.home_graph_node_tree);
        labelDp = context.getString(R.string.home_graph_node_dp);

        solidEdgePaint.setStyle(Paint.Style.STROKE);
        solidEdgePaint.setStrokeWidth(1.5f * density);
        solidEdgePaint.setStrokeCap(Paint.Cap.ROUND);
        solidEdgePaint.setColor(ContextCompat.getColor(context, R.color.home_graph_edge_solid));

        dashedEdgePaint.setStyle(Paint.Style.STROKE);
        dashedEdgePaint.setStrokeWidth(1.5f * density);
        dashedEdgePaint.setStrokeCap(Paint.Cap.ROUND);
        dashedEdgePaint.setColor(ContextCompat.getColor(context, R.color.home_graph_edge_gap));
        dashedEdgePaint.setPathEffect(new DashPathEffect(
                new float[]{4f * density, 4f * density}, 0f));

        haloPaint.setStyle(Paint.Style.FILL);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(1.75f * density);

        dashedRingPaint.setStyle(Paint.Style.STROKE);
        dashedRingPaint.setStrokeWidth(1.75f * density);
        dashedRingPaint.setPathEffect(new DashPathEffect(
                new float[]{3f * density, 2.5f * density}, 0f));

        corePaint.setStyle(Paint.Style.FILL);
        corePaint.setColor(ContextCompat.getColor(context, R.color.home_graph_node_core));

        labelPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 10f, context.getResources().getDisplayMetrics()));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) {
            return;
        }

        float ctdlX = w * CTDL_X_RATIO;
        float ctdlY = h * CTDL_Y_RATIO;
        float graphX = w * GRAPH_X_RATIO;
        float graphY = h * GRAPH_Y_RATIO;
        float treeX = w * TREE_X_RATIO;
        float treeY = h * TREE_Y_RATIO;
        float dpX = w * DP_X_RATIO;
        float dpY = h * DP_Y_RATIO;

        // Curved edges connecting the 4 focus concepts
        drawCurvedEdge(canvas, ctdlX, ctdlY, graphX, graphY,
                (ctdlX + graphX) * 0.5f, Math.min(ctdlY, graphY) - 18f * density, solidEdgePaint);
        drawCurvedEdge(canvas, ctdlX, ctdlY, treeX, treeY,
                Math.min(ctdlX, treeX) - 10f * density, (ctdlY + treeY) * 0.5f, solidEdgePaint);
        drawCurvedEdge(canvas, graphX, graphY, dpX, dpY,
                Math.max(graphX, dpX) + 12f * density, (graphY + dpY) * 0.5f, dashedEdgePaint);
        drawCurvedEdge(canvas, treeX, treeY, dpX, dpY,
                (treeX + dpX) * 0.5f, Math.max(treeY, dpY) + 14f * density, dashedEdgePaint);

        // Nodes + labels
        drawNode(canvas, ctdlX, ctdlY, 13f * density, 6.5f * density, 2.5f * density,
                colorMasteredHalo, colorMastered, false);
        drawLabel(canvas, labelCtdl, ctdlX + 12f * density, ctdlY - 17f * density, colorMastered);

        drawNode(canvas, graphX, graphY, 13f * density, 6.5f * density, 2.5f * density,
                colorProgressHalo, colorProgress, false);
        drawLabel(canvas, labelGraph, graphX, graphY - 17f * density, colorProgressLabel);

        drawNode(canvas, treeX, treeY, 11f * density, 5.5f * density, 2.2f * density,
                colorTealHalo, colorTeal, false);
        drawLabel(canvas, labelTree, treeX, treeY + 24f * density, colorTealLabel);

        drawNode(canvas, dpX, dpY, 15f * density, 7.5f * density, 2.6f * density,
                colorGapHalo, colorGap, true);
        drawLabel(canvas, labelDp, dpX, dpY + 26f * density, colorGapLabel);
    }

    private void drawCurvedEdge(Canvas canvas, float startX, float startY,
                                float endX, float endY, float ctrlX, float ctrlY, Paint paint) {
        edgePath.reset();
        edgePath.moveTo(startX, startY);
        edgePath.quadTo(ctrlX, ctrlY, endX, endY);
        canvas.drawPath(edgePath, paint);
    }

    private void drawNode(Canvas canvas, float cx, float cy, float haloRadius,
                          float ringRadius, float coreRadius,
                          int haloColor, int ringColor, boolean dashedRing) {
        haloPaint.setColor(haloColor);
        canvas.drawCircle(cx, cy, haloRadius, haloPaint);

        Paint activeRingPaint = dashedRing ? dashedRingPaint : ringPaint;
        activeRingPaint.setColor(ringColor);
        canvas.drawCircle(cx, cy, ringRadius, activeRingPaint);

        canvas.drawCircle(cx, cy, coreRadius, corePaint);
    }

    private void drawLabel(Canvas canvas, String text, float x, float y, int color) {
        labelPaint.setColor(color);
        canvas.drawText(text, x, y, labelPaint);
    }
}
