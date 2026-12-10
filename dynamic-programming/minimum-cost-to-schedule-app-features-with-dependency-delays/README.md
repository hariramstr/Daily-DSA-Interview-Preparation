# Minimum Cost to Schedule App Features with Dependency Delays

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, 2d-dp, scheduling

---

## 🗂 Problem Overview
You must assign feature `i` to a release week `w_i`, paying `cost[i][w_i]`, while preserving roadmap order and adding a penalty based on the gap from the previous feature’s week. The objective is to minimize total cost across all `n` features. The non-trivial part is that each decision affects the next one through the week gap, so local cheapest placements do not compose into a globally optimal schedule.

## 🌍 Engineering Impact
This pattern shows up in release orchestration, workflow engines, compiler pass scheduling, and streaming pipelines where stage placement has both intrinsic cost and adjacency-dependent cost. A task is not expensive only because of where it runs, but also because of how far it is from its predecessor in the execution plan. At scale, greedy placement fails because it ignores transition costs between consecutive decisions. Dynamic programming gives a controlled way to encode those dependencies, making it possible to optimize rollout plans, batch windows, or pipeline stage placement without exploding into factorial search.

## 🔍 Problem Statement
Given `n` features, choose strictly increasing weeks `w1 < w2 < ... < wn`, where feature `i` is released in week `wi`. Releasing feature `i` in week `w` costs `cost[i][w]`. For every adjacent dependency in the roadmap chain, releasing feature `i` exactly `d = wi - w(i-1)` weeks after feature `i-1` adds `delayPenalty[d]`.

Minimize:

- `sum(cost[i][wi])` for `i = 1..n`
- `+ sum(delayPenalty[wi - w(i-1)])` for `i = 2..n`

Constraints:

- `1 <= n <= 300`
- `0 <= cost[i][w] <= 10^6`
- `delayPenalty[d]` exists for `1 <= d <= n-1`
- weeks must be strictly increasing
- result fits in signed 64-bit integer

Examples:

- `n = 3`, `cost = [[4,1,9],[7,3,2],[8,6,1]]`, `delayPenalty = [0,5]` → `8`
- `n = 4`, `cost = [[3,8,9,20],[6,2,7,8],[9,4,3,6],[10,8,2,1]]`, `delayPenalty = [1,4,10]`

The key algorithmic constraint is `n <= 300`: large enough to rule out exponential search, small enough for quadratic or cubic DP.

## 🪜 How to Solve This
1. Read the recurrence structure → each feature depends only on the previous feature’s chosen week, not the full history.
2. That immediately suggests DP with state “how much does it cost to schedule the first `i` features if feature `i` lands in week `w`?”
3. Define `dp[i][w]` as the minimum total cost for features `1..i` with feature `i` assigned to week `w`.
4. Base case: for the first feature, there is no dependency penalty, so `dp[1][w] = cost[1][w]`.
5. Transition: to place feature `i` in week `w`, the previous feature must be in some earlier week `p < w`. So:
   `dp[i][w] = cost[i][w] + min(dp[i-1][p] + delayPenalty[w-p])`.
6. The answer is `min(dp[n][w])` over all valid ending weeks.
7. In this specific statement, because there are exactly `n` features and exactly `n` weeks, strict increase forces `(w1,...,wn) = (1,...,n)`. The DP still models the general pattern correctly, but the schedule collapses to a single feasible assignment.

That last observation is the sanity check: good state design should reveal when the search space is actually degenerate.

## 🧩 Algorithm Walkthrough
1. **Use 2D Dynamic Programming.**  
   The right abstraction is **2D DP** because the optimal cost for feature `i` depends on two dimensions: how many features have been scheduled and the week of the current feature. This captures both ordering and transition penalties.

2. **Define the state.**  
   Let `dp[i][w]` be the minimum cost to schedule features `1..i` such that feature `i` is released in week `w`.  
   Invariant: every value in `dp[i][w]` corresponds to a valid strictly increasing assignment for the first `i` features ending at week `w`.

3. **Initialize the first row.**  
   For feature `1`, no predecessor exists, so:
   `dp[1][w] = cost[1][w]`.  
   This is correct because only the base implementation cost applies.

4. **Transition from previous weeks.**  
   For each feature `i >= 2` and week `w`, consider every earlier week `p < w`:
   `dp[i][w] = cost[i][w] + min(dp[i-1][p] + delayPenalty[w-p])`.  
   This is correct because any valid schedule ending at `(i, w)` must come from some valid schedule ending at `(i-1, p)`.

5. **Respect feasibility bounds.**  
   Not every `(i, w)` is feasible. At minimum, `w >= i` because `i` strictly increasing weeks need at least `i` slots. Also, enough weeks must remain for later features. These bounds prevent invalid states.

6. **Extract the answer.**  
   Return `min(dp[n][w])` over feasible ending weeks.  
   In this problem’s exact wording, feasibility collapses to `w = n` for the last feature and therefore `wi = i` for all `i`. The DP remains valid, but the instance becomes a fixed-path evaluation rather than a true combinatorial search.

7. **Why this matters.**  
   The DP formulation is still the right one because it generalizes immediately if the week horizon expands, some weeks are optional, or only a subset of weeks is usable.

## 📊 Worked Example
Take Example 1:

- `n = 3`
- `cost = [[4,1,9],[7,3,2],[8,6,1]]`
- `delayPenalty[1] = 0`, `delayPenalty[2] = 5`

Because we must choose `3` strictly increasing weeks from `{1,2,3}`, the only feasible assignment is `(1,2,3)`.

| Feature `i` | Assigned week `w_i` | Base cost `cost[i][w_i]` | Gap from previous | Penalty |
|---|---:|---:|---:|---:|
| 1 | 1 | 4 | — | 0 |
| 2 | 2 | 3 | 1 | 0 |
| 3 | 3 | 1 | 1 | 0 |

Total:
- Base cost = `4 + 3 + 1 = 8`
- Delay penalties = `0 + 0 = 0`

Final answer: **8**

If you run the DP, all other states are infeasible under strict increase with exactly `n` weeks. That is the useful insight: the recurrence is general, but this instance has only one valid path.

## ⏱ Complexity Analysis
### Time Complexity
The general 2D DP runs in `O(n^3)`: `n` features × `n` candidate weeks × up to `n` previous weeks per transition. With `n = 300`, that is practical. At `10^6` or `10^9` scale, cubic DP is completely infeasible, so this approach only works because the constraint is intentionally small.

### Space Complexity
The DP table uses `O(n^2)` space for `dp[i][w]`. That is owned entirely by the 2D state matrix. It can be reduced to `O(n)` with rolling arrays because each row depends only on the previous row, at the cost of losing full-table traceability for debugging.

## 💡 Key Takeaways
- If a cost depends on both the current placement and the gap from the previous placement, think DP over `(position, last-choice)`.
- When choices must be strictly increasing, feasibility bounds on the state space are often as important as the recurrence itself.
- Watch the indexing on `delayPenalty[w - p]`: penalties are gap-based, not absolute-week-based.
- In this exact statement, `n` features scheduled into exactly `n` weeks with strict increase implies a single feasible schedule; missing that leads to overengineering or incorrect examples.
- In production scheduling systems, the durable insight is to model transition costs explicitly; otherwise local optimization hides the real system cost surface.

## 🚀 Variations & Further Practice
- Allow release weeks to be chosen from `1..m` where `m > n`; now the DP becomes genuinely combinatorial because multiple strictly increasing schedules exist.
- Replace the chain dependency with an arbitrary DAG; the harder part is that transition cost is no longer determined by a single predecessor, forcing a richer state or topological optimization.
- Add per-week capacity or blackout windows; this turns simple sequence DP into constrained scheduling with feasibility pruning and potentially interval or bitmask structure.