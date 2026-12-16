# Find the Closest Open Gate in a Facility Tree

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Breadth-First Search, Graph Transformation

---

## 🗂 Problem Overview
Given a binary tree, a starting room id, and a set of room ids containing open gates, return the gate reachable with the fewest edge traversals when movement is allowed to both children and parent. If multiple gates are equally close, return the smallest id. The challenge is that a tree node does not normally store parent links, so shortest-path search requires first reinterpreting the tree as an undirected graph.

## 🌍 Engineering Impact
This pattern shows up whenever a hierarchical structure must support nearest-neighbor queries that are not constrained by subtree boundaries. Examples include nearest healthy upstream in service dependency graphs, closest failover node in topology-aware schedulers, nearest accessible ancestor/descendant in filesystem metadata trees, and compiler scope recovery when symbol lookup can move outward and inward across transformed IR graphs. At scale, subtree-only reasoning breaks because the optimal target may sit above the current branch. Converting one-way ownership structures into bidirectional traversal graphs enables correct shortest-path behavior, predictable latency, and simpler operational semantics under large fan-out and deep hierarchies.

## 🔍 Problem Statement
You are given the root of a valid binary tree with `n` nodes, where `1 <= n <= 100000`, each node has a unique integer id in `[1, 10^9]`, and a starting room id `start` that is guaranteed to exist. You are also given `openGates`, a non-empty list of existing node ids.

Return the id of the open gate with minimum edge distance from `start`, where each move may go to a left child, right child, or parent. If `start` is itself an open gate, return `start`. If several gates are tied at the same minimum distance, return the smallest gate id.

Examples:

- `root = [10,5,15,2,7,null,20], start = 7, openGates = [2,20]` → `2`
- `root = [8,4,12,1,6,10,14,null,null,5,7], start = 6, openGates = [5,7,10]` → `5`

The key constraint is `n = 100000`, which rules out repeated path searches from `start` to every gate.

## 🪜 How to Solve This
1. Read the movement rule carefully → this is not a normal root-to-leaf tree traversal problem. Once upward movement is allowed, the tree behaves like an undirected graph.

2. Shortest path in an unweighted graph → think Breadth-First Search. BFS guarantees the first layer where a gate appears is the minimum edge distance.

3. But a binary tree node usually has only child pointers → we need parent access. That suggests one preprocessing pass to build:
   - `parent[node]`
   - a way to find the actual node for `start`

4. Convert `openGates` into a hash set → constant-time membership checks during BFS.

5. Run BFS from the start node outward in all three directions: left, right, parent.

6. Why does tie-breaking work? BFS explores by distance layer. If multiple gates exist in the same layer, scan the entire layer and return the minimum id among gate nodes found there.

7. This avoids expensive repeated searches. Instead of computing distance to each gate independently, we do one tree pass plus one graph search, both linear.

## 🧩 Algorithm Walkthrough
1. **Preprocess the tree with DFS or BFS**  
   Traverse the tree once to build a `parent` map and a `value -> node` lookup for direct access to the start node.  
   **Why correct:** every node gets its unique parent relation recorded exactly once.  
   **Invariant:** after preprocessing, each node can enumerate all valid neighbors in the implicit undirected graph.

2. **Store open gates in a hash set**  
   Convert `openGates` into `gateSet`.  
   **Why correct:** gate membership becomes `O(1)` during traversal.  
   **Invariant:** gate detection does not depend on traversal order or duplicate checks.

3. **Handle the trivial early exit**  
   If `start` is in `gateSet`, return it immediately.  
   **Why correct:** distance zero is globally minimal.  
   **Invariant:** no later candidate can beat zero edges.

4. **Run BFS from the start node**  
   Use a queue and a visited set. For each dequeued node, inspect `left`, `right`, and `parent[node]`.  
   **Pattern:** **Graph Transformation + Breadth-First Search**. The tree is transformed into an undirected graph because shortest paths may move upward before descending elsewhere. BFS is the right abstraction because edges are unweighted.

5. **Process one BFS layer at a time**  
   For all nodes currently in the queue, collect any gate ids found in that layer.  
   **Why correct:** all nodes in a layer share the same distance from `start`.  
   **Invariant:** the first layer containing a gate is the minimum-distance layer.

6. **Apply tie-breaking within the first matching layer**  
   If one or more gates are found in the current layer, return the smallest id among them.  
   **Why correct:** BFS already fixed minimum distance; only the smallest-id rule remains.

## 📊 Worked Example
Example: `root = [8,4,12,1,6,10,14,null,null,5,7]`, `start = 6`, `openGates = [5,7,10]`

`gateSet = {5,7,10}`

| BFS Distance | Queue at Start of Layer | Gates Found in Layer | Action |
|---|---|---:|---|
| 0 | `[6]` | none | expand neighbors `4, 5, 7` |
| 1 | `[4, 5, 7]` | `5, 7` | return `min(5, 7) = 5` |

Trace:
1. Preprocessing records parent links: `parent[6]=4`, `parent[5]=6`, `parent[7]=6`, etc.
2. Start node `6` is not a gate.
3. BFS begins at `6`.
4. Distance-1 neighbors are:
   - parent: `4`
   - left child: `5`
   - right child: `7`
5. Both `5` and `7` are open gates at the first reachable layer.
6. Since they tie on distance, return the smaller id: `5`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` time. One traversal builds parent links and locates the start node, and one BFS visits each node at most once. The dominant operation is linear scanning of the tree/graph. At `10^6` nodes this is still practical in memory-resident systems; at `10^9`, a single-machine in-memory approach is no longer realistic.

### Space Complexity
`O(n)` space for the parent map, visited set, node lookup, and BFS queue in the worst case. The parent map owns most of the extra memory. You can remove the value-to-node lookup by locating `start` during preprocessing, but asymptotic space remains linear.

## 💡 Key Takeaways
- If a tree problem allows moving to parent and child, stop thinking “tree traversal” and start thinking “undirected graph shortest path.”
- If the question asks for the nearest target in an unweighted structure, BFS is usually the first correct default.
- Do not return the first gate encountered unless your traversal is strictly layer-aware; tie-breaking requires evaluating the full minimum-distance layer.
- Forgetting a visited set after adding parent edges turns a tree into a cyclic graph and causes infinite revisits.
- In production systems, one-way ownership models often need explicit reverse edges before locality or nearest-resource queries become correct.

## 🚀 Variations & Further Practice
- Return the distance and the full path to the closest gate, not just the gate id. The twist is preserving predecessor information while still handling smallest-id tie-breaking.
- Support many `start` queries against the same static tree. The harder part is moving from per-query BFS to preprocessing strategies such as multi-source distance labeling or offline query techniques.
- Add weighted edges representing traversal cost between rooms. The conceptual shift is from BFS on an unweighted graph to Dijkstra’s algorithm on a weighted tree-derived graph.