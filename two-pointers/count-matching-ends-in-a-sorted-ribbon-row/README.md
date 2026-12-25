# Count Matching Ends in a Sorted Ribbon Row

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Array, Sorting**

---

## 🗂 Problem Overview
Given a sorted integer array `ribbons`, count how many index pairs `(i, j)` satisfy `i < j` and `ribbons[i] == ribbons[j]`. The output is a single integer: the total number of equal-value pairs across the array. The non-trivial constraint is scale: with up to `100000` elements, checking all pairs is too expensive. The sorted order is the key structural property, because equal values are already grouped and can be counted in bulk.

## 🌍 Engineering Impact
This pattern shows up anywhere sorted data contains repeated keys and the system needs aggregate pair counts without materializing combinations. Examples include search ranking pipelines counting duplicate scores, compiler symbol-table passes over sorted identifiers, log-processing systems aggregating repeated event codes, and storage engines compacting sorted SSTable segments. Without exploiting sorted runs, implementations degrade into quadratic scans or unnecessary hash-based aggregation, both of which become expensive under high cardinality or tight memory budgets. The two-pointer/run-counting approach preserves linear throughput, constant auxiliary space, and predictable cache-friendly behavior on large arrays.

## 🔍 Problem Statement
You are given a non-decreasing integer array `ribbons` where `1 <= ribbons.length <= 100000` and `0 <= ribbons[i] <= 1000000000`. Count the number of index pairs `(i, j)` such that `i < j` and `ribbons[i] == ribbons[j]`.

Because the array is already sorted, equal values appear in contiguous groups. That constraint drives the algorithmic choice: instead of comparing every pair, count how many times each value occurs in a run, then add the number of pairs contributed by that run.

Examples:

- `ribbons = [1,1,2,2,2,3]` → `4`  
  Valid pairs: `(0,1), (2,3), (2,4), (3,4)`

- `ribbons = [4,4,4,4]` → `6`  
  All pairs are valid, so the answer is `4 choose 2 = 6`

Edge cases worth handling cleanly: arrays of length `1`, arrays with no duplicates, and arrays where every element is identical.

## 🪜 How to Solve This
1. Read the problem → we are not searching for arbitrary relationships between distant elements; we only care about equal values.
2. Notice the array is already sorted → equal values form contiguous runs. That immediately suggests counting groups instead of comparing pairs.
3. Ask what each run contributes → if a value appears `k` times, it contributes `k * (k - 1) / 2` valid index pairs.
4. Now think about how to discover runs efficiently → a linear scan is enough, but a two-pointer framing makes the grouping explicit: one pointer marks the start of a run, the other advances to the end.
5. Count one run at a time → compute its contribution, add it to the total, then jump both pointers to the next unseen value.
6. Why this is the right mental model → the sorted property collapses a potentially quadratic pairing problem into counting frequencies of consecutive blocks.
7. The core shift is: don’t enumerate pairs; count how many pairs must exist once a run length is known.

## 🧩 Algorithm Walkthrough
1. **Use the Two Pointers pattern to identify runs.**  
   Let `left` mark the beginning of the current group of equal values. Advance `right` until `ribbons[right]` differs or the array ends. The invariant is: `ribbons[left:right]` is a maximal contiguous run of the same value.

2. **Measure the run length.**  
   Once `right` stops, the run size is `count = right - left`. This is correct because sorted order guarantees every occurrence of that value is adjacent, so no matching element exists outside the run.

3. **Convert run length into pair count.**  
   A run of size `count` contributes `count * (count - 1) / 2` pairs. This counts all unique index pairs within the run without double-counting. The invariant after this step: the accumulated answer equals the number of valid pairs in all fully processed runs.

4. **Advance to the next run.**  
   Set `left = right` and repeat. No element is revisited as the start of another run, so the scan remains linear.

5. **Why Two Pointers is the right abstraction.**  
   This is not about opposite-end comparison in the classic sum-search sense; it is about maintaining boundaries of a contiguous region in sorted data. Two pointers make the run boundaries explicit, avoid extra storage, and align with the problem’s structural guarantee.

6. **Alternative view.**  
   A single index plus inner scan also works, but the two-pointer framing generalizes better to adjacent-group processing problems and makes correctness easier to reason about.

## 📊 Worked Example
Take `ribbons = [1,1,2,2,2,3]`.

| Step | left | right after scan | value | run length | pairs added | total |
|---|---:|---:|---:|---:|---:|---:|
| 1 | 0 | 2 | 1 | 2 | 1 | 1 |
| 2 | 2 | 5 | 2 | 3 | 3 | 4 |
| 3 | 5 | 6 | 3 | 1 | 0 | 4 |

Trace:
1. Start at index `0`. Value `1` repeats through index `1`, so the run length is `2`. Add `2 * 1 / 2 = 1`.
2. Move to index `2`. Value `2` repeats through index `4`, so the run length is `3`. Add `3 * 2 / 2 = 3`.
3. Move to index `5`. Value `3` appears once, so it contributes `0`.
4. End of array. Final answer: `4`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)`, because each element is visited at most once while expanding runs. The dominant operation is the linear scan across the sorted array. At `10^6` elements this is routine; at `10^9`, the algorithm is still asymptotically optimal, though runtime becomes constrained by memory bandwidth and I/O rather than computation.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only pointer indices, the current run length, and the accumulated answer. There is no extra map or buffer. Space cannot be meaningfully reduced further unless the input is streamed, in which case the same asymptotic bound still holds.

## 💡 Key Takeaways
- If the input is sorted and the condition depends only on equality, look for contiguous runs before considering hash maps or nested loops.
- When the output asks for the number of valid pairs, think in terms of combinatorics on grouped counts, not explicit pair generation.
- Be careful to compute the run length as `right - left`; off-by-one errors here silently corrupt every contribution.
- Use a wide enough integer type for the answer, since `n * (n - 1) / 2` can exceed 32-bit range for large `n`.
- In production systems, exploiting ordering to aggregate whole runs is often the difference between linear streaming behavior and quadratic or memory-heavy designs.

## 🚀 Variations & Further Practice
- Count pairs with a fixed difference `k` in a sorted array: still two pointers, but now you track relative distance between values instead of equal-value runs.
- Count cross-array matching pairs between two sorted arrays: two pointers over both arrays, with duplicate-run multiplication when values match.
- Count triplets or higher-order combinations in sorted data: the conceptual twist is that grouping alone is no longer enough; you combine run counting with additional pointer movement or combinatorial cases.