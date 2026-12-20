# Find the Smallest Root Subtree Covering Flagged Devices

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Lowest Common Ancestor

---

## 🗂 Problem Overview
Given a binary tree and a set of flagged node ids, return the id of the deepest node whose subtree contains every flagged node. That node is the root of the smallest connected subtree covering all flagged devices. If one node is flagged, return it; if none are flagged, return `-1`. The challenge is avoiding repeated subtree scans on trees with up to `10^5` nodes, where naive ancestor checks or per-flag traversals become too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must identify the minimal enclosing scope for a set of marked entities. Examples include fault-domain isolation in service dependency trees, compiler ownership resolution in ASTs, shard-level impact analysis in storage hierarchies, and lineage reduction in streaming DAGs represented as trees. At scale, brute-force ancestor enumeration creates latency spikes and poor cache behavior. A single postorder aggregation pass turns the problem into local composition: each subtree reports how many targets it contains, and the merge point becomes explicit. That enables predictable linear performance, simpler reasoning, and easy extension to richer subtree summaries.

## 🔍 Problem Statement
You are given the root of a binary tree with unique integer ids and a list of flagged ids. Return the id of the deepest node whose subtree contains all flagged nodes. Equivalently, find the root of the smallest subtree covering every flagged device. If `flagged` contains exactly one id, return that id. If `flagged` is empty, return `-1`.

Constraints:
- `1 <= n <= 10^5`
- Node ids are unique and in `[1, 10^9]`
- Each node has at most two children
- `0 <= flagged.size() <= n`
- Every flagged id exists in the tree

Examples:

- `root = [10,5,15,2,7,null,20]`, `flagged = [2,7]` → `5`
- `root = [8,3,12,1,6,10,14,null,null,4,7]`, `flagged = [4,7,10]` → `8`

The key constraint is `10^5` nodes: that rules out repeated ancestor-path comparisons or recomputing subtree membership from scratch.

## 🪜 How to Solve This
1. Read the problem → this is not asking for all ancestors or all paths; it asks for the **lowest node that covers a target set**.
2. “Smallest subtree containing all targets” on a tree usually means a **merge point**. Merge points suggest postorder traversal, because children must be processed before deciding what the parent covers.
3. Convert `flagged` into a hash set so membership checks are constant time.
4. Traverse bottom-up. For each node, ask: how many flagged nodes exist in my left subtree, right subtree, and at me?
5. Once a node’s subtree count equals the total number of flagged nodes, its subtree covers everything.
6. But we need the **deepest** such node, not the first arbitrary one. In postorder, children are processed first, so the first node whose subtree count reaches the total and has no deeper qualifying descendant is exactly the answer.
7. Edge cases fall out naturally: no flagged nodes means no covering subtree, so return `-1`; one flagged node means that node’s subtree count alone reaches the total.

The core insight is simple: don’t search for common ancestors explicitly; let subtree counts reveal where all flagged nodes first come together.

## 🧩 Algorithm Walkthrough
1. **Build a flagged-id set**  
   Store all flagged ids in a hash set and let `targetCount = flagged.size()`. This gives `O(1)` membership checks during traversal. If `targetCount == 0`, return `-1` immediately.

2. **Use a postorder DFS pattern**  
   Traverse `left → right → node`. Postorder is the right abstraction because a node can only know whether its subtree covers all flagged nodes after both children have reported their counts.

3. **Return subtree flagged counts upward**  
   For each node, compute:  
   `subtreeCount = leftCount + rightCount + (node.id in flagged ? 1 : 0)`  
   Invariant: when DFS returns from a node, `subtreeCount` equals the exact number of flagged nodes in that subtree.

4. **Capture the deepest covering node**  
   If `subtreeCount == targetCount` and no answer has been recorded yet, record this node. Because traversal is postorder, any deeper qualifying node would have been seen first. Therefore the first recorded node is the deepest subtree root containing all flagged nodes.

5. **Why this is correct**  
   Any valid answer must have all flagged nodes inside its subtree, so its subtree count must equal `targetCount`. Any descendant of the answer fails to contain at least one flagged node outside that descendant, so it cannot also satisfy the condition. The first qualifying node encountered in postorder is therefore exactly the minimal covering subtree root.

6. **Iterative option for production constraints**  
   Recursive DFS is conceptually clean, but a skewed tree of size `10^5` can overflow the call stack in many runtimes. An explicit stack with visited-state markers preserves the same invariant and asymptotic behavior.

## 📊 Worked Example
Example: `root = [8,3,12,1,6,10,14,null,null,4,7]`, `flagged = [4,7,10]`

`targetCount = 3`

| Node | Left Count | Right Count | Self Flagged | Subtree Count | Answer Set? |
|---|---:|---:|---:|---:|---|
| 4  | 0 | 0 | 1 | 1 | No |
| 7  | 0 | 0 | 1 | 1 | No |
| 6  | 1 | 1 | 0 | 2 | No |
| 1  | 0 | 0 | 0 | 0 | No |
| 3  | 0 | 2 | 0 | 2 | No |
| 10 | 0 | 0 | 1 | 1 | No |
| 14 | 0 | 0 | 0 | 0 | No |
| 12 | 1 | 0 | 0 | 1 | No |
| 8  | 2 | 1 | 0 | 3 | Yes |

Trace: flagged nodes `4` and `7` merge at `6`, but `10` is outside that subtree. The first node whose subtree count reaches all three flagged nodes is `8`, so `8` is the smallest root subtree covering every flagged device.

## ⏱ Complexity Analysis
### Time Complexity
`O(n + k)`, where `n` is the number of tree nodes and `k` is the number of flagged ids. Building the flagged set costs `O(k)`, and the DFS visits each node once. At `10^6` nodes this is still practical; at `10^9`, tree materialization itself is the real bottleneck, not the algorithm.

### Space Complexity
`O(k + h)` recursively, where `k` is the flagged set size and `h` is tree height for the call stack. In the worst case of a skewed tree, `h = O(n)`. An iterative postorder avoids recursion risk but still uses `O(n)` stack space in the worst case.

## 💡 Key Takeaways
- If a tree problem asks for the smallest subtree covering a set of nodes, look for a bottom-up aggregation rather than explicit ancestor-path construction.
- “Where do targets from different branches first merge?” is a strong signal for postorder DFS or an LCA-adjacent formulation.
- Returning the node as soon as `subtreeCount == targetCount` only works if traversal is postorder; preorder can select an ancestor too early.
- The empty-target case is easy to miss: there is no meaningful covering subtree, so return `-1` before traversal.
- In production code, subtree summaries are often more scalable than pairwise relationship checks because they compose locally and parallelize cleanly.

## 🚀 Variations & Further Practice
- Return the actual subtree root node, plus the number of non-flagged nodes inside it; the twist is carrying richer aggregate state without losing linear complexity.
- Generalize from a binary tree to an arbitrary rooted tree; the concept is unchanged, but the implementation must aggregate over variable fan-out efficiently.
- Support many online queries with different flagged sets on the same static tree; the harder twist is preprocessing for LCA and set reduction instead of recomputing a full DFS each time.