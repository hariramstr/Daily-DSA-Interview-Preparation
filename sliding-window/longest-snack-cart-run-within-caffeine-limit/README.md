# Longest Snack Cart Run Within Caffeine Limit

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Array, Two Pointers

---

## 🗂 Problem Overview
Given an array `drinks` of non-negative caffeine values and an integer `limit`, find the maximum length of any contiguous subarray whose sum is at most `limit`. The output is a single integer: the longest valid run length. The problem is non-trivial because `drinks.length` can reach `100000`, which rules out checking all subarrays. The non-negative constraint is the key property that makes an efficient sliding-window solution possible.

## 🌍 Engineering Impact
This pattern shows up anywhere systems must maintain the longest valid contiguous span under an additive budget. Examples include streaming pipelines enforcing byte or latency budgets, distributed rate-limiters tracking request cost within rolling batches, ad-serving systems packing impressions under spend caps, and log ingestion systems grouping events under memory thresholds. Without this approach, implementations degrade into quadratic scans or expensive recomputation, which collapses under sustained throughput. With a sliding window, you get predictable linear behavior, constant auxiliary space, and a clean invariant that composes well in online and near-real-time processing paths.

## 🔍 Problem Statement
You are given an integer array `drinks`, where `drinks[i]` is the caffeine amount of the `i`-th purchased drink, and an integer `limit`, the maximum total caffeine allowed in one promotional bundle. Return the length of the longest contiguous sequence whose sum is less than or equal to `limit`.

Constraints:

- `1 <= drinks.length <= 100000`
- `0 <= drinks[i] <= 10000`
- `0 <= limit <= 1000000000`
- All caffeine values are non-negative

Examples:

- `drinks = [40, 30, 20, 50, 10]`, `limit = 80` → `3`  
  Valid length-3 bundle: `[20, 50, 10]` with sum `80`.

- `drinks = [15, 15, 15, 15]`, `limit = 30` → `2`  
  Any 2 consecutive drinks fit; any 3 exceed the limit.

The algorithmic driver is the input size: an `O(n^2)` subarray scan is too slow, so the solution must exploit the non-negative values to maintain validity incrementally.

## 🪜 How to Solve This
1. Read the problem → we need the **longest contiguous** segment under a **sum constraint**. That immediately suggests a moving range, not sorting or dynamic programming.

2. Notice the critical property → all values are **non-negative**. That means if a window sum is too large, extending it further can never fix it; only shrinking from the left can reduce the sum.

3. That monotonic behavior points to **Sliding Window / Two Pointers**. Keep a left pointer, expand the right pointer one element at a time, and track the running sum.

4. Each time the sum exceeds `limit`, move the left pointer rightward until the window becomes valid again. Because values are non-negative, once valid, the current window is the longest valid window ending at this `right`.

5. Record the maximum window length seen during the scan.

6. Why this works → every element enters the window once and leaves once. No backtracking, no nested rescans, no prefix-sum search structure needed.

This is the standard “expand until invalid, shrink until valid” pattern for additive constraints over non-negative arrays.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Set `left = 0`, `sum = 0`, and `best = 0`.  
   This defines an empty window `[left, right]` that will grow as we scan. The invariant we want after each adjustment is: the current window sum is `<= limit`.

2. **Expand with the right pointer**  
   For each index `right` from `0` to `n - 1`, add `drinks[right]` to `sum`.  
   This considers every possible window ending at `right`. We do not skip candidates; we only defer validation until after expansion.

3. **Restore validity by shrinking from the left**  
   While `sum > limit`, subtract `drinks[left]` from `sum` and increment `left`.  
   This is correct because all values are non-negative, so removing items from the left is the only way to reduce the sum. Once the loop ends, `[left, right]` is the longest valid window ending at `right`.

4. **Update the answer**  
   Compute `right - left + 1` and update `best` if larger.  
   Because the window is valid and as wide as possible for this `right`, this length is a legitimate candidate for the global maximum.

5. **Return `best` after the scan completes**  
   The pattern is explicitly **Sliding Window / Two Pointers**. It is the right abstraction because the validity condition is monotone under expansion and contraction when array values are non-negative.

## 📊 Worked Example
Example: `drinks = [40, 30, 20, 50, 10]`, `limit = 80`

| right | drinks[right] | sum after add | left after shrink | valid window      | length | best |
|------:|---------------:|--------------:|------------------:|------------------|-------:|-----:|
| 0     | 40             | 40            | 0                 | `[40]`           | 1      | 1    |
| 1     | 30             | 70            | 0                 | `[40, 30]`       | 2      | 2    |
| 2     | 20             | 90            | 1                 | `[30, 20]`       | 2      | 2    |
| 3     | 50             | 100           | 2                 | `[20, 50]`       | 2      | 2    |
| 4     | 10             | 80            | 2                 | `[20, 50, 10]`   | 3      | 3    |

Trace summary: expand rightward, and whenever the sum crosses `80`, advance `left` until the window is valid again. The final best length is `3`, from the subarray `[20, 50, 10]`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each element is added to the running sum once when the right pointer advances and removed at most once when the left pointer advances. There is no nested reprocessing. At `10^6` elements this remains practical; at `10^9`, linear time is still expensive but fundamentally better than any quadratic alternative.

### Space Complexity
`O(1)`. The algorithm stores only a few scalar variables: two pointers, a running sum, and the best length. No auxiliary array or heap is required. Space cannot be meaningfully reduced further without losing the ability to track the active window state.

## 💡 Key Takeaways
- If the problem asks for a longest or shortest **contiguous** range under a threshold and values are non-negative, think sliding window immediately.
- “Expand until invalid, shrink until valid” is the recognition signal for Two Pointers on additive constraints.
- Update the answer **after** restoring `sum <= limit`; updating before shrink produces invalid window lengths.
- Be careful with window length calculation: for inclusive pointers, it is `right - left + 1`, not `right - left`.
- The production-grade insight is exploiting monotonicity in constraints to replace recomputation with incremental state maintenance.

## 🚀 Variations & Further Practice
- **Shortest subarray with sum at least `K`**: harder because the objective flips and often requires prefix sums plus a monotonic deque.
- **Longest subarray with sum at most `K` when negatives are allowed**: standard sliding window breaks because shrinking is no longer monotone; requires prefix-sum-based techniques.
- **Count of subarrays with sum at most `K`**: same window idea, but instead of tracking max length, accumulate how many valid windows end at each `right`.