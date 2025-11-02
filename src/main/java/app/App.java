package app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import graph.dagsp.DAGShortestPaths;
import graph.scc.TarjanSCC;
import graph.scc.TarjanSCC.Condensation;
import graph.topo.TopologicalKahn;
import model.Graph;
import model.Edge;
import util.SimpleMetrics;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class App {
    public static void main(String[] args) throws Exception {
        String path = "data/tasks.json";
        if (args.length > 0) path = args[0];
        ObjectMapper om = new ObjectMapper();
        JsonNode root = om.readTree(new File(path));
        boolean directed = root.path("directed").asBoolean(true);
        int n = root.path("n").asInt();
        Graph g = new Graph(n, directed);
        for (JsonNode e : root.path("edges")) {
            int u = e.path("u").asInt();
            int v = e.path("v").asInt();
            long w = e.path("w").asLong(1);
            g.addEdge(u, v, w);
        }
        int source = root.path("source").asInt(0);
        String weightModel = root.path("weight_model").asText("edge");

        System.out.println("Loaded graph n=" + g.n + " edges=" + g.edges.size() + " source=" + source + " weight_model=" + weightModel);

        var metrics = new SimpleMetrics();

        var tarjan = new TarjanSCC(g, metrics);
        List<List<Integer>> sccs = tarjan.run();
        System.out.println("SCCs count: " + sccs.size());
        for (int i = 0; i < sccs.size(); i++) System.out.println(i + ": " + sccs.get(i));

        Condensation cond = TarjanSCC.buildCondensation(g, sccs);
        System.out.println("Condensation nodes: " + cond.comps);

        var topo = new TopologicalKahn(cond.adj, metrics);
        List<Integer> compOrder = topo.kahnOrder();
        System.out.println("Component topo order: " + compOrder);
        List<Integer> derivedTaskOrder = TopologicalKahn.expandOrder(compOrder, sccs);
        System.out.println("Derived tasks order after compression: " + derivedTaskOrder);

        boolean hasCycle = sccs.stream().anyMatch(c -> c.size() > 1);
        if (hasCycle) {
            System.out.println("Graph has cycles (SCC size>1). Building DAG on condensation graph for DAG-SP.");
            Graph cgraph = new Graph(cond.comps, true);
            for (var e : g.edges) {
                int cu = cond.compOf[e.u];
                int cv = cond.compOf[e.v];
                if (cu != cv) cgraph.addEdge(cu, cv, e.w);
            }
            var topoC = new TopologicalKahn(cond.adj, metrics);
            var compTopo = topoC.kahnOrder();
            DAGShortestPaths dsp = new DAGShortestPaths(cgraph, metrics);
            int srcComp = cond.compOf[source];
            var res = dsp.shortestPathsFrom(srcComp, compTopo);
            System.out.println("Shortest distances on condensation from comp " + srcComp + ":");
            for (int i=0;i<res.dist.length;i++) System.out.println(i + " -> " + res.dist[i]);
            var longest = dsp.longestPath(compTopo);
            System.out.println("Critical path on condensation ends at comp " + longest.sinkNode + " length " + longest.sinkDist);
            System.out.println("One critical path (components): " + longest.reconstructPath(longest.sinkNode));
        } else {
            System.out.println("Graph is DAG; running DAG shortest/longest on original graph.");
            List<List<Integer>> adj = g.adj.stream().map(list -> list.stream().map(e -> e.v).collect(Collectors.toList())).collect(Collectors.toList());
            var topoOrig = new TopologicalKahn(adj, metrics);
            var order = topoOrig.kahnOrder();
            DAGShortestPaths dsp = new DAGShortestPaths(g, metrics);
            var sp = dsp.shortestPathsFrom(source, order);
            System.out.println("Shortest distances from " + source + ":");
            for (int i=0;i<sp.dist.length;i++) System.out.println(i + " -> " + sp.dist[i]);
            var longest = dsp.longestPath(order);
            System.out.println("Critical path ends at " + longest.sinkNode + " length " + longest.sinkDist);
            System.out.println("One critical path: " + longest.reconstructPath(longest.sinkNode));
        }

        System.out.println("Metrics summary:");
        System.out.println("SCC visits: " + metrics.get("scc.dfs.visits"));
        System.out.println("SCC edges checked: " + metrics.get("scc.edges"));
        System.out.println("Topo pushes: " + metrics.get("topo.pushes") + ", pops: " + metrics.get("topo.pops"));
        System.out.println("DAG relaxations: " + metrics.get("dagsp.relaxations"));
    }
}
