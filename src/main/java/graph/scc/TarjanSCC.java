package graph.scc;

import graph.model.Graph;
import utils.Metrics;

import java.util.*;

public class TarjanSCC {
    private final Graph g;
    private final Metrics metrics;

    public TarjanSCC(Graph g, Metrics metrics) { this.g = g; this.metrics = metrics; }

    private Map<String,Integer> index = new HashMap<>();
    private Map<String,Integer> lowlink = new HashMap<>();
    private Deque<String> stack = new ArrayDeque<>();
    private Set<String> onStack = new HashSet<>();
    private int idx = 0;
    private final List<List<String>> sccs = new ArrayList<>();

    public List<List<String>> run() {
        for (String v : g.getNodes()) {
            if (!index.containsKey(v)) strongConnect(v);
        }
        return sccs;
    }

    private void strongConnect(String v) {
        index.put(v, idx);
        lowlink.put(v, idx);
        idx++;
        stack.push(v);
        onStack.add(v);
        metrics.count("dfs_visits");
        for (Graph.Edge e : g.getNeighbors(v)) {
            metrics.count("scc_edges");
            String w = e.to;
            if (!index.containsKey(w)) {
                strongConnect(w);
                lowlink.put(v, Math.min(lowlink.get(v), lowlink.get(w)));
            } else if (onStack.contains(w)) {
                lowlink.put(v, Math.min(lowlink.get(v), index.get(w)));
            }
        }
        if (lowlink.get(v).equals(index.get(v))) {
            List<String> comp = new ArrayList<>();
            String w;
            do {
                w = stack.pop();
                onStack.remove(w);
                comp.add(w);
                metrics.count("scc_pop");
            } while (!w.equals(v));
            sccs.add(comp);
        }
    }
}
