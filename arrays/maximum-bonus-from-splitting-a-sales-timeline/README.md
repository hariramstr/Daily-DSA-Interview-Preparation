# Maximum Bonus from Splitting a Sales Timeline

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Dynamic Programming, Prefix Sum

---

## 🗂 Problem Overview
Given an integer array `sales`, split it into exactly three non-empty contiguous phases using indices `i < j`. The score for a split is not based on whole-phase sums: it is `minSubarraySum(left) + maxSubarraySum(middle) + minSubarraySum(right)`, where each contribution may come from any non-empty contiguous subarray inside its phase. Return the maximum score over all valid splits. With `n` up to `200000`, any approach that enumerates split pairs or internal subarrays is immediately too slow.

## 🌍 Engineering Impact
This pattern shows up anywhere a large timeline or ordered event stream is partitioned into operational windows while optimizing different objectives per window. Examples include ad-tech budget pacing, anomaly segmentation in observability pipelines, P&L windowing in trading systems, and search/ranking feature extraction over session segments. At scale, the failure mode is usually accidental quadratic work: recomputing best/worst subranges for every candidate boundary. Precomputing directional DP summaries turns an infeasible exhaustive search into a linear scan, which is exactly the kind of transformation that keeps streaming analytics, online scoring, and backtesting systems within latency and memory budgets.

## 🔍 Problem Statement
You are given an integer array `sales` of length `n` where `3 <= n <= 200000` and `-10^9 <= sales[i] <= 10^9`. Split the array into exactly three non-empty contiguous phases:

- early: `sales[0..i]`
- middle: `sales[i+1..j]`
- late: `sales[j+1..n-1]`

for some `0 <= i < j < n - 1`.

For each phase, you do **not** take the phase sum directly. Instead:

- `minSum(phase)` = minimum sum of any non-empty contiguous subarray fully inside that phase
- `maxSum(phase)` = maximum sum of any non-empty contiguous subarray fully inside that phase

Return the maximum possible value of:

`minSum(early) + maxSum(middle) + minSum(late)`

Examples:

- `sales = [3, -4, 2, 5, -1, -6, 4]` → `6`
- `sales = [-2, -1, 8, -3, 4, -5, 6]` → `12`

The key constraint is `n = 200000`: brute force over split pairs and internal subarrays is not viable.

## 🪜 How to Solve This
1. Read the scoring function carefully → the split defines three ranges, but each range contributes its own best internal subarray, not its total sum.

2. That means each candidate split needs three precomputed facts:
   - best minimum subarray sum anywhere in a prefix
   - best maximum subarray sum anywhere in a middle interval
   - best minimum subarray sum anywhere in a suffix

3. Prefix and suffix queries over “best subarray fully contained in this side” are classic Kadane-style DP variants:
   - maximum subarray sum
   - minimum subarray sum
   - computed left-to-right or right-to-left

4. The hard part is the middle segment, because it changes with both boundaries. The trick is to rewrite:
   - for fixed right boundary `j`, we need the best `maxSubarraySum(i+1..j)` combined with a prefix minimum before it
   - that can be maintained incrementally while sweeping `j`

5. So the solution becomes:
   - precompute left-side minimum-subarray answers for every prefix
   - precompute right-side minimum-subarray answers for every suffix
   - scan the middle/right boundary once, maintaining the best value of `leftMinPrefix[i] - prefixMinUpTo[i]`, which lets Kadane-on-prefix-sums answer the middle efficiently

6. Result: linear time, linear space, no nested split enumeration.

## 🧩 Algorithm Walkthrough
1. **Build prefix sums**  
   Let `P[0] = 0`, `P[k+1] = P[k] + sales[k]`. Any subarray sum `sales[l..r]` becomes `P[r+1] - P[l]`. This is the right abstraction because maximum/minimum subarray queries reduce to differences between prefix extrema.

2. **Precompute `leftMin[r]` using Kadane-for-minimum**  
   Scan left to right. Maintain:
   - `endMin`: minimum subarray sum ending at current index
   - `leftMin[r]`: minimum subarray sum anywhere in `sales[0..r]`  
   Invariant: after processing `r`, `leftMin[r]` is the exact `minSum` for the early phase if it ends at `r`.

3. **Precompute `rightMin[l]` symmetrically**  
   Scan right to left. Maintain the minimum subarray sum starting at current index, and `rightMin[l]` = minimum subarray sum anywhere in suffix `sales[l..n-1]`.  
   Invariant: `rightMin[l]` is the exact `minSum` for the late phase if it starts at `l`.

4. **Transform middle optimization into a sweep over right boundary**  
   For middle ending at `j`, we need:
   `max over l in [1..j] of (leftMin[l-1] + maxSubarraySum(l..j))`
   Using prefix sums:
   `maxSubarraySum(l..j) = P[j+1] - minPrefixOnRange[l..j]`
   Rearranged during a sweep, this becomes:
   `P[j+1] + max over l in [1..j] (leftMin[l-1] - minPrefixBeforeOrAt(j) constrained by l)`
   Maintain the best candidate incrementally as `j` advances.

5. **Concrete sweep state**  
   Track `minPref` = minimum prefix sum seen among valid middle starts, and `bestBase` = maximum of `leftMin[l-1] - min(P[0..l-1])` as starts become eligible. Then:
   `bestMiddleWithLeftAtJ = P[j+1] + bestBase`
   This is dynamic programming over boundaries, powered by prefix sums.

6. **Combine with the late phase**  
   For each valid `j` (`1 <= j <= n-2`), total score is:
   `bestMiddleWithLeftAtJ + rightMin[j+1]`
   Take the maximum over all `j`.  
   Correctness follows because every valid split is represented exactly once when its middle ends at `j`, and each side contribution is precomputed over the proper containment domain.

## 📊 Worked Example
Use `sales = [-2, -1, 8, -3, 4, -5, 6]`.

| idx | val | `leftMin[idx]` | `rightMin[idx]` |
|---|---:|---:|---:|
| 0 | -2 | -2 | -5 |
| 1 | -1 | -3 | -5 |
| 2 | 8  | -3 | -5 |
| 3 | -3 | -3 | -5 |
| 4 | 4  | -3 | -5 |
| 5 | -5 | -5 | -5 |
| 6 | 6  | -5 | 6  |

Now sweep middle end `j`:

1. `j = 1`: middle must start at `1`; best left+middle uses early prefix ending at `0`.  
2. `j = 2`: middle candidates expand to `[1..2]` and `[2..2]`; update the best base term from prefix sums.  
3. `j = 3`, `4`, `5`: each step computes best achievable `leftMin + maxSubarraySum(middle ending at j)`, then adds `rightMin[j+1]`.

The maximum combined value across valid `j` is `12`. The important part is that no middle interval is enumerated explicitly; the sweep state compresses all prior starts into one running optimum.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. There are three linear passes: one for prefix-side minimum subarray DP, one for suffix-side minimum subarray DP, and one sweep to evaluate all valid middle/right boundaries. This scales comfortably to `10^6` elements; at `10^9`, even linear time is too large, so the asymptotic win is necessary but not sufficient.

### Space Complexity
`O(n)`. The main cost is storing `leftMin`, `rightMin`, and typically prefix sums. Prefix sums can be streamed or partially fused into the sweep, but keeping the arrays makes the implementation clearer and less error-prone.

## 💡 Key Takeaways
- If a split problem asks for “best subarray fully contained in each side,” think directional DP summaries over prefixes/suffixes rather than recomputing per boundary.
- If the score includes a max/min subarray inside a moving interval, prefix sums plus Kadane-style state are usually the right reduction.
- The most common bug is allowing an empty phase: valid splits require `early`, `middle`, and `late` all to be non-empty.
- Another common bug is mixing “minimum subarray ending here” with “minimum subarray anywhere so far”; both are needed, and they are not interchangeable.
- The production-grade lesson is to precompute reusable boundary summaries once, then compose them in a final scan instead of embedding expensive local optimization inside global partition search.

## 🚀 Variations & Further Practice
- Replace the middle `maxSum` with another `minSum` or require all three contributions to be maxima; the conceptual twist is choosing the correct Kadane variant and preserving boundary validity.
- Generalize from exactly three phases to `k` contiguous phases with alternating max/min objectives; this becomes segmented DP with stronger state design and often `O(k n)`.
- Allow online updates to `sales` and repeated queries; the harder twist is moving from static DP arrays to segment trees storing max/min subarray aggregates and merge logic.