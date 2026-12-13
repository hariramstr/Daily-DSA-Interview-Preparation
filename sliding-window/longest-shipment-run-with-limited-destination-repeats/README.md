# Longest Shipment Run With Limited Destination Repeats

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given an array of destination city codes and an integer `k`, find the maximum length of a contiguous subarray where every distinct city appears at most `k` times. The output is only the length of that run. The challenge is scale: with up to `200,000` packages, checking all subarrays is infeasible, so the solution must maintain validity incrementally as the window moves.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need the longest valid span under bounded repetition: streaming fraud detection, per-tenant rate limiting, log segmentation, search session analysis, and event-pipeline backpressure control. In production, brute-force range validation collapses under sustained throughput because every new event would trigger repeated rescans. A sliding-window design turns this into an online algorithm: ingest one item, update local state, and repair only when constraints break. That enables predictable linear behavior, bounded memory growth by active window diversity, and simpler integration into streaming or near-real-time processing paths.

## 🔍 Problem Statement
You are given:

- `destinations`: an array where `destinations[i]` is the city code of the `i`-th arriving package
- `k`: the maximum allowed frequency of any city code inside a chosen contiguous run

Return the length of the longest contiguous subarray such that every distinct value appears at most `k` times.

Constraints:

- `1 <= destinations.length <= 200000`
- `1 <= destinations[i] <= 1000000000`
- `1 <= k <= destinations.length`

Examples:

```text
Input:  destinations = [4, 1, 4, 2, 4, 1, 2, 2], k = 2
Output: 5
Explanation: One valid longest run is [1, 4, 2, 4, 1]
```

```text
Input:  destinations = [7, 7, 3, 7, 3, 3, 8], k = 1
Output: 3
Explanation: One valid longest run is [7, 3, 8]
```

Edge cases are straightforward but important: `k = 1` reduces to “longest subarray with all distinct values,” and very large city codes rule out array-indexed counting. The `200000` upper bound is what forces an `O(n)` or near-`O(n)` solution.

## 🪜 How to Solve This
1. Read the constraint carefully → we need a **contiguous** run, so sorting is illegal because it destroys order.

2. The validity rule is local to a window: every city count inside that window must stay `<= k`. That is a strong signal for a **sliding window with frequency tracking**.

3. Start with two pointers, `left` and `right`, representing the current run. As `right` expands, add the new destination to a hash map of counts.

4. The only way the window becomes invalid is if the just-added city now appears `k + 1` times. That means we do **not** need to revalidate every key; we only need to shrink until that one violation disappears.

5. Move `left` forward, decrementing counts, until the offending city is back to `<= k`.

6. After repair, the window is valid again. Record its length and continue.

7. Why this works: each element enters the window once and leaves once. That gives linear work, which is exactly what the input size demands.

This is the standard “expand optimistically, shrink only on violation” mental model.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Use the **Sliding Window / Two Pointers** pattern with:
   - `left = 0`
   - `maxLen = 0`
   - `count = HashMap<cityCode, frequency>`  
   The map tracks frequencies only for the active window `[left, right]`.

2. **Expand the window with `right`**  
   For each index `right`, increment `count[destinations[right]]`.  
   Why correct: this updates the exact multiset represented by the current window after including the new package.

3. **Detect invalidity cheaply**  
   The window can only become invalid because the newly added city exceeded `k`.  
   Invariant before insertion: the previous window was valid. Therefore, only one count transition matters immediately: `k -> k+1` for the current city.

4. **Shrink from the left until valid**  
   While `count[destinations[right]] > k`, decrement `count[destinations[left]]` and advance `left`.  
   Why correct: removing items from the left is the only legal way to restore a contiguous window ending at `right`.  
   Invariant maintained after the loop: every city in `[left, right]` appears at most `k` times.

5. **Update the answer**  
   Compute `right - left + 1` and update `maxLen`.  
   Why correct: once the repair loop finishes, the current window is valid, and among all valid windows ending at `right`, this one is the longest because `left` is as far left as validity allows.

6. **Finish in linear time**  
   Each index advances `right` once and `left` at most once per element overall. No pointer moves backward.  
   That monotonic movement is why this abstraction is the right fit: it converts repeated subarray validation into incremental state maintenance.

## 📊 Worked Example
Example: `destinations = [4, 1, 4, 2, 4, 1, 2, 2]`, `k = 2`

| right | value | action | left after repair | window | counts | maxLen |
|---|---:|---|---:|---|---|---:|
| 0 | 4 | add 4 | 0 | [4] | {4:1} | 1 |
| 1 | 1 | add 1 | 0 | [4,1] | {4:1,1:1} | 2 |
| 2 | 4 | add 4 | 0 | [4,1,4] | {4:2,1:1} | 3 |
| 3 | 2 | add 2 | 0 | [4,1,4,2] | {4:2,1:1,2:1} | 4 |
| 4 | 4 | 4 exceeds k, shrink | 1 | [1,4,2,4] | {4:2,1:1,2:1} | 4 |
| 5 | 1 | add 1 | 1 | [1,4,2,4,1] | {4:2,1:2,2:1} | 5 |
| 6 | 2 | add 2 | 1 | [1,4,2,4,1,2] | {4:2,1:2,2:2} | 6 |
| 7 | 2 | 2 exceeds k, shrink | 4 | [4,1,2,2] | {4:1,1:1,2:2} | 6 |

The longest valid run has length `6`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)`, where `n = destinations.length`. Each package is added to the window once by `right` and removed at most once by `left`. Hash map updates are `O(1)` average-case, so the dominant cost is the single linear scan. At `10^6` elements this remains practical; at `10^9`, linear work is still substantial and becomes an I/O and memory-bandwidth problem.

### Space Complexity
`O(m)`, where `m` is the number of distinct city codes currently represented in the active window, worst-case `O(n)`. The hash map owns this space. You could reduce constant factors with specialized primitive maps, but not the asymptotic bound without changing the problem model.

## 💡 Key Takeaways
- If the problem asks for a **longest contiguous segment** under a frequency constraint, default to sliding window before considering anything heavier.
- If validity can be repaired by moving only the left boundary while the right boundary advances monotonically, Two Pointers is usually the right abstraction.
- The shrink condition is tied to the **newly added value**; rechecking every key on each step is unnecessary and turns a linear solution into something worse.
- Be precise with window length: after repair, the valid size is `right - left + 1`, not `right - left`.
- In production systems, this pattern matters because it turns repeated full-range validation into incremental state maintenance, which is the difference between batch-style rescans and true streaming behavior.

## 🚀 Variations & Further Practice
- **Longest subarray with at most `K` distinct values** — same window mechanics, but the constraint is on distinct-key cardinality rather than per-key frequency.
- **Longest subarray after replacing at most `K` elements** — harder because validity depends on the dominant frequency, not just a direct count threshold.
- **Shortest subarray satisfying a frequency requirement** — flips the optimization target and changes when you record answers, which makes shrink timing more subtle.