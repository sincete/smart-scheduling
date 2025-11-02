package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.util.Random;

public class DataGenerator {
    public static void main(String[] args) throws Exception {
        ObjectMapper om = new ObjectMapper();
        Random rnd = new Random(123);
        int[][] ranges = { {6,10}, {10,20}, {20,50} };
        String base = "data/generated/";
        new File(base).mkdirs();
        for (int cat=0; cat<3; cat++){
            for (int v=0; v<3; v++){
                int min = ranges[cat][0];
                int max = ranges[cat][1];
                int n = min + rnd.nextInt(Math.max(1, max - min + 1));
                ObjectNode root = om.createObjectNode();
                root.put("directed", true);
                root.put("n", n);
                ArrayNode edges = om.createArrayNode();
                double density = 0.15 + 0.1*cat + 0.05*v;
                for (int i=0;i<n;i++){
                    for (int j=0;j<n;j++){
                        if (i==j) continue;
                        if (rnd.nextDouble() < density) {
                            ObjectNode e = om.createObjectNode();
                            e.put("u", i);
                            e.put("v", j);
                            e.put("w", 1 + rnd.nextInt(10));
                            edges.add(e);
                        }
                    }
                }
                if (rnd.nextDouble() < 0.5 && n>=3) {
                    edges.add(om.createObjectNode().put("u",0).put("v",1).put("w",1));
                    edges.add(om.createObjectNode().put("u",1).put("v",2).put("w",1));
                    edges.add(om.createObjectNode().put("u",2).put("v",0).put("w",1));
                }
                root.set("edges", edges);
                root.put("source", 0);
                root.put("weight_model", "edge");
                String fname = base + "dataset_" + cat + "_" + v + ".json";
                om.writerWithDefaultPrettyPrinter().writeValue(new File(fname), root);
                System.out.println("Wrote " + fname + " n=" + n + " edges=" + edges.size());
            }
        }
    }
}
