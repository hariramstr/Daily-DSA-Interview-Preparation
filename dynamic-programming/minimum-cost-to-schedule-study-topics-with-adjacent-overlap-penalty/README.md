# Minimum Cost to Schedule Study Topics with Adjacent Overlap Penalty

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, matrix-dp, optimization

---

## 🗂 Problem Overview
You must choose exactly one topic per day across `n` days, where each choice has a day-specific base cost and each adjacent day pair adds a transition penalty based on the two chosen topics. The goal is to minimize total cost over the full schedule. The difficulty is that a locally cheap topic can create expensive downstream transitions, so each decision depends on the previous day’s topic rather than only the current row minimum.

## 🌍 Engineering Impact
This pattern shows up anywhere a sequence of local decisions has pairwise transition cost: job placement across heterogeneous workers, query plan operator selection, ad or recommendation sequencing with context-switch penalties, compiler instruction scheduling, and ML inference pipelines choosing model variants per stage. At scale, greedy per-step minimization fails because it ignores switching cost and produces globally expensive plans. Dynamic programming gives a compact way to preserve just enough history — the previous state boundary — to optimize end-to-end behavior without enumerating all possible schedules, which would explode exponentially.

## 🔍 Problem Statement
Given a matrix `costs` of size `n x m`, choose one topic each day. Picking topic `j` on day `i` contributes `costs[i][j]`. If topic `a` is chosen on day `i-1` and topic `b` on day `i`, add `penalty[a][b]`. Return the minimum total cost over all valid `n`-day plans.

Formally, minimize:

- `sum(costs[i][plan[i]])` for `i = 0..n-1`
- `+ sum(penalty[plan[i-1]][plan[i]])` for `i = 1..n-1`

Constraints:

- `1 <= n <= 200`
- `1 <= m <= 100`
- `0 <= costs[i][j], penalty[a][b] <= 10^6`

Examples:

- `costs = [[4,1,7],[2,3,6],[5,2,4]]`
- `penalty = [[0,5,1],[2,0,3],[4,1,0]]`

Output: `5`

- `costs = [[3,8],[6,1],[4,7],[2,5]]`
- `penalty = [[0,4],[3,0]]`

Output: `9`

The key constraint is that `n` and `m` are large enough to rule out brute-force `m^n`, but small enough for `O(n * m^2)` dynamic programming.

## 🪜 How to Solve This
1. Read the problem → each day requires one choice, but the cost of today’s choice depends on yesterday’s topic. That immediately suggests a sequential optimization problem, not independent row minimization.

2. Ask what minimal history matters → the full prior schedule does not matter; only the topic chosen on the previous day affects the next transition cost.

3. That gives the state → let `dp[i][j]` be the minimum total cost to finish day `i` with topic `j` chosen on that day.

4. Derive the recurrence → to end day `i` at topic `j`, the previous day could have ended at any topic `k`. So:
   `dp[i][j] = costs[i][j] + min(dp[i-1][k] + penalty[k][j])`.

5. Initialize day `0` directly → no previous day means no transition penalty:
   `dp[0][j] = costs[0][j]`.

6. Compute row by row → each row depends only on the previous row, so the state transition is straightforward and bounded.

7. Take the minimum in the last row → any ending topic is valid.

This is the standard “sequence DP with pairwise transition cost” pattern.

## 🧩 Algorithm Walkthrough
1. **Define the DP state**
   Use **Dynamic Programming over a matrix of stages and ending states**.  
   `dp[i][j]` means the minimum cost for days `0..i` if day `i` uses topic `j`.  
   This is correct because future cost depends only on the current ending topic, not the full path.

2. **Initialize the base case**
   For day `0`, there is no prior transition:
   `dp[0][j] = costs[0][j]`.  
   Invariant: after initialization, `dp[0][j]` is the exact minimum cost for all schedules of length `1` ending at topic `j`.

3. **Transition from day `i-1` to day `i`**
   For every current topic `j`, scan all previous topics `k`:
   `dp[i][j] = costs[i][j] + min(dp[i-1][k] + penalty[k][j])`.  
   Why correct: every valid schedule ending at `(i, j)` must come from exactly one topic on day `i-1`. Taking the minimum over all such predecessors covers the full search space without duplication.

4. **Maintain the row invariant**
   After processing day `i`, each `dp[i][j]` stores the true optimum among all schedules ending at topic `j` on that day. The recurrence preserves optimal substructure: an optimal full schedule must contain an optimal prefix ending at its previous topic.

5. **Extract the answer**
   Return `min(dp[n-1][j])` over all topics `j`.  
   Any final topic is allowed, so the global optimum is the best terminal state.

6. **Optimize space**
   Only the previous row is needed to compute the current row, so replace the `n x m` table with two arrays of length `m`.  
   Same correctness, lower memory footprint, better cache locality.

## 📊 Worked Example
Use `costs = [[3,8],[6,1],[4,7],[2,5]]`, `penalty = [[0,4],[3,0]]`.

Let `prev[j]` be the best cost ending at topic `j`.

| Day | Topic 0 | Topic 1 | Notes |
|---|---:|---:|---|
| 0 | 3 | 8 | Base case |
| 1 | `6 + min(3+0, 8+3)=9` | `1 + min(3+4, 8+0)=8` | `prev = [9, 8]` |
| 2 | `4 + min(9+0, 8+3)=13` | `7 + min(9+4, 8+0)=15` | `prev = [13, 15]` |
| 3 | `2 + min(13+0, 15+3)=15` | `5 + min(13+4, 15+0)=20` | `prev = [15, 20]` |

Answer: `min(15, 20) = 15`.

The important trace property is that each cell already includes all prior base costs and penalties. You never need to reconstruct all schedules during optimization; only the best prefix per ending topic survives.

## ⏱ Complexity Analysis

### Time Complexity
`O(n * m^2)`. For each of `n` days, every current topic `j` checks all `m` possible previous topics `k`. With `n <= 200` and `m <= 100`, this is about `2 * 10^6` transitions, which is trivial. At `10^9` scale, this quadratic-in-state transition would need structural optimization.

### Space Complexity
`O(m)` with rolling arrays, or `O(n * m)` if the full DP table is retained for debugging or path reconstruction. The dominant structure is the DP state per topic. Space reduction is free unless you also need to recover the actual chosen topic sequence.

## 💡 Key Takeaways
- If the objective is a sum of per-position costs plus adjacent transition costs, think sequence DP where state is “best cost ending in state `j`.”
- If each decision depends only on the immediately previous choice, the full history is unnecessary; compress it into the DP boundary state.
- Initialize day `0` without penalties; applying a transition cost there is the most common base-case bug.
- Be precise about transition direction: use `penalty[prev][curr]`, not `penalty[curr][prev]`, unless the matrix is explicitly symmetric.
- In production systems, this is the core pattern for optimizing pipelines with switching overhead: preserve only the minimal frontier, not the full combinatorial search tree.

## 🚀 Variations & Further Practice
- Add a requirement to return the actual topic schedule, not just the minimum cost. Twist: store predecessor pointers or reconstruct from a parent table while preserving rolling-cost optimization where possible.
- Allow skipping a day or choosing from a day-specific subset of topics. Twist: the state graph becomes irregular, and transition validity must be encoded explicitly.
- Extend penalties beyond adjacent days, such as a cooldown or cost depending on the last two topics. Twist: the DP state must expand from one-step memory to higher-order history, increasing complexity from `m` to `m^2` or worse.