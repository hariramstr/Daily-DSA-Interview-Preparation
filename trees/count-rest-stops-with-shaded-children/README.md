# Count Rest Stops With Shaded Children

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Binary Tree

---

## 🗂 Problem Overview
Given the root of a binary tree whose node values are `0` or `1`, count how many nodes have both a left child and a right child, with both children valued `1`. The current node’s own value is irrelevant. The output is a single integer count. The only real constraint is structural: you must inspect parent-child relationships across the whole tree without counting nodes that are missing either child.

## 🌍 Engineering Impact
This pattern shows up anywhere decisions depend on local topology rather than a node’s own payload: validating AST shapes in compilers, detecting fully populated branches in search indexes, checking replication health in service dependency trees, or evaluating rule satisfaction in hierarchical policy engines. At scale, the important design choice is traversal strategy: single-pass tree scans keep latency predictable and memory bounded. Without that discipline, teams drift into repeated subtree checks, ad hoc recursion, or stateful walkers that are harder to reason about, test, and parallelize. The broader lesson is to encode structural predicates as local invariants evaluated during traversal.

## 🔍 Problem Statement
You are given the root of a binary tree with `0 <= n <= 1000` nodes. Each node stores either `0` or `1`, where `1` means shaded and `0` means not shaded.

A node is considered a comfortable rest stop if:

- it has a left child,
- it has a right child,
- `left.val == 1`,
- `right.val == 1`.

The node’s own value does not affect the result. Return the total number of such nodes.

Examples:

- `root = [0,1,1,1,0,1,1]` → `2`
- `root = [1,1,null,1,1]` → `1`

Edge cases matter:

- empty tree → `0`
- leaf nodes can never count
- nodes with exactly one child do not count, even if that child is shaded

Because every node may need inspection and the tree is not guaranteed balanced, the natural choice is a full traversal in linear time.

## 🪜 How to Solve This
1. Read the condition carefully → the property is about a node’s **children**, not the node itself.
2. That immediately suggests a tree traversal → every node is a candidate parent, so we need to visit all of them once.
3. At each node, ask one local question: does it have both children, and are both child values `1`?
4. If yes, increment the answer. Regardless of the result, continue traversing both subtrees.
5. Since the condition is purely local, there is no need for memoization, subtree aggregation, or backtracking state.
6. DFS is the simplest fit:
   - recursive DFS is shortest and clear for `n <= 1000`
   - iterative DFS or BFS works equally well if you want explicit stack/queue control
7. The key realization is that this is not a “path” problem or a “subtree summary” problem. It is a **single-pass structural predicate check** over all nodes.

Once you see that, the implementation becomes a straightforward traversal with one conditional per node.

## 🧩 Algorithm Walkthrough
1. **Choose the pattern: Depth-First Search over a binary tree.**  
   DFS is the right abstraction because every node must be evaluated exactly once, and the predicate depends only on immediate children. No ordering beyond full coverage is required.

2. **Handle the base case.**  
   If the current node is `null`, return `0` for that branch. This preserves the invariant that each recursive call returns the number of comfortable nodes in its subtree.

3. **Evaluate the current node locally.**  
   Check whether `node.left != null` and `node.right != null`. If either child is missing, the node cannot qualify. If both exist, test `node.left.val == 1 && node.right.val == 1`. If true, contribute `1`; otherwise contribute `0`.

4. **Recurse into both subtrees.**  
   Compute the count from the left subtree and the right subtree independently. This is correct because whether a node is comfortable does not affect the classification of any descendant.

5. **Combine results.**  
   Return `current + leftCount + rightCount`. The invariant is: after processing a node, the returned value equals the number of comfortable rest stops in the entire subtree rooted at that node.

6. **Why this is optimal.**  
   Any correct solution must inspect each node at least once, because an unvisited node could itself be a qualifying parent. DFS achieves that lower bound with minimal logic and bounded auxiliary state proportional to tree height.

## 📊 Worked Example
Example: `root = [0,1,1,1,0,1,1]`

Traverse with DFS and count nodes whose two children both equal `1`.

| Step | Node Val | Left Child | Right Child | Comfortable? | Running Count |
|------|----------|------------|-------------|--------------|---------------|
| 1 | 0 | 1 | 1 | Yes | 1 |
| 2 | 1 (left of root) | 1 | 0 | No | 1 |
| 3 | 1 (leaf) | null | null | No | 1 |
| 4 | 0 (leaf) | null | null | No | 1 |
| 5 | 1 (right of root) | 1 | 1 | Yes | 2 |
| 6 | 1 (leaf) | null | null | No | 2 |
| 7 | 1 (leaf) | null | null | No | 2 |

Final answer: `2`.

The useful mental model is that every node is treated as a potential parent, and the decision is made using only its immediate children.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n` is the number of nodes. Each node is visited exactly once, and the work per visit is constant: a few null checks and value comparisons. At `10^6` nodes this is still operationally linear; at `10^9`, traversal cost dominates and tree representation, memory locality, and distributed partitioning become the real bottlenecks.

### Space Complexity
`O(h)` for recursive DFS, where `h` is tree height, due to the call stack. In a balanced tree this is `O(log n)`; in a skewed tree it becomes `O(n)`. Iterative DFS or BFS shifts that space to an explicit stack or queue rather than eliminating it.

## 💡 Key Takeaways
- If the condition is defined by a node’s immediate children, think single-pass tree traversal before considering any heavier subtree machinery.
- When every node is a potential parent candidate and no global ordering matters, DFS or BFS is usually the simplest correct abstraction.
- Do not check the current node’s value; only the left and right child values determine whether it counts.
- Do not count nodes with exactly one child, even if that child is shaded; the predicate requires both children to exist.
- In production code, local structural predicates are best evaluated during traversal, not via repeated subtree scans, because that keeps correctness obvious and cost linear.

## 🚀 Variations & Further Practice
- Count nodes where both children are shaded **and** the entire subtree contains at least `k` shaded nodes; this adds subtree aggregation on top of the local predicate.
- Generalize from binary trees to N-ary trees and count nodes with at least two shaded children; the traversal stays linear, but the predicate becomes degree-based rather than fixed-arity.
- Return the list of qualifying nodes grouped by depth; this combines traversal with level tracking and changes the output shape from scalar aggregation to indexed collection.