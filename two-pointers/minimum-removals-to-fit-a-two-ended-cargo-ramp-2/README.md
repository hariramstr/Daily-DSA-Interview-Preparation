# Minimum Removals to Fit a Two-Ended Cargo Ramp

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sliding Window, Monotonic Queue

---

## 🗂 Problem Overview
Given an array of container heights, remove items only from the left or right ends until the remaining contiguous block has `max - min <= limit`. Return the minimum number of removals. This is equivalent to finding the longest contiguous subarray whose maximum and minimum differ by at most `limit`, then subtracting its length from `n`. The challenge is scale: with up to 200,000 elements, recomputing min/max for every candidate window is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must preserve order while trimming noisy edges under bounded variance constraints. Examples include streaming pipelines keeping the longest stable latency segment, search/ranking systems isolating contiguous score bands, market data processing detecting valid price windows, and observability backends finding longest periods where spread stays within SLA tolerance. At scale, naive rescans of every interval collapse under quadratic behavior and cache-unfriendly access. The monotonic-queue sliding-window approach turns repeated range-extrema queries into amortized O(1) updates, enabling linear scans over large streams and making bounded-window validation feasible in hot paths.

## 🔍 Problem Statement
You are given an integer array `heights` and an integer `limit`. You may repeatedly remove one element from either the left end or the right end. After all removals, the remaining elements must form a contiguous block from the original array. The block is valid if:

`max(remaining) - min(remaining) <= limit`

Return the minimum number of removals needed.

Constraints:

- `1 <= heights.length <= 200000`
- `0 <= heights[i] <= 1000000000`
- `0 <= limit <= 1000000000`

Examples:

- `heights = [8, 1, 4, 7, 6], limit = 3` → `2`
- `heights = [10, 3, 5, 6, 12, 8, 9], limit = 4` → `3`

Edge cases matter: a single remaining element is always valid; if the full array already satisfies the bound, answer is `0`. The key constraint is input size, which rules out checking all subarrays or recomputing extrema per window.

## 🪜 How to Solve This
1. Read the removal rule carefully → removing only from the two ends means the final result is not an arbitrary subsequence; it is some contiguous subarray.

2. Reframe the objective → minimizing removals is the same as maximizing the length of a valid contiguous block. If the longest valid block has length `L`, the answer is `n - L`.

3. Now the problem becomes: find the longest subarray where `max - min <= limit`.

4. That immediately suggests a sliding window: expand the right boundary, and whenever the window becomes invalid, move the left boundary until it is valid again.

5. The blocker is maintaining `max` and `min` efficiently while the window moves. A plain two-pointer scan is not enough if each adjustment requires rescanning the window.

6. Use two monotonic deques:
   - decreasing deque for the current maximum
   - increasing deque for the current minimum

7. As each element enters or leaves the window, update the deques in amortized O(1). That gives a full linear scan and makes the longest-valid-window formulation practical at the given scale.

## 🧩 Algorithm Walkthrough
1. **Transform the goal**  
   Let `n = heights.length`. Any valid final state is a contiguous subarray `heights[l..r]`. Removing everything outside it costs `l + (n - 1 - r) = n - (r - l + 1)`. So minimizing removals is equivalent to maximizing valid window length.

2. **Use the Two Pointers pattern**  
   Maintain a window `[left, right]` and expand `right` one step at a time. This is the right abstraction because validity depends on a contiguous range and can be restored by only moving `left` forward.

3. **Track extrema with Monotonic Queues**  
   Keep:
   - `maxDeque`: indices with values in decreasing order
   - `minDeque`: indices with values in increasing order  
   Fronts always hold the current window’s max and min. This invariant avoids rescanning the window.

4. **Insert the new right endpoint**  
   Before pushing `right`, pop smaller values from `maxDeque` and larger values from `minDeque`. Then append `right`. This preserves monotonic order and ensures dominated indices never matter again.

5. **Shrink while invalid**  
   While `heights[maxDeque.front] - heights[minDeque.front] > limit`, increment `left`. If either deque’s front index falls left of the window, pop it. The invariant after shrinking: both deque fronts belong to `[left, right]`, and the window is valid.

6. **Record the best window**  
   After restoring validity, update `best = max(best, right - left + 1)`.

7. **Compute the answer**  
   Return `n - best`. Correctness follows from examining every maximal valid window exactly once and maintaining exact min/max for the active window.

## 📊 Worked Example
Example: `heights = [8, 1, 4, 7, 6]`, `limit = 3`

| right | value | window after shrink | max | min | valid | best |
|---|---:|---|---:|---:|---|---:|
| 0 | 8 | `[8]` | 8 | 8 | yes | 1 |
| 1 | 1 | `[1]` | 1 | 1 | yes | 1 |
| 2 | 4 | `[1, 4]` | 4 | 1 | yes | 2 |
| 3 | 7 | `[4, 7]` | 7 | 4 | yes | 2 |
| 4 | 6 | `[4, 7, 6]` | 7 | 4 | yes | 3 |

Trace notes:

1. At `right = 1`, window `[8,1]` is invalid since `8 - 1 = 7`, so `left` advances to drop `8`.
2. At `right = 3`, window `[1,4,7]` is invalid since `7 - 1 = 6`, so `left` advances past `1`.
3. Final best valid length is `3` from subarray `[4,7,6]`.  
   Minimum removals = `5 - 3 = 2`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index is pushed and popped from each deque at most once, and both pointers move only forward. There is no nested rescanning of windows. This remains practical at `10^6` elements; at `10^9`, linear time is still the lower-bound shape you want, though memory and I/O become the dominant concerns.

### Space Complexity
`O(n)` in the worst case for the two deques, though in practice they store only candidate extrema indices for the active window. You cannot reduce this to constant space without giving up efficient dynamic min/max maintenance and falling back to slower per-window recomputation.

## 💡 Key Takeaways
- If removals are allowed only from array ends, the final state is a contiguous subarray; immediately translate “minimum removals” into “maximum valid window.”
- If a window constraint depends on both current minimum and maximum, plain sliding window is incomplete; look for monotonic deques.
- Store indices, not values, in the deques; you need to know when an element has fallen out of the left side of the window.
- Shrink with `while`, not `if`; one left move may not be enough to restore `max - min <= limit`.
- In production systems, monotonic queues are the right tool when you need streaming range-extrema under moving boundaries without paying repeated scan costs.

## 🚀 Variations & Further Practice
- **Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit**: same core pattern, but framed directly as longest valid window rather than minimum removals.
- **Sliding Window Maximum / Minimum**: simpler variant where the window size is fixed; the twist is learning monotonic queue mechanics without dynamic shrinking.
- **Shortest subarray satisfying a bound on range or cost**: harder because optimization direction changes; shrinking logic and correctness arguments become less intuitive than “maximize valid window.”