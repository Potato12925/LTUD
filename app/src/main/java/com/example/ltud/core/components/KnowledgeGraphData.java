package com.example.ltud.core.components;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable 2D knowledge graph model shared across graph views, layout engine, and data sources.
 */
public final class KnowledgeGraphData {

    public static final int STATUS_ALL = -1;
    public static final int STATUS_MASTERED = 0;
    public static final int STATUS_FRAGILE = 1;
    public static final int STATUS_GAP = 2;
    public static final int STATUS_UNEXPLORED = 3;

    public static final int TIER_PRIMARY = 0;
    public static final int TIER_SECONDARY = 1;
    public static final int TIER_MUTED = 2;

    private KnowledgeGraphData() {
    }

    public static final class GraphNode {
        @NonNull
        public final String id;
        @NonNull
        public final String label;
        @NonNull
        public final String meta;
        public final float normX;
        public final float normY;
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
            this.radiusDp = radiusDp;
            this.status = status;
            this.tier = tier;
            this.focused = focused;
        }

        public GraphNode(
                @NonNull String id,
                @NonNull String label,
                float normX,
                float normY,
                float radiusDp,
                int status,
                int tier,
                boolean focused
        ) {
            this(id, label, "", normX, normY, radiusDp, status, tier, focused);
        }

        public boolean hasNormalizedPosition() {
            return !Float.isNaN(normX) && !Float.isNaN(normY) && normX >= 0f && normY >= 0f;
        }
    }

    public static final class GraphEdge {
        @NonNull
        public final String sourceId;
        @NonNull
        public final String targetId;

        public GraphEdge(@NonNull String sourceId, @NonNull String targetId) {
            this.sourceId = sourceId;
            this.targetId = targetId;
        }
    }

    public static final class GraphData {
        @NonNull
        public final List<GraphNode> nodes;
        @NonNull
        public final List<GraphEdge> edges;

        public GraphData(@NonNull List<GraphNode> nodes, @NonNull List<GraphEdge> edges) {
            this.nodes = Collections.unmodifiableList(new ArrayList<>(nodes));
            this.edges = Collections.unmodifiableList(new ArrayList<>(edges));
        }
    }

    /** Returns the label at {@code index}, or an empty string when out of bounds. */
    @NonNull
    public static String labelAt(@NonNull String[] labels, int index) {
        return index >= 0 && index < labels.length ? labels[index] : "";
    }
}
