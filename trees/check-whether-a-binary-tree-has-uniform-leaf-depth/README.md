# Check Whether a Binary Tree Has Uniform Leaf Depth

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Breadth-First Search

---

## 🗂 Problem Overview
Given the root of a binary tree, determine whether every leaf node occurs at exactly the same depth. Return `true` if all leaves align; otherwise return `false`. An empty tree is also valid. The problem is simple to state but requires traversing the tree while preserving depth information and comparing all terminal nodes against a single expected depth without missing edge cases such as skewed trees or a single-node tree.

## 🌍 Engineering Impact
This pattern shows up anywhere a tree encodes layered termination semantics rather than just parent-child relationships. Examples include routing hierarchies where all edge devices should be equidistant from a controller, workflow DAGs constrained into tree form where all terminal stages must complete in the same phase, and compiler or query-planning trees where balanced termination affects latency predictability. At scale, uneven leaf depth often signals structural drift, partial rollout, or invalid topology generation. A cheap validation pass prevents downstream assumptions from breaking: batching logic, hop-count budgets, timeout models, and fairness guarantees all depend on consistent depth across terminal nodes.

## 🔍 Problem Statement
You are given the root of a binary tree with `0` to `1000` nodes. Each node stores an integer value in `[-1000, 1000]`, but the values are irrelevant to the decision; only structure matters. A leaf is a node with no left or right child. The root has depth `0`, its children depth `1`, and so on.

Return `true` if every leaf appears at the same depth. Return `false` as soon as any leaf is found at a different depth. An empty tree is valid because there is no violating leaf.

Examples:

- `root = [4,2,6,1,3,5,7]` → `true`  
  Leaves `1, 3, 5, 7` are all at depth `2`.

- `root = [1,2,3,4,null,null,5]` → `false`  
  The tree contains leaves at different depths.

The small `n <= 1000` bound means either DFS or BFS is acceptable; the key requirement is carrying depth through traversal.

## 🪜 How to Solve This
1. Read the problem → ignore node values immediately. This is a structural validation problem, not a search-by-key problem.

2. Notice what must be equal → only leaf depths matter. Internal nodes are just transit points used to reach leaves.

3. Ask what reference value to compare against → the first leaf you encounter gives you the target depth. Every later leaf must match it.

4. That suggests a traversal with state → for each visited node, carry its current depth.

5. When you hit a leaf:
   - if it is the first leaf, record its depth;
   - otherwise compare against the recorded depth and fail fast on mismatch.

6. DFS is the most direct mental model here: recurse or use a stack, passing `depth + 1` to children. BFS works too, but level-order traversal is not required because we only need per-leaf depth checks, not full level aggregation.

7. Edge cases fall out naturally:
   - empty tree → `true`
   - single node → one leaf at depth `0`, so `true`
   - skewed tree → still valid if there is only one leaf

This is a classic “tree traversal with a remembered invariant” problem.

## 🧩 Algorithm Walkthrough
1. **Choose the pattern: Tree Traversal with State Propagation.**  
   The right abstraction is DFS or BFS with explicit depth tracking. We are not computing subtree properties bottom-up; we are validating a global condition across all leaves.

2. **Handle the empty tree.**  
   If `root == null`, return `true`. This matches the problem definition and avoids special-case logic later.

3. **Traverse the tree while carrying depth.**  
   Start from `(root, 0)`. For DFS, recurse into `(node.left, depth + 1)` and `(node.right, depth + 1)`. The invariant is: every stack frame or queue entry knows the exact depth of its node.

4. **Detect leaves precisely.**  
   A node is a leaf only when `left == null && right == null`. This matters because nodes with one missing child are not terminal and must not be compared.

5. **Record the first leaf depth.**  
   When the first leaf is encountered, store its depth in a variable such as `leafDepth`. This establishes the expected depth for the rest of the traversal.

6. **Validate every subsequent leaf.**  
   For each later leaf, compare its depth to `leafDepth`. If they differ, return `false` immediately. The maintained invariant becomes: all leaves seen so far share the same depth.

7. **Finish traversal without mismatch.**  
   If traversal completes, no violating leaf exists, so return `true`.

This is correct because every leaf is visited exactly once, and the algorithm rejects on the first counterexample. If no counterexample exists, the uniform-depth property holds globally.

## 📊 Worked Example
Consider `root = [1,2,3,4,null,null,5]`.

| Step | Node | Depth | Leaf? | Recorded `leafDepth` | Result |
|---|---:|---:|---|---:|---|
| 1 | 1 | 0 | No | unset | continue |
| 2 | 2 | 1 | No | unset | continue |
| 3 | 4 | 2 | Yes | set to 2 | continue |
| 4 | 3 | 1 | No | 2 | continue |
| 5 | 5 | 2 or 3 depending on actual structure | Yes | 2 | compare |

Trace logic:
1. Start at root depth `0`.
2. Descend left to node `2`, then to node `4`.
3. Node `4` is the first leaf, so record `leafDepth = 2`.
4. Traverse the right side.
5. When the next leaf is reached, compare its depth to `2`. If it differs, return `false` immediately. That first mismatch is sufficient; no full post-processing is needed.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n` is the number of nodes. Each node is visited once, and leaf comparison is `O(1)`. At `10^6` nodes this is still linear and operationally predictable; at `10^9`, the traversal cost itself dominates and tree materialization becomes the real bottleneck, not the comparison logic.

### Space Complexity
`O(h)` for recursive DFS, where `h` is tree height; worst case `O(n)` for a skewed tree. Iterative BFS uses `O(w)` queue space, where `w` is max width. Space can be traded between stack depth and queue width depending on traversal strategy.

## 💡 Key Takeaways
- If a tree problem asks whether all terminal nodes satisfy the same property, think traversal plus a single remembered reference value.
- When node values are irrelevant and only structure matters, carry metadata like depth during DFS/BFS rather than building derived collections.
- Depth starts at `0` for the root; off-by-one mistakes usually come from incrementing before checking the current node.
- A node with exactly one child is not a leaf; misclassifying it is the most common correctness bug here.
- In production validation code, cheap structural invariants like uniform termination depth catch topology drift early before latency, routing, or scheduling assumptions fail downstream.

## 🚀 Variations & Further Practice
- Check whether a binary tree is **perfect**: every internal node has two children and all leaves share the same depth. Harder because you must validate both branching completeness and leaf alignment.
- Compute the **minimum and maximum leaf depth** and return whether their difference is bounded by `k`. The twist is moving from exact equality to tolerance-based structural validation.
- Extend to an **N-ary tree** or general graph-shaped hierarchy with cycle guards. The harder part is preserving the same invariant while handling arbitrary fan-out and non-tree failure modes.