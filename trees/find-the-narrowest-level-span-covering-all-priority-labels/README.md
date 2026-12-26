# Find the Narrowest Level Span Covering All Priority Labels

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Trees &nbsp;|&nbsp; **Tags:** Trees, Breadth-First Search, Sliding Window

---

## 🗂 Problem Overview
Given a binary tree, compute the minimum number of consecutive depth levels whose combined node values cover every distinct value present anywhere in the tree. Return the span length `R - L + 1`, or `0` for an empty tree. The non-trivial part is that coverage is defined over levels, not nodes, so local node-by-node reasoning fails; you need to aggregate by depth first, then optimize over contiguous level ranges.

## 🌍 Engineering Impact
This pattern shows up whenever data is naturally partitioned into ordered buckets and you need the smallest contiguous slice that achieves full coverage: log ingestion windows covering all event types, search-ranking layers covering all feature classes, compiler passes spanning all symbol categories, or dependency-depth audits in workflow systems. At scale, brute-force range evaluation becomes quadratic in the number of buckets and quickly collapses under high-cardinality labels. The BFS-plus-sliding-window decomposition matters because it separates structural traversal from coverage optimization, yielding linear behavior in the number of nodes and levels and making the solution predictable under skewed trees.

## 🔍 Problem Statement
You are given the root of a binary tree with up to `100000` nodes. Each node stores an integer label in `[-10^9, 10^9]`. Depth is defined conventionally: root at level `0`, children at level `1`, and so on. A level span `[L, R]` is valid if the union of all node values appearing on levels `L` through `R` contains every distinct value that appears anywhere in the tree.

Return the minimum valid span length, `R - L + 1`. If the tree is empty, return `0`.

Examples:

- `root = [5,1,5,2,3,null,1]`
  - level `0 -> [5]`
  - level `1 -> [1,5]`
  - level `2 -> [2,3,1]`
  - distinct labels = `{1,2,3,5}`
  - answer = `2` from levels `[1,2]`

- `root = [7,7,4,7,null,4,9]`
  - level `0 -> [7]`
  - level `1 -> [7,4]`
  - level `2 -> [7,4,9]`
  - answer = `2`

The key constraint is `10^5` nodes, which rules out checking every possible level interval.

## 🪜 How to Solve This
1. Read the problem → the target is not a subtree, path, or node set; it is a **contiguous range of levels**. That immediately suggests reducing the tree into an ordered sequence indexed by depth.

2. Traverse the tree with BFS → BFS naturally emits nodes level by level, so it gives exactly the grouping the problem asks for. While doing that, collect:
   - the set of all distinct labels in the whole tree
   - the labels present on each level

3. Once levels are built, the tree aspect is mostly done → the problem becomes: find the shortest contiguous subarray of levels whose union covers all required labels.

4. “Shortest contiguous range covering all categories” is a standard **sliding window** signal. Maintain a window `[left, right]` over levels and a frequency map of labels currently covered.

5. Expand `right` until all labels are covered. Then shrink `left` as much as possible while preserving full coverage. Each move is monotonic, so no level is processed more than twice.

6. The answer is the minimum window width encountered. Empty tree is the only special case.

## 🧩 Algorithm Walkthrough
1. **Handle the empty tree.**  
   If `root == null`, return `0`. This is the only case with no valid span and avoids building empty structures.

2. **Run a level-order traversal (BFS).**  
   Use a queue. For each BFS layer, collect that level’s node values into a container and append it to `levels`. Simultaneously insert each value into `allLabels`.  
   **Why correct:** BFS partitions nodes by exact depth.  
   **Invariant:** after processing level `d`, `levels[d]` contains exactly the labels from depth `d`.

3. **Define the coverage target.**  
   Let `target = |allLabels|`, the number of distinct labels that must appear in any valid window.  
   **Why correct:** a span is valid iff it covers every globally distinct label at least once.

4. **Apply the Sliding Window / Two Pointers pattern over levels.**  
   Maintain pointers `left`, `right`, a frequency map `freq[label]`, and `covered`, the number of labels whose frequency in the current window is positive.  
   When adding level `right`, increment counts for its labels; if a label transitions from `0 -> 1`, increment `covered`.  
   **Invariant:** `freq` exactly represents the multiset of labels across levels in `[left, right]`.

5. **Shrink while the window remains valid.**  
   While `covered == target`, update the best answer with `right - left + 1`, then remove all labels from level `left`. If any count drops from `1 -> 0`, decrement `covered`, and advance `left`.  
   **Why correct:** once a window is valid, any shorter valid window ending at `right` must come from moving `left` rightward.

6. **Return the minimum span found.**  
   Since each level enters and leaves the window at most once, the level scan is linear after BFS. This is the right abstraction because the expensive combinatorial search over intervals is replaced by monotonic pointer movement.

## 📊 Worked Example
Use `root = [5,1,5,2,3,null,1]`.

Levels:
- `0 -> [5]`
- `1 -> [1,5]`
- `2 -> [2,3,1]`

Target labels: `{1,2,3,5}`, so `target = 4`.

| Step | Window | Added/Removed | Covered Labels | `covered` | Best |
|---|---|---|---|---:|---:|
| 1 | `[0,0]` | add level 0: `[5]` | `{5}` | 1 | ∞ |
| 2 | `[0,1]` | add level 1: `[1,5]` | `{1,5}` | 2 | ∞ |
| 3 | `[0,2]` | add level 2: `[2,3,1]` | `{1,2,3,5}` | 4 | 3 |
| 4 | `[1,2]` | remove level 0: `[5]` | `{1,2,3,5}` | 4 | 2 |
| 5 | `[2,2]` | remove level 1: `[1,5]` | `{1,2,3}` | 3 | 2 |

At step 4 the window still covers all labels, so span length `2` is valid. Removing level 1 drops label `5`, so no shorter valid span exists.

## ⏱ Complexity Analysis
### Time Complexity
`O(n + m)`, where `n` is the number of nodes and `m` is the total number of value occurrences processed across all levels; here `m = n`. BFS visits each node once, and the sliding window adds and removes each level’s values at most once. At `10^6` elements this remains practical; at `10^9`, memory and traversal cost dominate regardless of asymptotic optimality.

### Space Complexity
`O(n)` in the worst case. The space is owned by the BFS queue, the per-level value storage, and the distinct/frequency hash maps. You can reduce retained level storage only by streaming levels into a more complex structure, but that complicates shrinking because left-side removals still need exact per-level contents.

## 💡 Key Takeaways
- If the problem asks for a shortest **contiguous range** whose union satisfies global coverage, think sliding window before considering brute-force interval checks.
- If the source data is a tree but the condition is defined by **depth buckets**, first transform the tree into an ordered level sequence with BFS.
- Deduplicate only for the global target set; the window frequency map must count repeated occurrences across levels correctly.
- Be careful with span length: levels are inclusive, so the answer is `right - left + 1`, not `right - left`.
- In production systems, separating structural extraction from range optimization often turns an awkward graph problem into a linear scan over ordered aggregates.

## 🚀 Variations & Further Practice
- Return the actual level range `[L, R]` instead of just its length; tie-breaking on earliest start or smallest end adds policy decisions to the same core algorithm.
- Generalize from binary trees to DAG layers or topological stages; the harder part is defining stable “levels” when multiple valid layerings exist.
- Require each label to appear at least `k` times within the span; this keeps the sliding window pattern but changes validity from set coverage to thresholded frequency coverage.