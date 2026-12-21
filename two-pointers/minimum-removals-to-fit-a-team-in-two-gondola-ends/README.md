# Minimum Removals to Fit a Team in Two Gondola Ends

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Sliding Window

---

## 🗂 Problem Overview
Given an array of employee weights and a safety limit, return the minimum number of employees to remove so the remaining group has `max(weight) - min(weight) <= limit`. The remaining employees may be reordered arbitrarily, so only the chosen subset matters. The non-trivial part is scale: with up to `200000` employees, checking all subsets or all pairwise ranges is infeasible. The problem reduces to finding the largest subset whose values fit inside a range of width `limit`.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must retain the largest feasible cohort under a bounded spread constraint. Examples include batching requests by latency tolerance in streaming pipelines, grouping jobs by memory footprint in schedulers, selecting replicas with bounded clock skew in distributed systems, and forming pricing or ranking buckets in search and ads systems. At scale, brute-force grouping collapses under quadratic scans. Sorting plus a monotonic window turns a combinatorial selection problem into a predictable, cache-friendly pass, enabling deterministic throughput, simpler correctness reasoning, and lower tail latency under large input volumes.

## 🔍 Problem Statement
You are given an integer array `weights` and an integer `limit`.

You may remove any number of employees before boarding. The remaining employees must all ride together in one gondola cabin, and after removals they can be arranged in any order. A group is valid if the difference between its heaviest and lightest employee is at most `limit`.

Return the minimum number of employees that must be removed.

Equivalent formulation: find the largest subset of `weights` whose values all lie within some interval of size `limit`, then subtract that subset size from `weights.length`.

**Constraints**
- `1 <= weights.length <= 200000`
- `1 <= weights[i] <= 10^9`
- `0 <= limit <= 10^9`

**Examples**
- `weights = [72, 81, 75, 90, 77], limit = 8` → `2`
- `weights = [60, 62, 63, 64, 68, 69], limit = 4` → `2`

The input size rules out quadratic pair checking and strongly suggests an `O(n log n)` or `O(n)`-after-sort solution.

## 🪜 How to Solve This
1. Read the condition carefully → order does **not** matter after removals. That means this is not about seating simulation; it is about selecting a subset.
2. Rephrase the goal → keep as many employees as possible such that the lightest and heaviest kept weights differ by at most `limit`.
3. Notice a key simplification → once weights are sorted, any valid subset maximizing size will appear as a contiguous block in sorted order. If values between two kept endpoints also fit, excluding them never helps.
4. That turns the problem into: find the longest sorted subarray where `weights[right] - weights[left] <= limit`.
5. Longest valid contiguous range in a sorted array is a classic **Two Pointers / Sliding Window** signal.
6. Move `right` forward to expand the candidate group. If the range becomes invalid, move `left` forward until validity is restored.
7. Track the maximum window size seen. The answer is `n - maxWindow`.

This is the natural path because sorting gives order, and the bounded spread condition depends only on the current minimum and maximum.

## 🧩 Algorithm Walkthrough
1. **Sort the array.**  
   After sorting, any candidate group can be reasoned about by its endpoints. This is correct because if `weights[i]` and `weights[j]` fit within `limit`, then every value between them in sorted order also lies within that same range. The invariant created by sorting is that window endpoints define the full min/max spread.

2. **Initialize two pointers: `left = 0`, `best = 0`.**  
   Iterate `right` from `0` to `n - 1`. The window `[left, right]` represents the current candidate group in sorted order.

3. **Expand with `right`.**  
   Each step adds one heavier or equal employee to the window. Because the array is sorted, only the difference `weights[right] - weights[left]` matters for validity.

4. **Shrink while invalid.**  
   While `weights[right] - weights[left] > limit`, increment `left`. This restores the invariant: the current window is always the largest valid window ending at `right`. No earlier `left` can work once the spread exceeds `limit`.

5. **Update the best valid window size.**  
   Compute `right - left + 1` and maximize `best`. This captures the largest keepable group seen so far.

6. **Return removals.**  
   The minimum removals are `n - best`. This is optimal because every valid solution corresponds to some valid sorted window, and the algorithm enumerates the maximal one for each `right`.

This is a canonical **Two Pointers / Sliding Window on sorted data** pattern: monotonic movement, no backtracking, and linear scan after sort.

## 📊 Worked Example
Example: `weights = [72, 81, 75, 90, 77], limit = 8`

Sorted: `[72, 75, 77, 81, 90]`

| right | weight[right] | left after shrink | window         | spread | best |
|------:|---------------:|------------------:|----------------|-------:|-----:|
| 0     | 72             | 0                 | [72]           | 0      | 1    |
| 1     | 75             | 0                 | [72, 75]       | 3      | 2    |
| 2     | 77             | 0                 | [72, 75, 77]   | 5      | 3    |
| 3     | 81             | 1                 | [75, 77, 81]   | 6      | 3    |
| 4     | 90             | 4                 | [90]           | 0      | 3    |

Trace:
1. Grow from `72` to `77`; spread stays within `8`.
2. Adding `81` makes spread `81 - 72 = 9`, so move `left` to `75`.
3. Adding `90` breaks the window repeatedly until only `[90]` remains valid.
4. Largest valid window size is `3`, so removals = `5 - 3 = 2`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` due to sorting, followed by an `O(n)` two-pointer scan. The scan is linear because each pointer advances at most `n` times. At `10^6` elements this is still practical in most runtimes; at `10^9`, the sort itself becomes the dominant operational and memory bottleneck.

### Space Complexity
`O(1)` auxiliary space beyond the sort, if sorting in place is allowed. In languages or libraries where sort allocates temporary buffers, practical space may be `O(log n)` to `O(n)`. Reducing that further generally means trading implementation simplicity for custom in-place sorting behavior.

## 💡 Key Takeaways
- If the objective is “keep the largest subset where max-min stays bounded,” sorting often converts subset selection into a contiguous-window problem.
- When validity depends only on the smallest and largest values in a sorted region, Two Pointers is usually the right abstraction.
- The answer is **not** the size of the last valid window; it is `n - maxWindow` over the entire scan.
- Be careful with the invalidity condition: shrink while `weights[right] - weights[left] > limit`, not `>= limit`, because equality is allowed.
- The transferable design insight: impose order first, then exploit monotonicity to replace repeated global checks with a single forward pass.

## 🚀 Variations & Further Practice
- Allow multiple gondolas and ask for the minimum number of cabins needed when each cabin must satisfy the same max-min constraint. The twist is partitioning into multiple valid windows rather than selecting one best window.
- Make the stream online: weights arrive continuously, and you must maintain the largest valid cohort over a sliding time horizon. The twist is supporting insertion and expiration, which typically requires balanced trees or monotonic structures instead of one static sort.
- Replace the max-min constraint with a budget on total adjustment cost to normalize weights into a target range. The twist is that endpoints alone no longer determine validity; prefix sums or median-based reasoning becomes necessary.