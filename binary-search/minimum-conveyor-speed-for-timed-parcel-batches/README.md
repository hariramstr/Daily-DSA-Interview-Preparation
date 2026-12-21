# Minimum Conveyor Speed for Timed Parcel Batches

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Monotonic Predicate, Array

---

## 🗂 Problem Overview
Given two arrays, `parcels` and `deadlines`, find the minimum integer conveyor speed `s` such that processing batches sequentially at speed `s` finishes each batch by its corresponding deadline. Batch `i` takes `ceil(parcels[i] / s)` minutes, and completion time is cumulative across all prior batches. Return the smallest feasible `s`, or `-1` if none exists. The non-trivial part is that deadlines apply to prefix completion times, not independent batches.

## 🌍 Engineering Impact
This pattern shows up anywhere throughput must be provisioned against ordered latency budgets: streaming ETL stages, warehouse robotics, CI job runners, media transcoding queues, and API gateways enforcing sequential work under SLA cutoffs. The core decision is not “how fast can we go,” but “what is the minimum capacity that keeps every prefix on time.” At scale, brute-force tuning wastes compute or misses deadlines unpredictably. Monotonic feasibility plus binary search enables deterministic capacity sizing, admission control, and what-if planning without simulating every possible throughput level.

## 🔍 Problem Statement
You are given two arrays of equal length `n` where `1 <= n <= 100000`:

- `parcels[i]`: number of items in batch `i`
- `deadlines[i]`: latest minute by which batch `i` must be fully completed

A single conveyor processes batches in the given order at constant integer speed `s` items per minute. Batch `i` requires `ceil(parcels[i] / s)` whole minutes. Total elapsed time is cumulative, so batch `i` completes after all previous batches plus its own processing time.

Return the minimum integer `s` such that every batch completes by `deadlines[i]`. If no speed works, return `-1`.

Use 64-bit arithmetic for accumulated time.

Examples:

- `parcels = [8, 5, 10], deadlines = [3, 5, 8]` → `4`
- `parcels = [7, 7, 7], deadlines = [1, 2, 2]` → `-1`

The key constraint is `n = 1e5` with values up to `1e9`, which rules out linear scanning over candidate speeds.

## 🪜 How to Solve This
1. Read the problem → notice the output is a **minimum integer speed**, not a schedule.
2. For any fixed speed `s`, the result is easy to check: simulate batches in order, accumulate `ceil(parcels[i] / s)`, and fail immediately if cumulative time exceeds `deadlines[i]`.
3. Ask the important question: if speed `s` works, what about `s + 1`? Higher speed can only reduce or preserve every batch duration, so feasibility is monotonic.
4. Monotonic predicate + minimum satisfying value → this is classic **binary search on the answer**.
5. Define `feasible(s)` as “all batches meet deadlines at speed `s`.”
6. Search the smallest `s` where `feasible(s)` is true.
7. Before or during the search, account for impossible cases. If even an extremely large speed cannot satisfy the prefix deadlines, return `-1`.
8. Use integer ceiling division carefully: `(x + s - 1) / s`.
9. Use 64-bit accumulated time because up to `1e5` batches can each contribute large rounded durations.

Once you see “minimum capacity” and “feasibility gets easier as capacity increases,” the binary-search framing becomes immediate.

## 🧩 Algorithm Walkthrough
1. **Identify the pattern: Binary Search on a Monotonic Predicate.**  
   The predicate is `feasible(s)`: after processing batches sequentially at speed `s`, every completion time is `<= deadlines[i]`. This is monotonic because increasing `s` never increases `ceil(parcels[i] / s)`.

2. **Choose a search range.**  
   The lower bound is `1`, since speed is a positive integer. A safe upper bound is `max(parcels)`, because any batch of size `x` finishes in at most `1` minute when `s >= x`. If a solution exists, one exists within this range; beyond that, every batch still takes at least `1` minute, so deadlines constrained by prefix count cannot improve further.

3. **Implement `feasible(s)`.**  
   Iterate from left to right, maintaining `elapsed`. For each batch, add `(parcels[i] + s - 1) / s`. If `elapsed > deadlines[i]`, return `false` immediately. The invariant is: after processing index `i`, `elapsed` equals the exact completion time of batch `i` at speed `s`.

4. **Check impossibility.**  
   Evaluate `feasible(max(parcels))`. At that speed, each batch takes exactly `1` minute, which is the theoretical minimum under whole-minute processing. If this fails, no larger speed can help, so return `-1`.

5. **Run binary search for the first true.**  
   While `lo < hi`, compute `mid`. If `feasible(mid)` is true, keep the left half including `mid`; otherwise search right. The invariant is: the answer, if it exists, always remains in `[lo, hi]`.

6. **Return `lo`.**  
   At termination, `lo == hi` and points to the minimum feasible speed.

## 📊 Worked Example
Use `parcels = [8, 5, 10]`, `deadlines = [3, 5, 8]`.

First, `max(parcels) = 10`. Since `feasible(10)` succeeds, a solution exists.

Binary search over `[1, 10]`:

| Speed `s` | Batch times `ceil(x/s)` | Completion times | Feasible? |
|---|---:|---:|---|
| 5 | `[2, 1, 2]` | `[2, 3, 5]` | Yes |
| 3 | `[3, 2, 4]` | `[3, 5, 9]` | No |
| 4 | `[2, 2, 3]` | `[2, 4, 7]` | Yes |

Trace:
1. `lo=1, hi=10, mid=5` → feasible, so answer is in `[1,5]`
2. `lo=1, hi=5, mid=3` → not feasible, so answer is in `[4,5]`
3. `lo=4, hi=5, mid=4` → feasible, so answer is in `[4,4]`

Return `4`, the smallest speed meeting all deadlines.

## ⏱ Complexity Analysis
### Time Complexity
Each feasibility check scans the array once, so it costs `O(n)`. Binary search performs `O(log M)` checks where `M = max(parcels)`, giving total complexity `O(n log M)`. With `n = 1e5` and `M <= 1e9`, this is practical; at `1e6`, still manageable, while linear search over speeds would be catastrophic.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only loop variables, bounds, and a 64-bit accumulator. No extra arrays or heaps are required. Space cannot be meaningfully reduced further without changing the execution model; the main trade-off is readability versus inlining the feasibility check.

## 💡 Key Takeaways
- If the problem asks for the **minimum integer capacity/rate/speed** and checking one candidate is straightforward, look for binary search on the answer.
- If “works at `x`” implies “works at any larger `x`,” you have a monotonic predicate and should exploit it.
- The impossibility check matters: once every batch already takes the minimum possible `1` minute, higher speed cannot reduce prefix completion times further.
- Use ceiling division as `(x + s - 1) / s` and 64-bit `elapsed`; both are common sources of silent wrong answers.
- In production systems, this pattern is capacity sizing under ordered SLA constraints: search over provisioned throughput, not over schedules.

## 🚀 Variations & Further Practice
- Allow **multiple conveyors** processing batches in parallel with assignment decisions. The monotonic predicate may still exist, but feasibility becomes a scheduling problem rather than a simple prefix simulation.
- Replace per-batch deadlines with a **global budget plus per-prefix penalties**. The search target remains a rate, but feasibility may require dynamic programming instead of a single linear pass.
- Let conveyor speed vary over time with a fixed **energy or cost budget**. The monotonicity may shift from speed to budget, introducing a nested optimization problem.