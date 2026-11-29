# Minimum Archive Window for Sequential Backups

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Array

---

## 🗂 Problem Overview
Given an ordered list of backup job sizes and at most `m` archive windows, find the smallest window capacity `C` that lets every job be processed in order. Each window must take a contiguous block, no job can be split, and all jobs must be assigned exactly once. The difficulty is not partitioning itself, but finding the minimum feasible capacity under large input bounds, where checking every possible capacity is computationally infeasible.

## 🌍 Engineering Impact
This pattern shows up anywhere ordered work must be packed into bounded execution slots: batch compaction in storage engines, nightly ETL window sizing, log segment shipping, media transcoding queues, and sequential replication catch-up. The operational question is usually not “can I schedule this?” but “what is the minimum safe capacity or budget that guarantees completion?” Without exploiting monotonic feasibility, capacity planning becomes either brute-force expensive or operationally conservative. The binary-search-plus-greedy pattern gives a deterministic way to compute tight provisioning thresholds while preserving ordering constraints that real systems often cannot relax.

## 🔍 Problem Statement
You are given an array `sizes` of length `n`, where `sizes[i]` is the size of the `i`-th backup job, and an integer `m` representing the maximum number of archive windows available. Jobs must be archived in the given order. Each archive window processes one contiguous block of jobs, and the sum of sizes in that block must not exceed capacity `C`.

Find the minimum integer `C` such that all jobs can be assigned using at most `m` windows.

Constraints:
- `1 <= n <= 200000`
- `1 <= m <= n`
- `1 <= sizes[i] <= 10^9`
- Answer fits in 64-bit signed integer

Examples:
- `sizes = [8, 2, 7, 4, 5, 6], m = 3` → `13`
- `sizes = [10, 1, 1, 1, 10], m = 2` → `13`

Edge cases matter:
- `m = n` → answer is `max(sizes)`
- `m = 1` → answer is `sum(sizes)`

The key algorithmic constraint is the large search space for `C`, which rules out linear probing.

## 🪜 How to Solve This
1. Read the problem → this is an ordered partitioning problem, not a reordering or knapsack problem. Contiguity and fixed order are the dominant constraints.
2. Ask what the answer looks like → we are not returning the partition, only the minimum capacity that makes some valid partition possible.
3. Notice the lower and upper bounds:
   - Capacity must be at least the largest single job.
   - Capacity never needs to exceed the total sum.
4. Ask how to test a candidate capacity `C` → greedily pack jobs left to right into the current window until the next job would overflow, then open a new window.
5. Why greedy works → for a fixed `C`, delaying a split as long as possible minimizes the number of windows used. Any earlier split cannot reduce window count.
6. Observe monotonicity → if capacity `C` is feasible, then every larger capacity is also feasible.
7. Monotonic predicate over an integer range → binary search the answer between `max(sizes)` and `sum(sizes)`.

That chain gets you from “partitioning” to “binary search on answer” cleanly.

## 🧩 Algorithm Walkthrough
1. **Establish the search interval**  
   Use `low = max(sizes)` and `high = sum(sizes)`.  
   This is correct because no capacity below the largest job can ever work, and one window holding everything always works when capacity equals the total sum.

2. **Define the feasibility predicate**  
   For a candidate capacity `mid`, scan `sizes` left to right and greedily accumulate jobs into the current window. If adding the next job exceeds `mid`, start a new window and continue.  
   Invariant: after processing each prefix, the greedy construction uses the minimum possible number of windows for that prefix under capacity `mid`.

3. **Reject early when windows exceed `m`**  
   If the running window count becomes greater than `m`, `mid` is infeasible.  
   This preserves efficiency and makes the predicate linear in practice as well as in theory.

4. **Binary search the first feasible capacity**  
   If `mid` is feasible, record that the answer is at most `mid` and move left: `high = mid`.  
   Otherwise move right: `low = mid + 1`.  
   Invariant: the true answer always remains in `[low, high]`.

5. **Terminate when bounds converge**  
   When `low == high`, that value is the minimum feasible capacity.  
   This is the standard **Binary Search on Answer** pattern, with a **Greedy Feasibility Check** as the monotonic predicate. It is the right abstraction because the optimization target is scalar, bounded, and feasibility only changes once from false to true.

## 📊 Worked Example
Take `sizes = [8, 2, 7, 4, 5, 6]`, `m = 3`.

Initial bounds: `low = 8`, `high = 32`

| mid | Greedy windows formed | windows used | feasible? |
|---|---|---:|---|
| 20 | `[8,2,7] [4,5,6]` | 2 | yes |
| 14 | `[8,2] [7,4] [5,6]` | 3 | yes |
| 11 | `[8,2] [7,4] [5,6]` but `[7,4]=11`, `[5,6]=11` → actually 4 windows: `[8,2] [7,4] [5] [6]` | 4 | no |
| 13 | `[8,2] [7,4] [5,6]` | 3 | yes |
| 12 | `[8,2] [7,4] [5] [6]` | 4 | no |

Binary search narrows to `13`.  
The important state is not the exact partition at every step, but the number of windows the greedy scan requires for each candidate capacity.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log S)`, where `S = sum(sizes) - max(sizes) + 1` is the capacity search range. Each binary-search step performs one linear feasibility scan. In practice, that is roughly `n * 40` for 64-bit sums, which remains tractable at `10^6` scale; linear scanning capacities would not.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only running sums, bounds, and a window counter. Space cannot meaningfully be reduced further; the main trade-off is using 64-bit arithmetic everywhere to avoid overflow in sums and midpoint calculations.

## 💡 Key Takeaways
- If the problem asks for the minimum numeric limit that makes an ordered process feasible, look for a monotonic predicate and binary search on the answer.
- If a fixed candidate can be validated by a single left-to-right pass that greedily delays decisions, that is a strong signal the feasibility check is linear.
- Use `low = max(sizes)`, not `0` or `min(sizes)`; otherwise the search includes impossible capacities and complicates correctness.
- Count windows carefully: initialize with one active window, and start a new one only when adding the current job would exceed capacity.
- In production systems, this pattern is a capacity-planning primitive: compute the smallest safe budget under hard ordering constraints instead of overprovisioning by intuition.

## 🚀 Variations & Further Practice
- **Split Array Largest Sum**: same core problem, framed as minimizing the largest subarray sum; the twist is recognizing it despite different domain language.
- **Ship Packages Within D Days**: identical monotonic-capacity structure, but phrased as daily shipping limits; useful for reinforcing binary search on answer.
- **Minimize the maximum load with reorderable jobs**: harder because once order constraints are removed, the greedy feasibility check changes completely and may become NP-hard depending on the variant.