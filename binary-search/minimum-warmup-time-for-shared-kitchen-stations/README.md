# Minimum Warmup Time for Shared Kitchen Stations

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Arrays

---

## 🗂 Problem Overview
Given two sorted integer arrays, `stations` and `heaters`, find the smallest integer warmup time `t` such that every station lies within distance `t` of at least one heater. The output is that minimum feasible `t`. The problem is non-trivial because input sizes reach `2 * 10^5`, coordinates span `[-10^9, 10^9]`, and brute-force nearest-heater checks or per-station scans are too expensive at scale.

## 🌍 Engineering Impact
This pattern shows up whenever a system must find the minimum service radius, timeout, or capacity threshold that makes full coverage feasible. Examples include CDN edge placement, warehouse-to-zipcode delivery radius tuning, cellular tower coverage, and stream-processing watermark lag budgets. At scale, the wrong approach degenerates into repeated full scans or quadratic matching, which collapses under large fleets, large geographies, or high-cardinality event streams. The decision-search framing matters because it separates feasibility from optimization: once coverage for a candidate threshold is monotonic, binary search turns an expensive tuning problem into a predictable, production-safe control loop.

## 🔍 Problem Statement
You are given two sorted arrays:

- `stations[i]`: hallway position of the `i`-th kitchen station
- `heaters[j]`: hallway position where a heater may exist

A heater configured with warmup time `t` covers every station within absolute distance `t`. Return the minimum integer `t` such that every station is covered by at least one heater.

Constraints:

- `1 <= stations.length, heaters.length <= 2 * 10^5`
- `-10^9 <= stations[i], heaters[i] <= 10^9`
- Both arrays are sorted in non-decreasing order
- Duplicates may appear in either array

Examples:

- `stations = [1, 5, 9]`, `heaters = [2, 8]` → `3`
- `stations = [-4, 0, 6, 14]`, `heaters = [-1, 10]` → `4`

The key constraint is scale: with up to `4 * 10^5` total elements, the solution must avoid nested scans and exploit the monotonicity of “is warmup time `t` sufficient?”

## 🪜 How to Solve This
1. Read the problem → we are not asked to construct coverage, only to find the minimum threshold that makes coverage possible.

2. That suggests a decision version: for a fixed warmup time `t`, can all stations be covered?

3. Once you phrase it that way, notice monotonicity:
   - if `t` works, any larger `t` also works
   - if `t` fails, any smaller `t` also fails

4. Monotonic feasibility immediately suggests binary search on the answer, not on array indices.

5. Now solve the feasibility check efficiently. Since both arrays are already sorted, use a greedy two-pointer scan:
   - for each heater, its coverage interval is `[heater - t, heater + t]`
   - advance through stations while they fall inside that interval
   - if all stations are consumed, `t` is feasible

6. Why greedy works: coverage intervals are processed left to right, and stations are sorted. There is no benefit in revisiting earlier heaters or skipping a coverable station.

7. Combine the two:
   - binary search over `t`
   - linear feasibility check per candidate
   - total cost `O((n + m) log R)`

That is the standard “binary search on answer + monotone predicate” pattern.

## 🧩 Algorithm Walkthrough
1. **Define the search space.**  
   Use **Binary Search on Answer**. The minimum possible warmup time is `0`. A safe upper bound is the maximum distance between extreme stations and heaters, e.g. `max(abs(stations[0] - heaters[-1]), abs(stations[-1] - heaters[0]))`. This guarantees the true answer lies in `[0, hi]`.

2. **Build a feasibility predicate `canCover(t)`.**  
   Use the **Greedy Two Pointers** pattern. Maintain pointer `i` into `stations`. Iterate heaters from left to right. For each heater position `h`, its coverage interval is `[h - t, h + t]`. While `stations[i]` lies inside that interval, increment `i`.

3. **Maintain the invariant.**  
   After processing the first `k` heaters, all stations with index `< i` are covered, and no station with index `>= i` has been covered yet. Because both arrays are sorted, later heaters cannot help with stations left of the current pointer in any better way than the current scan already did.

4. **Decide feasibility.**  
   If `i == stations.length`, every station was covered, so `t` is feasible. Otherwise it is not.

5. **Binary search for the minimum feasible value.**  
   Compute `mid`. If `canCover(mid)` is true, shrink right bound to `mid`; otherwise move left bound to `mid + 1`. The invariant is: answer always remains inside the current search interval.

6. **Return the converged bound.**  
   When `lo == hi`, it is the smallest feasible warmup time.

This abstraction is correct because the predicate is monotone and the greedy scan computes feasibility in linear time without backtracking.

## 📊 Worked Example
Example: `stations = [-4, 0, 6, 14]`, `heaters = [-1, 10]`

Check candidate `t = 4`:

| Step | Heater | Coverage Interval | Station Pointer Before | Covered Stations | Pointer After |
|---|---:|---|---:|---|---:|
| 1 | -1 | `[-5, 3]` | 0 | `-4, 0` | 2 |
| 2 | 10 | `[6, 14]` | 2 | `6, 14` | 4 |

Pointer reaches `4`, which equals `stations.length`, so `t = 4` is feasible.

Check smaller `t = 3`:

- Heater `-1` covers `[-4, 2]` → covers `-4, 0`
- Heater `10` covers `[7, 13]` → misses `6` and `14`

Not all stations are covered, so `t = 3` is infeasible.

Binary search uses this monotonic split:
- infeasible at `3`
- feasible at `4`

Therefore the minimum warmup time is `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O((n + m) log R)`, where `n = stations.length`, `m = heaters.length`, and `R` is the numeric answer range. Each binary-search iteration runs one linear two-pointer feasibility scan. This scales comfortably to around `10^6` elements; at `10^9` elements, even linear passes become operationally dominant and require distributed partitioning.

### Space Complexity
`O(1)` auxiliary space beyond the input arrays. The algorithm stores only indices and bounds for binary search. Space cannot be meaningfully reduced further; the main trade-off is not memory but whether to precompute alternative structures for different query patterns.

## 💡 Key Takeaways
- If the problem asks for the minimum numeric threshold that makes a condition true, check whether the condition is monotone and apply binary search on the answer.
- When both inputs are sorted and coverage is interval-based, a greedy two-pointer feasibility scan is usually the right primitive.
- Be careful with inclusive boundaries: a station at exactly `heater - t` or `heater + t` is covered.
- Use a safe upper bound and overflow-safe midpoint calculation, especially with coordinates near `±10^9`.
- In production systems, separating “feasibility for a candidate threshold” from “searching the optimal threshold” is a reusable design pattern for tuning capacity, latency, and coverage controls.

## 🚀 Variations & Further Practice
- **Unsorted inputs with repeated online queries:** first sort once, then answer many warmup-time checks efficiently; the twist is optimizing for query throughput rather than one-shot computation.
- **Place at most `k` new heaters to minimize maximum distance:** same optimization flavor, but feasibility now includes strategic placement, not just validating fixed intervals.
- **2D coverage instead of 1D hallway positions:** monotonic search may still apply, but the feasibility check becomes geometric and usually loses the simplicity of a linear two-pointer scan.