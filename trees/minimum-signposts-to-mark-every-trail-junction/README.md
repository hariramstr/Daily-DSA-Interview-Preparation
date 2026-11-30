# Minimum Signposts to Mark Every Trail Junction

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Greedy

---

## 🗂 Problem Overview
Given the root of a binary tree, compute the minimum number of signposts needed so every junction is marked. A signpost at one node covers exactly three local regions: the node itself, its parent, and its immediate children. The output is a single integer, not the placement plan. The problem is non-trivial because local choices interact across parent-child boundaries, and with up to \(10^5\) nodes, any repeated recomputation or global search is too expensive.

## 🌍 Engineering Impact
This pattern shows up in hierarchical observability, edge-cache placement, access-control propagation, and network monitoring over tree-shaped topologies. You are choosing the smallest set of control points whose influence radius is one hop. At scale, naive top-down placement over-instruments the system, while exhaustive optimization is infeasible. The useful abstraction is local state compression: each subtree reports just enough information upward to drive a globally optimal decision. That enables linear-time planning for large dependency trees, org hierarchies, ASTs, filesystem indexes, and service ownership graphs where coverage guarantees matter and over-provisioning has real operational cost.

## 🔍 Problem Statement
You are given a valid binary tree with \(1 \le n \le 10^5\) nodes. Each node represents a trail junction. A signpost can be installed at any node, including the root or a leaf. One signpost marks:

- the node where it is installed,
- that node’s parent,
- that node’s immediate left and right children.

Return the minimum number of signposts required so that every node in the tree is marked.

Node values are unique integers in \([0, 10^9]\), but values are irrelevant to the solution. The algorithm must run in \(O(n)\) time and use \(O(h)\) extra space, where \(h\) is tree height.

Examples:

- `root = [1,2,3,null,null,4,5]` → `2`
- `root = [1,2,null,3,null,4,null]` → `2`

The key constraint is size: \(10^5\) nodes rules out DP with large state tables per node, brute-force placement, or revisiting subtrees multiple times.

## 🪜 How to Solve This
1. Read the coverage rule → a signpost affects only distance-1 neighbors. That strongly suggests decisions should be made using parent/child relationships, not global structure.

2. We want the minimum count → greedy is plausible, but only if we can prove local choices never block a better global solution.

3. Think bottom-up, not top-down → whether a parent needs a signpost depends on whether its children are already covered or still exposed.

4. For each node, only three states matter:
   - this node has a signpost,
   - this node is covered by a child signpost,
   - this node is not yet covered.

5. Postorder DFS gives exactly the information we need → process children first, then decide the parent.

6. Greedy rule emerges naturally:
   - if any child is not covered, place a signpost here;
   - else if any child has a signpost, this node is covered;
   - else this node is currently not covered.

7. After DFS, handle the root separately → if the root is still uncovered, add one final signpost.

This works because uncovered nodes should be fixed by their parent at the latest possible moment, which maximizes coverage and avoids wasting signposts on leaves.

## 🧩 Algorithm Walkthrough
1. **Use postorder DFS (Tree DP / Greedy on Trees).**  
   Visit left subtree, then right subtree, then the current node. This is the right abstraction because a node’s optimal action depends entirely on the final states returned by its children.

2. **Define three compact states.**  
   Let each DFS call return one of:
   - `HAS_SIGNPOST`
   - `COVERED`
   - `UNCOVERED`  
   This compresses all relevant subtree information into constant-size state.

3. **Treat null children as covered.**  
   A missing child does not require coverage and should not force a signpost. This avoids special-case branching for leaves and keeps the recurrence clean.

4. **If any child is `UNCOVERED`, place a signpost at the current node.**  
   Why correct: an uncovered child can only be covered by itself or its parent. Covering it from the parent is never worse and usually better because the parent signpost also covers the parent and the sibling side.  
   Invariant: after returning from a node, its entire subtree is optimally handled except possibly the node itself being reported upward as `UNCOVERED`.

5. **Else if any child is `HAS_SIGNPOST`, mark current node as `COVERED`.**  
   No new signpost is needed because at least one child already covers this node.

6. **Else return `UNCOVERED`.**  
   Both children are covered but have no signposts, so this node is not yet covered. Deferring the decision upward is optimal because the parent may cover multiple uncovered needs at once.

7. **After traversal, check the root.**  
   If the root returns `UNCOVERED`, add one final signpost. The root has no parent to rescue it, so this is the only remaining required action.

This yields a single-pass \(O(n)\) solution with optimal placement count.

## 📊 Worked Example
Example: `root = [1,2,3,null,null,4,5]`

Postorder trace:

| Node | Left State | Right State | Action | Return State | Signposts |
|---|---|---|---|---|---:|
| 2 | COVERED | COVERED | no child uncovered, no child has signpost | UNCOVERED | 0 |
| 4 | COVERED | COVERED | leaf stays exposed upward | UNCOVERED | 0 |
| 5 | COVERED | COVERED | leaf stays exposed upward | UNCOVERED | 0 |
| 3 | UNCOVERED | UNCOVERED | place signpost here | HAS_SIGNPOST | 1 |
| 1 | UNCOVERED | HAS_SIGNPOST | place signpost here | HAS_SIGNPOST | 2 |

Result: `2`

Why this is minimal:
- Node `2` is a leaf, so if it is not covered by its parent, it would need its own signpost.
- Nodes `4` and `5` are both exposed, so placing one signpost at `3` covers both at once.
- Root `1` must also cover `2`, so placing at `1` is better than placing separately at `2`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in \(O(n)\) time because each node is visited exactly once, and each visit performs constant work: inspect two child states, choose one of three outcomes, and possibly increment a counter. At \(10^6\) nodes this is still practical; at \(10^9\), tree materialization itself is the bottleneck, not the recurrence.

### Space Complexity
Extra space is \(O(h)\), where \(h\) is the tree height, due to recursion stack or an equivalent explicit traversal stack. In a balanced tree this is \(O(\log n)\); in a degenerate chain it becomes \(O(n)\). You can switch to iterative postorder to avoid recursion-depth risk.

## 💡 Key Takeaways
- If coverage is limited to parent/self/children and the objective is minimum placements, think bottom-up tree greedy before reaching for full DP.
- When each subtree can summarize itself in a tiny finite state, postorder DFS is usually the right compression mechanism.
- Null children must be treated as already covered; otherwise leaves incorrectly force unnecessary signposts.
- The root is the only node that needs a final post-traversal check because it has no parent to cover it later.
- The production-grade insight is state minimization: encode only the information the parent needs, and global optimality often falls out of local decisions.

## 🚀 Variations & Further Practice
- **N-ary tree coverage:** same problem on general trees; the twist is handling arbitrary fan-out while preserving the same three-state greedy invariant.
- **Distance-\(k\) coverage on trees:** a signpost covers nodes within \(k\) edges; the twist is that constant-state compression no longer works directly, and subtree DP becomes richer.
- **Return the actual placement set, not just the count:** same core logic, but now you must reconstruct decisions without breaking linear complexity or adding excessive bookkeeping.