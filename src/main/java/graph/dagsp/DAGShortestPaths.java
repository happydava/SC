package graph.dagsp;

import graph.model.Graph;
import utils.Metrics;

import java.util.*;

public class DAGShortestPaths {
    private final Graph g;
    private final Metrics metrics;

    public DAGShortestPaths(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
    }

    public List<String> topoOrder() {
        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>();
        for (String v : g.getNodes()) if (!visited.contains(v)) dfs(v, visited, order);
        List<String> res = new ArrayList<>(order);
        Collections.reverse(res);
        return res;
    }

    private void dfs(String v, Set<String> visited, Deque<String> order) {
        visited.add(v);
        for (Graph.Edge e : g.getNeighbors(v)) {
            metrics.count("dagsp_edges");
            if (!visited.contains(e.to)) dfs(e.to, visited, order);
        }
        order.push(v);
    }

    public Map<String, Double> shortestFrom(String src) {
        List<String> topo = topoOrder();
        Map<String, Double> dist = new HashMap<>();
        for (String v : g.getNodes()) dist.put(v, Double.POSITIVE_INFINITY);
        dist.put(src, 0.0);
        for (String u : topo) {
            if (dist.get(u).isInfinite()) continue;
            for (Graph.Edge e : g.getNeighbors(u)) {
                metrics.count("dagsp_relax");
                double nd = dist.get(u) + e.weight;
                if (nd < dist.get(e.to)) dist.put(e.to, nd);
            }
        }
        return dist;
    }

    public PathResult longestPath() {
        List<String> topo = topoOrder();
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        for (String v : g.getNodes()) dist.put(v, Double.NEGATIVE_INFINITY);
        for (String v : g.getNodes()) {
            boolean hasIncoming = false;
            for (String u : g.getNodes()) {
                for (Graph.Edge e : g.getNeighbors(u)) if (e.to.equals(v)) hasIncoming = true;
            }
            if (!hasIncoming) dist.put(v, 0.0);
        }
        for (String u : topo) {
            if (dist.get(u).isInfinite()) continue;
            for (Graph.Edge e : g.getNeighbors(u)) {
                metrics.count("dagsp_relax_long");
                double nd = dist.get(u) + e.weight;
                if (nd > dist.get(e.to)) {
                    dist.put(e.to, nd);
                    parent.put(e.to, u);
                }
            }
        }
        String best=null;
        double bestVal = Double.NEGATIVE_INFINITY;
        for (String v : dist.keySet()) {
            double val = dist.get(v);
            if (!Double.isInfinite(val) && val>bestVal) { bestVal=val; best=v; }
        }
        List<String> path = new ArrayList<>();
        if (best!=null) {
            String cur = best;
            while (cur!=null) {
                path.add(cur);
                cur = parent.get(cur);
            }
            Collections.reverse(path);
        }
        return new PathResult(bestVal, path);
    }
    public static class PathResult {
        public final double length;
        public final List<String> path;
        public PathResult(double length, List<String> path) { this.length = length; this.path = path; }
    }
}
