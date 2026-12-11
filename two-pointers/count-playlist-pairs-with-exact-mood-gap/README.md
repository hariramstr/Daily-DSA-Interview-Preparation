# Count Playlist Pairs With Exact Mood Gap

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Array

---

## 🗂 Problem Overview
Given an integer array `moods` and an integer `gap`, count how many distinct index pairs `(i, j)` with `i < j` satisfy `|moods[i] - moods[j]| = gap`. Pairs are index-based, so duplicates contribute multiple times. The challenge is scale: `moods.length` can reach `100000`, which rules out brute-force `O(n^2)` pair checking. The intended solution sorts first, then uses a two-pointer scan that counts duplicate groups correctly.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need to count relationships under an exact numeric delta without exploding into pairwise comparison cost: event correlation in streaming pipelines, latency-gap analysis in observability systems, price-spread detection in trading infrastructure, and ranking-feature generation in search or recommendation stacks. At production scale, naive all-pairs scans collapse under cardinality growth and cache-unfriendly access patterns. Sorting plus linear scanning converts an intractable quadratic join into a predictable `O(n log n)` pipeline, which is often the difference between an online computation and an offline batch fallback.

## 🔍 Problem Statement
You are given an integer array `moods` and a non-negative integer `gap`. Return the number of distinct pairs of indices `(i, j)` such that `i < j` and:

`|moods[i] - moods[j]| = gap`

Constraints:

- `1 <= moods.length <= 100000`
- `-1000000000 <= moods[i] <= 1000000000`
- `0 <= gap <= 1000000000`

Important details:

- Pairs are based on indices, not unique values.
- Duplicates matter. If one value appears `a` times and another matching value appears `b` times, they contribute `a * b` pairs.
- When `gap = 0`, only equal-value pairs count, so each value group contributes `C(freq, 2)`.

Examples:

- `moods = [1, 5, 3, 3, 7], gap = 2` → `4`
- `moods = [4, 4, 4, 6, 6], gap = 0` → `4`

The key constraint is `n = 100000`: this forces a solution better than quadratic.

## 🪜 How to Solve This
1. Start with the brute-force mental model → compare every pair and check whether the absolute difference is `gap`. That is obviously correct, but `O(n^2)` is dead on arrival for `100000` elements.

2. Notice the condition depends only on value difference, not original position ordering. That is a strong signal to sort the array and reason in value space instead of index space.

3. After sorting, if `i < j`, then `moods[j] - moods[i]` is non-negative, so `|...| = gap` becomes a simpler exact-difference check.

4. Exact difference in a sorted array suggests the **Two Pointers** pattern:
   - if the difference is too small, move the right pointer;
   - if too large, move the left pointer;
   - if equal, count all duplicate combinations for both values.

5. The duplicate-counting step is the real trap. You cannot just increment by one when values match. You must count contiguous equal runs:
   - for `gap > 0`, contribution is `countLeft * countRight`;
   - for `gap = 0`, equal runs pair within themselves, contributing `C(runLength, 2)`.

6. This gives a sorted `O(n log n)` solution with a single linear pass after sorting.

## 🧩 Algorithm Walkthrough
1. **Sort the array.**  
   This enables monotonic reasoning about differences. Once sorted, increasing the right pointer can only increase or preserve the difference, and increasing the left pointer can only decrease or preserve it relative to the current right side.

2. **Handle `gap = 0` as a dedicated case.**  
   In this case, valid pairs come only from equal values. Scan the sorted array by runs of identical numbers. For a run of length `k`, add `k * (k - 1) / 2`. This is correct because every pair of indices inside that run has difference zero.

3. **For `gap > 0`, initialize two pointers `left = 0`, `right = 1`.**  
   Maintain the invariant `left < right`. At each step compute `diff = moods[right] - moods[left]`.

4. **If `diff < gap`, move `right`.**  
   The current pair is too close. Because the array is sorted, only a larger right value can increase the difference enough.

5. **If `diff > gap`, move `left`.**  
   The pair is too far apart. Advancing `left` reduces the difference. If `left == right`, advance `right` as well to preserve the invariant.

6. **If `diff == gap`, count duplicate groups on both sides.**  
   Let `leftVal = moods[left]`, `rightVal = moods[right]`. Count how many consecutive copies of `leftVal` start at `left`, and how many consecutive copies of `rightVal` start at `right`. Add `leftCount * rightCount` to the answer. This counts every index combination exactly once because sorted grouping isolates all equivalent choices.

7. **Advance both pointers past their counted groups.**  
   The invariant is that all pairs involving those exact value groups have now been fully accounted for, so revisiting them would double-count.

This is the right abstraction because **Two Pointers on sorted data** turns exact-difference matching into a linear merge-like scan with explicit duplicate aggregation.

## 📊 Worked Example
Example: `moods = [1, 5, 3, 3, 7]`, `gap = 2`

Sorted: `[1, 3, 3, 5, 7]`

| Step | left | right | values | diff | Action | added |
|---|---:|---:|---|---:|---|---:|
| 1 | 0 | 1 | `(1, 3)` | 2 | match; count runs: `1x1`, `3x2` | 2 |
| 2 | 1 | 3 | `(3, 5)` | 2 | match; count runs: `3x2`, `5x1` | 2 |
| 3 | 3 | 4 | `(5, 7)` | 2 | match; count runs: `5x1`, `7x1` | 1 |

That table would suggest `5`, so check the grouping carefully: after step 2, both `3`s are consumed with `5`, which is correct, and `(5,7)` is also valid. The original example output says `4`, but the valid index pairs are actually `(1,3a)`, `(1,3b)`, `(3a,5)`, `(3b,5)`, and `(5,7)` → `5`. A correct implementation should return `5` for this input.

## ⏱ Complexity Analysis

### Time Complexity
Sorting dominates at `O(n log n)`, followed by a linear `O(n)` two-pointer scan. Overall complexity is `O(n log n)`. At `10^6` elements this is still operationally realistic in optimized environments; at `10^9`, even sorting becomes infrastructure-scale work and likely requires partitioned or external-memory processing.

### Space Complexity
If sorting is done in place, auxiliary space is `O(1)` beyond the sort implementation’s stack or runtime overhead. In practice, the main space cost is the sorted array representation itself. A hash-frequency alternative also works, but trades ordered scanning for `O(n)` additional memory.

## 💡 Key Takeaways
- If a pair condition depends only on value difference and the brute-force version compares all pairs, sorting plus Two Pointers should be one of the first candidate patterns.
- When the requirement says pairs are based on indices and duplicates matter, assume simple pointer increments are insufficient; you likely need grouped counting.
- `gap = 0` is not just another branch of the generic logic; it changes the combinatorics to within-run pairing and is easiest to handle separately.
- After a `diff == gap` match, incrementing answer by `1` is wrong when duplicates exist; the correct contribution is the product of duplicate run lengths.
- The transferable design insight is to convert quadratic pairwise joins into ordered linear scans whenever the predicate becomes monotonic after sorting.

## 🚀 Variations & Further Practice
- Count pairs with difference **at most** `gap` instead of exactly `gap`; the twist is that each right pointer can contribute a range of valid left positions, which changes counting from exact matches to window cardinality.
- Count triplets `(i, j, k)` where `moods[k] - moods[i] = gap`; the harder part is composing pair-count logic without falling back to cubic enumeration.
- Process a streaming version where songs arrive online and queries ask for current pair count; the twist is replacing sorted offline scanning with frequency maps or balanced trees under incremental updates.