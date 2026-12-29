# Maximum Score from Choosing a Buffered Triplet

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Prefix Maximum, Dynamic Programming

---

## 🗂 Problem Overview
Given an integer array `nums`, choose indices `i < j < k` such that `j - i >= 2` and `k - j >= 2`, then maximize `nums[i] + nums[j] + nums[k]`. Return that maximum score, or `-1` if no such triplet exists. The challenge is positional: the best answer is not necessarily formed from the three largest values, because each choice must preserve ordering and mandatory gaps.

## 🌍 Engineering Impact
This pattern shows up whenever a decision at one position depends on the best compatible choices on both sides under spacing or exclusion constraints. Examples include search ranking with diversity windows, streaming pipelines that must avoid adjacent correlated samples, compiler optimization passes selecting non-conflicting checkpoints, and time-series anomaly scoring with cooldown gaps. At scale, brute-force enumeration collapses immediately: `O(n^3)` is unusable, and even `O(n^2)` fails for large telemetry or ranking workloads. Precomputing reusable left/right optima turns a combinatorial scan into a linear pass, which is exactly the kind of transformation that keeps latency predictable and memory bounded.

## 🔍 Problem Statement
You are given an integer array `nums` of length up to `200000`, with values in `[-10^9, 10^9]`. Choose three indices `i`, `j`, and `k` such that:

- `i < j < k`
- `j - i >= 2`
- `k - j >= 2`

The score of a valid triplet is:

```text
nums[i] + nums[j] + nums[k]
```

Return the maximum possible score over all valid triplets. If no valid triplet exists, return `-1`.

Examples:

```text
Input:  nums = [5, 1, 9, 2, 7, 3, 8]
Output: 24
Explanation: (2, 4, 6) is valid and gives 9 + 7 + 8 = 24
```

```text
Input:  nums = [4, 10, 6, 1]
Output: -1
Explanation: No triplet can satisfy both spacing constraints
```

The key constraint is array size: `200000` elements rules out pairwise or triplet enumeration and forces an `O(n)` or `O(n log n)` approach.

## 🪜 How to Solve This
1. Read the spacing rule carefully → the middle index `j` is the natural anchor, because both constraints are defined relative to it.

2. For a fixed `j`, the problem becomes:
   - pick the best `i` from indices `0..j-2`
   - pick the best `k` from indices `j+2..n-1`

3. That immediately suggests decomposition:
   - for every position, know the maximum value available on the left
   - for every position, know the maximum value available on the right

4. Prefix maximum handles the left side efficiently:
   - `leftMax[t]` = best value in `nums[0..t]`

5. Suffix maximum handles the right side efficiently:
   - `rightMax[t]` = best value in `nums[t..n-1]`

6. Then iterate valid middle positions `j`:
   - left contribution is `leftMax[j-2]`
   - right contribution is `rightMax[j+2]`
   - candidate score is their sum with `nums[j]`

7. Take the maximum across all valid `j`. If no valid `j` exists, return `-1`.

This is the standard move when a constrained choice can be split into “best compatible option before” and “best compatible option after.”

## 🧩 Algorithm Walkthrough
1. **Reject impossible input early.**  
   A valid triplet needs at least five positions: one for `i`, one gap, one for `j`, one gap, one for `k`. If `n < 5`, return `-1`. This preserves the invariant that every later index access like `j - 2` and `j + 2` is meaningful.

2. **Build a prefix-maximum array.**  
   Define `leftMax[x]` as the maximum value in `nums[0..x]`.  
   Recurrence: `leftMax[x] = max(leftMax[x-1], nums[x])`.  
   This is the **Prefix Maximum** pattern: compress all best-left choices into constant-time lookup. Invariant: after processing index `x`, `leftMax[x]` is the best legal left candidate for any future middle index whose left boundary includes `x`.

3. **Build a suffix-maximum array.**  
   Define `rightMax[x]` as the maximum value in `nums[x..n-1]`.  
   Recurrence: `rightMax[x] = max(rightMax[x+1], nums[x])`.  
   This is the symmetric right-side cache. Invariant: after processing index `x`, `rightMax[x]` is the best legal right candidate for any earlier middle index whose right boundary starts at `x`.

4. **Enumerate the middle index `j`.**  
   Valid `j` values are `2` through `n - 3`. For each:
   - left choice = `leftMax[j - 2]`
   - right choice = `rightMax[j + 2]`
   - score = `left + nums[j] + right`

5. **Track the global maximum.**  
   Since every valid triplet has exactly one middle index, and for that middle index the algorithm chooses the best compatible left and right values, the maximum over all `j` is globally optimal.

## 📊 Worked Example
Use `nums = [5, 1, 9, 2, 7, 3, 8]`.

| Index | nums | leftMax | rightMax |
|------:|-----:|--------:|---------:|
| 0 | 5 | 5 | 9 |
| 1 | 1 | 5 | 9 |
| 2 | 9 | 9 | 9 |
| 3 | 2 | 9 | 8 |
| 4 | 7 | 9 | 8 |
| 5 | 3 | 9 | 8 |
| 6 | 8 | 9 | 8 |

Now evaluate valid middle indices `j = 2..4`:

1. `j = 2`  
   left = `leftMax[0] = 5`, right = `rightMax[4] = 8`  
   score = `5 + 9 + 8 = 22`

2. `j = 3`  
   left = `leftMax[1] = 5`, right = `rightMax[5] = 8`  
   score = `5 + 2 + 8 = 15`

3. `j = 4`  
   left = `leftMax[2] = 9`, right = `rightMax[6] = 8`  
   score = `9 + 7 + 8 = 24`

Maximum score is `24`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in `O(n)` time: one pass to build `leftMax`, one pass to build `rightMax`, and one pass to evaluate all middle indices. The dominant operation is linear scanning with constant-time work per element. This scales comfortably to `10^6` elements, while anything quadratic becomes operationally irrelevant; at `10^9`, even linear work becomes a systems problem.

### Space Complexity
The space complexity is `O(n)` from the prefix and suffix maximum arrays. That storage can be reduced to `O(n)` with one auxiliary side plus streamed computation from the other direction, but not to `O(1)` without sacrificing the constant-time bidirectional lookups that make the linear solution clean.

## 💡 Key Takeaways
- If a problem says “choose a middle element, with valid choices constrained on both sides,” think precomputed left/right optima rather than nested scans.
- If values matter but positions impose exclusion gaps, sorting is usually the wrong abstraction; indexed dynamic summaries are the right one.
- The valid middle range is `2..n-3`; getting that boundary wrong causes invalid reads or accepts illegal triplets.
- The left lookup is `j-2` and the right lookup is `j+2`; using `j-1` or `j+1` silently violates the required buffer.
- At scale, the design lesson is to factor global constrained selection into reusable local summaries, turning repeated compatibility checks into cacheable state.

## 🚀 Variations & Further Practice
- **Maximum score from choosing `m` buffered elements**: generalize from 3 picks to `m` picks with at least one skipped index between consecutive selections; this becomes a real dynamic programming problem over pick count and position.
- **Buffered triplet with exact gap sizes**: require `j - i = d1` and `k - j = d2`; the twist is that prefix/suffix maxima no longer apply directly because compatibility is exact, not range-based.
- **Buffered triplet with index-weighted score**: maximize `a*nums[i] + b*nums[j] + c*nums[k]` or include penalties by distance; same decomposition idea survives, but the cached state may need richer transition logic.