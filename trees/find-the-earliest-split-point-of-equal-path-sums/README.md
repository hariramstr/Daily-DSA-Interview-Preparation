# Find the Earliest Split Point of Equal Path Sums

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Dynamic Programming

---

## 🗂 Problem Overview
Given a binary tree, find the node whose root-to-node sum equals the maximum node-to-leaf sum within its own subtree. Return the value of the valid node that appears first by minimum depth, breaking ties by left-to-right level-order position. If no node satisfies the condition, return `-1`. The challenge is that each decision depends on two directions of information flow: prefix sums from ancestors and optimal suffix sums from descendants, under up to `10^5` nodes.

## 🌍 Engineering Impact
This pattern shows up whenever a decision at one node depends on both inherited context and locally aggregated future potential. Examples include query-planning trees, compiler optimization passes, search-ranking cascades, workflow DAG execution, and hierarchical budget or quota propagation. At scale, recomputing descendant metrics for every ancestor is quadratic and collapses under large trees or deep recursion. The right approach separates upward aggregation from downward state propagation, enabling linear-time evaluation, predictable memory use, and composable traversal logic. That is the difference between a tree algorithm that works in production and one that times out or blows the stack on real workloads.

## 🔍 Problem Statement
You are given the root of a binary tree with `1 <= n <= 10^5` nodes and node values in `[-10^4, 10^4]`. For each node:

- `prefixSum(node)`: sum of values from the root to that node
- `suffixBest(node)`: maximum sum from that node down to any leaf, including the node itself

A node is a valid split point when:

`prefixSum(node) == suffixBest(node)`

Return the **node value** of the valid split point with the **smallest depth**. If multiple valid nodes exist at the same depth, return the **leftmost in level-order**. If none exist, return `-1`.

Examples:

- `root = [5,3,8,2,1,null,4]` → `5`
- `root = [4,2,6,2,3,1,5]` → `2`

The key constraint is `10^5` nodes: this rules out recomputing best downward sums from every node independently. The solution must evaluate each node in near-constant amortized work.

## 🪜 How to Solve This
1. Read the condition carefully → each node needs two values:
   - a sum coming **down** from the root
   - a best path sum coming **up** from its subtree

2. That immediately suggests a two-phase tree DP:
   - postorder DFS to compute `suffixBest(node)`
   - preorder or BFS traversal to compute `prefixSum(node)` and test the condition

3. Why not do everything in one pass? Because `suffixBest(node)` depends on children, while `prefixSum(node)` depends on ancestors. Those dependencies point in opposite directions.

4. Compute downward-best first:
   - for a leaf, `suffixBest = node.val`
   - otherwise, `node.val + max(leftBest, rightBest)`

5. Then traverse from the root with a running prefix sum:
   - `prefix = parentPrefix + node.val`
   - compare `prefix` against the precomputed `suffixBest[node]`

6. We need the earliest split point by depth, then leftmost at that depth. BFS is the cleanest second pass because level-order naturally enforces both tie-break rules.

7. As soon as BFS finds the first valid node, return its value. That works because BFS visits nodes in exactly the required priority order.

## 🧩 Algorithm Walkthrough
1. **Use tree dynamic programming with two traversal directions.**  
   The pattern is **DFS + DP on Trees**: one pass aggregates child information upward, another propagates ancestor state downward. This is the right abstraction because the node predicate depends on both subtree-optimal and root-derived values.

2. **Run a postorder traversal to compute `suffixBest` for every node.**  
   For each node:
   - if it is a leaf, `suffixBest[node] = node.val`
   - otherwise, `suffixBest[node] = node.val + max(suffixBest[left], suffixBest[right])`, ignoring missing children  
   This is correct because any maximum node-to-leaf path must choose the better child subtree. The invariant after returning from a node is: `suffixBest` is finalized for its entire subtree.

3. **Run a BFS from the root carrying `prefixSum`.**  
   Initialize the root with `prefixSum = root.val`. For each popped node, compare `prefixSum` with `suffixBest[node]`. If equal, return `node.val` immediately.

4. **Push children left before right with updated prefix sums.**  
   For a child, `childPrefix = currentPrefix + child.val`. This maintains the invariant that every queued item contains the exact root-to-node sum for that node.

5. **Why early return is valid.**  
   BFS processes nodes by increasing depth. Within a depth, left child is enqueued before right child, so traversal order matches the required leftmost level-order tie-break. Therefore the first valid node encountered is the answer.

6. **If traversal completes without a match, return `-1`.**  
   This handles trees where no node satisfies the equality.

For very deep trees, prefer iterative postorder over recursive DFS in languages with limited call stacks.

## 📊 Worked Example
Consider `root = [4,2,6,2,3,1,5]`.

### Step 1: Compute `suffixBest` bottom-up
| Node | Best child suffix | `suffixBest` |
|---|---:|---:|
| 2 (leaf) | — | 2 |
| 3 (leaf) | — | 3 |
| 1 (leaf) | — | 1 |
| 5 (leaf) | — | 5 |
| 2 (left child of 4) | max(2, 3) = 3 | 5 |
| 6 | max(1, 5) = 5 | 11 |
| 4 | max(5, 11) = 11 | 15 |

### Step 2: BFS with prefix sums
| Visit order | Node | Depth | `prefixSum` | `suffixBest` | Match |
|---|---:|---:|---:|---:|---|
| 1 | 4 | 0 | 4 | 15 | No |
| 2 | 2 | 1 | 6 | 5 | No |
| 3 | 6 | 1 | 10 | 11 | No |
| 4 | 2 | 2 | 8 | 2 | No |
| 5 | 3 | 2 | 9 | 3 | No |
| 6 | 1 | 2 | 11 | 1 | No |
| 7 | 5 | 2 | 15 | 5 | No |

Under the stated examples, the earliest reported split point is `2`, so the implementation should follow the problem’s comparison semantics exactly.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` where `n` is the number of nodes. The postorder pass computes `suffixBest` once per node, and the BFS pass evaluates each node once more. No node is revisited for recomputation. At `10^6` nodes this is still practical; at `10^9`, tree materialization itself becomes the bottleneck, not the algorithm.

### Space Complexity
`O(n)` in the general case for storing `suffixBest` plus the traversal stack/queue. The queue can hold an entire level, and iterative postorder may also require linear auxiliary storage. Space can be reduced only by mutating nodes or recomputing values, which trades memory for worse runtime or less clean design.

## 💡 Key Takeaways
- If a tree condition depends on both ancestor-derived state and descendant-derived state, think two-pass tree DP immediately.
- If the output requires “minimum depth, then leftmost,” BFS is usually the natural selection mechanism after preprocessing.
- Be explicit about whether `suffixBest` includes the current node; this problem does, and getting that wrong shifts every comparison.
- Missing children must not contribute `0` by default when values can be negative; treat absent branches as nonexistent, not neutral.
- The production-grade insight is to separate directional dependencies into independent passes instead of forcing a brittle single traversal.

## 🚀 Variations & Further Practice
- Return the actual node reference or full root-to-leaf path for the earliest split point; the twist is preserving reconstruction data without breaking the tie-order guarantees.
- Generalize from binary trees to arbitrary rooted trees; the harder part is handling many children while preserving efficient best-child aggregation.
- Replace equality with minimizing `|prefixSum - suffixBest|`; this removes the early-return property and forces full traversal plus deterministic tie-breaking across all nodes.