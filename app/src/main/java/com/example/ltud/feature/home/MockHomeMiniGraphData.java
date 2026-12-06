package com.example.ltud.feature.home;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.ltud.R;
import com.example.ltud.core.components.KnowledgeGraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphEdge;
import com.example.ltud.core.components.KnowledgeGraphData.GraphNode;

import java.util.Arrays;

/**
 * Temporary mock 2D mini-graph payload matching the future backend API structure.
 */
final class MockHomeMiniGraphData {

    private static final float DESIGN_WIDTH = 316f;
    private static final float DESIGN_HEIGHT = 175f;

    private MockHomeMiniGraphData() {
    }

    static GraphData getDefaultGraph(@NonNull Context context) {
        String[] labels = context.getResources().getStringArray(R.array.home_graph_node_labels);

        GraphNode[] mockNodes = {
                new GraphNode("h-ctdl", KnowledgeGraphData.labelAt(labels, 0), 72f / DESIGN_WIDTH, 44f / DESIGN_HEIGHT, 7.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
                new GraphNode("h-arr", KnowledgeGraphData.labelAt(labels, 1), 34f / DESIGN_WIDTH, 62f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-hash", KnowledgeGraphData.labelAt(labels, 2), 112f / DESIGN_WIDTH, 26f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-tree", KnowledgeGraphData.labelAt(labels, 3), 76f / DESIGN_WIDTH, 116f / DESIGN_HEIGHT, 6.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
                new GraphNode("h-avl", KnowledgeGraphData.labelAt(labels, 4), 36f / DESIGN_WIDTH, 126f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-heap", KnowledgeGraphData.labelAt(labels, 5), 120f / DESIGN_WIDTH, 146f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-graph", KnowledgeGraphData.labelAt(labels, 6), 212f / DESIGN_WIDTH, 46f / DESIGN_HEIGHT, 7.5f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false),
                new GraphNode("h-bfs", KnowledgeGraphData.labelAt(labels, 7), 162f / DESIGN_WIDTH, 56f / DESIGN_HEIGHT, 5.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-dijk", KnowledgeGraphData.labelAt(labels, 8), 262f / DESIGN_WIDTH, 34f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-bell", KnowledgeGraphData.labelAt(labels, 9), 274f / DESIGN_WIDTH, 76f / DESIGN_HEIGHT, 5.0f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-dp", KnowledgeGraphData.labelAt(labels, 10), 214f / DESIGN_WIDTH, 118f / DESIGN_HEIGHT, 9.0f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_PRIMARY, true),
                new GraphNode("h-rec", KnowledgeGraphData.labelAt(labels, 11), 152f / DESIGN_WIDTH, 98f / DESIGN_HEIGHT, 5.5f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false),
                new GraphNode("h-knap", KnowledgeGraphData.labelAt(labels, 12), 272f / DESIGN_WIDTH, 132f / DESIGN_HEIGHT, 5.0f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-lis", KnowledgeGraphData.labelAt(labels, 13), 176f / DESIGN_WIDTH, 150f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-bit", KnowledgeGraphData.labelAt(labels, 14), 242f / DESIGN_WIDTH, 152f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
                new GraphNode("h-trie", KnowledgeGraphData.labelAt(labels, 15), 120f / DESIGN_WIDTH, 74f / DESIGN_HEIGHT, 4.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false)
        };

        GraphEdge[] mockEdges = {
                new GraphEdge("h-ctdl", "h-arr"),
                new GraphEdge("h-ctdl", "h-hash"),
                new GraphEdge("h-ctdl", "h-tree"),
                new GraphEdge("h-ctdl", "h-bfs"),
                new GraphEdge("h-ctdl", "h-trie"),
                new GraphEdge("h-tree", "h-avl"),
                new GraphEdge("h-tree", "h-heap"),
                new GraphEdge("h-tree", "h-rec"),
                new GraphEdge("h-tree", "h-trie"),
                new GraphEdge("h-graph", "h-bfs"),
                new GraphEdge("h-graph", "h-dijk"),
                new GraphEdge("h-graph", "h-bell"),
                new GraphEdge("h-graph", "h-dp"),
                new GraphEdge("h-graph", "h-hash"),
                new GraphEdge("h-rec", "h-dp"),
                new GraphEdge("h-dp", "h-knap"),
                new GraphEdge("h-dp", "h-lis"),
                new GraphEdge("h-dp", "h-bit"),
                new GraphEdge("h-dp", "h-bell"),
                new GraphEdge("h-dp", "h-bfs"),
                new GraphEdge("h-rec", "h-ctdl"),
                new GraphEdge("h-rec", "h-bfs"),
                new GraphEdge("h-rec", "h-lis"),
                new GraphEdge("h-bell", "h-dijk"),
                new GraphEdge("h-bell", "h-knap"),
                new GraphEdge("h-bit", "h-knap")
        };

        return new GraphData(
                Arrays.asList(mockNodes),
                Arrays.asList(mockEdges)
        );
    }
}
