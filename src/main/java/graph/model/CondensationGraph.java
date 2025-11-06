package graph.model;

import java.util.*;

public class CondensationGraph {
    private final Map<Integer, Set<Integer>> adj = new HashMap<>();
    private final Map<String,Integer> nodeToComponent;
    private final int componentCount;

    public CondensationGraph(Map<String,Integer> nodeToComponent, int componentCount) {
        this.nodeToComponent = nodeToComponent;
        this.componentCount = componentCount;
        for (int i=0;i<componentCount;i++) adj.put(i, new HashSet<>());
    }
    public void addEdge(int fromComp, int toComp) {
        if (fromComp == toComp) return;
        adj.get(fromComp).add(toComp);
    }
    public Set<Integer> neighbors(int comp) {
        return Collections.unmodifiableSet(adj.getOrDefault(comp, Collections.emptySet()));
    }
    public Set<Integer> getComponents() { return adj.keySet(); }
    public Map<Integer, Set<Integer>> getAdj() { return Collections.unmodifiableMap(adj); }
}
