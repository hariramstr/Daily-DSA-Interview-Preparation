# Minimum Cost to Schedule Study Blocks with Adjacent Overlap Penalty

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, partition-dp

---

## 🗂 Problem Overview
Given an array `topics`, partition it into any number of non-empty contiguous study blocks while preserving order. Each block contributes its maximum difficulty, and every block after the first also pays an overlap penalty equal to the absolute difference between its maximum and the previous block’s maximum. Return the minimum total cost. The challenge is that local split decisions interact through adjacent block maxima, so brute-forcing all partitions is exponential and infeasible for `n <= 1000`.

## 🌍 Engineering Impact
This pattern shows up in systems that batch ordered work while charging both per-batch cost and transition cost between batches: streaming pipelines with stage reconfiguration penalties, storage compaction scheduling, GPU kernel batching, and manufacturing/job scheduling with setup deltas. At small scale, greedy splitting often looks fine; at production scale, it creates pathological transition churn and inflated tail cost. Partition DP matters because the decision boundary is not independent: each cut changes both current batch cost and the next boundary penalty. Modeling those dependencies explicitly is what enables predictable optimization instead of heuristic drift.

## 🔍 Problem Statement
You are given `n` topics in fixed order, where `topics[i]` is the difficulty of topic `i`. You must partition the array into one or more non-empty contiguous blocks, and every topic must belong to exactly one block.

If the maxima of the chosen blocks are `m1, m2, ..., mk`, total cost is:

- first block: `m1`
- each later block: `mi + |mi - m(i-1)|`

So the full objective is:

`m1 + (m2 + |m2 - m1|) + ... + (mk + |mk - m(k-1)|)`

Return the minimum possible total cost.

**Constraints**
- `1 <= n <= 1000`
- `1 <= topics[i] <= 10^9`
- answer fits in 64-bit signed integer

**Examples**
- `topics = [4, 2, 7, 3]` → `7`
- `topics = [5, 1, 5, 1]` → `5`

The key constraint is `n = 1000`: too large for exponential partition search, but small enough for quadratic dynamic programming.

## 🪜 How to Solve This
1. Read the cost carefully → the cost of a block depends on its own maximum **and** the previous block’s maximum. That immediately rules out a simple one-dimensional “best cost up to i” DP unless we encode more state.

2. Ask what information a future decision needs from the past → only the maximum of the previous block matters, not the full partition history. That suggests DP over prefixes plus the last block’s maximum.

3. Notice a useful simplification → block maxima always come from actual topic values. So although the previous maximum looks like a large numeric state, there are only `O(n)` relevant values.

4. Define the transition → if the last block is `topics[j..i]` with maximum `curMax`, then we need the best way to partition `topics[0..j-1]` ending with some previous maximum `prevMax`, then add `curMax + |curMax - prevMax|`.

5. Compute block maxima incrementally while moving `j` backward from `i` → this avoids recomputing maxima for every candidate block.

6. The result is a partition DP with explicit boundary state. Quadratic-to-cubic brute force is avoidable because we reuse prefix results and only track maxima that can actually occur.

## 🧩 Algorithm Walkthrough
1. **Pattern: Partition Dynamic Programming with boundary state.**  
   We process the array left to right. For each prefix ending at index `i`, we consider every possible final block `topics[j..i]`. The non-local dependency is the previous block maximum, so the DP state must retain it.

2. **State definition.**  
   Let `dp[i]` be a map: `lastMax -> minimum cost` for partitioning `topics[0..i]` such that the final block of that partition has maximum `lastMax`. This is the right abstraction because future transitions only need the previous block’s maximum.

3. **Base case.**  
   For the first prefix, or whenever `j == 0`, the entire prefix `topics[0..i]` is one block. Its cost is simply the maximum of that block. Insert `curMax -> curMax`.

4. **Transition.**  
   For fixed `i`, scan `j` from `i` down to `1`, maintaining `curMax = max(topics[j..i])`. For every `(prevMax, prevCost)` in `dp[j-1]`, candidate cost is:  
   `prevCost + curMax + abs(curMax - prevMax)`  
   Update the best value for key `curMax` in `dp[i]`.

5. **Invariant.**  
   After finishing index `i`, `dp[i][m]` stores the minimum cost among all partitions of `topics[0..i]` whose last block maximum is exactly `m`. No valid partition is missed because every partition has a unique final block boundary `j`.

6. **Answer extraction.**  
   The result is `min(dp[n-1].values())`.

This is correct because the recurrence enumerates every legal last block and composes it with an optimal partition of the preceding prefix under the only state needed for the overlap penalty.

## 📊 Worked Example
Take `topics = [4, 2, 7, 3]`.

| `i` | candidate last block | `curMax` | transition source | resulting state in `dp[i]` |
|---|---|---:|---|---|
| 0 | `[4]` | 4 | base | `{4: 4}` |
| 1 | `[2]` | 2 | from `dp[0]={4:4}` → `4 + 2 + |2-4| = 8` | `{2: 8}` |
| 1 | `[4,2]` | 4 | base | `{2: 8, 4: 4}` |
| 2 | `[7]` | 7 | from `dp[1]`: via 2 → 20, via 4 → 14 | `{7: 14}` |
| 2 | `[2,7]` | 7 | from `dp[0]`: `4 + 7 + 3 = 14` | `{7: 14}` |
| 2 | `[4,2,7]` | 7 | base | `{7: 7}` |
| 3 | `[3]` | 3 | from `dp[2]={7:7}` → `7 + 3 + 4 = 14` | `{3: 14}` |
| 3 | `[7,3]` | 7 | from `dp[1]`: min remains 14 | `{3: 14, 7: 14}` |
| 3 | `[2,7,3]` / `[4,2,7,3]` | 7 | base on full prefix gives `7` | `{3: 14, 7: 7}` |

Answer: `min(dp[3]) = 7`.

## ⏱ Complexity Analysis
### Time Complexity
Worst-case `O(n^3)`. There are `O(n^2)` candidate blocks `(j, i)`, and for each one we may iterate over up to `O(n)` distinct previous maxima stored in `dp[j-1]`. At `n = 1000`, this is borderline but still acceptable in optimized implementations with state deduplication; it is completely infeasible at `10^6` or `10^9` scale.

### Space Complexity
`O(n^2)` in the worst case, owned by the DP maps across all prefixes. Each prefix can store up to `O(n)` distinct last-block maxima. You can reduce constant factors with hash maps or coordinate-compressed arrays, but asymptotically the boundary-state retention remains the core cost.

## 💡 Key Takeaways
- If a partition cost depends on the boundary between adjacent groups, expect partition DP rather than greedy interval splitting.
- When the transition only depends on a compressed summary of the previous segment, that summary is usually the DP state you need.
- The first block is special: it contributes only its maximum, with no overlap penalty.
- While scanning possible last-block starts backward, update `curMax` incrementally; recomputing maxima per interval is an avoidable quadratic-on-top-of-quadratic mistake.
- In production optimization problems, the right state representation is often “the minimal boundary information needed for future decisions,” not the full history.

## 🚀 Variations & Further Practice
- Add a fixed per-block overhead in addition to the maximum and overlap penalty. The twist is that it changes the split incentive but not the state shape.
- Replace `|mi - m(i-1)|` with a more complex transition function, such as squared difference or a lookup-table penalty. The harder part is determining whether the same boundary-state DP still compresses correctly.
- Constrain the number of blocks to exactly `k`. This turns the problem into layered partition DP with an extra dimension for block count.