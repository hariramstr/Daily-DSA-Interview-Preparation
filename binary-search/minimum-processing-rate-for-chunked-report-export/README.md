# Minimum Processing Rate for Chunked Report Export

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Array, Monotonic Predicate

---

## 🗂 Problem Overview
Given an array `reports` where `reports[i]` is the size of the `i`-th report and an integer `h`, find the smallest integer processing rate `r` such that all reports finish within `h` hours. Each report consumes `ceil(reports[i] / r)` hours because work cannot spill into the next report within the same hour. The non-trivial part is that the search space for `r` is large, but feasibility is monotonic: once a rate works, every larger rate also works.

## 🌍 Engineering Impact
This pattern shows up anywhere throughput must be provisioned against hard latency or batch-window constraints: export services, ETL pipelines, compaction jobs, media transcoding, backup systems, and distributed ingestion workers. At scale, brute-forcing candidate rates is unacceptable because capacity ranges can span orders of magnitude while the feasibility check is already linear in workload count. Recognizing the monotonic predicate turns a potentially billion-step tuning problem into logarithmic search over capacity. That enables fast admission checks, autoscaling decisions, and safe minimum-cost provisioning instead of over-allocating compute “just to be safe.”

## 🔍 Problem Statement
You must process `n` reports in the given order. Report `i` contains `reports[i]` megabytes. The exporter runs at a fixed integer rate `r` MB/hour. In any hour, it may process up to `r` MB from only the current report; if that report finishes early, the remaining time is wasted. Therefore each report requires `ceil(reports[i] / r)` hours, and total time is:

`sum(ceil(reports[i] / r))`

Return the minimum integer `r` such that total hours are at most `h`. If no rate can satisfy the deadline, return `-1`.

Constraints:
- `1 <= reports.length <= 100000`
- `1 <= reports[i] <= 1000000000`
- `1 <= h <= 1000000000`

Critical edge case: every non-empty report needs at least one hour, so if `h < reports.length`, the task is impossible.

Examples:
- `reports = [30, 11, 23, 4, 20], h = 6` → `23`
- `reports = [8, 5, 8], h = 2` → `-1`

## 🪜 How to Solve This
1. Start from the cost model: one report of size `x` takes `ceil(x / r)` hours at rate `r`. So total time for a candidate rate is easy to compute in one pass.

2. Ask what happens as `r` increases → required hours never increase. That is the key signal: this is not an optimization-by-simulation problem, it is a **monotonic predicate** problem.

3. Define the predicate:  
   `canFinish(r) = totalHours(r) <= h`

4. Once that predicate is monotonic, the problem becomes: find the **smallest** `r` for which `canFinish(r)` is true. That is the standard “first true” binary search shape.

5. Bound the search space:
   - Minimum possible rate is `1`
   - Maximum useful rate is `max(reports)` because any larger rate still gives each report at least one hour

6. Handle impossibility up front: if `h < reports.length`, even infinite rate cannot help, since each report still costs one full hour.

7. Binary search the rate range, recomputing total hours each time, and shrink toward the first feasible rate.

## 🧩 Algorithm Walkthrough
1. **Reject impossible inputs early.**  
   If `h < reports.length`, return `-1`. This is correct because every report is non-empty and therefore requires at least one hour regardless of rate. Invariant: any remaining instance has at least a theoretically feasible deadline.

2. **Set binary search bounds.**  
   Let `left = 1` and `right = max(reports)`. Rate `1` is the slowest legal choice; `max(reports)` is sufficient whenever the instance is feasible because each report then finishes in exactly one hour. Invariant: the answer lies within `[left, right]`.

3. **Evaluate a candidate rate with a linear scan.**  
   For `mid = left + (right - left) / 2`, compute  
   `hours = Σ ceil(reports[i] / mid)`  
   using integer math: `(reports[i] + mid - 1) / mid`. This avoids floating-point error and preserves exactness.

4. **Use the monotonic predicate to shrink the range.**  
   - If `hours <= h`, `mid` is feasible, so keep searching left: `right = mid`
   - Otherwise, `mid` is too slow, so search right: `left = mid + 1`  
   Invariant: all rates below `left` are known infeasible; some rate in `[left, right]` remains feasible.

5. **Terminate when bounds converge.**  
   When `left == right`, you have the smallest feasible rate. This is the canonical **Binary Search on Answer** pattern over a monotonic predicate, which is the right abstraction because the objective is not to compute time directly but to locate the minimum capacity satisfying a deadline.

## 📊 Worked Example
Example: `reports = [30, 11, 23, 4, 20]`, `h = 6`

| Step | left | right | mid | Hours at `mid` | Feasible? | Next range |
|---|---:|---:|---:|---:|---|---|
| 1 | 1 | 30 | 15 | `2+1+2+1+2 = 8` | No | `[16, 30]` |
| 2 | 16 | 30 | 23 | `2+1+1+1+1 = 6` | Yes | `[16, 23]` |
| 3 | 16 | 23 | 19 | `2+1+2+1+2 = 8` | No | `[20, 23]` |
| 4 | 20 | 23 | 21 | `2+1+2+1+1 = 7` | No | `[22, 23]` |
| 5 | 22 | 23 | 22 | `2+1+2+1+1 = 7` | No | `[23, 23]` |

Search converges to `23`, the smallest rate that finishes within `6` hours.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log M)`, where `n = reports.length` and `M = max(reports)`. Each binary search step scans the array once to evaluate feasibility, and there are `log M` candidate-rate checks. Even when `M` is up to `10^9`, `log2(M)` is about 30, so the search remains practical for very large rate ranges.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only the search bounds, running totals, and loop variables; the input array dominates memory. Space cannot be meaningfully reduced further without changing the input representation.

## 💡 Key Takeaways
- If the question asks for the **minimum integer value** that satisfies a constraint, check whether feasibility becomes permanently true after some threshold.
- When “try a candidate, verify in one pass” is easy and the candidate domain is large, think **binary search on answer** rather than enumeration.
- The impossibility check here is structural: if `h < reports.length`, no rate works because each non-empty report consumes at least one whole hour.
- Use integer ceiling division as `(x + r - 1) / r`; floating-point `ceil(x / r)` is unnecessary and can introduce avoidable bugs.
- In production capacity planning, monotonic-feasibility search is a reliable way to compute the cheapest sufficient throughput instead of overprovisioning by intuition.

## 🚀 Variations & Further Practice
- Allow processing to continue into the next report within the same hour. The monotonic search still applies, but the feasibility function changes from per-item ceiling sums to total-volume division.
- Add per-report setup overhead or cooldown time. The predicate remains monotonic, but the cost model becomes `Σ(setup + processing)` and edge-case reasoning gets sharper.
- Minimize the maximum load per worker when splitting reports across `k` workers. Same binary-search-on-answer pattern, but the feasibility check becomes partitioning rather than rate simulation.