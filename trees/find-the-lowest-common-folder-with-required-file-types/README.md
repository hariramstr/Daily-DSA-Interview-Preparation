# Find the Lowest Common Folder With Required File Types

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, DFS, Bitmask

---

## 🗂 Problem Overview
Given a rooted folder tree, return the deepest folder whose entire subtree contains every required file type at least once. Each folder contributes its own direct file types, and descendants contribute recursively. If several complete folders exist at the same depth, choose the one encountered first in left-to-right DFS order; if none qualify, return `-1`.

The non-trivial constraint is scale: up to `10^5` folders and `2 * 10^5` total file entries, so subtree recomputation per node is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere hierarchical aggregation determines the lowest valid scope: filesystem indexing, IAM policy inheritance, compiler/module dependency summaries, search shard metadata rollups, and observability pipelines that aggregate capabilities or schema presence across nested namespaces. At small scale, teams often recompute subtree state repeatedly and get away with it; at `10^5+` nodes, that becomes quadratic and operationally brittle. A post-order aggregation with compact state encoding turns “scan descendants again” into “merge once,” which is the difference between an interactive query and a background batch job. The bitmask matters because it keeps merge cost constant and predictable.

## 🔍 Problem Statement
You are given the root of a tree where each node represents a folder:

- `id`: unique integer folder ID
- `files`: list of file types directly inside that folder
- `children`: list of child folders

You are also given `requiredFileTypes`, with length between `1` and `20`. A folder is **complete** if its subtree — the folder plus all descendants — contains every required file type at least once. Return the `id` of the deepest complete folder. If multiple complete folders exist at the same depth, return the one visited first in standard left-to-right DFS order. If no folder is complete, return `-1`.

Constraints:
- `1 <= number of folders <= 10^5`
- Total file entries across all folders `<= 2 * 10^5`
- Tree is rooted and acyclic

Examples:
- `required = ["pdf", "img"]` on tree `1(log) -> 2(pdf) -> 4(img), 3(txt)` returns `2`
- `required = ["csv", "json"]` on tree `10 -> 11(csv), 12(json) -> 13(csv)` returns `12`

The key algorithmic driver is that required types are capped at `20`, making bitmask aggregation the right representation.

## 🪜 How to Solve This
1. Read the problem → this is not a path problem; it is a **subtree aggregation** problem. Every node’s answer depends on everything below it.

2. “Contains all required types in its subtree” → for each folder, we need a summary of required file types present anywhere under that node.

3. Required types are at most `20` → that is the signal to compress presence into a bitmask, where bit `i` means required type `i` exists somewhere in the subtree.

4. Tree + subtree summary → think **post-order DFS**. Children must be processed before the parent so the parent can merge their summaries.

5. For each node:
   - build a local mask from its own files,
   - OR in each child’s subtree mask,
   - compare the result with the target mask containing all required bits.

6. Track the best answer while traversing:
   - prefer greater depth,
   - if depth ties, keep the first one seen in left-to-right DFS order.

7. Why this works efficiently → each node is visited once, each file entry is examined once, and each merge is a constant-time bitwise OR. That avoids repeated descendant scans entirely.

## 🧩 Algorithm Walkthrough
1. **Map required file types to bit positions.**  
   Assign each required type an index `0..k-1`, where `k <= 20`. The target mask is `(1 << k) - 1`. This gives a compact representation of “all required types seen.” The invariant is: bit `i` corresponds to exactly one required type everywhere in the traversal.

2. **Run a post-order DFS.**  
   This is the core pattern: **DFS + subtree aggregation with a bitmask**. Post-order is required because a node’s completeness depends on all descendants. The invariant after processing a child is: the child returns the exact mask of required types present in its subtree.

3. **Build the node’s local mask.**  
   Iterate through `node.files`. If a file type is in the required-type map, set its bit. Ignore non-required types entirely. This keeps state bounded by `k`, not by the global vocabulary of file types.

4. **Merge child summaries.**  
   For each child, recursively get its subtree mask and OR it into the current node’s mask. Bitwise OR is correct because presence is existential: a type is present in the parent subtree if it appears locally or in any child subtree.

5. **Check completeness.**  
   If `subtreeMask == targetMask`, this folder is complete. Compare its depth against the current best. Update only if the depth is greater. Do not replace on equal depth; DFS order already guarantees the first encountered node wins the tie.

6. **Return the subtree mask upward.**  
   The parent receives a complete summary for this subtree. By induction on subtree height, every returned mask is correct, so every completeness check is correct.

7. **Handle no-solution cases.**  
   Initialize the answer to `-1`. If no node’s mask reaches `targetMask`, return `-1`.

## 📊 Worked Example
Use Example 1:

`required = ["pdf", "img"]`  
Map: `pdf -> 01`, `img -> 10`, target = `11`

| Step | Node | Local Files | Local Mask | Child Masks | Subtree Mask | Complete? | Best |
|---|---:|---|---:|---:|---:|---|---:|
| 1 | 4 | `["img"]` | `10` | `00` | `10` | No | `-1` |
| 2 | 2 | `["pdf"]` | `01` | `10` | `11` | Yes | `2` |
| 3 | 3 | `["txt"]` | `00` | `00` | `00` | No | `2` |
| 4 | 1 | `["log"]` | `00` | `11 OR 00` | `11` | Yes | `2` |

Trace notes:
1. Node `4` contributes only `img`, so it is incomplete.
2. Node `2` merges its own `pdf` with child `4`’s `img`, reaching `11`.
3. Node `3` contributes nothing relevant.
4. Node `1` is also complete, but it is shallower than node `2`, so the answer remains `2`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n + m)`, where `n` is the number of folders and `m` is the total number of file entries across all folders. Each node is visited once, each file entry is checked once, and each child merge is a constant-time OR. At `10^6` scale this is still practical; at `10^9`, traversal cost dominates regardless of representation.

### Space Complexity
`O(h + k)` for recursion stack plus required-type map, where `h` is tree height and `k <= 20`. If recursion depth is a concern on skewed trees, convert to an explicit iterative post-order traversal, trading call-stack risk for an `O(n)` explicit stack in the worst case.

## 💡 Key Takeaways
- If the requirement says “for every node, decide something about its entire subtree,” that is a strong signal for post-order DFS with bottom-up aggregation.
- If the tracked feature set is small and fixed-size, replace sets/maps in the hot path with a bitmask; it changes both asymptotic constants and implementation clarity.
- Tie-breaking is easy to get wrong: update the answer only on strictly greater depth, not equal depth, because DFS order already establishes the first valid node.
- Ignore non-required file types when building masks; including them in state is wasted work and often leads to accidental over-modeling.
- In production systems, hierarchical capability checks become tractable when subtree summaries are materialized or computed once and merged cheaply, rather than recomputed per query.

## 🚀 Variations & Further Practice
- Return **all** deepest complete folders instead of the first one; the twist is preserving depth maxima while collecting multiple candidates under the same traversal.
- Support **dynamic updates** to file types or folder insertions; the harder part is maintaining subtree summaries incrementally, which pushes the design toward Euler tours, segment trees, or heavy-light decomposition.
- Generalize from “all required types appear at least once” to **frequency thresholds** per type; bitmasks no longer suffice, so you need bounded counters or compressed vectors with more expensive merges.