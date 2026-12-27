# Maximum Locked Vaults Covered by One Security Hub

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Dynamic Programming

---

## 🗂 Problem Overview
Given a rooted tree, a binary `locked` array, and a distance limit `k`, choose exactly one node `u` to place a hub. That hub covers only locked descendants of `u` whose depth relative to `u` is at most `k`, including `u` itself. Return the maximum covered count over all possible hub locations. The challenge is scale: with `n` up to `2 * 10^5`, recomputing a bounded-depth subtree count independently for every node is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a hierarchy needs repeated radius-limited aggregation: policy propagation in org trees, cache invalidation in dependency DAGs collapsed to trees, compiler scope analysis, directory quota enforcement, and telemetry rollups over service ownership trees. The production issue is not tree traversal itself; it is answering the same localized aggregate for every candidate root under strict latency and memory budgets. Without a merge-efficient approach, systems fall back to per-node rescans, which collapse under skewed trees and high fan-out. The right strategy enables linearithmic preprocessing and predictable tail latency.

## 🔍 Problem Statement
You are given a rooted tree of `n` nodes labeled `0..n-1`, where `0` is the root and `parent[0] = -1`. For each node `i > 0`, `parent[i]` identifies its parent. You are also given `locked`, where `locked[i]` is `1` if node `i` is a locked vault and `0` otherwise, plus an integer `k`.

For a chosen hub node `u`, count all locked nodes `x` such that:

- `x` lies in the subtree of `u`
- `dist(u, x) <= k`

Return the maximum such count over all `u`.

Constraints:

- `1 <= n <= 2 * 10^5`
- `0 <= k <= n - 1`

Examples:

- `parent = [-1,0,0,1,1,2,2]`, `locked = [0,1,0,1,1,1,0]`, `k = 1` → `3`
- `parent = [-1,0,0,1,1,3,3,4]`, `locked = [1,0,1,1,0,1,0,1]`, `k = 2` → `4`

The key constraint is that `O(n*k)` and `O(n^2)` are not viable.

## 🪜 How to Solve This
1. Read the query carefully → for each node `u`, we need the number of locked descendants at relative depths `0..k`.

2. Rephrase it → if `depth[v]` is absolute depth from the root, then for fixed `u`, every descendant `v` contributes to `u` based on `depth[v] - depth[u]`.

3. That suggests each subtree needs a histogram: “how many locked nodes exist at each depth offset below this node?”

4. A naive histogram per node is too expensive if we materialize full arrays and merge them blindly across all children.

5. The right pattern is **tree DP with small-to-large merging**: compute each child’s depth-count structure, shift depths by `+1` when attaching to the parent, and always merge the smaller map/vector into the larger one.

6. While building node `u`’s structure, the answer for `u` is simply the sum of counts for offsets `0..k`.

7. To avoid recomputing that prefix sum after every merge, maintain an aggregate `withinK` alongside the structure and update it incrementally when inserting shifted counts.

This gives an `O(n log n)` style solution that survives worst-case trees.

## 🧩 Algorithm Walkthrough
1. **Build the rooted adjacency list.**  
   Convert `parent` into `children[u]`. This gives direct downward traversal, which matches the “descendants only” coverage rule.

2. **Run a post-order DFS.**  
   Each node returns a structure representing locked-counts by relative depth inside its subtree. Post-order is required because a parent’s state depends on fully computed child states.

3. **Represent each subtree as a depth-frequency map.**  
   For a node `u`, store counts keyed by relative depth from `u`:  
   `freq[d] = number of locked descendants exactly d edges below u`.  
   Also store `withinK = sum(freq[d]) for d <= k`.  
   This is the core **tree DP** state.

4. **Initialize the current node.**  
   Start with `freq[0] = 1` if `locked[u] == 1`, else `0`.  
   Then `withinK` initially includes that value when `k >= 0`, which is always true here.

5. **Merge children using the small-to-large pattern.**  
   For each child `v`, DFS first computes `v`’s map relative to `v`. When merging into `u`, every key `d` from `v` becomes `d + 1` relative to `u`.  
   Always merge the smaller map into the larger map to bound total movement of entries across the tree.

6. **Update the bounded answer incrementally.**  
   When inserting `count` at shifted depth `d + 1`, add it to `withinK` only if `d + 1 <= k`.  
   Invariant: after processing some subset of children, `freq` exactly matches locked descendants in the processed portion of `u`’s subtree, and `withinK` equals the number of those descendants within distance `k`.

7. **Record the candidate answer for `u`.**  
   After all children are merged, `withinK` is exactly the hub coverage if placed at `u`. Update the global maximum.

8. **Return the merged structure upward.**  
   Correctness follows because every locked node contributes once to each ancestor histogram at the proper shifted depth, and only descendants are ever merged upward.

## 📊 Worked Example
Take:

- `parent = [-1,0,0,1,1,2,2]`
- `locked = [0,1,0,1,1,1,0]`
- `k = 1`

Post-order trace:

| Node | Initial `freq` | After merging children | `withinK` |
|---|---|---|---|
| 3 | `{0:1}` | `{0:1}` | 1 |
| 4 | `{0:1}` | `{0:1}` | 1 |
| 1 | `{0:1}` | merge 3 → `{0:1,1:1}`; merge 4 → `{0:1,1:2}` | 3 |
| 5 | `{0:1}` | `{0:1}` | 1 |
| 6 | `{0:0}` | `{0:0}` | 0 |
| 2 | `{0:0}` | merge 5 → `{0:0,1:1}`; merge 6 unchanged | 1 |
| 0 | `{0:0}` | merge 1 → `{0:0,1:1,2:2}`; merge 2 → `{0:0,1:1,2:3}` | 1 |

Interpretation:

- At node `1`, depths `0..1` contain locked nodes `{1,3,4}` → `3`
- At node `2`, depths `0..1` contain only `{5}` → `1`
- Global maximum is `3`

## ⏱ Complexity Analysis

### Time Complexity
Using DFS plus **small-to-large merging**, each depth bucket is moved only logarithmically many times across merges, giving `O(n log n)` in the typical map-based implementation. That is the difference between finishing comfortably at `2 * 10^5` nodes and timing out. At `10^6`, constants matter; at `10^9`, this is still far beyond in-memory tree processing.

### Space Complexity
`O(n)` to store the tree and all active depth-frequency structures across recursion or an explicit stack. The dominant owner is the merged histogram state. Space can be traded for lower constant factors with vectors on shallow trees, but worst-case depth still requires linear total storage.

## 💡 Key Takeaways
- If every node asks for an aggregate over its own subtree with a relative-depth constraint, think subtree DP before considering repeated BFS/DFS.
- If subtree states are mergeable and naive merging is quadratic, small-to-large is the signal pattern.
- The depth shift during child-to-parent merge is the critical off-by-one: child depth `d` becomes parent depth `d + 1`.
- Be careful with `k = 0`: only the node itself can contribute, so descendants at depth `1` must not leak into the count.
- In production systems, the transferable idea is to precompute reusable hierarchical summaries and merge them incrementally instead of re-scanning local neighborhoods per query.

## 🚀 Variations & Further Practice
- Support many online queries with different `k` values after the tree is fixed. The twist is moving from one bounded-depth aggregate to a queryable depth-indexed subtree data structure.
- Count nodes within distance `k` in the full undirected tree, not just descendants. The twist is rerooting or centroid decomposition because contributions now come from both below and above.
- Replace binary `locked` with weights and ask for maximum weighted coverage. The twist is unchanged structurally, but implementation must handle large sums and potentially negative weights if the model expands.