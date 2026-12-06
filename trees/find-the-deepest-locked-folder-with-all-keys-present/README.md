# Find the Deepest Locked Folder With All Keys Present

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Postorder

---

## 🗂 Problem Overview
Given a rooted folder tree, return the `id` of the deepest **locked** folder that is itself accessible from the root and whose entire subtree contains no locked folder missing a key. Accessibility depends on the root-to-node path: every locked node on that path must have its key in `keys`. The non-trivial part is that validity depends on both **ancestor state** and **descendant state**, which rules out a local or greedy check.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical authorization or capability inheritance matters: filesystem traversal, cloud IAM resource trees, feature-flag scopes, package registries, compiler module visibility, and admin tooling over nested org structures. At scale, the failure mode is subtle: a node may look usable from above, yet contain inaccessible descendants that break recursive operations, audits, or bulk mutations. The right approach computes path-validity and subtree-validity together, enabling safe subtree selection in one pass. That matters when trees are large, checks are frequent, and permission evaluation must stay predictable under latency and memory constraints.

## 🔍 Problem Statement
You are given the root of an acyclic rooted tree where each folder has a unique integer `id`, a boolean `locked`, and zero or more `children`. You are also given `keys`, a list of folder ids for which you possess keys.

A folder is **accessible** if every locked folder on the path from the root to that folder, including itself when locked, has its id in `keys`. You must return the `id` of the deepest locked folder that satisfies both conditions:

1. The folder itself is accessible.
2. Every locked folder anywhere in its subtree is also accessible with the same `keys`.

If multiple qualifying folders exist at the same depth, return the smallest `id`. If none qualify, return `-1`.

Example 1: tree rooted at `10`, keys `[4, 6, 9]` → answer `9`.  
Example 2: tree rooted at `1`, keys `[2]` → answer `-1`.

With up to `100000` nodes, the constraint forces a linear or near-linear traversal.

## 🪜 How to Solve This
1. Read the condition carefully → it depends on two directions at once.  
   A candidate folder is valid only if its ancestors allow entry **and** no locked descendant is missing a key.

2. Ancestor-dependent checks suggest a DFS carrying state downward.  
   While descending, track whether the current path is still accessible. Once a locked ancestor lacks a key, every descendant becomes inaccessible.

3. Descendant-dependent checks suggest postorder aggregation.  
   A folder qualifies only after all children have been processed, because one bad locked node anywhere below invalidates the whole subtree.

4. Combine both ideas in one DFS.  
   For each node, compute: “does this subtree contain any inaccessible locked folder?” That value is derived from the current node plus all children.

5. Only locked nodes with:
   - accessible path to themselves, and
   - no inaccessible locked node in their subtree  
   are candidates.

6. While traversing, maintain the best answer by `(depth, -id)` ordering: deeper wins; on ties, smaller `id` wins.

This naturally leads to a DFS + postorder solution in `O(n)` time.

## 🧩 Algorithm Walkthrough
1. **Preprocess keys into a hash set.**  
   Membership checks must be `O(1)` on average. This avoids repeated scans of `keys` during traversal.

2. **Run a DFS from the root carrying `pathAccessible` and `depth`.**  
   `pathAccessible` means every locked node seen so far on the current root-to-node path has a key.  
   Invariant: if `pathAccessible` is false at a node, it remains false for all descendants.

3. **At each node, compute whether the node itself is inaccessible-and-locked.**  
   Let `currentAccessible = pathAccessible && (!node.locked || keySet.has(node.id))`.  
   If `node.locked && !currentAccessible`, then this node is an inaccessible locked folder and poisons every ancestor subtree.

4. **Process children before finalizing the current node.**  
   This is the key **Postorder DFS** pattern: child summaries must be known before deciding whether the current subtree is clean.

5. **Aggregate a subtree flag:** `subtreeHasInaccessibleLocked`.  
   It is true if:
   - the current node is locked and inaccessible, or
   - any child subtree has an inaccessible locked folder.  
   Invariant: after visiting a node, this flag exactly summarizes whether its subtree violates the requirement.

6. **Evaluate candidate folders after child aggregation.**  
   A node qualifies iff:
   - `node.locked`
   - `currentAccessible`
   - `subtreeHasInaccessibleLocked == false`  
   This is correct because the node is enterable and nothing below it requires a missing key.

7. **Update the global best answer.**  
   Prefer larger depth; if equal depth, prefer smaller `id`. This enforces the output contract deterministically.

This abstraction fits because the problem is fundamentally “path constraint down, subtree summary up,” which is exactly what DFS with postorder aggregation is built for.

## 📊 Worked Example
Use Example 1 with keys `{4,6,9}`.

| Node | Depth | Locked | Path Accessible In | Current Accessible | Subtree Has Inaccessible Locked | Candidate |
|---|---:|---:|---:|---:|---:|---:|
| 8 | 2 | No | True | True | False | No |
| 9 | 2 | Yes | True | True | False | Yes |
| 4 | 1 | Yes | True | True | False | Yes |
| 6 | 1 | Yes | True | True | False | Yes |
| 10 | 0 | No | True | True | False | No |

Trace:
1. Start at `10`, path is accessible.
2. Visit `4`: locked, key exists, still accessible.
3. Visit `8`: unlocked, trivially accessible, no bad locked descendants.
4. Visit `9`: locked, key exists, qualifies at depth 2.
5. Back at `4`: all locked descendants are accessible, so `4` also qualifies at depth 1.
6. Visit `6`: qualifies at depth 1.
7. Deepest qualifying node is `9`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` where `n` is the number of folders. Each node is visited once, each edge is traversed once, and each key lookup is `O(1)` on average via a hash set. At `10^6` nodes this is still practical in a single pass; at `10^9`, the tree itself is too large for in-memory traversal, so the bottleneck becomes system architecture, not asymptotics.

### Space Complexity
`O(n + k)` in the worst case: `O(k)` for the key set and up to `O(h)` DFS stack, where `h` is tree height and can be `O(n)` for a degenerate tree. An iterative DFS can remove recursion-risk, but not the need to store traversal state.

## 💡 Key Takeaways
- If a tree problem asks for a node whose validity depends on both ancestors and descendants, think “state passed downward + summary returned upward.”
- “Deepest node satisfying a subtree-wide condition” is a strong signal for postorder DFS rather than greedy selection.
- Do not confuse “node has a key” with “node is accessible”; accessibility depends on every locked ancestor on the path.
- Tie-breaking must be applied only among qualifying nodes at the same depth; update logic should compare depth first, then `id`.
- In production permission systems, subtree operations are safe only when inherited access and descendant completeness are evaluated together, not as separate checks.

## 🚀 Variations & Further Practice
- Return **all maximal qualifying subtrees** instead of one node; the twist is avoiding redundant ancestors when a deeper descendant already dominates the same safe region.
- Support **dynamic key updates** and repeated queries; the harder part is maintaining path/subtree validity incrementally rather than recomputing with full DFS.
- Generalize from trees to **DAG-backed dependency graphs**; the conceptual shift is that “subtree” becomes shared reachability, so simple postorder aggregation no longer works without memoization or topological processing.