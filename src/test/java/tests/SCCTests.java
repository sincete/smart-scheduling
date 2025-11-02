package tests;

import graph.scc.TarjanSCC;
import model.Graph;
import org.junit.jupiter.api.Test;
import util.SimpleMetrics;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SCCTests {
    @Test
    public void testSimpleCycle() {
        Graph g = new Graph(3, true);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        g.addEdge(2,0,1);
        var metrics = new SimpleMetrics();
        TarjanSCC t = new TarjanSCC(g, metrics);
        List<List<Integer>> sccs = t.run();
        assertEquals(1, sccs.size());
        assertTrue(sccs.get(0).size() == 3);
    }

    @Test
    public void testDAG() {
        Graph g = new Graph(3, true);
        g.addEdge(0,1,1);
        g.addEdge(1,2,1);
        var metrics = new SimpleMetrics();
        TarjanSCC t = new TarjanSCC(g, metrics);
        List<List<Integer>> sccs = t.run();
        assertEquals(3, sccs.size());
    }
}
