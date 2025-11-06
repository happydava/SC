package graph.topo;

import graph.model.CondensationGraph;
import utils.Metrics;

import java.util.*;

public class KahnTopo {
    private final CondensationGraph g;
    private final Metrics metrics;
    public KahnTopo(CondensationGraph g, Metrics metrics) { this.g = g; this.metrics = metrics; }

    public List<Integer> topoOrder() {
        Map<Integer,Integer> indeg = new HashMap<>();
        for (int v : g.getComponents()) indeg.put(v, 0);
        for (int v : g.getComponents()) {
            for (int to : g.neighbors(v)) {
                indeg.put(to, indeg.getOrDefault(to,0)+1);
            }
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (Map.Entry<Integer,Integer> e : indeg.entrySet()) if (e.getValue()==0) q.add(e.getKey());
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int v = q.remove();
            order.add(v);
            metrics.count("kahn_pop");
            for (int to : g.neighbors(v)) {
                indeg.put(to, indeg.get(to)-1);
                metrics.count("kahn_relax");
                if (indeg.get(to)==0) q.add(to);
            }
        }
        return order;
    }
}
