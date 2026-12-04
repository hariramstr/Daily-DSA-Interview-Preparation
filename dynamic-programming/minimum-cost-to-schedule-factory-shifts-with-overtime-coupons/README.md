# Minimum Cost to Schedule Factory Shifts With Overtime Coupons

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** Dynamic Programming, State Compression, Resource Management

---

## 🗂 Problem Overview
You must choose, for each of `n` days, between paying the full regular staffing cost or spending one previously earned overtime coupon for a discounted cost. Regular staffing on day `i` earns `earn[i]` coupons after that day; coupon usage consumes exactly one coupon before the day starts. Return the minimum total cost to finish all days, or `-1` if no valid schedule exists. The non-trivial part is that today’s expensive choice may create future optionality.

## 🌍 Engineering Impact
This pattern shows up anywhere current spend buys future capacity: cloud burst credits, distributed rate-limit token replenishment, reserved-vs-on-demand compute planning, ad-budget pacing, and workflow schedulers that trade immediate cost for future throughput. At scale, greedy local optimization fails because resource inventory is stateful and path-dependent. Without modeling that state explicitly, systems over-consume cheap short-term options, then hit infeasible or expensive tails. Dynamic programming here is the same discipline used in production planners and control loops: preserve reachable resource states, prune dominated ones, and optimize globally rather than per event.

## 🔍 Problem Statement
Given arrays `demand`, `regular`, `couponCost`, and `earn`, all of length `n` (`1 <= n <= 200`), schedule exactly one production mode per day.

- Regular on day `i`: pay `regular[i]`, then gain `earn[i]` coupons.
- Coupon on day `i`: only allowed if at least one coupon is already available; pay `couponCost[i]`, then consume one coupon.

Unused coupons carry forward with no cap. `demand[i]` is informational only; each listed cost already satisfies that day fully.

Return the minimum total cost across all `n` days, or `-1` if no valid schedule exists.

Examples:

- `demand=[5,8,4,7], regular=[9,10,8,7], couponCost=[100,3,2,1], earn=[2,0,1,0]` → `21`
- `demand=[3,3,3], regular=[5,5,5], couponCost=[1,1,1], earn=[0,0,0]` → `15`

The key algorithmic constraint is statefulness: the optimal decision depends on the current coupon inventory, not just the current day.

## 🪜 How to Solve This
1. Read the problem → the choice on day `i` changes future feasibility, so a greedy rule like “take cheaper today” is immediately suspect.

2. Ask what information from the past matters going forward → only two things matter: which day we are on and how many coupons we currently hold. The exact path used to get there is irrelevant once those are fixed.

3. That gives the DP state: `dp[day][coupons] = minimum cost to finish the first day days and end with coupons coupons`.

4. From each state, branch into the only two legal actions:
   - Use regular staffing → cost increases by `regular[i]`, coupons become `coupons + earn[i]`.
   - Use a coupon → only if `coupons > 0`; cost increases by `couponCost[i]`, coupons become `coupons - 1`.

5. Bound the coupon dimension → you can never hold more than the total coupons earned so far, and across all days that is at most `n * n` because `earn[i] <= n` and `n <= 200`.

6. Fill the DP day by day, carrying forward the cheapest reachable cost for each coupon count. The answer is the minimum value in the final row.

## 🧩 Algorithm Walkthrough
1. **Define the pattern: Dynamic Programming over resource inventory.**  
   This is a classic “time index + remaining resource” DP. The resource is coupon count, and the correctness comes from the Markov property: future decisions depend only on current day and current coupons.

2. **Choose the state.**  
   Let `dp[c]` be the minimum cost after processing some prefix of days and ending with exactly `c` coupons. Initially, `dp[0] = 0`; all other states are unreachable.  
   **Invariant:** after processing day `i - 1`, `dp[c]` is the cheapest way to complete days `[0..i-1]` and hold `c` coupons.

3. **Process one day at a time.**  
   For each reachable coupon count `c`, create transitions into a fresh `next` array:
   - **Regular:** `next[c + earn[i]] = min(next[c + earn[i]], dp[c] + regular[i])`
   - **Coupon:** if `c > 0`, `next[c - 1] = min(next[c - 1], dp[c] + couponCost[i])`

4. **Why this is correct.**  
   Every valid schedule for day `i` must use exactly one of those two actions, and both transitions update coupon inventory exactly as the problem defines. Taking the minimum across all incoming paths preserves optimality.

5. **State compression.**  
   Only the previous day is needed to compute the next day, so use two 1D arrays instead of a full 2D table. This reduces memory while preserving the invariant.

6. **Bound the state space safely.**  
   Maximum coupons after all days is at most `sum(earn)`, which is at most `n^2`. That makes the DP tractable: `O(n * sumEarn)`.

7. **Extract the answer.**  
   After the last day, the answer is `min(dp[c])` over all reachable `c`. If no state is reachable, return `-1`.

## 📊 Worked Example
Using `regular=[9,10,8,7]`, `couponCost=[100,3,2,1]`, `earn=[2,0,1,0]`.

| Day | Action Source State | Transition | New State | Total Cost |
|---|---|---|---|---|
| start | `0 coupons` | init | `dp[0]=0` | 0 |
| 0 | `0` | regular | `2` | 9 |
| 1 | `2` | regular | `2` | 19 |
| 1 | `2` | coupon | `1` | 12 |
| 2 | `2` | regular | `3` | 27 |
| 2 | `2` | coupon | `1` | 21 |
| 2 | `1` | regular | `2` | 20 |
| 2 | `1` | coupon | `0` | 14 |
| 3 | `0` | regular | `0` | 21 |
| 3 | `1` | coupon | `0` | 22 |
| 3 | `2` | coupon | `1` | 21 |

Final reachable minimum is `21`. The important observation is that the cheapest intermediate state is not always the one with the most coupons; both cost and inventory must be tracked together.

## ⏱ Complexity Analysis
### Time Complexity
`O(n * S)`, where `S = sum(earn)`. Each day scans all reachable coupon counts once and performs up to two transitions per state. Since `earn[i] <= n` and `n <= 200`, `S <= 40,000`, so this is practical. At `10^6` or `10^9` states it would not be, which is why bounding the resource dimension matters.

### Space Complexity
`O(S)` with state compression, using two 1D DP arrays of size `sum(earn) + 1`. A full 2D table would cost `O(n * S)` and is unnecessary unless you need path reconstruction rather than just the minimum cost.

## 💡 Key Takeaways
- If a decision changes future optionality by creating or consuming a reusable resource, expect DP with the resource count in the state.
- When greedy “take the cheaper option today” feels tempting but clearly ignores future unlocks, that is a strong signal for inventory-style dynamic programming.
- Coupon usage is only legal when the coupon exists **before** the day starts; earning on the same day cannot fund that day’s coupon action.
- The coupon dimension should be bounded by cumulative earned coupons, not treated as unbounded, or the implementation becomes both slower and sloppier.
- In production systems, this is the same design move as modeling capacity tokens explicitly instead of burying them inside local heuristics: once resource state is first-class, global optimization becomes possible.

## 🚀 Variations & Further Practice
- Add coupon expiration after `k` days. The harder twist is that state must now track coupon age distribution, not just total count.
- Allow using multiple coupons per day with diminishing discount tiers. The twist is a larger action space and more complex transition economics.
- Introduce a hard cap on stored coupons plus penalties for unused coupons at the end. The twist is balancing overflow loss against future optionality.