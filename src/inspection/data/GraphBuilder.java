package inspection.data;

import inspection.model.Edge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class GraphBuilder {

    /**
     * Build an undirected weighted graph from paths.csv.
     * Returns an adjacency list: node -> list of edges.
     */
    public static Map<String, ArrayList<Edge>> buildGraph(String filePath) {
        Map<String, ArrayList<Edge>> graph = new HashMap<String, ArrayList<Edge>>();
        try {
            Scanner scanner = new Scanner(new java.io.File(filePath));
            if (scanner.hasNextLine()) {
                scanner.nextLine(); // skip header
            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                String from = parts[0].trim();
                String to = parts[1].trim();
                int weight = Integer.parseInt(parts[2].trim());

                Edge edge = new Edge(from, to, weight);

                if (!graph.containsKey(from)) {
                    graph.put(from, new ArrayList<Edge>());
                }
                graph.get(from).add(edge);

                if (!graph.containsKey(to)) {
                    graph.put(to, new ArrayList<Edge>());
                }
                graph.get(to).add(edge);
            }
            scanner.close();
        } catch (Exception e) {
            System.out.println("Error reading file: " + filePath);
            e.printStackTrace();
        }
        return graph;
    }

    /**
     * Get all node IDs in the graph.
     */
    public static Set<String> getNodes(Map<String, ArrayList<Edge>> graph) {
        return graph.keySet();
    }
}
