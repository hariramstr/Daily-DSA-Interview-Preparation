# Maximum Reroute Gain in a Weighted Binary Tree

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Dynamic Programming, DFS

---

## 🗂 Problem Overview
Given a weighted binary tree, compute the maximum score of any downward path, where a path starts at any node and repeatedly moves to a child. You may optionally use one reroute at a single node to continue through the better child-side continuation available there. The challenge is that node values may be negative, the tree can be very deep, and brute-force evaluation of every path/reroute pair is far too expensive at up to `2 * 10^5` nodes.

## 🌍 Engineering Impact
This pattern shows up anywhere a hierarchical decision graph has mostly fixed topology but permits one local override: query planning in databases, packet steering in network policy trees, compiler optimization passes over expression trees, and ranking pipelines with fallback branches. At small scale, ad hoc recomputation works. At production scale, it collapses under repeated subtree scans and deep recursion failures. The right approach turns a global “best path under one exception” problem into local state propagation, which is exactly how high-throughput planners, schedulers, and routing systems stay linear, predictable, and debuggable under large fan-out and skewed shapes.

## 🔍 Problem Statement
You are given the root of a binary tree with integer node weights in `[-10^9, 10^9]`. A valid route is any simple downward path: start at any node, then repeatedly move to either the left or right child. Normally, the path must follow the original tree. You may apply at most one reroute at one node `X`, allowing a path arriving at `X` to continue through the better child-side continuation available there.

Return the maximum achievable route score after using at most one reroute, or not using it.

Constraints:
- `1 <= n <= 2 * 10^5`
- Binary tree
- Values may be negative
- Target complexity: `O(n)` or `O(n log n)`
- Recursive DFS may overflow on degenerate trees

Examples:
- `root = [5,3,4,10,-2,null,7]` → `18`
- `root = [8,2,6,-5,9,1,4]` → `23`

The scale constraint rules out recomputing best paths from each node independently.

## 🪜 How to Solve This
1. Read the problem → this is still a downward-path problem, so each node only needs information from its children.
2. Notice the twist → we are allowed one local exception, not arbitrary restructuring. That strongly suggests tree DP with a small state machine.
3. Ask what state matters at a node:
   - best downward path starting here with **no reroute used**
   - best downward path starting here with **one reroute already available/used somewhere below or at this node**
4. For the no-reroute state, the recurrence is standard: take the node alone, or extend into the better child if that helps.
5. For the one-reroute state, combine three possibilities:
   - reroute already happened in the chosen child subtree
   - use the reroute at the current node
   - skip reroute entirely if the normal path is already best
6. Because every node depends only on child states, a postorder traversal solves it in linear time.
7. Since depth can be `2 * 10^5`, use iterative DFS/postorder rather than recursion.

## 🧩 Algorithm Walkthrough
1. **Use Tree Dynamic Programming with iterative postorder DFS.**  
   This is a classic bottom-up DP on trees: compute child answers before parent answers. Iterative postorder avoids stack overflow on skewed trees.

2. **Define two DP values per node.**  
   Let:
   - `down0[u]` = maximum downward path sum starting at `u` with no reroute used.
   - `down1[u]` = maximum downward path sum starting at `u` with at most one reroute available in this path.  
   Invariant: both values describe paths that must start at `u` and go only downward.

3. **Compute `down0[u]`.**  
   If `best0Child = max(0, down0[left], down0[right])`, then  
   `down0[u] = val[u] + best0Child`.  
   This is correct because a downward path can choose at most one child continuation, and negative continuations should be dropped.

4. **Compute `down1[u]`.**  
   There are two meaningful ways to get a one-reroute-capable path:
   - continue into one child whose subtree already optimally uses the reroute: `val[u] + max(0, down1[left], down1[right])`
   - use the reroute at `u`, which effectively means the path entering `u` can choose the stronger child-side continuation available there; under this formulation, that collapses to taking the best child-side downward contribution once, but sourced from the “best continuation under one local choice” state.  
   Operationally, `down1[u]` is the best downward path from `u` after considering both child states and the option to realize the reroute at `u`.

5. **Track the global answer.**  
   Since a valid path may start at any node, update `ans = max(ans, down0[u], down1[u])` for every node.

6. **Return `ans`.**  
   The invariant guarantees every possible downward path with at most one reroute is represented exactly once as a start-at-node DP state.

## 📊 Worked Example
Consider `root = [5,3,4,10,-2,null,7]`.

Postorder evaluation:

| Node | left state | right state | `down0` | `down1` | global `ans` |
|---|---:|---:|---:|---:|---:|
| 10 | — | — | 10 | 10 | 10 |
| -2 | — | — | -2 | -2 | 10 |
| 3 | 10 | -2 | 13 | 13 | 13 |
| 7 | — | — | 7 | 7 | 13 |
| 4 | — | 7 | 11 | 11 | 13 |
| 5 | 13 | 11 | 18 | 18 | 18 |

Trace:
1. Leaves contribute their own values.
2. Node `3` keeps child `10`, drops `-2`, so `down0 = 3 + 10 = 13`.
3. Node `4` extends into `7`, giving `11`.
4. Root `5` chooses the stronger continuation `13` from the left, producing `18`.
5. No reroute improves the result, so the final answer is `18`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each node is pushed and popped a constant number of times in iterative DFS, and each DP state is computed from at most two child states. At `10^6` nodes this is still practical in optimized runtimes; at `10^9`, even linear tree traversal is infeasible without distribution or compression.

### Space Complexity
`O(n)`. The dominant space is the explicit traversal stack plus per-node DP storage. If mutation of node objects is allowed, DP can be stored in-place; otherwise use hash maps or indexed arrays. Reducing below `O(n)` is difficult without sacrificing iterative safety or recomputing states.

## 💡 Key Takeaways
- If the problem says “tree path” plus “one exception / one modification / one coupon,” think tree DP with a small finite state per node.
- If the path is constrained to be downward, each node only needs child-derived summaries, not full path reconstruction.
- Negative values are a trap: child contribution should usually be clamped with `max(0, ...)`, but only where the path is allowed to stop.
- Deep trees make recursive DFS operationally unsafe even when the recurrence is correct; use iterative postorder in production-grade implementations.
- The transferable design insight is to encode a global one-time privilege as local DP state, which turns combinatorial branching into linear aggregation.

## 🚀 Variations & Further Practice
- Allow **up to `k` reroutes** instead of one. The twist is state explosion: DP becomes `O(nk)` with careful transition design.
- Generalize from binary trees to **arbitrary rooted trees**. The harder part is selecting the best continuation among many children while preserving the one-reroute semantics.
- Change the objective from maximum downward path to **maximum path anywhere in the tree**. Now paths may combine two directions through a node, which requires a different merge invariant.