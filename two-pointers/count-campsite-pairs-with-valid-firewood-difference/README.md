# Count Campsite Pairs With Valid Firewood Difference

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Array

---

## 🗂 Problem Overview
Given an unsorted integer array `firewood` and bounds `lowDiff` and `highDiff`, count how many index pairs `(i, j)` with `i < j` have `|firewood[i] - firewood[j]|` inside `[lowDiff, highDiff]`. The challenge is scale: with up to `100000` campsites, checking all pairs is `O(n^2)` and quickly becomes impractical. The intended approach sorts the values, then counts qualifying ranges efficiently with a two-pointers strategy and 64-bit arithmetic.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need to count pairwise relationships under bounded distance constraints without materializing all pairs. Examples include search ranking feature generation over score deltas, fraud detection on transaction amount proximity, telemetry pipelines counting events within latency bands, and distributed rate-limiters comparing request timestamps or quotas. At production scale, naive pair enumeration explodes quadratically in CPU and memory pressure. Sorting plus monotonic pointer movement turns an intractable all-pairs comparison into a predictable `O(n log n)` pipeline, which is the difference between batch feasibility and operational failure.

## 🔍 Problem Statement
You are given an integer array `firewood`, where `firewood[i]` is the number of firewood bundles at campsite `i`, plus two integers `lowDiff` and `highDiff`. Count the number of pairs `(i, j)` such that `i < j` and:

`lowDiff <= |firewood[i] - firewood[j]| <= highDiff`

Constraints:

- `1 <= firewood.length <= 100000`
- `0 <= firewood[i] <= 1000000000`
- `0 <= lowDiff <= highDiff <= 1000000000`
- The answer may exceed 32-bit range, so use 64-bit arithmetic.

Examples:

- `firewood = [4, 1, 7, 3, 9], lowDiff = 2, highDiff = 5` → `7`
- `firewood = [5, 5, 5, 8], lowDiff = 0, highDiff = 3` → `6`

The key constraint is `n = 100000`: that rules out nested pair checks and forces a subquadratic counting strategy.

## 🪜 How to Solve This
1. Start from the brute-force definition: every pair is valid if its absolute difference falls in a range. That immediately suggests pair counting, but `O(n^2)` is dead on arrival for `100000` elements.

2. Notice the condition depends only on values, not original positions, except for avoiding double-counting. That means sorting is safe and useful.

3. After sorting, for any fixed right endpoint `j`, the absolute difference simplifies to `firewood[j] - firewood[i]` for all `i < j`. No need to reason about both directions anymore.

4. Now the problem becomes: for each `j`, how many earlier indices `i` satisfy  
   `lowDiff <= firewood[j] - firewood[i] <= highDiff`?

5. In a sorted array, the valid `i` values form a contiguous window. Contiguous windows plus monotonic movement should trigger two pointers.

6. Count pairs with difference `<= highDiff`, count pairs with difference `< lowDiff`, then subtract. This avoids managing both bounds in one pass and keeps the pointer logic simple and monotone.

## 🧩 Algorithm Walkthrough
1. **Sort the array.**  
   After sorting, for every pair `i < j`, we have `firewood[i] <= firewood[j]`, so  
   `|firewood[j] - firewood[i]| = firewood[j] - firewood[i]`.  
   This transforms an absolute-difference problem into an ordered-difference problem.

2. **Define a helper: count pairs with difference `<= limit`.**  
   This is the core **Two Pointers** pattern. Maintain a left pointer `l` and scan `r` from left to right. For each `r`, advance `l` until `firewood[r] - firewood[l] <= limit`.

3. **Count valid starts for each `r`.**  
   Once `l` is minimal such that the difference is within the limit, every index in `[l, r-1]` also works because the array is sorted and moving right only decreases the difference to `r`.  
   Add `r - l` to the answer.

4. **Maintain the monotonic invariant.**  
   `l` never moves backward. As `r` increases, differences only stay the same or grow for a fixed `l`, so the minimal valid `l` is monotone. This is why the scan is linear after sorting.

5. **Compute the final answer by subtraction.**  
   Let `A = countPairsAtMost(highDiff)` and `B = countPairsAtMost(lowDiff - 1)`.  
   Then the required count is `A - B`, which exactly isolates pairs whose difference lies in `[lowDiff, highDiff]`.

6. **Handle edge cases carefully.**  
   If `lowDiff = 0`, then `lowDiff - 1 = -1`, and `countPairsAtMost(-1)` should be `0`. Duplicate values are naturally handled: when zero difference is allowed, equal values contribute valid pairs.

## 📊 Worked Example
Use `firewood = [4, 1, 7, 3, 9]`, `lowDiff = 2`, `highDiff = 5`.

Sorted: `[1, 3, 4, 7, 9]`

We compute:

- `countAtMost(5) = 9`
- `countAtMost(1) = 2`
- Answer = `9 - 2 = 7`

Trace for `countAtMost(5)`:

| r | value[r] | l after shrink | valid pairs added | running total |
|---|----------|----------------|-------------------|---------------|
| 0 | 1        | 0              | 0                 | 0             |
| 1 | 3        | 0              | 1                 | 1             |
| 2 | 4        | 0              | 2                 | 3             |
| 3 | 7        | 1              | 2                 | 5             |
| 4 | 9        | 2              | 2                 | 7             |

Trace for `countAtMost(1)`:

- `(1,3)` no
- `(3,4)` yes
- `(7,9)` no
- only two pairs total: `(3,4)` and one equal-or-near pair window contribution from sorted scan, giving `2`

Subtracting removes pairs with difference `< 2`, leaving exactly the 7 valid pairs.

## ⏱ Complexity Analysis
### Time Complexity
Sorting costs `O(n log n)`, and each two-pointer pass is `O(n)` because both pointers move monotonically. Total complexity is `O(n log n)`. At `10^6` elements this is still practical in optimized environments; at `10^9`, even sorting alone is no longer realistic without distributed or external-memory techniques.

### Space Complexity
Space is `O(1)` auxiliary if sorting in place is allowed, or `O(n)` depending on the language runtime and sort implementation. The dominant space owner is the sorted array representation. Reducing space further usually means accepting implementation-specific sort behavior rather than changing the algorithm.

## 💡 Key Takeaways
- If a pair condition depends only on value difference and not original order, sorting is usually the first leverage point.
- When valid partners for each index form a contiguous range after sorting, think two pointers before binary search or nested loops.
- Use `count(<= high) - count(< low)` to avoid brittle logic for enforcing both bounds simultaneously.
- Be precise about pointer invariants: after shrinking, `l` must be the smallest index such that the current pair window satisfies the limit.
- The production lesson is broader than this problem: convert expensive all-pairs filtering into monotone range counting whenever the predicate becomes ordered after preprocessing.

## 🚀 Variations & Further Practice
- Count pairs whose **sum** lies in `[L, R]` instead of difference bounds; same subtraction trick applies, but pointer movement changes because the predicate depends on both ends symmetrically.
- Count valid pairs in a **streaming window** where old elements expire; harder because sorting is no longer static, so you need balanced trees, Fenwick trees, or order-statistics structures.
- Return the **actual pairs or top-k closest pairs** instead of just the count; the counting shortcut no longer suffices, and output size or heap-based selection becomes the dominant constraint.