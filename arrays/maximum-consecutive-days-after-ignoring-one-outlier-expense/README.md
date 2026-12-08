# Maximum Consecutive Days After Ignoring One Outlier Expense

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Sliding Window, Monotonic Queue, Two Pointers

---

## 🗂 Problem Overview
Given an array `expenses` and a `budget`, find the longest contiguous range of days whose total cost is within budget after optionally ignoring at most one expense inside that range. Ignoring one day means subtracting the maximum value in the chosen subarray; otherwise the full sum counts. The output is the maximum valid window length. The challenge is scale: `n` can reach `200,000`, so any quadratic scan over subarrays is immediately infeasible.

## 🌍 Engineering Impact
This pattern shows up in rolling-budget analytics, anomaly-tolerant alerting, streaming cost governance, and SLO evaluation where one spike may be discounted. In production, the requirement is rarely “plain moving sum”; it is “moving sum with one tolerated outlier,” “top-k excluded,” or “burst-adjusted usage.” Without the right approach, teams fall back to repeated rescans or heap rebuilds per window, which collapse under high-cardinality streams. A linear-time sliding window plus monotonic queue enables online evaluation, bounded memory, and predictable latency—exactly what matters in financial telemetry, observability pipelines, and quota enforcement services.

## 🔍 Problem Statement
You are given an integer array `expenses` where `expenses[i]` is the amount spent on day `i`, and an integer `budget`. For any contiguous subarray `expenses[l..r]`, its adjusted cost is either:

- the normal sum of the subarray, if no outlier is ignored, or
- `sum(expenses[l..r]) - max(expenses[l..r])`, if one day is ignored.

Return the maximum subarray length whose adjusted cost is `<= budget`.

Constraints:

- `1 <= expenses.length <= 200000`
- `0 <= expenses[i] <= 1000000000`
- `0 <= budget <= 100000000000000`

Examples:

- `expenses = [4, 2, 10, 3, 1], budget = 8` → `4`
- `expenses = [7, 1, 2, 9, 2], budget = 5` → `3`

The key constraint is input size: the solution must avoid enumerating subarrays or recomputing maxima repeatedly.

## 🪜 How to Solve This
1. Start with the definition of adjusted cost: for any window, the best single expense to ignore is always the largest one. That collapses the problem into checking whether `windowSum - windowMax <= budget`.

2. We need the **longest contiguous** window satisfying that inequality. Longest-valid-contiguous-subarray is a classic signal for **sliding window / two pointers**, especially because all values are non-negative.

3. As the right pointer expands, the window sum only increases or stays the same. If the window becomes invalid, moving the left pointer right is the only way to restore validity. That monotonic behavior is what makes two pointers correct.

4. The remaining issue is `windowMax`. Recomputing the maximum on every resize would turn the solution quadratic in the worst case.

5. To maintain the maximum in O(1) amortized time, use a **monotonic decreasing deque** of indices. Its front is always the current window maximum.

6. Now the loop is straightforward: extend right, update sum and deque, shrink left while `sum - max > budget`, and track the largest valid width.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Keep `left = 0`, `sum = 0`, `best = 0`, and a deque storing indices in decreasing order of `expenses` values.  
   **Invariant:** deque front always points to the maximum value in the current window.

2. **Expand the window with `right`**  
   Add `expenses[right]` to `sum`. Before pushing `right` into the deque, pop from the back while the stored value is `<= expenses[right]`. Then push `right`.  
   **Why correct:** smaller trailing values can never become the maximum while `right` remains in the window.

3. **Check window validity**  
   The adjusted cost of the current window is `sum - expenses[deque.front]`, because ignoring one outlier means removing the maximum. This also subsumes the “ignore none” case: subtracting zero extra is never better than subtracting the max when all values are non-negative.

4. **Shrink while invalid**  
   While `sum - expenses[deque.front] > budget`, remove `expenses[left]` from `sum`. If `deque.front == left`, pop it from the front. Then increment `left`.  
   **Invariant:** after shrinking, the deque still contains only indices inside `[left, right]`, in decreasing-value order.

5. **Record answer**  
   Once valid, update `best = max(best, right - left + 1)`.  
   **Why this works:** with non-negative numbers, every valid window found by two pointers is maximal for its right endpoint after the shrink loop finishes.

This is a textbook combination of **Two Pointers + Monotonic Queue**: one structure maintains feasibility, the other maintains the expensive aggregate needed for the feasibility check.

## 📊 Worked Example
Take `expenses = [7, 1, 2, 9, 2]`, `budget = 5`.

| right | value | window `[left..right]` | sum | deque max | adjusted `sum-max` | action |
|---|---:|---|---:|---:|---:|---|
| 0 | 7 | `[0..0]` | 7 | 7 | 0 | valid, best = 1 |
| 1 | 1 | `[0..1]` | 8 | 7 | 1 | valid, best = 2 |
| 2 | 2 | `[0..2]` | 10 | 7 | 3 | valid, best = 3 |
| 3 | 9 | `[0..3]` | 19 | 9 | 10 | invalid → shrink |
| 3 | 9 | `[1..3]` | 12 | 9 | 3 | valid, best = 3 |
| 4 | 2 | `[1..4]` | 14 | 9 | 5 | valid, best = 4? no, length = 4 |

Wait: check carefully. Window `[1,2,9,2]` has sum `14`, ignoring `9` leaves `5`, so length `4` is valid. Final answer is `4` for this trace. The same mechanics apply regardless of where the outlier appears.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index enters and leaves the sliding window once, and each index is pushed to and popped from the monotonic deque at most once. There is no nested rescanning. At `10^6` elements this remains practical; at `10^9`, the algorithm is still linear but data movement and memory bandwidth dominate.

### Space Complexity
`O(n)` in the worst case for the deque, though in practice it stores only candidate maxima for the current window. The auxiliary space is entirely owned by that deque. It cannot be reduced to `O(1)` without sacrificing linear-time maximum maintenance.

## 💡 Key Takeaways
- If the problem asks for the longest contiguous range under a threshold and all values are non-negative, think sliding window before considering DP or binary search.
- If each window needs a running maximum, minimum, or similar extremum, pair two pointers with a monotonic deque instead of rescanning the window.
- The validity check is `sum - currentMax <= budget`, not “remove any arbitrary element”; the ignored outlier is always the maximum.
- Be careful to evict deque indices when `left` passes them; stale maxima are the most common correctness bug here.
- In production systems, anomaly-tolerant rolling checks are often just standard window constraints plus one maintained extremum; the right abstraction avoids per-window recomputation.

## 🚀 Variations & Further Practice
- Allow ignoring up to `k` outlier expenses instead of one. The twist is maintaining the sum of the top `k` values in a moving window, which usually requires balanced trees or indexed heaps rather than a single deque.
- Replace “ignore the maximum” with “ignore one arbitrary day only if it exceeds a threshold.” The harder part is that feasibility now depends on both count and value distribution, not just the maximum.
- Ask for the number of valid subarrays instead of the maximum length. Same sliding-window core, but the counting logic changes from tracking width maxima to accumulating valid suffix counts.