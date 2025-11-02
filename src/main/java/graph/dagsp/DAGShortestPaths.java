package graph.dagsp;

import model.Edge;
import model.Graph;
import util.Metrics;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class DAGShortestPaths {
    private final Graph g;
    private final Metrics metrics;

    public DAGShortestPaths(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    public Result shortestPathsFrom(int source, List<Integer> topoOrder) {
        metrics.startTimer("dagsp.shortest.time");
        int n = g.n;
        long INF = Long.MAX_VALUE / 4;
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int u : topoOrder) {
            if (dist[u] == INF) continue;
            for (Edge e : g.adj.get(u)) {
                metrics.inc("dagsp.relaxations", 1);
                if (dist[e.v] > dist[u] + e.w) {
                    dist[e.v] = dist[u] + e.w;
                    parent[e.v] = u;
                }
            }
        }
        metrics.stopTimer("dagsp.shortest.time");
        return new Result(dist, parent);
    }

    public Result longestPath(List<Integer> topoOrder) {
        metrics.startTimer("dagsp.longest.time");
        int n = g.n;
        long NEG_INF = Long.MIN_VALUE / 4;
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, NEG_INF);
        Arrays.fill(parent, -1);
        int[] indeg = new int[n];
        for (Edge e : g.edges) indeg[e.v]++;
        for (int i = 0; i < n; i++) if (indeg[i] == 0) dist[i] = 0;

        for (int u : topoOrder) {
            if (dist[u] == NEG_INF) continue;
            for (Edge e : g.adj.get(u)) {
                metrics.inc("dagsp.relaxations", 1);
                long cand = dist[u] + e.w;
                if (cand > dist[e.v]) {
                    dist[e.v] = cand;
                    parent[e.v] = u;
                }
            }
        }
        long best = NEG_INF;
        int bestNode = -1;
        for (int i = 0; i < n; i++) {
            if (dist[i] > best) { best = dist[i]; bestNode = i; }
        }
        metrics.stopTimer("dagsp.longest.time");
        return new Result(dist, parent, bestNode, best);
    }

    public static class Result {
        public final long[] dist;
        public final int[] parent;
        public final int sinkNode;
        public final long sinkDist;

        public Result(long[] dist, int[] parent) { this(dist,parent,-1,Long.MIN_VALUE); }

        public Result(long[] dist, int[] parent, int sinkNode, long sinkDist) {
            this.dist = dist; this.parent = parent; this.sinkNode = sinkNode; this.sinkDist = sinkDist;
        }

        public List<Integer> reconstructPath(int target) {
            if (target < 0 || target >= parent.length) return List.of();
            if (dist[target] == Long.MAX_VALUE/4 || dist[target]==Long.MIN_VALUE/4) return List.of();
            LinkedList<Integer> p = new LinkedList<>();
            int cur = target;
            while (cur != -1) { p.addFirst(cur); cur = parent[cur]; }
            return p;
        }
    }
}
