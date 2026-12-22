# Minimize Unused Space in a Shared Storage Row

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sliding Window, Array

---

## 🗂 Problem Overview
Given an array of positive case widths and a storage row capacity, choose exactly one contiguous subarray whose total width does not exceed capacity. Among all valid choices, maximize the used width; equivalently, return `capacity - bestSum`, where `bestSum` is the largest valid contiguous sum. If no valid group exists, the result is effectively the unused capacity after the best feasible choice. The challenge is doing this in linear time for up to 200,000 elements.

## 🌍 Engineering Impact
This pattern shows up anywhere systems must find the densest valid contiguous segment under a hard budget: batching events into Kafka payloads, packing requests under API gateway size limits, selecting adjacent memory pages under cache constraints, or grouping time-ordered records into bounded processing windows. At scale, brute-force range evaluation collapses under quadratic cost and destroys latency budgets. The sliding-window formulation matters because positivity gives monotonicity: once a window is too large, only shrinking from the left can fix it. That property enables predictable O(n) scans, stable memory usage, and straightforward reasoning in hot paths.

## 🔍 Problem Statement
You are given an integer array `widths` where `widths[i] > 0` is the width of the `i`-th case, and an integer `capacity` representing the maximum total width that can fit in the storage row. You must choose one contiguous group of cases whose total width is `<= capacity`.

Your objective is to minimize unused space, which is equivalent to maximizing the total width of the chosen group. Return the minimum unused space: `capacity - maxValidContiguousSum`.

Constraints:

- `1 <= widths.length <= 200000`
- `1 <= widths[i] <= 1000000000`
- `1 <= capacity <= 1000000000`

Examples:

- `widths = [4, 2, 7, 1, 3], capacity = 8` → `0`
  - Best group: `[7, 1]`, sum = `8`
- `widths = [5, 6, 2], capacity = 4` → `2`
  - Best group: `[2]`, sum = `2`

The key constraint is that all widths are positive. That is what makes a linear sliding-window solution correct.

## 🪜 How to Solve This
1. Read the problem → we need a **contiguous** group, so sorting or arbitrary subset techniques are invalid immediately.

2. The objective is “minimum unused space,” but that is just `capacity - usedWidth` → so the real task is to find the **largest subarray sum <= capacity**.

3. With arbitrary integers, this would be harder. But every width is **positive** → extending the window to the right can only increase the sum, and shrinking from the left can only decrease it.

4. That monotonic behavior is the signal for a **sliding window / two pointers** approach:
   - expand right to include more cases,
   - if the sum exceeds capacity, move left until the window is valid again.

5. While scanning, track the best valid sum seen so far.

6. At the end, return `capacity - bestSum`.

Why this is the natural approach: positivity eliminates the need to reconsider old left boundaries once they have been moved forward. Each pointer advances at most `n` times, so the whole search becomes linear instead of quadratic.

## 🧩 Algorithm Walkthrough
1. **Initialize pointers and state.**  
   Set `left = 0`, `windowSum = 0`, and `bestSum = 0`.  
   `bestSum` stores the maximum contiguous sum found so far that does not exceed `capacity`.

2. **Expand the window with the right pointer.**  
   For each index `right` from `0` to `n - 1`, add `widths[right]` to `windowSum`.  
   This represents trying to include the next case in the current contiguous group.

3. **Restore validity when over capacity.**  
   While `windowSum > capacity` and `left <= right`, subtract `widths[left]` and increment `left`.  
   This is the core Two Pointers invariant: after the shrink loop finishes, the window `[left, right]` is the longest suffix ending at `right` that is valid under the capacity constraint.

4. **Record the best valid usage.**  
   Once the window is valid, update `bestSum = max(bestSum, windowSum)`.  
   This is correct because every valid window encountered is a candidate, and positivity guarantees we never skip a better valid window by shrinking only when necessary.

5. **Return unused space.**  
   Compute `capacity - bestSum`.  
   If no element fits, `bestSum` remains `0`; if some element or group fits, `bestSum` captures the maximum feasible usage.

This is the right abstraction because the problem is not about all subarrays in general; it is about maintaining a **contiguous, budget-constrained window** under a monotone sum function.

## 📊 Worked Example
Example: `widths = [4, 2, 7, 1, 3]`, `capacity = 8`

| Step | right | Added | windowSum before shrink | left after shrink | windowSum after shrink | bestSum |
|------|-------|-------|-------------------------|-------------------|------------------------|---------|
| 1 | 0 | 4 | 4 | 0 | 4 | 4 |
| 2 | 1 | 2 | 6 | 0 | 6 | 6 |
| 3 | 2 | 7 | 13 | 2 | 7 | 7 |
| 4 | 3 | 1 | 8 | 2 | 8 | 8 |
| 5 | 4 | 3 | 11 | 3 | 4 | 8 |

Trace notes:

1. Start with `[4]`, then `[4,2]`, both valid.
2. Adding `7` makes the sum `13`, so shrink from the left: remove `4`, then `2`, leaving `[7]`.
3. Add `1` → window `[7,1]` sums to `8`, exactly filling capacity.
4. Add `3` → sum becomes `11`; shrink by removing `7`, leaving `[1,3]`.

Final answer: `capacity - bestSum = 8 - 8 = 0`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in **O(n)** time. Each element is added to the window once by the right pointer and removed at most once by the left pointer. There is no nested reprocessing of ranges. At `10^6` elements this remains practical; at `10^9`, linear scan cost becomes an infrastructure concern, but the asymptotic behavior is still optimal.

### Space Complexity
The algorithm uses **O(1)** extra space. The only additional storage is a few scalar variables: two pointers, the running sum, and the best sum. Space cannot be meaningfully reduced further without changing the execution model; the trade-off is already optimal for in-memory streaming evaluation.

## 💡 Key Takeaways
- If the problem asks for a **contiguous segment** under a **sum/budget constraint** and all values are positive, sliding window should be your first candidate.
- “Maximize valid usage” is often easier to reason about than “minimize leftover”; rewrite the objective before choosing the algorithm.
- Do not update the best sum before shrinking; only windows with `windowSum <= capacity` are valid candidates.
- Be precise about the edge case where most items exceed capacity individually; the best answer may still come from a later smaller element.
- In production systems, positivity-driven monotonicity is what turns expensive range search into a single-pass, predictable hot-path primitive.

## 🚀 Variations & Further Practice
- Allow negative widths or credits in the stream. The monotonic window invariant breaks, so sliding window no longer works; prefix sums plus ordered structures become necessary.
- Choose **at most k disjoint contiguous groups** under the same capacity objective. The twist is combining local window feasibility with global segmentation decisions, typically requiring dynamic programming.
- Answer many capacity queries against the same array. The harder part is moving from one-pass optimization to reusable preprocessing or offline query strategies.