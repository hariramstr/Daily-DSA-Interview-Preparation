# Mirror Checkpoints in a Binary Tree

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Binary Tree

---

## 🗂 Problem Overview
Given the root of a binary tree, count how many nodes have both a left and right child whose values are equal. The output is a single integer: the number of such mirror checkpoints. The challenge is not the comparison itself, but traversing the tree correctly while handling missing children and empty trees. Since each node only depends on its immediate children, the optimal solution checks every node exactly once.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical state must be validated or summarized from local structure rather than full subtree equivalence. Examples include AST validation in compilers, policy-tree evaluation in authorization systems, decision-tree diagnostics in ML serving, and topology checks in network orchestration graphs. At scale, the key architectural point is to compute local predicates during a single traversal instead of repeatedly re-walking structure. Without that discipline, tree-shaped data pipelines accumulate avoidable latency, cache misses, and complexity. A linear pass enables predictable performance, composable visitors, and straightforward observability for structural health checks.

## 🔍 Problem Statement
You are given the root of a binary tree. A node is a **mirror checkpoint** if:

- it has a left child,
- it has a right child,
- and the two child values are equal.

Only the node’s immediate children matter. You do **not** compare deeper descendants or entire subtrees. Nodes with one child or no children never count.

Return the total number of mirror checkpoints in the tree.

**Constraints:**
- Number of nodes: `0` to `1000`
- Node values: `-1000` to `1000`
- The tree may be empty

**Examples:**

- `root = [5,3,3,1,2,2,1]` → `1`
- `root = [4,7,7,6,6,null,6]` → `2`

The algorithmic driver is simple but important: every node can be evaluated independently from local information, so a full traversal with constant work per node is the right target.

## 🪜 How to Solve This
1. Read the condition carefully → this is a **local property**, not a subtree-comparison problem. That immediately rules out anything involving structural symmetry checks.

2. Ask what information is needed for one node → only:
   - does it have a left child?
   - does it have a right child?
   - are `left.val` and `right.val` equal?

3. Since each node can be decided independently, the job becomes: **visit every node once and accumulate a count**.

4. Tree traversal is the natural tool. DFS is the simplest fit here because:
   - it is easy to express recursively,
   - each visit does O(1) work,
   - no ordering constraints exist.

5. At each node:
   - if the node is `null`, stop;
   - if both children exist and their values match, increment the answer;
   - continue into left and right children.

6. This yields linear time because no node is revisited, and correctness follows from exhaustive traversal plus a direct implementation of the predicate.

Once you notice the condition is purely local, the solution is almost mechanical.

## 🧩 Algorithm Walkthrough
1. **Use Depth-First Search (DFS)** to traverse the binary tree.  
   This is the right abstraction because the problem asks for a property evaluated independently at each node, and DFS gives complete coverage with minimal control logic.

2. **Start from the root and handle the empty-tree case.**  
   If `root` is `null`, the answer is `0`. This is correct because there are no nodes to evaluate.  
   **Invariant:** before processing a node, all previously visited nodes have been counted correctly.

3. **At each node, inspect only immediate children.**  
   Check whether `node.left != null` and `node.right != null`. If either is missing, the node cannot qualify. If both exist, compare `node.left.val` and `node.right.val`.

4. **Increment the counter when the predicate holds.**  
   If the child values are equal, add `1` to the running total. This is correct because the problem definition depends only on those two values, with no deeper structural requirements.  
   **Invariant:** the counter always equals the number of qualifying nodes in the already visited portion of the tree.

5. **Recurse into both subtrees.**  
   Visit `node.left` and `node.right` regardless of whether the current node matched. A node’s qualification does not affect its descendants’ qualification.

6. **Return the accumulated count after traversal completes.**  
   Because every node is visited once and evaluated exactly once, the final total is complete and non-duplicated.

This is a textbook **tree DFS with local predicate counting** pattern: traverse, test, accumulate.

## 📊 Worked Example
Consider `root = [4,7,7,6,6,null,6]`.

| Step | Current Node | Left Child | Right Child | Match? | Running Count |
|---|---:|---:|---:|---|---:|
| 1 | 4 | 7 | 7 | Yes | 1 |
| 2 | 7 (left of root) | 6 | 6 | Yes | 2 |
| 3 | 6 | null | null | No | 2 |
| 4 | 6 | null | null | No | 2 |
| 5 | 7 (right of root) | null | 6 | No | 2 |
| 6 | 6 | null | null | No | 2 |

Trace summary:
1. Start at root `4`; both children exist and are equal, so count becomes `1`.
2. Traverse left subtree; node `7` also has children `6` and `6`, so count becomes `2`.
3. Leaf nodes do not qualify because they lack two children.
4. The right `7` has only one child, so it does not count.

Final answer: `2`.

## ⏱ Complexity Analysis
### Time Complexity
The runtime is **O(n)**, where `n` is the number of nodes, because each node is visited exactly once and evaluated with constant-time checks. At `10^6` nodes this remains practical as a single linear pass; at `10^9`, the asymptotics are still optimal, but memory layout and traversal mechanics dominate feasibility.

### Space Complexity
The auxiliary space is **O(h)** for the DFS call stack, where `h` is the tree height. In the worst case of a skewed tree, `h = n`; in a balanced tree, `h = log n`. An iterative traversal can avoid recursion depth risk at the cost of an explicit stack.

## 💡 Key Takeaways
- If a tree problem asks about a property defined only by a node and its immediate children, think **single-pass DFS with local checks**, not subtree comparison.
- When the output is a count of nodes satisfying a predicate, the standard pattern is **traverse all nodes and accumulate** in O(n).
- Do not confuse equal child values with structural symmetry; this problem ignores grandchildren entirely.
- A node with only one child never qualifies, even if that child’s value matches something elsewhere in the tree.
- In production tree-processing systems, pushing local validation into a single traversal keeps logic composable and prevents repeated structural scans.

## 🚀 Variations & Further Practice
- Count nodes whose **left and right subtrees are structurally identical** rather than just having equal child values; the twist is subtree hashing or recursive equivalence, not local inspection.
- Return all mirror checkpoint nodes by reference or path, not just the count; the twist is preserving traversal metadata while maintaining linear time.
- Generalize from binary trees to **n-ary trees**, counting nodes with at least two children sharing the same value; the twist is local frequency counting instead of fixed-position comparison.