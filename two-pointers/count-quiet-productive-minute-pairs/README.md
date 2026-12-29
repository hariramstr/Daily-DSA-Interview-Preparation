# Count Quiet Productive Minute Pairs

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Array, Sorting

---

## 🗂 Problem Overview
Given a sorted array `minutes` and an integer `limit`, count how many index pairs `(i, j)` with `i < j` satisfy `minutes[j] - minutes[i] <= limit`. The output is a single integer: the number of valid pairs. The challenge is scale: with up to `100000` elements, checking all `O(n²)` pairs is too slow. The sorted order is the key structural property that enables a linear-time two-pointers solution.

## 🌍 Engineering Impact
This pattern shows up anywhere you need to count bounded differences over ordered data without materializing all pairwise comparisons. Examples include rate-limiter telemetry windows, latency bucketing in observability pipelines, fraud detection over sorted event timestamps, and ranking systems comparing nearby scores. At scale, brute force turns a simple counting task into a quadratic hotspot that blows CPU budgets and increases tail latency. Exploiting sorted structure lets you convert pairwise validation into range counting, which is the difference between something that works interactively and something that only works in offline batch jobs.

## 🔍 Problem Statement
You are given a sorted integer array `minutes`, where `minutes[i]` is the number of tasks completed during minute `i`, and an integer `limit`. Count the number of pairs of distinct indices `(i, j)` such that:

- `0 <= i < j < minutes.length`
- `minutes[j] - minutes[i] <= limit`

Return that count.

Constraints:

- `1 <= minutes.length <= 100000`
- `0 <= minutes[i] <= 1000000000`
- `minutes` is sorted in non-decreasing order
- `0 <= limit <= 1000000000`

Examples:

- `minutes = [1, 2, 3, 6]`, `limit = 2` → `3`
- `minutes = [4, 4, 5, 7, 8]`, `limit = 0` → `1`

The decisive constraint is input size: `100000` elements makes `O(n²)` pair enumeration unacceptable, so the solution must reuse work across adjacent indices.

## 🪜 How to Solve This
1. Read the problem → we need to count pairs, not list them, which usually means we should aggregate ranges instead of validating each pair individually.

2. Notice the array is already sorted → that is the strongest signal here. In a sorted array, if `minutes[right] - minutes[left]` is valid, then every index between `left` and `right` is also valid with the same `left`.

3. That monotonic behavior suggests Two Pointers → keep a `right` pointer as far forward as possible while the difference stays within `limit`.

4. For each `left`, once `right` is maximized, the valid partners are all indices in `(left, right)`, so the count added is `right - left - 1`.

5. Move `left` forward → do not reset `right`. Because the array is sorted, the valid window never needs to move backward. That is where the linear runtime comes from.

6. The result is a sliding valid range over a sorted array: expand once, count many pairs at once, and avoid repeated comparisons.

## 🧩 Algorithm Walkthrough
1. **Initialize two pointers and an accumulator.**  
   Set `left = 0`, `right = 0`, and `count = 0`. The abstraction is **Two Pointers** over a sorted array, where `[left, right)` represents the current maximal window of values close enough to `minutes[left]`.

2. **Advance `right` while the pair constraint holds.**  
   For each `left`, move `right` forward as long as `right < n` and `minutes[right] - minutes[left] <= limit`. This is correct because sorted order guarantees that once a value fails the constraint, every later value will also fail for the same `left`.

3. **Count all valid partners for `left` in one step.**  
   After expansion stops, every index from `left + 1` through `right - 1` forms a valid pair with `left`. Add `right - left - 1` to `count`. This avoids enumerating each pair explicitly.

4. **Move `left` forward and preserve the invariant.**  
   Increment `left` and repeat. The invariant is: before counting for a given `left`, `right` is the first index that is out of range, or `n`. Since `left` only increases, `right` never needs to move backward.

5. **Return the total count.**  
   Every valid pair is counted exactly once, anchored at its smaller index. No pair is skipped, and no pair is double-counted.

This pattern is the right fit because the problem asks for bounded-difference counting on sorted data, which is exactly where monotonic windows collapse quadratic search into linear scanning.

## 📊 Worked Example
Example: `minutes = [1, 2, 3, 6]`, `limit = 2`

| Step | left | right after expansion | Valid partners for `left` | Added | Total |
|------|------|------------------------|----------------------------|-------|-------|
| 1 | 0 (`1`) | 3 | indices 1, 2 → values `2, 3` | `3 - 0 - 1 = 2` | 2 |
| 2 | 1 (`2`) | 3 | index 2 → value `3` | `3 - 1 - 1 = 1` | 3 |
| 3 | 2 (`3`) | 3 | none | `3 - 2 - 1 = 0` | 3 |
| 4 | 3 (`6`) | 4 | none | `4 - 3 - 1 = 0` | 3 |

Trace notes:

- For `left = 0`, `right` stops before `6` because `6 - 1 = 5 > 2`.
- For `left = 1`, `right` does not reset; it stays at `3`, preserving linear time.
- Final answer: `3`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)`. Each pointer moves from left to right at most `n` times, so the dominant work is a single linear scan rather than nested iteration. At `10^6` elements this is still operationally reasonable; at `10^9`, even linear scans become infrastructure-scale concerns, but quadratic work is completely infeasible.

### Space Complexity
`O(1)`. The algorithm uses only a few scalar variables: two pointers and the running count. No auxiliary data structure grows with input size. Space cannot be meaningfully reduced further without changing the execution model; the only practical trade-off is using a wider integer type for the count.

## 💡 Key Takeaways
- If the input is sorted and the condition is based on a monotonic difference like `a[j] - a[i] <= k`, Two Pointers should be the first candidate.
- If the task is to count all valid pairs rather than enumerate them, look for a way to count contiguous valid ranges in bulk.
- The count contribution is `right - left - 1`, not `right - left`; including `left` itself is the classic off-by-one error.
- Do not reset `right` for each `left`; doing so degrades the solution back toward quadratic behavior.
- In production systems, sorted structure is a leverage point: once you can turn pairwise checks into moving window boundaries, you replace combinatorial work with streaming work.

## 🚀 Variations & Further Practice
- Count pairs with absolute difference `<= limit` in an unsorted array: the twist is that you must sort first or use a frequency-based strategy, which changes both preprocessing cost and index semantics.
- Count pairs whose difference is strictly less than `limit` and return per-index counts: same window pattern, but boundary conditions and output shape make off-by-one handling more error-prone.
- Count triplets `(i, j, k)` satisfying `minutes[k] - minutes[i] <= limit`: the harder part is composing range counts across three indices without falling back to cubic enumeration.