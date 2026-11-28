# Longest Podcast Queue With Limited Sponsor Repeats

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given an integer array `sponsors` and an integer `k`, find the maximum length of a contiguous subarray where every sponsor category appears at most `k` times. The output is a single integer: the longest valid window length. The challenge is scale: with up to `200000` episodes, enumerating and validating all subarrays is too expensive, so the solution must update validity incrementally as the window moves.

## 🌍 Engineering Impact
This pattern shows up anywhere systems must maintain the longest valid run under bounded repetition constraints. Examples include ad-serving frequency caps, streaming event deduplication, sessionization in clickstream pipelines, bounded hot-key windows in telemetry systems, and search/ranking diversity constraints. At production scale, brute-force rescans collapse under high-cardinality streams and long sequences. A sliding window with incremental counts turns repeated full-window validation into constant-time updates, enabling online processing, predictable latency, and memory proportional to active distinct keys rather than total history.

## 🔍 Problem Statement
You are given an array `sponsors` where `sponsors[i]` is the sponsor category for the `i`-th episode, and an integer `k`. Return the length of the longest contiguous subarray such that no sponsor category occurs more than `k` times inside that subarray.

Constraints:

- `1 <= sponsors.length <= 200000`
- `1 <= sponsors[i] <= 1000000000`
- `1 <= k <= sponsors.length`

Examples:

- `sponsors = [4, 1, 4, 2, 4, 1, 3], k = 2` → `5`
- `sponsors = [7, 7, 8, 8, 7, 9, 8], k = 1` → `3`

Edge conditions matter: values are large, so indexing by sponsor ID is not practical; the array is large enough that `O(n^2)` is unacceptable. The algorithmic choice is driven by the need to maintain a valid contiguous range while scanning once.

## 🪜 How to Solve This
1. Read the problem → the word *contiguous* is the first signal. That usually means a window, not arbitrary subset logic.

2. The rule is local to the current window: each sponsor count must stay `<= k`. That suggests tracking frequencies as the window expands.

3. Start with a left and right pointer. Move `right` forward one episode at a time and increment that sponsor’s count.

4. After adding a new episode, only one thing can break validity: the sponsor just added may now exceed `k`. You do **not** need to recheck every sponsor.

5. If that sponsor count is too high, shrink from the left until it becomes valid again. Decrement counts for episodes removed from the window.

6. Once valid, the current window is the longest valid window ending at `right`, so update the best length.

7. This works because both pointers only move forward. That gives linear time, which is exactly what the input size demands.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` that is always valid after adjustment. This is the right abstraction because the problem asks for the longest **contiguous** region under a frequency constraint.

2. **Track sponsor frequencies with a hash map.**  
   When `right` advances, increment `freq[sponsors[right]]`. A hash map is required because sponsor IDs can be as large as `10^9`, making direct array indexing wasteful or impossible.

3. **Detect invalidity from the newly added sponsor only.**  
   After insertion, if `freq[sponsors[right]] <= k`, the window remains valid. If it becomes `k + 1`, the window is invalid, and the violation is attributable to that sponsor alone.

4. **Shrink from the left until the invariant is restored.**  
   While `freq[sponsors[right]] > k`, decrement `freq[sponsors[left]]` and advance `left`. This preserves correctness because removing elements from the left is the only way to restore validity while keeping the window contiguous.

5. **Record the best valid window length.**  
   Once the invariant “every sponsor count in the window is `<= k`” holds again, compute `right - left + 1` and update the maximum.

6. **Why this is optimal.**  
   Each element enters the window once and leaves at most once. No pointer moves backward, so total work is linear. The invariant guarantees every measured window is valid, and every maximal valid suffix ending at each `right` is considered.

## 📊 Worked Example
Example: `sponsors = [4, 1, 4, 2, 4, 1, 3]`, `k = 2`

| right | sponsors[right] | action | left | window | key counts | best |
|---|---:|---|---:|---|---|---:|
| 0 | 4 | add 4 | 0 | `[4]` | `4:1` | 1 |
| 1 | 1 | add 1 | 0 | `[4,1]` | `4:1,1:1` | 2 |
| 2 | 4 | add 4 | 0 | `[4,1,4]` | `4:2,1:1` | 3 |
| 3 | 2 | add 2 | 0 | `[4,1,4,2]` | `4:2,1:1,2:1` | 4 |
| 4 | 4 | add 4 → invalid | 1 | `[1,4,2,4]` | `4:2,1:1,2:1` | 4 |
| 5 | 1 | add 1 | 1 | `[1,4,2,4,1]` | `4:2,1:2,2:1` | 5 |
| 6 | 3 | add 3 | 1 | `[1,4,2,4,1,3]` | `4:2,1:2,2:1,3:1` | 6 |

At `right = 6`, the full window is valid, so the maximum length is `6`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n = sponsors.length`. Each episode is added to the window once by `right` and removed at most once by `left`; hash map updates are amortized `O(1)`. At `10^6` elements this is routine; at `10^9`, linear time is still expensive but remains the only viable asymptotic class for a single-pass exact solution.

### Space Complexity
`O(m)`, where `m` is the number of distinct sponsor categories currently tracked, bounded by the number of distinct values in the array. The hash map owns this space. It cannot be meaningfully reduced without sacrificing constant-time frequency updates or exactness.

## 💡 Key Takeaways
- If the problem asks for the longest **contiguous** segment under a mutable validity rule, start by testing whether a sliding window invariant can represent that rule.
- If validity depends on per-value counts inside the current range, pair two pointers with a hash map rather than rescanning the window.
- The shrink condition is tied to the **newly added** sponsor count exceeding `k`; checking all counts on every step is unnecessary and slower.
- Be careful when updating the answer: do it only after the window has been restored to a valid state, using `right - left + 1`.
- The production-grade insight is incremental validation: maintain enough state to update correctness in constant time instead of recomputing it from raw data.

## 🚀 Variations & Further Practice
- **Longest substring with at most `K` distinct values** — same window mechanics, but the constraint is on distinct-key cardinality rather than per-key frequency.
- **Minimum window substring / smallest valid range** — flips the objective from maximizing a valid window to minimizing one that satisfies required counts.
- **Streaming frequency cap with expirations** — harder because the window may be time-based rather than index-based, requiring eviction by timestamp and online state management.