# Minimum Cost to Reserve Compute Slots With Idle Penalties

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, prefix-sum

---

## 🗂 Problem Overview
Given `demand[0..n-1]` and reservation prices by block length, partition the timeline into non-overlapping contiguous blocks so every slot is covered exactly once. The cost of a block is its reservation price plus an idle penalty based on the block’s maximum demand and total demand. Return the minimum total cost. The challenge is that each partition choice changes both future boundaries and the penalty, so greedy local decisions fail.

## 🌍 Engineering Impact
This pattern shows up in capacity planning, cloud reservations, batch sizing, and fixed-window provisioning. Think reserved instances over uneven traffic, stream-processing micro-batches with headroom costs, or storage segment allocation where the peak within a segment drives reserved capacity. At small scale, ad hoc heuristics look acceptable; at fleet scale, they systematically overpay because local minima do not compose. A dynamic-programming formulation turns a combinatorial partitioning problem into a predictable optimization pass, enabling offline planning, what-if pricing analysis, and policy evaluation under changing block catalogs or workload distributions.

## 🔍 Problem Statement
You are given an integer array `demand` of length `n` where `1 <= n <= 2000`, and `demand[i]` is the workload required in slot `i`. You may cover the timeline using contiguous reservation blocks. A block of length `L` starting at `i` covers `i..i+L-1`, costs `blockCost[L]`, and is valid only if that length exists in the catalog. Blocks may touch but cannot overlap, and every slot must belong to exactly one block.

For a chosen block covering `i..j`, you also pay idle penalty:

`max(demand[i..j]) * (j - i + 1) - sum(demand[i..j])`

Return the minimum total cost.

Examples:

- `demand = [3,1,2,4]`, `blockCost = [2,5,6,9]` → minimum cost `8`
- `demand = [5,5,5,5]`, `blockCost = [4,7,9,20]` → minimum cost `14`

The key constraint is `n <= 2000`: large enough that exponential partitioning is impossible, small enough that `O(n^2)` dynamic programming is practical.

## 🪜 How to Solve This
1. Read the problem → this is a **partition a sequence into contiguous groups** problem. That is a strong signal for dynamic programming on prefixes.
2. Define the state → let `dp[i]` be the minimum cost to cover slots starting at index `i`. Then the answer is `dp[0]`.
3. For each start `i`, try every valid block length `L` such that `i + L <= n`. That choice fixes the first block, and the rest is exactly `dp[i + L]`.
4. The only nontrivial part is computing block cost efficiently. The reservation price is direct; the penalty needs `max` and `sum` over `demand[i..i+L-1]`.
5. Prefix sums make range sums `O(1)`. The range maximum can be maintained incrementally while extending the end index from `i` outward.
6. So for each `i`, sweep `j = i..n-1`, keep a running `max`, derive `length = j - i + 1`, and if that length is purchasable, update `dp[i]`.
7. This yields `O(n^2)` time, which fits `n = 2000`, and avoids premature complexity like segment trees or RMQ preprocessing.

## 🧩 Algorithm Walkthrough
1. **Precompute prefix sums**.  
   Build `prefix[k+1] = demand[0] + ... + demand[k]`. Then `sum(i, j) = prefix[j+1] - prefix[i]`. This is correct because prefix sums preserve cumulative totals, and it gives constant-time block sums.

2. **Model the problem as suffix DP**.  
   Let `dp[i]` be the minimum total cost to cover slots `i..n-1`. Set `dp[n] = 0` as the empty suffix base case. The invariant is: once `dp[i]` is computed, it is the optimal answer for that suffix.

3. **Enumerate the first block from each position**.  
   For each `i` from `n-1` down to `0`, extend `j` from `i` forward while maintaining `currentMax = max(demand[i..j])`. This is the right abstraction because the problem is **Dynamic Programming over partitions**, with an incremental scan to price each candidate segment.

4. **Price each candidate block**.  
   Let `L = j - i + 1`. If `L` is available in `blockCost`, compute:
   - `segmentSum = prefix[j+1] - prefix[i]`
   - `penalty = currentMax * L - segmentSum`
   - `candidate = blockCost[L] + penalty + dp[j+1]`

   This is correct because the total cost decomposes cleanly into current block cost plus optimal remainder.

5. **Take the minimum transition**.  
   Update `dp[i] = min(dp[i], candidate)`. The invariant becomes: after scanning all valid `j`, `dp[i]` equals the best possible first cut among all legal block lengths.

6. **Return `dp[0]`**.  
   This is globally optimal by optimal substructure: every valid full solution starts with some legal first block, and the suffix after that block is an independent subproblem.

## 📊 Worked Example
Use `demand = [5,5,5,5]`, `blockCost = [4,7,9,20]`.

Since all demands are equal, every block penalty is `0`.

| `i` | Candidate blocks | Transition values | `dp[i]` |
|---|---|---|---|
| 4 | base case | `dp[4] = 0` | 0 |
| 3 | `[5]` length 1 | `4 + dp[4] = 4` | 4 |
| 2 | `[5]`, `[5,5]` | `4 + dp[3] = 8`, `7 + dp[4] = 7` | 7 |
| 1 | lengths 1,2,3 | `4 + 7 = 11`, `7 + 4 = 11`, `9 + 0 = 9` | 9 |
| 0 | lengths 1,2,3,4 | `4 + 9 = 13`, `7 + 7 = 14`, `9 + 4 = 13`, `20 + 0 = 20` | 13 |

The optimal plan is one block of length 3 and one block of length 1, total `13`. This also exposes why examples must be validated carefully: equal-demand blocks make penalty vanish, so the problem reduces to pure block pricing.

## ⏱ Complexity Analysis
### Time Complexity
`O(n^2)`. For each start index `i`, we scan forward across possible end indices `j`, updating a running maximum and evaluating a constant-time transition. With `n = 2000`, this is about 4 million segment evaluations, which is trivial. At `10^6` or `10^9` scale, this approach would be infeasible and would require stronger structure or approximation.

### Space Complexity
`O(n)` for the `dp` array and prefix sums. The dominant storage is linear in the number of slots. You can reduce auxiliary overhead slightly, but not below `O(n)` if you want direct suffix-optimal values without recomputation.

## 💡 Key Takeaways
- If a problem asks you to cover an array with contiguous non-overlapping groups and optimize total cost, think prefix/suffix dynamic programming before considering greedy strategies.
- When each group cost depends only on its boundaries plus a simple aggregate like `sum` or `max`, look for `dp[i] = min(cost(i, j) + dp[j+1])`.
- Be explicit about indexing: `blockCost` is naturally 1-based by length, while arrays are 0-based; this is a classic source of silent bugs.
- The penalty formula uses inclusive length `j - i + 1`; dropping the `+1` corrupts both the reserved-capacity term and block catalog lookup.
- In production planning systems, the scalable insight is to separate local segment pricing from global partition optimization; once that boundary is clean, pricing models can evolve without rewriting the optimizer.

## 🚀 Variations & Further Practice
- Allow overlapping blocks with a rule that each slot may be covered multiple times but only the maximum reserved capacity counts. The twist is that partition DP no longer applies cleanly because decisions interact across boundaries.
- Add a fixed per-purchase overhead or a limit on the number of blocks. This introduces an additional DP dimension for block count or purchase budget.
- Make `blockCost` depend on both length and start time, modeling time-varying reservation markets. The recurrence survives, but pricing becomes position-dependent and removes some simplifications.