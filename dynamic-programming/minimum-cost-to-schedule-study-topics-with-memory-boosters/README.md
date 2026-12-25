# Minimum Cost to Schedule Study Topics with Memory Boosters

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** Dynamic Programming, Matrix DP, Optimization

---

## 🗂 Problem Overview
You must choose one topic per day across `n` days to maximize total understanding, while paying a switching cost whenever the topic changes from one day to the next. You may also use up to `k` one-time boosters, each doubling that day’s understanding for the chosen topic. The output is the maximum achievable net score. The non-trivial part is that each decision depends on both the previous topic and how many boosters have already been consumed.

## 🌍 Engineering Impact
This pattern shows up in production planning systems where local gains compete with transition penalties and limited premium actions. Examples include query routing with cache-warm penalties, compiler optimization passes with phase-switch costs, ML inference pipelines with expensive model swaps, ad-serving strategies with budgeted boosts, and workforce scheduling with retraining overhead. Without a stateful optimization approach, teams default to greedy heuristics that look good per step but degrade globally. Dynamic programming enables explicit tradeoff modeling across time, bounded resource consumption, and transition-aware decisions that remain tractable under moderate state sizes.

## 🔍 Problem Statement
Given `n` days and `m` study topics, choose exactly one topic each day. Studying topic `t` on day `i` yields `understanding[i][t]`. If the topic on day `i-1` is `a` and on day `i` is `b`, you pay `switchCost[a][b]`. You also have at most `k` boosters; using one on a day doubles that day’s understanding for the chosen topic.

Maximize:

`sum(understanding[i][topic[i]] * (2 if boosted else 1)) - sum(switchCost[topic[i-1]][topic[i]])`

Constraints:
- `1 <= n <= 100`
- `1 <= m <= 50`
- `0 <= k <= n`
- values up to `10^4`
- answer fits in 64-bit signed integer

Examples:

- Example 1  
  `n=3, m=2, k=1`  
  `understanding=[[5,1],[4,7],[3,6]]`  
  `switchCost=[[0,2],[2,0]]`  
  Output: `22`

- Example 2  
  `n=4, m=3, k=2`  
  `understanding=[[3,8,2],[6,1,4],[5,7,3],[2,9,6]]`  
  `switchCost=[[0,5,1],[5,0,2],[1,2,0]]`  
  Output: `41`

The key constraint is temporal dependency: today’s best choice depends on yesterday’s topic and remaining booster budget.

## 🪜 How to Solve This
1. Read the objective carefully → this is not independent per day. Today’s choice affects tomorrow through switching cost, so greedy per-day maximization is invalid.

2. Identify the minimum state needed to make future decisions correct → day index alone is insufficient. You also need:
   - current topic, because the next switch cost depends on it
   - boosters used so far, because future doubling opportunities are limited

3. That immediately suggests dynamic programming:
   `dp[day][topic][used] = best net score ending on this day with this topic and this many boosters used`.

4. For each day and topic, there are only two local actions:
   - do not use a booster
   - use a booster, if `used < k`

5. Each state transitions from any previous topic on the prior day, subtracting `switchCost[prev][curr]` and adding today’s understanding contribution.

6. The recurrence is straightforward because once `(day-1, prevTopic, used)` is fixed, the past is already optimally summarized. That is the core DP signal: optimal substructure with a bounded state surface.

7. Since transitions only depend on the previous day, roll the DP by day and keep two `m x (k+1)` layers.

## 🧩 Algorithm Walkthrough
1. **Define the pattern: layered dynamic programming over time.**  
   This is a **Matrix DP / sequence DP with resource dimension**. Each layer is a day, each node is `(topic, boostersUsed)`. Edges connect every previous topic to every current topic with a switching penalty. This abstraction is correct because all cross-day dependency is captured by the previous topic and booster count.

2. **Initialize day 0.**  
   For every topic `t`:
   - without booster: `dp[0][t][0] = understanding[0][t]`
   - with booster, if `k > 0`: `dp[0][t][1] = 2 * understanding[0][t]`  
   No switching cost applies on the first day. The invariant is: every initialized state represents the best score for schedules of length 1 ending at topic `t`.

3. **Transition day by day.**  
   For each day `i > 0`, current topic `curr`, previous topic `prev`, and booster count `b`:
   - no booster today:  
     `next[curr][b] = max(next[curr][b], dp[prev][b] + understanding[i][curr] - switchCost[prev][curr])`
   - booster today, if `b < k`:  
     `next[curr][b+1] = max(next[curr][b+1], dp[prev][b] + 2*understanding[i][curr] - switchCost[prev][curr])`  
   This preserves the invariant that each state stores the optimal score for all schedules ending in that exact state signature.

4. **Roll the layers.**  
   After processing all transitions into day `i`, replace `dp` with `next` and reset `next` to negative infinity. Since only the previous day is needed, full `n` storage is unnecessary.

5. **Extract the answer.**  
   The result is the maximum value across all ending topics and all booster counts `0..k`. The problem says at most `k` boosters, not exactly `k`.

## 📊 Worked Example
Using Example 1:

`understanding = [[5,1],[4,7],[3,6]]`, `switchCost = [[0,2],[2,0]]`, `k=1`

Let `dp[topic][used]` after each day:

| Day | State values |
|---|---|
| 0 | topic 0: `[5, 10]`, topic 1: `[1, 2]` |
| 1 | topic 0: `[9, 14]`, topic 1: `[12, 17]` |
| 2 | topic 0: `[15, 20]`, topic 1: `[18, 22]` |

Trace of the best path:
1. Day 0, choose topic `0`, no booster → score `5`
2. Day 1, switch to topic `1`, no booster → `5 + 7 - 2 = 10`
3. Day 2, stay on topic `1`, use booster → `10 + 12 - 0 = 22`

This beats alternatives like boosting earlier on a lower-value day. The table makes the DP invariant visible: each cell already represents the best possible schedule ending in that exact `(topic, used)` state.

## ⏱ Complexity Analysis
### Time Complexity
The straightforward DP runs in `O(n * m * m * k)`. For each day, every current topic considers every previous topic across every booster count. With `n <= 100`, `m <= 50`, and `k <= 100`, this is practical. At `10^6` or `10^9` states, this quadratic-in-topic transition would become the bottleneck and require structure-specific optimization.

### Space Complexity
Using rolling arrays, space is `O(m * k)`, since only the previous and current day layers are stored. The dominant structures are two DP matrices of size `m x (k+1)`. This is already reduced from `O(n * m * k)` with no loss of correctness, at the cost of not retaining reconstruction data.

## 💡 Key Takeaways
- If a sequence optimization includes both per-step reward and transition penalty, expect DP over time with the previous choice in state.
- If a limited-use bonus can be spent on any step, add a resource-count dimension instead of trying greedy allocation.
- The first day has no incoming switching cost; treating it like a normal transition is a common initialization bug.
- The problem allows **at most** `k` boosters, so the final answer is the max over all used counts `0..k`, not only exactly `k`.
- In production systems, this is the standard move when local scoring is cheap but state transitions create path dependence: encode the path-dependent variables explicitly and optimize globally.

## 🚀 Variations & Further Practice
- Add a cooldown after using a booster, so the state must also track whether boosting is temporarily unavailable; this turns a simple resource dimension into a finite-state machine.
- Make switching cost depend on both day and topic pair, `switchCost[day][a][b]`; same DP shape, but fewer opportunities for preprocessing or transition optimization.
- Require exactly `k` boosters and at least `x` uses of certain topics; this introduces multiple constrained dimensions and forces tighter state design or Lagrangian-style tradeoffs.