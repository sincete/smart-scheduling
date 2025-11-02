package graph.topo;

import util.Metrics;

import java.util.*;

public class TopologicalKahn {
    private final List<List<Integer>> adj;
    private final Metrics metrics;

    public TopologicalKahn(List<List<Integer>> adj, Metrics metrics) {
        this.adj = adj;
        this.metrics = metrics;
    }

    public List<Integer> kahnOrder() {
        metrics.startTimer("topo.time");
        int n = adj.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (int v : adj.get(u)) indeg[v]++;
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);

        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.remove();
            order.add(u);
            metrics.inc("topo.pops", 1);
            for (int v : adj.get(u)) {
                metrics.inc("topo.edges", 1);
                indeg[v]--;
                if (indeg[v] == 0) {
                    q.add(v);
                    metrics.inc("topo.pushes", 1);
                }
            }
        }
        metrics.stopTimer("topo.time");
        if (order.size() != n) throw new IllegalStateException("Condensation graph has cycle!");
        return order;
    }

    public static List<Integer> expandOrder(List<Integer> compOrder, List<List<Integer>> sccs) {
        List<Integer> res = new ArrayList<>();
        for (int comp : compOrder) {
            res.addAll(sccs.get(comp));
        }
        return res;
    }
}
