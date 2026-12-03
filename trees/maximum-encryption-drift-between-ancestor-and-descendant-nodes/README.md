# Maximum Encryption Drift Between Ancestor and Descendant Nodes

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Ancestor-Descendant

---

## 🗂 Problem Overview
Given a rooted tree encoded by a `parent` array and an integer `value` at each node, compute the maximum `|value[u] - value[v]|` over all pairs where `u` is a strict ancestor of `v`. The challenge is structural, not arithmetic: only values on the same root-to-node path may be compared. With up to `200000` nodes and potentially deep trees, naive subtree comparisons or recursive traversals are too slow or unsafe.

## 🌍 Engineering Impact
This pattern shows up anywhere decisions depend on path-local history rather than global state: key-derivation hierarchies, IAM inheritance trees, compiler scope chains, org-policy propagation, and configuration overlays in service meshes. The operational requirement is the same: evaluate each node against constraints accumulated along its ancestry, not against unrelated branches. Without a path-state traversal, implementations drift into quadratic scans, branch-crossing bugs, or recursion failures on degenerate trees. The scalable abstraction is to carry compact summaries of ancestor state while streaming through the hierarchy once.

## 🔍 Problem Statement
You are given:

- `parent[i]`: the parent of node `i`, with exactly one root where `parent[root] = -1`
- `value[i]`: the integer encryption value at node `i`

The tree is valid, not necessarily binary, and satisfies:

- `2 <= n <= 200000`
- `-10^9 <= value[i] <= 10^9`

A valid pair `(u, v)` must satisfy:

- `u` is an ancestor of `v`
- `u != v`

For every such pair, define drift as:

- `|value[u] - value[v]|`

Return the maximum drift across the tree.

Examples:

```text
Example 1
parent = [-1,0,0,1,1,3]
value  = [8,3,10,1,6,14]
output = 13
```

```text
Example 2
parent = [-1,0,0,2,2,4,4]
value  = [5,9,-2,7,-8,6,-1]
output = 13
```

The key constraint is size plus depth: an `O(n^2)` ancestor check is infeasible, and recursive DFS may overflow on a chain-shaped tree.

## 🪜 How to Solve This
1. Read the constraint carefully → comparing every node with all ancestors is too expensive in the worst case.
2. Notice what actually matters for a node `v` → among all ancestors on its path, the maximum `|value[v] - ancestor|` is achieved by either the minimum ancestor value or the maximum ancestor value.
3. That observation collapses path history → instead of storing all ancestors, carry just two numbers while traversing: path minimum and path maximum.
4. For each node, compute:
   - `abs(value[node] - pathMin)`
   - `abs(value[node] - pathMax)`
   and update the global answer.
5. Then extend the path summary for children:
   - new minimum = `min(pathMin, value[node])`
   - new maximum = `max(pathMax, value[node])`
6. Because the tree may be very deep, avoid recursive DFS in languages with limited stack depth. Build adjacency from the `parent` array and run iterative DFS or BFS with explicit path state.
7. Result: one pass over the tree, branch-safe comparisons, and no cross-subtree contamination.

## 🧩 Algorithm Walkthrough
1. **Build the tree from the `parent` array.**  
   Create an adjacency list `children`, and identify the root where `parent[i] == -1`. This converts the compact input format into a traversal-friendly structure.

2. **Choose the pattern: DFS with path aggregates.**  
   The right abstraction is **tree traversal with rolling path state**. We do not need subtree summaries; we need ancestor summaries along the current root-to-node path.

3. **Initialize traversal state at the root.**  
   Start with `(node=root, pathMin=value[root], pathMax=value[root])`. The root has no ancestor, so it does not itself form a valid pair yet.

4. **Process each node against ancestor extremes.**  
   When visiting a node, the best ancestor-descendant drift involving this node as descendant must come from either the smallest or largest ancestor value seen so far. Update:
   - `answer = max(answer, abs(value[node] - pathMin), abs(value[node] - pathMax))`
   This is correct because any intermediate ancestor value yields a difference bounded by one of the extremes.

5. **Propagate updated path state to children.**  
   For each child, push:
   - `nextMin = min(pathMin, value[node])`
   - `nextMax = max(pathMax, value[node])`
   The invariant is: for every stack entry, `pathMin` and `pathMax` summarize exactly the values on the path from root to that node’s parent or current node, depending on when you update. Be consistent.

6. **Use an explicit stack for deep trees.**  
   Iterative DFS avoids call-stack overflow on adversarial inputs like a chain of length `200000`.

7. **Return the global maximum.**  
   Every valid ancestor-descendant pair is considered implicitly when its descendant is visited, so no pair is missed and no invalid cross-branch pair is introduced.

## 📊 Worked Example
Use Example 1:

```text
parent = [-1,0,0,1,1,3]
value  = [8,3,10,1,6,14]
```

Traversal state:

| Node | Value | Path Min Before | Path Max Before | Best Drift at Node | Global Max |
|------|-------|------------------|-----------------|--------------------|------------|
| 0    | 8     | 8                | 8               | 0                  | 0          |
| 1    | 3     | 8                | 8               | 5                  | 5          |
| 3    | 1     | 3                | 8               | 7                  | 7          |
| 5    | 14    | 1                | 8               | 13                 | 13         |
| 4    | 6     | 3                | 8               | 3                  | 13         |
| 2    | 10    | 8                | 8               | 2                  | 13         |

Trace notes:

1. Root `0` seeds the path with min/max `8`.
2. Node `1` compares against ancestor `8`, giving drift `5`.
3. Node `3` sees path values `{8,3}`, so extremes are `3` and `8`; best drift is `7`.
4. Node `5` sees path extremes `{1,8}` and reaches `|14 - 1| = 13`, which becomes final.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Building the adjacency list takes one pass over `parent`, and the traversal visits each node exactly once while doing constant work per edge/node. At `10^6` nodes this remains practical; at `10^9`, even linear scans become infrastructure-bound, so asymptotically better is irrelevant because tree input itself dominates.

### Space Complexity
`O(n)`. The adjacency list owns most of the space, and the explicit DFS stack is `O(h)` up to `O(n)` in a degenerate tree. You cannot reduce below linear total space if the tree must be materialized from the parent array for general traversal.

## 💡 Key Takeaways
- If a tree problem asks for a value over ancestor-descendant pairs only, look for a traversal that carries path-local aggregates instead of comparing across subtrees.
- If the objective is max absolute difference against ancestors, the only ancestor values that matter are the path minimum and maximum.
- The root cannot form a valid pair with itself; initialize path state from it, but do not treat it as having an ancestor.
- Be precise about when `pathMin/pathMax` include the current node versus only its ancestors; inconsistent update order causes subtle off-by-one logic bugs.
- In production hierarchies, compact path summaries are the difference between scalable policy evaluation and branch-crossing, quadratic, or stack-unsafe implementations.

## 🚀 Variations & Further Practice
- **Dynamic updates on tree values:** support point updates and repeated max ancestor-descendant queries; the twist is moving from static DFS to heavy-light decomposition, Euler tours, or segment trees.
- **General path queries instead of ancestor-only:** compute max drift for arbitrary node pairs on a path; the harder part is merging path summaries across lowest common ancestors.
- **Constrained descendants:** maximize drift only when descendant depth differs by at most `k` or values satisfy an additional predicate; the twist is combining path aggregates with sliding-window or indexed state.