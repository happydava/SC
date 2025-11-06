package graph.model;

import java.util.*;

public class Graph {
    private final Map<String, List<Edge>> adj = new HashMap<>();
    private final Set<String> nodes = new HashSet<>();

    public static class Edge {
        public final String to;
        public final double weight;
        public Edge(String to, double weight) { this.to = to; this.weight = weight; }
    }

    public void addNode(String id) {
        nodes.add(id);
        adj.putIfAbsent(id, new ArrayList<>());
    }

    public void addEdge(String from, String to, double weight) {
        addNode(from);
        addNode(to);
        adj.get(from).add(new Edge(to, weight));
    }

    public Set<String> getNodes() { return Collections.unmodifiableSet(nodes); }
    public List<Edge> getNeighbors(String node) { return adj.getOrDefault(node, Collections.emptyList()); }
    public Map<String, List<Edge>> getAdjacency() { return Collections.unmodifiableMap(adj); }
}
