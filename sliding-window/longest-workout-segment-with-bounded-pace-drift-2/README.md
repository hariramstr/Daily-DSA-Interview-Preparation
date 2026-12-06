# Longest Workout Segment With Bounded Pace Drift

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Monotonic Queue, Array

---

## 🗂 Problem Overview
Given an array `pace` and an integer `limit`, find the maximum length of a contiguous segment where the difference between the segment’s maximum and minimum pace values is at most `limit`. The output is a single integer: the longest valid window length. The challenge is maintaining min and max efficiently while the window moves; checking every subarray is `O(n²)` and fails at `n = 100000`.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must validate bounded drift over a rolling range: latency SLO windows, fraud detection on transaction volatility, telemetry smoothing in streaming pipelines, anomaly gating in observability backends, and market-data spread monitoring. At scale, recomputing extrema for every candidate window turns a linear scan into a quadratic bottleneck, which is unacceptable in hot paths or continuous streams. The monotonic-queue approach enables single-pass processing with predictable memory and latency, making it viable for real-time analytics, online feature extraction, and backpressure-sensitive ingestion systems.

## 🔍 Problem Statement
You are given an integer array `pace` where `pace[i]` is the runner’s seconds-per-kilometer value recorded during minute `i`, and an integer `limit`. A contiguous segment `pace[l..r]` is valid if:

`max(pace[l..r]) - min(pace[l..r]) <= limit`

Return the maximum length of any valid contiguous segment.

Constraints:

- `1 <= pace.length <= 100000`
- `1 <= pace[i] <= 1000000000`
- `0 <= limit <= 1000000000`

Examples:

- `pace = [300, 305, 299, 310, 306, 304]`, `limit = 6` → `3`
- `pace = [420, 418, 417, 416, 430, 431, 432]`, `limit = 2` → `3`

Edge cases matter: a single element is always valid, `limit = 0` means all values in the window must be identical, and large numeric ranges rule out tricks based on compact value buckets. The key constraint is `pace.length = 100000`, which forces an `O(n)` or `O(n log n)` solution.

## 🪜 How to Solve This
1. Read the condition carefully → validity depends only on the current window’s `max - min`, not on internal ordering.

2. Since the segment must be contiguous → think sliding window, not sorting. Sorting destroys adjacency and changes the problem.

3. A normal sliding window still has a gap: when the right side expands, how do we know the current min and max without rescanning the whole window?

4. That requirement points directly to monotonic queues:
   - one decreasing deque to expose the current maximum
   - one increasing deque to expose the current minimum

5. As each new value enters from the right, remove dominated values from the back of each deque. They can never become useful again while the new value remains in the window.

6. If `max - min > limit`, shrink from the left until the window becomes valid again. While shrinking, evict deque fronts that fall out of range.

7. After every expansion and any required shrinking, update the best window length.

This is the standard “sliding window + dynamic extrema” pattern: contiguous range, online processing, and a validity rule defined by min/max spread.

## 🧩 Algorithm Walkthrough
1. **Initialize two pointers and two deques.**  
   Use `left = 0`, iterate `right` from `0` to `n - 1`. Maintain:
   - `maxDeque`: indices with values in decreasing order
   - `minDeque`: indices with values in increasing order  
   This is the **Sliding Window + Monotonic Queue** pattern.

2. **Insert the new right-side element into `maxDeque`.**  
   While the deque’s back points to a value smaller than `pace[right]`, pop it. Then push `right`.  
   Why correct: smaller trailing values can never become the maximum of any future window containing `pace[right]`.

3. **Insert the new right-side element into `minDeque`.**  
   While the deque’s back points to a value larger than `pace[right]`, pop it. Then push `right`.  
   Why correct: larger trailing values can never become the minimum while `pace[right]` remains in the window.

4. **Check window validity using deque fronts.**  
   The current maximum is `pace[maxDeque[0]]`; the current minimum is `pace[minDeque[0]]`.  
   If their difference exceeds `limit`, the window is invalid.

5. **Shrink from the left until valid.**  
   While invalid, increment `left`. Before or after incrementing, remove deque fronts equal to the expired index.  
   Invariant maintained: both deques contain only indices inside `[left, right]`, and their fronts always represent the true max and min.

6. **Update the answer.**  
   Once valid, compute `right - left + 1` and maximize the result.  
   This is safe because for each `right`, the algorithm finds the longest valid window ending at `right`.

7. **Return the best length.**  
   Each index is inserted and removed from each deque at most once, which is why the full scan is linear.

## 📊 Worked Example
Example: `pace = [300, 305, 299, 310, 306, 304]`, `limit = 6`

| right | pace[right] | window after shrink | max | min | valid | best |
|---|---:|---|---:|---:|---|---:|
| 0 | 300 | `[300]` | 300 | 300 | yes | 1 |
| 1 | 305 | `[300,305]` | 305 | 300 | yes | 2 |
| 2 | 299 | `[300,305,299]` | 305 | 299 | yes | 3 |
| 3 | 310 | shrink to `[310]` | 310 | 310 | yes | 3 |
| 4 | 306 | `[310,306]` | 310 | 306 | yes | 3 |
| 5 | 304 | `[310,306,304]` | 310 | 304 | yes | 3 |

Trace notes:
1. At `right = 2`, spread is `305 - 299 = 6`, still valid.
2. At `right = 3`, spread becomes `310 - 299 = 11`, so move `left` forward until only `[310]` remains.
3. The final best length stays `3`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index is pushed into and popped from `maxDeque` and `minDeque` at most once, so the dominant work is amortized constant per element. At `10^6` elements this remains practical in a single pass; at `10^9`, linear time is still expensive but fundamentally better than any quadratic alternative.

### Space Complexity
`O(n)` in the worst case, owned by the two deques when the window grows large and values remain monotonic. In practice it is bounded by window size. You cannot reduce this to `O(1)` while preserving exact online min/max updates without paying extra recomputation cost.

## 💡 Key Takeaways
- If the problem asks for the longest **contiguous** range under a constraint that depends on current window extrema, think sliding window immediately.
- If the window condition depends on both `min` and `max` under continuous insertions and deletions, monotonic queues are the signal, not heaps or rescans.
- Store **indices**, not just values, so you can evict elements precisely when they leave the window.
- Be careful with the shrink loop: update deque fronts when `front == left` as the left boundary advances, or stale extrema will corrupt validity checks.
- The transferable design insight is to maintain only the frontier of useful candidates; dominated state should be discarded aggressively to keep streaming decisions linear.

## 🚀 Variations & Further Practice
- **Shortest subarray with bounded spread**: same min/max maintenance, but optimization target flips from maximizing to minimizing, which changes when you record answers.
- **Sliding window median / percentile constraints**: replacing extrema with order statistics requires heavier structures such as two heaps or balanced trees.
- **2D bounded-drift region in a matrix**: extending the same idea to submatrices introduces another dimension and typically requires nested monotonic structures or offline preprocessing.