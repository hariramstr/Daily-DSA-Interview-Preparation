# Maximum Circular Gap After Removing One Billboard

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Prefix/Suffix Minimum, Circular Array

---

## 🗂 Problem Overview
Given a circular road of length `L` and sorted billboard positions, remove exactly one billboard so the smallest clockwise gap between adjacent remaining billboards is as large as possible. Return that best achievable minimum gap. The hard part is scale: with up to `200000` billboards and `L` up to `10^18`, recomputing all circular gaps for every candidate removal is too slow. The key observation is that removing one billboard only changes two neighboring gaps.

## 🌍 Engineering Impact
This pattern shows up anywhere a local edit affects a global worst-case spacing metric on a ring or ordered topology: token placement in distributed rate-limiters, shard boundaries on consistent-hash rings, maintenance windows in cyclic schedules, or replica placement across failure domains. At scale, brute-force recomputation turns a localized mutation into an `O(n^2)` control-path bottleneck. The useful abstraction is to isolate what changes and preserve everything else with prefix/suffix aggregates. That enables fast what-if evaluation, predictable latency under large cardinalities, and simpler reasoning about worst-case spacing after a single topology change.

## 🔍 Problem Statement
You are given:

- an integer `L`, the total circumference of a circular road
- a strictly increasing integer array `positions`, where each value lies in `[0, L)`

For each possible choice of exactly one billboard to remove, consider the remaining billboards in clockwise order and compute all neighboring clockwise gaps, including the wrap-around gap from the last billboard back to the first. For that removal, take the minimum of those gaps. The goal is to maximize this minimum over all removals.

Constraints:

- `3 <= positions.length <= 200000`
- `4 <= L <= 10^18`
- `0 <= positions[i] < L`
- `positions` is strictly increasing and all values are distinct

Examples:

- `L = 20, positions = [2, 6, 11, 15]` → `5`
- `L = 30, positions = [1, 5, 14, 20, 26]` → `6`

The decisive constraint is `n = 200000`: trying every removal and rebuilding all circular gaps is too expensive, so the solution must evaluate each removal in constant time after linear preprocessing.

## 🪜 How to Solve This
1. Start from the circular gaps, not the positions.  
   If `positions = [p0, p1, ..., p(n-1)]`, then gap `i` is the clockwise distance from `p[i]` to `p[(i+1) mod n]`.

2. Notice what removal actually does.  
   Removing billboard `i` deletes the two gaps touching it:
   - from `i-1` to `i`
   - from `i` to `i+1`  
   Those two become one merged gap. Every other gap is unchanged.

3. So for each `i`, the answer after removing `i` is:  
   `min(merged_gap, minimum of all unaffected gaps)`.

4. The merged gap is easy: it is just the sum of the two adjacent gaps.

5. The only remaining problem is getting the minimum unaffected gap quickly.  
   That is a classic prefix/suffix minimum setup: precompute the minimum gap seen from the left and from the right.

6. Then each removal becomes an `O(1)` query: combine
   - left-side minimum excluding the two affected gaps
   - right-side minimum excluding the two affected gaps
   - merged gap

7. Scan all removals, keep the maximum result.  
   Linear preprocessing plus linear scan gives `O(n)` total time.

## 🧩 Algorithm Walkthrough
1. **Build the circular gap array.**  
   Let `gaps[i] = positions[i+1] - positions[i]` for `0 <= i < n-1`, and `gaps[n-1] = L - positions[n-1] + positions[0]`.  
   This converts the problem from point removal on a ring into gap merging on a circular array. Invariant: `sum(gaps) = L`.

2. **Precompute prefix minima.**  
   Define `pref[i]` as the minimum of `gaps[0..i]`.  
   This supports constant-time access to the minimum gap strictly before any interval we want to exclude.

3. **Precompute suffix minima.**  
   Define `suff[i]` as the minimum of `gaps[i..n-1]`.  
   Together with `pref`, this is the standard **Prefix/Suffix Minimum** pattern: answer “minimum outside a small excluded window” without rescanning.

4. **Evaluate each removal `i`.**  
   Removing billboard `i` merges:
   - `leftGap = gaps[(i-1+n) % n]`
   - `rightGap = gaps[i]`  
   into `merged = leftGap + rightGap`.

5. **Find the minimum unaffected gap.**  
   The affected gaps are exactly indices `(i-1+n)%n` and `i`, which are adjacent on the circular gap array. The unaffected minimum is the minimum over all other gaps. Handle wrap-around carefully:
   - if affected indices are `n-1` and `0`, unaffected range is `1..n-2`
   - otherwise unaffected ranges are the prefix before the first affected index and suffix after the second

6. **Compute candidate answer for removal `i`.**  
   `candidate = min(merged, unaffectedMin)`, with the convention that if no unaffected gaps exist, the result is just `merged` (not needed here since `n >= 3`, but the logic stays clean).

7. **Take the maximum candidate over all `i`.**  
   Correctness follows because every removal changes only two gaps, and prefix/suffix minima exactly summarize all unchanged ones.

## 📊 Worked Example
Take `L = 30`, `positions = [1, 5, 14, 20, 26]`.

Gaps:

| i | gap |
|---|-----|
| 0 | 4   |
| 1 | 9   |
| 2 | 6   |
| 3 | 6   |
| 4 | 5   |

`pref = [4, 4, 4, 4, 4]`  
`suff = [4, 5, 5, 5, 5]`

Now evaluate removals:

1. Remove index `0`  
   affected gaps = `4` and `0` → values `5 + 4 = 9`  
   unaffected gaps = `[9, 6, 6]` → min `6`  
   candidate = `min(9, 6) = 6`

2. Remove index `1`  
   merge `4 + 9 = 13`, unaffected min among `[6, 6, 5]` is `5`  
   candidate = `5`

3. Remove index `2`  
   merge `9 + 6 = 15`, unaffected min among `[4, 6, 5]` is `4`  
   candidate = `4`

4. Remove index `3`  
   merge `6 + 6 = 12`, unaffected min among `[4, 9, 5]` is `4`  
   candidate = `4`

5. Remove index `4`  
   merge `6 + 5 = 11`, unaffected min among `[4, 9, 6]` is `4`  
   candidate = `4`

Best result: `6`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Building the circular gap array is linear, prefix minima are linear, suffix minima are linear, and evaluating all `n` removals is another linear pass with `O(1)` work each. At million-element scale this is routine; at billion-element scale, memory bandwidth dominates and a single-machine in-memory solution stops being practical.

### Space Complexity
`O(n)`. The space is owned by the `gaps`, `pref`, and `suff` arrays. It can be reduced to `O(n)` with fewer arrays or to near-constant auxiliary space only with more complex case handling, usually not worth the readability and bug-risk trade-off.

## 💡 Key Takeaways
- If removing one item only changes a constant-size neighborhood while the rest of the structure stays intact, look for a way to precompute global aggregates over the unchanged region.
- “Maximize the minimum after one local edit” is a strong signal for prefix/suffix extrema or range-query preprocessing rather than simulation.
- The circular case has one special removal where the affected gaps are `gaps[n-1]` and `gaps[0]`; treat that wrap-around explicitly or the unaffected range will be wrong.
- Use `64-bit` arithmetic throughout: `L` can be `10^18`, and merged gaps can exceed 32-bit integer limits even though positions are valid.
- The production-grade insight is to model mutations in terms of invariant-preserving deltas: once you isolate the changed neighborhood, the rest can be summarized and reused cheaply.

## 🚀 Variations & Further Practice
- Remove exactly `k` billboards instead of one. The twist is that deletions interact, so two independent local merges become a segmentation or DP problem on a circle.
- Support online updates: insert/remove billboards and query the best achievable minimum after one removal. The harder part is maintaining gap minima and merged candidates under dynamic ordered-set mutations.
- Maximize the minimum gap on a line instead of a circle with one optional relocation rather than removal. The conceptual twist is that the operation no longer just merges two adjacent gaps; it can split one interval into two.