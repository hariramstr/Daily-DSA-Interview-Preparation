# Minimum Cost to Schedule Study Topics with Memory Decay

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** Dynamic Programming, Bitmask, State Compression

---

## 🗂 Problem Overview
Choose exactly one of `m` topics on each of `n` days, minimizing total study cost while meeting per-topic minimum frequency requirements. The twist is temporal: the cost of studying topic `j` on day `i` depends on the previous day that same topic was chosen, via a decay discount. Output the minimum valid total cost, or `-1` if requirements cannot fit in `n` days. The non-trivial part is that local choices change future costs.

## 🌍 Engineering Impact
This pattern shows up anywhere current action cost depends on a compact summary of recent history plus long-horizon quota constraints. Examples: ad-serving with recency discounts, distributed rate-limiters with cooldown reuse, storage tiering where recently touched blocks are cheaper to access, and search/ranking systems balancing freshness, diversity, and exposure guarantees. At scale, greedy scheduling fails because it optimizes immediate cost while violating downstream obligations or losing future discounts. The right state-compressed DP gives a controllable exact optimizer when the action catalog is small but the horizon is long — a common production shape in orchestration, recommendation, and placement systems.

## 🔍 Problem Statement
Given `n` days and `m <= 8` topics, assign exactly one topic per day. Studying topic `j` on day `i` has base cost `baseCost[i][j]`. If topic `j` was last studied on day `p`, the actual cost becomes:

`max(0, baseCost[i][j] - decay[i - p])`

If topic `j` has never appeared before, no discount applies. You are also given `need[j]`, the minimum number of times topic `j` must appear over all `n` days. Return the minimum total cost among all schedules of length `n` satisfying every lower bound, or `-1` if impossible.

Constraints: `1 <= n <= 60`, `1 <= m <= 8`, `sum(need) <= n`, `baseCost[i][j], decay[d] <= 10^6`, and `decay` is nondecreasing. The key algorithmic pressure is large `n` but very small `m`, which strongly suggests state compression over topic-local history.

Examples:

- `n=4, m=2, need=[2,1]` → answer `10`
- `n=3, m=3, need=[2,2,0]` → answer `-1`

## 🪜 How to Solve This
1. Read the cost rule → the only historical fact that matters for topic `j` is **when it was last chosen**, not the full schedule.
2. Read the feasibility rule → the final schedule must also satisfy **minimum counts per topic**, so we cannot optimize day-by-day greedily.
3. Notice `m <= 8` but `n <= 60` → history across topics is small enough to compress, while counts can be capped at `need[j]` because extra occurrences beyond the minimum are interchangeable from the feasibility perspective.
4. Ask what determines tomorrow’s transition cost → for each topic, we need its current “age” since last use, or equivalently its last occurrence position relative to today.
5. Observe a compression trick: after choosing one topic today, every other previously seen topic simply gets one day older. So the state can track per-topic recency in bounded form plus satisfied-count progress.
6. Run dynamic programming over days: from each compressed state, try all `m` next topics, pay the correct discounted cost, update that topic’s recency to zero, age the others, and advance its count toward `need`.
7. At day `n`, among states whose capped counts meet all needs, take the minimum cost.

The idea is classic dynamic programming with state compression: preserve exactly the information future decisions depend on, and discard everything else.

## 🧩 Algorithm Walkthrough
1. **Early feasibility check.**  
   If `sum(need) > n`, return `-1` immediately. No schedule can satisfy the lower bounds. This preserves the invariant that every remaining instance is potentially completable.

2. **Define the compressed state.**  
   Use **Dynamic Programming + State Compression**. A state at day `i` contains:
   - capped counts `cnt[j] = min(actualCount[j], need[j])`
   - recency `age[j]` for each topic: `0` means chosen today after transition, `1..n-1` means last chosen that many days ago, and a sentinel `INF` means never chosen.  
   This is correct because future cost for topic `j` depends only on `age[j]`, while feasibility depends only on whether each count has reached its lower bound.

3. **Initialize day 0.**  
   Start with all counts zero and all ages `INF`, cost `0`.

4. **Transition by choosing next topic `t`.**  
   On day `i`, compute:
   - if `age[t] == INF`, cost add = `baseCost[i][t]`
   - else cost add = `max(0, baseCost[i][t] - decay[age[t] + 1])`  
   Why `+1`: ages are measured relative to the previous processed day; choosing on the next day increases elapsed distance by one.

5. **Update the next state.**  
   Set `age[t] = 0`; for every other topic with finite age, increment by `1`; keep `INF` unchanged for never-seen topics. Increment `cnt[t]` but cap at `need[t]`. This maintains the invariant that the state is a sufficient summary for all future days.

6. **Deduplicate by minimum cost.**  
   Store DP layers in a hash map keyed by encoded `(cnt, age)` and keep only the cheapest cost per key. This is essential because many schedules collapse to the same future-relevant summary.

7. **Finish.**  
   After processing `n` days, scan states where every `cnt[j] == need[j]` and return the minimum cost. If none exist, return `-1`.

This abstraction is the right one because the problem is neither sequence alignment nor shortest path over raw schedules; it is a small-action-set temporal optimization where only compressed recency and capped quota progress matter.

## 📊 Worked Example
Take `n=4, m=2`, `need=[2,1]`.

Let state be `(cnt0,cnt1 | age0,age1)` after each day, where `-` means never seen.

| Day | Choose | Incremental Cost | New State |
|---|---:|---:|---|
| 1 | 0 | `5` | `(1,0 | 0,-)` |
| 2 | 1 | `4` | `(1,1 | 1,0)` |
| 3 | 0 | `max(0, 3 - decay[2]) = 1` | `(2,1 | 0,1)` |
| 4 | 1 | `max(0, 2 - decay[2]) = 0` | `(2,1 | 1,0)` |

Total cost = `5 + 4 + 1 + 0 = 10`.

Why this trace matters: by day 3, topic `0` has age `1`, meaning it was last used one processed day ago, so the actual gap on the next choice is `2`. Counts are capped at `need`, so the second use of topic `1` on day 4 does not change feasibility state, but it still changes cost and recency correctly.

## ⏱ Complexity Analysis
### Time Complexity
Let `S` be the number of reachable compressed states. Each day expands every state across `m` topic choices, so time is `O(n * S * m)`. The practical win comes from `m <= 8`; the algorithm is viable only because the action alphabet is tiny even though the horizon reaches 60. At `10^6` or `10^9` actions, exact DP would be impossible without this compression.

### Space Complexity
Space is `O(S)` per DP layer if you roll arrays/maps by day, or `O(n * S)` if you retain all layers for reconstruction. The dominant owner is the hash map of encoded `(cnt, age)` states. You can reduce memory with layer rolling, at the cost of losing schedule reconstruction unless you store parents separately.

## 💡 Key Takeaways
- If transition cost depends on the **last time the same item was chosen**, that is a strong signal for DP over compressed recency state rather than greedy or plain counting.
- If `n` is large but the category count `m` is tiny, look for **bitmask/state-compression** even when the raw sequence space is exponential.
- Be precise about day distance: if a topic’s stored age is relative to the previous processed day, the discount index on the next choice is `age + 1`, not `age`.
- Cap counts at `need[j]`; tracking counts beyond the requirement explodes state space without changing feasibility.
- The transferable design insight: exact optimization becomes tractable when you identify the smallest future-sufficient summary of history and aggressively merge equivalent trajectories.

## 🚀 Variations & Further Practice
- Add an **upper bound** on each topic’s frequency. The state must now track both lower-bound progress and remaining capacity, tightening feasibility pruning.
- Make the discount depend on the **last two occurrences** of a topic instead of only the last one. This breaks the simple recency summary and forces a richer per-topic history state.
- Introduce **topic-switch penalties or prerequisite edges** between consecutive days. The DP must combine self-history-dependent costs with pairwise transition costs, increasing coupling across topics.