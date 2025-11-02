package graph.scc;

import model.Graph;
import model.Edge;
import util.Metrics;

import java.util.*;

public class TarjanSCC {
    private final Graph g;
    private final Metrics metrics;

    public TarjanSCC(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    public List<List<Integer>> run() {
        metrics.startTimer("scc.time");
        int n = g.n;
        int[] disc = new int[n];
        int[] low = new int[n];
        boolean[] onStack = new boolean[n];
        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);
        Deque<Integer> stack = new ArrayDeque<>();
        List<List<Integer>> sccs = new ArrayList<>();
        int[] time = new int[]{0};

        for (int i = 0; i < n; i++) {
            if (disc[i] == -1) dfs(i, disc, low, onStack, stack, sccs, time);
        }
        metrics.stopTimer("scc.time");
        metrics.inc("scc.count", sccs.size());
        return sccs;
    }

    private void dfs(int u, int[] disc, int[] low, boolean[] onStack, Deque<Integer> stack, List<List<Integer>> sccs, int[] time) {
        disc[u] = low[u] = time[0]++;
        stack.push(u);
        onStack[u] = true;
        metrics.inc("scc.dfs.visits", 1);

        for (var e : g.adj.get(u)) {
            metrics.inc("scc.edges", 1);
            int v = e.v;
            if (disc[v] == -1) {
                dfs(v, disc, low, onStack, stack, sccs, time);
                low[u] = Math.min(low[u], low[v]);
            } else if (onStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                onStack[v] = false;
                comp.add(v);
                if (v == u) break;
            }
            sccs.add(comp);
        }
    }

    public static Condensation buildCondensation(Graph g, List<List<Integer>> sccs) {
        int comps = sccs.size();
        int n = g.n;
        int[] compOf = new int[n];
        for (int i = 0; i < comps; i++) {
            for (int v : sccs.get(i)) compOf[v] = i;
        }
        List<Set<Integer>> cadjSets = new ArrayList<>();
        for (int i = 0; i < comps; i++) cadjSets.add(new HashSet<>());
        List<List<Integer>> cadj = new ArrayList<>();
        for (int i = 0; i < comps; i++) cadj.add(new ArrayList<>());

        for (Edge e : g.edges) {
            int cu = compOf[e.u];
            int cv = compOf[e.v];
            if (cu != cv && !cadjSets.get(cu).contains(cv)) {
                cadjSets.get(cu).add(cv);
                cadj.get(cu).add(cv);
            }
        }
        return new Condensation(comps, cadj, compOf);
    }

    public static class Condensation {
        public final int comps;
        public final List<List<Integer>> adj;
        public final int[] compOf;
        public Condensation(int comps, List<List<Integer>> adj, int[] compOf) {
            this.comps = comps; this.adj = adj; this.compOf = compOf;
        }
    }
}
