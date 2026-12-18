# Longest Sensor Stream With At Most K Calibration Jumps

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Ordered Set, Multiset

---

## 🗂 Problem Overview
Given an integer array `readings` and a threshold `k`, find the maximum length of a contiguous subarray whose values become “locally smooth” after sorting: every adjacent pair in sorted order must differ by at most `k`. The challenge is that validity depends on the window’s sorted multiset, not on original positions. With up to `2 * 10^5` elements, repeatedly sorting each candidate window is too expensive; the solution needs dynamic ordered-window maintenance.

## 🌍 Engineering Impact
This pattern shows up in streaming telemetry, anomaly suppression, market-data smoothing, and event-window validation where admissibility depends on ordered values inside a moving time range. Examples include sensor-fleet calibration checks, fraud pipelines that reject windows with abrupt score discontinuities, and search/ranking systems that enforce bounded score drift across candidate sets. At scale, naive rescans or per-window sorting collapse under throughput and latency targets. Maintaining an incrementally updated ordered view enables online decisions, bounded memory growth, and predictable behavior under sustained high-cardinality streams.

## 🔍 Problem Statement
You are given an array `readings` of length `n` and an integer `k`.

A contiguous subarray `readings[l..r]` is valid if, after sorting its elements, every adjacent pair differs by at most `k`. Equivalently, if the sorted window is `v0 <= v1 <= ... <= vm`, then `v(i+1) - vi <= k` for all valid `i`.

Return the maximum length of any valid contiguous subarray.

Constraints:

- `1 <= readings.length <= 200000`
- `-10^9 <= readings[i] <= 10^9`
- `0 <= k <= 10^9`

Examples:

- `readings = [5, 1, 3, 2, 4], k = 1` → `5`
- `readings = [1, 10, 2, 11, 3], k = 3` → `2`

The key constraint is `n = 2e5`: any approach that sorts or fully scans each window is not viable. The algorithm must support insertion, deletion, and gap validation efficiently as the window slides.

## 🪜 How to Solve This
1. Read the condition carefully → the window is judged after sorting, so original adjacency is irrelevant. What matters is the ordered multiset of values currently inside the window.

2. Ask what makes a window invalid → not the max-min range directly, but the existence of at least one adjacent sorted gap greater than `k`.

3. That suggests the right maintained state:
   - the window values in sorted order
   - the set or multiset of adjacent gaps between neighboring values in that order

4. Expand with a standard sliding window:
   - add `readings[right]`
   - update only the local neighbor relationships it affects in sorted order
   - check whether the largest adjacent gap is `<= k`

5. If invalid, shrink from the left:
   - remove `readings[left]`
   - repair the affected local gaps
   - continue until the window becomes valid again

6. Why this works → each insertion/removal changes only predecessor/successor relationships around one value, so we avoid recomputing the whole sorted window.

7. The result is a Two Pointers + Ordered Multiset design: linear window movement, logarithmic structural updates, and validity checked from maintained gap metadata.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` and grow `right` one step at a time. This is the right abstraction because we need the longest contiguous subarray satisfying a predicate that can be restored by moving `left` forward.

2. **Store current window values in an ordered multiset.**  
   Duplicates matter, so a plain set is insufficient. The ordered structure lets us find the predecessor and successor of an inserted or removed value in `O(log n)`.

3. **Track adjacent sorted gaps in a second multiset.**  
   If the sorted window is `a < b < c`, the relevant gaps are `b-a` and `c-b`. The window is valid iff the maximum stored gap is `<= k`. This converts a global sorted-order condition into a small maintained summary.

4. **Insert `readings[right]`.**  
   Find its predecessor `p` and successor `s` in the ordered multiset. Before insertion, `p` and `s` may have contributed gap `s-p`. After insertion, that gap disappears and is replaced by `x-p` and `s-x`. This update is local and preserves the invariant that the gap multiset exactly matches adjacent pairs in sorted order.

5. **Shrink while invalid.**  
   While the maximum gap exceeds `k`, remove `readings[left]`. On removal, reverse the same local logic: delete gaps involving the removed value, and if both neighbors remain, restore the bridged gap between them.

6. **Record the answer after restoration.**  
   Once the window is valid, update `best = max(best, right - left + 1)`. Correctness follows from the standard sliding-window invariant: for each `right`, the algorithm maintains the leftmost valid window ending at `right`, so no longer valid candidate ending there is missed.

## 📊 Worked Example
Example: `readings = [1, 10, 2, 11, 3]`, `k = 3`

| Step | Action | Sorted Window | Gaps | Valid? | Window |
|---|---|---|---|---|---|
| 1 | add 1 | `[1]` | `[]` | yes | `[1]` |
| 2 | add 10 | `[1,10]` | `[9]` | no | shrink |
| 3 | remove 1 | `[10]` | `[]` | yes | `[10]` |
| 4 | add 2 | `[2,10]` | `[8]` | no | shrink |
| 5 | remove 10 | `[2]` | `[]` | yes | `[2]` |
| 6 | add 11 | `[2,11]` | `[9]` | no | shrink |
| 7 | remove 2 | `[11]` | `[]` | yes | `[11]` |
| 8 | add 3 | `[3,11]` | `[8]` | no | shrink |

The only length-2 valid window appears when adjacent values are close enough, such as `[10,11]` if they become contiguous in another arrangement. Here, every mixed low/high pair creates a gap larger than `3`, so the maximum valid contiguous length is `2`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n log n)`. Each reading is inserted once and removed once from the ordered multiset, and each such update performs a constant number of predecessor/successor and gap-multiset operations, each `O(log n)`. At `10^6` elements this is still practical in native implementations; at `10^9`, even optimal asymptotics are dominated by I/O and system constraints.

### Space Complexity
`O(n)` in the worst case, owned by the ordered multiset of current window values plus the multiset of adjacent gaps. This cannot be reduced asymptotically without giving up dynamic ordered access; the trade-off would be slower recomputation or offline processing.

## 💡 Key Takeaways
- If a window condition depends on the elements **after sorting**, think beyond min/max; you likely need an ordered structure inside a sliding window.
- When validity can be expressed via **adjacent relationships in sorted order**, maintain those relationships incrementally instead of rescanning the full window.
- Duplicates are easy to mishandle: use a multiset or indexed ordered container, not a plain set, or removals and neighbor discovery become incorrect.
- On insert/remove, update the “bridged” predecessor-successor gap carefully; forgetting to delete or restore that gap is the core off-by-one-style bug here.
- The transferable design insight is to convert an expensive global predicate into a maintained local summary whose updates are bounded and composable.

## 🚀 Variations & Further Practice
- Require both `max(sorted_adjacent_gap) <= k` and `max(window) - min(window) <= m`; same sliding-window skeleton, but now two independent ordered invariants must stay consistent.
- Ask for the **count** of valid subarrays instead of the longest one; once validity is maintained, each `right` contributes `right - left + 1`, but correctness depends on monotonicity of the predicate.
- Extend to online updates over arbitrary insertion/deletion positions rather than a pure sliding window; this becomes a balanced-tree or segment-tree problem with dynamic neighbor-gap maintenance.