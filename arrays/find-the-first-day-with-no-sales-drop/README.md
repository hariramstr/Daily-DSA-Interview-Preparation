# Find the First Day With No Sales Drop

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Linear Scan, Simulation

---

## 🗂 Problem Overview
Given an integer array `sales`, return the smallest index `i > 0` where `sales[i] >= sales[i - 1]`. That index is the first day when sales stop decreasing relative to the previous day. If every day strictly drops from the one before, return `-1`. The key constraint is not complexity in the abstract, but recognizing that the answer depends only on adjacent comparisons, so a single left-to-right pass is sufficient and optimal.

## 🌍 Engineering Impact
This pattern shows up anywhere systems detect the first break in a monotonic trend: revenue anomaly monitors, latency regression dashboards, autoscaling feedback loops, streaming KPI pipelines, and warehouse inventory burn-down alerts. At scale, the important decision is whether you need full historical analysis or just the earliest threshold-crossing event. If you overbuild this into sorting, buffering, or multi-pass aggregation, you add latency and memory pressure for no gain. A linear scan enables constant-space online processing, which matters in telemetry agents, edge services, and stream processors where data arrives incrementally and decisions must be made immediately.

## 🔍 Problem Statement
You are given an integer array `sales` where `sales[i]` is the number of items sold on day `i`. A day is considered stable if its sales are greater than or equal to the previous day's sales. Day `0` is never a valid answer because it has no previous day.

Return the first index `i` such that:

- `i > 0`
- `sales[i] >= sales[i - 1]`

If no such index exists, return `-1`.

**Constraints:**
- `1 <= sales.length <= 100000`
- `0 <= sales[i] <= 1000000`

These constraints rule out unnecessary work but do not require advanced data structures; the algorithmic choice is driven by the fact that only neighboring elements matter.

**Examples:**
- `sales = [12, 9, 7, 7, 5]` → `3`
- `sales = [20, 18, 15, 10]` → `-1`

Edge cases include arrays of length `1`, equal adjacent values, and a stable day appearing immediately at index `1`.

## 🪜 How to Solve This
1. Read the condition carefully → the problem does **not** ask for the maximum, the first increase, or any global property. It asks for the **earliest index** where the drop stops.

2. Notice the comparison is local → `sales[i]` is only compared with `sales[i - 1]`. That immediately rules out sorting, prefix structures, or nested scans.

3. Because we need the **first** valid day, left-to-right order matters → once we find an index satisfying `sales[i] >= sales[i - 1]`, we can return immediately. No later index can be a better answer.

4. That suggests the standard pattern: **linear scan over adjacent pairs**. Start from index `1`, since index `0` cannot qualify.

5. At each step, compare current day to previous day:
   - If current is at least previous, return the current index.
   - Otherwise continue scanning.

6. If the scan finishes without a match, every adjacent pair was strictly decreasing, so the correct result is `-1`.

The reasoning is straightforward because the problem is really a first-match search over a derived boolean condition on consecutive elements.

## 🧩 Algorithm Walkthrough
1. **Use the Linear Scan pattern over adjacent elements.**  
   This is the right abstraction because the predicate depends only on `sales[i - 1]` and `sales[i]`. No state beyond the current index is required.

2. **Initialize iteration at index `1`.**  
   Day `0` is explicitly excluded, so starting at `1` both respects the problem contract and avoids special-case branching during the scan.

3. **For each index `i`, evaluate `sales[i] >= sales[i - 1]`.**  
   This directly encodes the definition of a stable day. Equality counts, so the comparison must be non-strict.  
   **Invariant:** before checking index `i`, no index in `[1, i - 1]` has satisfied the condition; otherwise we would already have returned.

4. **If the condition is true, return `i` immediately.**  
   This is correct because we scan in increasing index order. The first match encountered is therefore the smallest valid index.

5. **If the condition is false, continue.**  
   A strict drop at this position tells us only that `i` is not the answer. It says nothing about later positions, so the scan proceeds.

6. **If the loop completes, return `-1`.**  
   At that point every adjacent pair has been checked and all failed the stability condition.  
   **Final invariant:** all indices `1..n-1` satisfy `sales[i] < sales[i - 1]`, so no stable day exists.

This is effectively a simulation of daily trend checking, but algorithmically it is just a first-satisfying-index search on adjacent comparisons.

## 📊 Worked Example
Consider `sales = [12, 9, 7, 7, 5]`.

| i | sales[i - 1] | sales[i] | `sales[i] >= sales[i - 1]` | Action |
|---|---:|---:|---|---|
| 1 | 12 | 9 | false | continue |
| 2 | 9 | 7 | false | continue |
| 3 | 7 | 7 | true | return `3` |

Trace:
1. Start at `i = 1` because index `0` cannot be an answer.
2. Compare day `1` to day `0`: `9 < 12`, so sales still dropped.
3. Compare day `2` to day `1`: `7 < 9`, still dropping.
4. Compare day `3` to day `2`: `7 >= 7`, so the drop stops here.
5. Return `3` immediately; there is no need to inspect index `4` because the problem asks for the first stable day.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in **O(n)** time, where `n` is `sales.length`, because it performs at most one adjacent comparison per element after index `0`. At `10^6` elements, this is still a cheap sequential pass. At `10^9`, it becomes throughput-bound, but remains asymptotically optimal since every candidate position may need inspection.

### Space Complexity
The algorithm uses **O(1)** extra space. It stores only the loop index and reads values directly from the input array. There is no auxiliary structure to reduce further; any alternative would trade simplicity for no meaningful memory gain.

## 💡 Key Takeaways
- If a problem asks for the **first index** where a condition on neighboring elements becomes true, think **left-to-right linear scan** before considering heavier machinery.
- When the predicate depends only on `arr[i]` and `arr[i - 1]`, that is a strong signal that sorting, heaps, or prefix data structures are unnecessary.
- Start from index `1`, not `0`; the first element has no predecessor and is explicitly disallowed.
- Use `>=`, not `>`; equal adjacent values count as “no drop,” and this is the most common correctness bug here.
- In production monitoring paths, prefer single-pass, constant-space detection when the business question is “first threshold break,” not full retrospective analysis.

## 🚀 Variations & Further Practice
- Return **all** stable days instead of the first one. The twist is that early exit disappears, so you shift from first-match detection to full result collection.
- Find the first day where sales are greater than or equal to the value **k days earlier**. The twist is changing the comparison window from adjacent elements to fixed-offset lookback.
- In a streaming setting, emit an alert the first time a decreasing trend stops across an unbounded input. The twist is online processing with no full array and potentially stateful event semantics.