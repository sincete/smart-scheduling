package model;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    public final int n;
    public final List<Edge> edges;
    public final List<List<Edge>> adj; // adjacency list
    public final boolean directed;

    public Graph(int n, boolean directed) {
        this.n = n;
        this.directed = directed;
        this.edges = new ArrayList<>();
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    public void addEdge(int u, int v, long w) {
        Edge e = new Edge(u, v, w);
        edges.add(e);
        adj.get(u).add(e);
        if (!directed) {

            adj.get(v).add(new Edge(v, u, w));
        }
    }
}
