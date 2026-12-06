package com.example.ltud.feature.graph;

import com.example.ltud.core.components.KnowledgeGraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphEdge;
import com.example.ltud.core.components.KnowledgeGraphData.GraphNode;

import java.util.Arrays;

/**
 * Temporary mock 2D graph payload matching the future backend API structure.
 */
final class MockKnowledgeGraphData {

    private static final GraphNode[] MOCK_NODES = {
            new GraphNode("n-dp", "Quy hoạch động (42%)", "Tầng 2 • Khái niệm Cốt lõi", 0.52f, 0.52f, 11.0f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_PRIMARY, true),
            new GraphNode("n-rec", "Đệ quy & Quay lui", "Tầng 1 • Tiền đề trực tiếp", 0.48f, 0.28f, 8.0f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-arr", "Mảng & Con trỏ", "Tầng 0 • Nền tảng", 0.29f, 0.24f, 7.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-bfs", "Đồ thị BFS/DFS", "Tầng 1 • Khái niệm Cốt lõi", 0.24f, 0.51f, 8.5f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-bell", "Bellman-Ford (30%)", "Tầng 2 • Đường đi ngắn nhất", 0.28f, 0.78f, 7.5f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-hash", "Hash Table", "Tầng 1 • Cấu trúc Băm", 0.76f, 0.26f, 7.0f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-tree", "Cây nhị phân", "Tầng 1 • Cấu trúc Cây", 0.36f, 0.39f, 7.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-knap", "Balo 0/1 (30%)", "Tầng 2 • Bài toán DP", 0.68f, 0.43f, 7.0f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-bit", "Bitmask DP", "Tầng 3 • Nâng cao", 0.67f, 0.71f, 5.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-dijk", "Dijkstra", "Tầng 2 • Đồ thị có trọng số", 0.45f, 0.82f, 6.5f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-memo", "Memoization", "Tầng 2 • Tối ưu đệ quy", 0.56f, 0.68f, 6.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
            new GraphNode("n-lis", "LIS (62%)", "Tầng 2 • Dãy con tăng", 0.73f, 0.57f, 6.0f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-coin", "Coin Change", "Tầng 2 • Bài toán DP", 0.86f, 0.51f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-lcs", "LCS", "Tầng 2 • Xâu con chung", 0.82f, 0.65f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-two", "Two Pointers", "Tầng 1 • Kỹ thuật mảng", 0.18f, 0.32f, 5.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-bin", "Binary Search", "Tầng 1 • Tìm kiếm", 0.34f, 0.15f, 5.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-back", "N-Queens", "Tầng 2 • Quay lui", 0.60f, 0.18f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-trie", "Trie", "Tầng 2 • Cây tiền tố", 0.88f, 0.35f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-bst", "BST", "Tầng 1 • Cây tìm kiếm", 0.15f, 0.44f, 5.0f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-topo", "Topo Sort", "Tầng 2 • DAG", 0.14f, 0.61f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-dsu", "Union-Find", "Tầng 2 • Tập hợp rời", 0.34f, 0.64f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-floyd", "Floyd-Warshall", "Tầng 3 • Mọi cặp đỉnh", 0.56f, 0.87f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-mst", "Kruskal", "Tầng 2 • Cây khung nhỏ nhất", 0.18f, 0.87f, 5.0f, KnowledgeGraphData.STATUS_UNEXPLORED, KnowledgeGraphData.TIER_MUTED, false),
            new GraphNode("n-neg", "Chu trình âm", "Tầng 2 • Cảnh báo đồ thị", 0.38f, 0.73f, 5.0f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_MUTED, false)
    };

    private static final GraphEdge[] MOCK_EDGES = {
            new GraphEdge("n-rec", "n-dp"),
            new GraphEdge("n-dp", "n-knap"),
            new GraphEdge("n-memo", "n-dp"),
            new GraphEdge("n-dp", "n-lis"),
            new GraphEdge("n-dp", "n-bit"),
            new GraphEdge("n-bfs", "n-dp"),
            new GraphEdge("n-hash", "n-dp"),
            new GraphEdge("n-arr", "n-rec"),
            new GraphEdge("n-tree", "n-rec"),
            new GraphEdge("n-rec", "n-back"),
            new GraphEdge("n-arr", "n-two"),
            new GraphEdge("n-arr", "n-bin"),
            new GraphEdge("n-arr", "n-tree"),
            new GraphEdge("n-tree", "n-bfs"),
            new GraphEdge("n-tree", "n-bst"),
            new GraphEdge("n-bfs", "n-topo"),
            new GraphEdge("n-bfs", "n-dsu"),
            new GraphEdge("n-bfs", "n-bell"),
            new GraphEdge("n-bfs", "n-dijk"),
            new GraphEdge("n-bell", "n-dijk"),
            new GraphEdge("n-bell", "n-mst"),
            new GraphEdge("n-bell", "n-neg"),
            new GraphEdge("n-dijk", "n-floyd"),
            new GraphEdge("n-dijk", "n-neg"),
            new GraphEdge("n-knap", "n-lis"),
            new GraphEdge("n-knap", "n-coin"),
            new GraphEdge("n-lis", "n-lcs"),
            new GraphEdge("n-memo", "n-bit"),
            new GraphEdge("n-bit", "n-lcs"),
            new GraphEdge("n-hash", "n-back"),
            new GraphEdge("n-hash", "n-trie")
    };

    private MockKnowledgeGraphData() {
    }

    static GraphData getDefaultGraph() {
        return new GraphData(
                Arrays.asList(MOCK_NODES),
                Arrays.asList(MOCK_EDGES)
        );
    }
}
