# Count Repairable Deadline Pairs

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Sliding Window

---

## 🗂 Problem Overview
Given an unsorted array of job deadlines and a tolerance `d`, count how many distinct pairs `(i, j)` with `i < j` satisfy `|deadlines[i] - deadlines[j]| <= d`. The output is a single integer: the total number of repairable pairs. The challenge is scale: with up to `200000` jobs, brute-force pair checking is quadratic and infeasible, so the solution must exploit ordering and incremental counting.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need to count “compatible within threshold” pairs over large datasets: batching jobs in schedulers, coalescing events in streaming pipelines, grouping nearby timestamps in observability systems, matching requests in distributed rate-limiters, or pairing candidates in search/ranking windows. At production scale, naive all-pairs comparison explodes CPU and cache behavior long before memory becomes the bottleneck. Sorting plus a monotonic window turns pairwise compatibility into a linear scan over ordered data. That shift matters architecturally: it enables predictable latency, supports large offline batches, and composes cleanly with external sort or partitioned processing when data volumes exceed memory.

## 🔍 Problem Statement
You are given an integer array `deadlines` of length `n`, where `deadlines[i]` is the scheduled completion time of the `i`-th job in minutes, and an integer `d`. Two jobs are repairable together if their deadlines differ by at most `d`, i.e. `|deadlines[i] - deadlines[j]| <= d`.

Return the number of distinct pairs `(i, j)` such that `i < j` and the pair is repairable.

Constraints:

- `1 <= n <= 200000`
- `0 <= deadlines[i] <= 1000000000`
- `0 <= d <= 1000000000`
- The answer may exceed 32-bit range, so use a 64-bit integer type

Examples:

- `deadlines = [12, 5, 9, 13, 20], d = 4` → `4`
- `deadlines = [7, 7, 7, 10], d = 0` → `3`

The key constraint is `n = 200000`: an `O(n^2)` scan is too slow, so the algorithm must avoid explicit pair enumeration.

## 🪜 How to Solve This
1. Start from the condition `|a - b| <= d` → absolute differences are awkward in arbitrary order, but become simple after sorting.
2. Sort the deadlines → now for any index `right`, all valid partners must lie in a contiguous range to its left.
3. Ask: for each `right`, how many earlier values are still within `d`? → that is a window problem.
4. Maintain a left pointer `left` such that `deadlines[right] - deadlines[left] <= d`. If the gap gets too large, advance `left`.
5. Once the window is valid, every index in `[left, right - 1]` forms a valid pair with `right` because the array is sorted.
6. Add `right - left` to the answer → this counts all new pairs ending at `right` without double-counting.
7. Notice why this is efficient: both pointers only move forward, so the scan after sorting is linear.
8. Use a 64-bit accumulator → even moderate windows can produce pair counts beyond 32-bit range.

This is the standard “sort + sliding window over a monotonic validity condition” move.

## 🧩 Algorithm Walkthrough
1. **Sort the array in nondecreasing order.**  
   This transforms the condition from `|deadlines[i] - deadlines[j]| <= d` into a one-sided check for ordered indices: if `i < j`, then validity is `deadlines[j] - deadlines[i] <= d`. Sorting is what makes the valid region contiguous.

2. **Initialize two pointers and a 64-bit answer.**  
   Set `left = 0`, and iterate `right` from `0` to `n - 1`. The invariant is that the current window `[left, right]` is the maximal suffix ending at `right` whose endpoints differ by at most `d`.

3. **Shrink the window while invalid.**  
   While `deadlines[right] - deadlines[left] > d`, increment `left`.  
   This is correct because increasing `left` can only decrease the gap in a sorted array. No earlier index before `left` can pair with `right` anymore.

4. **Count all pairs ending at `right`.**  
   After adjustment, every index `k` in `[left, right - 1]` satisfies `deadlines[right] - deadlines[k] <= d`. There are exactly `right - left` such indices, so add that to the answer.

5. **Repeat for all `right`.**  
   Each pair is counted once, at the moment its larger endpoint becomes `right`. No pair is missed because every valid pair belongs to exactly one such window.

6. **Why Two Pointers is the right abstraction.**  
   The validity condition is monotonic under sorted order: once an index is too far left for a given `right`, it will remain too far left for all larger `right`. That monotonicity is exactly what makes the sliding window linear after sorting.

## 📊 Worked Example
Example: `deadlines = [12, 5, 9, 13, 20], d = 4`

Sorted: `[5, 9, 12, 13, 20]`

| right | value | left before fix | left after fix | valid window     | pairs added | total |
|------:|------:|----------------:|---------------:|------------------|------------:|------:|
| 0     | 5     | 0               | 0              | `[5]`            | 0           | 0     |
| 1     | 9     | 0               | 0              | `[5, 9]`         | 1           | 1     |
| 2     | 12    | 0               | 1              | `[9, 12]`        | 1           | 2     |
| 3     | 13    | 1               | 1              | `[9, 12, 13]`    | 2           | 4     |
| 4     | 20    | 1               | 4              | `[20]`           | 0           | 4     |

Interpretation:
- At `right = 3`, the window `[9, 12, 13]` is valid, so `13` forms pairs with both `9` and `12`.
- At `right = 4`, all earlier values are more than `4` away, so no new pairs are added.

Final answer: `4`.

## ⏱ Complexity Analysis
### Time Complexity
Sorting dominates at `O(n log n)`, followed by a linear `O(n)` two-pointer scan because each pointer advances at most `n` times. At `10^6` elements this is still practical in native code; at `10^9`, even sorting becomes a system-level problem requiring distributed or external-memory strategies.

### Space Complexity
The scan itself uses `O(1)` auxiliary space beyond the sort. Total space is therefore `O(1)` extra if sorting in place, or `O(n)` depending on the language/runtime sort implementation. You can reduce memory by sorting the input array directly, trading away preservation of original order.

## 💡 Key Takeaways
- If the condition is based on pairwise distance within a threshold, ask whether sorting turns valid partners into a contiguous range.
- If each right endpoint can be matched against a maximal valid left boundary, this is usually a Two Pointers / sliding window counting problem.
- Use `while`, not `if`, when shrinking the window; a single increment may not restore validity.
- Add `right - left`, not window length, because the current element pairs only with earlier elements, not with itself.
- In production systems, monotonic windows are valuable because they replace combinatorial pair checks with predictable sequential scans that scale with memory locality and partitioned processing.

## 🚀 Variations & Further Practice
- Count pairs with sum in a range `[L, R]` instead of difference `<= d` — same sorting foundation, but the counting logic requires bounding two conditions or subtracting two cumulative counts.
- Count triplets where `max - min <= d` — the window remains monotonic, but combinatorics shift from adding `window_size - 1` to counting `C(window_size - 1, 2)`.
- Process an online stream of deadlines with inserts and rolling pair counts — sorting is no longer enough; you need balanced trees, Fenwick trees, or bucketed structures to maintain threshold counts dynamically.