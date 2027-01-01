# Longest News Feed With Limited Source Repeats

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Frequency Counting

---

## 🗂 Problem Overview
Given an array `sources` representing consecutive publisher IDs in a news feed and an integer `limit`, compute the maximum length of a contiguous subarray where every distinct source appears at most `limit` times. The output is a single integer: the longest valid window length. The challenge is scale: with up to `200,000` elements, checking all subarrays is infeasible, so the solution must maintain validity incrementally in near-linear time.

## 🌍 Engineering Impact
This pattern shows up anywhere systems must enforce local frequency constraints over ordered data. Feed ranking and ad serving use it to prevent source over-concentration in visible windows. Streaming pipelines apply the same idea to bounded repetition in event sequences. Distributed rate-limiters and abuse-detection systems often maintain rolling counts over recent requests, where brute-force rescans collapse under throughput. The sliding-window + frequency-map approach enables single-pass enforcement with predictable memory growth, which matters when windows are large, IDs are sparse, and latency budgets rule out quadratic fallback behavior.

## 🔍 Problem Statement
You are given:

- `sources`: an integer array of length `1 <= n <= 200000`
- `limit`: an integer where `1 <= limit <= n`

Each `sources[i]` is a publisher ID in the range `1` to `1_000_000_000`.

Return the length of the longest contiguous subarray such that, within that subarray, every distinct source ID appears no more than `limit` times.

Examples:

- `sources = [5, 1, 5, 2, 5, 1, 1], limit = 2` → `5`
- `sources = [4, 4, 4, 3, 3, 2, 4], limit = 1` → `3`

Important edge cases:

- `limit = 1` reduces the problem to finding the longest window of unique values.
- If all frequencies stay within `limit`, the answer is the full array length.
- Large ID values rule out direct indexing by value in a dense array.

The key constraint is `n = 200000`: any approach that enumerates or validates subarrays repeatedly is too slow.

## 🪜 How to Solve This
1. Start from the requirement: we need a **contiguous** segment, not an arbitrary subset. That immediately suggests a window over the array rather than sorting or regrouping values.

2. Notice what makes a window valid: for every source inside it, frequency must be `<= limit`. That means validity depends on **counts**, so we need a `HashMap<sourceId, frequency>`.

3. If we extend the window one element at a time from left to right, only one count changes on each step: the newly added source. That is a strong signal for a sliding window.

4. When does a window become invalid? Only when the count of the just-added source exceeds `limit`. We do **not** need to rescan all counts; we only need to shrink from the left until that one source is back within bounds.

5. This gives the full strategy:
   - expand right pointer,
   - increment frequency,
   - while invalid, move left pointer and decrement frequencies,
   - after restoration, record window length.

6. The reason this is efficient is monotonic pointer movement: each element enters the window once and leaves once. That converts what looks like a combinatorial search into a linear pass.

## 🧩 Algorithm Walkthrough
1. **Initialize the sliding window**  
   Use two pointers: `left = 0` and `right` iterating from `0` to `n - 1`. Maintain a hash map `freq` storing counts for source IDs in the current window. Also track `best = 0`.

2. **Expand the window to include `sources[right]`**  
   Increment `freq[sources[right]]`. This is the only count that can newly violate the constraint, because all other counts were already valid before adding this element.

3. **Restore validity by shrinking from the left**  
   While `freq[sources[right]] > limit`, decrement `freq[sources[left]]` and advance `left`. This is correct because any valid answer ending at `right` must exclude enough earlier elements to bring the offending source back to at most `limit`.

4. **Maintain the invariant**  
   After the shrink loop finishes, the window `[left, right]` is valid: every source count is `<= limit`. The invariant is strong because the only possible violation was caused by the latest insertion, and the loop removes elements until that violation disappears.

5. **Update the answer**  
   Compute `right - left + 1` and update `best` if larger. Since the current window is valid and maximal for this `right` under the chosen `left`, it is a legitimate candidate.

6. **Why this abstraction fits**  
   This is a classic **Sliding Window / Two Pointers** problem: contiguous range, incremental updates, and a validity condition expressible through local state. The pattern works because both pointers move only forward, giving linear runtime.

## 📊 Worked Example
Example: `sources = [5, 1, 5, 2, 5, 1, 1]`, `limit = 2`

| right | value | action | left | freq summary | window | best |
|---|---:|---|---:|---|---|---:|
| 0 | 5 | add 5 | 0 | {5:1} | [5] | 1 |
| 1 | 1 | add 1 | 0 | {5:1,1:1} | [5,1] | 2 |
| 2 | 5 | add 5 | 0 | {5:2,1:1} | [5,1,5] | 3 |
| 3 | 2 | add 2 | 0 | {5:2,1:1,2:1} | [5,1,5,2] | 4 |
| 4 | 5 | add 5, invalid | 1 | {5:2,1:1,2:1} after removing leftmost 5 | [1,5,2,5] | 4 |
| 5 | 1 | add 1 | 1 | {5:2,1:2,2:1} | [1,5,2,5,1] | 5 |
| 6 | 1 | add 1, invalid | 3 | shrink past 1,5 | {5:1,1:2,2:1} | [2,5,1,1] | 5 |

Result: `5`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` expected time, where `n = sources.length`. Each element is added to the window once by the right pointer and removed at most once by the left pointer; hash map updates are constant-time on average. At `10^6` elements this remains practical; at `10^9`, runtime becomes bandwidth-bound even with optimal asymptotics.

### Space Complexity
`O(k)` space, where `k` is the number of distinct source IDs in the current window, bounded by `n`. The hash map owns the extra memory. It cannot be reduced asymptotically without sacrificing constant-time frequency updates or exploiting tighter constraints on source ID range.

## 💡 Key Takeaways
- If the problem asks for the longest or shortest **contiguous** region under a mutable constraint, think sliding window before considering nested scans.
- If window validity depends on per-value counts rather than ordering, pair two pointers with a hash map for frequency tracking.
- Only the newly added element can introduce a violation here; shrinking based on that fact avoids unnecessary full-window validation.
- The common off-by-one bug is updating the answer before restoring validity; update `best` only after the shrink loop completes.
- In production systems, local constraint enforcement over ordered streams is often best modeled as incremental state maintenance, not repeated recomputation.

## 🚀 Variations & Further Practice
- Return the actual subarray indices, not just the length. Same core algorithm, but now tie-breaking and result tracking matter.
- Allow at most `K` distinct source IDs in the window. The twist shifts from per-ID frequency caps to cardinality of the key set.
- Find the longest window where the **sum of counts exceeding limit** is at most `B`. This introduces a softer global budget and requires tracking aggregate violation, not just a single offending key.