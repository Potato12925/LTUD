package com.example.ltud.feature.home;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.ltud.R;

import java.util.Arrays;

/**
 * Temporary mock mini-graph payload matching the future backend API structure.
 */
final class MockHomeMiniGraphData {

    private static final float DESIGN_WIDTH = 316f;
    private static final float DESIGN_HEIGHT = 175f;

    private MockHomeMiniGraphData() {
    }

    static HomeMiniGraphView.MiniGraphData getDefaultGraph(@NonNull Context context) {
        String[] labels = context.getResources().getStringArray(R.array.home_graph_node_labels);

        HomeMiniGraphView.MiniGraphNode[] mockNodes = {
                new HomeMiniGraphView.MiniGraphNode("h-ctdl", labelAt(labels, 0), 72f / DESIGN_WIDTH, 44f / DESIGN_HEIGHT, 0.72f, 6f, HomeMiniGraphView.COLOR_EMERALD, HomeMiniGraphView.TIER_SECONDARY, false),
                new HomeMiniGraphView.MiniGraphNode("h-arr", labelAt(labels, 1), 34f / DESIGN_WIDTH, 62f / DESIGN_HEIGHT, 0.34f, 3f, HomeMiniGraphView.COLOR_EMERALD, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-hash", labelAt(labels, 2), 112f / DESIGN_WIDTH, 26f / DESIGN_HEIGHT, 0.28f, 3f, HomeMiniGraphView.COLOR_EMERALD, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-tree", labelAt(labels, 3), 76f / DESIGN_WIDTH, 116f / DESIGN_HEIGHT, 0.58f, 5f, HomeMiniGraphView.COLOR_EMERALD, HomeMiniGraphView.TIER_SECONDARY, false),
                new HomeMiniGraphView.MiniGraphNode("h-avl", labelAt(labels, 4), 36f / DESIGN_WIDTH, 126f / DESIGN_HEIGHT, 0.24f, 3f, HomeMiniGraphView.COLOR_EMERALD, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-heap", labelAt(labels, 5), 120f / DESIGN_WIDTH, 146f / DESIGN_HEIGHT, 0.78f, 3f, HomeMiniGraphView.COLOR_MUTED, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-graph", labelAt(labels, 6), 212f / DESIGN_WIDTH, 46f / DESIGN_HEIGHT, 0.66f, 6f, HomeMiniGraphView.COLOR_AMBER, HomeMiniGraphView.TIER_SECONDARY, false),
                new HomeMiniGraphView.MiniGraphNode("h-bfs", labelAt(labels, 7), 162f / DESIGN_WIDTH, 56f / DESIGN_HEIGHT, 0.42f, 3.5f, HomeMiniGraphView.COLOR_EMERALD, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-dijk", labelAt(labels, 8), 262f / DESIGN_WIDTH, 34f / DESIGN_HEIGHT, 0.30f, 3f, HomeMiniGraphView.COLOR_MUTED, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-bell", labelAt(labels, 9), 274f / DESIGN_WIDTH, 76f / DESIGN_HEIGHT, 0.80f, 3.5f, HomeMiniGraphView.COLOR_ROSE, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-dp", labelAt(labels, 10), 214f / DESIGN_WIDTH, 118f / DESIGN_HEIGHT, 0.74f, 7f, HomeMiniGraphView.COLOR_ROSE, HomeMiniGraphView.TIER_PRIMARY, true),
                new HomeMiniGraphView.MiniGraphNode("h-rec", labelAt(labels, 11), 152f / DESIGN_WIDTH, 98f / DESIGN_HEIGHT, 0.20f, 4f, HomeMiniGraphView.COLOR_AMBER, HomeMiniGraphView.TIER_SECONDARY, false),
                new HomeMiniGraphView.MiniGraphNode("h-knap", labelAt(labels, 12), 272f / DESIGN_WIDTH, 132f / DESIGN_HEIGHT, 0.46f, 3.5f, HomeMiniGraphView.COLOR_ROSE, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-lis", labelAt(labels, 13), 176f / DESIGN_WIDTH, 150f / DESIGN_HEIGHT, 0.85f, 3f, HomeMiniGraphView.COLOR_MUTED, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-bit", labelAt(labels, 14), 242f / DESIGN_WIDTH, 152f / DESIGN_HEIGHT, 0.18f, 3f, HomeMiniGraphView.COLOR_MUTED, HomeMiniGraphView.TIER_MUTED, false),
                new HomeMiniGraphView.MiniGraphNode("h-trie", labelAt(labels, 15), 120f / DESIGN_WIDTH, 74f / DESIGN_HEIGHT, 0.52f, 3f, HomeMiniGraphView.COLOR_MUTED, HomeMiniGraphView.TIER_MUTED, false)
        };

        HomeMiniGraphView.MiniGraphEdge[] mockEdges = {
                new HomeMiniGraphView.MiniGraphEdge("h-ctdl", "h-arr"),
                new HomeMiniGraphView.MiniGraphEdge("h-ctdl", "h-hash"),
                new HomeMiniGraphView.MiniGraphEdge("h-ctdl", "h-tree"),
                new HomeMiniGraphView.MiniGraphEdge("h-ctdl", "h-bfs"),
                new HomeMiniGraphView.MiniGraphEdge("h-ctdl", "h-trie"),
                new HomeMiniGraphView.MiniGraphEdge("h-tree", "h-avl"),
                new HomeMiniGraphView.MiniGraphEdge("h-tree", "h-heap"),
                new HomeMiniGraphView.MiniGraphEdge("h-tree", "h-rec"),
                new HomeMiniGraphView.MiniGraphEdge("h-tree", "h-trie"),
                new HomeMiniGraphView.MiniGraphEdge("h-graph", "h-bfs"),
                new HomeMiniGraphView.MiniGraphEdge("h-graph", "h-dijk"),
                new HomeMiniGraphView.MiniGraphEdge("h-graph", "h-bell"),
                new HomeMiniGraphView.MiniGraphEdge("h-graph", "h-dp"),
                new HomeMiniGraphView.MiniGraphEdge("h-graph", "h-hash"),
                new HomeMiniGraphView.MiniGraphEdge("h-dp", "h-rec"),
                new HomeMiniGraphView.MiniGraphEdge("h-dp", "h-knap"),
                new HomeMiniGraphView.MiniGraphEdge("h-dp", "h-lis"),
                new HomeMiniGraphView.MiniGraphEdge("h-dp", "h-bit"),
                new HomeMiniGraphView.MiniGraphEdge("h-dp", "h-bell"),
                new HomeMiniGraphView.MiniGraphEdge("h-dp", "h-bfs"),
                new HomeMiniGraphView.MiniGraphEdge("h-rec", "h-ctdl"),
                new HomeMiniGraphView.MiniGraphEdge("h-rec", "h-bfs"),
                new HomeMiniGraphView.MiniGraphEdge("h-rec", "h-lis"),
                new HomeMiniGraphView.MiniGraphEdge("h-bell", "h-dijk"),
                new HomeMiniGraphView.MiniGraphEdge("h-bell", "h-knap"),
                new HomeMiniGraphView.MiniGraphEdge("h-bit", "h-knap")
        };

        return new HomeMiniGraphView.MiniGraphData(
                Arrays.asList(mockNodes),
                Arrays.asList(mockEdges)
        );
    }

    @NonNull
    private static String labelAt(@NonNull String[] labels, int index) {
        return index >= 0 && index < labels.length ? labels[index] : "";
    }
}
