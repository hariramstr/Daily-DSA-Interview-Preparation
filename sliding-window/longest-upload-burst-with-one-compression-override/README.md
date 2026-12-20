# Longest Upload Burst With One Compression Override

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Monotonic Queue, Prefix Sum

---

## 🗂 Problem Overview
Given an array `chunks` and a bandwidth budget `B`, find the maximum-length contiguous subarray whose effective cost is at most `B`. A window’s raw cost is its sum, but you may apply a one-time compression override to at most one element in that window, reducing chunk `x` to `ceil(x/2)`, equivalently subtracting `floor(x/2)` from the window sum. The challenge is that validity depends on both the running sum and the maximum reducible amount inside the current window.

## 🌍 Engineering Impact
This pattern shows up anywhere admission control depends on aggregate load plus a bounded “best-effort” optimization. Examples include streaming pipelines with one expensive record eligible for compression, distributed rate-limiters with one burst credit per interval, storage compaction windows with one high-gain rewrite, and query planners allowed one selective pushdown or cache hit. At scale, brute-force window evaluation collapses under cardinality and latency constraints. The right abstraction lets you maintain rolling feasibility online, turning an otherwise quadratic search into a linear pass suitable for hot-path schedulers, traffic shapers, and ingestion controllers.

## 🔍 Problem Statement
You are given an integer array `chunks` where `chunks[i]` is the size in MB of the `i`-th uploaded video chunk, and an integer budget `B`. Return the maximum length of a contiguous subarray whose effective total cost is at most `B`.

For any chosen window:
- Raw cost = sum of all elements in the window.
- You may compress at most one element `x`.
- Its contribution becomes `ceil(x / 2)`, so the reduction is `floor(x / 2)`.
- Effective cost = `sum(window) - max(floor(chunks[i] / 2))` over the window.
- You may also skip the override.

Constraints:
- `1 <= chunks.length <= 200000`
- `1 <= chunks[i] <= 1000000000`
- `1 <= B <= 100000000000000`

Examples:
- `chunks = [8,3,6,2,7], B = 16` → `4`
- `chunks = [5,5,5,5], B = 12` → `2`

The key constraint is `n = 2e5`: anything quadratic is dead on arrival.

## 🪜 How to Solve This
1. Start with the window condition, not the answer: a window is valid if  
   `sum(window) - max_reduction(window) <= B`.

2. Notice the structure: as you extend the right boundary, the sum only increases, and the best available reduction is just the maximum `floor(x/2)` inside the window.

3. That immediately suggests a sliding window: keep expanding right, and whenever the effective cost exceeds `B`, move left until the window becomes valid again.

4. The remaining problem is maintaining `max_reduction(window)` while elements enter from the right and leave from the left.

5. A plain max-heap can work in `O(n log n)` with lazy deletion, but this is a classic monotonic deque case: maintain reductions in decreasing order so the front is always the maximum.

6. Each index enters and leaves the deque once, so both the sum and the max reduction are maintained online in amortized `O(1)` per step.

7. Once the window is valid, update the best length. That is enough because for each right endpoint, the left pointer is the smallest valid one.

## 🧩 Algorithm Walkthrough
1. **Precompute per-element reduction.**  
   For each `chunks[i]`, define `reduction[i] = chunks[i] / 2` using integer division, i.e. `floor(chunks[i]/2)`. This is exactly the gain from applying the override to that chunk. The window’s optimal override is therefore the maximum `reduction` in the window.

2. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]`, a running `sum`, and a deque of indices whose `reduction` values are in non-increasing order. This is the right abstraction because the feasibility predicate depends on a contiguous range and changes monotonically as `left` and `right` move.

3. **Extend the window to the right.**  
   Add `chunks[right]` to `sum`. Before pushing `right` into the deque, pop from the back while `reduction[back] <= reduction[right]`. This preserves the invariant that the deque is decreasing, so its front always holds the maximum reduction in the current window.

4. **Shrink while invalid.**  
   The effective cost is `sum - reduction[deque.front()]` if the deque is non-empty. While this value exceeds `B`, advance `left`: subtract `chunks[left]` from `sum`, and if `deque.front() == left`, pop it because that candidate left the window.

5. **Record the best answer.**  
   After shrinking, `[left, right]` is the longest valid window ending at `right`, so update `answer = max(answer, right - left + 1)`.

6. **Why this is correct.**  
   The deque always contains exactly the undominated reduction candidates still inside the window, and its front is the best override available. The left pointer only moves forward, so each element is processed a constant number of times.

## 📊 Worked Example
Example: `chunks = [8, 3, 6, 2, 7]`, `B = 16`  
Reductions: `[4, 1, 3, 1, 3]`

| right | chunk | sum | deque (idx:reduction) | effective cost | left | best |
|---|---:|---:|---|---:|---:|---:|
| 0 | 8 | 8  | [0:4]       | 4  | 0 | 1 |
| 1 | 3 | 11 | [0:4, 1:1]  | 7  | 0 | 2 |
| 2 | 6 | 17 | [0:4, 2:3]  | 13 | 0 | 3 |
| 3 | 2 | 19 | [0:4, 2:3, 3:1] | 15 | 0 | 4 |
| 4 | 7 | 26 | [0:4, 4:3]  | 22 | 0 | 4 |

At `right = 4`, the window is invalid. Shrink:
- Remove `8`: `sum = 18`, pop front `0:4`, deque becomes `[4:3]`
- Effective cost = `18 - 3 = 15`, now valid

Current window is `[3,6,2,7]`, length `4`. Final answer remains `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each element is added to the running sum once, removed once, pushed into the deque once, and popped from the deque at most once. There is no nested rescanning. This remains practical at `10^6` elements; at `10^9`, the issue is memory and I/O, not algorithmic overhead.

### Space Complexity
`O(n)` in the worst case for the monotonic deque, though in practice it is often smaller. The deque owns the extra space. You can switch to a heap for `O(n)` worst-case space as well, but with higher constant factors and `O(log n)` updates.

## 💡 Key Takeaways
- If a contiguous-window constraint is `sum(window) - best_adjustment(window) <= limit`, think sliding window plus a data structure for the window’s best adjustment.
- When the per-window optimization is “take the max/min inside the current range,” a monotonic deque is often the first tool to try before heaps or trees.
- Use `floor(x/2)` as the reduction, not `ceil(x/2)` as the remaining contribution; mixing those formulations is the easiest correctness bug here.
- Shrink while `sum - maxReduction > B`, and only then update the answer; updating too early produces invalid lengths.
- In production systems, bounded local optimization layered onto rolling aggregates is common; the scalable design move is to maintain the optimization candidate incrementally, not recompute it per window.

## 🚀 Variations & Further Practice
- Allow up to `k` compression overrides per window. The twist is that you now need the sum of the top-`k` reductions in a sliding range, which pushes you toward balanced trees, Fenwick trees over compressed values, or dual-heaps.
- Make the override nonlinear, e.g. replace one chunk `x` with `ceil(sqrt(x))`. The sliding-window structure survives, but the maintained statistic changes from `max floor(x/2)` to `max (x - ceil(sqrt(x)))`.
- Ask for the number of valid subarrays instead of the maximum length. Same window invariant, but now each valid right endpoint contributes `right - left + 1`, changing the objective while preserving the mechanics.