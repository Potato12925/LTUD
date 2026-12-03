package com.example.ltud.feature.graph;

import com.example.ltud.core.components.KnowledgeGraph3DView;

import java.util.Arrays;

/**
 * Temporary mock graph payload matching the future backend API structure.
 */
final class MockKnowledgeGraphData {

    private static final KnowledgeGraph3DView.GraphNode[] MOCK_NODES = {
            new KnowledgeGraph3DView.GraphNode("n-dp", "Quy hoạch động (42%)", "Tầng 2 • Khái niệm Cốt lõi", 0.52f, 0.52f, 8.0f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_PRIMARY, true),
            new KnowledgeGraph3DView.GraphNode("n-rec", "Đệ quy & Quay lui", "Tầng 1 • Tiền đề trực tiếp", 0.48f, 0.28f, 6.0f, KnowledgeGraph3DView.STATUS_FRAGILE, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-arr", "Mảng & Con trỏ", "Tầng 0 • Nền tảng", 0.29f, 0.24f, 5.5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-bfs", "Đồ thị BFS/DFS", "Tầng 1 • Khái niệm Cốt lõi", 0.24f, 0.51f, 6.5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-bell", "Bellman-Ford (30%)", "Tầng 2 • Đường đi ngắn nhất", 0.28f, 0.78f, 6.0f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-hash", "Hash Table", "Tầng 1 • Cấu trúc Băm", 0.76f, 0.26f, 5.0f, KnowledgeGraph3DView.STATUS_FRAGILE, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-tree", "Cây nhị phân", "Tầng 1 • Cấu trúc Cây", 0.36f, 0.39f, 5.0f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-knap", "Balo 0/1", "Tầng 2 • Bài toán DP", 0.68f, 0.43f, 4.5f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-bit", "Bitmask DP", "Tầng 3 • Nâng cao", 0.67f, 0.71f, 4.0f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-dijk", "Dijkstra", "Tầng 2 • Đồ thị có trọng số", 0.45f, 0.82f, 5.0f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_SECONDARY, false),
            new KnowledgeGraph3DView.GraphNode("n-memo", "Memoization", "Tầng 2 • Tối ưu đệ quy", 0.56f, 0.68f, 3.5f, KnowledgeGraph3DView.STATUS_FRAGILE, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-lis", "LIS", "Tầng 2 • Dãy con tăng", 0.73f, 0.57f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-coin", "Coin Change", "Tầng 2 • Bài toán DP", 0.86f, 0.51f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-lcs", "LCS", "Tầng 2 • Xâu con chung", 0.82f, 0.65f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-two", "Two Pointers", "Tầng 1 • Kỹ thuật mảng", 0.18f, 0.32f, 3.5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-bin", "Binary Search", "Tầng 1 • Tìm kiếm", 0.34f, 0.15f, 3.5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-back", "N-Queens", "Tầng 2 • Quay lui", 0.60f, 0.18f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-trie", "Trie", "Tầng 2 • Cây tiền tố", 0.88f, 0.35f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-bst", "BST", "Tầng 1 • Cây tìm kiếm", 0.15f, 0.44f, 3.5f, KnowledgeGraph3DView.STATUS_MASTERED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-topo", "Topo Sort", "Tầng 2 • DAG", 0.14f, 0.61f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-dsu", "Union-Find", "Tầng 2 • Tập hợp rời", 0.34f, 0.64f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-floyd", "Floyd-Warshall", "Tầng 3 • Mọi cặp đỉnh", 0.56f, 0.87f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-mst", "Kruskal", "Tầng 2 • Cây khung nhỏ nhất", 0.18f, 0.87f, 3.5f, KnowledgeGraph3DView.STATUS_UNEXPLORED, KnowledgeGraph3DView.TIER_MUTED, false),
            new KnowledgeGraph3DView.GraphNode("n-neg", "Chu trình âm", "Tầng 2 • Cảnh báo đồ thị", 0.38f, 0.73f, 3.5f, KnowledgeGraph3DView.STATUS_GAP, KnowledgeGraph3DView.TIER_MUTED, false)
    };

    private static final KnowledgeGraph3DView.GraphEdge[] MOCK_EDGES = {
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-rec"),
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-knap"),
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-memo"),
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-lis"),
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-bit"),
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-bfs"),
            new KnowledgeGraph3DView.GraphEdge("n-dp", "n-hash"),
            new KnowledgeGraph3DView.GraphEdge("n-rec", "n-arr"),
            new KnowledgeGraph3DView.GraphEdge("n-rec", "n-tree"),
            new KnowledgeGraph3DView.GraphEdge("n-rec", "n-back"),
            new KnowledgeGraph3DView.GraphEdge("n-arr", "n-two"),
            new KnowledgeGraph3DView.GraphEdge("n-arr", "n-bin"),
            new KnowledgeGraph3DView.GraphEdge("n-arr", "n-tree"),
            new KnowledgeGraph3DView.GraphEdge("n-bfs", "n-tree"),
            new KnowledgeGraph3DView.GraphEdge("n-bfs", "n-bst"),
            new KnowledgeGraph3DView.GraphEdge("n-bfs", "n-topo"),
            new KnowledgeGraph3DView.GraphEdge("n-bfs", "n-dsu"),
            new KnowledgeGraph3DView.GraphEdge("n-bfs", "n-bell"),
            new KnowledgeGraph3DView.GraphEdge("n-bfs", "n-dijk"),
            new KnowledgeGraph3DView.GraphEdge("n-bell", "n-dijk"),
            new KnowledgeGraph3DView.GraphEdge("n-bell", "n-mst"),
            new KnowledgeGraph3DView.GraphEdge("n-bell", "n-neg"),
            new KnowledgeGraph3DView.GraphEdge("n-dijk", "n-floyd"),
            new KnowledgeGraph3DView.GraphEdge("n-dijk", "n-neg"),
            new KnowledgeGraph3DView.GraphEdge("n-knap", "n-lis"),
            new KnowledgeGraph3DView.GraphEdge("n-knap", "n-coin"),
            new KnowledgeGraph3DView.GraphEdge("n-lis", "n-lcs"),
            new KnowledgeGraph3DView.GraphEdge("n-bit", "n-memo"),
            new KnowledgeGraph3DView.GraphEdge("n-bit", "n-lcs"),
            new KnowledgeGraph3DView.GraphEdge("n-hash", "n-back"),
            new KnowledgeGraph3DView.GraphEdge("n-hash", "n-trie")
    };

    private MockKnowledgeGraphData() {
    }

    static KnowledgeGraph3DView.GraphData getDefaultGraph() {
        return new KnowledgeGraph3DView.GraphData(
                Arrays.asList(MOCK_NODES),
                Arrays.asList(MOCK_EDGES)
        );
    }
}
