# Find the Longest Consecutive Badge Path in a Binary Tree

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Binary Tree

---

## 🗂 Problem Overview
Given the root of a binary tree, return the length of the longest downward path where each child value is exactly parent value + 1. The path can start anywhere, must move only from parent to child, and cannot skip nodes or change direction. The challenge is that the best path is not necessarily rooted at the tree’s root, so a local decision at one node must still preserve enough state to compute a global maximum in one pass.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical state must be validated or scored under strict parent→child progression rules: workflow engines, IAM policy inheritance, compiler AST validation, event-causality chains, and lineage tracking in streaming systems. At scale, the key issue is avoiding recomputation across overlapping subtrees. A naive restart-from-every-node approach degrades badly on deep or skewed trees and becomes operationally expensive in services that evaluate millions of hierarchical objects per minute. A single-pass DFS with local state propagation gives predictable linear cost, bounded memory by tree height, and a clean mental model for incremental validation over recursive structures.

## 🔍 Problem Statement
You are given a binary tree with `0` to `100000` nodes. Each node contains an integer in `[-10^9, 10^9]`. A valid patrol chain is any downward parent-to-child path such that every next node has value exactly one greater than its parent.

Return the maximum number of nodes in any such path.

Important constraints and edge cases:
- The path may start at any node.
- The path does not need to end at a leaf.
- Only downward movement is allowed.
- An empty tree should return `0`.
- Large input size rules out repeated subtree scans; target `O(n)`.

Examples:

- `root = [5,6,4,7,null,null,5]` → `3`  
  Longest chain: `5 -> 6 -> 7`

- `root = [10,11,9,12,10,null,null,13]` → `4`  
  Longest chain: `10 -> 11 -> 12 -> 13`

The `100000`-node constraint is what forces a linear traversal.

## 🪜 How to Solve This
1. Read the path rule carefully → this is not “any increasing path,” it is specifically `child = parent + 1`, downward only.

2. Notice the path can start anywhere → you cannot anchor the solution at the root and be done. Every node is a potential start.

3. That suggests a tree traversal where each node answers one local question:  
   “What is the longest valid consecutive chain starting from me?”

4. For a node, inspect its children:
   - If `child.val == node.val + 1`, that child can extend the chain.
   - Otherwise, that branch contributes nothing beyond length `1` at the current node.

5. This naturally leads to Depth-First Search with postorder reasoning:
   - First compute answers for children.
   - Then derive the current node’s best starting-chain length from them.

6. While doing that, maintain a global maximum across all nodes, because the best chain may live entirely inside one subtree.

7. Why this works: each edge is evaluated once, each node produces one reusable summary, and no subtree is recomputed. That gives the required `O(n)` behavior.

## 🧩 Algorithm Walkthrough
1. **Use Depth-First Search on the tree**  
   The right abstraction is **tree DFS with postorder dynamic programming**. Each recursive call returns the longest consecutive path length that **starts at the current node** and goes downward. This is the minimal state needed by the parent.

2. **Define the base behavior**  
   If a node is `null`, return `0`. For a real node, initialize its best chain length to `1`, because the node alone is always a valid path.  
   **Invariant:** every node contributes at least a path of length `1`.

3. **Recurse into left and right children first**  
   Compute the child results before processing the current node. This is why postorder is appropriate: the parent’s answer depends on already-computed child summaries.

4. **Check whether each child can extend the chain**  
   For each child:
   - If the child exists and `child.val == node.val + 1`, then the current node can extend through that child.
   - Candidate length becomes `1 + child_chain_length`.
   - Otherwise, ignore that child for extension purposes.  
   **Invariant:** only exact `+1` edges are allowed; no relaxed monotonicity.

5. **Take the best extendable branch**  
   Since the path must remain a single downward chain, you cannot combine left and right children. Choose the maximum valid extension from either side.  
   **Why correct:** the problem asks for one path, not a forked structure.

6. **Update the global maximum**  
   Compare the current node’s computed chain length with the global best seen so far. This ensures paths starting anywhere are considered, not just those connected to the root.

7. **Return the current node’s chain length upward**  
   The parent only needs one number: the best consecutive chain starting here. That keeps the state compact and the traversal linear.

## 📊 Worked Example
Example: `root = [10,11,9,12,10,null,null,13]`

Tree fragments of interest: `10 -> 11 -> 12 -> 13`

| Node | Child results | Extendable children | Chain starting here | Global max |
|---|---:|---|---:|---:|
| 13 | none | none | 1 | 1 |
| 12 | left = 1 | 13 because `13 = 12 + 1` | 2 | 2 |
| 10 (child of 11) | none | none | 1 | 2 |
| 11 | left = 2, right = 1 | 12 because `12 = 11 + 1` | 3 | 3 |
| 9 | none | none | 1 | 3 |
| 10 (root) | left = 3, right = 1 | 11 because `11 = 10 + 1` | 4 | 4 |

The right child `9` does not extend the root because `9 != 11`. The `10` under `11` also breaks that branch because `10 != 12`. Final answer: `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n` is the number of nodes. Each node is visited once, and each parent-child edge is checked a constant number of times. At `10^6` nodes this is still operationally reasonable in a single pass; at `10^9`, the issue is no longer asymptotic efficiency but memory, distribution, and traversal feasibility.

### Space Complexity
`O(h)` auxiliary space from the recursion stack, where `h` is tree height. In a balanced tree, `h = O(log n)`; in a skewed tree, `h = O(n)`. This can be reduced to iterative DFS with an explicit stack, trading simpler code for stack-safety on degenerate trees.

## 💡 Key Takeaways
- If a tree problem asks for the “longest downward path” with a rule checked on each edge, think DFS where each node returns a summary to its parent.
- If the path may start anywhere, expect a local return value plus a separate global maximum rather than a root-anchored answer.
- The return value should be the chain length starting at the current node, not the best anywhere in the subtree; mixing those two states causes incorrect extensions.
- Do not combine left and right child lengths: this is a one-direction parent→child path, not a diameter-style path through a node.
- In production tree processing, the scalable move is to propagate compact per-node summaries upward instead of restarting full scans from every candidate node.

## 🚀 Variations & Further Practice
- **Longest Consecutive Sequence II in a Binary Tree**: allow increasing and decreasing runs that can join through a node; harder because you must track two directional states and combine them safely.
- **Longest Univalue Path**: same tree-DP shape, but the edge condition is equality instead of `+1`; the twist is measuring edges vs nodes and combining branches through a node.
- **N-ary tree consecutive path**: extend the same idea beyond binary trees; harder because branching factor is unbounded and implementation must stay linear without hidden per-node overhead.