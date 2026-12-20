# Minimum Daylight Buffer for Mountain Hike Segments

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Array

---

## 🗂 Problem Overview
Given an array `segments` where each value is the hours required for one trail segment, compute the smallest integer daylight budget `D` that lets the hiker finish all segments in order within `maxDays`. A segment cannot be split across days, so each day is a contiguous block of segments. The challenge is finding the minimum feasible capacity efficiently under large input sizes, where brute-force search over all possible `D` values is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a fixed ordered workload must be partitioned under a capacity budget: batch sizing in streaming pipelines, log compaction windows, CI job sharding, media transcoding chunks, and warehouse picking routes. The key production concern is not just feasibility, but the minimum viable capacity that still meets an SLA. Without this approach, teams often overprovision buffers, workers, or quotas because exhaustive search is intractable at scale. Binary search over a monotonic feasibility function turns a potentially massive optimization space into a predictable, low-latency decision procedure that is easy to reason about operationally.

## 🔍 Problem Statement
You are given:

- `segments[i]`: hours required to complete the `i`th trail segment
- `maxDays`: maximum number of days allowed

Segments must be completed in order, and no segment may be split across two days. For a candidate daylight value `D`, simulate the hike greedily: keep adding segments to the current day until the next one would exceed `D`, then start a new day. Return the minimum integer `D` such that all segments fit within at most `maxDays` days.

Constraints:

- `1 <= n <= 100000`
- `1 <= segments[i] <= 1000000000`
- `1 <= maxDays <= n`
- Answer fits in signed 64-bit integer

Examples:

- `segments = [7,2,5,10,8], maxDays = 2` → `18`
- `segments = [3,6,2,4,7], maxDays = 3` → `9`

The decisive constraint is input size: `n` can be `100000`, and segment values are large, so naive enumeration of all possible daylight capacities is not viable.

## 🪜 How to Solve This
1. Read the problem → this is not about rearranging or optimizing arbitrary partitions. Order is fixed, and each day gets a contiguous slice.
2. Ask what happens if daylight `D` is given → the number of days needed is easy to simulate greedily in one pass.
3. Notice the monotonic property → if `D` works, any larger `D` also works. If `D` fails, any smaller `D` must fail.
4. Monotonic feasibility usually means binary search on the answer, not on the array.
5. Establish bounds:
   - Lower bound = `max(segments)` because every segment must fit in one day.
   - Upper bound = `sum(segments)` because one giant day always works.
6. For each midpoint `D`, simulate days used:
   - accumulate segment hours
   - if the next segment would exceed `D`, start a new day
7. If simulated days `<= maxDays`, `D` is feasible, so try smaller.
8. Otherwise, `D` is too small, so search larger.

That chain gets you from “partitioning problem” to “binary search over capacity” quickly and reliably.

## 🧩 Algorithm Walkthrough
1. **Identify the pattern: Binary Search on Answer + Greedy Feasibility Check.**  
   We are not searching for an index; we are searching for the minimum capacity `D` satisfying a predicate: “can finish in at most `maxDays` days.” This predicate is monotonic, which is exactly what binary search requires.

2. **Set the search interval.**  
   Let `low = max(segments)` and `high = sum(segments)`.  
   - `low` is necessary because no day can hold less than the largest single segment.  
   - `high` is sufficient because doing everything in one day is always feasible.

3. **Define the feasibility function.**  
   Scan `segments` left to right, maintaining `currentDayHours` and `daysUsed`. Start with one day.  
   For each segment:
   - if `currentDayHours + segment <= D`, keep it in the current day
   - otherwise, increment `daysUsed` and start a new day with that segment  
   This is greedy, and it is correct because delaying a forced split never helps; packing each day as much as possible minimizes the number of days for that `D`.

4. **Run binary search.**  
   Compute `mid = low + (high - low) / 2`.  
   - If `mid` is feasible, record it implicitly by moving `high = mid`
   - If not, move `low = mid + 1`

5. **Maintain the invariant.**  
   Throughout the search:
   - all values `< low` are known infeasible
   - all values `>= high` are feasible candidates  
   When `low == high`, that value is the smallest feasible daylight budget.

6. **Use 64-bit arithmetic.**  
   `sum(segments)` can exceed 32-bit range, so bounds and running totals must use `long`/`long long`.

## 📊 Worked Example
Example: `segments = [7, 2, 5, 10, 8]`, `maxDays = 2`

Initial bounds: `low = 10`, `high = 32`

| mid | Simulation | Days Used | Feasible? | Next Range |
|---|---|---:|---|---|
| 21 | `[7,2,5] [10,8]` | 2 | Yes | `[10,21]` |
| 15 | `[7,2,5] [10] [8]` | 3 | No | `[16,21]` |
| 18 | `[7,2,5] [10,8]` | 2 | Yes | `[16,18]` |
| 17 | `[7,2,5] [10] [8]` | 3 | No | `[18,18]` |

Result: `18`

Trace intuition:
- `15` fails because `10` and `8` cannot share a day, forcing three days.
- `18` works exactly at the threshold: first day uses `14`, second day uses `18`.
- Binary search converges because feasibility flips once and never flips back.

## ⏱ Complexity Analysis

### Time Complexity
`O(n log S)`, where `n` is the number of segments and `S = sum(segments) - max(segments) + 1` is the search space for `D`. Each binary-search step runs one linear feasibility scan. This scales well: even with `10^6` items, the logarithmic factor stays small; at `10^9` candidate capacities, search depth is still only around 30–60 checks.

### Space Complexity
`O(1)` auxiliary space. The algorithm uses a few counters and bounds; no extra arrays or heap structures are required. Space cannot meaningfully be reduced further without changing the execution model, since the input itself dominates memory.

## 💡 Key Takeaways
- If the problem asks for the **minimum capacity / speed / budget** that makes a process feasible, check whether feasibility is monotonic and binary-search the answer.
- If work items must stay **in original order** and form contiguous groups, that is a strong signal for greedy simulation rather than combinatorial partitioning.
- The lower bound is **not** `0` or `1`; it must be `max(segments)`, otherwise the feasibility check is meaningless for values that cannot fit a single segment.
- Be careful with binary-search boundaries: for “find minimum feasible,” use `high = mid` on success and `low = mid + 1` on failure, not `high = mid - 1`.
- In production systems, this pattern is a clean way to convert expensive capacity planning into a deterministic decision function plus logarithmic search over the control parameter.

## 🚀 Variations & Further Practice
- **Split Array Largest Sum**: same core problem; framed as minimizing the largest subarray sum across `k` partitions. The twist is recognizing the exact same monotonic capacity predicate under different language.
- **Capacity To Ship Packages Within D Days**: ordered shipment batching with daily capacity. Harder operationally because the domain language obscures that it is the same binary-search-on-answer template.
- **Koko Eating Bananas / minimum processing rate problems**: similar search pattern, but the feasibility function changes from contiguous grouping to per-item rate computation, which tests whether you can generalize the monotonic-search abstraction.