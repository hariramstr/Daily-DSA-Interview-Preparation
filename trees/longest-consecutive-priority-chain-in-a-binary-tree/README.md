# Longest Consecutive Priority Chain in a Binary Tree

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Dynamic Programming

---

## 🗂 Problem Overview
Given a binary tree, return the length of the longest simple parent-child path where every adjacent pair of node values differs by exactly 1. The path may increase, decrease, or bend at one node by combining an increasing branch with a decreasing branch. It can start and end anywhere in the tree. The challenge is that the optimal path is not necessarily rooted, local, or monotonic in a single direction, so greedy traversal fails.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical state must be validated or optimized across local transitions: workflow engines with priority escalation ladders, compiler IR passes over expression trees, search-ranking feature trees, dependency graphs projected into trees, and policy inheritance systems. At scale, the failure mode is treating each branch independently and missing globally optimal paths that cross an internal node. The useful abstraction is bottom-up aggregation: each subtree exports compact state, and parents combine it in O(1). That is the same move used in distributed query planning, tree-shaped metrics rollups, and lineage analysis, where local summaries must compose without re-scanning descendants.

## 🔍 Problem Statement
You are given the root of a binary tree with `1 <= n <= 100000` nodes. Each node stores an integer value in `[-10^9, 10^9]`. A valid priority chain is a simple path using only parent-child edges such that every adjacent pair differs by exactly `1`. The path may be strictly increasing, strictly decreasing, or switch direction once at some middle node by joining an increasing side and a decreasing side.

Return the maximum number of nodes in any such path.

Examples:

- `root = [5,4,6,3,null,null,7]` → `5`  
  Path: `3 -> 4 -> 5 -> 6 -> 7`

- `root = [8,7,9,6,8,null,10]` → `4`  
  One longest path: `6 -> 7 -> 8 -> 9`

The key constraint is `O(n)` time for up to `100000` nodes, which rules out recomputing path lengths from every node or exploring arbitrary path combinations.

## 🪜 How to Solve This
1. Read the problem → the path is not required to start at the root, so this is not a standard root-to-leaf DFS.
2. Notice the path can go **down one side and up through a node and down the other side** → the answer may be formed by combining information from both children at a parent.
3. For any node, ask: what is the longest consecutive path starting here and going downward if values are:
   - increasing by 1
   - decreasing by 1
4. That suggests a tree DP state with two numbers per node: `inc` and `dec`.
5. Recurse into children first → each child already knows its best downward increasing/decreasing chains.
6. Compare child value to parent value:
   - child = parent + 1 → parent can extend an increasing chain through that child
   - child = parent - 1 → parent can extend a decreasing chain through that child
7. After processing both children, combine the best increasing and decreasing chains at the current node. That gives a path shaped like `decreasing ... node ... increasing`, or the reverse orientation.
8. Track a global maximum while returning only local downward state upward.

Once you see “best path may pass through a node” plus “adjacent relation is local,” bottom-up DFS with two-state DP is the natural fit.

## 🧩 Algorithm Walkthrough
1. **Use Tree Dynamic Programming via post-order DFS.**  
   The pattern is **Depth-First Search + bottom-up DP on trees**. Post-order is required because a node’s state depends on completed child states.

2. **Define the per-node state.**  
   For each node, compute:
   - `inc`: longest downward path starting at this node where each next node is `+1`
   - `dec`: longest downward path starting at this node where each next node is `-1`  
   Initialize both to `1`, because the node alone is a valid chain.

3. **Process the left child.**  
   Recursively get `(leftInc, leftDec)`.  
   If `left.val == node.val + 1`, then `inc = max(inc, 1 + leftInc)`.  
   If `left.val == node.val - 1`, then `dec = max(dec, 1 + leftDec)`.  
   This preserves the invariant that `inc` and `dec` represent the best single-branch downward chains from `node`.

4. **Process the right child the same way.**  
   Each child can improve either `inc` or `dec`, but not both for the same relation check.

5. **Combine at the current node.**  
   A valid path through `node` can join one decreasing side and one increasing side, so candidate length is `inc + dec - 1`.  
   Subtract `1` because `node` is counted in both chains.

6. **Update the global answer.**  
   This is correct because every simple path has a unique highest turning point or is purely monotonic, and that node will evaluate the full path when its subtree states are available.

7. **Return `(inc, dec)` upward.**  
   Parents only need the best downward chains; the global maximum handles cross-node combinations.

## 📊 Worked Example
Example: `root = [5,4,6,3,null,null,7]`

Trace in post-order:

| Node | Child relation used | inc | dec | best global |
|---|---|---:|---:|---:|
| 3 | none | 1 | 1 | 1 |
| 4 | `3 = 4 - 1` → extend `dec` | 1 | 2 | 2 |
| 7 | none | 1 | 1 | 2 |
| 6 | `7 = 6 + 1` → extend `inc` | 2 | 1 | 2 |
| 5 | `6 = 5 + 1`, `4 = 5 - 1` | 3 | 3 | 5 |

Interpretation:

1. Node `4` can form decreasing chain `4 -> 3`, so `dec = 2`.
2. Node `6` can form increasing chain `6 -> 7`, so `inc = 2`.
3. At node `5`, left child extends `dec`, right child extends `inc`.
4. Combine them: `inc + dec - 1 = 3 + 3 - 1 = 5`.
5. Final path is `3 -> 4 -> 5 -> 6 -> 7`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each node is visited once, and each visit performs constant work: inspect up to two children, update two DP values, and refresh the global maximum. At `10^6` nodes this remains linear and practical; at `10^9`, runtime is dominated by raw traversal cost and memory/system limits rather than algorithmic overhead.

### Space Complexity
`O(h)` auxiliary space for recursion, where `h` is tree height; worst case `O(n)` for a skewed tree, `O(log n)` for a balanced tree. The DP state itself is constant per stack frame. An iterative post-order traversal can remove recursion-depth risk at the cost of explicit stack management.

## 💡 Key Takeaways
- If a tree path can start anywhere and may pass through an internal node, expect bottom-up tree DP rather than root-anchored traversal.
- If the validity rule depends only on adjacent nodes, summarize each subtree with compact local state that parents can compose in O(1).
- The returned state should represent only downward single-branch chains; the cross-branch answer belongs in a separate global maximum.
- The combine step is `inc + dec - 1`, not `inc + dec`; forgetting the shared pivot node is the classic off-by-one bug.
- The production lesson is to design hierarchical algorithms around composable summaries: local invariants scale, repeated global recomputation does not.

## 🚀 Variations & Further Practice
- **N-ary tree version:** same idea, but each node must scan many children and choose the best contributors to increasing and decreasing chains without violating simple-path constraints.
- **Arbitrary graph version:** consecutive paths in an undirected graph introduce cycles, so tree DP no longer works directly; you need cycle handling and the problem can become substantially harder.
- **Weighted consecutive chain:** maximize total edge or node weight instead of length, which changes the DP from pure length aggregation to score-based composition with negative-weight edge cases.