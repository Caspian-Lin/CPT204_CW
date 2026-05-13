package inspection.algorithm;

import inspection.model.Edge;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Dijkstra's shortest path algorithm for weighted graphs.
 * Uses a min-heap (PriorityQueue) for efficient node selection.
 * Time complexity: O((V + E) log V).
 * Space complexity: O(V + E).
 */
public class Dijkstra {

    /**
     * Result container for a shortest path query.
     */
    public static class PathResult {
        private ArrayList<String> path;
        private int totalCost;
        private boolean found;

        public PathResult(ArrayList<String> path, int totalCost, boolean found) {
            this.path = path;
            this.totalCost = totalCost;
            this.found = found;
        }

        public ArrayList<String> getPath() {
            return path;
        }

        public int getTotalCost() {
            return totalCost;
        }

        public boolean isFound() {
            return found;
        }
    }

    /**
     * Find the shortest path between two nodes in the graph.
     *
     * @param graph adjacency list representation
     * @param start starting node ID
     * @param end   destination node ID
     * @return PathResult containing the path, cost, and whether a path was found
     */
    public static PathResult shortestPath(Map<String, ArrayList<Edge>> graph, String start, String end) {
        if (start.equals(end)) {
            ArrayList<String> path = new ArrayList<String>();
            path.add(start);
            return new PathResult(path, 0, true);
        }

        if (!graph.containsKey(start) || !graph.containsKey(end)) {
            return new PathResult(new ArrayList<String>(), -1, false);
        }

        Map<String, Integer> dist = new HashMap<String, Integer>();
        Map<String, String> prev = new HashMap<String, String>();
        for (String node : graph.keySet()) {
            dist.put(node, Integer.MAX_VALUE);
        }
        dist.put(start, 0);

        // Priority queue: (distance, node)
        PriorityQueue<int[]> pq = new PriorityQueue<int[]>(new Comparator<int[]>() {
            @Override
            public int compare(int[] a, int[] b) {
                return a[0] - b[0];
            }
        });

        // Map node names to indices for priority queue
        ArrayList<String> nodeIndex = new ArrayList<String>(graph.keySet());
        Map<String, Integer> nodeToIndex = new HashMap<String, Integer>();
        for (int i = 0; i < nodeIndex.size(); i++) {
            nodeToIndex.put(nodeIndex.get(i), i);
        }

        pq.add(new int[]{0, nodeToIndex.get(start)});

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int currentDist = current[0];
            String currentNode = nodeIndex.get(current[1]);

            if (currentDist > dist.get(currentNode)) {
                continue;
            }

            if (currentNode.equals(end)) {
                break;
            }

            if (!graph.containsKey(currentNode)) {
                continue;
            }

            for (Edge edge : graph.get(currentNode)) {
                String neighbor = edge.getNeighbor(currentNode);
                int newDist = currentDist + edge.getWeight();

                if (newDist < dist.get(neighbor)) {
                    dist.put(neighbor, newDist);
                    prev.put(neighbor, currentNode);
                    pq.add(new int[]{newDist, nodeToIndex.get(neighbor)});
                }
            }
        }

        if (!prev.containsKey(end) && !start.equals(end)) {
            return new PathResult(new ArrayList<String>(), -1, false);
        }

        // Reconstruct path
        ArrayList<String> path = new ArrayList<String>();
        String current = end;
        while (current != null) {
            path.add(current);
            current = prev.get(current);
        }
        // Reverse the path
        ArrayList<String> reversedPath = new ArrayList<String>();
        for (int i = path.size() - 1; i >= 0; i--) {
            reversedPath.add(path.get(i));
        }

        return new PathResult(reversedPath, dist.get(end), true);
    }
}
