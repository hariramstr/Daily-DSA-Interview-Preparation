# Maximum Training Points with Topic Cooldown

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, state-compression, scheduling

---

## 🗂 Problem Overview
Given an `n x m` matrix `points`, choose for each day either one topic to study or skip, maximizing total score over `n` days. The constraint is temporal: after studying topic `j` on day `i`, that same topic is unavailable for the next `k` days. The output is a single integer: the maximum achievable total points. This is non-trivial because each decision changes the feasible action set for several future days, so greedy per-day maximization is not reliable.

## 🌍 Engineering Impact
This pattern shows up in production schedulers where actions have per-key cooldowns or recovery windows: ad rotation with user-fatigue limits, notification systems with suppression intervals, API clients respecting per-endpoint backoff, job schedulers avoiding hot-resource reuse, and recommendation systems enforcing topic diversity. At scale, naive greedy logic over-consumes locally profitable options and degrades long-horizon yield, fairness, or system stability. A compact dynamic-programming formulation enables deterministic optimization under short-history constraints, which is exactly the kind of bounded-state planning that remains tractable in online services, batch planners, and policy simulators.

## 🔍 Problem Statement
You are given `points`, an `n x m` integer matrix where `points[i][j]` is the score earned by studying topic `j` on day `i`, and an integer cooldown `k`. On each day, you may either:

- study exactly one topic, earning its points for that day, or
- skip the day, earning `0`.

If topic `j` is chosen on day `i`, then topic `j` cannot be chosen again on days `i+1` through `i+k`. Skipping does not create cooldown.

Compute the maximum total points over all `n` days.

Constraints:

- `1 <= n <= 200`
- `1 <= m <= 8`
- `0 <= k <= 7`
- `0 <= points[i][j] <= 10^4`

Examples:

- `points = [[8,5,6],[7,9,4],[6,3,10],[5,8,7]], k = 1` → `35`
- `points = [[10,1],[9,8],[7,6],[12,2]], k = 2` → `30`

The key algorithmic driver is that `m` and `k` are small, while decisions depend on the last `k` days of topic usage.

## 🪜 How to Solve This
1. Read the constraint carefully → choosing a topic affects only the next `k` days for that same topic. So the future depends on a bounded recent history, not the full schedule.

2. Ask what information the next decision needs → for each topic, we only need to know whether it was used in the last `k` days. Anything older is irrelevant.

3. Small `m` and small `k` are the signal → represent the last `k` days compactly as a state. Each day in that window is either “skip” or one of `m` topics, so the state space is manageable.

4. This suggests dynamic programming over days and compressed history states → `dp[day][state]` is the best score achievable before processing `day` with that cooldown history.

5. For each state, try all valid actions: skip, or choose any topic not present in the current cooldown window. Then shift the history window forward.

6. Why this works → every legal schedule corresponds to exactly one path through these states, and every transition preserves cooldown validity. That gives optimal substructure and makes DP the natural fit.

## 🧩 Algorithm Walkthrough
1. **Use Dynamic Programming with State Compression.**  
   The right abstraction is bounded-history DP: the legality of today’s action depends only on the last `k` days. Represent that history as a fixed-length sequence of symbols from `{skip, topic0..topic(m-1)}`.

2. **Define the state.**  
   Let a state encode the last `k` day choices, most recent to oldest or oldest to most recent; either convention works if transitions are consistent. A topic is currently blocked iff it appears anywhere in this window. This invariant exactly matches the cooldown rule.

3. **Initialize the DP.**  
   Before day `0`, the history is all skips, meaning no topic is blocked. Set that base state to score `0`; all other states start unreachable.

4. **Process each day.**  
   For every reachable state, compute the blocked topic set by scanning the encoded window. Then consider:
   - **Skip:** add `0`, shift the window, insert skip.
   - **Study topic `j`:** allowed only if `j` is not blocked; add `points[day][j]`, shift the window, insert `j`.

5. **Maintain the optimality invariant.**  
   After processing day `d`, `dp_next[new_state]` stores the maximum score among all valid schedules for days `0..d` that end with `new_state`. Taking `max` on collisions preserves optimality.

6. **Return the answer.**  
   After all `n` days, the answer is the maximum value across all final states. This is correct because the final cooldown history no longer matters once all decisions are complete.

## 📊 Worked Example
Take `points = [[10,1],[9,8],[7,6],[12,2]]`, `k = 2`.

State tracks the last 2 days, using `S` = skip, `0` = topic 0, `1` = topic 1.

| Day | Current best transition | New state | Total |
|---|---|---:|---:|
| start | empty history | `(S,S)` | 0 |
| 0 | choose topic 0 | `(0,S)` | 10 |
| 1 | from `(0,S)`, topic 0 blocked, choose topic 1 | `(1,0)` | 18 |
| 2 | from `(1,0)`, both topics blocked, skip | `(S,1)` | 18 |
| 3 | from `(S,1)`, topic 0 allowed again, choose topic 0 | `(0,S)` | 30 |

Why skip on day 2? Because using topic 1 for `6` would create state `(1,1)` or `(1,S)` depending on prior path, but the best continuation to day 3 is still worse than preserving topic 0 availability for `12`. The DP explores all such branches and keeps the maximum, yielding `30`.

## ⏱ Complexity Analysis
### Time Complexity
Let `B = m + 1` for `m` topics plus skip. The number of states is `B^k`. For each of `n` days, we iterate all states and try up to `m + 1` actions, so time is `O(n * B^k * (m + k))`. With `m <= 8` and `k <= 7`, this is practical; at `10^6` or `10^9` state transitions, constant factors start to dominate and pruning or sparse-state iteration matters.

### Space Complexity
Space is `O(B^k)` using rolling DP arrays over compressed states. The dominant cost is the day-state score table for current and next layers. Full `O(n * B^k)` storage is unnecessary unless reconstructing the schedule, trading memory for path recovery.

## 💡 Key Takeaways
- If a decision only depends on a short recent window, think dynamic programming over compressed history rather than full-sequence search.
- Small feature dimensions (`m <= 8`, `k <= 7`) are a strong signal that exponential-in-parameter state compression is intended.
- The cooldown window is inclusive of the next `k` days; for `k = 1`, consecutive reuse is forbidden, not same-day reuse.
- Skips must be represented explicitly in the history shift, but they do not block any topic and should not accidentally reset other cooldown semantics.
- In production planning systems, bounded-memory constraints often turn global scheduling problems into tractable finite-state optimization.

## 🚀 Variations & Further Practice
- Add per-topic cooldowns `k[j]` instead of a single global `k`; the state must track remaining cooldown per topic, increasing dimensionality.
- Require exactly one topic per day with no skipping; feasibility becomes non-trivial and some instances may have no valid schedule.
- Return the actual optimal schedule, not just the score; this adds parent-pointer reconstruction and forces careful state transition bookkeeping.