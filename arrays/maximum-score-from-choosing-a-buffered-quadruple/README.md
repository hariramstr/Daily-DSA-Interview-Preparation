# Maximum Score From Choosing a Buffered Quadruple

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Dynamic Programming, Prefix Maximum

---

## 🗂 Problem Overview
Given an integer array `nums`, choose indices `a < b < c < d` such that each adjacent pair is separated by at least one unused element: `b-a >= 2`, `c-b >= 2`, `d-c >= 2`. The objective is to maximize `nums[a] - nums[b] + nums[c] - nums[d]`. Return that maximum score, or `-1` if no valid quadruple exists. The difficulty is not the formula but the spacing constraint combined with `n` up to `200000`, which rules out any cubic or quadratic enumeration.

## 🌍 Engineering Impact
This pattern shows up whenever a system must optimize a staged decision sequence under separation or cooldown constraints. Examples include trading strategy backtests with mandatory hold periods, streaming pipelines that cannot reuse adjacent windows, ad-serving or ranking systems enforcing diversity gaps, and schedulers selecting profitable actions with recovery intervals. At scale, brute-force search collapses under combinatorial growth and cache-unfriendly scans. The production-grade move is to convert “best prior choice under constraints” into rolling prefix state. That enables single-pass composition, predictable memory use, and latency that stays linear even as datasets move into the millions.

## 🔍 Problem Statement
You are given an integer array `nums` of length `n` where `1 <= n <= 200000` and `-10^9 <= nums[i] <= 10^9`.

A **buffered quadruple** is a choice of indices `(a, b, c, d)` satisfying:

- `a < b < c < d`
- `b - a >= 2`
- `c - b >= 2`
- `d - c >= 2`

Its score is:

`nums[a] - nums[b] + nums[c] - nums[d]`

Return the maximum score over all valid buffered quadruples. If no such quadruple exists, return `-1`.

Examples:

- `nums = [8, 1, 7, 2, 9, 3, 4]` → `11`
- `nums = [5, -2, 4, -1, 6, -3, 2, -5]` → `18`

The key constraint is `n = 200000`: any solution that explicitly tries many `(a, b, c, d)` combinations will time out. The algorithm must reuse previously computed best states.

## 🪜 How to Solve This
1. Start from the expression itself: `nums[a] - nums[b] + nums[c] - nums[d]`. It is a four-stage decision, not a generic subset problem.

2. Notice the spacing rule only affects how far back each earlier index may come from. For a fixed `d`, we need the best valid `(a, b, c)` ending at some `c <= d-2`.

3. That suggests dynamic programming over **stages**:
   - best value of `nums[a]`
   - best value of `nums[a] - nums[b]`
   - best value of `nums[a] - nums[b] + nums[c]`
   - final value after subtracting `nums[d]`

4. The gap constraint means each stage can only consume state from index `i-2` or earlier. So while scanning left to right, every position updates the next stage using a prefix maximum from two steps back.

5. Once you see “maximize an alternating expression with ordered indices and minimum gaps,” the right mental model is: **prefix-best DP with delayed transitions**.

6. This turns an exponential-looking search into a constant-number-of-arrays linear pass.

## 🧩 Algorithm Walkthrough
1. **Reject impossible inputs early.**  
   A buffered quadruple needs at least 7 elements: the smallest valid pattern is indices `(0, 2, 4, 6)`. If `n < 7`, return `-1`.

2. **Model the problem as staged DP.**  
   Define four arrays:
   - `dp1[i]`: best value of `nums[a]` with `a <= i`
   - `dp2[i]`: best value of `nums[a] - nums[b]` with `b <= i`
   - `dp3[i]`: best value of `nums[a] - nums[b] + nums[c]` with `c <= i`
   - `dp4[i]`: best value of `nums[a] - nums[b] + nums[c] - nums[d]` with `d <= i`

   This is a **Dynamic Programming + Prefix Maximum** pattern.

3. **Maintain prefix-optimal states.**  
   `dp1[i] = max(dp1[i-1], nums[i])`.  
   This invariant means `dp1[i]` always stores the best possible first pick up to index `i`.

4. **Enforce the buffer via delayed transitions.**  
   To form a valid `b = i`, `a` must be at most `i-2`, so:
   `dp2[i] = max(dp2[i-1], dp1[i-2] - nums[i])`.  
   Similarly:
   - `dp3[i] = max(dp3[i-1], dp2[i-2] + nums[i])`
   - `dp4[i] = max(dp4[i-1], dp3[i-2] - nums[i])`

5. **Why this is correct.**  
   Each transition only extends a state whose last chosen index is at least two positions earlier, so every constructed tuple is valid. Taking the max with the previous prefix value preserves the best solution ending anywhere up to `i`.

6. **Return the final answer.**  
   `dp4[n-1]` is the best valid quadruple score over the entire array. If it was never formed, return `-1`.

## 📊 Worked Example
Use `nums = [5, -2, 4, -1, 6, -3, 2, -5]`.

| i | nums[i] | dp1 (best `a`) | dp2 (best `a-b`) | dp3 (best `a-b+c`) | dp4 (best final) |
|---|---------|----------------|------------------|--------------------|------------------|
| 0 | 5  | 5 | - | - | - |
| 1 | -2 | 5 | - | - | - |
| 2 | 4  | 5 | 1  | - | - |
| 3 | -1 | 5 | 6  | - | - |
| 4 | 6  | 6 | 6  | 7  | - |
| 5 | -3 | 6 | 8  | 12 | - |
| 6 | 2  | 6 | 8  | 12 | 5  |
| 7 | -5 | 6 | 11 | 13 | 18 |

Trace:
1. By `i=3`, best `a-b` is `5 - (-1) = 6`.
2. By `i=5`, best `a-b+c` becomes `6 + 6 = 12` or `8 + (-3) = 5`; keep `12`.
3. At `i=7`, subtracting `-5` from prior best `13` yields `18`.
4. That is the maximum valid buffered quadruple score.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in `O(n)` time because each index performs a constant amount of work: a few max comparisons and arithmetic updates across four DP states. This scales comfortably to `10^6` elements; at `10^9`, even linear scans become operationally expensive, but the asymptotic shape is still optimal.

### Space Complexity
The straightforward implementation uses `O(n)` space for four DP arrays. That space is owned entirely by prefix-state storage. It can be reduced to `O(1)` by keeping only rolling values and the needed `i-2` states, at the cost of slightly more careful update ordering.

## 💡 Key Takeaways
- If the objective is an alternating sum over ordered picks, think in terms of staged DP states rather than combinatorial enumeration.
- If each choice depends on “best prior value at least `k` positions back,” prefix maxima with delayed transitions are usually the right abstraction.
- The minimum valid length is easy to miss: with three required gaps, no solution exists unless `n >= 7`.
- The transition must read from `i-2`, not `i-1`; using the wrong offset silently admits invalid adjacent picks.
- The production lesson is to collapse multi-step optimization into composable prefix states so constraint enforcement stays local and runtime stays linear.

## 🚀 Variations & Further Practice
- Generalize from 4 picks to `2m` picks with alternating `+/-` signs and the same buffer rule; the twist is managing an arbitrary number of DP stages efficiently.
- Replace the fixed gap of 1 unused element with a parameter `k`; the conceptual change is that every transition must read from `i-(k+1)` instead of `i-2`.
- Ask for the maximum score and the actual indices, not just the value; the harder part is reconstructing choices while preserving compact state.