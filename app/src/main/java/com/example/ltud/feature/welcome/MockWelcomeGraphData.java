package com.example.ltud.feature.welcome;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.ltud.R;
import com.example.ltud.core.components.KnowledgeGraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphEdge;
import com.example.ltud.core.components.KnowledgeGraphData.GraphNode;

import java.util.Arrays;

/**
 * Provides the static 2D knowledge graph illustration shown on the first welcome step.
 */
final class MockWelcomeGraphData {

    private MockWelcomeGraphData() {
    }

    @NonNull
    static GraphData getPreviewGraph(@NonNull Context context) {
        String[] labels = context.getResources().getStringArray(R.array.welcome_graph_preview_nodes);
        return new GraphData(
                Arrays.asList(
                        new GraphNode("w-dp", KnowledgeGraphData.labelAt(labels, 0), 0.50f, 0.48f, 13f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_PRIMARY, true),
                        new GraphNode("w-rec", KnowledgeGraphData.labelAt(labels, 1), 0.26f, 0.30f, 8.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
                        new GraphNode("w-memo", KnowledgeGraphData.labelAt(labels, 2), 0.74f, 0.32f, 8.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
                        new GraphNode("w-tree", KnowledgeGraphData.labelAt(labels, 3), 0.31f, 0.70f, 8.5f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false),
                        new GraphNode("w-knap", KnowledgeGraphData.labelAt(labels, 4), 0.71f, 0.68f, 9f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_SECONDARY, false),
                        new GraphNode("w-div", KnowledgeGraphData.labelAt(labels, 5), 0.52f, 0.20f, 6.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
                        new GraphNode("w-arr", KnowledgeGraphData.labelAt(labels, 6), 0.18f, 0.54f, 6.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
                        new GraphNode("w-lis", KnowledgeGraphData.labelAt(labels, 7), 0.82f, 0.54f, 6.5f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_MUTED, false)
                ),
                Arrays.asList(
                        new GraphEdge("w-rec", "w-dp"),
                        new GraphEdge("w-memo", "w-dp"),
                        new GraphEdge("w-tree", "w-dp"),
                        new GraphEdge("w-dp", "w-knap"),
                        new GraphEdge("w-div", "w-rec"),
                        new GraphEdge("w-div", "w-memo"),
                        new GraphEdge("w-arr", "w-rec"),
                        new GraphEdge("w-arr", "w-tree"),
                        new GraphEdge("w-memo", "w-lis"),
                        new GraphEdge("w-lis", "w-knap"),
                        new GraphEdge("w-tree", "w-knap")
                )
        );
    }
}
