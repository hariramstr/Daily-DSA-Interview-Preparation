# Maximum Profit From One Forward Inventory Transfer

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Dynamic Programming, Prefix Sum

---

## 🗂 Problem Overview
Given an integer array `profits`, choose at most one index `i` and move `profits[i]` to a later index `j > i`, shifting the intervening elements left by one. After that optional forward transfer, select any non-empty contiguous subarray and return the largest possible sum. The challenge is that the move changes adjacency, so the best answer is not just Kadane’s algorithm on the original array. With `n` up to `2 * 10^5`, enumerating all moves is infeasible.

## 🌍 Engineering Impact
This pattern shows up whenever one local reorder can materially improve a downstream contiguous objective. Examples include ad-serving pipelines that defer one low-yield campaign block, warehouse scheduling that pushes one loss-making batch later, compiler optimization passes that hoist one expensive instruction out of a hot trace, and streaming ETL systems that delay one toxic record to preserve a high-value processing window. At scale, brute-force “try every relocation” logic collapses under quadratic behavior. The useful abstraction is not simulation but boundary-aware DP: reason about how one edit changes the best interval, then precompute reusable left/right summaries.

## 🔍 Problem Statement
You are given an integer array `profits` of length `n` where:

- `1 <= n <= 200000`
- `-10^9 <= profits[i] <= 10^9`

You may perform **at most one** operation:

- pick an index `i`
- move `profits[i]` to some later index `j` where `i < j`
- shift elements in `profits[i+1..j]` one position left

After this optional transfer, choose any **non-empty contiguous subarray** of the modified array. Return the maximum possible subarray sum. The result fits in signed 64-bit integer range.

Examples:

- `profits = [5, -100, 6, 7]` → `18`  
  Move `-100` to the end: `[5, 6, 7, -100]`, best subarray sum is `18`.

- `profits = [8, -3, 4, -2, 5]` → `15`  
  Move `-3` to the end: `[8, 4, -2, 5, -3]`, best subarray sum is `15`.

The key constraint is `n = 2e5`: any algorithm that explores all `(i, j)` transfers is too slow.

## 🪜 How to Solve This
1. Start with the obvious baseline → if we do nothing, the answer is the standard maximum subarray sum. That is Kadane.

2. Then ask what one forward move really changes → it does **not** arbitrarily permute the array. It removes one element from its current position and inserts it later. So the only structural gain is that a chosen subarray can “skip over” one element that used to sit inside it.

3. That observation reframes the problem → instead of simulating insertions, compute the best subarray that becomes contiguous after deleting exactly one element from inside some interval. The moved element can always be reinserted after that interval.

4. For a deleted index `i`, the best kept interval is:
   - a best suffix ending at `i-1`
   - plus a best prefix starting at `i+1`
   - optionally taking only one side if the other is harmful

5. That suggests two linear DP passes:
   - best subarray sum ending at each index
   - best subarray sum starting at each index

6. Combine them for every removable position, compare against the no-move baseline, and keep the maximum. Once seen this way, the problem becomes a clean prefix/suffix DP rather than a relocation simulation.

## 🧩 Algorithm Walkthrough
1. **Compute `endHere[i]` with Kadane-style DP.**  
   `endHere[i]` is the maximum sum of a non-empty subarray that ends exactly at `i`.  
   Recurrence: `endHere[i] = max(profits[i], endHere[i-1] + profits[i])`.  
   This maintains the invariant that every left segment candidate for a future splice is already optimal.

2. **Compute `startHere[i]` symmetrically from right to left.**  
   `startHere[i]` is the maximum sum of a non-empty subarray that starts exactly at `i`.  
   Recurrence: `startHere[i] = max(profits[i], profits[i] + startHere[i+1])`.  
   This gives the optimal right segment if we remove something before it.

3. **Initialize the answer with the no-transfer case.**  
   The maximum value in `endHere` is the standard maximum subarray sum.  
   This is required because the optimal solution may use no move at all.

4. **Evaluate each index `i` as the moved element.**  
   If `profits[i]` is removed from the middle of the chosen window, the remaining contiguous window in the modified array is formed by joining:
   - a suffix ending at `i-1`
   - a prefix starting at `i+1`

5. **Combine carefully using optional sides.**  
   Candidate values are:
   - left only: `endHere[i-1]`
   - right only: `startHere[i+1]`
   - both sides joined: `endHere[i-1] + startHere[i+1]`  
   This is correct because after moving `i` to the right of the window, those two pieces become adjacent.

6. **Handle boundaries explicitly.**  
   If `i = 0`, only the right side exists.  
   If `i = n-1`, moving the last element forward is impossible, so only the baseline matters.  
   The invariant is that every candidate corresponds to a legal forward transfer and a non-empty resulting subarray.

This is a **Dynamic Programming + Prefix/Suffix maximum-subarray** pattern. It is the right abstraction because the operation changes one adjacency boundary, and prefix/suffix DP captures exactly the best value on each side of that boundary in `O(n)` time.

## 📊 Worked Example
Take `profits = [8, -3, 4, -2, 5]`.

| i | profits[i] | endHere[i] | startHere[i] |
|---|---:|---:|---:|
| 0 | 8  | 8  | 12 |
| 1 | -3 | 5  | 4  |
| 2 | 4  | 9  | 7  |
| 3 | -2 | 7  | 3  |
| 4 | 5  | 12 | 5  |

1. Baseline without any move = `max(endHere) = 12`.
2. Try moving index `1` (`-3`) forward:
   - left = `endHere[0] = 8`
   - right = `startHere[2] = 7`
   - joined = `8 + 7 = 15`
3. Try moving index `2` (`4`) forward:
   - left = `5`
   - right = `3`
   - joined = `8`
4. Try moving index `3` (`-2`) forward:
   - left = `9`
   - right = `5`
   - joined = `14`

Best result is `15`, achieved by moving `-3` after the final element, yielding `[8, 4, -2, 5, -3]`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)`. We do one left-to-right DP pass, one right-to-left DP pass, and one final scan to evaluate each removable index. There are no nested transfer simulations. At `10^6` elements this is still practical; at `10^9`, even linear scan cost becomes a systems problem rather than an algorithm problem.

### Space Complexity
`O(n)`. The space is owned by the two DP arrays: best subarray ending at each index and starting at each index. It can be reduced only partially; the combine step needs random access to one side while scanning the other, so fully constant-space implementation is not straightforward.

## 💡 Key Takeaways
- If a problem allows one local reorder but still asks for a contiguous optimum, look for a reformulation as “remove one obstacle and splice two precomputed best segments.”
- “At most one edit” plus `n` in the hundreds of thousands is a strong signal for prefix/suffix DP rather than explicit operation simulation.
- The moved element must go strictly to the right, so deleting the last element is not a legal transfer; keep the no-move baseline separate.
- When combining left and right segments around removed index `i`, both sides are optional individually, but the final chosen subarray must remain non-empty.
- In production systems, the scalable move is often to model the effect of a mutation on boundaries and summaries, not to replay all mutated states.

## 🚀 Variations & Further Practice
- Allow moving one element to **any** position, left or right. The harder twist is that the optimal window can now be improved by either deleting an interior blocker or importing a value into the middle.
- Allow **up to k forward transfers**. This becomes a multi-edit DP where state must track how many blockers have been removed while preserving contiguity semantics.
- Maximize a different window score, such as subarray sum with length constraints or weighted positions. The twist is that simple Kadane-style summaries are no longer sufficient; you need richer prefix-state composition.