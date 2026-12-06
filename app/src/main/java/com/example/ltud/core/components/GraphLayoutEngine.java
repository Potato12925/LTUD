package com.example.ltud.core.components;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.ltud.core.components.KnowledgeGraphData.GraphData;
import com.example.ltud.core.components.KnowledgeGraphData.GraphEdge;
import com.example.ltud.core.components.KnowledgeGraphData.GraphNode;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java 2D graph indexer and grid-accelerated force-directed layout engine.
 * <p>
 * Complexity:
 * <ul>
 *     <li>Indexing ({@link #buildIndex(GraphData)}): O(V + E) time, O(V + E) space.</li>
 *     <li>Grid-accelerated layout ({@link #computeLayout(GraphData, LayoutConfig)}):
 *         O(K * (V + E)) expected time for bounded-density graphs, O(V + E) space
 *         with zero per-iteration heap allocations.</li>
 *     <li>Overlap resolution: O(P * V) expected time via {@link SpatialGrid}.</li>
 * </ul>
 */
public final class GraphLayoutEngine {

    private static final float GOLDEN_ANGLE_RAD = 2.3999632f;
    private static final float MIN_DIST_SQ = 1e-4f;
    private static final float MIN_NODE_RADIUS_PX = 3f;
    private static final float MIN_REPEL_CUTOFF_PX = 40f;
    private static final float MIN_OVERLAP_CELL_PX = 12f;
    private static final float INITIAL_TEMP_RATIO = 0.12f;
    private static final float INITIAL_SPIRAL_RADIUS_RATIO = 0.42f;
    private static final float GRAVITY_STRENGTH = 0.045f;
    private static final float COOLING_FACTOR = 0.93f;
    private static final float REPEL_CUTOFF_MULTIPLIER = 1.8f;
    private static final float PRIMARY_PUSH_WEIGHT = 0.35f;
    private static final float EQUAL_PUSH_WEIGHT = 0.5f;
    private static final int DEFAULT_OVERLAP_PASSES = 6;
    private static final int HASH_PRIME_X = 73856093;
    private static final int HASH_PRIME_Y = 19349663;

    private GraphLayoutEngine() {
    }

    public static final class GraphIndex {
        public final int nodeCount;
        public final int edgeCount;
        @NonNull
        public final Map<String, Integer> idToIndex;
        @NonNull
        public final int[] edgeFrom;
        @NonNull
        public final int[] edgeTo;
        @NonNull
        public final int[][] outgoingNeighbors;
        @NonNull
        public final int[][] incomingNeighbors;
        public final int defaultFocusedIndex;

        GraphIndex(
                int nodeCount,
                int edgeCount,
                @NonNull Map<String, Integer> idToIndex,
                @NonNull int[] edgeFrom,
                @NonNull int[] edgeTo,
                @NonNull int[][] outgoingNeighbors,
                @NonNull int[][] incomingNeighbors,
                int defaultFocusedIndex
        ) {
            this.nodeCount = nodeCount;
            this.edgeCount = edgeCount;
            this.idToIndex = idToIndex;
            this.edgeFrom = edgeFrom;
            this.edgeTo = edgeTo;
            this.outgoingNeighbors = outgoingNeighbors;
            this.incomingNeighbors = incomingNeighbors;
            this.defaultFocusedIndex = defaultFocusedIndex;
        }

        public int indexOf(@Nullable String nodeId) {
            if (nodeId == null) {
                return -1;
            }
            Integer idx = idToIndex.get(nodeId);
            return idx != null ? idx : -1;
        }

        /**
         * Marks {@code focusedIndex} and its 1-hop incoming/outgoing neighbors in O(deg(v)).
         */
        public void fillAdjacentMask(int focusedIndex, @NonNull boolean[] mask) {
            Arrays.fill(mask, false);
            if (focusedIndex < 0 || focusedIndex >= nodeCount) {
                return;
            }
            mask[focusedIndex] = true;
            for (int neighbor : outgoingNeighbors[focusedIndex]) {
                mask[neighbor] = true;
            }
            for (int neighbor : incomingNeighbors[focusedIndex]) {
                mask[neighbor] = true;
            }
        }
    }

    public static final class LayoutConfig {
        public final float worldWidth;
        public final float worldHeight;
        public final int iterations;
        public final boolean preserveExistingPositions;
        public final float minNodeSpacingPx;
        public final float density;

        public LayoutConfig(
                float worldWidth,
                float worldHeight,
                int iterations,
                boolean preserveExistingPositions,
                float minNodeSpacingPx,
                float density
        ) {
            this.worldWidth = Math.max(1f, worldWidth);
            this.worldHeight = Math.max(1f, worldHeight);
            this.iterations = Math.max(0, iterations);
            this.preserveExistingPositions = preserveExistingPositions;
            this.minNodeSpacingPx = Math.max(0f, minNodeSpacingPx);
            this.density = Math.max(0.5f, density);
        }
    }

    public static final class LayoutResult {
        @NonNull
        public final GraphIndex index;
        @NonNull
        public final float[] x;
        @NonNull
        public final float[] y;
        @NonNull
        public final float[] radiusPx;
        public final float minX;
        public final float minY;
        public final float maxX;
        public final float maxY;

        LayoutResult(
                @NonNull GraphIndex index,
                @NonNull float[] x,
                @NonNull float[] y,
                @NonNull float[] radiusPx,
                float minX,
                float minY,
                float maxX,
                float maxY
        ) {
            this.index = index;
            this.x = x;
            this.y = y;
            this.radiusPx = radiusPx;
            this.minX = minX;
            this.minY = minY;
            this.maxX = maxX;
            this.maxY = maxY;
        }
    }

    private static final class ForceWorkspace {
        final float[] posX;
        final float[] posY;
        final float[] dispX;
        final float[] dispY;
        final float idealLength;
        final float idealSq;
        final float centerX;
        final float centerY;

        ForceWorkspace(
                @NonNull float[] posX,
                @NonNull float[] posY,
                @NonNull LayoutConfig config
        ) {
            int n = posX.length;
            this.posX = posX;
            this.posY = posY;
            this.dispX = new float[n];
            this.dispY = new float[n];
            float area = config.worldWidth * config.worldHeight;
            this.idealLength = (float) Math.sqrt(area / Math.max(1, n));
            this.idealSq = idealLength * idealLength;
            this.centerX = config.worldWidth * 0.5f;
            this.centerY = config.worldHeight * 0.5f;
        }
    }

    private static final class SpatialGrid {
        final int[] cellHead;
        final int[] nextInCell;
        final int bucketMask;
        final float invCellSize;

        SpatialGrid(int nodeCount, float cellSize) {
            int gridBuckets = nextPowerOfTwo(Math.max(16, nodeCount * 2));
            this.cellHead = new int[gridBuckets];
            this.nextInCell = new int[nodeCount];
            this.bucketMask = gridBuckets - 1;
            this.invCellSize = 1f / Math.max(1f, cellSize);
        }

        void populate(@NonNull float[] posX, @NonNull float[] posY) {
            Arrays.fill(cellHead, -1);
            for (int i = 0; i < posX.length; i++) {
                int bucket = bucketAt(cellCoord(posX[i]), cellCoord(posY[i]));
                nextInCell[i] = cellHead[bucket];
                cellHead[bucket] = i;
            }
        }

        int cellCoord(float position) {
            return (int) Math.floor(position * invCellSize);
        }

        int bucketAt(int gx, int gy) {
            return ((gx * HASH_PRIME_X) ^ (gy * HASH_PRIME_Y)) & bucketMask;
        }
    }

    @NonNull
    public static GraphIndex buildIndex(@NonNull GraphData data) {
        List<GraphNode> nodes = data.nodes;
        List<GraphEdge> edges = data.edges;
        int n = nodes.size();
        Map<String, Integer> idToIndex = new HashMap<>(Math.max(16, (int) (n / 0.75f) + 1));
        int defaultFocused = indexNodes(nodes, idToIndex);

        int rawEdgeCount = edges.size();
        int[] tempFrom = new int[rawEdgeCount];
        int[] tempTo = new int[rawEdgeCount];
        int[] outDegree = new int[n];
        int[] inDegree = new int[n];
        int validEdges = 0;

        for (int i = 0; i < rawEdgeCount; i++) {
            GraphEdge edge = edges.get(i);
            Integer fromIdx = idToIndex.get(edge.sourceId);
            Integer toIdx = idToIndex.get(edge.targetId);
            if (fromIdx == null || toIdx == null || fromIdx.equals(toIdx)) {
                continue;
            }
            int from = fromIdx;
            int to = toIdx;
            tempFrom[validEdges] = from;
            tempTo[validEdges] = to;
            outDegree[from]++;
            inDegree[to]++;
            validEdges++;
        }

        int[] edgeFrom = validEdges == rawEdgeCount ? tempFrom : Arrays.copyOf(tempFrom, validEdges);
        int[] edgeTo = validEdges == rawEdgeCount ? tempTo : Arrays.copyOf(tempTo, validEdges);

        int[][] outgoing = new int[n][];
        int[][] incoming = new int[n][];
        for (int i = 0; i < n; i++) {
            outgoing[i] = new int[outDegree[i]];
            incoming[i] = new int[inDegree[i]];
        }
        populateAdjacency(edgeFrom, edgeTo, validEdges, outgoing, incoming);

        return new GraphIndex(
                n, validEdges, idToIndex, edgeFrom, edgeTo, outgoing, incoming, defaultFocused
        );
    }

    private static int indexNodes(
            @NonNull List<GraphNode> nodes,
            @NonNull Map<String, Integer> idToIndex
    ) {
        int n = nodes.size();
        int defaultFocused = n > 0 ? 0 : -1;
        boolean foundExplicitFocus = false;
        for (int i = 0; i < n; i++) {
            GraphNode node = nodes.get(i);
            idToIndex.put(node.id, i);
            if (!foundExplicitFocus && node.focused) {
                defaultFocused = i;
                foundExplicitFocus = true;
            }
        }
        return defaultFocused;
    }

    private static void populateAdjacency(
            @NonNull int[] edgeFrom,
            @NonNull int[] edgeTo,
            int validEdges,
            @NonNull int[][] outgoing,
            @NonNull int[][] incoming
    ) {
        int n = outgoing.length;
        int[] outCursor = new int[n];
        int[] inCursor = new int[n];
        for (int i = 0; i < validEdges; i++) {
            int from = edgeFrom[i];
            int to = edgeTo[i];
            outgoing[from][outCursor[from]++] = to;
            incoming[to][inCursor[to]++] = from;
        }
    }

    @NonNull
    public static LayoutResult computeLayout(@NonNull GraphData data, @NonNull LayoutConfig config) {
        GraphIndex index = buildIndex(data);
        int n = index.nodeCount;
        float[] posX = new float[n];
        float[] posY = new float[n];
        float[] radiusPx = new float[n];
        boolean[] isPrimary = new boolean[n];

        if (n == 0) {
            return new LayoutResult(index, posX, posY, radiusPx, 0f, 0f, 0f, 0f);
        }

        boolean allHavePositions = extractNodeMetrics(data.nodes, config.density, radiusPx, isPrimary);
        float maxRadius = maxOf(radiusPx);

        if (allHavePositions) {
            initializeFromNormalized(data.nodes, posX, posY, config);
        } else {
            initializeSpiral(posX, posY, config);
        }

        boolean runForceLayout = !config.preserveExistingPositions || !allHavePositions;
        if (runForceLayout && n > 1 && config.iterations > 0) {
            runGridAcceleratedForceLayout(index, new ForceWorkspace(posX, posY, config), config);
        }

        if (n > 1) {
            resolveOverlapsWithGrid(posX, posY, radiusPx, isPrimary, config.minNodeSpacingPx, maxRadius);
        }

        return buildLayoutResult(index, posX, posY, radiusPx);
    }

    /**
     * Naive O(K * (N^2 + E)) force-directed baseline kept for unit-test benchmarking against
     * {@link #computeLayout(GraphData, LayoutConfig)}.
     */
    @NonNull
    static LayoutResult computeNaiveForceLayout(@NonNull GraphData data, @NonNull LayoutConfig config) {
        GraphIndex index = buildIndex(data);
        int n = index.nodeCount;
        float[] posX = new float[n];
        float[] posY = new float[n];
        float[] radiusPx = new float[n];
        if (n == 0) {
            return new LayoutResult(index, posX, posY, radiusPx, 0f, 0f, 0f, 0f);
        }

        for (int i = 0; i < n; i++) {
            radiusPx[i] = Math.max(MIN_NODE_RADIUS_PX, data.nodes.get(i).radiusDp * config.density);
        }
        initializeSpiral(posX, posY, config);

        ForceWorkspace ws = new ForceWorkspace(posX, posY, config);
        float temperature = Math.min(config.worldWidth, config.worldHeight) * INITIAL_TEMP_RATIO;

        for (int iter = 0; iter < config.iterations; iter++) {
            Arrays.fill(ws.dispX, 0f);
            Arrays.fill(ws.dispY, 0f);
            accumulateAllPairsRepulsion(ws);
            accumulateEdgesAndIntegrate(index, ws, temperature);
            temperature *= COOLING_FACTOR;
        }

        return buildLayoutResult(index, posX, posY, radiusPx);
    }

    private static boolean extractNodeMetrics(
            @NonNull List<GraphNode> nodes,
            float density,
            @NonNull float[] outRadiusPx,
            @NonNull boolean[] outIsPrimary
    ) {
        boolean allHavePositions = true;
        for (int i = 0; i < nodes.size(); i++) {
            GraphNode node = nodes.get(i);
            outRadiusPx[i] = Math.max(MIN_NODE_RADIUS_PX, node.radiusDp * density);
            outIsPrimary[i] = node.tier == KnowledgeGraphData.TIER_PRIMARY || node.focused;
            if (!node.hasNormalizedPosition()) {
                allHavePositions = false;
            }
        }
        return allHavePositions;
    }

    private static float maxOf(@NonNull float[] values) {
        float max = 1f;
        for (float v : values) {
            if (v > max) {
                max = v;
            }
        }
        return max;
    }

    private static void initializeFromNormalized(
            @NonNull List<GraphNode> nodes,
            @NonNull float[] posX,
            @NonNull float[] posY,
            @NonNull LayoutConfig config
    ) {
        for (int i = 0; i < nodes.size(); i++) {
            GraphNode node = nodes.get(i);
            posX[i] = node.normX * config.worldWidth;
            posY[i] = node.normY * config.worldHeight;
        }
    }

    private static void initializeSpiral(
            @NonNull float[] posX,
            @NonNull float[] posY,
            @NonNull LayoutConfig config
    ) {
        int n = posX.length;
        float cx = config.worldWidth * 0.5f;
        float cy = config.worldHeight * 0.5f;
        float maxR = Math.min(config.worldWidth, config.worldHeight) * INITIAL_SPIRAL_RADIUS_RATIO;

        for (int i = 0; i < n; i++) {
            float r = maxR * (float) Math.sqrt((i + 0.5f) / Math.max(1, n));
            float theta = i * GOLDEN_ANGLE_RAD;
            posX[i] = cx + r * (float) Math.cos(theta);
            posY[i] = cy + r * (float) Math.sin(theta);
        }
    }

    private static void accumulateAllPairsRepulsion(@NonNull ForceWorkspace ws) {
        int n = ws.posX.length;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                float dx = ws.posX[i] - ws.posX[j];
                float dy = ws.posY[i] - ws.posY[j];
                float dist = (float) Math.sqrt(Math.max(MIN_DIST_SQ, dx * dx + dy * dy));
                float force = ws.idealSq / dist;
                float fx = (dx / dist) * force;
                float fy = (dy / dist) * force;
                ws.dispX[i] += fx;
                ws.dispY[i] += fy;
                ws.dispX[j] -= fx;
                ws.dispY[j] -= fy;
            }
        }
    }

    private static void runGridAcceleratedForceLayout(
            @NonNull GraphIndex index,
            @NonNull ForceWorkspace ws,
            @NonNull LayoutConfig config
    ) {
        float repelCutoff = Math.max(MIN_REPEL_CUTOFF_PX, ws.idealLength * REPEL_CUTOFF_MULTIPLIER);
        SpatialGrid grid = new SpatialGrid(index.nodeCount, repelCutoff);
        float temperature = Math.min(config.worldWidth, config.worldHeight) * INITIAL_TEMP_RATIO;

        for (int iter = 0; iter < config.iterations; iter++) {
            Arrays.fill(ws.dispX, 0f);
            Arrays.fill(ws.dispY, 0f);
            grid.populate(ws.posX, ws.posY);
            accumulateGridRepulsion(ws, grid, repelCutoff);
            accumulateEdgesAndIntegrate(index, ws, temperature);
            temperature *= COOLING_FACTOR;
        }
    }

    private static void accumulateGridRepulsion(
            @NonNull ForceWorkspace ws,
            @NonNull SpatialGrid grid,
            float repelCutoff
    ) {
        float cutoffSq = repelCutoff * repelCutoff;
        int n = ws.posX.length;

        for (int i = 0; i < n; i++) {
            int gx = grid.cellCoord(ws.posX[i]);
            int gy = grid.cellCoord(ws.posY[i]);

            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) {
                    int j = grid.cellHead[grid.bucketAt(gx + ox, gy + oy)];
                    while (j != -1) {
                        if (j > i) {
                            applyRepulsionPair(ws, i, j, repelCutoff, cutoffSq);
                        }
                        j = grid.nextInCell[j];
                    }
                }
            }
        }
    }

    private static void applyRepulsionPair(
            @NonNull ForceWorkspace ws,
            int i,
            int j,
            float repelCutoff,
            float cutoffSq
    ) {
        float dx = ws.posX[i] - ws.posX[j];
        float dy = ws.posY[i] - ws.posY[j];
        float distSq = dx * dx + dy * dy;
        if (distSq >= cutoffSq) {
            return;
        }
        float dist = (float) Math.sqrt(Math.max(MIN_DIST_SQ, distSq));
        float falloff = 1f - (dist / repelCutoff);
        float force = (ws.idealSq / dist) * falloff;
        float fx = (dx / dist) * force;
        float fy = (dy / dist) * force;
        ws.dispX[i] += fx;
        ws.dispY[i] += fy;
        ws.dispX[j] -= fx;
        ws.dispY[j] -= fy;
    }

    private static void accumulateEdgesAndIntegrate(
            @NonNull GraphIndex index,
            @NonNull ForceWorkspace ws,
            float temperature
    ) {
        for (int e = 0; e < index.edgeCount; e++) {
            int from = index.edgeFrom[e];
            int to = index.edgeTo[e];
            float dx = ws.posX[from] - ws.posX[to];
            float dy = ws.posY[from] - ws.posY[to];
            float dist = (float) Math.sqrt(Math.max(MIN_DIST_SQ, dx * dx + dy * dy));
            float force = (dist * dist) / ws.idealLength;
            float fx = (dx / dist) * force;
            float fy = (dy / dist) * force;
            ws.dispX[from] -= fx;
            ws.dispY[from] -= fy;
            ws.dispX[to] += fx;
            ws.dispY[to] += fy;
        }

        int n = index.nodeCount;
        for (int i = 0; i < n; i++) {
            ws.dispX[i] += (ws.centerX - ws.posX[i]) * GRAVITY_STRENGTH;
            ws.dispY[i] += (ws.centerY - ws.posY[i]) * GRAVITY_STRENGTH;

            float dx = ws.dispX[i];
            float dy = ws.dispY[i];
            float dispLen = (float) Math.sqrt(dx * dx + dy * dy);
            if (dispLen > 1e-4f) {
                float step = Math.min(dispLen, temperature);
                ws.posX[i] += (dx / dispLen) * step;
                ws.posY[i] += (dy / dispLen) * step;
            }
        }
    }

    private static void resolveOverlapsWithGrid(
            @NonNull float[] posX,
            @NonNull float[] posY,
            @NonNull float[] radiusPx,
            @NonNull boolean[] isPrimary,
            float minSpacingPx,
            float maxRadiusPx
    ) {
        float cellSize = Math.max(MIN_OVERLAP_CELL_PX, maxRadiusPx * 2f + minSpacingPx);
        SpatialGrid grid = new SpatialGrid(posX.length, cellSize);

        for (int pass = 0; pass < DEFAULT_OVERLAP_PASSES; pass++) {
            grid.populate(posX, posY);
            if (!runOverlapPass(posX, posY, radiusPx, isPrimary, minSpacingPx, grid)) {
                break;
            }
        }
    }

    private static boolean runOverlapPass(
            @NonNull float[] posX,
            @NonNull float[] posY,
            @NonNull float[] radiusPx,
            @NonNull boolean[] isPrimary,
            float minSpacingPx,
            @NonNull SpatialGrid grid
    ) {
        boolean movedAny = false;
        for (int i = 0; i < posX.length; i++) {
            int gx = grid.cellCoord(posX[i]);
            int gy = grid.cellCoord(posY[i]);
            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) {
                    int j = grid.cellHead[grid.bucketAt(gx + ox, gy + oy)];
                    while (j != -1) {
                        if (j > i && separateOverlapPair(
                                posX, posY, radiusPx, isPrimary, minSpacingPx, i, j)) {
                            movedAny = true;
                        }
                        j = grid.nextInCell[j];
                    }
                }
            }
        }
        return movedAny;
    }

    private static boolean separateOverlapPair(
            @NonNull float[] posX,
            @NonNull float[] posY,
            @NonNull float[] radiusPx,
            @NonNull boolean[] isPrimary,
            float minSpacingPx,
            int i,
            int j
    ) {
        float minAllowed = radiusPx[i] + radiusPx[j] + minSpacingPx;
        float dx = posX[i] - posX[j];
        float dy = posY[i] - posY[j];
        float distSq = dx * dx + dy * dy;
        if (distSq >= minAllowed * minAllowed) {
            return false;
        }
        float dist = (float) Math.sqrt(Math.max(MIN_DIST_SQ, distSq));
        float overlap = minAllowed - dist;
        float nx = dist > 1e-3f ? dx / dist : 1f;
        float ny = dist > 1e-3f ? dy / dist : 0f;
        float weightI = isPrimary[i] && !isPrimary[j] ? PRIMARY_PUSH_WEIGHT : EQUAL_PUSH_WEIGHT;
        float weightJ = 1f - weightI;
        posX[i] += nx * overlap * weightI;
        posY[i] += ny * overlap * weightI;
        posX[j] -= nx * overlap * weightJ;
        posY[j] -= ny * overlap * weightJ;
        return true;
    }

    @NonNull
    private static LayoutResult buildLayoutResult(
            @NonNull GraphIndex index,
            @NonNull float[] posX,
            @NonNull float[] posY,
            @NonNull float[] radiusPx
    ) {
        int n = posX.length;
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;

        for (int i = 0; i < n; i++) {
            float r = radiusPx[i];
            if (posX[i] - r < minX) minX = posX[i] - r;
            if (posY[i] - r < minY) minY = posY[i] - r;
            if (posX[i] + r > maxX) maxX = posX[i] + r;
            if (posY[i] + r > maxY) maxY = posY[i] + r;
        }
        return new LayoutResult(index, posX, posY, radiusPx, minX, minY, maxX, maxY);
    }

    private static int nextPowerOfTwo(int value) {
        int v = value - 1;
        v |= v >> 1;
        v |= v >> 2;
        v |= v >> 4;
        v |= v >> 8;
        v |= v >> 16;
        return Math.max(16, v + 1);
    }
}
