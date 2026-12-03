package com.example.ltud.feature.home;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.ltud.R;
import com.example.ltud.core.components.KnowledgeGraph3DView;

import java.util.Arrays;

/**
 * Temporary mock mini-graph payload matching the future backend API structure.
 */
final class MockHomeMiniGraphData {

    private static final float DESIGN_WIDTH = 316f;
    private static final float DESIGN_HEIGHT = 175f;

    private MockHomeMiniGraphData() {
    }

    static KnowledgeGraph3DView.GraphData getDefaultGraph(@NonNull Context context) {
        String[] labels = context.getResources().getStringArray(R.array.home_graph_node_labels);

        KnowledgeGraph3DView.GraphNode[] mockNodes = {
                new KnowledgeGraph3DView.GraphNode("h-ctdl", labelAt(labels, 0), 72f / DESIGN_WIDTH, 44f / DESIGN_HEIGHT, 0.72f, 6f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_SECONDARY, false),
                new KnowledgeGraph3DView.GraphNode("h-arr", labelAt(labels, 1), 34f / DESIGN_WIDTH, 62f / DESIGN_HEIGHT, 0.34f, 3f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-hash", labelAt(labels, 2), 112f / DESIGN_WIDTH, 26f / DESIGN_HEIGHT, 0.28f, 3f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-tree", labelAt(labels, 3), 76f / DESIGN_WIDTH, 116f / DESIGN_HEIGHT, 0.58f, 5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_SECONDARY, false),
                new KnowledgeGraph3DView.GraphNode("h-avl", labelAt(labels, 4), 36f / DESIGN_WIDTH, 126f / DESIGN_HEIGHT, 0.24f, 3f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-heap", labelAt(labels, 5), 120f / DESIGN_WIDTH, 146f / DESIGN_HEIGHT, 0.78f, 3f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-graph", labelAt(labels, 6), 212f / DESIGN_WIDTH, 46f / DESIGN_HEIGHT, 0.66f, 6f, KnowledgeGraph3DView.STATUS_FRAGILE, KnowledgeGraph3DView.TIER_SECONDARY, false),
                new KnowledgeGraph3DView.GraphNode("h-bfs", labelAt(labels, 7), 162f / DESIGN_WIDTH, 56f / DESIGN_HEIGHT, 0.42f, 3.5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-dijk", labelAt(labels, 8), 262f / DESIGN_WIDTH, 34f / DESIGN_HEIGHT, 0.30f, 3f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-bell", labelAt(labels, 9), 274f / DESIGN_WIDTH, 76f / DESIGN_HEIGHT, 0.80f, 3.5f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-dp", labelAt(labels, 10), 214f / DESIGN_WIDTH, 118f / DESIGN_HEIGHT, 0.74f, 7f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_PRIMARY, true),
                new KnowledgeGraph3DView.GraphNode("h-rec", labelAt(labels, 11), 152f / DESIGN_WIDTH, 98f / DESIGN_HEIGHT, 0.20f, 4f, KnowledgeGraph3DView.STATUS_FRAGILE, KnowledgeGraph3DView.TIER_SECONDARY, false),
                new KnowledgeGraph3DView.GraphNode("h-knap", labelAt(labels, 12), 272f / DESIGN_WIDTH, 132f / DESIGN_HEIGHT, 0.46f, 3.5f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-lis", labelAt(labels, 13), 176f / DESIGN_WIDTH, 150f / DESIGN_HEIGHT, 0.85f, 3f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-bit", labelAt(labels, 14), 242f / DESIGN_WIDTH, 152f / DESIGN_HEIGHT, 0.18f, 3f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
                new KnowledgeGraph3DView.GraphNode("h-trie", labelAt(labels, 15), 120f / DESIGN_WIDTH, 74f / DESIGN_HEIGHT, 0.52f, 3f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false)
        };

        KnowledgeGraph3DView.GraphEdge[] mockEdges = {
                new KnowledgeGraph3DView.GraphEdge("h-ctdl", "h-arr"),
                new KnowledgeGraph3DView.GraphEdge("h-ctdl", "h-hash"),
                new KnowledgeGraph3DView.GraphEdge("h-ctdl", "h-tree"),
                new KnowledgeGraph3DView.GraphEdge("h-ctdl", "h-bfs"),
                new KnowledgeGraph3DView.GraphEdge("h-ctdl", "h-trie"),
                new KnowledgeGraph3DView.GraphEdge("h-tree", "h-avl"),
                new KnowledgeGraph3DView.GraphEdge("h-tree", "h-heap"),
                new KnowledgeGraph3DView.GraphEdge("h-tree", "h-rec"),
                new KnowledgeGraph3DView.GraphEdge("h-tree", "h-trie"),
                new KnowledgeGraph3DView.GraphEdge("h-graph", "h-bfs"),
                new KnowledgeGraph3DView.GraphEdge("h-graph", "h-dijk"),
                new KnowledgeGraph3DView.GraphEdge("h-graph", "h-bell"),
                new KnowledgeGraph3DView.GraphEdge("h-graph", "h-dp"),
                new KnowledgeGraph3DView.GraphEdge("h-graph", "h-hash"),
                new KnowledgeGraph3DView.GraphEdge("h-dp", "h-rec"),
                new KnowledgeGraph3DView.GraphEdge("h-dp", "h-knap"),
                new KnowledgeGraph3DView.GraphEdge("h-dp", "h-lis"),
                new KnowledgeGraph3DView.GraphEdge("h-dp", "h-bit"),
                new KnowledgeGraph3DView.GraphEdge("h-dp", "h-bell"),
                new KnowledgeGraph3DView.GraphEdge("h-dp", "h-bfs"),
                new KnowledgeGraph3DView.GraphEdge("h-rec", "h-ctdl"),
                new KnowledgeGraph3DView.GraphEdge("h-rec", "h-bfs"),
                new KnowledgeGraph3DView.GraphEdge("h-rec", "h-lis"),
                new KnowledgeGraph3DView.GraphEdge("h-bell", "h-dijk"),
                new KnowledgeGraph3DView.GraphEdge("h-bell", "h-knap"),
                new KnowledgeGraph3DView.GraphEdge("h-bit", "h-knap")
        };

        return new KnowledgeGraph3DView.GraphData(
                Arrays.asList(mockNodes),
                Arrays.asList(mockEdges)
        );
    }

    @NonNull
    private static String labelAt(@NonNull String[] labels, int index) {
        return index >= 0 && index < labels.length ? labels[index] : "";
    }
}
