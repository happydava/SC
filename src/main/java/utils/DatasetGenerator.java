package utils;

import graph.model.Graph;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;
public class DatasetGenerator {
    private final Random rnd = new Random(42);
    private final ObjectMapper M = new ObjectMapper();

    public void generateAll() throws IOException {
        new File("data").mkdirs();
        generateGroup("small", 3, 6, 10);
        generateGroup("medium",3,10,20);
        generateGroup("large",3,20,50);
    }

    private void generateGroup(String prefix, int count, int minN, int maxN) throws IOException {
        for (int i=0;i<count;i++) {
            int n = rnd.nextInt(maxN-minN+1)+minN;
            double density = (i==0?0.15:(i==1?0.35:0.6));
            boolean includeCycles = (rnd.nextDouble()<0.7);
            ObjectNode root = M.createObjectNode();
            ArrayNode nodes = M.createArrayNode();
            List<String> ids = new ArrayList<>();
            for (int v=0;v<n;v++) {
                String id = "N" + v;
                ids.add(id);
                ObjectNode nd = M.createObjectNode();
                nd.put("id", id);
                nodes.add(nd);
            }
            ArrayNode edges = M.createArrayNode();
            for (String a : ids) {
                for (String b : ids) {
                    if (a.equals(b)) continue;
                    if (rnd.nextDouble() < density) {
                        double weight = 1 + rnd.nextInt(10);
                        ObjectNode e = M.createObjectNode();
                        e.put("from", a);
                        e.put("to", b);
                        e.put("weight", weight);
                        edges.add(e);
                    }
                }
            }
            if (!includeCycles) {
                ArrayNode filtered = M.createArrayNode();
                for (int xi=0; xi<edges.size(); xi++) {
                    ObjectNode e = (ObjectNode) edges.get(xi);
                    String from = e.get("from").asText();
                    String to = e.get("to").asText();
                    if (from.compareTo(to) < 0) filtered.add(e);
                }
                edges = filtered;
            } else {
                if (n>=3 && rnd.nextDouble()<0.8) {
                    String a = ids.get(rnd.nextInt(n));
                    String b = ids.get(rnd.nextInt(n));
                    String c = ids.get(rnd.nextInt(n));
                    if (!a.equals(b) && !b.equals(c) && !a.equals(c)) {
                        ObjectNode e1 = M.createObjectNode(); e1.put("from", a); e1.put("to", b); e1.put("weight", 1);
                        ObjectNode e2 = M.createObjectNode(); e2.put("from", b); e2.put("to", c); e2.put("weight", 1);
                        ObjectNode e3 = M.createObjectNode(); e3.put("from", c); e3.put("to", a); e3.put("weight", 1);
                        edges.add(e1); edges.add(e2); edges.add(e3);
                    }
                }
            }
            root.set("nodes", nodes);
            root.set("edges", edges);
            String filename = String.format("data/%s_%d.json", prefix, i+1);
            try (FileWriter fw = new FileWriter(filename)) {
                fw.write(M.writerWithDefaultPrettyPrinter().writeValueAsString(root));
            }
        }
    }
}
