package inspection;

import inspection.algorithm.BubbleSort;
import inspection.algorithm.Dijkstra;
import inspection.algorithm.MergeSort;
import inspection.algorithm.QuickSort;
import inspection.algorithm.Sorter;
import inspection.data.DatasetReader;
import inspection.data.GraphBuilder;
import inspection.model.Edge;
import inspection.model.Location;
import inspection.util.Timer;

import java.util.ArrayList;
import java.util.Map;

public class Main {

    private static final int TOP_N = 10;
    private static final int SORT_RUNS = 3;

    public static void main(String[] args) {
        String dataDir = "Group Project Datasets/";

        System.out.println("============================================");
        System.out.println("  Urban Infrastructure Inspection System");
        System.out.println("  CPT204 AY2526 Group Project");
        System.out.println("============================================");

        // ===== TASK A: Sorting Algorithm Evaluation =====
        System.out.println("\n===== TASK A: Sorting Algorithm Evaluation =====\n");

        String[] datasetFiles = {
                dataDir + "candidates_A.csv",
                dataDir + "candidates_B.csv",
                dataDir + "candidates_C.csv"
        };
        String[] datasetNames = {"Dataset A", "Dataset B", "Dataset C"};

        Sorter[] sorters = {
                new BubbleSort(),
                new QuickSort(),
                new MergeSort()
        };

        // Read original (unsorted) data — kept pristine for copying before each sort
        Location[][] pristineData = new Location[3][];
        for (int i = 0; i < 3; i++) {
            pristineData[i] = DatasetReader.readDataset(datasetFiles[i]);
            System.out.println("Loaded " + datasetNames[i] + ": " + pristineData[i].length + " locations");
        }

        // Store top 10 from each dataset
        Location[][] topLocations = new Location[3][];

        // Timing table
        System.out.println("\n--- Sorting Performance (average of " + SORT_RUNS + " runs) ---");
        System.out.printf("%-15s %-20s %-20s %-20s%n", "Dataset", "Bubble Sort (ns)", "Quick Sort (ns)", "Merge Sort (ns)");
        System.out.println("---------------------------------------------------------------------");

        long[][] timingResults = new long[3][3];

        for (int d = 0; d < 3; d++) {
            System.out.printf("%-15s", datasetNames[d]);

            for (int s = 0; s < 3; s++) {
                final int datasetIdx = d;
                final Sorter sorter = sorters[s];

                long avgNanos = Timer.measureAverage(
                        new Timer.TimedTask() {
                            @Override
                            public void run() {
                                Location[] workingCopy = DatasetReader.copyArray(pristineData[datasetIdx]);
                                sorter.sort(workingCopy);
                            }
                        },
                        null,
                        SORT_RUNS
                );

                timingResults[d][s] = avgNanos;
                System.out.printf(" %-20d ns", avgNanos);
            }
            System.out.println();
        }

        // Re-sort with MergeSort (reliable) to get final top 10 for each dataset
        System.out.println("\n--- Top " + TOP_N + " Selected Locations ---");
        for (int d = 0; d < 3; d++) {
            Location[] data = DatasetReader.readDataset(datasetFiles[d]);
            Sorter mergeSort = new MergeSort();
            mergeSort.sort(data);
            topLocations[d] = new Location[TOP_N];
            System.out.println(datasetNames[d] + ":");
            for (int i = 0; i < TOP_N; i++) {
                topLocations[d][i] = data[i];
                System.out.println("  #" + (i + 1) + ": " + data[i].getLocationId()
                        + " (priority: " + data[i].getPriorityScore() + ")");
            }
        }

        // Collect all 30 selected targets
        ArrayList<Location> allTargets = new ArrayList<Location>();
        for (int d = 0; d < 3; d++) {
            for (int i = 0; i < TOP_N; i++) {
                allTargets.add(topLocations[d][i]);
            }
        }
        System.out.println("\nTotal selected inspection targets: " + allTargets.size());

        // ===== TASK B: Graph Algorithm Evaluation =====
        System.out.println("\n\n===== TASK B: Graph Algorithm Evaluation =====\n");

        String graphFile = dataDir + "paths.csv";
        Map<String, ArrayList<Edge>> graph = GraphBuilder.buildGraph(graphFile);
        System.out.println("Graph loaded: " + graph.size() + " nodes");

        // Extract key nodes
        String a1 = topLocations[0][0].getLocationId();   // 1st from Dataset A
        String a10 = topLocations[0][9].getLocationId();   // 10th from Dataset A
        String b1 = topLocations[1][0].getLocationId();    // 1st from Dataset B
        String b5 = topLocations[1][4].getLocationId();    // 5th from Dataset B
        String c1 = topLocations[2][0].getLocationId();    // 1st from Dataset C
        String c5 = topLocations[2][4].getLocationId();    // 5th from Dataset C

        System.out.println("\nKey nodes used in queries:");
        System.out.println("  A[1]=" + a1 + ", A[10]=" + a10);
        System.out.println("  B[1]=" + b1 + ", B[5]=" + b5);
        System.out.println("  C[1]=" + c1 + ", C[5]=" + c5);

        // Case 1: A1 to itself
        System.out.println("\n--- Case 1: " + a1 + " to " + a1 + " (self) ---");
        Dijkstra.PathResult case1 = Dijkstra.shortestPath(graph, a1, a1);
        printCaseResult(a1, a1, null, case1);

        // Case 2: A1 to A10
        System.out.println("\n--- Case 2: " + a1 + " to " + a10 + " ---");
        Dijkstra.PathResult case2 = Dijkstra.shortestPath(graph, a1, a10);
        printCaseResult(a1, a10, null, case2);

        // Case 3: A1 -> B5 -> B1
        System.out.println("\n--- Case 3: " + a1 + " -> " + b5 + " -> " + b1 + " ---");
        Dijkstra.PathResult case3a = Dijkstra.shortestPath(graph, a1, b5);
        Dijkstra.PathResult case3b = Dijkstra.shortestPath(graph, b5, b1);
        printConstrainedCaseResult(a1, b1, new String[]{b5}, case3a, case3b);

        // Case 4: A1 -> B5 -> C5 -> C1
        System.out.println("\n--- Case 4: " + a1 + " -> " + b5 + " -> " + c5 + " -> " + c1 + " ---");
        Dijkstra.PathResult case4a = Dijkstra.shortestPath(graph, a1, b5);
        Dijkstra.PathResult case4b = Dijkstra.shortestPath(graph, b5, c5);
        Dijkstra.PathResult case4c = Dijkstra.shortestPath(graph, c5, c1);
        printConstrainedCaseResult(a1, c1, new String[]{b5, c5}, case4a, case4b, case4c);

        System.out.println("\n============================================");
        System.out.println("  Program execution completed.");
        System.out.println("============================================");
    }

    /**
     * Print result for a simple shortest path case.
     */
    private static void printCaseResult(String start, String end, String[] waypoints, Dijkstra.PathResult result) {
        System.out.println("  Start: " + start);
        System.out.println("  End: " + end);
        if (waypoints != null && waypoints.length > 0) {
            System.out.print("  Waypoints: ");
            for (int i = 0; i < waypoints.length; i++) {
                System.out.print(waypoints[i] + (i < waypoints.length - 1 ? " -> " : ""));
            }
            System.out.println();
        }
        if (result.isFound()) {
            System.out.println("  Shortest Path: " + formatPath(result.getPath()));
            System.out.println("  Total Cost: " + result.getTotalCost());
        } else {
            System.out.println("  No path found!");
        }
    }

    /**
     * Print result for a constrained path case with intermediate waypoints.
     */
    private static void printConstrainedCaseResult(String start, String end, String[] waypoints,
                                                    Dijkstra.PathResult... segments) {
        System.out.println("  Start: " + start);
        System.out.println("  End: " + end);
        System.out.print("  Waypoints: ");
        for (int i = 0; i < waypoints.length; i++) {
            System.out.print(waypoints[i] + (i < waypoints.length - 1 ? " -> " : ""));
        }
        System.out.println();

        boolean allFound = true;
        int totalCost = 0;
        ArrayList<String> fullPath = new ArrayList<String>();

        for (int i = 0; i < segments.length; i++) {
            if (!segments[i].isFound()) {
                allFound = false;
                break;
            }
            totalCost += segments[i].getTotalCost();
            // Add nodes from segment (skip first if it's already in path to avoid duplicates)
            int startIdx = (i == 0) ? 0 : 1;
            for (int j = startIdx; j < segments[i].getPath().size(); j++) {
                fullPath.add(segments[i].getPath().get(j));
            }
        }

        if (allFound) {
            System.out.println("  Shortest Path: " + formatPath(fullPath));
            System.out.println("  Total Cost: " + totalCost);
        } else {
            System.out.println("  No complete path found!");
        }
    }

    /**
     * Format a path list as "A -> B -> C".
     */
    private static String formatPath(ArrayList<String> path) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i));
            if (i < path.size() - 1) {
                sb.append(" -> ");
            }
        }
        return sb.toString();
    }
}
