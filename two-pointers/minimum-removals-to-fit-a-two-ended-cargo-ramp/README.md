# Minimum Removals to Fit a Two-Ended Cargo Ramp

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sliding Window, Monotonic Queue

---

## 🗂 Problem Overview
Given an array `weights` and a threshold `limit`, remove the fewest containers from only the left or right ends so the remaining contiguous block satisfies `max - min <= limit`. Because end removals leave a middle segment, the problem reduces to finding the longest contiguous subarray whose maximum and minimum differ by at most `limit`. The challenge is doing this under `n <= 2 * 10^5`, where brute-force range checks are too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must preserve a contiguous operating window while enforcing a bounded spread: streaming pipelines keeping only stable latency intervals, market-data systems selecting valid quote windows, observability backends trimming noisy edges from time-series segments, or schedulers finding the longest safe execution band under resource variance constraints. At scale, naive recomputation of min/max per candidate window collapses under throughput and tail-latency pressure. The monotonic-queue approach turns repeated range validation into amortized O(1) updates, which is the difference between a production-safe linear scan and an algorithm that degrades catastrophically on large inputs.

## 🔍 Problem Statement
You are given an integer array `weights` where `weights[i]` is the weight of the `i`-th container, and an integer `limit`. You may repeatedly remove containers only from the current left end or right end of the array. After removals, the remaining containers must form a contiguous subarray whose heaviest and lightest weights differ by at most `limit`.

Return the minimum number of removals required.

Equivalent formulation: find the longest contiguous subarray such that `max(subarray) - min(subarray) <= limit`, then return `weights.length - longestLength`.

Constraints:
- `1 <= weights.length <= 2 * 10^5`
- `0 <= weights[i] <= 10^9`
- `0 <= limit <= 10^9`

Examples:
- `weights = [8, 2, 4, 7], limit = 4` → `2`
- `weights = [10, 1, 2, 4, 7, 2], limit = 5` → `2`

The key constraint is input size: any approach worse than near-linear time will not hold.

## 🪜 How to Solve This
1. Start from the removal rule → removing only from the two ends means whatever survives must be one contiguous middle segment.
2. Reframe the objective → minimizing removals is the same as maximizing the length of that valid middle segment.
3. Now the problem becomes: find the longest subarray where `max - min <= limit`.
4. That suggests a sliding window, because validity depends on a contiguous range and the window only needs to move forward.
5. The blocker is range statistics → a normal sliding window can track sums easily, but here we need current min and max while elements both enter and leave.
6. That points to monotonic queues:
   - one decreasing deque for the maximum,
   - one increasing deque for the minimum.
7. As the right pointer expands, push the new value into both deques while preserving monotonic order.
8. If `max - min > limit`, advance the left pointer until the window is valid again, evicting deque fronts when they fall out of range.
9. Track the largest valid window seen. Final answer is `n - bestWindowLength`.

Once you see “longest valid contiguous range under moving min/max,” the monotonic-queue sliding window is the natural tool.

## 🧩 Algorithm Walkthrough
1. **Initialize a sliding window** with `left = 0`, `best = 0`, and two deques storing indices:
   - `maxDeque`: values in decreasing order
   - `minDeque`: values in increasing order  
   This is the classic **Two Pointers + Monotonic Queue** pattern.

2. **Expand with the right pointer** from `0` to `n - 1`. For each `right`:
   - Pop from the back of `maxDeque` while `weights[last] < weights[right]`
   - Pop from the back of `minDeque` while `weights[last] > weights[right]`
   - Push `right` into both deques  
   This maintains the invariant that deque fronts always represent the max and min of the current window.

3. **Check window validity** using:
   `weights[maxDeque[0]] - weights[minDeque[0]] <= limit`  
   If true, the current window is safe.

4. **Shrink from the left when invalid**. While the difference exceeds `limit`:
   - If `maxDeque[0] == left`, pop its front
   - If `minDeque[0] == left`, pop its front
   - Increment `left`  
   This restores validity while preserving O(1) amortized updates.

5. **Record the best valid window** after each expansion:
   `best = max(best, right - left + 1)`  
   Correctness follows from the invariant that after shrinking, `[left, right]` is the longest valid window ending at `right`.

6. **Convert longest-kept segment to removals**:
   `answer = n - best`  
   Because every valid result must be a contiguous middle segment, keeping the longest such segment minimizes end removals.

## 📊 Worked Example
Example: `weights = [10, 1, 2, 4, 7, 2]`, `limit = 5`

| right | value | window after shrink | max | min | valid | best |
|---|---:|---|---:|---:|---|---:|
| 0 | 10 | `[10]` | 10 | 10 | yes | 1 |
| 1 | 1  | `[1]` | 1  | 1  | yes | 1 |
| 2 | 2  | `[1,2]` | 2 | 1 | yes | 2 |
| 3 | 4  | `[1,2,4]` | 4 | 1 | yes | 3 |
| 4 | 7  | `[2,4,7]` | 7 | 2 | yes | 3 |
| 5 | 2  | `[2,4,7,2]` | 7 | 2 | yes | 4 |

Trace detail:
1. At `right = 1`, `[10,1]` is invalid since `10 - 1 = 9`, so `left` moves to `1`.
2. At `right = 4`, `[1,2,4,7]` is invalid since `7 - 1 = 6`, so `left` advances past `1`.
3. The longest valid window is `[2,4,7,2]`, length `4`.

Answer: `6 - 4 = 2`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index is inserted into and removed from each deque at most once, and both pointers move only forward. That linear bound remains practical at `10^6` elements; at `10^9`, even optimal asymptotics become infeasible in memory and wall-clock terms, so the algorithm is asymptotically right but system-level constraints dominate.

### Space Complexity
`O(n)` in the worst case, owned by the two deques storing candidate indices. In practice, deque size is bounded by window structure, but worst-case monotonic input can retain many indices. You cannot reduce this to `O(1)` without losing efficient min/max eviction under a moving left boundary.

## 💡 Key Takeaways
- If removals are allowed only from array ends, ask whether the real problem is “keep the longest valid contiguous middle segment.”
- When a sliding window needs dynamic `min` and `max`, monotonic queues are the signal; heaps alone do not handle stale elements cleanly enough for tight linear bounds.
- Store indices, not values, in the deques; you need to know when an element exits the window as `left` advances.
- Update the answer only after shrinking invalid windows; otherwise you will count ranges that still violate `max - min <= limit`.
- The production lesson is broader than the puzzle: when a moving range needs repeated extrema queries, maintain incremental state instead of recomputing global properties per candidate window.

## 🚀 Variations & Further Practice
- **Longest Continuous Subarray With Absolute Diff Less Than or Equal to Limit**: same core problem without the end-removal framing; useful for recognizing the equivalence directly.
- **Sliding Window Median / quantile-constrained windows**: harder because monotonic queues no longer suffice; you need balanced trees, indexed heaps, or order-statistics structures.
- **2D window validity over matrices**: extend bounded-spread windows to submatrices; the conceptual twist is maintaining row/column extrema across two moving dimensions.