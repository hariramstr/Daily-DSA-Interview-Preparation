# Longest Expense Run Within Daily Budget Drift

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Sliding Window, Monotonic Queue

---

## 🗂 Problem Overview
Given an integer array `expenses` and an integer `limit`, find the maximum length of a contiguous subarray whose internal spread stays bounded: `max(window) - min(window) <= limit`. The output is a single integer length. The challenge is not correctness but scale: with up to `200000` elements, checking every subarray or recomputing min/max per window is too slow, so the solution must maintain window extrema incrementally.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need to validate bounded drift over rolling intervals: anomaly detection in observability pipelines, spend or latency guardrails in streaming analytics, admission control in rate-limiters, and market-data smoothing in trading systems. At scale, the failure mode is usually not logic but throughput collapse from repeated scans of overlapping windows. The right approach turns an apparent quadratic search into a linear streaming pass, which matters when the same primitive sits inside a larger online pipeline, alerting rule engine, or real-time dashboard backend.

## 🔍 Problem Statement
You are given an array `expenses` where `expenses[i]` is the operating expense recorded on day `i`, and an integer `limit` representing the maximum allowed budget drift within a stable run.

Return the length of the longest contiguous subarray `expenses[l..r]` such that:

`max(expenses[l..r]) - min(expenses[l..r]) <= limit`

Constraints:

- `1 <= expenses.length <= 200000`
- `0 <= expenses[i] <= 1000000000`
- `0 <= limit <= 1000000000`

Examples:

- `expenses = [18, 21, 20, 19, 24, 22], limit = 3` → `4`
- `expenses = [7, 7, 7, 10, 8, 9, 6], limit = 2` → `4`

Edge cases matter: all equal values, `limit = 0`, strictly increasing or decreasing arrays, and large values near `10^9`. The key constraint is input size: any approach worse than near-linear time will not hold up.

## 🪜 How to Solve This
1. Read the condition carefully → it applies to a **contiguous** range, so this is a window problem, not sorting or global min/max.

2. Notice what makes a window valid → only its current **maximum** and **minimum** matter. Everything else is irrelevant to the validity check.

3. Try a standard sliding window → expand the right boundary one element at a time. If the spread exceeds `limit`, move the left boundary until the window becomes valid again.

4. The bottleneck appears immediately → every time the window changes, we need fast access to its max and min. Recomputing them by scanning the window would degrade to quadratic time.

5. That suggests two monotonic queues:
   - one decreasing deque to expose the current maximum,
   - one increasing deque to expose the current minimum.

6. As each new value arrives, remove dominated values from the back of the appropriate deque, then append the new index.

7. When shrinking from the left, discard deque fronts that have fallen out of the window.

8. Now every element is inserted and removed at most once per deque → linear time, which is exactly what the constraints demand.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` and grow `right` across the array. This is the right abstraction because the problem asks for the longest **contiguous** segment satisfying a predicate.

2. **Track maxima with a decreasing deque.**  
   Store indices whose values are in non-increasing order. Before pushing `right`, pop from the back while `expenses[back] < expenses[right]`. The front always holds the index of the maximum value in the current window.

3. **Track minima with an increasing deque.**  
   Store indices whose values are in non-decreasing order. Before pushing `right`, pop from the back while `expenses[back] > expenses[right]`. The front always holds the index of the minimum value.

4. **Expand first, then validate.**  
   After inserting `right` into both deques, check whether  
   `expenses[maxDeque.front] - expenses[minDeque.front] > limit`.  
   If so, the window is invalid and must be shrunk from the left.

5. **Shrink until the invariant is restored.**  
   Increment `left` while invalid. Before or after moving `left`, remove deque fronts whose indices are now `< left`. This preserves the invariant that both deque fronts belong to the current window.

6. **Record the best valid window length.**  
   Once the spread is within `limit`, update `answer = max(answer, right - left + 1)`.

7. **Why this is correct.**  
   The deques always expose the true max and min of the current window, and the window is always shrunk to the smallest valid left boundary for each `right`. Therefore every maximal valid window ending at `right` is considered, and the global maximum length is found.

## 📊 Worked Example
Example: `expenses = [18, 21, 20, 19, 24, 22]`, `limit = 3`

| right | value | window after adjustment | max | min | valid | best |
|---|---:|---|---:|---:|---:|---:|
| 0 | 18 | `[18]` | 18 | 18 | yes | 1 |
| 1 | 21 | `[18, 21]` | 21 | 18 | yes | 2 |
| 2 | 20 | `[18, 21, 20]` | 21 | 18 | yes | 3 |
| 3 | 19 | `[18, 21, 20, 19]` | 21 | 18 | yes | 4 |
| 4 | 24 | invalid at first (`24-18=6`) → shrink to `[24]` | 24 | 24 | yes | 4 |
| 5 | 22 | `[24, 22]` | 24 | 22 | yes | 4 |

Trace intuition:
- Up to index `3`, the spread stays within `3`, so the best grows to `4`.
- Adding `24` breaks the constraint, so `left` advances repeatedly until all earlier smaller values leave the window.
- The remaining windows are valid but shorter, so the final answer stays `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index is pushed and popped at most once from the max deque and once from the min deque. There is no nested rescanning of the window. At `10^6` elements this remains practical; at `10^9`, linear work is still too large in absolute terms, but asymptotically this is the right bound.

### Space Complexity
`O(n)` in the worst case, owned by the two deques storing candidate indices. In practice they often hold far fewer elements, but worst-case monotonic inputs can retain many indices. You cannot reduce this without sacrificing constant-time access to both window extrema.

## 💡 Key Takeaways
- If the problem asks for the longest **contiguous** range under a dynamic validity rule, start with sliding window before considering heavier structures.
- If window validity depends only on current **min/max**, that is a strong signal for monotonic deques rather than heaps or repeated scans.
- Store **indices**, not values, so you can evict elements precisely when they fall out of the left boundary.
- Be careful about the shrink condition: invalidate on `max - min > limit`, not `>= limit`; equality is still valid.
- In production streaming systems, maintaining just the state needed for a window predicate is often the difference between linear online processing and an unusable recomputation-heavy design.

## 🚀 Variations & Further Practice
- **Sliding Window Maximum / Minimum**: same monotonic deque core, but the task is to emit extrema for every fixed-size window rather than validate a variable-size one.
- **Longest subarray with absolute difference less than or equal to limit using balanced BST / multiset**: same goal, but implemented with ordered maps; conceptually simpler, asymptotically worse at `O(n log n)`.
- **Shortest subarray meeting a threshold with mixed constraints**: harder because the window predicate may stop being monotonic, so standard expand-then-shrink logic no longer applies directly.