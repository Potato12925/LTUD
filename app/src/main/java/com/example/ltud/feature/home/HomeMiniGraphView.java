package com.example.ltud.feature.home;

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
 * Draws an interactive 3D Obsidian-style knowledge graph preview for the Home dashboard.
 */
public class HomeMiniGraphView extends View {

    public static final int TIER_PRIMARY = 0;
    public static final int TIER_SECONDARY = 1;
    public static final int TIER_MUTED = 2;

    public static final int COLOR_EMERALD = 0;
    public static final int COLOR_AMBER = 1;
    public static final int COLOR_ROSE = 2;
    public static final int COLOR_MUTED = 3;

    private static final float MIN_SCALE = 0.7f;
    private static final float MAX_SCALE = 3.0f;
    private static final float DESIGN_WIDTH_DP = 316f;
    private static final float DESIGN_HEIGHT_DP = 175f;
    private static final float DEFAULT_ROTATION_X = -0.18f;
    private static final float DEFAULT_ROTATION_Y = 0.24f;
    private static final float MAX_ROTATION_X = 1.15f;
    private static final long ORBIT_DURATION_MS = 45000L;

    public static final class MiniGraphNode {
        public final String id;
        public final String label;
        public final float normX;
        public final float normY;
        public final float normZ;
        public final float radiusDp;
        public final int colorStatus;
        public final int tier;
        public final boolean focused;

        public MiniGraphNode(
                @NonNull String id,
                @NonNull String label,
                float normX,
                float normY,
                float radiusDp,
                int colorStatus,
                int tier,
                boolean focused
        ) {
            this(id, label, normX, normY, defaultZFor(id, tier), radiusDp, colorStatus, tier, focused);
        }

        public MiniGraphNode(
                @NonNull String id,
                @NonNull String label,
                float normX,
                float normY,
                float normZ,
                float radiusDp,
                int colorStatus,
                int tier,
                boolean focused
        ) {
            this.id = id;
            this.label = label;
            this.normX = normX;
            this.normY = normY;
            this.normZ = normZ;
            this.radiusDp = radiusDp;
            this.colorStatus = colorStatus;
            this.tier = tier;
            this.focused = focused;
        }

        private static float defaultZFor(@NonNull String id, int tier) {
            int hash = Math.abs(id.hashCode());
            float base = (hash % 100) / 100f;
            float spread = 0.22f + base * 0.56f;
            if (tier == TIER_PRIMARY) {
                return 0.65f;
            }
            return spread;
        }
    }

    public static final class MiniGraphEdge {
        public final String sourceId;
        public final String targetId;

        public MiniGraphEdge(@NonNull String sourceId, @NonNull String targetId) {
            this.sourceId = sourceId;
            this.targetId = targetId;
        }
    }

    public static final class MiniGraphData {
        public final List<MiniGraphNode> nodes;
        public final List<MiniGraphEdge> edges;

        public MiniGraphData(@NonNull List<MiniGraphNode> nodes, @NonNull List<MiniGraphEdge> edges) {
            this.nodes = nodes;
            this.edges = edges;
        }
    }

    public interface OnNodeSelectedListener {
        void onNodeSelected(@NonNull MiniGraphNode node);
    }

    private final List<MiniGraphNode> nodes = new ArrayList<>();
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

    private int[] paletteColors;
    private int labelPrimaryColor;
    private int labelSecondaryColor;
    private int labelMutedColor;
    private float density;
    private float scaledDensity;

    public HomeMiniGraphView(Context context) {
        super(context);
        init(context);
    }

    public HomeMiniGraphView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public HomeMiniGraphView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = getResources().getDisplayMetrics().density;
        scaledDensity = getResources().getDisplayMetrics().scaledDensity;

        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(1f * density);
        edgePaint.setColor(ContextCompat.getColor(context, R.color.graph_edge_stroke));

        edgeHighlightPaint.setStyle(Paint.Style.STROKE);
        edgeHighlightPaint.setStrokeWidth(1.35f * density);
        edgeHighlightPaint.setColor(ContextCompat.getColor(context, R.color.graph_edge_highlight));

        nodePaint.setStyle(Paint.Style.FILL);
        haloPaint.setStyle(Paint.Style.FILL);
        specularPaint.setStyle(Paint.Style.FILL);
        specularPaint.setColor(Color.WHITE);

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(1.5f * density);
        ringPaint.setColor(ContextCompat.getColor(context, R.color.graph_label_primary));

        labelPaint.setTextAlign(Paint.Align.CENTER);

        paletteColors = new int[]{
                ContextCompat.getColor(context, R.color.status_emerald_dot),
                ContextCompat.getColor(context, R.color.status_amber_dot),
                ContextCompat.getColor(context, R.color.status_rose_text),
                ContextCompat.getColor(context, R.color.graph_node_muted)
        };
        labelPrimaryColor = ContextCompat.getColor(context, R.color.graph_label_primary);
        labelSecondaryColor = ContextCompat.getColor(context, R.color.graph_label_secondary);
        labelMutedColor = ContextCompat.getColor(context, R.color.graph_label_muted);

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

    public void setGraphData(@NonNull MiniGraphData data) {
        setGraphData(data.nodes, data.edges);
    }

    public void setGraphData(@NonNull List<MiniGraphNode> nodeList, @Nullable List<MiniGraphEdge> edgeList) {
        nodes.clear();
        edges.clear();
        focusedNodeId = null;

        Map<String, Integer> idToIndex = new HashMap<>();
        for (MiniGraphNode node : nodeList) {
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

        if (edgeList != null) {
            for (MiniGraphEdge edge : edgeList) {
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

        int count = nodes.size();
        projX = new float[count];
        projY = new float[count];
        projZ = new float[count];
        projScale = new float[count];
        drawOrder = new int[count];

        scale = 1.0f;
        rotationX = DEFAULT_ROTATION_X;
        rotationY = DEFAULT_ROTATION_Y;
        invalidate();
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
        scale = Math.min(MAX_SCALE, scale + 0.25f);
        invalidate();
    }

    public void zoomOut() {
        scale = Math.max(MIN_SCALE, scale - 0.25f);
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

        for (int[] edge : edges) {
            if (edge == null || edge.length < 2
                    || edge[0] < 0 || edge[0] >= nodes.size()
                    || edge[1] < 0 || edge[1] >= nodes.size()) {
                continue;
            }
            int from = edge[0];
            int to = edge[1];
            MiniGraphNode a = nodes.get(from);
            MiniGraphNode b = nodes.get(to);
            boolean isFocusEdge = isFocusedNode(a) || isFocusedNode(b);

            float avgZ = (projZ[from] + projZ[to]) * 0.5f;
            float depthFactor = clamp01((avgZ + maxHalfDepth) / (2f * maxHalfDepth));
            Paint p = isFocusEdge ? edgeHighlightPaint : edgePaint;
            int minAlpha = isFocusEdge ? 110 : 40;
            int maxAlpha = isFocusEdge ? 235 : 135;
            p.setAlpha(Math.round(minAlpha + depthFactor * (maxAlpha - minAlpha)));
            p.setStrokeWidth((isFocusEdge ? 1.35f : 1.0f) * density * (0.75f + 0.4f * depthFactor));

            canvas.drawLine(projX[from], projY[from], projX[to], projY[to], p);
        }

        for (int orderIdx = 0; orderIdx < drawOrder.length; orderIdx++) {
            int i = drawOrder[orderIdx];
            MiniGraphNode node = nodes.get(i);
            float cx = projX[i];
            float cy = projY[i];
            float pScale = projScale[i];
            float radius = node.radiusDp * density * pScale * scale;
            boolean focused = isFocusedNode(node);

            float depthFactor = clamp01((projZ[i] + maxHalfDepth) / (2f * maxHalfDepth));
            int alpha = focused ? 255 : Math.round(125 + depthFactor * 130);

            int colorIndex = (node.colorStatus >= 0 && node.colorStatus < paletteColors.length)
                    ? node.colorStatus
                    : COLOR_MUTED;
            int baseColor = paletteColors[colorIndex];

            haloPaint.setColor(baseColor);
            haloPaint.setAlpha(focused ? 65 : Math.round(20 + depthFactor * 35));
            canvas.drawCircle(cx, cy, radius * 1.65f, haloPaint);

            nodePaint.setColor(baseColor);
            nodePaint.setAlpha(alpha);
            canvas.drawCircle(cx, cy, radius, nodePaint);

            specularPaint.setAlpha(Math.round(55 + depthFactor * 75));
            canvas.drawCircle(cx - radius * 0.28f, cy - radius * 0.28f, radius * 0.32f, specularPaint);

            if (focused) {
                ringPaint.setAlpha(255);
                canvas.drawCircle(cx, cy, radius + 1.5f * density, ringPaint);
            }

            if (node.label != null && !node.label.isEmpty()) {
                float textScale = Math.max(0.75f, Math.min(1.25f, pScale));
                int labelAlpha = focused ? 255 : Math.round(115 + depthFactor * 140);
                if (node.tier == TIER_PRIMARY || focused) {
                    labelPaint.setColor(labelPrimaryColor);
                    labelPaint.setTextSize(9.5f * scaledDensity * textScale);
                    labelPaint.setTypeface(Typeface.DEFAULT_BOLD);
                } else if (node.tier == TIER_SECONDARY) {
                    labelPaint.setColor(labelSecondaryColor);
                    labelPaint.setTextSize(8.5f * scaledDensity * textScale);
                    labelPaint.setTypeface(Typeface.DEFAULT);
                } else {
                    labelPaint.setColor(labelMutedColor);
                    labelPaint.setTextSize(7.5f * scaledDensity * textScale);
                    labelPaint.setTypeface(Typeface.DEFAULT);
                }
                labelPaint.setAlpha(labelAlpha);
                float labelY = cy + radius + (10f * density * textScale);
                canvas.drawText(node.label, cx, labelY, labelPaint);
            }
        }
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
            MiniGraphNode node = nodes.get(i);
            float lx = (node.normX - 0.5f) * graphW;
            float ly = (node.normY - 0.5f) * graphH;
            float lz = (node.normZ - 0.5f) * graphD;

            // Rotate around Y axis
            float x1 = lx * cosY + lz * sinY;
            float z1 = -lx * sinY + lz * cosY;

            // Rotate around X axis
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

        // Back-to-front painter's sort (ascending Z)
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

    private boolean isFocusedNode(@NonNull MiniGraphNode node) {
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
                    if (Math.hypot(event.getX() - downTouchX, event.getY() - downTouchY) > 6f * density) {
                        isDragging = true;
                    }
                    rotationY += dx * 0.0085f;
                    rotationX = Math.max(-MAX_ROTATION_X, Math.min(MAX_ROTATION_X, rotationX - dy * 0.0085f));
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

        float hitRadius = 26f * density;
        MiniGraphNode bestNode = null;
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
        float maxW = DESIGN_WIDTH_DP * density;
        float maxH = DESIGN_HEIGHT_DP * density;
        float fitScale = Math.min(1f, Math.min(w / maxW, h / maxH));
        float graphW = maxW * fitScale;
        float graphH = maxH * fitScale;
        outBounds[0] = (w - graphW) * 0.5f;
        outBounds[1] = (h - graphH) * 0.5f;
        outBounds[2] = graphW;
        outBounds[3] = graphH;
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }
}
