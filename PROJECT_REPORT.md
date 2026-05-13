# Urban Infrastructure Inspection System — 项目技术报告

> CPT204 AY2526 Group Project
>
> 本文档详细描述项目的整体架构、模块关系、各模块如何针对性地完成每个任务，以及实现中的设计洞察。

---

## 目录

1. [系统架构总览](#1-系统架构总览)
2. [模块依赖关系图](#2-模块依赖关系图)
3. [Task A — 模块映射与实现细节](#3-task-a--模块映射与实现细节)
4. [Task B — 模块映射与实现细节](#4-task-b--模块映射与实现细节)
5. [Task C — 面向对象设计分析](#5-task-c--面向对象设计分析)
6. [数据流全链路追踪](#6-数据流全链路追踪)
7. [设计洞察与关键决策](#7-设计洞察与关键决策)
8. [复杂度汇总](#8-复杂度汇总)

---

## 1. 系统架构总览

本项目采用**分层架构（Layered Architecture）**，将系统划分为四个逻辑层：

```
┌─────────────────────────────────────────────────┐
│                  Main.java                       │  ← 控制层（Controller）
│          编排 Task A / Task B 的完整工作流        │
├─────────────────────────────────────────────────┤
│              algorithm 包                        │  ← 算法层（Algorithm）
│    Sorter接口 │ BubbleSort │ QuickSort │         │
│    MergeSort  │ Dijkstra                       │
├─────────────────────────────────────────────────┤
│               data 包                            │  ← 数据访问层（Data Access）
│    DatasetReader      │      GraphBuilder       │
├─────────────────────────────────────────────────┤
│              model 包 + util 包                   │  ← 模型层 + 工具层
│    Location │ Edge      │      Timer            │
└─────────────────────────────────────────────────┘
```

**各层职责：**

| 层 | 包 | 职责 |
|---|---|---|
| 控制层 | `inspection`（根包） | 工作流编排、输入输出、结果格式化 |
| 算法层 | `inspection.algorithm` | 排序策略的实现与切换、最短路径计算 |
| 数据访问层 | `inspection.data` | CSV 文件解析、图结构构建 |
| 模型层 | `inspection.model` | 核心数据实体定义（Location、Edge） |
| 工具层 | `inspection.util` | 计时等横切关注点 |

---

## 2. 模块依赖关系图

```
Main
 ├── algorithm.BubbleSort  ──→  Sorter (接口)
 ├── algorithm.QuickSort   ──→  Sorter (接口)
 ├── algorithm.MergeSort   ──→  Sorter (接口)
 ├── algorithm.Dijkstra
 │    └── model.Edge
 │    └── java.util.PriorityQueue
 │    └── java.util.HashMap
 ├── data.DatasetReader
 │    └── model.Location
 │    └── java.util.Scanner
 ├── data.GraphBuilder
 │    └── model.Edge
 │    └── java.util.Scanner / HashMap
 ├── model.Location         ← 被 algorithm + data 依赖
 ├── model.Edge             ← 被 algorithm + data 依赖
 └── util.Timer
```

**关键依赖方向：** 上层依赖下层，算法层依赖模型层，数据层依赖模型层。模型层（`Location`、`Edge`）是系统的核心，被算法层和数据层共同引用，但自身不依赖任何业务模块——这是**依赖倒置**的自然体现。

---

## 3. Task A — 模块映射与实现细节

**任务目标：** 在三个候选数据集上评估冒泡排序、快速排序、归并排序的性能，并选出各数据集优先级最高的前10个位置。

### 3.1 参与模块及其角色

| 模块 | 文件 | 在 Task A 中的角色 |
|---|---|---|
| `Location` | `model/Location.java` | 定义排序对象和排序规则（`Comparable`） |
| `DatasetReader` | `data/DatasetReader.java` | 读取 CSV、创建数据副本 |
| `Sorter` | `algorithm/Sorter.java` | 排序算法的统一抽象接口 |
| `BubbleSort` | `algorithm/BubbleSort.java` | 冒泡排序策略实现 |
| `QuickSort` | `algorithm/QuickSort.java` | 快速排序策略实现 |
| `MergeSort` | `algorithm/MergeSort.java` | 归并排序策略实现 |
| `Timer` | `util/Timer.java` | 精确测量排序运行时间 |
| `Main` | `Main.java` | 编排排序流程、收集输出 |

### 3.2 排序规则实现 — `Location.compareTo()`

排序规则完全封装在 `Location` 类内部（`model/Location.java:24-29`）：

```java
public int compareTo(Location other) {
    if (this.priorityScore != other.priorityScore) {
        return other.priorityScore - this.priorityScore;  // 降序
    }
    return this.locationId.compareTo(other.locationId);   // 升序
}
```

**设计要点：** 排序规则嵌入 `Comparable` 接口，所有排序算法共享同一比较逻辑，无需为每个算法重复编写比较代码。这是**封装**的直接体现——排序策略是变化的，但排序规则是不变的业务约束。

### 3.3 数据隔离机制 — `DatasetReader.copyArray()`

Task A 要求对同一数据集分别用三种算法排序，因此必须保证排序互不污染。实现方案（`data/DatasetReader.java:42-48`）：

```java
public static Location[] copyArray(Location[] original) {
    Location[] copy = new Location[original.length];
    for (int i = 0; i < original.length; i++) {
        copy[i] = new Location(original[i].getLocationId(), original[i].getPriorityScore());
    }
    return copy;
}
```

**设计要点：** `Main.java` 中维护一个 `pristineData[][]` 数组，存储从未排序过的原始数据。每次计时前通过 `copyArray()` 创建工作副本，排序仅在工作副本上进行。这保证了三种算法在完全相同的数据上公平比较。

### 3.4 多态排序 — `Sorter` 接口

`Sorter` 接口（`algorithm/Sorter.java`）定义了两个方法：

```java
void sort(Location[] data);   // 执行排序
String getName();              // 返回算法名称
```

三个实现类（`BubbleSort`、`QuickSort`、`MergeSort`）各自实现了不同的排序策略，但对外暴露完全一致的接口。在 `Main.java` 中，排序器被统一存放在 `Sorter[]` 数组中循环调用：

```java
Sorter[] sorters = { new BubbleSort(), new QuickSort(), new MergeSort() };
for (int s = 0; s < 3; s++) {
    sorter.sort(workingCopy);  // 多态调用
}
```

**设计要点：** 如果未来需要新增排序算法（如 Heap Sort），只需创建一个新类实现 `Sorter` 接口，无需修改 `Main.java` 中的循环逻辑——这体现了**开闭原则（Open-Closed Principle）**。

### 3.5 各排序算法实现细节

#### BubbleSort（`algorithm/BubbleSort.java`）

- **策略：** 相邻元素两两比较，每轮将最大元素"冒泡"到末尾
- **优化：** 加入 `swapped` 标志位，若某轮无交换则提前终止（`line 26-28`）
- **最佳情况：** 当输入已排序时，仅需一次遍历即终止，复杂度 O(n)
- **为何在 Dataset A 上最快：** Dataset A 已按降序排列，冒泡排序的 early termination 优化使其仅需 O(n) 时间

#### QuickSort（`algorithm/QuickSort.java`）

- **策略：** 随机选取 pivot，将数组分为两部分递归排序
- **关键实现：** `partition()` 方法使用 `Random.nextInt()` 随机选取 pivot（`line 30`），避免在已排序/近似排序数据上退化为 O(n²)
- **为何选择随机 pivot：** Dataset A 完全有序、Dataset C 近似有序，如果总是选最后一个元素作为 pivot，快速排序在这两个数据集上会严重退化。随机化 pivot 选择使预期时间稳定在 O(n log n)

#### MergeSort（`algorithm/MergeSort.java`）

- **策略：** 递归地将数组二分，合并时按序归并
- **辅助数组：** 使用一个预分配的 `aux[]` 数组（`line 17`），在 `merge()` 中交替读写 `data[]` 和 `aux[]`
- **稳定性：** 合并时使用 `<=` 比较（`line 41`），保证相等元素的相对顺序不变
- **为何表现最稳定：** 归并排序的时间复杂度始终为 O(n log n)，不受输入数据初始顺序影响

### 3.6 计时机制 — `Timer.measureAverage()`

`Timer` 工具类（`util/Timer.java`）提供 `measureAverage()` 静态方法，将任务运行多次取平均值：

```
measureAverage(task, dataSetup, runs)
  for i = 1 to runs:
      [可选] dataSetup.run()     // 重置数据
      timer.start()
      task.run()                  // 执行排序
      timer.stop()
      totalNanos += elapsed
  return totalNanos / runs
```

**设计要点：** 在 `Main.java` 的实际调用中，`dataSetup` 参数传入 `null`，数据重置逻辑直接内嵌在 `TimedTask.run()` 中——每次排序前先调用 `DatasetReader.copyArray(pristineData[d])` 创建新副本，确保每次排序都在未经修改的原始数据上进行。

---

## 4. Task B — 模块映射与实现细节

**任务目标：** 在加权无向图上，使用图算法计算四个最短路径查询案例的结果。

### 4.1 参与模块及其角色

| 模块 | 文件 | 在 Task B 中的角色 |
|---|---|---|
| `Edge` | `model/Edge.java` | 表示图的加权边，提供 `getNeighbor()` 方法 |
| `GraphBuilder` | `data/GraphBuilder.java` | 读取 paths.csv，构建邻接表 |
| `Dijkstra` | `algorithm/Dijkstra.java` | 最短路径算法实现 |
| `Dijkstra.PathResult` | `algorithm/Dijkstra.java` (内部类) | 封装查询结果（路径 + 代价 + 是否找到） |
| `Main` | `Main.java` | 定义查询案例、调用算法、格式化输出 |

### 4.2 图的构建 — `GraphBuilder.buildGraph()`

`GraphBuilder`（`data/GraphBuilder.java`）将 `paths.csv` 解析为一个**邻接表（Adjacency List）**，数据结构为 `HashMap<String, ArrayList<Edge>>`：

```
节点ID ──→ [边1, 边2, 边3, ...]
```

**无向图处理：** 由于 paths.csv 描述的是无向图，每条边被添加两次（`line 39` 和 `line 44`）——分别加入 `from` 节点和 `to` 节点的邻接列表。这使得遍历任意节点时，都能获取其所有相邻节点。

**数据结构选择理由：**
- `HashMap` 提供 O(1) 平均时间的节点查找，直接通过节点 ID 获取其邻接边列表
- `ArrayList` 存储邻接边，支持高效遍历和动态增长
- 相比邻接矩阵（O(V²) 空间），邻接表更适合稀疏图——本图有 1000 个节点但仅 2600 条边

### 4.3 `Edge.getNeighbor()` — 无向图的对称访问

`Edge` 类的 `getNeighbor()` 方法（`model/Edge.java:29-34`）是无向图遍历的关键：

```java
public String getNeighbor(String node) {
    if (node.equals(from)) return to;
    return from;
}
```

当 Dijkstra 算法从节点 A 遍历边时，调用 `edge.getNeighbor("A")` 即可获得对端节点 B。同一条边被 A 和 B 共享存储，但通过 `getNeighbor()` 方法实现了对称访问——无需为无向图存储两条独立的边对象。

### 4.4 Dijkstra 算法实现 — `Dijkstra.shortestPath()`

#### 算法流程（`algorithm/Dijkstra.java:54-136`）

```
1. 特殊情况处理：start == end → 直接返回 [start], cost = 0
2. 初始化：所有节点距离 = ∞，起点距离 = 0
3. 创建最小优先队列 PriorityQueue（按距离排序）
4. 主循环：
   a. 取出距离最小的节点
   b. 若已处理（过时条目），跳过
   c. 若到达终点，终止
   d. 遍历当前节点的所有邻接边，松弛操作更新邻居距离
5. 路径回溯：通过 prev Map 从终点回溯到起点
6. 反转路径，返回结果
```

#### 优先队列实现细节

由于 CPT204 允许使用的库不包括自定义优先队列节点类，实现中采用了一种间接映射方案：

```
PriorityQueue<int[]> pq   → 存储 [distance, nodeIndex]
ArrayList<String> nodes   → index → nodeId 的反向映射
HashMap<String, Integer> nodeToIndex → nodeId → index 的正向映射
```

`int[]` 数组的第一个元素为距离，`Comparator` 按此排序，实现了最小堆效果。第二个元素为节点索引，通过 `nodeIndex` 列表映射回节点 ID。

#### 过时条目处理（Lazy Deletion）

`Dijkstra.java:94-96` 中检查 `currentDist > dist.get(currentNode)`——如果队列中弹出的条目对应的距离大于当前已知最优距离，说明这是一个"过时条目"，直接跳过。这是因为同一个节点可能被多次加入队列（每次通过不同路径发现更短距离），但只有第一次弹出的（距离最小的）是有效的。

#### `PathResult` 内部类

`PathResult`（`Dijkstra.java:22-44`）封装了查询的三个关键信息：
- `path`：`ArrayList<String>`，完整的最短路径节点序列
- `totalCost`：`int`，路径总代价
- `found`：`boolean`，是否存在连通路径

### 4.5 四个查询案例的实现

#### Case 1 — 自身到自身

```
Dijkstra.shortestPath(graph, a1, a1)
```

在 `Dijkstra.java:55-59` 直接处理：返回 `[a1]`，代价为 0。这是算法的边界情况（edge case），无需进入主循环。

#### Case 2 — 直接最短路径

```
Dijkstra.shortestPath(graph, a1, a10)
```

标准 Dijkstra 单次调用，计算 L0001 到 L0010 的最短路径。

#### Case 3 — 单途经点约束路径（A1 → B5 → B1）

```
Dijkstra.shortestPath(graph, a1, b5)  →  segment 1
Dijkstra.shortestPath(graph, b5, b1)  →  segment 2
拼接：segment1.path + segment2.path[1:]
```

**路径拼接逻辑（`Main.java:204-208`）：** 第一段完整加入路径，后续段跳过第一个节点（因为与前一段末尾重复），形成无间断的完整路径。总代价为两段代价之和。

#### Case 4 — 多途经点约束路径（A1 → B5 → C5 → C1）

```
Dijkstra.shortestPath(graph, a1, b5)  →  segment 1
Dijkstra.shortestPath(graph, b5, c5)  →  segment 2
Dijkstra.shortestPath(graph, c5, c1)  →  segment 3
拼接：segment1 + segment2[1:] + segment3[1:]
```

与 Case 3 相同的拼接策略，扩展到三段。总代价为三段代价之和。

**设计要点：** 约束路径不是一次 Dijkstra 调用能解决的（标准 Dijkstra 不支持途经点约束）。通过**分段求解 + 路径拼接**的策略，将问题分解为多个标准 Dijkstra 子问题，然后组装结果。这是一种经典的**分治（Divide and Conquer）**思想。

---

## 5. Task C — 面向对象设计分析

### 5.1 封装（Encapsulation）

| 类 | 封装体现 |
|---|---|
| `Location` | `locationId` 和 `priorityScore` 为 `private`，仅通过 `getLocationId()` / `getPriorityScore()` 访问。排序规则（`compareTo()`）封装在类内部，外部无需关心比较细节 |
| `Edge` | `from`、`to`、`weight` 为 `private`，通过 `getNeighbor()` 方法封装了"已知一个端点求另一端点"的逻辑，外部调用者无需知道边的存储方向 |
| `Dijkstra.PathResult` | `path`、`totalCost`、`found` 为 `private`，仅通过 getter 暴露。`found` 字段使调用者能优雅地处理"路径不存在"的情况，而非依赖异常或特殊返回值 |
| `BubbleSort` / `QuickSort` / `MergeSort` | 各算法的内部实现（分区策略、合并逻辑等）完全隐藏在 `sort()` 方法内部，外部只看到 `Sorter` 接口 |

### 5.2 继承（Inheritance）与接口实现

本项目没有使用 `class extends` 的传统继承，而是采用**接口实现（`implements`）**——这在 Java 中是一种更灵活的"继承"形式：

```
            ┌──────────────┐
            │   Sorter     │  interface
            │  +sort()     │
            │  +getName()  │
            └──────┬───────┘
       ┌───────────┼───────────┐
       │           │           │
┌──────┴─────┐ ┌──┴───────┐ ┌┴──────────┐
│ BubbleSort │ │ QuickSort│ │ MergeSort │
│ implements │ │implements│ │ implements│
│  Sorter    │ │  Sorter  │ │  Sorter   │
└────────────┘ └──────────┘ └───────────┘
```

同时，`Location implements Comparable<Location>` 是对 Java 标准库接口的实现，使 `Location` 对象可以直接参与所有基于 `Comparable` 的操作。

### 5.3 多态（Polymorphism）

多态在本项目中最直接的体现是 `Main.java` 中的排序循环：

```java
Sorter[] sorters = { new BubbleSort(), new QuickSort(), new MergeSort() };
for (int s = 0; s < 3; s++) {
    sorter.sort(workingCopy);   // 同一调用，不同行为
}
```

- **编译时：** `sorter` 的类型是 `Sorter` 接口
- **运行时：** JVM 根据实际对象类型（`BubbleSort` / `QuickSort` / `MergeSort`）调用对应的 `sort()` 方法
- **效果：** `Main.java` 的循环代码完全不知道具体使用了哪种排序算法，也不需要知道——新增算法只需向数组中添加一个新实例

另一个多态体现是 `Location.compareTo()`——冒泡排序、快速排序、归并排序内部都调用 `data[j].compareTo(data[j+1])`，但比较逻辑只在 `Location` 类中定义了一次。

### 5.4 抽象（Abstraction）

| 抽象 | 描述 |
|---|---|
| `Sorter` 接口 | 将"排序"这一行为抽象为 `void sort(Location[])` 方法，隐藏了不同算法的具体实现差异 |
| `Dijkstra.shortestPath()` | 将"最短路径查询"抽象为一个方法调用，输入图 + 起点 + 终点，输出路径结果。调用者不需要了解优先队列、松弛操作等内部机制 |
| `GraphBuilder.buildGraph()` | 将"CSV → 邻接表"的转换过程抽象为单一方法，隐藏了文件解析、无向边重复添加等细节 |
| `DatasetReader.readDataset()` | 将"CSV → Location 数组"的转换抽象为单一方法，隐藏了 Scanner 使用、header 跳过、字符串解析等细节 |

### 5.5 SOLID 原则分析

| 原则 | 体现 |
|---|---|
| **单一职责（SRP）** | `DatasetReader` 只负责 CSV 解析，`Timer` 只负责计时，`Dijkstra` 只负责最短路径计算。每个类职责单一 |
| **开闭原则（OCP）** | 新增排序算法只需创建类 `implements Sorter`，无需修改 `Main.java` 中的排序循环 |
| **里氏替换（LSP）** | `BubbleSort` / `QuickSort` / `MergeSort` 均可替换 `Sorter` 使用，行为一致 |
| **接口隔离（ISP）** | `Sorter` 接口只有两个方法（`sort`、`getName`），职责聚焦，不会强迫实现不需要的方法 |
| **依赖倒置（DIP）** | 算法层依赖 `Sorter` 接口而非具体实现，`Main` 依赖抽象接口而非具体排序类 |

---

## 6. 数据流全链路追踪

### 6.1 Task A 数据流

```
candidates_X.csv
      │
      ▼ [Scanner 逐行读取]
DatasetReader.readDataset()
      │
      ▼ [跳过 header, split(","), parseInt]
ArrayList<Location>
      │
      ▼ [toArray()]
Location[] pristineData[d]          ← 原始数据，永不修改
      │
      ├─→ copyArray() → Location[] workingCopy
      │       │
      │       ▼ [BubbleSort.sort() 或 QuickSort.sort() 或 MergeSort.sort()]
      │   排序后的 Location[]
      │       │
      │       ▼ [compareTo() 比较规则]
      │   优先级降序 + ID 升序的有序数组
      │       │
      │       ▼ [Timer 测量]
      │   运行时间 (ns)
      │
      └─→ copyArray() → Location[] workingCopy
              │
              ▼ [MergeSort.sort()]
          排序后的 Location[]
              │
              ▼ [取前 TOP_N 个]
          topLocations[d][0..9]     ← 各数据集的 Top 10
              │
              ▼ [合并]
          allTargets (30 个位置)    ← Task B 的输入
```

### 6.2 Task B 数据流

```
paths.csv
      │
      ▼ [Scanner 逐行读取]
GraphBuilder.buildGraph()
      │
      ▼ [split(","), 解析 from/to/weight, 双向添加边]
HashMap<String, ArrayList<Edge>>    ← 邻接表
      │
      ▼ [输入 start, end]
Dijkstra.shortestPath()
      │
      ├─ start == end → 直接返回 (cost=0)
      │
      └─ 标准流程：
              │
              ▼ [初始化 dist={}, prev={}, PriorityQueue]
          主循环
              │
              ▼ [松弛操作 + 边遍历]
          更新最短距离
              │
              ▼ [prev 回溯 + 反转]
          ArrayList<String> path + int totalCost
              │
              ▼ [封装]
          PathResult
              │
              ▼ [Main.java 格式化输出]
      "L0001 → L0340 → L0339 → ..." , Total Cost: 27
```

---

## 7. 设计洞察与关键决策

### 7.1 为何选择邻接表而非邻接矩阵

| 维度 | 邻接矩阵 | 邻接表（本项目选择） |
|---|---|---|
| 空间 | O(V²) = 1,000,000 | O(V + E) = 3,600 |
| 查找边 | O(1) | O(degree) |
| 遍历邻居 | O(V) | O(degree) |
| 适用场景 | 稠密图 | **稀疏图**（本图 E/V ≈ 2.6） |

本图 1000 个节点、2600 条边，是典型的稀疏图。邻接矩阵需要 100万 个存储单元（其中绝大多数为空），而邻接表仅需约 3600 个存储单元，节省了约 99.6% 的空间。

### 7.2 为何选择 Dijkstra 而非 BFS

BFS（广度优先搜索）仅适用于**无权图**的最短路径。本题中 `paths.csv` 每条边都有不同的权重（距离），因此必须使用能处理加权图的最短路径算法。Dijkstra 算法是解决**单源非负权最短路径问题**的经典贪心算法，与本题场景完全匹配。

### 7.3 快速排序的随机化策略

未随机化的快速排序在已排序数据上会退化为 O(n²)。由于 Dataset A 完全有序、Dataset C 近似有序，固定 pivot 选择（如选最后一个元素）会导致极不均衡的分区。通过 `Random.nextInt()` 随机选择 pivot，期望分区始终接近均匀，保证平均 O(n log n) 性能。

### 7.4 约束路径的分段求解策略

Case 3 和 Case 4 要求路径经过指定的途经点。这本质上是一个 **NP-hard 的 TSP（旅行商问题）变体**——如果途经点数量很大。但本题中途经点数量为 1-2 个，且顺序已固定，因此可以通过分段 Dijkstra + 路径拼接高效求解。

分段求解的正确性：由于途经点顺序固定（而非"以任意顺序经过所有途经点"），最优路径等价于各段最优路径的拼接——即 `d(A, W1) + d(W1, W2) + ... + d(Wn, B)`。

### 7.5 PathResult 的 found 字段设计

图可能不是完全连通的，即某些节点之间可能不存在路径。如果不使用 `found` 字段，调用者需要检查 `path` 是否为空或 `totalCost` 是否为 -1 来判断——这是一种"魔法值"反模式。通过显式的 `boolean found` 字段，意图清晰，且允许 `totalCost` 在未找到路径时保持语义一致性。

### 7.6 Timer 的 TimedTask 函数式接口

`Timer.TimedTask` 是一个函数式接口（只有一个 `void run()` 方法），使得调用方可以通过匿名内部类传入任意需要计时的代码块。这比在 `Timer` 类中硬编码要测量的操作更加灵活——`Timer` 完全不知道它在测量什么，只负责计时。

---

## 8. 复杂度汇总

### 8.1 排序算法复杂度

| 算法 | 最佳 | 平均 | 最差 | 空间 | 稳定性 |
|---|---|---|---|---|---|
| Bubble Sort | O(n) | O(n²) | O(n²) | O(1) | 稳定 |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | O(log n) | 不稳定 |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) | 稳定 |

### 8.2 图算法复杂度

| 操作 | 时间复杂度 | 空间复杂度 |
|---|---|---|
| 图构建 (GraphBuilder) | O(E) | O(V + E) |
| Dijkstra (单次查询) | O((V + E) log V) | O(V + E) |
| Case 3 (2次 Dijkstra) | O(2 × (V + E) log V) | O(V + E) |
| Case 4 (3次 Dijkstra) | O(3 × (V + E) log V) | O(V + E) |

### 8.3 本项目实际规模

| 参数 | 值 |
|---|---|
| V（节点数） | 1,000 |
| E（边数） | 2,600 |
| N（每数据集记录数） | 1,000 |
| 单次 Dijkstra 预计操作 | ~3,600 × log₂(1,000) ≈ 35,800 |
| 排序 n=1,000 时 n² | 1,000,000 |
| 排序 n=1,000 时 n log n | ~9,966 |

---

## 附录：各模块与 Task 的完整映射矩阵

| 模块 | Task A | Task B | Task C | 说明 |
|---|:---:|:---:|:---:|---|
| `Location` | ● | ● | ● | 排序对象 + 图节点 ID 来源 + OOP 封装示例 |
| `Edge` | | ● | ● | 图边表示 + 无向图对称访问 |
| `DatasetReader` | ● | | ● | CSV 解析 + 数据隔离 |
| `GraphBuilder` | | ● | ● | 图构建 + 邻接表数据结构 |
| `Sorter` | ● | | ● | 多态 + 抽象 + 接口设计 |
| `BubbleSort` | ● | | ● | O(n) best case on sorted data |
| `QuickSort` | ● | | | 随机化策略应对不同数据特征 |
| `MergeSort` | ● | | ● | O(n log n) 稳定性 |
| `Dijkstra` | | ● | ● | 加权图最短路径 + 路径拼接 |
| `Dijkstra.PathResult` | | ● | ● | 封装查询结果 |
| `Timer` | ● | | | 精确计时 + 函数式接口 |
| `Main` | ● | ● | ● | 工作流编排 + 输出格式化 |
