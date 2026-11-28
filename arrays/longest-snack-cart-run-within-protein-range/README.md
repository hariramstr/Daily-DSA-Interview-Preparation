# Longest Snack Cart Run Within Protein Range

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Sliding Window, Monotonic Queue

---

## 🗂 Problem Overview
Given an integer array `proteins` and an integer `limit`, find the maximum length of a contiguous subarray whose maximum value minus minimum value is at most `limit`. The output is a single integer: the longest valid run length. The challenge is that `proteins.length` can reach `100000`, so checking every subarray is too slow. The key requirement is maintaining window min and max efficiently while expanding and shrinking a contiguous range.

## 🌍 Engineering Impact
This pattern shows up anywhere systems must maintain bounded variability over a moving window: streaming anomaly detection, market data smoothing, observability pipelines, adaptive bitrate control, and online fraud heuristics. At scale, the issue is not computing aggregates once, but updating them incrementally as the window moves. Without a monotonic-queue approach, teams fall back to rescanning windows or using heavier balanced-tree structures, which increases latency, memory churn, and implementation complexity. The sliding-window plus deque pattern enables predictable linear-time processing for high-throughput streams where local extrema determine whether a segment remains admissible.

## 🔍 Problem Statement
You are given an array `proteins` where `proteins[i]` is the protein content of the `i`-th snack on a moving cart, and an integer `limit`. Return the length of the longest contiguous subarray such that:

`max(subarray) - min(subarray) <= limit`

A valid run must preserve original order and use adjacent elements only. Duplicate values are allowed. If the array has one element, the answer is `1`.

**Constraints**
- `1 <= proteins.length <= 100000`
- `0 <= proteins[i] <= 1000000000`
- `0 <= limit <= 1000000000`

**Examples**
- `proteins = [8, 5, 6, 7, 9], limit = 3` → `4`
- `proteins = [4, 4, 4, 10, 6, 7, 8], limit = 2` → `3`

The deciding constraint is input size: an `O(n^2)` scan over all subarrays is not viable, so the algorithm must update min/max incrementally in near-constant amortized time.

## 🪜 How to Solve This
1. Read the condition carefully → validity depends only on the current window’s **minimum and maximum** values, not on sum, frequency, or sorted order.

2. Since the subarray must be contiguous, think **sliding window / two pointers**. We want to expand the right boundary greedily and only move the left boundary when the window becomes invalid.

3. That immediately raises the real problem: as the window moves, how do we know its min and max without rescanning the whole window every time?

4. A heap can give extrema, but removing expired elements becomes awkward. A balanced tree works, but it is more expensive than needed.

5. The right fit is **two monotonic deques**:
   - one decreasing deque for the current maximum
   - one increasing deque for the current minimum

6. As each new value enters, pop weaker candidates from the back, then append the new index/value. When the range exceeds `limit`, advance `left` and evict expired deque fronts.

7. Every element enters and leaves each deque once, so the whole process is linear. That is the signal you want: contiguous window + dynamic min/max + large input size.

## 🧩 Algorithm Walkthrough
1. **Initialize pointers and structures.**  
   Set `left = 0`, `best = 0`. Maintain:
   - a decreasing deque for candidate maxima
   - an increasing deque for candidate minima  
   These deques store indices or values in window order.

2. **Expand the window with `right`.**  
   For each `proteins[right]`, insert it into both deques:
   - For the max deque, pop from the back while the new value is larger.
   - For the min deque, pop from the back while the new value is smaller.  
   This preserves the invariant that deque fronts always hold the current window’s max and min.

3. **Check validity.**  
   If `proteins[maxDeque.front] - proteins[minDeque.front] <= limit`, the window is valid. If not, the window must shrink from the left because adding more elements cannot reduce the current range.

4. **Shrink until valid.**  
   While the range exceeds `limit`, increment `left`. Before or after incrementing, remove deque fronts whose indices are now left of the window.  
   Correctness comes from maintaining only candidates still inside `[left, right]`.

5. **Update the answer.**  
   Once valid, compute `right - left + 1` and update `best`.  
   This works because for each `right`, the algorithm finds the longest valid window ending at `right`.

6. **Why this abstraction is right.**  
   This is a **Sliding Window + Monotonic Queue** problem. Two pointers handle contiguity; monotonic deques make dynamic extrema maintenance amortized `O(1)`. That combination gives `O(n)` time, which matches the scale implied by the constraints.

## 📊 Worked Example
Example: `proteins = [8, 5, 6, 7, 9]`, `limit = 3`

| right | value | left | max deque | min deque | range | action | best |
|---|---:|---:|---|---|---:|---|---:|
| 0 | 8 | 0 | [8] | [8] | 0 | valid | 1 |
| 1 | 5 | 0 | [8,5] | [5] | 3 | valid | 2 |
| 2 | 6 | 0 | [8,6] | [5,6] | 3 | valid | 3 |
| 3 | 7 | 0 | [8,7] | [5,6,7] | 3 | valid | 4 |
| 4 | 9 | 0 | [9] | [5,6,7,9] | 4 | invalid | 4 |

Now shrink from the left:
- Remove `8` by moving `left` to `1`
- Window becomes `[5,6,7,9]`
- Max = `9`, min = `5`, range = `4`, still invalid
- Move `left` again until valid; resulting valid windows are shorter than length `4`

Final answer: `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` amortized. Each element is pushed into and popped from each deque at most once, and both pointers move monotonically from left to right. At `10^6` elements this remains practical; at `10^9`, linear work is still expensive, but asymptotically this is the right class and avoids catastrophic quadratic blowups.

### Space Complexity
`O(n)` in the worst case for the two deques, though in practice they store only active monotonic candidates from the current window. Reducing this further is not realistic without giving up constant-amortized extrema updates and falling back to slower structures or rescans.

## 💡 Key Takeaways
- If the problem asks for the longest **contiguous** segment under a validity rule, start with sliding window before considering anything heavier.
- If window validity depends on **current min and max**, that is a strong signal for monotonic deques rather than rescanning or sorting.
- Store indices, not just values, so you can evict elements that fall out of the left side of the window correctly.
- Update the answer only after shrinking back to a valid window; doing it too early creates classic off-by-one errors.
- In production streaming systems, monotonic queues are a useful middle ground: simpler and cheaper than balanced trees when you only need rolling extrema.

## 🚀 Variations & Further Practice
- **Longest continuous subarray with absolute diff less than or equal to limit**: same core problem, often framed generically; useful for recognizing the pattern independent of domain wording.
- **Sliding window maximum/minimum**: simpler variant where the twist is fixed window size instead of validity-based shrinking; isolates the monotonic deque technique.
- **Count subarrays where max - min <= limit**: harder because you must count all valid windows, not just track the longest one, which changes how the sliding-window result is accumulated.