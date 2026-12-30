# Longest Transit Log With Limited Line Repeats

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given an array `lines` representing transit line IDs in ride order, return the maximum length of a contiguous subarray where every line ID appears at most `limit` times. The output is a single integer, or `0` for an empty input. The challenge is scale: with up to `2 * 10^5` rides, enumerating or validating all subarrays is too slow, so the solution must maintain validity incrementally.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must enforce per-key caps over a moving sequence: distributed rate-limiters, fraud detection on event streams, clickstream anomaly detection, log ingestion guards, and streaming feature pipelines. The operational requirement is not “count globally,” but “count within the current contiguous horizon.” Without an incremental windowing strategy, systems fall back to repeated rescans or materialized subranges, which collapse under high-throughput traffic. A sliding-window plus frequency map turns a quadratic validation problem into a linear pass, enabling online processing, bounded latency, and predictable memory growth proportional to active keys rather than total history.

## 🔍 Problem Statement
You are given an integer array `lines`, where `lines[i]` is the transit line used for the `i`-th ride, and an integer `limit`. Find the length of the longest contiguous subarray such that every distinct value inside that subarray appears no more than `limit` times.

Return `0` if `lines` is empty.

Constraints:

- `0 <= lines.length <= 2 * 10^5`
- `1 <= lines[i] <= 10^9`
- `1 <= limit <= lines.length + 1`

Examples:

- `lines = [5,1,5,2,5,1,2,2]`, `limit = 2` → `5`
- `lines = [7,7,7,8,8,9,7,8]`, `limit = 1` → `3`

The key algorithmic constraint is the input size. Any approach that checks many subarrays explicitly, or recomputes frequencies from scratch per candidate range, will exceed time limits. The solution must run in better than `O(n^2)` time.

## 🪜 How to Solve This
1. Read the condition carefully → validity is defined per value frequency inside a contiguous range, not by total distinct count.
2. “Contiguous subarray” plus “longest valid range” should immediately suggest a sliding window / two-pointer approach.
3. Ask what state determines validity → for the current window, we only need counts of each line ID. That points to a `HashMap<lineId, frequency>`.
4. Expand the right pointer one ride at a time, updating that line’s count.
5. If adding the new ride makes its frequency exceed `limit`, the window is invalid. Since only the newly added value can break validity, shrink from the left until that value is back within the cap.
6. After reestablishing validity, the current window is a candidate answer. Record its length.
7. Why this works: both pointers move only forward, and each element enters and leaves the window at most once. That gives linear time while preserving exact frequency constraints.

## 🧩 Algorithm Walkthrough
1. **Initialize window state**  
   Set `left = 0`, `best = 0`, and create a hash map `freq` from line ID to count. The window is `[left, right]`, inclusive.  
   **Invariant:** before processing each answer update, the window is valid: no count exceeds `limit`.

2. **Expand with the right pointer**  
   For each `right` from `0` to `n - 1`, increment `freq[lines[right]]`.  
   **Why:** every subarray we consider must end somewhere; scanning rightward enumerates all possible endings once.

3. **Detect invalidity locally**  
   After incrementing, only `lines[right]` can have crossed the limit. No other count changed.  
   **Why this matters:** validity repair is localized; we do not need to rescan all keys in the map.

4. **Shrink from the left until valid**  
   While `freq[lines[right]] > limit`, decrement `freq[lines[left]]` and increment `left`.  
   **Invariant restored:** when the loop ends, every value in the window satisfies the cap again.

5. **Update the best length**  
   Compute `right - left + 1` and maximize `best`.  
   **Why correct:** for this fixed `right`, the repaired window is the longest valid window ending at `right`, because any earlier `left` would still violate the constraint.

6. **Return `best`**  
   This is the standard **Sliding Window / Two Pointers** pattern with a **Hash Map** for per-key counts. It is the right abstraction because the constraint is monotonic under left-shrinking: once a window is invalid, moving `left` rightward is the only way to restore validity without reconsidering past structure.

## 📊 Worked Example
Example: `lines = [5,1,5,2,5,1,2,2]`, `limit = 2`

| right | lines[right] | action after add | left after shrink | window | best |
|---|---:|---|---:|---|---:|
| 0 | 5 | `freq[5]=1`, valid | 0 | `[5]` | 1 |
| 1 | 1 | `freq[1]=1`, valid | 0 | `[5,1]` | 2 |
| 2 | 5 | `freq[5]=2`, valid | 0 | `[5,1,5]` | 3 |
| 3 | 2 | `freq[2]=1`, valid | 0 | `[5,1,5,2]` | 4 |
| 4 | 5 | `freq[5]=3`, invalid → shrink past first `5` | 1 | `[1,5,2,5]` | 4 |
| 5 | 1 | `freq[1]=2`, valid | 1 | `[1,5,2,5,1]` | 5 |
| 6 | 2 | `freq[2]=2`, valid | 1 | `[1,5,2,5,1,2]` | 6? no, still valid? yes → actually best becomes 6 |
| 7 | 2 | `freq[2]=3`, invalid → shrink until `2` count is 2 | 4 | `[5,1,2,2]` | 6 |

Longest valid length is `6`, from `[1,5,2,5,1,2]`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` expected time. Each element is added to the window once by the right pointer and removed at most once by the left pointer; hash map updates are `O(1)` expected. At `10^6` elements this remains practical in a single pass, while any quadratic strategy becomes infeasible long before that, and at `10^9` elements only streaming-style linear scans are even conceptually viable.

### Space Complexity
`O(k)` where `k` is the number of distinct line IDs in the current or traversed window, bounded by `O(n)`. The hash map owns the extra space. You could reduce constant factors with specialized integer maps, but not the asymptotic bound without sacrificing generality or correctness.

## 💡 Key Takeaways
- If the problem asks for the longest contiguous range under a frequency constraint, think sliding window before considering prefix sums or sorting.
- When validity depends on per-key counts inside a live range, a hash map plus two pointers is usually the minimal sufficient state.
- The shrink condition is tied to `lines[right]`: after adding one element, only that element’s count can newly violate the limit.
- Be precise about window length: with inclusive pointers, it is `right - left + 1`, not `right - left`.
- In production systems, this pattern is the difference between rescanning history and maintaining online invariants incrementally under sustained throughput.

## 🚀 Variations & Further Practice
- Allow at most `K` distinct line IDs instead of per-line frequency caps. Same sliding-window skeleton, but the invariant tracks distinct-count cardinality rather than bounded per-key multiplicity.
- Find the longest window where **every** line appears **exactly** `limit` times. Harder because validity is no longer monotonic under expansion; “almost valid” windows are not easy to repair with one-sided shrinking.
- Process an unbounded event stream with expirations by timestamp rather than index. The conceptual twist is replacing positional contiguity with time-based window eviction while preserving per-key frequency limits.