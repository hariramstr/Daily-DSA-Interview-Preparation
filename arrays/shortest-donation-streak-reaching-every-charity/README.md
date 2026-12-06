# Shortest Donation Streak Reaching Every Charity

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Sliding Window, Hash Map

---

## 🗂 Problem Overview
Given a chronological array `donations`, return the length of the smallest contiguous subarray that contains every distinct charity ID appearing anywhere in the full array. If the array is empty, return `0`.

The non-trivial part is that the required coverage set is derived from the entire input, not provided separately. With up to `200000` elements, brute-force enumeration of all subarrays is too expensive, so the solution must exploit linear-time window maintenance.

## 🌍 Engineering Impact
This pattern shows up in event analytics, observability pipelines, ad-tech attribution, search telemetry, and fraud systems: find the smallest time or sequence window that still preserves full category coverage. In production, this matters when compressing logs, selecting representative sessions, or identifying minimal evidence windows for debugging or compliance review.

Without a sliding-window approach, teams fall back to quadratic scans or repeated recomputation of category coverage, which collapses under high-cardinality streams. The right abstraction enables single-pass processing, bounded state, and predictable latency even when IDs are sparse, unsorted, and large.

## 🔍 Problem Statement
You are given an integer array `donations` where `donations[i]` is the charity ID receiving the `i`-th donation in chronological order. Compute the minimum length of a contiguous subarray that contains at least one occurrence of every distinct charity ID present in the full array.

If `donations` is empty, return `0`.

Constraints:
- `0 <= donations.length <= 200000`
- `1 <= donations[i] <= 1000000000`
- IDs are arbitrary integers and are not sorted
- Expected solution: `O(n)` or `O(n log n)`

Examples:

- `donations = [5, 2, 5, 7, 2, 7]` → `3`  
  Distinct IDs are `{2, 5, 7}`. The shortest valid streak is `[5, 7, 2]`.

- `donations = [4, 4, 4, 4]` → `1`  
  Only one distinct charity exists, so any single element works.

The key algorithmic constraint is the input size: nested subarray scans are not viable.

## 🪜 How to Solve This
1. Read the problem → notice the target set is “all distinct values in the entire array.” That means the first task is to compute how many unique charity IDs must be covered.

2. Once the target is known, the problem becomes: find the smallest contiguous window whose contents cover all required IDs at least once.

3. “Smallest contiguous window with coverage constraints” is a strong signal for a sliding window with two pointers. Sorting would destroy contiguity, so it is not useful here.

4. Expand the right pointer to accumulate donations into the current window. Track counts per charity in a hash map. When a charity’s count goes from `0` to `1`, the window covers one more required ID.

5. As soon as the window covers all distinct IDs, try to shrink it from the left while preserving full coverage. This is where the minimum length gets updated.

6. Repeat until the right pointer reaches the end. Each element enters and leaves the window at most once, which gives linear time.

## 🧩 Algorithm Walkthrough
1. **Precompute the target coverage set**  
   Build a `Set` from `donations` to determine `requiredDistinct`, the number of charity IDs that must appear in any valid answer.  
   **Why correct:** the problem defines validity relative to all distinct IDs in the full array.  
   **Invariant:** `requiredDistinct` never changes.

2. **Initialize a sliding window**  
   Use the **Two Pointers / Sliding Window** pattern with `left = 0`, a frequency `Map`, `covered = 0`, and `best = Infinity`.  
   **Why this pattern fits:** we need the minimum-length contiguous region satisfying a monotonic condition: once a window is valid, moving `left` rightward may keep it valid until coverage breaks.

3. **Expand with the right pointer**  
   For each `right`, increment the count of `donations[right]`. If its count becomes `1`, increment `covered`.  
   **Why correct:** `covered` tracks how many distinct required IDs are currently present in the window.  
   **Invariant:** the map always reflects counts for `donations[left..right]`.

4. **Shrink while valid**  
   While `covered == requiredDistinct`, update `best` with the current window length. Then decrement the count of `donations[left]` and advance `left`. If a count drops to `0`, decrement `covered`.  
   **Why correct:** this greedily removes unnecessary prefix elements and guarantees the smallest valid window ending at `right`.  
   **Invariant:** after the loop, the window is minimal-invalid or just became invalid.

5. **Handle edge cases**  
   If the array is empty, return `0` immediately. Otherwise, `best` will be updated at least once because the full array always covers all distinct IDs.  
   **Result:** return `best`.

## 📊 Worked Example
Example: `donations = [5, 2, 5, 7, 2, 7]`  
Required distinct IDs = `3`

| right | value | window after expand | counts            | covered | shrink? | best |
|------:|------:|---------------------|-------------------|--------:|:-------:|-----:|
| 0 | 5 | `[5]` | `{5:1}` | 1 | No | ∞ |
| 1 | 2 | `[5,2]` | `{5:1,2:1}` | 2 | No | ∞ |
| 2 | 5 | `[5,2,5]` | `{5:2,2:1}` | 2 | No | ∞ |
| 3 | 7 | `[5,2,5,7]` | `{5:2,2:1,7:1}` | 3 | Yes | 4 |
|   |   | shrink to `[2,5,7]` | `{5:1,2:1,7:1}` | 3 | Yes | 3 |
|   |   | shrink to `[5,7]` | `{5:1,2:0,7:1}` | 2 | Stop | 3 |
| 4 | 2 | `[5,7,2]` | `{5:1,2:1,7:1}` | 3 | Yes | 3 |
| 5 | 7 | continue | ... | ... | ... | 3 |

Minimum valid length is `3`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` after an `O(n)` distinct-count pass, so overall `O(n)`. Each element is inserted into the window once by `right` and removed once by `left`. At `10^6` elements this is still practical in memory-resident processing; at `10^9`, the bottleneck becomes I/O and state management rather than pointer movement.

### Space Complexity
`O(k)`, where `k` is the number of distinct charity IDs. The `Set` and frequency `Map` own the space. You can reduce constant factors by reusing structures, but asymptotically you still need per-distinct-ID state to track coverage correctly.

## 💡 Key Takeaways
- If the requirement is “smallest contiguous range covering all categories,” think sliding window immediately.
- If the target categories are implied by the full input rather than provided, expect a preprocessing pass to compute the required distinct count.
- Be careful to decrement `covered` only when a frequency drops from `1` to `0`; decrementing on every left shift is wrong.
- Window length is `right - left + 1`; this is the most common off-by-one bug in implementations.
- In production systems, this pattern is a compact way to preserve full semantic coverage while minimizing retained data volume or investigation scope.

## 🚀 Variations & Further Practice
- Find the shortest subarray containing all values from an externally provided target set instead of all distinct values in the array; the twist is handling irrelevant elements efficiently.
- Find the minimum window where each required ID must appear at least `m` times; the harder part is tracking multiplicity rather than binary coverage.
- Solve the same problem over an unbounded stream with eviction or checkpointing constraints; the challenge shifts from algorithmic correctness to online state management and memory limits.