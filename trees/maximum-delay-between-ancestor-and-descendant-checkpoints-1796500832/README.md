# Maximum Delay Between Ancestor and Descendant Checkpoints

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Recursion

---

## 🗂 Problem Overview
Given a rooted tree where each node stores an integer timestamp, compute the largest absolute difference between any node and one of its ancestors, including itself. The input is the tree root; the output is a single integer. The challenge is structural: only ancestor-descendant pairs are valid, and the tree may contain up to 100,000 nodes, so comparing every pair is infeasible. An O(n) traversal is expected.

## 🌍 Engineering Impact
This pattern shows up anywhere state is inherited along a hierarchy and local values must be evaluated against historical path context. Examples include distributed tracing trees, config inheritance systems, compiler scope chains, filesystem quota trees, and streaming DAG checkpoints collapsed into rooted execution plans. At scale, brute-force pairwise comparison explodes on deep or wide hierarchies and obscures the real optimization: carry sufficient path state forward. The production lesson is broader than this problem: when constraints are path-local, push summary statistics through traversal instead of recomputing from scratch at every node.

## 🔍 Problem Statement
You are given the root of a valid rooted tree containing between 1 and 100,000 nodes. Each node has an integer `timestamp` in the range `[-10^9, 10^9]`. A pair `(A, B)` is valid if `A` is an ancestor of `B`; a node is considered its own ancestor. For every valid pair, define delay as `abs(A.timestamp - B.timestamp)`. Return the maximum delay over all such pairs.

The tree may be binary or general depending on the node definition, may be unbalanced, and may contain negative, repeated, or very large values. These constraints rule out any all-pairs strategy.

Examples:

- `root = [8,3,10,1,6,null,14,null,null,4,7,13]` → `7`
- `root = [5,1,9,-4,3,7,12]` → `9`

If the tree has one node, the answer is `0`, since the only valid pair is the node with itself.

## 🪜 How to Solve This
1. Read the constraint carefully → `n` can be 100,000, so ancestor-descendant comparisons cannot be done explicitly.
2. Notice what actually matters for a node `x` → among all ancestors on the current root-to-`x` path, the maximum `abs(ancestor - x)` is achieved by either the minimum or maximum timestamp seen on that path.
3. That observation collapses path history → instead of storing all ancestors, carry just two values during DFS: `pathMin` and `pathMax`.
4. At each node, update the answer using `max(abs(node - pathMin), abs(node - pathMax))`.
5. Then extend the path summary for children → new `pathMin = min(pathMin, node)` and new `pathMax = max(pathMax, node)`.
6. DFS is the natural fit because it gives exactly the root-to-current-node path context needed for each recursive step.
7. This yields one pass over the tree, constant work per node, and no redundant recomputation.

The key mental move is recognizing that the ancestor set can be summarized losslessly for this objective by its extrema.

## 🧩 Algorithm Walkthrough
1. **Use Depth-First Search with path extrema state.**  
   This is a classic **DFS with state propagation** pattern. Each recursive call represents one root-to-current-node path. The only information needed from that path is the smallest and largest timestamp seen so far.

2. **Initialize traversal at the root.**  
   Start DFS with `pathMin = root.timestamp` and `pathMax = root.timestamp`. This is correct because the root is the only ancestor on its own path initially.

3. **At each node, compute the best pair ending at this node.**  
   The maximum delay involving the current node and any ancestor is `max(|node - pathMin|, |node - pathMax|)`. This works because any value between the extrema cannot produce a larger absolute difference than one of the extremes.

4. **Update the global answer.**  
   Maintain a single running maximum across all nodes. The invariant is: after processing a node, the answer reflects the best valid ancestor-descendant pair seen in all explored subtrees.

5. **Propagate updated path state to children.**  
   Before descending, compute `nextMin = min(pathMin, node.timestamp)` and `nextMax = max(pathMax, node.timestamp)`. This preserves the invariant that each child receives exact extrema for its own ancestor chain.

6. **Traverse all children once.**  
   Whether the tree is binary or general, each edge is visited once and each node does O(1) work.

7. **Handle edge cases naturally.**  
   A single-node tree returns `0` because `pathMin == pathMax == node`, so the computed delay is zero. Negative and repeated timestamps require no special handling; the extrema logic still holds.

## 📊 Worked Example
Example: `root = [8,3,10,1,6,null,14,null,null,4,7,13]`

| Node | Incoming `pathMin` | Incoming `pathMax` | Local best | Updated global |
|---|---:|---:|---:|---:|
| 8  | 8 | 8  | 0 | 0 |
| 3  | 8 | 8  | 5 | 5 |
| 1  | 3 | 8  | 7 | 7 |
| 6  | 3 | 8  | 3 | 7 |
| 4  | 3 | 8  | 4 | 7 |
| 7  | 3 | 8  | 4 | 7 |
| 10 | 8 | 8  | 2 | 7 |
| 14 | 8 | 10 | 6 | 7 |
| 13 | 8 | 14 | 5 | 7 |

Trace:
1. Start at `8`: min/max are both `8`.
2. Move to `3`: compare against `8`, delay `5`.
3. Move to `1`: path extrema are `3` and `8`, so best delay is `max(2, 7) = 7`.
4. Remaining nodes never exceed `7`.
5. Final answer: `7`.

## ⏱ Complexity Analysis

### Time Complexity
**O(n)**. Each node is visited exactly once, and each visit performs constant-time work: two comparisons to update path extrema and one update to the global answer. At `10^6` nodes this remains practical in linear scan time; at `10^9`, runtime becomes dominated by traversal volume itself, not algorithmic overhead.

### Space Complexity
**O(h)** auxiliary space for the recursion stack, where `h` is tree height. In the worst case of a skewed tree, this becomes **O(n)**. It can be reduced to explicit-stack iterative DFS with the same asymptotic bound but better control over stack safety.

## 💡 Key Takeaways
- If a tree problem asks about a node relative to its ancestors, look for path-local summary state instead of rebuilding ancestor context repeatedly.
- When the objective is maximum absolute difference, path extrema are the sufficient statistics; you do not need the full ancestor set.
- Initialize path min/max from the root correctly; using sentinel values can work, but it adds unnecessary edge-case surface area.
- In deep trees, recursive DFS may overflow the call stack even though the algorithm is O(n); iterative DFS is the safer production implementation.
- The transferable design insight is to propagate compact invariants through hierarchical traversal whenever downstream decisions depend only on summarized path history.

## 🚀 Variations & Further Practice
- Return the actual ancestor-descendant pair, not just the value; the twist is preserving provenance alongside `pathMin` and `pathMax`.
- Generalize from maximum absolute difference to maximum ancestor-descendant ratio or constrained predicate; the harder part is identifying whether extrema still suffice or richer path state is required.
- Extend to dynamic trees with updates and queries; the conceptual jump is from one-pass DFS to maintaining path aggregates under mutation, typically via heavy-light decomposition or Euler tour indexing.