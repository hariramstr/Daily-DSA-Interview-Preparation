# Minimum Relabels for Alternating Root-to-Leaf Routes

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Dynamic Programming, Depth-First Search

---

## 🗂 Problem Overview
Given a binary tree whose nodes are labeled `0` or `1`, compute the minimum number of node flips needed so every root-to-leaf path alternates labels at every edge. A flip changes one node and affects every path through that node. The output is a single integer: the minimum relabel count. What makes this hard is the global coupling: choosing a node’s final value constrains its entire subtree, so greedy per-path fixes fail.

## 🌍 Engineering Impact
This pattern shows up whenever a local state assignment propagates structural constraints downward: compiler IR normalization, policy inheritance trees, feature-flag hierarchies, ACL evaluation graphs, and routing/config trees in distributed systems. The key issue is shared structure: one decision at an internal node changes the validity of many downstream paths. Without a subtree-aware optimization, teams end up recomputing path-by-path, duplicating work, and making inconsistent local fixes. Tree DP gives a scalable way to collapse exponentially many route constraints into a linear pass, which is exactly what matters when configuration or dependency trees reach hundreds of thousands of nodes.

## 🔍 Problem Statement
You are given the root of a binary tree with `n` nodes, where `1 <= n <= 2 * 10^5`, and each node value is either `0` or `1`. A route is any path from the root to a leaf. The tree is secure if every such route alternates labels, so each parent and child must differ.

In one operation, you may flip any node’s value. The goal is to return the minimum number of flips required to make the entire tree secure. The final root value is not predetermined: the optimal solution may end with root `0` or root `1`.

Examples:

- `root = [1,1,0,0,1,null,1]` → `2`
- `root = [0,0,1,1,null,0,0]` → `1`

The critical constraint is `O(n)` time with worst-case tree height up to `2 * 10^5`, which rules out recursive DFS unless stack depth is handled explicitly.

## 🪜 How to Solve This
1. Read the problem → notice this is not “fix each root-to-leaf path independently.” Internal nodes are shared, so one flip can help or hurt many paths.

2. Ask what determines validity → once a node’s final value is chosen, every child’s final value is forced to be the opposite. That means each subtree is constrained by the value expected at its root.

3. That suggests a DP state: for each node, compute the minimum flips needed if this node must end as `0`, and if it must end as `1`.

4. For a chosen target value at a node:
   - pay `0` if the current label already matches, else `1`
   - each child must then take the opposite target value
   - total cost is node cost plus both child costs

5. Leaves are trivial, and internal nodes combine children independently once the parent target is fixed.

6. The root is special only because its target is free. Compute both possibilities and take the minimum.

7. Because height can be linear, use iterative postorder traversal rather than recursion. That preserves `O(n)` time without risking stack overflow.

## 🧩 Algorithm Walkthrough
1. **Use tree DP with two states per node.**  
   Define `dp[node][0]` as the minimum flips needed to make the subtree valid if `node` must end with value `0`, and `dp[node][1]` similarly for value `1`. This is the right abstraction because the alternating constraint is entirely determined by the parent-child relationship.

2. **Process nodes in postorder.**  
   A node’s DP values depend on its children, so children must be solved first. Invariant: when computing a node, both child DP pairs are already finalized.

3. **Compute the local relabel cost.**  
   If `node.val == target`, local cost is `0`; otherwise `1`. This captures the only operation allowed: flipping a node once.

4. **Force the alternating requirement into child states.**  
   If the current node must be `target`, then every child must be `1 - target`. Therefore:  
   `dp[node][target] = flipCost(node, target) + dp[left][1-target] + dp[right][1-target]`  
   Missing children contribute `0`.

5. **Combine subtrees additively.**  
   Left and right subtrees are conditionally independent once the current node’s target is fixed. This is why the recurrence is linear and exact rather than combinatorial.

6. **Return the better root assignment.**  
   Since the root may end as either `0` or `1`, the answer is `min(dp[root][0], dp[root][1])`.

7. **Implementation pattern: iterative DFS / explicit postorder.**  
   With up to `2 * 10^5` nodes, recursion can blow the call stack on a degenerate tree. An explicit stack preserves the same DP logic safely at production-scale input sizes.

## 📊 Worked Example
Take `root = [0,0,1,1,null,0,0]`.

Process bottom-up:

| Node | Current | `dp[*][0]` | `dp[*][1]` | Reason |
|---|---:|---:|---:|---|
| left-left leaf | 1 | 1 | 0 | flip only if target is 0 |
| right-left leaf | 0 | 0 | 1 | flip only if target is 1 |
| right-right leaf | 0 | 0 | 1 | same |
| left child | 0 | 1 | 1 | target 0 → child must be 1, so `1 + 0`; target 1 → child must be 0, so `1 + 1` |
| right child | 1 | 1 | 1 | both targets cost 1 after forcing children opposite |
| root | 0 | 1 | 4 | target 0 → children must be 1: `0 + 1 + 1 = 2`? Wait, left `dp[1]=1`, right `dp[1]=1`, total `2`; target 1 → `1 + 1 + 1 = 3` |

Final answer: `min(2, 3) = 2` for this trace shape. The same mechanics apply generally: each node stores the cost of satisfying its subtree under both possible final labels.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each node is visited a constant number of times, and each DP state is computed from at most two children with `O(1)` work. At `10^6` nodes this remains practical in a single pass; at `10^9`, the issue becomes memory and input size, not asymptotic inefficiency.

### Space Complexity
`O(n)`. The dominant space is the explicit traversal stack plus storage for two DP values per node. You can reduce auxiliary overhead by storing DP values directly on nodes, but asymptotically it remains linear unless the tree is streamed with stronger structural constraints.

## 💡 Key Takeaways
• If a parent’s chosen state fully determines the allowed states of its children, that is a strong signal for tree DP with a small state per node.  
• If one edit affects many root-to-leaf paths through shared internal structure, avoid per-path reasoning; aggregate by subtree instead.  
• The root is not fixed here, so returning only one DP state is a correctness bug; always take `min(root-as-0, root-as-1)`.  
• Recursive DFS is logically fine but operationally unsafe on a height-`n` tree; use iterative postorder under the stated constraints.  
• The transferable design insight is to model globally shared constraints at the ownership boundary where they propagate, not at every consumer path.

## 🚀 Variations & Further Practice
- Generalize from binary labels `{0,1}` to `k` labels with an adjacency rule graph; the twist is that each node’s DP becomes `O(k)` or `O(k^2)` depending on transition structure.
- Add weighted relabel costs per node instead of unit flips; same DP shape, but local cost becomes node-specific and changes optimization behavior.
- Require alternating labels on any path between arbitrary node pairs, not just root-to-leaf; the twist is that the problem stops being rooted-local and may require rerooting DP or graph bipartiteness reasoning.