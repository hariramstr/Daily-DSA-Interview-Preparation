# Minimum Watering Rate for Potted Plant Deliveries

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Array, Search on Answer

---

## 🗂 Problem Overview
Given an array `water` and a deadline `h`, find the smallest positive integer watering rate `x` such that watering every plant in order finishes within `h` hours. Each plant requiring `water[i]` milliliters takes `ceil(water[i] / x)` hours at rate `x`. The challenge is that `water[i]` and `h` are large enough that brute-forcing every possible rate is not viable; the solution depends on recognizing a monotonic answer space.

## 🌍 Engineering Impact
This pattern shows up anywhere you need to choose the minimum viable capacity that satisfies a latency or throughput SLO: batch processor sizing, stream consumer throughput, API rate allocation, warehouse pick-pack capacity planning, and autoscaling floor calculations. The key property is monotonic feasibility: if capacity `x` works, any larger capacity also works. Without exploiting that structure, systems fall back to linear probing or simulation across huge ranges, which is unacceptable when capacities span millions or billions. Binary search over the answer space turns capacity planning from an expensive exploratory loop into a predictable logarithmic decision procedure.

## 🔍 Problem Statement
You are given:

- `water.length` plants, in fixed delivery order
- `water[i]`, the milliliters required for the `i`-th plant
- an integer deadline `h`, the total hours available

A watering machine runs at constant integer rate `x` milliliters per hour. A plant needing `water[i]` takes:

`ceil(water[i] / x)` hours

The total completion time is the sum across all plants. Return the minimum integer `x` such that total time is at most `h`.

Constraints:

- `1 <= water.length <= 100000`
- `1 <= water[i] <= 1000000000`
- `water.length <= h <= 1000000000`
- `x >= 1`

Examples:

- `water = [30, 11, 23, 4, 20], h = 6` → `23`
- `water = [5, 8, 10], h = 7` → `4`

The decisive constraint is the search range: possible rates go up to `max(water[i])`, so direct iteration is too slow.

## 🪜 How to Solve This
1. Read the formula carefully → for a fixed rate `x`, total hours is easy to compute: sum `ceil(water[i] / x)` over all plants.

2. Ask the key question → what happens if `x` increases? Every term stays the same or decreases, so total required hours never goes up.

3. That gives a monotonic predicate:
   - `canFinish(x) = true` if total hours `<= h`
   - once `canFinish(x)` becomes true, it stays true for all larger `x`

4. Monotonic predicate over integers → this is classic **binary search on answer**, not binary search over array indices.

5. Set bounds:
   - smallest possible rate is `1`
   - largest necessary rate is `max(water)`, because at that speed every plant finishes in at most one hour

6. Binary search for the first feasible rate:
   - if `mid` works, keep searching left for a smaller valid rate
   - if `mid` fails, search right

7. Use integer ceiling safely: `ceil(a / b)` becomes `(a + b - 1) / b`.

Once you see “minimum integer capacity that satisfies a deadline” plus monotonic feasibility, the approach is essentially forced.

## 🧩 Algorithm Walkthrough
1. **Define the search space**  
   Use the pattern **Binary Search on Answer**. Candidate watering rates are integers in `[1, max(water)]`. This is correct because rate `1` is the smallest legal value, and any rate above `max(water)` is unnecessary: each plant would still take only one hour at best.

2. **Define the feasibility function**  
   For a candidate rate `x`, compute:
   `totalHours = Σ ceil(water[i] / x)`  
   If `totalHours <= h`, then `x` is feasible. This function is correct because plants are processed independently in sequence, and total time is additive.

3. **Use monotonicity as the invariant**  
   If rate `x` is feasible, then every rate `> x` is also feasible. Faster watering cannot increase any plant’s required hours. The binary search invariant is:
   - left side contains infeasible candidates
   - right side contains feasible candidates or potential first-feasible answers

4. **Binary search for the first feasible rate**  
   While `low < high`, compute `mid`.  
   - If `mid` is feasible, set `high = mid`  
   - Otherwise set `low = mid + 1`  
   This preserves the invariant and converges to the smallest feasible rate.

5. **Return the converged boundary**  
   When the loop ends, `low == high`, and by construction it is the minimum valid rate.

6. **Implementation detail that matters**  
   Use integer arithmetic for ceiling: `(w + x - 1) / x`. Also accumulate hours in a wide integer type to avoid overflow when summing up to `100000` terms.

## 📊 Worked Example
Example: `water = [30, 11, 23, 4, 20]`, `h = 6`

| Step | low | high | mid | Hours at `mid` | Feasible? | Action |
|---|---:|---:|---:|---:|---|---|
| 1 | 1 | 30 | 15 | 2+1+2+1+2 = 8 | No | `low = 16` |
| 2 | 16 | 30 | 23 | 2+1+1+1+1 = 6 | Yes | `high = 23` |
| 3 | 16 | 23 | 19 | 2+1+2+1+2 = 8 | No | `low = 20` |
| 4 | 20 | 23 | 21 | 2+1+2+1+1 = 7 | No | `low = 22` |
| 5 | 22 | 23 | 22 | 2+1+2+1+1 = 7 | No | `low = 23` |

Loop ends with `low = high = 23`. That is the first feasible rate, so the answer is `23`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log M)`, where `n = water.length` and `M = max(water)`. Each binary-search step scans the array once to evaluate feasibility, and there are `log M` such steps. This scales well even when `M` is near `10^9`; logarithmic search keeps the candidate-rate exploration small.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only bounds, a running hour total, and loop variables. Space cannot be meaningfully reduced further; the only trade-off is using a wider integer type for correctness under large sums.

## 💡 Key Takeaways
- If the problem asks for the **minimum integer rate/capacity/speed** that satisfies a deadline, look for a monotonic feasibility check.
- When “if `x` works, any larger `x` also works” is true, the right abstraction is usually **binary search on answer**, not simulation over all candidates.
- Use `(value + rate - 1) / rate` for integer ceiling; floating-point division is unnecessary and introduces avoidable risk.
- Be careful with binary-search boundaries: for the **first feasible** value, update `high = mid`, not `mid - 1`, when `mid` works.
- In production systems, this pattern is a capacity-floor computation: find the cheapest configuration that still meets an SLO, using monotonicity to avoid exhaustive search.

## 🚀 Variations & Further Practice
- **Ship packages within D days**: same search-on-answer pattern, but feasibility groups items into bounded daily batches instead of summing independent ceilings.
- **Minimum speed to arrive on time with fractional travel constraints**: similar monotonic search, but the last segment may be treated differently, which makes the feasibility function less uniform.
- **Split array largest sum**: binary search the maximum allowed partition sum; the twist is greedy partition counting rather than per-item ceiling arithmetic.