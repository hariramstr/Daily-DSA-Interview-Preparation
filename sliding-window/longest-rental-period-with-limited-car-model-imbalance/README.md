# Longest Rental Period With Limited Car Model Imbalance

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Balanced Tree

---

## 🗂 Problem Overview
Given an array `models`, find the longest contiguous subarray whose model-frequency imbalance is at most `limit`, where imbalance means `maxPositiveFrequency - minPositiveFrequency` across model IDs present in that window. The output is the maximum valid window length. The difficulty is not counting frequencies, but maintaining both the current highest and lowest positive frequencies while the window grows and shrinks under a contiguous-subarray constraint.

## 🌍 Engineering Impact
This pattern shows up in streaming analytics, abuse detection, adaptive rate-limiting, and online ranking systems where you need the longest recent interval satisfying a bounded skew condition across categories. Examples include per-tenant request mix monitoring, shard hot-spot detection, and event-stream quality windows. At scale, recomputing full histograms per candidate range is prohibitive; you need incremental state with fast min/max queries over dynamic counts. The combination of per-key counters plus an ordered frequency index is the difference between linear-ish streaming behavior and quadratic collapse under high-cardinality traffic.

## 🔍 Problem Statement
You are given an integer array `models` of length up to `200000`, where `models[i]` is the car model rented during hour `i`, and an integer `limit`. A contiguous period is balanced if, among all model IDs appearing at least once in that period, the difference between the largest frequency and the smallest positive frequency is at most `limit`.

Return the maximum length of any balanced contiguous subarray.

Key details:
- Only frequencies of models currently present in the window matter.
- A window with one distinct model has imbalance `0`.
- `1 <= models.length <= 200000`
- `1 <= models[i] <= 1e9`
- `0 <= limit <= models.length`

Examples:
- `models = [5,7,5,7,5,8,8], limit = 1` → `6`
- `models = [3,3,1,2,1,2,2,1,3], limit = 1` → `8`

The driving constraint is dynamic min/max frequency maintenance under sliding-window updates; naive rescans per move are too slow.

## 🪜 How to Solve This
1. Read the problem → contiguous subarray usually suggests a sliding window if validity can be restored by moving the left edge.
2. Ask what defines validity → not raw values, but frequencies of values inside the current window.
3. So first structure is obvious: `count[model]` to maintain each model’s frequency as the right pointer expands.
4. The hard part appears immediately: validity depends on the **minimum positive** and **maximum** frequency among active models. A plain hash map gives counts, but not fast global min/max over those counts.
5. That suggests a second layer: track how many models currently have frequency `f`. Then the active frequencies form an ordered set over which we need current min and max.
6. Use a balanced ordered map / tree keyed by frequency. On every increment or decrement of a model count, move one model from frequency bucket `old` to `new`.
7. Expand right, update structures, and while `maxFreq - minFreq > limit`, shrink left until valid again.
8. Since each index enters and leaves the window once, the window logic stays linear in moves; the ordered frequency structure adds logarithmic update cost.

## 🧩 Algorithm Walkthrough
1. **Pattern: Sliding Window + Hash Map + Balanced Tree.**  
   Two pointers handle contiguity. A hash map stores `model -> count`. A balanced ordered map stores `frequency -> number of models currently at that frequency`. This is the right abstraction because validity depends on aggregate ordering over dynamic counts, not on element positions.

2. **Expand the right pointer.**  
   For `models[right]`, read its old count `c`. Decrease bucket `c` if `c > 0`, then increase bucket `c + 1`, and set the model count to `c + 1`.  
   **Invariant:** `freqBuckets[f]` always equals the number of active models with frequency `f`.

3. **Compute current imbalance from the tree.**  
   The smallest key in `freqBuckets` is the minimum positive frequency; the largest key is the maximum frequency.  
   **Why correct:** zero-frequency models are never inserted, so the minimum key is exactly the minimum positive frequency required by the problem.

4. **Shrink from the left while invalid.**  
   While `lastKey - firstKey > limit`, remove `models[left]` from the window: move its count from `c` to `c - 1`, deleting the old bucket if it becomes empty, and if `c - 1 == 0`, remove the model from `count`. Increment `left`.  
   **Invariant:** after each shrink step, both maps still describe exactly the current window.

5. **Record the best length.**  
   Once the window is valid, update `best = max(best, right - left + 1)`.  
   **Why sliding window works:** adding an element can only make the current window invalid; removing from the left is the only legal way to restore validity while preserving contiguity.

6. **Termination and correctness.**  
   Every element is added once and removed once. The algorithm enumerates all maximal valid windows ending at each `right`, so the maximum recorded length is the answer.

## 📊 Worked Example
Example: `models = [3,3,1,2,1,2,2,1,3]`, `limit = 1`

| Step | Add/Remove | Window `[l..r]` | Counts | Active freqs | Imbalance | Action |
|---|---|---:|---|---|---:|---|
| 1 | add 3 | `[0..0]` | `{3:1}` | `{1}` | 0 | valid, best=1 |
| 2 | add 3 | `[0..1]` | `{3:2}` | `{2}` | 0 | best=2 |
| 3 | add 1 | `[0..2]` | `{3:2,1:1}` | `{1,2}` | 1 | best=3 |
| 4 | add 2 | `[0..3]` | `{3:2,1:1,2:1}` | `{1,2}` | 1 | best=4 |
| 5 | add 1 | `[0..4]` | `{3:2,1:2,2:1}` | `{1,2}` | 1 | best=5 |
| 6 | add 2 | `[0..5]` | `{3:2,1:2,2:2}` | `{2}` | 0 | best=6 |
| 7 | add 2 | `[0..6]` | `{3:2,1:2,2:3}` | `{2,3}` | 1 | best=7 |
| 8 | add 1 | `[0..7]` | `{3:2,1:3,2:3}` | `{2,3}` | 1 | best=8 |
| 9 | add 3 | `[0..8]` | `{3:3,1:3,2:3}` | `{3}` | 0 | best=9? |

At step 9, the full array is actually valid, so under this trace the answer becomes `9`. That follows directly from the stated rule: all present models have frequency `3`, so imbalance is `0`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log d)`, where `n` is the array length and `d` is the number of distinct frequencies currently present, bounded by the number of distinct models in the window. Each element is added once and removed once; the dominant cost is balanced-tree bucket updates. At `10^6` elements this is practical; at `10^9`, only streaming/distributed variants are realistic.

### Space Complexity
`O(k)`, where `k` is the number of distinct model IDs in the current window, plus frequency buckets over active counts. The hash map owns most of the space. You cannot reduce this asymptotically without losing exactness; approximate sketches would trade correctness for memory.

## 💡 Key Takeaways
• If a contiguous-window constraint combines per-key counts with a global condition over those counts, think sliding window plus a second structure over frequencies.  
• When validity depends on current min and max of dynamic aggregates, a hash map alone is insufficient; you need an ordered index or equivalent.  
• Do not treat zero-frequency models as part of the minimum; once a count drops to zero, remove it from both structures immediately.  
• Bucket maintenance is the failure point: decrement the old frequency bucket before incrementing the new one, and delete empty buckets or min/max queries become wrong.  
• The transferable design insight is to separate entity state (`model -> count`) from aggregate state (`frequency -> population`) so global invariants stay queryable under incremental updates.

## 🚀 Variations & Further Practice
- Require the window to satisfy `maxFrequency / minPositiveFrequency <= ratio`; same mechanics, but validity becomes multiplicative and more sensitive to integer edge cases.
- Support online updates and range queries over arbitrary intervals, not just a moving window; this pushes toward segment trees, Mo’s algorithm, or offline reordering.
- Replace exact min/max frequency with top-`k` imbalance or weighted frequencies per model; the conceptual twist is maintaining richer order statistics under both increments and decrements.