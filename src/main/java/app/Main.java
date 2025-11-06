package app;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import graph.model.*;
import graph.scc.TarjanSCC;
import graph.topo.KahnTopo;
import graph.dagsp.DAGShortestPaths;
import utils.Metrics;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        solveAll();
    }
    private static void solveAll() throws IOException {

        File dir = new File("data");
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("data directory not found");
            return;
        }
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            System.out.println("No .json files found in /data/");
            return;
        }
        ObjectMapper mapper = new ObjectMapper();
        ArrayNode allResults = mapper.createArrayNode();
        for (File f : files) {
            System.out.println("Solving: " + f.getName());
            ObjectNode result = solveOne(f, mapper);
            allResults.add(result);
        }
        ObjectNode root = mapper.createObjectNode();
        root.set("results", allResults);
        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File("output.json"), root);

        System.out.println("\nAll results written to output.json");
    }
    private static ObjectNode solveOne(File file, ObjectMapper mapper) throws IOException {

        JsonNode data = mapper.readTree(file);

        Graph g = new Graph();
        for (JsonNode n : data.get("nodes"))
            g.addNode(n.get("id").asText());
        for (JsonNode e : data.get("edges"))
            g.addEdge(
                    e.get("from").asText(),
                    e.get("to").asText(),
                    e.has("weight") ? e.get("weight").asDouble() : 1.0
            );

        Metrics m = new Metrics();
        m.startTimer();
        TarjanSCC tarjan = new TarjanSCC(g, m);
        List<List<String>> sccs = tarjan.run();
        long sccTime = m.stopTimer();

        ObjectNode out = mapper.createObjectNode();
        out.put("file", file.getName());

        ArrayNode sccArr = mapper.createArrayNode();
        for (List<String> c : sccs) {
            ArrayNode comp = mapper.createArrayNode();
            for (String v : c) comp.add(v);
            sccArr.add(comp);
        }
        out.set("SCCs", sccArr);
        out.put("SCC_count", sccs.size());

        Map<String,Integer> compMap = new HashMap<>();
        for (int i = 0; i < sccs.size(); i++)
            for (String v : sccs.get(i))
                compMap.put(v, i);

        CondensationGraph cg = new CondensationGraph(compMap, sccs.size());
        for (String u : g.getNodes())
            for (Graph.Edge e : g.getNeighbors(u))
                cg.addEdge(compMap.get(u), compMap.get(e.to));

        KahnTopo topo = new KahnTopo(cg, new Metrics());
        List<Integer> compOrder = topo.topoOrder();

        ArrayNode topoArr = mapper.createArrayNode();
        for (int c : compOrder) topoArr.add(c);
        out.set("topological_component_order", topoArr);

        List<String> expanded = new ArrayList<>();
        for (int comp : compOrder) expanded.addAll(sccs.get(comp));

        ArrayNode expandedArr = mapper.createArrayNode();
        for (String v : expanded) expandedArr.add(v);
        out.set("task_order", expandedArr);

        DAGShortestPaths dag = new DAGShortestPaths(g, new Metrics());
        DAGShortestPaths.PathResult p = dag.longestPath();

        double length = p.length;
        List<String> path = p.path;

        if (Double.isInfinite(length) || path == null || path.isEmpty()) {

            String fallback = null;
            if (!sccs.isEmpty()) {
                int firstComp = compOrder.get(0);
                if (!sccs.get(firstComp).isEmpty()) {
                    fallback = sccs.get(firstComp).get(0);
                }
            }

            length = 0;
            path = new ArrayList<>();
            if (fallback != null) path.add(fallback);
        }

        out.put("critical_path_length", length);

        ArrayNode pArr = mapper.createArrayNode();
        for (String v : path) pArr.add(v);
        out.set("critical_path", pArr);


        out.put("SCC_time_ns", sccTime);

        return out;
    }
}
