# Maximum Delay Gap Between Incident Reports in a Tree

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Binary Tree

---

## 🗂 Problem Overview
Given a binary tree of integer timestamps, compute the largest value of `descendant.val - ancestor.val` where the ancestor lies on the same root-to-node path. The output is a single integer, with `0` for a single-node tree. The non-trivial part is the ancestor constraint: this is not a global max-minus-min problem across the tree. With up to `10^5` nodes, the solution must evaluate path-local history in linear time.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical state evolves over time and only lineage-local comparisons are valid: incident propagation trees, distributed trace spans, workflow DAGs constrained to parent-child inheritance, compiler scope chains, and filesystem or org-chart policy evaluation. At scale, the mistake is usually flattening the structure and comparing unrelated nodes, which produces fast but wrong answers. The right approach carries path state during traversal, enabling single-pass evaluation without materializing all ancestor-descendant pairs. That matters when trees are large, streamed, or reconstructed from event logs where quadratic ancestry checks are operationally unacceptable.

## 🔍 Problem Statement
You are given the root of a binary tree. Each node contains an integer timestamp `val`, plus `left` and `right` child pointers. For any valid pair `(A, B)` where `A` is an ancestor of `B`, define the delay gap as `B.val - A.val`. Return the maximum such gap across the entire tree.

A valid solution must respect the ancestor-descendant relationship on the same path. Comparing arbitrary nodes in different branches is invalid.

Constraints:

- `1 <= number of nodes <= 10^5`
- `0 <= Node.val <= 10^9`
- The tree is a valid binary tree
- Expected time complexity: `O(n)`

Examples:

- `root = [8,3,10,1,6,null,14,null,null,4,7,13]` → `6`
- `root = [5,2,9,1,4,7,12]` → `7`

The key constraint is the tree size: enumerating all ancestor-descendant pairs is too expensive, so the algorithm must aggregate exactly the path information needed during traversal.

## 🪜 How to Solve This
1. Read the requirement carefully → the descendant can only be compared with its own ancestors, not with any smaller value elsewhere in the tree.

2. For a fixed node, what ancestor gives the largest `node.val - ancestor.val`?  
   → The smallest ancestor value seen on that root-to-node path.

3. That observation removes the need to remember every ancestor.  
   → You only need one piece of path state: `minAncestorSoFar`.

4. Tree traversal naturally exposes root-to-node paths.  
   → Depth-first search is the right fit because it carries path-local state down the recursion or stack.

5. At each node:
   - compute `node.val - minAncestorSoFar`
   - update the global answer
   - update the path minimum before visiting children

6. Why this works: every valid pair is considered exactly when visiting the descendant, and the best ancestor for that descendant is the minimum value already seen on its path.

7. This yields a linear scan of the tree with no pairwise comparisons, which is exactly what the `10^5` node constraint demands.

## 🧩 Algorithm Walkthrough
1. **Use Depth-First Search with path state.**  
   The pattern here is **DFS with propagated invariant**. As we descend the tree, we carry the minimum timestamp seen from the root to the current node’s parent. This is the only ancestor information needed to maximize `current.val - ancestor.val`.

2. **Initialize traversal from the root.**  
   Start with `minSoFar = root.val` and `best = 0`. For the root itself, there is no ancestor, so it contributes no gap.

3. **Process each node on entry.**  
   Compute `currentGap = node.val - minSoFar`. This is the best possible gap ending at this node because any larger ancestor value would only reduce the difference. Update `best = max(best, currentGap)`.

4. **Refresh the invariant before exploring children.**  
   Set `nextMin = min(minSoFar, node.val)`. This maintains the invariant: for every recursive call, `nextMin` equals the minimum value on that exact root-to-node path.

5. **Recurse into left and right children independently.**  
   Each subtree receives the correct path minimum for its branch. No cross-branch state should leak, because sibling nodes are not ancestors of one another.

6. **Return the maximum found anywhere in the tree.**  
   Correctness follows because every descendant is evaluated once against the minimum ancestor on its path, which dominates all other valid ancestors for that descendant.

7. **Implementation note for production-scale inputs.**  
   With `10^5` nodes, recursive DFS may overflow the call stack in skewed trees depending on language/runtime. An explicit stack preserves the same invariant and asymptotic behavior.

## 📊 Worked Example
Example: `root = [5,2,9,1,4,7,12]`

Track `(node, minSoFar before node, gap, best after node)`:

| Node | minSoFar | gap = node.val - minSoFar | best |
|------|----------|----------------------------|------|
| 5    | 5        | 0                          | 0    |
| 2    | 5        | -3                         | 0    |
| 1    | 2        | -1                         | 0    |
| 4    | 2        | 2                          | 2    |
| 9    | 5        | 4                          | 4    |
| 7    | 5        | 2                          | 4    |
| 12   | 5        | 7                          | 7    |

Trace:
1. Start at `5`; path minimum is `5`.
2. Left branch lowers the path minimum to `2`, then `1`, but no larger gap appears than `4 - 2 = 2`.
3. Right branch keeps minimum `5`.
4. At `12`, the best valid ancestor is still `5`, producing `12 - 5 = 7`.
5. Final answer: `7`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n` is the number of nodes. Each node is visited exactly once, and each visit performs constant-time work: one subtraction, a few min/max updates, and child traversal setup. At `10^6` nodes this remains practical; at `10^9`, traversal cost alone becomes the bottleneck regardless of algorithmic optimality.

### Space Complexity
`O(h)` auxiliary space, where `h` is tree height, from recursion stack or an explicit DFS stack. In the worst case of a skewed tree, `h = n`. It cannot be reduced below path depth without changing traversal mechanics; iterative DFS avoids call-stack risk but not asymptotic space.

## 💡 Key Takeaways
- If a tree problem asks for a value involving a node and “any ancestor,” look for a path-aggregated statistic rather than storing all ancestors.
- When the best comparison partner for a node is “the smallest/largest seen so far on the path,” DFS with propagated state is usually the right abstraction.
- Do not compare nodes across branches; the ancestor relation is structural, not value-based, and invalid cross-branch comparisons are the easiest way to get a plausible but wrong answer.
- For the root, there is no ancestor, so initialize the answer to `0` and avoid inventing a synthetic gap that pollutes the result.
- In production code, carrying only the minimal sufficient path state is the difference between a linear streaming computation and an unscalable pairwise ancestry check.

## 🚀 Variations & Further Practice
- Return the maximum absolute ancestor-descendant difference instead of only `descendant - ancestor`; now you must track both path minimum and path maximum.
- Generalize from binary trees to arbitrary rooted trees or DAGs with parent constraints; the twist is preserving lineage-local state without assuming only two children.
- Compute the best ancestor-descendant pair itself, not just the gap; this adds state reconstruction and tie-handling on top of the same traversal invariant.