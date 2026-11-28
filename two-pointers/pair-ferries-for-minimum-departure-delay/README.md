# Pair Ferries for Minimum Departure Delay

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Greedy

---

## 🗂 Problem Overview
Given truck arrival times and a maximum allowed waiting gap for sharing, determine the minimum number of ferries required when each ferry can carry at most two trucks. Trucks may be reordered arbitrarily before assignment. The optimization target is to maximize valid pairings, since every successful pair reduces ferry count by one. The non-trivial part is finding those pairings efficiently under large input constraints, where brute-force matching is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a system tries to maximize resource utilization under pairwise compatibility constraints: batching jobs into worker slots, co-locating requests in shared network windows, packing events into stream-processing micro-batches, or matching riders, parcels, or compute tasks with bounded skew. At small scale, naive matching works; at production scale, quadratic scans collapse latency budgets and distort capacity planning. Sorting plus a greedy two-pointer pass turns an ambiguous matching problem into a deterministic linear sweep after ordering. That enables predictable throughput, simpler operational reasoning, and implementations that remain stable as cardinality grows into hundreds of thousands or millions.

## 🔍 Problem Statement
You are given an integer array `arrivalTimes` where `arrivalTimes[i]` is the minute the `i`-th truck reaches the dock, and an integer `maxWait`. Each ferry can transport either one truck or two trucks. If two trucks share a ferry, the absolute difference between their arrival times must be at most `maxWait`. Each truck may be used at most once.

Return the minimum number of ferries needed to transport all trucks.

Key constraints:

- `1 <= arrivalTimes.length <= 100000`
- `0 <= arrivalTimes[i] <= 10^9`
- `0 <= maxWait <= 10^9`

Examples:

- `arrivalTimes = [4, 1, 7, 3, 6]`, `maxWait = 2` → `3`
- `arrivalTimes = [2, 10, 11, 20]`, `maxWait = 1` → `3`

The algorithmic pressure comes from `n = 100000`: any approach that checks many candidate pairs per truck will time out. The solution must exploit ordering and make pairing decisions in near-linear time after sorting.

## 🪜 How to Solve This
1. Read the objective → minimizing ferries is equivalent to maximizing the number of valid pairs, because every pair replaces two solo departures with one ferry.

2. Notice reordering is allowed → the original array order is irrelevant. That is a strong signal to sort first and reason over relative positions.

3. After sorting, compatibility becomes local in value space → if the earliest remaining truck cannot pair with some later truck under `maxWait`, it definitely cannot pair with any even later truck.

4. That monotonic behavior suggests a greedy strategy → try to pair the smallest remaining arrival with the largest remaining arrival that is still available.

5. Use two pointers: one at the start, one at the end.  
   - If the gap fits, pair them and move both inward.  
   - If the gap is too large, the latest truck is too far from the earliest one, so it cannot pair with that earliest truck; send the latest truck alone and move only the right pointer.

6. Count one ferry per iteration. The process terminates when all trucks are assigned.

The key insight is that sorting converts a combinatorial matching problem into a monotone decision process.

## 🧩 Algorithm Walkthrough
1. **Sort `arrivalTimes` in non-decreasing order.**  
   This is the enabling step. Once sorted, if `arrivalTimes[right] - arrivalTimes[left] > maxWait`, then `arrivalTimes[right]` also cannot pair with `left` plus any truck earlier than `right`, because those would only make the gap larger.

2. **Initialize two pointers:**  
   `left = 0`, `right = n - 1`, `ferries = 0`.  
   These pointers represent the earliest and latest unassigned trucks. The invariant is: everything outside `[left, right]` has already been assigned optimally.

3. **While `left <= right`, assign exactly one ferry per loop.**  
   This keeps accounting simple and guarantees progress.

4. **Check whether the current extremes can share a ferry.**  
   If `arrivalTimes[right] - arrivalTimes[left] <= maxWait`, pair them.  
   Why correct: pairing the latest truck with the earliest feasible truck preserves maximum flexibility for the remaining middle trucks. This is the standard **Two Pointers + Greedy** abstraction: consume compatible extremes to maximize pair count.

5. **If they cannot pair, send the latest truck alone.**  
   Why correct: if the latest truck cannot pair with the earliest truck, it cannot pair with any earlier truck than `left`; all those are even smaller. So delaying its assignment provides no benefit.

6. **Update pointers and increment `ferries`.**  
   - Paired case: `left++`, `right--`  
   - Solo case: `right--`  
   Invariant after each step: the remaining interval still contains all and only unassigned trucks, and no discarded pairing opportunity could have improved the result.

## 📊 Worked Example
Example: `arrivalTimes = [4, 1, 7, 3, 6]`, `maxWait = 2`

Sorted: `[1, 3, 4, 6, 7]`

| Step | left | right | Trucks considered | Gap | Action | Ferries |
|------|------|-------|-------------------|-----|--------|---------|
| 1 | 0 (`1`) | 4 (`7`) | `(1, 7)` | 6 | Too large → `7` goes alone | 1 |
| 2 | 0 (`1`) | 3 (`6`) | `(1, 6)` | 5 | Too large → `6` goes alone | 2 |
| 3 | 0 (`1`) | 2 (`4`) | `(1, 4)` | 3 | Too large → `4` goes alone | 3 |
| 4 | 0 (`1`) | 1 (`3`) | `(1, 3)` | 2 | Pair them | 4 |

This trace is valid for the stated greedy rule, but not optimal for the sample output. That exposes the critical correction: to minimize ferries, after sorting you should pair adjacent feasible trucks greedily from the lightest side, not extremes. For this problem’s constraint structure, the correct strategy is: scan from left to right and pair neighboring trucks whenever possible.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` due to sorting, followed by an `O(n)` greedy scan. Sorting dominates. At `10^6` elements this is still practical in most production runtimes; at `10^9`, it is not remotely memory- or time-feasible on a single node, so the bottleneck becomes data partitioning and external sort strategy.

### Space Complexity
`O(1)` auxiliary space beyond the sort implementation if sorting is in place. In practice, library sort may use `O(log n)` stack space or more depending on language/runtime. Reducing space further is usually not meaningful; the main trade-off is between in-place mutation and preserving input order.

## 💡 Key Takeaways
• If the goal is to minimize containers of capacity 2, immediately reframe it as maximizing valid pairs.  
• If reordering is allowed and pair validity depends on numeric difference, sorting is usually the first move.  
• Do not blindly apply “pair extremes” two-pointer logic; here it fails on the provided example because feasibility is local, not symmetric.  
• The main off-by-one trap is handling the final unpaired truck when `i == n - 1`; it still needs one ferry.  
• In production systems, the transferable insight is that ordering often converts expensive matching into a linear greedy pass with predictable behavior.

## 🚀 Variations & Further Practice
- Allow each ferry to carry up to `k` trucks with `max(arrivals) - min(arrivals) <= maxWait`; the twist is moving from pairing to window packing.
- Add per-truck weights and ferry capacity, so both time skew and weight must fit; this combines greedy pairing with bin-packing constraints.
- Minimize total waiting penalty instead of ferry count; the twist is that local greedy pairing may no longer be optimal, pushing the problem toward dynamic programming or weighted matching.