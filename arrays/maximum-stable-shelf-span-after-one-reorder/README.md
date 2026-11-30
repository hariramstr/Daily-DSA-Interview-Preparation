# Maximum Stable Shelf Span After One Reorder

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Greedy, Run Length Encoding

---

## 🗂 Problem Overview
Given an integer array, find the maximum length of a contiguous block of equal values after performing at most one move: remove one element from any index and insert it anywhere else. The output is only that maximum achievable block length. The problem is non-trivial because the move is positional, not a swap, and brute-forcing all source/target pairs is quadratic or worse, which fails at `n = 200000`.

## 🌍 Engineering Impact
This pattern shows up anywhere a single relocation can improve locality or compress fragmentation: log compaction, warehouse slotting, cache-line packing, event stream normalization, and search/index posting-list cleanup. At scale, the question is rarely “can I try every move?” but “what summary of the sequence preserves the only structure that matters?” Here, that structure is runs of equal values plus global frequency. Without that compression, systems fall back to expensive simulation. With it, you can reason about the best achievable locality in one pass and make decisions fast enough for online or nearline pipelines.

## 🔍 Problem Statement
You are given an array `nums` where each entry is a product category. A stable shelf segment is any contiguous subarray whose values are all equal. You may perform at most one reorder operation: remove one element from index `i` and insert it at index `j`, shifting intervening elements by one. You may also skip the move.

Return the maximum possible length of any stable segment after that optional move.

Constraints:

- `1 <= nums.length <= 200000`
- `1 <= nums[i] <= 1000000000`
- Target complexity: `O(n)` or `O(n log n)`

Examples:

- `nums = [2,2,3,2,2]` → `4`
- `nums = [1,4,1,1,4,1]` → `3`

The key constraint is the array size: trying every remove/insert pair is far too slow, so the solution must summarize structure rather than simulate moves.

## 🪜 How to Solve This
1. Read the operation carefully → moving one element does **not** arbitrarily permute the array. It only lets you remove one blocker or donate one matching value from elsewhere.

2. That suggests the answer depends on **runs of equal values**, not individual positions. Compress the array with run-length encoding: value + run length.

3. For any value `x`, there are only two useful outcomes:
   - extend one existing run of `x` by importing one more `x` from elsewhere;
   - merge two runs of `x` separated by exactly one non-`x` element by moving that blocker away.

4. Why only those? One move can eliminate at most one interruption. If two `x` runs are separated by more than one element, one move cannot make them adjacent.

5. So track global frequency of each value, then scan runs:
   - candidate A: `runLen + 1`, capped by total count of that value;
   - candidate B: if pattern is `x ... y(1) ... x`, then `left + right`, and if more `x` exists elsewhere, `left + right + 1`.

6. Take the maximum over all runs and merge opportunities. That gives linear time with a small, stable state surface.

## 🧩 Algorithm Walkthrough
1. **Count total frequency of each value.**  
   Use a hash map `freq[value]`. This is required because even if a local merge looks possible, you cannot create a block longer than the total number of occurrences of that value in the entire array.  
   **Invariant:** `freq[x]` is the global upper bound for any stable block of `x`.

2. **Build the run-length encoding (RLE).**  
   Convert `nums` into runs like `(value, length)`. For example, `[2,2,3,2,2]` becomes `[(2,2), (3,1), (2,2)]`.  
   **Why this abstraction fits:** the operation only matters at run boundaries; interior elements of a run are interchangeable.

3. **Evaluate single-run extension.**  
   For every run `(x, len)`, one move may import one more `x` from another run. Candidate length is `min(len + 1, freq[x])`.  
   **Invariant:** this covers “grow one block” cases without overcounting unavailable copies.

4. **Evaluate bridge opportunities across a singleton blocker.**  
   If three consecutive runs are `(x, a), (y, 1), (x, b)`, then moving the middle element away makes the two `x` runs adjacent. Candidate is `a + b`, plus one more if `freq[x] > a + b` because another `x` can be imported from elsewhere. So compute `min(a + b + 1, freq[x])`.  
   **Why correct:** one move can remove exactly that one blocking element; no other gap size is fixable in one move.

5. **Track the maximum candidate.**  
   The greedy choice is safe because each candidate is locally optimal under the one-move constraint, and the global answer is simply the best such local construction.

This is a **Greedy + Run Length Encoding** solution: RLE reduces the search space, and greedy local formulas capture every feasible one-move improvement.

## 📊 Worked Example
Take `nums = [2,2,3,2,2]`.

RLE and frequencies:

| Step | Structure |
|---|---|
| Frequencies | `freq[2] = 4`, `freq[3] = 1` |
| Runs | `[(2,2), (3,1), (2,2)]` |

Now evaluate:

1. Run `(2,2)`  
   Single-run extension: `min(2 + 1, 4) = 3`  
   Best so far = `3`

2. Run `(3,1)`  
   Single-run extension: `min(1 + 1, 1) = 1`  
   Best stays `3`

3. Run `(2,2)`  
   Same extension result: `3`

4. Bridge check on runs `[(2,2), (3,1), (2,2)]`  
   Middle run has length `1`, outer values match (`2`)  
   Candidate = `min(2 + 2 + 1, freq[2]) = min(5, 4) = 4`

Final answer: `4`

Interpretation: move the `3` away, making all four `2`s contiguous.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` expected time. One pass builds the frequency map, one pass builds or scans runs, and each run is processed in constant time. At `10^6` elements this is routine in memory and CPU terms; at `10^9`, the algorithmic shape is still right, but the bottleneck becomes storage and I/O rather than compute.

### Space Complexity
`O(n)` in the worst case if every element forms its own run, plus `O(k)` for the frequency map where `k` is the number of distinct values. You can avoid storing the full RLE and stream runs on the fly, but that complicates bridge detection logic.

## 💡 Key Takeaways
- If the operation is “one move” on an array, look for what structural damage a single relocation can actually repair; here it is usually one broken boundary, not arbitrary rearrangement.
- Repeated values plus contiguous-block optimization is a strong signal for run-length encoding and global frequency counting.
- The bridge case only works when two equal runs are separated by exactly one element; gaps of length `> 1` are not fixable with one move.
- When computing `left + right + 1`, always cap by the total frequency of that value, or you will invent copies that do not exist.
- In production systems, the transferable idea is to compress raw sequences into decision-relevant summaries before optimization; locality decisions rarely need full-fidelity simulation.

## 🚀 Variations & Further Practice
- Allow up to `k` reorder operations instead of one. The conceptual jump is from local singleton-gap repair to budgeting multiple edits across runs, which starts to look like interval merging or DP.
- Return the actual move `(fromIndex, toIndex)` in addition to the maximum span. Same core logic, but now you must reconstruct a valid witness and handle multiple equivalent optima.
- Generalize from “all equal” to “at most one distinct value mismatch” inside the segment. That shifts the pattern from pure RLE/greedy into sliding window with constrained defects.