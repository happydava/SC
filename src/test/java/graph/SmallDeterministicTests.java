package graph;

import graph.model.Graph;
import graph.scc.TarjanSCC;
import utils.Metrics;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SmallDeterministicTests {
    @Test
    public void testSimpleSCC() {
        Graph g = new Graph();
        g.addEdge("A","B",1);
        g.addEdge("B","C",1);
        g.addEdge("C","A",1);
        g.addEdge("C","D",1);
        Metrics m = new Metrics();
        TarjanSCC t = new TarjanSCC(g,m);
        List<List<String>> sccs = t.run();
        boolean foundCycleComp=false;
        for (List<String> comp : sccs) if (comp.contains("A") && comp.contains("B") && comp.contains("C")) foundCycleComp=true;
        assertTrue(foundCycleComp);
    }
}
