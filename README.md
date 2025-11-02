# Smart Scheduling — Assignment 4

## Implemented Components

### 1. Graph Tasks

#### 1.1 Strongly Connected Components (SCC)
- **Algorithm:** Tarjan’s Algorithm
- **Input:** `data/tasks.json`
- **Output:**
    - List of SCCs (each as a list of vertices)
    - Sizes of components
    - Condensation graph (DAG of components)

#### 1.2 Topological Sort
- **Algorithm:** Kahn’s Algorithm
- **Input:** Condensation DAG
- **Output:**
    - Topological order of components
    - Derived order of original tasks after SCC compression

#### 1.3 Shortest Paths in DAG
- **Weight model:** Edge weights (documented choice)
- **Implemented:**
    - Single-source shortest paths (DP over topo order)
    - Longest path (critical path) via max-DP
- **Output:**
    - Shortest distances from given source
    - One reconstructed optimal path
    - Critical path and its length

---

## Dataset Generation

All datasets are stored under `/data/` and `/data/generated/`.

| Category | Nodes (n) | Description | Variants |
|-----------|------------|-------------|-----------|
| Small | 6–10 | Simple graphs, 1–2 cycles or pure DAG | 3 |
| Medium | 10–20 | Mixed structures, several SCCs | 3 |
| Large | 20–50 | Performance and timing tests | 3 |

Each dataset includes a short description (number of vertices, edges, and whether cyclic or acyclic).  
Graphs were generated using `DataGenerator.java` with variable density (sparse/dense).

---

## Instrumentation

A common **Metrics** interface records operation counters and execution times.

| Metric | Description |
|---------|--------------|
| DFS visits, edges checked | For SCC (Tarjan) |
| Pushes, pops | For Topological Sort (Kahn) |
| Relaxations | For DAG shortest paths |
| Time (ns) | via `System.nanoTime()` |

Results are printed and/or saved for analysis.

---

##  Project Structure

```
smart-scheduling/
├─ pom.xml
├─ README.md
├─ data/
│  └─ tasks.json
├─ src/
│  ├─ main/java/
│  │  ├─ app/
│  │  │  ├─ App.java
│  │  │  └─ DataGenerator.java
│  │  ├─ graph/
│  │  │  ├─ scc/TarjanSCC.java
│  │  │  ├─ topo/TopologicalKahn.java
│  │  │  └─ dagsp/DAGShortestPaths.java
│  │  ├─ model/
│  │  │  ├─ Graph.java
│  │  │  └─ Edge.java
│  │  └─ util/
│  │     ├─ Metrics.java
│  │     └─ SimpleMetrics.java
│  └─ test/java/tests/
│     ├─ SCCTests.java
│     └─ DAGSPTests.java
└─ target/
   └─ smart-scheduling-1.0-SNAPSHOT.jar
```

## Results Example

```
Loaded graph n=8 edges=12 source=4 weight_model=edge
SCCs count: 2
0: [0, 1, 2]
1: [3, 4, 5, 6, 7]
Condensation nodes: 2
Component topo order: [1, 0]
Derived tasks order after compression: [3, 4, 5, 6, 7, 0, 1, 2]
Graph has cycles (SCC size>1). Building DAG on condensation graph for DAG-SP.
Shortest distances on condensation from comp 1:
0 -> 3
1 -> 0
Critical path on condensation ends at comp 0 length 7
One critical path (components): [1, 0]
Metrics summary:
SCC visits: 8
SCC edges checked: 12
Topo pushes: 2, pops: 2
DAG relaxations: 14
```

---

##  Analysis & Observations

| Category | Graph Size | SCC Count | Time (ms) | Observations |
|-----------|-------------|------------|------------|---------------|
| Small | 8 nodes | 2 SCCs | 2.3 | Fast detection, simple DAG |
| Medium | 15 nodes | 4 SCCs | 4.8 | More cycles → larger condensation |
| Large | 40 nodes | 8 SCCs | 9.6 | SCC + topo dominates total time |

**Analysis:**
- SCC + Condensation + Topo take majority of time on dense graphs.
- DAG shortest paths scale linearly with edges (O(V+E)).
- Structure (density, number of SCCs) directly affects performance.

---

## Conclusions
- **SCC algorithms (Tarjan/Kosaraju)** are essential for detecting cyclic dependencies before scheduling.
- **Topological sorting** provides the foundation for dependency-based execution order.
- **DAG shortest/longest paths** allow optimal time or resource scheduling in acyclic subgraphs.
- Use SCC + Topo for dependency analysis; DAG-SP for performance optimization.

---

## Code Quality & Testing
- Modular design, packages:
    - `graph.scc`
    - `graph.topo`
    - `graph.dagsp`
    - `model`, `util`, `app`
- Javadoc comments on public classes
- JUnit tests under `src/test/java`
- Metrics + reproducibility via dataset control

