# Minimum Energy to Read Consecutive Chapters

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, 1d-dp

---

## 🗂 Problem Overview
Given an array `energy`, where `energy[i]` is the cost to land on chapter `i`, compute the minimum total energy required to reach the last chapter. From any position, you can move forward by 1 or 2 chapters, and you may start at chapter `0` or `1`. The challenge is that the cheapest path to the end is not determined by local choices; each chapter depends on the optimal cost to reach one of the previous two chapters.

## 🌍 Engineering Impact
This pattern shows up anywhere a system advances through ordered states with bounded transition options and additive cost: streaming pipelines choosing the cheapest recovery path, workflow engines minimizing retry or compensation cost, packet routing across constrained hops, and media players selecting buffered segments under latency penalties. At small scale, brute force or recursive exploration looks acceptable; at production scale, it explodes into redundant recomputation and unstable latency. One-dimensional dynamic programming turns an exponential search space into a linear pass, which is exactly the difference between a toy solution and something safe to embed in hot paths, schedulers, or real-time decision loops.

## 🔍 Problem Statement
You are given an integer array `energy` with `2 <= energy.length <= 1000` and `0 <= energy[i] <= 1000`. Each value represents the energy cost paid when you land on that chapter. Your goal is to reach the last chapter with minimum total cost.

You may begin at chapter `0` or chapter `1`. After that, to land on chapter `i`, you must come from either `i - 1` or `i - 2`. You pay for every chapter you land on, including the final one.

Return the minimum total energy required to land on the last chapter.

Examples:

- `energy = [3, 2, 4, 1, 5]` → `8`  
  Path: `1 -> 3 -> 4`, cost `2 + 1 + 5 = 8`

- `energy = [1, 100, 1, 1, 100, 1]` → `4`  
  Path: `0 -> 2 -> 3 -> 5`, cost `1 + 1 + 1 + 1 = 4`

The key constraint is the dependency on only the previous two states, which makes this a textbook 1D dynamic programming problem.

## 🪜 How to Solve This
1. Read the transition rule → to reach chapter `i`, you can only come from `i - 1` or `i - 2`. That immediately suggests each answer depends on a very small fixed window of prior answers.

2. Define the subproblem → let `dp[i]` be the minimum energy needed to land on chapter `i`. Once that is defined, the final answer is simply `dp[n - 1]`.

3. Derive the recurrence → if you land on `i`, you must pay `energy[i]`, plus the cheaper of the two valid previous paths:  
   `dp[i] = energy[i] + min(dp[i - 1], dp[i - 2])`.

4. Handle the start carefully → you are allowed to start on chapter `0` or `1`, so:
   - `dp[0] = energy[0]`
   - `dp[1] = energy[1]`

5. Fill left to right → every state depends only on already-computed states, so one forward pass is enough.

6. Notice the optimization → because each state uses only the previous two values, the full array is optional. That is the standard signal for reducing DP space from `O(n)` to `O(1)`.

## 🧩 Algorithm Walkthrough
1. **Recognize the pattern: 1D Dynamic Programming.**  
   This is the right abstraction because the problem asks for an optimal value over a linear sequence, and each position depends on a constant number of earlier positions. There is no need for backtracking, graph search, or greedy heuristics.

2. **Define the state.**  
   Let `dp[i]` represent the minimum energy required to land on chapter `i`. This state is sufficient because once you know the cheapest cost to reach prior chapters, no additional history matters.

3. **Initialize base cases.**  
   Set `dp[0] = energy[0]` and `dp[1] = energy[1]`. This is correct because the problem explicitly allows starting on either chapter, so landing there costs only that chapter’s energy.  
   **Invariant:** after initialization, `dp[k]` is correct for `k in {0, 1}`.

4. **Apply the recurrence for each later chapter.**  
   For `i` from `2` to `n - 1`, compute:  
   `dp[i] = energy[i] + min(dp[i - 1], dp[i - 2])`  
   This is correct because every valid path into `i` must come from exactly one of those two chapters, and choosing the cheaper predecessor preserves optimality.  
   **Invariant:** after processing index `i`, `dp[0..i]` all store optimal costs.

5. **Return the final state.**  
   The answer is `dp[n - 1]`, since the objective is specifically to land on the last chapter.

6. **Optional space optimization.**  
   Replace the `dp` array with two rolling variables holding the previous two optimal costs. The recurrence still works because no older state is ever read again.

## 📊 Worked Example
Use `energy = [1, 100, 1, 1, 100, 1]`.

| i | energy[i] | dp[i-2] | dp[i-1] | dp[i] = energy[i] + min(...) |
|---|-----------|---------|---------|-------------------------------|
| 0 | 1         | -       | -       | 1                             |
| 1 | 100       | -       | -       | 100                           |
| 2 | 1         | 1       | 100     | 2                             |
| 3 | 1         | 100     | 2       | 3                             |
| 4 | 100       | 2       | 3       | 102                           |
| 5 | 1         | 3       | 102     | 4                             |

Trace:

1. Start with `dp[0] = 1`, `dp[1] = 100`.
2. Chapter `2` is cheapest via chapter `0`: `1 + 1 = 2`.
3. Chapter `3` is cheapest via chapter `2`: `1 + 2 = 3`.
4. Chapter `4` is expensive regardless, so `100 + min(2, 3) = 102`.
5. Chapter `5` is cheapest via chapter `3`: `1 + min(3, 102) = 4`.

Final answer: `4`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in `O(n)` time because it processes each chapter once and performs only constant-time work per index: one `min` and one addition. At `10^6` elements this is still practical in most runtimes; at `10^9`, even linear scans become throughput-bound and require different system-level assumptions.

### Space Complexity
The straightforward DP array uses `O(n)` space to store the minimum cost for every chapter. This can be reduced to `O(1)` because only the previous two states are needed. The trade-off is losing the full DP table, which can matter for debugging or path reconstruction.

## 💡 Key Takeaways
- If a problem asks for a minimum or maximum over a linear sequence and each state depends only on the previous one or two positions, think 1D dynamic programming immediately.
- “You can reach index `i` from `i - 1` or `i - 2`” is a strong pattern-recognition signal that the recurrence will be local and left-to-right.
- The base cases are not `min(energy[0], energy[1])`; they are separately `dp[0] = energy[0]` and `dp[1] = energy[1]` because both are valid starting points.
- Do not accidentally model this like “cost to go beyond the array” as in stair problems; here the requirement is to land exactly on the last chapter and pay its cost.
- At scale, bounded-dependency state transitions are opportunities to collapse exponential search into deterministic linear passes with predictable latency and memory use.

## 🚀 Variations & Further Practice
- Allow jumps of up to `k` chapters instead of exactly 1 or 2; the twist is that each state now depends on a sliding window of prior states, which changes both recurrence design and optimization strategy.
- Return not just the minimum energy but also the actual chapter path; the twist is path reconstruction, which requires predecessor tracking or reverse recovery from stored state.
- Introduce blocked chapters or negative/variable transition penalties; the twist is handling unreachable states or separating node cost from edge cost while preserving correctness.