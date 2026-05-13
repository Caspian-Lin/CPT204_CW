# Test Steps — Urban Infrastructure Inspection System

## Prerequisites

- JDK 8 or later installed
- Command line / terminal access
- Working directory: project root `CPT204/`

---

## Step 1: Compile the Project

```bash
javac -d out src/inspection/model/*.java src/inspection/util/*.java src/inspection/algorithm/*.java src/inspection/data/*.java src/inspection/Main.java
```

**Expected:** No compilation errors. An `out/` directory is created with compiled `.class` files.

---

## Step 2: Run the Program

```bash
java -cp out inspection.Main
```

**Expected:** The program outputs results for Task A (Sorting) and Task B (Graph).

---

## Step 3: Verify Task A — Sorting Results

### 3.1 Check Data Loading

Three datasets should load successfully:
```
Loaded Dataset A: 1000 locations
Loaded Dataset B: 1000 locations
Loaded Dataset C: 1000 locations
```

### 3.2 Check Sorting Performance Table

A timing comparison table should be printed. Verify:
- **Dataset A** (sorted): Bubble Sort should be the fastest due to early-termination optimization on already-sorted data.
- **Dataset B** (random): Merge Sort or Quick Sort should be significantly faster than Bubble Sort.
- **Dataset C** (grouped): All algorithms should show intermediate performance.

### 3.3 Check Top 10 Locations

Verify the correct top 10 for each dataset:

**Dataset A (expected):**
| Rank | Location | Priority |
|------|----------|----------|
| 1 | L0001 | 10000 |
| 2 | L0002 | 9999 |
| 3 | L0003 | 9998 |
| ... | ... | ... |
| 10 | L0010 | 9991 |

**Dataset B (expected):**
| Rank | Location | Priority |
|------|----------|----------|
| 1 | L0101 | 10000 |
| 2 | L0102 | 9999 |
| ... | ... | ... |
| 10 | L0110 | 9991 |

**Dataset C (expected):**
| Rank | Location | Priority |
|------|----------|----------|
| 1 | L0201 | 5000 |
| 2 | L0202 | 5000 |
| ... | ... | ... |
| 10 | L0210 | 5000 |

Note: Dataset C has many ties at priority 5000, so they should be sorted by location_id ascending.

### 3.4 Check Total Targets

```
Total selected inspection targets: 30
```

---

## Step 4: Verify Task B — Graph Results

### 4.1 Check Graph Loading

```
Graph loaded: 1000 nodes
```

### 4.2 Verify Key Nodes

```
A[1]=L0001, A[10]=L0010
B[1]=L0101, B[5]=L0105
C[1]=L0201, C[5]=L0205
```

### 4.3 Case 1: Self to Self

- Start: L0001, End: L0001
- Path: L0001 (single node)
- Total Cost: **0**
- This is a special case — the shortest path from a node to itself has zero cost.

### 4.4 Case 2: Direct Shortest Path (L0001 → L0010)

- A valid path should be displayed from L0001 to L0010
- Total Cost should be a positive integer
- Verify the path is contiguous (each consecutive pair of nodes is connected)

### 4.5 Case 3: Constrained Path (L0001 → L0105 → L0101)

- Path must pass through L0105 before reaching L0101
- Verify L0105 appears in the path before L0101
- Total Cost should be greater than Case 2 (constrained path may be longer than direct)

### 4.6 Case 4: Multi-Waypoint Path (L0001 → L0105 → L0205 → L0201)

- Path must pass through L0105, then L0205, before reaching L0201
- Verify the order: L0105 appears before L0205, which appears before L0201
- Total Cost should be the sum of three Dijkstra segments:
  - L0001 → L0105 cost + L0105 → L0205 cost + L0205 → L0201 cost

---

## Step 5: Edge Case Tests

### 5.1 Re-run Consistency

Run the program multiple times. The sorting results (Top 10) and graph paths should be **identical** across runs. Timing values may vary slightly.

### 5.2 Data Integrity

Verify that:
- All three sorting algorithms produce the **same** top 10 results for each dataset (only the runtime differs)
- No duplicate locations appear in the top 10 lists

---

## Verification Checklist

- [ ] Program compiles without errors
- [ ] All three datasets load successfully (1000 locations each)
- [ ] Sorting performance table is printed with reasonable timing values
- [ ] Top 10 locations are correct for all three datasets
- [ ] Total selected targets = 30
- [ ] Graph loads with 1000 nodes
- [ ] Case 1: self-to-self, cost = 0
- [ ] Case 2: valid shortest path displayed
- [ ] Case 3: path passes through waypoint in correct order
- [ ] Case 4: path passes through waypoints in correct order
- [ ] No runtime exceptions or errors
- [ ] Only CPT204-approved Java standard library classes are used
