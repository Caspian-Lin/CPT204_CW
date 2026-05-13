# Urban Infrastructure Inspection System

**CPT204 AY2526 Group Project**

## Project Overview

An object-oriented Java application that processes candidate inspection locations from three datasets, evaluates sorting algorithm performance, and computes shortest inspection routes using graph algorithms.

## Project Structure

```
CPT204/
├── Group Project Datasets/              # Input data files
│   ├── candidates_A.csv                 # Dataset A (1000 locations, descending order)
│   ├── candidates_B.csv                 # Dataset B (1000 locations, random order)
│   ├── candidates_C.csv                 # Dataset C (1000 locations, grouped order)
│   └── paths.csv                        # Graph edges (2600 weighted edges)
├── src/
│   └── inspection/
│       ├── Main.java                    # Program entry point
│       ├── model/
│       │   ├── Location.java            # Location data model (Comparable)
│       │   └── Edge.java                # Graph edge model
│       ├── data/
│       │   ├── DatasetReader.java       # CSV file reader (Scanner)
│       │   └── GraphBuilder.java        # Graph adjacency list builder
│       ├── algorithm/
│       │   ├── Sorter.java              # Sorting algorithm interface
│       │   ├── BubbleSort.java          # Bubble Sort implementation
│       │   ├── QuickSort.java           # Quick Sort implementation
│       │   ├── MergeSort.java           # Merge Sort implementation
│       │   └── Dijkstra.java            # Dijkstra shortest path algorithm
│       └── util/
│           └── Timer.java               # Execution time measurement utility
├── README.md                            # This file
└── TEST_STEPS.md                        # Testing instructions
```

## How to Compile and Run

### Compile

```bash
javac -d out src/inspection/model/*.java src/inspection/util/*.java src/inspection/algorithm/*.java src/inspection/data/*.java src/inspection/Main.java
```

### Run

```bash
java -cp out inspection.Main
```

Make sure to run the command from the project root directory (`CPT204/`).

## Tasks

- **Task A (Sorting):** Evaluates Bubble Sort, Quick Sort, and Merge Sort on three candidate datasets with different ordering properties. Selects top 10 highest-priority locations from each dataset.

- **Task B (Graph):** Uses Dijkstra's algorithm on a weighted graph to compute shortest paths for four inspection route cases, including constrained paths with intermediate waypoints.

- **Task C (Design):** Object-oriented design with encapsulation (private fields, getters/setters), polymorphism (Sorter interface with multiple implementations), abstraction (interface-based algorithm design).

## Dependencies

Only Java standard library classes covered in CPT204 are used:

- `java.util`: Scanner, ArrayList, HashMap, PriorityQueue, Random, Comparator, Map, List, Set, Collections
- `java.lang`: String, Integer, System, Comparable, StringBuilder, Math

No third-party libraries are used.

## Data Characteristics

| Dataset | Order Property | Description |
|---------|---------------|-------------|
| Dataset A | Descending | Fully sorted by priority_score (10000 to 9001) |
| Dataset B | Random | No discernible ordering pattern |
| Dataset C | Grouped | Segmented by score ranges (e.g., 5000s, 4990s), unordered within groups |

## Sorting Rules

1. Primary: `priority_score` in **descending** order
2. Secondary (tiebreaker): `location_id` in **ascending** order
