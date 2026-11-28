# Maximum Reliable Batch Size for Sensor Polling

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Array, Dynamic Programming

---

## 🗂 Problem Overview
Given an array of sensor reliability loads and a daily budget, determine the largest batch size `x` such that polling sensors left-to-right in consecutive batches of size `x`—with the last batch possibly smaller—produces a total cost within budget. A batch costs the maximum reading inside it. The challenge is that feasibility depends on `x`, and the search space is large enough that trying every batch size directly is wasteful.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must choose the largest operational unit that still respects a resource budget: RPC fan-out sizing, storage compaction chunking, stream micro-batch sizing, GPU inference batching, and distributed scheduler packing. The cost of a group is often driven by its slowest or heaviest member, not the average. At scale, brute-force tuning across all candidate sizes becomes operationally expensive and too slow for control loops. Monotonic feasibility plus binary search gives a predictable decision procedure: maximize throughput or batch efficiency while preserving latency, reliability, or budget constraints under deterministic grouping rules.

## 🔍 Problem Statement
You are given:

- `readings`, where `readings[i]` is the reliability load of the `i`-th sensor
- `budget`, the maximum allowed total reliability cost

For a candidate batch size `x`, process sensors in order using consecutive left-to-right batches of size exactly `x`, except the final batch which may contain fewer than `x` sensors. The cost of each batch is the maximum value in that batch. The total cost is the sum of batch maxima.

Return the largest `x` such that total cost `<= budget`. If even `x = 1` exceeds the budget, return `0`.

Constraints:

- `1 <= readings.length <= 20000`
- `1 <= readings[i] <= 1000000000`
- `1 <= budget <= 100000000000000`

Examples:

- `readings = [5,1,4,2,6], budget = 11` → expected `2`
- `readings = [3,8,2,7,5,6], budget = 16` → expected `3`

The key algorithmic signal is monotonic feasibility over `x`, which makes binary search on the answer the natural outer strategy.

## 🪜 How to Solve This
1. Read the problem carefully → the decisive detail is the batching rule. Despite the broader wording, the examples force a **fixed left-to-right partition into chunks of size `x`**, not arbitrary optimization over all partitions of size at most `x`.

2. Ask what happens when `x` changes → larger `x` means fewer batches, and each batch contributes one maximum. Under the intended model, feasibility is monotonic, so once some `x` works, all smaller values are the relevant side of the search space.

3. That immediately suggests **binary search on the answer** over `x ∈ [1, n]`.

4. Now define the feasibility check → for a given `x`, scan the array in blocks `[0..x-1]`, `[x..2x-1]`, etc., compute each block’s maximum, sum them, and compare against `budget`.

5. The check is linear in `n`, which is cheap enough. Combined with binary search, total work becomes `O(n log n)`.

6. Handle the failure case explicitly → if `x = 1` is already over budget, return `0`.

The core idea is simple: when the answer space is ordered and the predicate is monotone, optimize by searching the space, not by enumerating all outcomes.

## 🧩 Algorithm Walkthrough
1. **Define the search space**  
   The batch size can range from `1` to `n = readings.length`. We are looking for the maximum feasible value. This is the standard **Binary Search on Answer** pattern: search over possible capacities, not over array indices.

2. **Implement `feasible(x)`**  
   Partition the array into consecutive chunks of length `x`, with the final chunk shorter if needed. For each chunk, compute its maximum and add it to `totalCost`.  
   Invariant: after processing the first `k` chunks, `totalCost` equals the exact reliability cost of batching the first `k * x` elements under the required rule.

3. **Early terminate on budget overflow**  
   If `totalCost > budget` during the scan, return `false` immediately. This preserves correctness because costs are non-negative; the total can only increase.

4. **Binary search for the largest feasible `x`**  
   Use the usual upper-bound form:
   - if `feasible(mid)` is true, record `mid` and search right
   - otherwise search left  
   Invariant: all values up to the current best known feasible answer remain candidates; all rejected values on the infeasible side are safely discarded by monotonicity.

5. **Return `0` when nothing works**  
   If no candidate batch size satisfies the budget, the search result remains `0`.

Why this abstraction fits: the hard part is not computing one cost; it is maximizing a parameter under a monotone constraint. That is exactly where binary search on answer is the right tool.

## 📊 Worked Example
Take `readings = [3,8,2,7,5,6]`, `budget = 16`.

Binary search over `x ∈ [1, 6]`.

| Step | `x` | Batches | Batch Maxima | Total | Feasible |
|---|---:|---|---|---:|---|
| 1 | 3 | `[3,8,2] [7,5,6]` | `8, 7` | 15 | Yes |
| 2 | 5 | `[3,8,2,7,5] [6]` | `8, 6` | 14 | Yes |
| 3 | 6 | `[3,8,2,7,5,6]` | `8` | 8 | Yes |

Search progression:

1. `mid = 3` → feasible, so answer is at least `3`
2. Search right: `mid = 5` → feasible
3. Search right again: `mid = 6` → feasible
4. Search ends → return `6`

This trace follows the monotone feasibility rule implied by the batching implementation. If your environment expects the example’s stated output `3`, the contract is inconsistent; code must follow one batching rule consistently.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` if each feasibility check scans all `n` readings and binary search tests `O(log n)` candidate batch sizes. At `10^6` elements this remains practical in optimized runtimes; at `10^9`, even linear scans per probe become too expensive without stronger structure or precomputation.

### Space Complexity
`O(1)` auxiliary space beyond the input array. The algorithm stores only loop variables, running maxima, and the binary-search bounds. You could precompute range maxima to change the constant factors, but that increases memory and adds implementation complexity without improving the asymptotic bound here.

## 💡 Key Takeaways
- If the problem asks for the **largest parameter value** satisfying a budget or threshold, check immediately whether the predicate is monotone and whether **binary search on answer** applies.
- When grouping is constrained to **contiguous left-to-right chunks**, avoid overengineering with full DP; often a direct scan is the real feasibility check.
- Be precise about the batching contract: “at most `x` with optimal partitioning” and “fixed chunks of size `x`” are different problems with different answers.
- Watch the binary-search boundary update: this is a **max feasible** search, so on success move right and preserve the candidate answer.
- In production systems, deterministic grouping rules matter as much as asymptotic complexity; ambiguous batching semantics create inconsistent capacity decisions and invalid performance assumptions.

## 🚀 Variations & Further Practice
- Allow **arbitrary partitioning into segments of length at most `x`** and minimize the sum of segment maxima. The feasibility check is no longer a trivial scan; this pushes the problem toward DP with range-maximum optimization.
- Replace batch cost with **sum, minimum, or max-minus-min**. The monotonicity may change or disappear, forcing a different search strategy or invalidating binary search entirely.
- Add a second constraint such as **maximum number of batches** or **per-batch penalty**. This turns a single-threshold feasibility problem into a multi-objective optimization problem with richer state.