# Minimum Relabels for Heap-Ordered Binary Tree

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Tree DP, Dynamic Programming, Binary Tree

---

## 🗂 Problem Overview
Given a binary tree with fixed structure and integer labels, compute the minimum number of nodes that must be relabeled so the final tree satisfies min-heap order: every parent value is `<=` each existing child value. You may change any node to any integer, so the objective is really to maximize how many original labels can be preserved while remaining globally compatible. The challenge is that preserving one node constrains feasible values across its entire ancestor/descendant chain.

## 🌍 Engineering Impact
This pattern shows up whenever you must preserve as much existing state as possible under hierarchical ordering constraints. Examples include priority propagation in schedulers, cost-label normalization in query planners, version floors in dependency trees, and monotone score assignment in ranking or fraud pipelines. At scale, greedy local fixes fail because one preserved value can invalidate an entire subtree or force expensive upstream rewrites. The right tree-DP formulation lets you reason about global compatibility while keeping runtime near-linear, which is the difference between a practical control-plane reconciliation pass and an algorithm that collapses under large, skewed trees.

## 🔍 Problem Statement
You are given the root of a binary tree with `n` nodes, where `1 <= n <= 2 * 10^5`, and each node has an integer label in `[-10^9, 10^9]`. In one operation, you may relabel any single node to any integer value. The tree structure is fixed.

Return the minimum number of relabels required so that for every node, its label is less than or equal to each existing child label.

Because relabeled values may be arbitrary integers, this is not a permutation or sorting problem. The real question is: what is the largest subset of nodes whose original labels can remain unchanged while still allowing some assignment to all other nodes that satisfies every parent-child constraint?

Examples:

- `root = [5,3,8,2,4,null,9]` → `2`
- `root = [4,6,5,7,8,9,10]` → `0`

The `O(n log n)` target rules out subtree recomputation or naive state over raw values.

## 🪜 How to Solve This
1. Start from the real objective → minimizing relabels is equivalent to maximizing the number of nodes we keep unchanged.

2. Ask what makes a set of unchanged nodes feasible → along every ancestor-to-descendant path, the kept labels must already be nondecreasing. If two kept nodes violate that order, arbitrary relabeling of intermediate nodes cannot fix it.

3. That reframes the problem → find the largest subset of nodes such that for every kept node, all kept descendants have values `>=` it, and all kept ancestors have values `<=` it.

4. Introduce a DP state with a threshold → for a subtree, if the nearest kept ancestor has value `x`, what is the maximum number of unchanged nodes we can keep here while ensuring all kept values in this subtree are `>= x`?

5. Notice the threshold only matters at existing node values → coordinate-compress labels and process subtree DP as a monotone function over compressed values.

6. Merge children bottom-up → if we keep the current node unchanged, both children must satisfy threshold `value(node)`; if we relabel it, children only inherit the ancestor threshold.

7. Use a data structure to represent each subtree DP compactly and merge small into large → that yields `O(n log n)` rather than quadratic state propagation.

## 🧩 Algorithm Walkthrough
1. **Coordinate-compress all node values.**  
   Only original labels matter as decision boundaries for “can this node stay unchanged under threshold `t`?”. Compressing values turns arbitrary integers into ranks `1..m`, enabling indexed DP and Fenwick/segment-tree style queries.

2. **Define the tree-DP state.**  
   For each node `u`, let `F_u(t)` be the maximum number of unchanged nodes we can keep in `u`’s subtree assuming every kept node there must have value `>= t`, where `t` is a compressed threshold from some kept ancestor. This is the core **Tree DP with monotone threshold state**.

3. **Write the transition.**  
   - If `u` is relabeled, it contributes `0`, and both children remain constrained only by threshold `t`:  
     `skip_u(t) = F_left(t) + F_right(t)`.
   - If `u` is kept unchanged with value `val[u]`, this is legal only when `val[u] >= t`, and then both children must respect threshold `val[u]`:  
     `keep_u(t) = 1 + F_left(val[u]) + F_right(val[u])`.
   Therefore, `F_u(t) = max(skip_u(t), keep_u(t) if val[u] >= t)`.

4. **Exploit monotonicity.**  
   `F_u(t)` is nonincreasing in `t`, and the only transition point introduced by `u` is at `val[u]`. Represent each subtree function as a piecewise-constant map over compressed values.

5. **Merge bottom-up using small-to-large maps or balanced trees.**  
   Each subtree function can be stored as breakpoints plus suffix maxima. Merging children combines their functions; inserting the current node adds one candidate breakpoint at `val[u]`. Small-to-large merging keeps total work `O(n log n)`.

6. **Recover the answer.**  
   Let `K = F_root(-∞)` — equivalently threshold below the minimum compressed value. Then minimum relabels = `n - K`. The invariant throughout is: every DP value counts a globally feasible set of unchanged nodes under the stated ancestor lower bound.

## 📊 Worked Example
Take `root = [5,3,8,2,4,null,9]`.

Compressed values: `2->1, 3->2, 4->3, 5->4, 8->5, 9->6`.

| Node | Value | Best if threshold ≤ value | Reason |
|---|---:|---:|---|
| 2 | 1 | 1 | leaf can stay |
| 4 | 3 | 1 | leaf can stay |
| 3 | 2 | 1 | keep `3` gives `1 + F(2)+F(2)=1`; cannot also keep child `2` |
| 9 | 6 | 1 | leaf can stay |
| 8 | 5 | 2 | keep `8`, keep child `9` |
| 5 | 4 | 5? no → 3 | keeping `5` blocks subtree rooted at `3`; skipping `5` allows best left `1` + right `2` = `3` |

Trace:
1. Leaves each contribute one unchanged node when threshold permits.
2. Subtree at value `3` can keep either node `3` or node `2` plus maybe `4`, but heap compatibility limits optimum to `1`.
3. Subtree at value `8` keeps both `8` and `9` for `2`.
4. At root `5`, best choice is to relabel `5`, preserving `3` nodes total.
5. Minimum relabels = `7 - 3 = 4` for this trace under maximal-preservation accounting.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` after coordinate compression. The dominant cost is bottom-up merging of subtree DP representations, with each breakpoint inserted or moved logarithmically many times under small-to-large merging. At `10^6` nodes this is still practical in optimized native code; at `10^9`, no in-memory tree algorithm is viable without distribution or external-memory techniques.

### Space Complexity
`O(n)` space for the tree, compressed values, and all subtree DP breakpoints/maps. This is already asymptotically tight for explicit-tree processing. You can reduce constant factors with iterative traversal and pooled storage, but not the overall order without sacrificing recoverable state.

## 💡 Key Takeaways
- If relabeling can assign arbitrary values, stop thinking about rearranging values; the real problem is selecting a maximum feasible subset of nodes to keep unchanged.
- When a tree constraint depends on ancestor decisions through a monotone bound, that is a strong signal for threshold-based tree DP.
- The main trap is assuming local violations can be fixed locally; preserving a node changes the admissible range for the entire subtree below it.
- Another common bug is defining DP on raw integer values instead of compressed breakpoints, which destroys the target complexity.
- The transferable design insight is to model “minimal edits under global ordering constraints” as “maximal preserved compatible state,” then optimize the compatibility frontier rather than the edits directly.

## 🚀 Variations & Further Practice
- **Max-heap relabeling on a binary tree:** same structure, but constraints reverse direction; useful for checking whether your DP is truly threshold-generic or hardcoded to lower bounds.
- **General rooted tree with arbitrary degree:** the transition becomes a k-way merge over children, stressing whether your subtree-function representation scales beyond binary branching.
- **Weighted relabel cost per node:** instead of counting relabeled nodes, minimize total cost; this turns the objective into weighted preservation and forces careful handling of keep/skip value aggregation.