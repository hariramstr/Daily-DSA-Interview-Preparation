# Minimum Relays to Balance Every Junction Load

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Postorder Traversal

---

## 🗂 Problem Overview
Given a rooted tree, each node has a positive or negative load representing surplus or deficit. You may move load only along parent-child edges, paying one relay use per unit crossing an edge. The task is to compute the minimum total relay uses needed to make every node end at zero, or return `-1` if balancing is impossible. The non-trivial constraint is that in a tree, every subtree can exchange load with the rest of the graph only through its single parent edge.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical resources must be rebalanced over constrained links: shard-level quota redistribution, hierarchical rate-limit buckets, distributed cache warming across topology-aware clusters, power balancing in grid trees, and workload migration in tree-shaped orchestration domains. At scale, local greedy movement fails because every subtree has exactly one cut edge to the rest of the system, so aggregate imbalance determines unavoidable traffic. Recognizing that edge flow is dictated by subtree totals turns an operationally expensive simulation into a single linear pass, which is the difference between something usable on hundred-thousand-node topologies and something that times out or misprices transfer cost.

## 🔍 Problem Statement
You are given `n` junctions labeled `0..n-1`, with node `0` as the root. The network is a valid tree described by `n - 1` undirected edges. Each node `i` has integer `load[i]`, where positive means surplus units and negative means deficit. In one operation, exactly one unit may cross an edge between a node and its parent in either direction, costing one relay use.

Return the minimum total relay uses required to make every node’s final load equal to `0`. If impossible, return `-1`.

A necessary and sufficient feasibility condition is that the total sum of `load` is `0`.

Examples:

- `n = 5, edges = [[0,1],[0,2],[1,3],[1,4]], load = [-5,0,2,1,2]` → `8`
- `n = 3, edges = [[0,1],[1,2]], load = [4,-1,-1]` → `-1`

The key constraint is `n <= 2 * 10^5`, which rules out per-unit simulation or repeated rebalancing passes.

## 🪜 How to Solve This
1. Read the problem → notice that moving units is not a pathfinding optimization problem. In a tree, there is only one path between any two nodes, so routing choices do not exist.

2. Ask what determines the flow on one edge → for any subtree, the only way load enters or leaves is through the edge to its parent. That means the net load of the entire subtree uniquely determines how much must cross that edge.

3. Translate that into a traversal strategy → you can’t know a node’s net contribution until all its children are resolved, so this is naturally a **postorder DFS** problem.

4. For each node, compute:
   - subtree balance = `load[node] + sum(child balances)`
   - relay cost contribution = `sum(abs(child balance))`

5. Why `abs(child balance)`? If a child subtree has `+7`, exactly 7 units must move upward. If it has `-7`, exactly 7 units must move downward. Either way, 7 edge crossings are unavoidable.

6. Finish at the root → if total sum is not zero, impossible. Otherwise, the accumulated absolute subtree flows are already the minimum, because every required unit crossing is forced by a cut in the tree.

## 🧩 Algorithm Walkthrough
1. **Build the adjacency list**  
   Represent the tree as `adj[u] -> neighbors`. This gives `O(n)` traversal over a sparse graph with `n - 1` edges. The invariant is that every undirected edge is stored twice and visited in parent-aware DFS exactly once in each direction.

2. **Check global feasibility early**  
   Compute `sum(load)`. If it is not zero, return `-1`. This is not just an optimization; it is a correctness gate. If the whole tree has net surplus or deficit, no internal transfers can eliminate it.

3. **Run a postorder DFS from the root**  
   Use the pattern explicitly: **DFS + Postorder Traversal on Trees**. For each node, recurse into children first, skipping the parent. This ensures each child subtree is fully balanced before the parent decides what must cross the connecting edge.

4. **Aggregate child balances upward**  
   Let `child_balance` be the net load remaining in a child subtree after internal balancing. Add `abs(child_balance)` to the answer, because that many units must cross the parent-child edge. Then add `child_balance` into the current node’s running balance.

5. **Return the current subtree balance**  
   After processing all children, return `load[node] + sum(child balances)`. The invariant is: when DFS returns from a node, all relay cost strictly inside that subtree has been counted, and the returned value is the only unresolved amount that must cross the edge to its parent.

6. **Use 64-bit arithmetic**  
   Loads can be `1e9` and there are up to `2e5` nodes, so both subtree sums and total cost can exceed 32-bit range. The final answer fits naturally in `int64` / `long long`.

## 📊 Worked Example
Example: `n=5`, `edges=[[0,1],[0,2],[1,3],[1,4]]`, `load=[-5,0,2,1,2]`

Postorder trace:

| Node | Child balances seen | Node load | Returned subtree balance | Cost added here |
|---|---:|---:|---:|---:|
| 3 | none | 1 | 1 | 0 |
| 4 | none | 2 | 2 | 0 |
| 1 | 1, 2 | 0 | 3 | `|1| + |2| = 3` |
| 2 | none | 2 | 2 | 0 |
| 0 | 3, 2 | -5 | 0 | `|3| + |2| = 5` |

Total cost = `3 + 5 = 8`.

Interpretation:
- Subtree at `3` must send `1` upward.
- Subtree at `4` must send `2` upward.
- Node `1` now has net `3`, so edge `(0,1)` must carry `3`.
- Node `2` sends `2` upward.
- Root receives `3 + 2`, which cancels its `-5`, ending at zero.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Building the adjacency list takes linear time, and the DFS visits each node once and each edge a constant number of times. At `10^6` scale this is still practical in optimized environments; at `10^9`, even linear scans become infeasible, so the input size itself would dominate.

### Space Complexity
`O(n)`. The adjacency list owns most of the space, plus recursion stack or an explicit traversal stack in the worst case. This can be reduced only marginally; replacing recursion with an iterative postorder avoids stack overflow but does not change asymptotic memory.

## 💡 Key Takeaways
- If a tree problem asks for minimum movement across edges and every node must end balanced, look for a subtree-sum invariant rather than simulating transfers.
- When each subtree communicates with the rest of the graph through exactly one edge, the net subtree total usually determines the forced flow on that edge.
- Do not trust 32-bit integers here; both cumulative subtree balances and total relay cost can exceed `int`.
- Recursive DFS can blow the call stack on a degenerate tree with `2 * 10^5` nodes; iterative postorder is safer in production-grade implementations.
- The broader design insight: once a topology imposes unique cut edges, aggregate flow across cuts is often predetermined, so optimization reduces to accounting, not search.

## 🚀 Variations & Further Practice
- **Weighted edges:** each unit crossing edge `(u, v)` costs `w(u, v)` instead of `1`; same subtree-balance idea, but each `abs(child_balance)` is multiplied by edge weight.
- **General graph instead of tree:** multiple paths exist, so edge flow is no longer uniquely determined by subtree totals; this becomes a min-cost flow or circulation problem.
- **Capacity-constrained edges:** each edge can carry at most `k` units; feasibility now depends not only on total sum but also on whether subtree imbalance fits through each cut.