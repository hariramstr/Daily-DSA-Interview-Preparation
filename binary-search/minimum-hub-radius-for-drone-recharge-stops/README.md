# Minimum Hub Radius for Drone Recharge Stops

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Optimization

---

## 🗂 Problem Overview
Given sorted checkpoint positions on a line and a budget of at most `k` hubs, find the smallest service radius `R` such that every checkpoint lies within distance `R` of some hub. Hubs may be placed at any real-valued coordinate, so the decision is purely geometric. The challenge is that `n` is large enough to rule out combinatorial placement search; you need an optimization strategy that exploits monotonic feasibility.

## 🌍 Engineering Impact
This pattern shows up whenever you need the minimum uniform capacity or tolerance that makes a deployment feasible: edge cache placement along network backbones, EV charging or cell-tower spacing, CDN POP coverage, warehouse service radii, and shard rebalancing with bounded latency. At scale, brute-force placement or dynamic programming over continuous positions collapses under input size and operational latency budgets. Binary search over a monotone feasibility predicate gives a stable decision framework: separate “can we satisfy the SLA at threshold `R`?” from “what is the smallest acceptable threshold?” That decomposition is common in production optimization systems because it is explainable, testable, and easy to instrument.

## 🔍 Problem Statement
You are given a strictly increasing integer array `checkpoints` of length `n`, where each value is a position on the x-axis, and an integer `k` representing the maximum number of recharge hubs you may build. A hub can be placed at any real number. A checkpoint is covered if it is within distance `R` of at least one hub.

Compute the minimum feasible radius `R` that covers all checkpoints using at most `k` hubs.

Constraints:
- `1 <= n <= 2 * 10^5`
- `1 <= k <= n`
- `0 <= checkpoints[i] <= 10^9`
- `checkpoints` is strictly increasing

Examples:
- `checkpoints = [1, 2, 8, 12, 17], k = 2` → `4`
- `checkpoints = [0, 4, 7, 11, 20], k = 3` → `2`

The decisive constraint is large `n` plus continuous hub placement: you need an `O(n log range)` style solution, not explicit placement search.

## 🪜 How to Solve This
1. Read the problem → notice the output is not a placement plan, but the **minimum feasible radius**. That is a strong signal for binary search on the answer.

2. Ask: if I fix some radius `R`, can I check feasibility efficiently?  
   Yes. One hub covers an interval of length `2R`, so once the leftmost uncovered checkpoint is known, the best move is obvious: place a hub as far right as possible while still covering that checkpoint.

3. Why is that greedy move safe?  
   Because any hub covering the leftmost uncovered point cannot extend farther right than this choice. So this placement dominates all others for future coverage.

4. That gives a linear predicate: scan left to right, repeatedly cover the maximal interval `[x, x + 2R]`, and count hubs used.

5. Feasibility is monotone: if radius `R` works, any larger radius also works.  
   Monotone predicate + efficient checker → binary search.

6. Search over `R` in `[0, checkpoints[n-1] - checkpoints[0]]`, using integer or floating-point binary search depending on output requirements.

## 🧩 Algorithm Walkthrough
1. **Recognize the pattern: Binary Search on Answer + Greedy Feasibility Check.**  
   The search space is the radius `R`, not an index. The key abstraction is a monotone predicate: `feasible(R)` returns whether all checkpoints can be covered with at most `k` hubs.

2. **Define the feasibility checker.**  
   Start at the first uncovered checkpoint `checkpoints[i] = x`. To cover `x`, a hub center can be anywhere in `[x - R, x + R]`. The rightmost such center is `x + R`, which yields the farthest right coverage endpoint `x + 2R`.

3. **Greedily consume as many checkpoints as possible.**  
   After placing that conceptual hub, advance `i` while `checkpoints[i] <= x + 2R`. This maintains the invariant that every checkpoint before `i` is covered using the minimum possible number of hubs under this greedy policy.

4. **Count hubs and stop early if needed.**  
   Each iteration commits one hub. If the count exceeds `k`, `feasible(R)` is false immediately. This keeps the checker linear and branch-efficient.

5. **Why the greedy step is correct.**  
   For the leftmost uncovered checkpoint, no valid hub placement can cover points farther right than the rightmost legal center. Therefore, any optimal solution can be transformed to use this greedy placement without increasing hub count.

6. **Binary search the minimum feasible `R`.**  
   Since larger radii never make coverage harder, the predicate is monotone. Binary search converges to the smallest `R` satisfying `feasible(R)`.

7. **Implementation note.**  
   For integer answers, standard low/high binary search is enough. For real-valued answers, iterate fixed precision (for example 60 iterations) to guarantee error below `1e-6`.

## 📊 Worked Example
Take `checkpoints = [1, 2, 8, 12, 17]`, `k = 2`, and test `R = 4`.

| Hub # | Leftmost uncovered `x` | Max covered interval | Newly covered checkpoints | Hubs used |
|---|---:|---|---|---:|
| 1 | 1 | `[1, 9]` | `1, 2, 8` | 1 |
| 2 | 12 | `[12, 20]` | `12, 17` | 2 |

All checkpoints are covered with exactly 2 hubs, so `R = 4` is feasible.

Now test `R = 3`:

1. Start at `1` → one hub covers up to `7`, so only `1, 2`.
2. Next uncovered is `8` → one hub covers up to `14`, so `8, 12`.
3. Next uncovered is `17` → needs a third hub.

That exceeds `k = 2`, so `R = 3` is infeasible. Therefore the minimum integer radius is `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log D)` where `D = checkpoints[n-1] - checkpoints[0]` for integer search, or `O(n log(precision))` for floating-point search. Each feasibility check is a single linear scan. This scales well: millions of points are practical; billions are not, unless the input is already distributed and scanned in parallel.

### Space Complexity
`O(1)` auxiliary space beyond the input array. The checker uses only indices, counters, and search bounds. You could not meaningfully reduce this further; the main trade-off is numerical representation, not memory footprint.

## 💡 Key Takeaways
- If the problem asks for a **minimum/maximum threshold** and feasibility becomes easier in one direction, think binary search on the answer.
- If points lie on a line and each decision covers a contiguous interval, a greedy left-to-right sweep is often the right feasibility primitive.
- In the checker, coverage extends to `leftmost_uncovered + 2R`, not `hub_center + R` after arbitrary placement; that distinction is where many bugs start.
- For floating-point search, avoid equality-based termination; use fixed iterations or an epsilon window to prevent non-converging loops.
- The transferable design insight is to separate optimization into a monotone decision predicate plus a search strategy; that decomposition scales from interview problems to production capacity planning.

## 🚀 Variations & Further Practice
- **Weighted checkpoints or demand volumes:** each hub has limited capacity in addition to radius, so feasibility is no longer a pure interval-cover problem and may require more state than a simple greedy sweep.
- **2D or road-network placement:** hubs cover disks or graph distances instead of intervals; the clean greedy structure disappears, and feasibility becomes substantially harder.
- **Exactly `k` hubs with placement penalties:** optimize radius plus fixed or variable deployment cost, turning a monotone threshold problem into a multi-objective or DP-based optimization.