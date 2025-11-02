package tests;

import graph.dagsp.DAGShortestPaths;
import model.Graph;
import org.junit.jupiter.api.Test;
import util.SimpleMetrics;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DAGSPTests {
    @Test
    public void testShortest() {
        Graph g = new Graph(4, true);
        g.addEdge(0,1,1);
        g.addEdge(0,2,4);
        g.addEdge(1,2,2);
        g.addEdge(2,3,1);
        var metrics = new SimpleMetrics();
        DAGShortestPaths dsp = new DAGShortestPaths(g, metrics);
        List<Integer> topo = List.of(0,1,2,3);
        var res = dsp.shortestPathsFrom(0, topo);
        assertEquals(0, res.dist[0]);
        assertEquals(1, res.dist[1]);
        assertEquals(3, res.dist[2]);
        assertEquals(4, res.dist[3]);
    }
}
