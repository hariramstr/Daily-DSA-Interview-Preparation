# Maximum Reward from Skipping Adjacent Garden Plots

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, optimization

---

## 🗂 Problem Overview
Given an array `plots`, where `plots[i]` is the reward from harvesting plot `i`, compute the maximum total reward obtainable without harvesting two adjacent plots. The input is a single integer array; the output is one integer: the best achievable non-adjacent sum. The problem is non-trivial because each decision affects the next one: taking the current plot invalidates the previous plot, so local greedy choices do not reliably produce the global optimum.

## 🌍 Engineering Impact
This pattern appears whenever adjacent actions are mutually exclusive but value accumulates over a sequence. Examples include ad-slot selection with cooldown constraints, job scheduling on shared hardware lanes, stream-processing operators that cannot run back-to-back due to resource contention, and portfolio-style selection where neighboring time windows overlap operationally. At scale, brute-force branching becomes impossible because the state space doubles per position. Dynamic programming collapses that exponential search into a linear pass, enabling predictable latency, bounded memory, and simpler reasoning about correctness in hot paths and batch optimization pipelines.

## 🔍 Problem Statement
You are given an integer array `plots` with `1 <= plots.length <= 100` and `0 <= plots[i] <= 1000`. Each element represents the reward from harvesting that plot today. You may harvest any subset of plots, but you cannot harvest two adjacent plots.

Return the maximum total reward possible.

This constraint drives the algorithmic choice: each index depends only on whether the previous index was taken, which is a strong signal for one-dimensional dynamic programming.

Examples:

- **Input:** `plots = [3, 2, 5, 10, 7]`  
  **Output:** `15`  
  **Explanation:** Harvest plots with rewards `3, 5, 7`.

- **Input:** `plots = [4, 1, 1, 9]`  
  **Output:** `13`  
  **Explanation:** Harvest the 1st and 4th plots.

Edge cases matter: with one plot, the answer is that plot’s reward; zero-valued plots may be skipped; and the expected solution is `O(n)` time, optimizable to `O(1)` extra space.

## 🪜 How to Solve This
1. Read the constraint carefully → the only forbidden action is taking two neighbors. That means the decision at index `i` depends directly on index `i-1`.

2. For each plot, there are only two meaningful choices:
   - **Skip it** → keep the best reward computed up to the previous plot.
   - **Harvest it** → add its reward to the best reward from two plots back.

3. That immediately suggests a recurrence:
   - best up to `i` = `max(best up to i-1, best up to i-2 + plots[i])`

4. Why this works → any valid optimal solution ending at `i` either includes `i` or excludes it. There is no third case, so taking the max of those two states is complete.

5. Notice the recurrence only needs the previous two results, not the full table. So while a DP array is fine for clarity, the implementation can be reduced to two rolling variables.

6. The mental model is not “choose the biggest numbers.” It is “carry forward the best valid prefix solution.” Once that clicks, the linear DP falls out naturally.

## 🧩 Algorithm Walkthrough
1. **Identify the pattern: linear dynamic programming over a sequence.**  
   This is the canonical “pick or skip” DP. The right abstraction is not greedy selection, because a smaller current reward may unlock a larger future total. DP is appropriate because the problem has optimal substructure and overlapping prefix states.

2. **Define the state.**  
   Let `dp[i]` be the maximum reward obtainable from plots `0..i`.  
   Invariant: after computing `dp[i]`, it represents the optimal valid answer for that prefix.

3. **Establish base cases.**  
   - `dp[0] = plots[0]`
   - `dp[1] = max(plots[0], plots[1])`  
   These are correct because with one plot, you either take it; with two plots, you can take at most one.

4. **Derive the transition.**  
   For each `i >= 2`:
   - Skip plot `i` → reward is `dp[i-1]`
   - Harvest plot `i` → reward is `dp[i-2] + plots[i]`  
   Therefore: `dp[i] = max(dp[i-1], dp[i-2] + plots[i])`  
   This preserves the invariant because it exhausts all valid optimal endings.

5. **Optimize space.**  
   Since `dp[i]` depends only on `dp[i-1]` and `dp[i-2]`, keep two variables:
   - `prev2` = best up to `i-2`
   - `prev1` = best up to `i-1`  
   Update them as you scan left to right.

6. **Return the final prefix optimum.**  
   After processing all plots, `prev1` (or `dp[n-1]`) is the global optimum. The algorithm is linear, deterministic, and easy to verify against edge cases.

## 📊 Worked Example
Using `plots = [3, 2, 5, 10, 7]`:

| i | plots[i] | take = prev2 + plots[i] | skip = prev1 | current best |
|---|----------|--------------------------|--------------|--------------|
| 0 | 3        | —                        | —            | 3            |
| 1 | 2        | —                        | —            | 3            |
| 2 | 5        | 3 + 5 = 8                | 3            | 8            |
| 3 | 10       | 3 + 10 = 13              | 8            | 13           |
| 4 | 7        | 8 + 7 = 15               | 13           | 15           |

Trace with rolling variables:

1. Start: `prev2 = 3`, `prev1 = max(3, 2) = 3`
2. At `i = 2`: `current = max(3, 3 + 5) = 8` → update to `prev2 = 3`, `prev1 = 8`
3. At `i = 3`: `current = max(8, 3 + 10) = 13` → update to `prev2 = 8`, `prev1 = 13`
4. At `i = 4`: `current = max(13, 8 + 7) = 15`

Final answer: `15`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n` is the number of plots. The dominant operation is a single left-to-right pass, doing constant work per element. At `10^6` elements this is still operationally cheap in most runtimes; at `10^9`, linear time becomes throughput-bound and likely requires partitioning or offline processing, but the asymptotic shape remains optimal.

### Space Complexity
`O(1)` extra space with the rolling-variable optimization. The only additional storage is a few scalar variables holding prior DP states. A full DP array would use `O(n)` space, which may help debugging or path reconstruction but is unnecessary for computing only the maximum reward.

## 💡 Key Takeaways
- If each position offers a binary choice like “take or skip,” and taking one element blocks a neighboring element, suspect one-dimensional dynamic programming.
- If the optimal answer for a prefix can be expressed from the previous one or two prefixes, you likely have a rolling-state DP opportunity.
- The most common bug is misinitializing the first two states, especially for arrays of length `1` or `2`.
- Another frequent trap is updating rolling variables in the wrong order and accidentally using already-overwritten state.
- The transferable design insight is that many resource-conflict optimizations reduce to compact state transitions over ordered data, turning exponential search into predictable linear execution.

## 🚀 Variations & Further Practice
- **Circular plots variant:** first and last plots are also adjacent. The twist is splitting the problem into two linear runs: exclude the first plot or exclude the last.
- **Recover the chosen plots:** return the actual harvested indices, not just the total. The twist is storing predecessor decisions or reconstructing from a DP table.
- **Cooldown scheduling generalization:** selecting one item blocks the next `k` items. The twist is extending the recurrence from distance `2` to distance `k + 1`.