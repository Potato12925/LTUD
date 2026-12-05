package com.example.ltud.core.components;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.ltud.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared interactive 3D Obsidian-style knowledge graph view supporting orbit rotation,
 * pinch/button zoom, status filtering, and node tap selection.
 */
public class KnowledgeGraph3DView extends View {

    public static final int STATUS_ALL = -1;
    public static final int STATUS_MASTERED = 0;
    public static final int STATUS_FRAGILE = 1;
    public static final int STATUS_GAP = 2;
    public static final int STATUS_UNEXPLORED = 3;

    public static final int TIER_PRIMARY = 0;
    public static final int TIER_SECONDARY = 1;
    public static final int TIER_MUTED = 2;

    private static final float MIN_SCALE = 0.7f;
    private static final float MAX_SCALE = 3.0f;
    private static final float ZOOM_STEP = 0.25f;
    private static final float DEFAULT_ROTATION_X = -0.18f;
    private static final float DEFAULT_ROTATION_Y = 0.24f;
    private static final float MAX_ROTATION_X = 1.15f;
    private static final float ROTATION_SENSITIVITY = 0.0085f;
    private static final float TOUCH_SLOP_DP = 6f;
    private static final float HIT_RADIUS_DP = 26f;
    private static final float BOUNDS_PADDING_X_DP = 48f;
    private static final float BOUNDS_PADDING_Y_DP = 44f;
    private static final float HALO_RADIUS_MULTIPLIER = 1.65f;
    private static final float SPECULAR_OFFSET_RATIO = 0.28f;
    private static final float SPECULAR_RADIUS_RATIO = 0.32f;
    private static final float FOCUS_RING_OFFSET_DP = 1.5f;
    private static final float LABEL_OFFSET_DP = 10f;
    private static final float PRIMARY_TEXT_SP = 9.5f;
    private static final float SECONDARY_TEXT_SP = 8.5f;
    private static final float MUTED_TEXT_SP = 7.5f;
    private static final int FILTERED_EDGE_ALPHA = 18;
    private static final int FILTERED_NODE_ALPHA = 35;
    private static final int MAX_ALPHA = 255;
    private static final long ORBIT_DURATION_MS = 45000L;

    public static final class GraphNode {
        public final String id;
        public final String label;
        @NonNull
        public final String meta;
        public final float normX;
        public final float normY;
        public final float normZ;
        public final float radiusDp;
        public final int status;
        public final int tier;
        public final boolean focused;

        public GraphNode(
                @NonNull String id,
                @NonNull String label,
                @NonNull String meta,
                float normX,
                float normY,
                float normZ,
                float radiusDp,
                int status,
                int tier,
                boolean focused
        ) {
            this.id = id;
            this.label = label;
            this.meta = meta;
            this.normX = normX;
            this.normY = normY;
            this.normZ = normZ;
            this.radiusDp = radiusDp;
            this.status = status;
            this.tier = tier;
            this.focused = focused;
        }

        public GraphNode(
                @NonNull String id,
                @NonNull String label,
                @NonNull String meta,
                float normX,
                float normY,
                float radiusDp,
                int status,
                int tier,
                boolean focused
        ) {
            this(id, label, meta, normX, normY, defaultZFor(id, tier), radiusDp, status, tier, focused);
        }

        public GraphNode(
                @NonNull String id,
                @NonNull String label,
                float normX,
                float normY,
                float normZ,
                float radiusDp,
                int status,
                int tier,
                boolean focused
        ) {
            this(id, label, "", normX, normY, normZ, radiusDp, status, tier, focused);
        }

        private static float defaultZFor(@NonNull String id, int tier) {
            if (tier == TIER_PRIMARY) {
                return 0.65f;
            }
            int hash = Math.abs(id.hashCode());
            float base = (hash % 100) / 100f;
            return 0.22f + base * 0.56f;
        }
    }

    public static final class GraphEdge {
        public final String sourceId;
        public final String targetId;

        public GraphEdge(@NonNull String sourceId, @NonNull String targetId) {
            this.sourceId = sourceId;
            this.targetId = targetId;
        }
    }

    public static final class GraphData {
        public final List<GraphNode> nodes;
        public final List<GraphEdge> edges;

        public GraphData(@NonNull List<GraphNode> nodes, @NonNull List<GraphEdge> edges) {
            this.nodes = nodes;
            this.edges = edges;
        }
    }

    public interface OnNodeSelectedListener {
        void onNodeSelected(@NonNull GraphNode node);
    }

    private final List<GraphNode> nodes = new ArrayList<>();
    private final List<int[]> edges = new ArrayList<>();

    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgeHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint specularPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] graphBounds = new float[4];

    private float[] projX = new float[0];
    private float[] projY = new float[0];
    private float[] projZ = new float[0];
    private float[] projScale = new float[0];
    private int[] drawOrder = new int[0];

    private ScaleGestureDetector scaleDetector;
    private ValueAnimator orbitAnimator;
    @Nullable
    private OnNodeSelectedListener nodeSelectedListener;

    private float scale = 1.0f;
    private float rotationX = DEFAULT_ROTATION_X;
    private float rotationY = DEFAULT_ROTATION_Y;
    private float lastAnimPhase = 0f;
    private float lastTouchX;
    private float lastTouchY;
    private float downTouchX;
    private float downTouchY;
    private boolean isDragging;
    @Nullable
    private String focusedNodeId;
    private int statusFilter = STATUS_ALL;

    private int[] paletteColors;
    private int labelPrimaryColor;
    private int labelSecondaryColor;
    private int labelMutedColor;
    private float density;
    private float scaledDensity;

    public KnowledgeGraph3DView(Context context) {
        super(context);
        init(context);
    }

    public KnowledgeGraph3DView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public KnowledgeGraph3DView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = getResources().getDisplayMetrics().density;
        scaledDensity = getResources().getDisplayMetrics().scaledDensity;

        initPaints(context);
        initColors(context);
        initGesturesAndAnimation(context);
    }

    private void initPaints(Context context) {
        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(density);
        edgePaint.setColor(ContextCompat.getColor(context, R.color.graph_edge_stroke));

        edgeHighlightPaint.setStyle(Paint.Style.STROKE);
        edgeHighlightPaint.setStrokeWidth(1.35f * density);
        edgeHighlightPaint.setColor(ContextCompat.getColor(context, R.color.graph_edge_highlight));

        nodePaint.setStyle(Paint.Style.FILL);
        haloPaint.setStyle(Paint.Style.FILL);
        specularPaint.setStyle(Paint.Style.FILL);
        specularPaint.setColor(Color.WHITE);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(FOCUS_RING_OFFSET_DP * density);
        ringPaint.setColor(ContextCompat.getColor(context, R.color.graph_label_primary));

        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    private void initColors(Context context) {
        paletteColors = new int[]{
                ContextCompat.getColor(context, R.color.status_emerald_dot),
                ContextCompat.getColor(context, R.color.status_amber_dot),
                ContextCompat.getColor(context, R.color.status_rose_text),
                ContextCompat.getColor(context, R.color.graph_node_muted)
        };
        labelPrimaryColor = ContextCompat.getColor(context, R.color.graph_label_primary);
        labelSecondaryColor = ContextCompat.getColor(context, R.color.graph_label_secondary);
        labelMutedColor = ContextCompat.getColor(context, R.color.graph_label_muted);
    }

    private void initGesturesAndAnimation(Context context) {
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {
                scale = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale * detector.getScaleFactor()));
                invalidate();
                return true;
            }
        });

        orbitAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2));
        orbitAnimator.setDuration(ORBIT_DURATION_MS);
        orbitAnimator.setRepeatCount(ValueAnimator.INFINITE);
        orbitAnimator.setInterpolator(new LinearInterpolator());
        orbitAnimator.addUpdateListener(animator -> {
            float phase = (float) animator.getAnimatedValue();
            float delta = phase - lastAnimPhase;
            if (delta < 0f) {
                delta += (float) (Math.PI * 2);
            }
            lastAnimPhase = phase;
            if (!isDragging && !scaleDetector.isInProgress()) {
                rotationY += delta;
                invalidate();
            }
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (orbitAnimator != null && !orbitAnimator.isRunning()) {
            lastAnimPhase = 0f;
            orbitAnimator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (orbitAnimator != null) {
            orbitAnimator.cancel();
        }
        super.onDetachedFromWindow();
    }

    public void setGraphData(@NonNull GraphData data) {
        setGraphData(data.nodes, data.edges);
    }

    public void setGraphData(@NonNull List<GraphNode> nodeList, @Nullable List<GraphEdge> edgeList) {
        nodes.clear();
        edges.clear();
        focusedNodeId = null;

        Map<String, Integer> idToIndex = indexNodes(nodeList);
        indexEdges(edgeList, idToIndex);

        int count = nodes.size();
        projX = new float[count];
        projY = new float[count];
        projZ = new float[count];
        projScale = new float[count];
        drawOrder = new int[count];

        recenter();
    }

    @NonNull
    private Map<String, Integer> indexNodes(@NonNull List<GraphNode> nodeList) {
        Map<String, Integer> idToIndex = new HashMap<>();
        for (GraphNode node : nodeList) {
            if (node == null) {
                continue;
            }
            if (node.id != null) {
                idToIndex.put(node.id, nodes.size());
                if (focusedNodeId == null && node.focused) {
                    focusedNodeId = node.id;
                }
            }
            nodes.add(node);
        }
        if (focusedNodeId == null && !nodes.isEmpty()) {
            focusedNodeId = nodes.get(0).id;
        }
        return idToIndex;
    }

    private void indexEdges(@Nullable List<GraphEdge> edgeList, @NonNull Map<String, Integer> idToIndex) {
        if (edgeList == null) {
            return;
        }
        for (GraphEdge edge : edgeList) {
            if (edge == null || edge.sourceId == null || edge.targetId == null) {
                continue;
            }
            Integer from = idToIndex.get(edge.sourceId);
            Integer to = idToIndex.get(edge.targetId);
            if (from != null && to != null) {
                edges.add(new int[]{from, to});
            }
        }
    }

    public void setStatusFilter(int status) {
        this.statusFilter = status;
        invalidate();
    }

    public int getStatusFilter() {
        return statusFilter;
    }

    public void setOnNodeSelectedListener(@Nullable OnNodeSelectedListener listener) {
        this.nodeSelectedListener = listener;
    }

    @Nullable
    public String getFocusedNodeId() {
        return focusedNodeId;
    }

    public void setFocusedNodeId(@Nullable String nodeId) {
        this.focusedNodeId = nodeId;
        invalidate();
    }

    public void zoomIn() {
        scale = Math.min(MAX_SCALE, scale + ZOOM_STEP);
        invalidate();
    }

    public void zoomOut() {
        scale = Math.max(MIN_SCALE, scale - ZOOM_STEP);
        invalidate();
    }

    public void recenter() {
        scale = 1.0f;
        rotationX = DEFAULT_ROTATION_X;
        rotationY = DEFAULT_ROTATION_Y;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f || nodes.isEmpty()) {
            return;
        }

        projectNodes(w, h);
        float maxHalfDepth = Math.max(1f, graphBounds[3] * 0.55f);
        drawEdges(canvas, maxHalfDepth);
        drawNodesBackToFront(canvas, maxHalfDepth);
    }

    private void drawEdges(@NonNull Canvas canvas, float maxHalfDepth) {
        for (int[] edge : edges) {
            if (!isValidEdge(edge)) {
                continue;
            }
            int from = edge[0];
            int to = edge[1];
            GraphNode source = nodes.get(from);
            GraphNode target = nodes.get(to);
            boolean isFocusEdge = isFocusedNode(source) || isFocusedNode(target);
            boolean isFilteredOut = statusFilter != STATUS_ALL
                    && (!matchesFilter(source) || !matchesFilter(target));

            float avgZ = (projZ[from] + projZ[to]) * 0.5f;
            float depthFactor = clamp01((avgZ + maxHalfDepth) / (2f * maxHalfDepth));
            Paint paint = isFocusEdge && !isFilteredOut ? edgeHighlightPaint : edgePaint;
            configureEdgePaint(paint, isFocusEdge, isFilteredOut, depthFactor);
            canvas.drawLine(projX[from], projY[from], projX[to], projY[to], paint);
        }
    }

    private boolean isValidEdge(@Nullable int[] edge) {
        int nodeCount = nodes.size();
        return edge != null
                && edge.length >= 2
                && edge[0] >= 0 && edge[0] < nodeCount
                && edge[1] >= 0 && edge[1] < nodeCount;
    }

    private void configureEdgePaint(
            @NonNull Paint paint,
            boolean isFocusEdge,
            boolean isFilteredOut,
            float depthFactor
    ) {
        float depthScale = 0.75f + 0.4f * depthFactor;
        if (isFilteredOut) {
            paint.setAlpha(FILTERED_EDGE_ALPHA);
            paint.setStrokeWidth(density * depthScale);
            return;
        }
        int minAlpha = isFocusEdge ? 110 : 40;
        int maxAlpha = isFocusEdge ? 235 : 135;
        paint.setAlpha(Math.round(minAlpha + depthFactor * (maxAlpha - minAlpha)));
        paint.setStrokeWidth((isFocusEdge ? 1.35f : 1.0f) * density * depthScale);
    }

    private void drawNodesBackToFront(@NonNull Canvas canvas, float maxHalfDepth) {
        for (int idx : drawOrder) {
            GraphNode node = nodes.get(idx);
            float cx = projX[idx];
            float cy = projY[idx];
            float pScale = projScale[idx];
            float radius = node.radiusDp * density * pScale * scale;
            boolean focused = isFocusedNode(node);
            boolean matches = matchesFilter(node) || focused;
            float depthFactor = clamp01((projZ[idx] + maxHalfDepth) / (2f * maxHalfDepth));

            drawNodeBodyAndEffects(canvas, node, cx, cy, radius, focused, matches, depthFactor);
            drawNodeLabel(canvas, node, cx, cy, radius, pScale, focused, matches, depthFactor);
        }
    }

    private void drawNodeBodyAndEffects(
            @NonNull Canvas canvas,
            @NonNull GraphNode node,
            float cx,
            float cy,
            float radius,
            boolean focused,
            boolean matches,
            float depthFactor
    ) {
        int colorIndex = (node.status >= 0 && node.status < paletteColors.length)
                ? node.status
                : STATUS_UNEXPLORED;
        int baseColor = paletteColors[colorIndex];

        haloPaint.setColor(baseColor);
        haloPaint.setAlpha(matches ? (focused ? 65 : Math.round(20 + depthFactor * 35)) : 10);
        canvas.drawCircle(cx, cy, radius * HALO_RADIUS_MULTIPLIER, haloPaint);

        int nodeAlpha = matches
                ? (focused ? MAX_ALPHA : Math.round(125 + depthFactor * 130))
                : FILTERED_NODE_ALPHA;
        nodePaint.setColor(baseColor);
        nodePaint.setAlpha(nodeAlpha);
        canvas.drawCircle(cx, cy, radius, nodePaint);

        specularPaint.setAlpha(matches ? Math.round(55 + depthFactor * 75) : 15);
        canvas.drawCircle(
                cx - radius * SPECULAR_OFFSET_RATIO,
                cy - radius * SPECULAR_OFFSET_RATIO,
                radius * SPECULAR_RADIUS_RATIO,
                specularPaint
        );

        if (focused) {
            ringPaint.setAlpha(MAX_ALPHA);
            canvas.drawCircle(cx, cy, radius + FOCUS_RING_OFFSET_DP * density, ringPaint);
        }
    }

    private void drawNodeLabel(
            @NonNull Canvas canvas,
            @NonNull GraphNode node,
            float cx,
            float cy,
            float radius,
            float perspectiveScale,
            boolean focused,
            boolean matches,
            float depthFactor
    ) {
        if (node.label == null || node.label.isEmpty()) {
            return;
        }
        float textScale = Math.max(0.75f, Math.min(1.25f, perspectiveScale));
        if (node.tier == TIER_PRIMARY || focused) {
            labelPaint.setColor(labelPrimaryColor);
            labelPaint.setTextSize(PRIMARY_TEXT_SP * scaledDensity * textScale);
            labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
        } else if (node.tier == TIER_SECONDARY) {
            labelPaint.setColor(labelSecondaryColor);
            labelPaint.setTextSize(SECONDARY_TEXT_SP * scaledDensity * textScale);
            labelPaint.setTypeface(Typeface.DEFAULT);
        } else {
            labelPaint.setColor(labelMutedColor);
            labelPaint.setTextSize(MUTED_TEXT_SP * scaledDensity * textScale);
            labelPaint.setTypeface(Typeface.DEFAULT);
        }
        int labelAlpha = matches
                ? (focused ? MAX_ALPHA : Math.round(115 + depthFactor * 140))
                : FILTERED_NODE_ALPHA;
        labelPaint.setAlpha(labelAlpha);
        float labelY = cy + radius + (LABEL_OFFSET_DP * density * textScale);
        canvas.drawText(node.label, cx, labelY, labelPaint);
    }

    private boolean matchesFilter(@NonNull GraphNode node) {
        return statusFilter == STATUS_ALL || node.status == statusFilter;
    }

    private void projectNodes(float w, float h) {
        computeGraphBounds(w, h, graphBounds);
        float graphW = graphBounds[2];
        float graphH = graphBounds[3];
        float graphD = graphH * 0.95f;
        float cameraDist = Math.max(graphW, graphH) * 1.75f;

        float cosY = (float) Math.cos(rotationY);
        float sinY = (float) Math.sin(rotationY);
        float cosX = (float) Math.cos(rotationX);
        float sinX = (float) Math.sin(rotationX);

        float centerX = w * 0.5f;
        float centerY = h * 0.5f;

        int count = nodes.size();
        for (int i = 0; i < count; i++) {
            GraphNode node = nodes.get(i);
            float lx = (node.normX - 0.5f) * graphW;
            float ly = (node.normY - 0.5f) * graphH;
            float lz = (node.normZ - 0.5f) * graphD;

            float x1 = lx * cosY + lz * sinY;
            float z1 = -lx * sinY + lz * cosY;

            float y2 = ly * cosX - z1 * sinX;
            float z2 = ly * sinX + z1 * cosX;

            float denom = Math.max(cameraDist * 0.3f, cameraDist - z2);
            float persp = cameraDist / denom;

            projX[i] = centerX + x1 * persp * scale;
            projY[i] = centerY + y2 * persp * scale;
            projZ[i] = z2;
            projScale[i] = persp;
            drawOrder[i] = i;
        }

        sortDrawOrderAscendingByDepth(count);
    }

    private void sortDrawOrderAscendingByDepth(int count) {
        for (int i = 1; i < count; i++) {
            int key = drawOrder[i];
            float keyZ = projZ[key];
            int j = i - 1;
            while (j >= 0 && projZ[drawOrder[j]] > keyZ) {
                drawOrder[j + 1] = drawOrder[j];
                j--;
            }
            drawOrder[j + 1] = key;
        }
    }

    private boolean isFocusedNode(@NonNull GraphNode node) {
        if (focusedNodeId != null) {
            return focusedNodeId.equals(node.id);
        }
        return node.focused;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                downTouchX = lastTouchX;
                downTouchY = lastTouchY;
                isDragging = false;
                return true;
            case MotionEvent.ACTION_MOVE:
                if (!scaleDetector.isInProgress()) {
                    float dx = event.getX() - lastTouchX;
                    float dy = event.getY() - lastTouchY;
                    if (Math.hypot(event.getX() - downTouchX, event.getY() - downTouchY) > TOUCH_SLOP_DP * density) {
                        isDragging = true;
                    }
                    rotationY += dx * ROTATION_SENSITIVITY;
                    rotationX = Math.max(-MAX_ROTATION_X, Math.min(MAX_ROTATION_X, rotationX - dy * ROTATION_SENSITIVITY));
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                if (!isDragging && !scaleDetector.isInProgress()) {
                    handleTap(event.getX(), event.getY());
                    performClick();
                }
                isDragging = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                isDragging = false;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private void handleTap(float touchX, float touchY) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f || nodes.isEmpty()) {
            return;
        }

        projectNodes(w, h);

        float hitRadius = HIT_RADIUS_DP * density;
        GraphNode bestNode = null;
        float bestZ = -Float.MAX_VALUE;
        float bestDist = Float.MAX_VALUE;

        for (int i = drawOrder.length - 1; i >= 0; i--) {
            int idx = drawOrder[i];
            float dist = (float) Math.hypot(touchX - projX[idx], touchY - projY[idx]);
            if (dist < hitRadius) {
                if (projZ[idx] > bestZ || (Math.abs(projZ[idx] - bestZ) < 1e-3f && dist < bestDist)) {
                    bestZ = projZ[idx];
                    bestDist = dist;
                    bestNode = nodes.get(idx);
                }
            }
        }

        if (bestNode != null) {
            focusedNodeId = bestNode.id;
            invalidate();
            if (nodeSelectedListener != null) {
                nodeSelectedListener.onNodeSelected(bestNode);
            }
        }
    }

    private void computeGraphBounds(float w, float h, @NonNull float[] outBounds) {
        float graphW = Math.max(1f, w - BOUNDS_PADDING_X_DP * density);
        float graphH = Math.max(1f, h - BOUNDS_PADDING_Y_DP * density);
        outBounds[0] = (w - graphW) * 0.5f;
        outBounds[1] = (h - graphH) * 0.5f;
        outBounds[2] = graphW;
        outBounds[3] = graphH;
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
