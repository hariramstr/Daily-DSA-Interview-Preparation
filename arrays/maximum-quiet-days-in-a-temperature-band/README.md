# Maximum Quiet Days in a Temperature Band

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Sliding Window, Monotonic Queue

---

## 🗂 Problem Overview
Given an integer array `noise` and an integer `limit`, find the maximum length of a contiguous subarray whose maximum and minimum values differ by at most `limit`. The output is a single integer: the longest valid window length. The challenge is maintaining window validity efficiently as it expands and contracts; recomputing min and max for every candidate subarray is too slow for `noise.length` up to `100000`.

## 🌍 Engineering Impact
This pattern shows up in streaming observability, SLO enforcement, market-data smoothing, sensor anomaly detection, and adaptive rate-control systems. You need the longest recent interval where a metric stayed within an acceptable band, without rescanning historical data on every update. At scale, naive min/max recomputation turns into quadratic behavior and collapses under high-throughput streams or large batch windows. A monotonic-queue-backed sliding window preserves exactness while keeping per-event processing amortized constant, which is the difference between real-time operation and backlog growth in production pipelines.

## 🔍 Problem Statement
You are given an array `noise` where `noise[i]` is the measured noise level on day `i`, and an integer `limit`. Return the length of the longest contiguous subarray `noise[l..r]` such that:

`max(noise[l..r]) - min(noise[l..r]) <= limit`

Constraints:

- `1 <= noise.length <= 100000`
- `0 <= noise[i] <= 1000000000`
- `0 <= limit <= 1000000000`

The subarray must be contiguous. Arrays of length `1` are always valid. Repeated values are common and must be handled correctly. Very large `limit` values may make the entire array valid.

Examples:

- `noise = [4, 7, 5, 6, 8, 3, 4], limit = 3` → longest valid length is `4`
- `noise = [10, 10, 11, 12, 9, 10], limit = 2` → longest valid length is `4`

The key constraint is input size: any approach that scans each window to recompute min/max is too expensive.

## 🪜 How to Solve This
1. Read the condition carefully → validity depends only on the current window’s `max` and `min`, not on any more complex aggregate.
2. Since the subarray must be contiguous → think sliding window, not sorting. Sorting destroys adjacency and changes the problem.
3. Try the standard two-pointer idea: expand the right edge, and if the window becomes invalid, move the left edge until it is valid again.
4. The blocker appears immediately: how do we know the current window’s min and max after every move without rescanning the whole window?
5. That points to monotonic queues:
   - one decreasing deque for candidate maximums
   - one increasing deque for candidate minimums
6. When a new value enters, remove worse candidates from the back because they can never become the max/min while this new value remains in the window.
7. When the left edge moves, evict indices from the front if they fall out of the window.
8. Now every element is inserted and removed at most once from each deque → linear time, exact result, no heap cleanup complexity.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window + Monotonic Queue pattern.**  
   Maintain a window `[left, right]` that is always adjusted toward validity. This is the right abstraction because the problem asks for the longest **contiguous** region satisfying a threshold constraint.

2. **Track candidate maximums in a decreasing deque.**  
   Store indices, not values. Before pushing `right`, pop from the back while `noise[back] < noise[right]`. The deque front always holds the index of the current window maximum.

3. **Track candidate minimums in an increasing deque.**  
   Again store indices. Before pushing `right`, pop from the back while `noise[back] > noise[right]`. The deque front always holds the index of the current window minimum.

4. **Expand the window by advancing `right`.**  
   Insert the new index into both deques using the rules above. At this point, `max = noise[maxDeque.front()]` and `min = noise[minDeque.front()]` are available in O(1).

5. **Shrink while invalid.**  
   If `max - min > limit`, increment `left` until the constraint is restored. Before or after incrementing, remove deque fronts whose indices are now `< left`. This preserves the invariant that both deque fronts belong to the active window.

6. **Update the best answer after the window is valid.**  
   Compute `right - left + 1` and maximize the result. Correctness follows from the invariant: after shrinking, `[left, right]` is the longest valid window ending at `right`, so checking every `right` yields the global optimum.

## 📊 Worked Example
Example: `noise = [4, 7, 5, 6, 8, 3, 4]`, `limit = 3`

| right | value | max deque (values) | min deque (values) | left after shrink | valid window |
|---|---:|---|---|---:|---|
| 0 | 4 | [4] | [4] | 0 | [4] len=1 |
| 1 | 7 | [7] | [4,7] | 0 | [4,7] len=2 |
| 2 | 5 | [7,5] | [4,5] | 0 | [4,7,5] len=3 |
| 3 | 6 | [7,6] | [4,5,6] | 0 | [4,7,5,6] len=4 |
| 4 | 8 | [8] | [4,5,6,8] | 1 | [7,5,6,8] len=4 |
| 5 | 3 | [8,3] | [3] | 5 | [3] len=1 |
| 6 | 4 | [4] | [3,4] | 5 | [3,4] len=2 |

Best length is `4`. The critical moment is at `right = 4`: adding `8` makes the window invalid against minimum `4`, so `left` advances until the range fits again.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` amortized. Each index is pushed once and popped at most once from each deque, and the `left` pointer only moves forward. For `10^6` elements this remains practical in a single pass; for `10^9`, the algorithm is still linear but memory bandwidth and input transport dominate system cost.

### Space Complexity
`O(n)` in the worst case for the two deques, though each stores only indices from the active window. This cannot be reduced to constant space while preserving exact online min/max updates; the trade-off for less memory is slower recomputation or approximate summaries.

## 💡 Key Takeaways
- If the problem asks for the longest **contiguous** segment under a threshold and validity can be checked from window extrema, that is a strong sliding-window signal.
- If window validity depends on both current minimum and maximum under frequent updates, monotonic queues are usually the right tool.
- Store **indices**, not just values, or you cannot evict elements correctly when `left` moves past duplicates.
- Update the answer only after shrinking to a valid window; doing it earlier produces off-by-one errors on invalid ranges.
- In production streaming systems, specialized state structures that maintain exact rolling extrema often outperform more generic containers because they align directly with the access pattern.

## 🚀 Variations & Further Practice
- Return the actual subarray boundaries, not just the length; the twist is preserving earliest or lexicographically preferred windows when multiple answers tie.
- Count how many subarrays satisfy `max - min <= limit`; same primitives, but the harder part is converting each valid window into a count contribution.
- Extend to 2D grids or time-bucketed matrices; the conceptual jump is maintaining bounded ranges across nested windows rather than a single linear stream.