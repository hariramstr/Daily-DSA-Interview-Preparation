# Longest Study Session With At Most K Topic Repeats

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given an array `topics` and an integer `k`, find the maximum length of a contiguous subarray in which every distinct topic appears at most `k` times. The output is a single integer: the length of the longest valid window. The challenge is scale: `topics.length` can reach `200000`, so enumerating and validating all subarrays is not viable. The solution must maintain validity incrementally as the window grows and shrinks.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need the longest valid span under per-key frequency constraints. Examples include streaming pipelines detecting the longest stable segment before one event type dominates, search or recommendation systems limiting repeated categories in ranked windows, and distributed rate-limiters enforcing per-tenant caps over rolling intervals. At scale, brute-force rescans collapse under high-cardinality streams and long sequences. A sliding window plus hash map turns repeated validation into incremental maintenance, enabling linear-time processing, predictable latency, and memory proportional to active keys rather than total history.

## 🔍 Problem Statement
You are given an integer array `topics` where `topics[i]` is the topic ID of the `i`-th solved problem, and an integer `k`. Return the length of the longest contiguous subarray such that, within that subarray, every distinct topic appears no more than `k` times.

Constraints:

- `1 <= topics.length <= 200000`
- `1 <= topics[i] <= 1000000000`
- `1 <= k <= topics.length`

Examples:

- `topics = [4,1,4,2,4,1,2,2], k = 2` → `5`
- `topics = [7,7,7,3,3,2,2,2,2], k = 2` → `5`

Important details:

- The chosen subarray must be contiguous.
- Topic IDs are large, so frequency tracking should use a hash map, not an indexed array.
- The key algorithmic constraint is input size: any `O(n^2)` approach is too slow, which strongly suggests a linear-time windowing strategy.

## 🪜 How to Solve This
1. Read the requirement carefully → we need the **longest contiguous** region satisfying a frequency constraint. That is a classic signal for a sliding window, not sorting or prefix sums.

2. Ask what makes a window valid → for every topic, `count <= k`. The only thing that changes as we move across the array is the count of the topic entering or leaving the window.

3. Expand to the right greedily → add each new topic into the current window and update its frequency.

4. Detect invalidity locally → the only count that can become invalid after expansion is the one we just incremented. If that count exceeds `k`, the window must shrink from the left.

5. Shrink until valid again → decrement frequencies for topics removed from the left until the offending topic is back within limit.

6. Record the best valid size after each expansion. Because both pointers only move forward, the total work stays linear.

The core insight: validity is monotonic under left-shrinking. Once a window is invalid, moving `left` rightward is the cheapest way to restore the invariant without reconsidering old subarrays.

## 🧩 Algorithm Walkthrough
1. **Initialize the sliding window state.**  
   Use two pointers: `left = 0` and a loop variable `right`. Maintain a hash map `freq` from topic ID to its count inside the current window. Also track `best = 0`. This is the standard **Two Pointers / Sliding Window** pattern because we need the longest contiguous segment under a mutable constraint.

2. **Expand the window by moving `right`.**  
   For each `topics[right]`, increment `freq[topics[right]]`. This tentatively includes the new element in the current session. At this point, all counts except possibly this one were already valid before expansion.

3. **Restore validity by moving `left` while needed.**  
   If `freq[topics[right]] > k`, the window is invalid. Shrink from the left: decrement `freq[topics[left]]`, then increment `left`, repeating until `freq[topics[right]] <= k`. This is correct because removing elements from the left is the only operation that can reduce counts while preserving contiguity.

4. **Maintain the invariant.**  
   After the shrink loop finishes, the window `[left, right]` is valid: every topic count is at most `k`. That invariant holds before computing the candidate answer.

5. **Update the best answer.**  
   Compute `right - left + 1` and maximize `best`. Since every valid window ending at `right` with a smaller `left` was already considered or was invalid, this captures the optimal answer.

6. **Why linear time holds.**  
   Each element enters the window once and leaves once. `right` advances `n` times; `left` advances at most `n` times total. Hash map operations are amortized `O(1)`, giving overall `O(n)` time.

## 📊 Worked Example
Example: `topics = [4,1,4,2,4,1,2,2]`, `k = 2`

| right | topics[right] | action | left | freq snapshot | valid len | best |
|---|---:|---|---:|---|---:|---:|
| 0 | 4 | add 4 | 0 | {4:1} | 1 | 1 |
| 1 | 1 | add 1 | 0 | {4:1,1:1} | 2 | 2 |
| 2 | 4 | add 4 | 0 | {4:2,1:1} | 3 | 3 |
| 3 | 2 | add 2 | 0 | {4:2,1:1,2:1} | 4 | 4 |
| 4 | 4 | add 4, invalid | 1 | {4:2,1:1,2:1} after removing leftmost 4 | 4 | 4 |
| 5 | 1 | add 1 | 1 | {4:2,1:2,2:1} | 5 | 5 |
| 6 | 2 | add 2 | 1 | {4:2,1:2,2:2} | 6 | 6 |
| 7 | 2 | add 2, invalid | 3 | {4:1,1:1,2:2} after shrinking | 5 | 6 |

The longest valid session is length `6`, for window `[1,4,2,4,1,2]`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` amortized, where `n = topics.length`. Each element is added to the window once and removed at most once, so the dominant work is pointer movement plus hash map updates. This remains practical at `10^6` elements; at `10^9`, linear scans are still expensive but fundamentally better than any quadratic alternative.

### Space Complexity
`O(m)`, where `m` is the number of distinct topics in the current window or, in the worst case, the array. The hash map owns the space. It cannot be meaningfully reduced without sacrificing constant-time frequency updates, unless topic IDs are small enough for array indexing.

## 💡 Key Takeaways
- If the problem asks for the **longest contiguous subarray** satisfying a condition that can be updated as elements enter and leave, think sliding window immediately.
- If validity depends on **per-key counts inside the current range**, pair the window with a hash map of frequencies.
- The shrink condition is triggered only when the newly added topic exceeds `k`; you do not need to rescan all keys for validity.
- Be careful about when to update the answer: only after the shrink loop finishes, when the window invariant is restored.
- The transferable design insight is incremental constraint maintenance: update state locally on ingress/egress instead of recomputing global validity from scratch.

## 🚀 Variations & Further Practice
- Return the actual subarray indices, not just the length. Same pattern, but now you must preserve the best window boundaries while handling ties deterministically.
- Longest subarray with **at most `K` distinct topics**. The twist shifts from per-topic frequency caps to a cap on unique-key cardinality.
- Longest subarray where **exactly one** topic may exceed `k`, or where each topic has its own limit. The harder part is tracking a more complex validity predicate without losing linear-time behavior.