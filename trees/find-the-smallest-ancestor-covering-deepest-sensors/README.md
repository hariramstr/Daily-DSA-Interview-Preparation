# Find the Smallest Ancestor Covering Deepest Sensors

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Binary Tree

---

## 🗂 Problem Overview
Given the root of a binary tree, return the value of the lowest node whose subtree contains every leaf at the tree’s maximum depth. If exactly one deepest leaf exists, that leaf is the answer. If deepest leaves are split across branches, the answer is their lowest common ancestor. The challenge is scale: with up to 100,000 nodes and potentially skewed structure, repeated subtree scans or recomputing depths is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a hierarchy must be reduced to the minimal scope covering all deepest active descendants: fault-domain localization in service dependency trees, ownership rollups in org/resource hierarchies, compiler AST analysis, and distributed tracing span aggregation. At scale, the wrong approach repeatedly traverses large subtrees, turning a linear tree walk into quadratic behavior on skewed inputs. The right abstraction computes local summaries bottom-up and composes them once, which is exactly how production systems stay predictable under fan-out, imbalance, and bursty topology changes.

## 🔍 Problem Statement
You are given a binary tree with `1 <= n <= 100000` nodes. Each node has a unique integer value in `[1, 10^9]`. A leaf is a node with no children. Among all leaves, consider only those at the maximum depth from the root. Return the value of the lowest node whose subtree contains all such deepest leaves.

This is equivalent to finding the lowest common ancestor of all deepest leaves, but the tree is not necessarily balanced and may be highly skewed. That constraint rules out brute-force strategies that repeatedly compute subtree depths or rescan descendants.

Examples:

- `root = [7,3,11,1,5,null,13,null,null,4,6]` → `5`
- `root = [10,6,15,3,8,null,20,null,4]` → `4`

`null` in level-order input means the child is missing. A single-node tree returns that node’s value.

## 🪜 How to Solve This
1. Read the problem → the answer depends only on the deepest leaves, not all leaves.
2. If there is one deepest leaf, return it; if there are several, return their lowest shared ancestor.
3. That suggests a bottom-up tree computation: each subtree should report two things:
   - how deep its deepest leaf is
   - which node is the smallest subtree covering all leaves at that depth
4. For a leaf, the answer is trivial: depth `0`, candidate is the leaf itself.
5. For an internal node:
   - if left depth > right depth, the deepest leaves are entirely in the left subtree
   - if right depth > left depth, they are entirely in the right subtree
   - if equal, both sides contain deepest leaves, so the current node becomes the minimal covering ancestor
6. This works because each node only needs summaries from its children, not the full descendant set.
7. That gives a single DFS with constant work per node, which is the right shape for `n = 100000`.

## 🧩 Algorithm Walkthrough
1. **Use post-order DFS (bottom-up tree DP).**  
   This is the right abstraction because each node’s result depends on completed results from its children. Pre-order cannot decide correctly without extra state or revisits.

2. **Define the return value for each subtree as `(depth, answerNode)`.**  
   `depth` means the maximum distance from this node down to any leaf in its subtree. `answerNode` is the root of the smallest subtree covering all leaves at that maximum depth.  
   Invariant: every DFS call returns a complete summary for exactly one subtree.

3. **Handle the null base case.**  
   Return a sentinel depth such as `-1` and no node. This makes a leaf compute naturally: both children return `-1`, so the leaf’s depth becomes `0`.

4. **Recurse into left and right children.**  
   Let `(ld, ln)` and `(rd, rn)` be their summaries. At this point, both subtrees have already solved the same problem locally.

5. **Compare child depths.**  
   - If `ld > rd`, all deepest leaves in this subtree lie on the left. Return `(ld + 1, ln)`.  
   - If `rd > ld`, return `(rd + 1, rn)`.  
   - If `ld == rd`, both sides contribute deepest leaves at the same depth, so the current node is their lowest covering ancestor. Return `(ld + 1, current)`.

6. **Finish at the root.**  
   The root’s `answerNode` is the global solution. Return its value.

This is a classic **post-order DFS / tree dynamic programming** pattern: propagate compact summaries upward, merge locally, never revisit work.

## 📊 Worked Example
Example: `root = [7,3,11,1,5,null,13,null,null,4,6]`

| Node | Left result | Right result | Decision | Return |
|---|---|---|---|---|
| 4 | `(-1,null)` | `(-1,null)` | leaf | `(0,4)` |
| 6 | `(-1,null)` | `(-1,null)` | leaf | `(0,6)` |
| 5 | `(0,4)` | `(0,6)` | equal depths → current node covers both | `(1,5)` |
| 1 | `(-1,null)` | `(-1,null)` | leaf | `(0,1)` |
| 3 | `(0,1)` | `(1,5)` | right deeper | `(2,5)` |
| 13 | `(-1,null)` | `(-1,null)` | leaf | `(0,13)` |
| 11 | `(-1,null)` | `(0,13)` | right deeper | `(1,13)` |
| 7 | `(2,5)` | `(1,13)` | left deeper | `(3,5)` |

Final answer: `5`.  
The deepest leaves are `4` and `6`, both under node `5`, so that subtree is the smallest valid cover.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` because each node is visited exactly once and does constant work: compare two depths and choose one candidate node. At `10^6` nodes this is still linear and operationally reasonable; at `10^9`, even linear traversal becomes infrastructure-bound, so asymptotically better is impossible but distribution/streaming concerns dominate.

### Space Complexity
`O(h)` for recursion stack, where `h` is tree height. In a balanced tree this is `O(log n)`; in a skewed tree it becomes `O(n)`. The dominant space owner is the DFS call stack. An iterative post-order traversal can avoid recursion-depth risk at the cost of more explicit state management.

## 💡 Key Takeaways
- If a tree problem asks for the “smallest subtree containing all deepest/lowest/farthest descendants,” think bottom-up DFS with a summary per subtree.
- When the answer can shift from a descendant to the current node based on child symmetry, that is a strong signal for post-order tree DP rather than repeated LCA queries.
- Be precise about depth semantics: using `null -> -1` makes leaves evaluate to depth `0` cleanly; mixing node-count and edge-count conventions causes subtle bugs.
- On equal child depths, the current node is the answer for that subtree; returning either child instead is the canonical correctness bug.
- The production lesson is to propagate compact summaries upward once instead of rescanning hierarchical state repeatedly; that is how you keep tree-shaped computations linear and predictable.

## 🚀 Variations & Further Practice
- Return the actual subtree root node, not just its value, and support repeated queries after point updates; the harder part is maintaining deepest-leaf summaries incrementally.
- Generalize from binary trees to arbitrary `k`-ary trees; the conceptual twist is merging many child summaries while preserving the same invariant.
- Find the smallest subtree containing all leaves at depth at least `D`; this is harder because the target set is threshold-based, not just the single deepest frontier.