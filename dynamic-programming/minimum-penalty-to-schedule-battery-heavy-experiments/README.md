# Minimum Penalty to Schedule Battery-Heavy Experiments

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, prefix-sums, dp-optimization

---

## 🗂 Problem Overview
You must partition a fixed-order array of experiment battery demands into contiguous groups, where starting a new group costs `resetCost` and resets the per-slot multiplier back to 1. The objective is to minimize total weighted execution penalty plus reset costs, using at most `k` optional resets. Input is `demand[]`, `k`, and `resetCost`; output is the minimum total penalty. The challenge is that every split changes all downstream multipliers, so local greedy choices fail and naive dynamic programming is borderline expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere work is processed in fixed order and accumulated state makes later items more expensive: thermal throttling in GPU job schedulers, compaction batching in LSM storage engines, checkpoint placement in streaming pipelines, and cache or connection pool refresh policies in long-lived services. At scale, the decision is not “should I reset now” in isolation, but “how does this boundary reshape future cost.” Without a structured DP formulation, teams either over-reset and waste fixed overhead or under-reset and let tail penalties explode. The right abstraction enables predictable optimization under hard operational caps.

## 🔍 Problem Statement
Given `n` experiments scheduled in order, with battery demands `demand[i]`, compute the minimum total penalty when you may activate at most `k` optional cooling cycles. The first slot is automatically fresh and costs no reset fee. If a cooling cycle is activated immediately before slot `i`, then slot `i` starts a new group and contributes `demand[i]`. Otherwise, if it continues the current group, its contribution is `runLength * demand[i]`, where `runLength` is its 1-based position within that uninterrupted group.

A group `demand[l..r]` contributes:

\[
\sum_{t=l}^{r} (t-l+1)\cdot demand[t] \;+\; (l>0 ? resetCost : 0)
\]

Constraints:
- `1 <= n <= 3000`
- `0 <= k <= min(200, n - 1)`
- `demand[i] <= 10^6`
- `resetCost <= 10^12`

Examples:
- `demand = [4,2,7,3], k = 1, resetCost = 5` → `26`
- `demand = [9,1,1,9,1], k = 2, resetCost = 4` → `29`

The key pressure point is transition cost: a straightforward `O(n^2 * k)` DP is often too slow unless transitions are algebraically optimized.

## 🪜 How to Solve This
1. Read the scoring rule → realize the only real decision is where to place group boundaries. Order is fixed; this is a partition DP.

2. Write the obvious state: minimum cost to schedule the first `i` slots using `j` optional resets. Then the last group must start at some earlier position `p`.

3. Expand the cost of one group `p..i-1`. Naively summing `1*a[p] + 2*a[p+1] + ...` inside every transition is too expensive.

4. Precompute prefix sums so any group cost can be queried in `O(1)`. The weighted sum can be rewritten algebraically:
   - use `prefixDemand`
   - use `prefixWeighted = sum(index * demand[index])`

5. Now the DP recurrence is clean:
   - either no extra reset if the whole prefix is one group
   - or choose a previous cut `p > 0`, pay `dp[p][j-1] + resetCost + groupCost(p, i-1)`

6. That still leaves `O(k * n^2)` transitions. The optimization comes from rewriting the transition so, for fixed `j`, each candidate `p` contributes a linear function in `i`. Maintain the lower envelope of those lines with a convex hull trick.

7. Result: `O(k * n)` after prefix preprocessing, which is the right shape for `n = 3000` and beyond stricter variants.

## 🧩 Algorithm Walkthrough
1. **Precompute prefix aggregates** using the pattern **Prefix Sums**.  
   Let `S[i] = sum(demand[0..i-1])` and `W[i] = sum(t * demand[t])` for `t < i`. These let us compute any group cost in constant time.

2. **Derive group cost algebraically.**  
   For a group starting at `l` and ending before `r` (`[l, r)`):
   \[
   cost(l,r) = \sum_{t=l}^{r-1}(t-l+1)\cdot demand[t]
   \]
   Rewrite it as:
   \[
   (W[r]-W[l]) - l\cdot(S[r]-S[l]) + (S[r]-S[l])
   \]
   This is correct because each term’s multiplier becomes `(t-l+1)`.

3. **Define the DP state** using the pattern **Partition Dynamic Programming**.  
   `dp[j][i]` = minimum cost for the first `i` slots using exactly `j` optional resets. The answer is `min(dp[0..k][n])`, or equivalently maintain “at most” by taking minimum over valid `j`.

4. **Write the recurrence.**  
   For the last group starting at `p`:
   - if `p = 0`, no reset fee
   - if `p > 0`, add `resetCost`
   \[
   dp[j][i] = \min_{0 \le p < i}\big(dp[j-(p>0)][p] + cost(p,i) + (p>0?resetCost:0)\big)
   \]

5. **Separate the `p = 0` base case** and optimize `p > 0`.  
   For fixed `j`, rewrite:
   \[
   dp[j][i] = W[i] + S[i] + \min_{p<i,\,p>0}\Big(dp[j-1][p] + resetCost + p\cdot S[p] - W[p] - S[p] - p\cdot S[i]\Big)
   \]
   For each `p`, this is a line in `x = S[i]` with slope `-p`.

6. **Apply the pattern explicitly: Convex Hull Trick over monotone queries.**  
   Since `S[i]` is nondecreasing (`demand[i] >= 1`) and slopes `-p` are inserted in monotone order, use a deque-based hull. Each line represents a candidate previous cut. Query the best line for current `S[i]`.

7. **Maintain invariants.**  
   The hull stores only undominated lines for the current reset count. Every query returns the best prior partition point among all valid `p < i`, so each `dp[j][i]` is globally optimal for that state.

## 📊 Worked Example
Use `demand = [4,2,7,3]`, `k = 1`, `resetCost = 5`.

Prefix values:

| i | S[i] | W[i] |
|---|------|------|
| 0 | 0 | 0 |
| 1 | 4 | 0 |
| 2 | 6 | 2 |
| 3 | 13 | 16 |
| 4 | 16 | 25 |

First, no resets:
- `dp[0][1] = cost(0,1) = 4`
- `dp[0][2] = 8`
- `dp[0][3] = 29`
- `dp[0][4] = 41`

Now allow one reset. For each `i`, consider either one full group from `0`, or a cut at `p > 0`:
- `i = 2`: cut at `1` → `4 + 5 + 2 = 11`
- `i = 3`: cut at `1` → `4 + 5 + (1*2 + 2*7) = 25`; cut at `2` → `8 + 5 + 7 = 20`
- `i = 4`: cut at `1` → `34`; cut at `2` → `8 + 5 + (1*7 + 2*3) = 26`; cut at `3` → `37`

Minimum is `26`, achieved by splitting into `[4,2]` and `[7,3]`.

## ⏱ Complexity Analysis
### Time Complexity
With prefix sums plus convex hull optimization, the DP runs in `O(k * n)` time after `O(n)` preprocessing. The dominant work is one hull insertion and one hull query per state. At million-scale inputs this exact implementation is too large, but the asymptotic shape is what keeps stricter versions viable; `O(n^2 * k)` would collapse much earlier.

### Space Complexity
`O(k * n)` if the full DP table is retained, or `O(n)` if only the previous and current DP rows are stored. Prefix arrays and hull storage are linear. Row compression is usually the right trade-off unless you need full reconstruction of split points.

## 💡 Key Takeaways
- If the problem asks for minimum cost over contiguous partitions of a fixed-order array, start with partition DP before considering greedy heuristics.
- When a segment cost looks like “position inside segment × value,” that is a strong signal to derive an `O(1)` segment formula with prefix sums and weighted prefix sums.
- The first group is special: it starts fresh automatically, so charging `resetCost` at `p = 0` is a classic off-by-one bug.
- Be precise about indices in `cost(l, r)`: mixing inclusive and half-open ranges will silently corrupt both weighted sums and hull line construction.
- The transferable design insight is to separate fixed-order partitioning from segment-cost evaluation; once the segment cost is algebraically normalized, advanced optimizations like CHT become obvious rather than magical.

## 🚀 Variations & Further Practice
- Allow arbitrary reset costs per boundary, or a reset cost that depends on the preceding group length. The DP remains partition-based, but the linear-form transition may no longer support a simple monotone hull.
- Add a hard upper bound on group length. This introduces windowed transitions, forcing a bounded-hull or deque-with-expiration variant.
- Make demand updates online and ask for repeated recomputation. The challenge shifts from static DP to incremental optimization, likely requiring segment trees, Li Chao trees, or batched recomputation strategies.