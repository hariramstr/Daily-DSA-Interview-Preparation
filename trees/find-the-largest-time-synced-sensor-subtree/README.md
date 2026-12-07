# Find the Largest Time-Synced Sensor Subtree

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Depth-First Search, Binary Search Tree

---

## 🗂 Problem Overview
Given the root of a binary tree, return the number of nodes in the largest subtree that satisfies the binary search tree property. A subtree is valid only if every node’s left side contains strictly smaller values and every node’s right side contains strictly greater values. The challenge is that the tree can be arbitrarily unbalanced and contain up to \(10^5\) nodes, so brute-force validation of every subtree is too expensive; an \(O(n)\) traversal is expected.

## 🌍 Engineering Impact
This pattern shows up whenever hierarchical state is partially corrupted and you need to recover the largest internally consistent region without rebuilding everything. Examples include distributed configuration trees, compiler symbol scopes after incremental parsing failures, search-index segment metadata, and telemetry aggregation hierarchies with out-of-order updates. At scale, repeatedly revalidating entire subtrees becomes a latency and cost problem, especially in skewed trees. A bottom-up validation pass lets you compute local correctness and aggregate global bests in one sweep, which is exactly the kind of shape-preserving optimization that matters in large in-memory systems and streaming validation pipelines.

## 🔍 Problem Statement
You are given a binary tree where each node contains an integer timestamp. A subtree is considered time-synced if it satisfies the binary search tree invariant: every value in the left subtree is strictly less than the current node’s value, and every value in the right subtree is strictly greater.

Return the size of the largest such subtree anywhere in the tree. A single node always counts as a valid subtree of size 1.

Constraints:
- Number of nodes: \([1, 10^5]\)
- Node values: \([-10^9, 10^9]\)
- Tree may be highly unbalanced
- Expected solution: \(O(n)\)

Examples:

- `root = [10,5,15,1,8,null,7]` → `3`  
  Largest valid subtree is rooted at `5`: `[5,1,8]`

- `root = [25,18,50,19,20,35,60]` → `3`  
  Left subtree is invalid; largest valid subtree is rooted at `50`: `[50,35,60]`

The key constraint is the \(10^5\)-node limit: validating each subtree independently degenerates to \(O(n^2)\), which is not acceptable.

## 🪜 How to Solve This
1. Read the problem → notice we are not asked whether the whole tree is a BST. We need the **largest valid subtree anywhere**. That rules out a simple top-down range check alone.

2. Ask what information a parent needs from a child to decide whether the combined subtree is valid → three things matter:
   - is the child subtree itself valid,
   - what is its minimum value,
   - what is its maximum value,
   - and how many nodes it contains.

3. That immediately suggests a **postorder DFS**. You cannot validate a parent until both children have already summarized themselves.

4. For each node, combine left and right summaries:
   - if both children are valid BSTs,
   - and `left.max < node.val < right.min`,
   - then the current subtree is also a valid BST.

5. If valid, compute:
   - size = left.size + right.size + 1
   - min = smallest value in this subtree
   - max = largest value in this subtree

6. If invalid, return a marker that prevents ancestors from treating this subtree as valid, while still preserving the global best size seen so far.

7. Because every node is processed once and only local summaries are merged, the solution is \(O(n)\). That is the signal you want whenever subtree validity depends only on child aggregates.

## 🧩 Algorithm Walkthrough
1. **Use postorder DFS (bottom-up tree DP).**  
   This is the right abstraction because BST validity at a node depends on complete information from both children. A preorder traversal lacks the child summaries needed to decide local validity in one pass.

2. **Define the summary returned by each recursive call.**  
   For every subtree, return:
   - whether it is a valid BST,
   - its size,
   - its minimum value,
   - its maximum value.  
   This summary is sufficient and minimal: parents need no internal structure beyond these aggregates.

3. **Handle the empty subtree as a valid base case.**  
   Treat `null` as a BST of size `0`, with `min = +∞` and `max = -∞`.  
   Why this works: it makes leaf validation uniform, since `-∞ < node.val < +∞` always holds.

4. **Recurse into left and right children.**  
   After both calls return, you have complete summaries for both subtrees. The invariant is: each summary correctly describes the subtree rooted at that child.

5. **Validate the current node.**  
   The current subtree is a BST iff:
   - left subtree is valid,
   - right subtree is valid,
   - `left.max < node.val < right.min`.  
   This is correct because BST validity is compositional under exactly these conditions.

6. **If valid, build a new summary.**  
   Compute:
   - `size = left.size + right.size + 1`
   - `min = min(left.min, node.val)`
   - `max = max(right.max, node.val)`  
   Update the global answer with this size.

7. **If invalid, return an invalid marker.**  
   The exact min/max values no longer matter except that ancestors must not accept this subtree as valid. Returning `isBST = false` preserves correctness and prevents accidental reuse.

This is a classic **tree dynamic programming via postorder DFS** pattern: summarize children, merge locally, maintain a global optimum.

## 📊 Worked Example
Example: `root = [10,5,15,1,8,null,7]`

Postorder trace:

| Node | Left Summary | Right Summary | Valid BST? | Size | Min | Max | Best |
|---|---|---|---|---:|---:|---:|---:|
| 1 | empty | empty | yes | 1 | 1 | 1 | 1 |
| 8 | empty | empty | yes | 1 | 8 | 8 | 1 |
| 5 | max=1 | min=8 | yes (`1 < 5 < 8`) | 3 | 1 | 8 | 3 |
| 7 | empty | empty | yes | 1 | 7 | 7 | 3 |
| 15 | empty | min=7 | no (`15 < 7` false) | — | — | — | 3 |
| 10 | left max=8 | right invalid | no | — | — | — | 3 |

Result: `3`

The key moment is at node `15`: even though `7` is a valid single-node BST, it sits in the right subtree of `15` with a smaller value, so that subtree becomes invalid. Once invalid, the root cannot absorb it, and the best valid region remains the subtree rooted at `5`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in \(O(n)\) time because each node is visited exactly once, and each visit performs constant-time work: merging two child summaries and updating the global maximum. At \(10^6\) nodes this remains practical; at \(10^9\), traversal cost alone becomes prohibitive regardless of algorithmic optimality.

### Space Complexity
The auxiliary space is \(O(h)\), where \(h\) is the tree height, due to the recursion stack. In the worst case of a fully skewed tree, this becomes \(O(n)\). It can be reduced to explicit-stack iteration, but with more implementation complexity and less readability.

## 💡 Key Takeaways
- If a tree problem asks for the “largest valid subtree” rather than validity of the whole tree, look for a bottom-up summary merge instead of repeated subtree checks.
- When parent correctness depends only on child aggregates like min, max, size, and validity, that is a strong signal for postorder DFS or tree DP.
- Use strict inequalities (`left.max < node.val < right.min`); allowing equality silently changes the BST definition and breaks correctness.
- The empty-subtree sentinel values matter: `min = +∞` and `max = -∞` make leaf handling uniform and avoid special-case branching.
- In production systems, local summary propagation is the scalable way to recover maximal valid structure from partially inconsistent hierarchical state.

## 🚀 Variations & Further Practice
- Return the **root pointer** of the largest BST subtree, not just its size. Same pattern, but now you must preserve identity alongside aggregate metadata.
- Find the **maximum-sum BST subtree** instead of maximum size. The twist is that validity and optimization target diverge, so your summary must carry subtree sum as well.
- Extend to a tree where duplicates are allowed under a custom policy, such as “duplicates only on the right.” The harder part is redefining and consistently enforcing boundary conditions.