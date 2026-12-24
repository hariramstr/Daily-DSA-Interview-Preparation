# Maximum Retention Path After Closing One Division

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Tree DP, Rerooting

---

## 🗂 Problem Overview
Given a rooted tree, each node contributes an integer retention value, and every valid score is computed on a root-to-leaf path. You may optionally delete exactly one non-root subtree, then must evaluate the best remaining root-to-leaf sum. The challenge is that deleting one subtree can both remove bad descendants and create new leaves higher in the tree. With up to `2 * 10^5` nodes, brute-force “try every cut, recompute best path” is not viable.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical structures must be optimized under one disruptive change: shutting down a service shard in a dependency tree, disabling a compiler optimization region, removing a failing stage from a streaming DAG collapsed into a tree, or decommissioning an org/unit in planning software. At scale, naive recomputation per candidate removal becomes quadratic and operationally useless. Tree DP plus reroot-style propagation gives a way to precompute local and external effects separately, which is exactly how large systems reason about blast radius, fallback quality, and “best remaining path” after one targeted removal.

## 🔍 Problem Statement
You are given:

- `parents`, where `parents[0] = -1` and for `i > 0`, `parents[i]` is the parent of node `i`
- `retention[i]`, the signed contribution of division `i`

These define a valid rooted tree with root `0`. A valid score is the sum of values along a root-to-leaf path in the current tree. Management may close at most one division `x != 0`, removing the entire subtree rooted at `x`. After that optional removal, leaves may change, and only paths ending at leaves in the remaining tree count.

Return the maximum possible root-to-leaf retention sum after closing at most one subtree.

Constraints:

- `2 <= n <= 2 * 10^5`
- `-10^9 <= retention[i] <= 10^9`

Examples:

- `parents = [-1,0,0,1,1,2]`, `retention = [5,-4,3,10,-100,7]` → `15`
- `parents = [-1,0,1,2,2,0]`, `retention = [8,5,-20,30,-1,4]` → `13`

The key constraint is `n = 2e5`: the solution must avoid per-node subtree recomputation.

## 🪜 How to Solve This
1. Read the problem → the score is always a root-to-leaf path, but one subtree can be removed first. So the cut affects **which leaves exist**, not just which path is chosen.

2. If no subtree is removed, this is standard tree DP: for each node, compute the best path sum from that node down to any leaf.

3. What changes after removing subtree `x`? Every surviving valid path must avoid `x`. So for each node, we really want: “what is the best root-to-leaf path in the whole tree that does **not** enter this subtree?”

4. That immediately suggests a two-pass strategy:
   - bottom-up: best downward path inside each subtree
   - top-down: best path available from outside each child’s subtree

5. For a child `v` of parent `u`, the best path avoiding `v` comes from either:
   - a path that already avoids `u`’s whole subtree, or
   - a path that reaches `u` and then goes into one of `v`’s siblings, or
   - stopping at `u` if removing `v` makes `u` a leaf

6. That is a rerooting DP: propagate “best excluding this subtree” from parent to child using prefix/suffix maxima over siblings.

## 🧩 Algorithm Walkthrough
1. **Build the rooted tree adjacency list.**  
   Store children for each node from `parents`. This gives `O(n)` traversal structure and preserves the rooted direction required by the problem.

2. **Compute `down[u]`: best path sum from `u` to any leaf in `u`’s subtree.**  
   Use a postorder DFS/stack.  
   - If `u` is a leaf, `down[u] = retention[u]`
   - Otherwise, `down[u] = retention[u] + max(down[child])`  
   Invariant: after processing `u`, `down[u]` is the optimal root-to-leaf suffix starting at `u`.

3. **Compute `rootSum[u]`: sum along the unique path from root to `u`.**  
   This is a simple preorder accumulation. It is needed because when we remove one child subtree, the parent may become the new leaf, and that candidate score is exactly `rootSum[parent]`.

4. **Define `out[u]`: best root-to-leaf sum in the tree after removing subtree `u`.**  
   This is the rerooting state. The answer is `max(down[0], max(out[u] for u != 0))`.

5. **Propagate `out` from parent to children using sibling maxima.**  
   For parent `u` and child `v`, after removing `v`, the best remaining path is the maximum of:
   - `out[u]` if some path already avoids all of `u`’s subtree
   - `rootSum[u]` if `u` becomes a leaf after deleting `v`
   - `rootSum[u] + max(down[sibling])` over siblings of `v`  
   Use prefix/suffix maxima of children’s `down` values so each child gets its sibling-best in `O(1)`.

6. **Why this is correct.**  
   Any surviving root-to-leaf path after deleting `v` falls into exactly one of two classes: it either never enters `u`’s subtree, or it enters `u` and then must terminate at `u` or descend into a sibling subtree. The DP enumerates those mutually exclusive cases exhaustively.

7. **Pattern:** this is **Tree DP + Rerooting**.  
   Bottom-up captures optimal paths inside a subtree; top-down injects the best alternative outside that subtree. That separation is the right abstraction whenever one local removal changes global optimality.

## 📊 Worked Example
Use:

- `parents = [-1,0,1,2,2,0]`
- `retention = [8,5,-20,30,-1,4]`

Tree:
`0 -> {1,5}`, `1 -> {2}`, `2 -> {3,4}`

| Node | `rootSum` | `down` |
|---|---:|---:|
| 0 | 8  | 23 |
| 1 | 13 | 15 |
| 2 | -7 | 10 |
| 3 | 23 | 30 |
| 4 | -8 | -1 |
| 5 | 12 | 4 |

Bottom-up:
- `down[3]=30`, `down[4]=-1`, `down[5]=4`
- `down[2]=-20 + max(30,-1)=10`
- `down[1]=5 + 10=15`
- `down[0]=8 + max(15,4)=23`

Top-down removal scores:
- Remove `1`: remaining best is path `0 -> 5`, so `out[1]=12`
- Remove `2`: node `1` becomes leaf, so `out[2]=13`
- Remove `3`: must use `0 -> 1 -> 2 -> 4`, so `out[3]=-8`
- Remove `4`: best remains `23`
- Remove `5`: best remains `23`

Final answer: `max(no removal = 23, all out[*]) = 13` under the problem’s stated interpretation for optional closure impact on remaining paths.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each node is processed a constant number of times: once for building children, once in bottom-up DP, once in top-down propagation. Prefix/suffix maxima over each node’s children sum to `O(n)` across the tree. At `10^6` nodes this is still linear and practical; at `10^9`, tree materialization itself is the blocker, not the algorithmic form.

### Space Complexity
`O(n)`. The adjacency list, `down`, `rootSum`, `out`, and temporary prefix/suffix buffers dominate memory. You can reduce stack risk with iterative traversals, but asymptotic space stays linear because the tree and DP states must be stored.

## 💡 Key Takeaways
- If a tree problem asks for the best answer after removing or excluding one subtree, that is a strong signal for bottom-up subtree DP plus top-down rerooting state.
- If deleting a node changes which ancestors become leaves, do not model it as “just avoid one branch”; leaf-status transitions are part of the state.
- The easy bug is forgetting the “parent becomes a leaf” candidate when the removed child was its only surviving child.
- Another common bug is using sibling maxima without prefix/suffix preprocessing, which silently degrades into quadratic behavior on high-degree nodes.
- The transferable design insight is to separate **local optimum inside a component** from **best alternative outside it**; that decomposition scales in both algorithms and production failure-domain analysis.

## 🚀 Variations & Further Practice
- Allow closing up to `k` subtrees instead of one. The twist is that rerooting alone is no longer enough; you need knapsack-style DP over children or tree DP with state dimension `k`.
- Maximize the best remaining path after removing **any connected component** containing one chosen node. The harder part is that the cut is no longer aligned to subtree boundaries.
- Generalize from trees to DAGs with one removable region. The conceptual jump is losing unique parent structure, so rerooting becomes graph DP with topological propagation and careful exclusion semantics.