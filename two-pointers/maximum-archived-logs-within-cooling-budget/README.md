# Maximum Archived Logs Within Cooling Budget

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sliding Window, Monotonic Queue

---

## 🗂 Problem Overview
Given an array `heat` and a budget `B`, find the largest contiguous subarray whose cooling cost is at most `B`. The cost of window `heat[l..r]` is `window_length * max(window) + sum(window)`. The challenge is that both the running sum and the window maximum change as the window expands and contracts. With `n` up to `200000`, recomputing the maximum for every candidate window is too slow; the solution must maintain both aggregates incrementally.

## 🌍 Engineering Impact
This pattern shows up anywhere systems admit bursts only while a composite resource envelope remains bounded. Examples include stream processors admitting event batches under CPU-plus-memory caps, storage compaction windows constrained by peak I/O and total bytes, and distributed rate-limiters where a shard’s admission cost depends on both cumulative load and worst-case request weight. At scale, naive rescans of each candidate interval collapse under throughput and tail-latency pressure. The sliding-window plus monotonic-queue approach turns repeated “what is the max over the current active range?” into amortized constant work, enabling online decisions over large streams without secondary indexing or expensive segment-tree machinery.

## 🔍 Problem Statement
You are given an integer array `heat` of length `n` and an integer budget `B`. For any contiguous block `heat[l..r]`, define:

`cost(l, r) = (r - l + 1) * max(heat[l..r]) + sum(heat[l..r])`

Return the maximum length of any contiguous subarray whose cost does not exceed `B`.

Constraints:

- `1 <= heat.length <= 200000`
- `1 <= heat[i] <= 10^9`
- `1 <= B <= 10^18`

Examples:

- `heat = [3, 1, 4, 2], B = 16` → `2`
- `heat = [5, 5, 5], B = 20` → `2`

Edge conditions matter: a single element may already exceed `B`, equal values must be handled correctly when maintaining the maximum, and all arithmetic must use 64-bit integers because `length * max + sum` can exceed 32-bit range. The key algorithmic constraint is avoiding `O(n^2)` enumeration or repeated max scans.

## 🪜 How to Solve This
1. Read the cost formula → it depends on a **contiguous** block, so sorting is illegal. This is a window problem.
2. Ask what changes when the window moves → we need `sum(window)` and `max(window)`.
3. `sum(window)` is easy with a running total. The hard part is `max(window)` under both expansion and shrinkage.
4. If we recompute the max after every left-pointer move, worst-case time becomes quadratic. That violates the constraint.
5. This suggests a **monotonic deque**: keep indices in decreasing `heat` order so the front is always the current maximum.
6. Expand the right pointer one log at a time, update sum, and push the new index into the deque while removing smaller trailing values.
7. If the window cost exceeds `B`, shrink from the left until it becomes valid again. While shrinking, remove the deque front if it falls out of the window.
8. Because every index enters and leaves the window once, and enters and leaves the deque once, the whole process is linear.

That chain gets you from “contiguous range with dynamic validity” to “two pointers + monotonic queue” almost mechanically.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Maintain `left = 0`, `runningSum = 0`, `best = 0`, and a deque of indices whose corresponding `heat` values are in non-increasing order.  
   **Invariant:** deque front always stores the index of the maximum element in the current window.

2. **Expand the window with `right`**  
   For each `right` from `0` to `n - 1`, add `heat[right]` to `runningSum`. Then pop indices from the deque’s back while `heat[back] <= heat[right]`, and push `right`.  
   **Why correct:** smaller or equal trailing values can never become the max while `right` remains in the window.

3. **Evaluate current cost**  
   Compute `windowLen = right - left + 1` and `currentMax = heat[deque.front()]`. Cost is `windowLen * currentMax + runningSum`.  
   **Pattern:** this is classic **Sliding Window** with an auxiliary **Monotonic Queue** to answer range-maximum queries online.

4. **Shrink while invalid**  
   While cost exceeds `B`, subtract `heat[left]` from `runningSum`. If `deque.front() == left`, pop it because that max is leaving the window. Increment `left`, then recompute the cost.  
   **Invariant:** after the loop, the window `[left..right]` is the longest valid window ending at `right`.

5. **Record the answer**  
   Update `best = max(best, right - left + 1)`.  
   **Why globally correct:** every feasible window is considered as some suffix of an expanded right boundary, and the left pointer only moves forward, never missing a better candidate.

## 📊 Worked Example
Example: `heat = [3, 1, 4, 2]`, `B = 16`

| right | heat[right] | deque (values) | sum | window `[l..r]` | cost | action |
|---|---:|---|---:|---|---:|---|
| 0 | 3 | [3] | 3 | `[0..0]` | `1*3+3=6` | valid, best=1 |
| 1 | 1 | [3,1] | 4 | `[0..1]` | `2*3+4=10` | valid, best=2 |
| 2 | 4 | [4] | 8 | `[0..2]` | `3*4+8=20` | invalid |
| 2 | 4 | [4] | 5 | `[1..2]` | `2*4+5=13` | shrink once, valid |
| 3 | 2 | [4,2] | 7 | `[1..3]` | `3*4+7=19` | invalid |
| 3 | 2 | [4,2] | 6 | `[2..3]` | `2*4+6=14` | shrink once, valid |

Maximum valid length observed is `2`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index is processed once by the right pointer, removed at most once by the left pointer, pushed into the deque once, and popped from it at most once. That amortized linear behavior is the dominant cost. At `10^6` elements this remains practical; at `10^9`, even linear scan cost becomes a system-level throughput problem.

### Space Complexity
`O(n)` in the worst case for the monotonic deque, though typical occupancy is smaller. The deque owns essentially all auxiliary space beyond a few scalars. Reducing this below linear worst-case would require changing the problem model or accepting slower max queries.

## 💡 Key Takeaways
- If the problem asks for the longest valid **contiguous** range under a budget and validity changes monotonically as the window grows, think two pointers.
- If window validity depends on a dynamic **maximum** or **minimum**, a monotonic deque is often the missing piece that preserves linear time.
- Use 64-bit arithmetic for `length * max + sum`; 32-bit overflow will silently corrupt correctness on valid inputs.
- Be precise when evicting from the deque: remove the front only when its index equals the outgoing `left`, not when values match.
- In production systems, this pattern is really about maintaining a small set of online aggregates so admission control can run at stream speed without rescanning history.

## 🚀 Variations & Further Practice
- Replace `max(window)` with `max(window) - min(window)` or combine both into the budget; now you need two monotonic deques and tighter invariant management.
- Ask for the number of valid subarrays instead of the maximum length; same sliding-window core, but the counting logic changes from `max` tracking to accumulating valid suffix counts.
- Make the cost non-monotone in window size, such as `median(window)` or arbitrary percentile penalties; the simple two-pointer guarantee breaks, forcing heavier data structures or offline processing.