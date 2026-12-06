package com.example.ltud.core.components;

import com.example.ltud.core.components.GraphLayoutEngine.GraphIndex;
import com.example.ltud.core.components.GraphLayoutEngine.LayoutConfig;
import com.example.ltud.core.components.GraphLayoutEngine.LayoutResult;
import com.example.ltud.core.components.KnowledgeGraphData.GraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphEdge;
import com.example.ltud.core.components.KnowledgeGraphData.GraphNode;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests and performance benchmarks for {@link GraphLayoutEngine}.
 */
public class GraphLayoutEngineTest {

    @Test
    public void buildIndex_ignoresSelfLoopsAndMissingEndpoints() {
        GraphData data = new GraphData(
                Arrays.asList(
                        new GraphNode("a", "A", 0.2f, 0.2f, 8f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_PRIMARY, true),
                        new GraphNode("b", "B", 0.5f, 0.5f, 6f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false),
                        new GraphNode("c", "C", 0.8f, 0.8f, 6f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_MUTED, false)
                ),
                Arrays.asList(
                        new GraphEdge("a", "b"),
                        new GraphEdge("a", "a"),
                        new GraphEdge("b", "missing"),
                        new GraphEdge("c", "b")
                )
        );

        GraphIndex index = GraphLayoutEngine.buildIndex(data);
        assertEquals(3, index.nodeCount);
        assertEquals(2, index.edgeCount);
        assertEquals(0, index.defaultFocusedIndex);
        assertEquals(1, index.outgoingNeighbors[0].length);
        assertEquals(2, index.incomingNeighbors[1].length);

        boolean[] mask = new boolean[3];
        index.fillAdjacentMask(0, mask);
        assertTrue(mask[0]);
        assertTrue(mask[1]);
        assertFalse(mask[2]);
    }

    @Test
    public void computeLayout_resolvesOverlappingNodes() {
        List<GraphNode> overlapping = Arrays.asList(
                new GraphNode("n1", "Node 1", 0.50f, 0.50f, 10f, KnowledgeGraphData.STATUS_GAP, KnowledgeGraphData.TIER_PRIMARY, true),
                new GraphNode("n2", "Node 2", 0.50f, 0.50f, 10f, KnowledgeGraphData.STATUS_MASTERED, KnowledgeGraphData.TIER_SECONDARY, false),
                new GraphNode("n3", "Node 3", 0.51f, 0.50f, 10f, KnowledgeGraphData.STATUS_FRAGILE, KnowledgeGraphData.TIER_SECONDARY, false)
        );
        GraphData data = new GraphData(overlapping, Arrays.asList(
                new GraphEdge("n1", "n2"),
                new GraphEdge("n1", "n3")
        ));

        LayoutConfig config = new LayoutConfig(400f, 400f, 60, true, 16f, 1f);
        LayoutResult result = GraphLayoutEngine.computeLayout(data, config);

        for (int i = 0; i < 3; i++) {
            assertFalse(Float.isNaN(result.x[i]));
            assertFalse(Float.isNaN(result.y[i]));
            for (int j = i + 1; j < 3; j++) {
                float dx = result.x[i] - result.x[j];
                float dy = result.y[i] - result.y[j];
                float dist = (float) Math.hypot(dx, dy);
                float minCenterDist = result.radiusPx[i] + result.radiusPx[j];
                assertTrue("Nodes " + i + " and " + j + " still overlap: dist=" + dist, dist >= minCenterDist);
            }
        }
    }

    @Test
    public void benchmark_gridAcceleratedVsNaiveForceLayout() {
        int[] sizes = {24, 200, 1000};
        for (int n : sizes) {
            GraphData data = generateSyntheticGraph(n, n * 2, 42L + n);
            float worldSize = (float) Math.sqrt(n) * 140f;
            LayoutConfig config = new LayoutConfig(worldSize, worldSize, 60, false, 16f, 1f);

            // Warmup on small slice
            if (n == 24) {
                GraphLayoutEngine.computeLayout(data, config);
                GraphLayoutEngine.computeNaiveForceLayout(data, config);
            }

            long tNaiveStart = System.nanoTime();
            LayoutResult naive = GraphLayoutEngine.computeNaiveForceLayout(data, config);
            long tNaiveMs = (System.nanoTime() - tNaiveStart) / 1_000_000L;

            long tGridStart = System.nanoTime();
            LayoutResult grid = GraphLayoutEngine.computeLayout(data, config);
            long tGridMs = (System.nanoTime() - tGridStart) / 1_000_000L;

            System.out.println("[BENCHMARK] N=" + n + ", E=" + naive.index.edgeCount
                    + " | Naive=" + tNaiveMs + " ms"
                    + " | GridAccelerated=" + tGridMs + " ms");

            assertEquals(n, grid.index.nodeCount);
            for (int i = 0; i < n; i++) {
                assertFalse(Float.isNaN(grid.x[i]));
                assertFalse(Float.isNaN(grid.y[i]));
            }
        }
    }

    private static GraphData generateSyntheticGraph(int nodeCount, int edgeCount, long seed) {
        Random random = new Random(seed);
        List<GraphNode> nodes = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) {
            nodes.add(new GraphNode(
                    "node-" + i,
                    "Concept " + i,
                    Float.NaN,
                    Float.NaN,
                    i == 0 ? 10f : 6f,
                    i % 4,
                    i == 0 ? KnowledgeGraphData.TIER_PRIMARY : KnowledgeGraphData.TIER_SECONDARY,
                    i == 0
            ));
        }
        List<GraphEdge> edges = new ArrayList<>(edgeCount);
        for (int i = 1; i < nodeCount; i++) {
            int parent = random.nextInt(i);
            edges.add(new GraphEdge("node-" + parent, "node-" + i));
        }
        for (int i = nodeCount - 1; i < edgeCount; i++) {
            int a = random.nextInt(nodeCount);
            int b = random.nextInt(nodeCount);
            if (a != b) {
                edges.add(new GraphEdge("node-" + a, "node-" + b));
            }
        }
        return new GraphData(nodes, edges);
    }
}
