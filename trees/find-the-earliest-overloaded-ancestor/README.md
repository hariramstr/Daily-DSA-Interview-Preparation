# Find the Earliest Overloaded Ancestor

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Breadth-First Search, Binary Tree

---

## 🗂 Problem Overview
Given a binary tree and a threshold `limit`, compute each node’s root-to-node path sum and return the value of the first node whose path sum is strictly greater than `limit`. “First” means minimum depth; if several overloaded nodes exist at that depth, choose the leftmost one. Return `-1` if none exist. The non-trivial part is preserving cumulative path state while guaranteeing shallowest-first, left-to-right discovery under trees with up to `10^5` nodes.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical state must be evaluated against a threshold with earliest-failure semantics: distributed rate-limit trees, cascading budget enforcement, workflow DAGs simplified into trees, search-serving fanout limits, and compiler scope/resource propagation. At scale, the difference between “find any violation” and “find the earliest violation” matters operationally: remediation, attribution, and alerting all depend on the first failing layer, not a deeper symptom. A level-order traversal with carried state gives deterministic, explainable results and avoids recursion depth failures on skewed hierarchies common in real production topologies.

## 🔍 Problem Statement
You are given the root of a binary tree where each node contains an integer `val`, plus a threshold `limit`. For every node, define its path sum as the sum of all node values from the root to that node, inclusive. A node is overloaded if its path sum is strictly greater than `limit`.

Return the value of the overloaded node at the smallest depth. If multiple overloaded nodes exist at that same depth, return the leftmost one in normal binary tree order. If no node is overloaded, return `-1`.

Constraints:
- `1 <= number of nodes <= 10^5`
- `-10^4 <= Node.val <= 10^4`
- `-10^9 <= limit <= 10^9`
- The tree may be highly unbalanced

Examples:
- `root = [5,3,8,2,4,null,10], limit = 10` → `8`
- `root = [1,2,3,4,null,-2,5], limit = 6` → `4`

The key constraint is depth-priority with leftmost tie-breaking, which strongly favors level-order traversal over arbitrary DFS.

## 🪜 How to Solve This
1. Read the requirement carefully → this is not “find any node whose path sum exceeds `limit`.” It is “find the shallowest one,” with leftmost tie-breaking.
2. Shallowest-first immediately suggests **Breadth-First Search**. BFS processes nodes level by level, so the first valid match is automatically at minimum depth.
3. But node validity depends on the full root-to-node path sum, not just the node’s own value. That means traversal must carry extra state: for each queued node, also store its cumulative sum.
4. Start from the root with path sum `root.val`.
5. When you pop a node:
   - If its cumulative sum is `> limit`, return its value immediately.
   - Otherwise, enqueue its left child first, then right child, each with updated sums.
6. Left-before-right enqueue order matters because BFS preserves insertion order within a level. That gives the required leftmost result when multiple overloaded nodes share the same depth.
7. If the queue empties, no overloaded node exists → return `-1`.

That chain of reasoning gets you to the correct algorithm without overcomplicating the problem.

## 🧩 Algorithm Walkthrough
1. **Use Breadth-First Search with state augmentation.**  
   The pattern is **Level-Order Traversal (BFS)**. It is the right abstraction because the primary ordering constraint is depth, not path optimality or subtree aggregation. Each queue entry stores `(node, pathSum)`.

2. **Initialize the queue with the root.**  
   Push `(root, root.val)`. This establishes the invariant that every queued item already knows its exact root-to-node cumulative sum.

3. **Process nodes in FIFO order.**  
   Pop the front entry. Because BFS visits nodes level by level, every node popped before the current one is either shallower or at the same depth but further left.

4. **Check overload before expanding children.**  
   If `pathSum > limit`, return `node.val`. This is correct because:
   - BFS guarantees no deeper node can be a better answer.
   - Left-to-right enqueue order guarantees no sibling to the left at the same depth remains unprocessed.

5. **Expand children with updated sums.**  
   If `node.left` exists, enqueue `(node.left, pathSum + node.left.val)`.  
   If `node.right` exists, enqueue `(node.right, pathSum + node.right.val)`.  
   The invariant remains: every queued pair contains the exact cumulative sum for that child.

6. **Terminate when the queue is empty.**  
   If no popped node exceeded `limit`, return `-1`. This means every reachable node was checked in the only order that satisfies the problem’s selection rule.

This approach is iterative, stack-safe for `10^5` nodes, and deterministic under skewed trees.

## 📊 Worked Example
Example: `root = [5,3,8,2,4,null,10], limit = 10`

| Step | Popped Node | Path Sum | Overloaded? | Enqueued |
|---|---:|---:|---|---|
| 1 | 5 | 5 | No | `(3,8)`, `(8,13)` |
| 2 | 3 | 8 | No | `(2,10)`, `(4,12)` |
| 3 | 8 | 13 | Yes | stop |

Trace:
1. Start with root `5`, cumulative sum `5`.
2. Visit `3` next because BFS processes level 1 left-to-right. Its path sum is `5 + 3 = 8`.
3. Visit `8`, also at depth 1. Its path sum is `5 + 8 = 13`, which is strictly greater than `10`.
4. Return `8` immediately.  
Even though deeper nodes like `4` and `10` are also overloaded, they are not candidates because the problem asks for the earliest overloaded node by depth.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n` is the number of nodes. Each node is enqueued and dequeued once, and each edge is examined a constant number of times. At `10^6` nodes this is still linear and practical; at `10^9`, traversal cost dominates regardless of implementation details.

### Space Complexity
`O(w)` auxiliary space, where `w` is the maximum width of the tree; worst case `O(n)`. The queue owns the space, along with stored cumulative sums. It cannot be reduced asymptotically without giving up BFS’s depth-order guarantee or recomputing state expensively.

## 💡 Key Takeaways
- If the requirement says “shallowest,” “minimum depth,” or “first level where condition holds,” think BFS before considering DFS.
- If node validity depends on ancestor context, augment traversal state instead of trying to reconstruct it later.
- Use `>` rather than `>=`; the problem defines overloaded as strictly greater than `limit`.
- Enqueue left child before right child, or you can silently violate the leftmost tie-break rule.
- In production systems, carrying derived state through traversal is often the cleanest way to make hierarchical decisions deterministic, explainable, and stack-safe.

## 🚀 Variations & Further Practice
- Return the entire overloaded node object or root-to-node path, not just the value; the twist is preserving parent pointers or reconstructable path state efficiently.
- Find all overloaded nodes at the minimum depth; the twist is finishing the current BFS level after the first match instead of returning immediately.
- Generalize from binary trees to arbitrary `k`-ary hierarchies or DAG-like execution plans; the twist is preserving ordering semantics and handling shared descendants correctly.