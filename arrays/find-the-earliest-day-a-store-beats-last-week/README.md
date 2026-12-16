# Find the Earliest Day a Store Beats Last Week

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** arrays, linear-scan, simulation

---

## 🗂 Problem Overview
Given two equal-length integer arrays, `lastWeek` and `thisWeek`, return the smallest index `i` where `thisWeek[i] > lastWeek[i]`. If no such index exists, return `-1`. The key requirement is not merely detecting whether an improvement exists, but finding the earliest one. Since arrays can be as large as `100000`, the intended solution is a single left-to-right scan rather than any multi-pass or nested comparison strategy.

## 🌍 Engineering Impact
This pattern shows up anywhere systems compare aligned time-series or versioned snapshots and need the first divergence that satisfies a predicate. Examples include streaming observability pipelines detecting the first interval where latency exceeds baseline, ad-tech dashboards finding the first campaign day outperforming prior periods, and distributed rate-limiters comparing current counters against historical windows. At scale, the architectural question is whether you can answer the query in one sequential pass over already-aligned data. Without that, teams introduce unnecessary indexing, buffering, or batch joins. With it, you get predictable latency, cache-friendly execution, and straightforward reasoning about correctness.

## 🔍 Problem Statement
You are given two integer arrays of equal length:

- `lastWeek[i]`: sales on day `i` in the previous week
- `thisWeek[i]`: sales on the corresponding day `i` in the current week

Return the smallest index `i` such that `thisWeek[i] > lastWeek[i]`. If no index satisfies that condition, return `-1`.

Constraints:

- `1 <= lastWeek.length == thisWeek.length <= 100000`
- `0 <= lastWeek[i], thisWeek[i] <= 1000000`

The important edge cases are straightforward but easy to mishandle: equal values do **not** qualify, later matches do not matter once an earlier one is found, and if this week never strictly exceeds last week, the answer is `-1`. The array size bound rules out wasteful approaches and points directly to a linear scan.

Examples:

- `lastWeek = [120, 150, 130, 160]`, `thisWeek = [110, 155, 140, 150]` → `1`
- `lastWeek = [90, 80, 70]`, `thisWeek = [90, 80, 70]` → `-1`

## 🪜 How to Solve This
1. Read the requirement carefully → we are not aggregating, sorting, or searching globally. We only compare aligned positions.
2. Notice the word **earliest** → that means the first valid index from left to right is the answer. Once found, we can stop immediately.
3. Each day is independent of every other day → no prefix sums, heaps, or auxiliary structures help here.
4. The arrays are already aligned by day → compare `thisWeek[i]` directly against `lastWeek[i]`.
5. Start at index `0` and scan forward:
   - If `thisWeek[i] > lastWeek[i]`, return `i`.
   - Otherwise continue.
6. If the scan finishes without a match, return `-1`.

Why this approach is obvious in hindsight: the output is defined by the first index satisfying a local predicate on two arrays. That is the classic signal for a linear scan with early exit. Anything more complex either repeats work or obscures a problem whose structure is already optimal for sequential evaluation.

## 🧩 Algorithm Walkthrough
1. **Identify the pattern: linear scan with early termination.**  
   This is the right abstraction because the condition is local to each index, and the result depends on the first index satisfying that condition. There is no cross-index dependency.

2. **Initialize iteration at the start of both arrays.**  
   Since “earliest” means smallest index, correctness requires checking indices in ascending order. The invariant is: before examining index `i`, no earlier index `0..i-1` satisfied `thisWeek[j] > lastWeek[j]`.

3. **Compare corresponding elements at each index.**  
   For each `i`, evaluate whether `thisWeek[i] > lastWeek[i]`. This is the exact predicate from the problem statement; using `>=` would be incorrect because equal sales do not count.

4. **Return immediately on the first match.**  
   If the predicate is true, returning `i` is correct because the invariant guarantees no smaller index qualifies. Early exit also minimizes work on positive cases.

5. **Continue scanning when the predicate fails.**  
   If `thisWeek[i] <= lastWeek[i]`, the current index cannot be the answer. Advancing preserves the invariant.

6. **Return `-1` after the loop if no match was found.**  
   At loop completion, every index has been checked and none satisfied the predicate, so `-1` is the only correct result.

This is effectively the simplest form of simulation over aligned arrays: process each day in order, maintain only the fact that no earlier success has occurred, and stop as soon as that fact changes.

## 📊 Worked Example
Use:

- `lastWeek = [120, 150, 130, 160]`
- `thisWeek = [110, 155, 140, 150]`

| i | lastWeek[i] | thisWeek[i] | `thisWeek[i] > lastWeek[i]` | Action |
|---|-------------|-------------|-----------------------------|--------|
| 0 | 120         | 110         | false                       | continue |
| 1 | 150         | 155         | true                        | return 1 |

Trace:

1. Start at `i = 0`. Compare `110` and `120`. Current week is lower, so index `0` cannot be the answer.
2. Move to `i = 1`. Compare `155` and `150`. Current week is strictly greater.
3. Because we scan left to right, this is the first qualifying index, so the algorithm stops and returns `1`.

Indices `2` and `3` are irrelevant once index `1` succeeds; any later match would not be earlier.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in **O(n)** time, where `n` is the array length, because it performs at most one comparison per index and may terminate earlier on the first match. At `10^6` elements this is still a routine sequential pass; at `10^9`, it becomes bandwidth-bound, so avoiding extra passes matters.

### Space Complexity
The algorithm uses **O(1)** extra space. No auxiliary data structures are required; storage is limited to the loop index and a few temporary values. Space cannot be meaningfully reduced further, and adding structures would only increase memory cost without improving asymptotic runtime.

## 💡 Key Takeaways
- If the result is the **first index** satisfying a simple predicate over aligned arrays, think linear scan with early exit before considering anything more elaborate.
- When each position can be evaluated independently and array order matters, nested loops or preprocessing are usually a smell.
- The comparison is **strictly greater than**; using `>=` silently changes the problem and breaks equal-value cases.
- Return immediately on the first match; scanning further risks unnecessary work and can hide off-by-one mistakes around “earliest” semantics.
- In production code, many “compare current vs baseline” checks are best modeled as single-pass evaluation over aligned streams, which keeps latency predictable and implementation surface area small.

## 🚀 Variations & Further Practice
- Return **all** days where this week beats last week instead of the first one; same scan pattern, but now you accumulate results rather than early-exit.
- Find the first day where this week beats last week by at least `k`; the twist is changing the predicate from `>` to `>= difference threshold`.
- Compare rolling windows instead of aligned days; the harder part is maintaining window aggregates efficiently rather than doing direct element-wise comparison.