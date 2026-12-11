# Maximum Score From Picking a Protected Quadruple

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Dynamic Programming, Prefix Maximum

---

## 🗂 Problem Overview
Given an integer array `nums`, choose indices `a < b < c < d` with at least one unused element between each pair: `b-a >= 2`, `c-b >= 2`, `d-c >= 2`. The objective is to maximize `nums[a] - nums[b] + nums[c] - nums[d]`. Return the best score, or `-1` if no protected quadruple exists. The difficulty is not the arithmetic; it is combining alternating signs with spacing constraints under `n` up to `200000`, which rules out brute force and most quadratic approaches.

## 🌍 Engineering Impact
This pattern shows up in systems that optimize alternating gain/cost decisions under separation constraints: ad ranking with cooldown windows, trading or bidding strategies with mandatory spacing, streaming anomaly scoring across non-adjacent events, and compiler or query optimizers selecting phased transformations that cannot overlap. At production scale, the failure mode is usually not correctness but asymptotic collapse: a nested-search design works in tests, then saturates CPU or blows latency SLOs on large inputs. The useful abstraction is staged optimization: compress a multi-choice search into a small number of rolling best states, each representing the best achievable partial plan so far.

## 🔍 Problem Statement
You are given an integer array `nums` of length `n` where `1 <= n <= 200000` and `-10^9 <= nums[i] <= 10^9`.

Choose four indices `a, b, c, d` such that:

- `0 <= a < b < c < d < n`
- `b - a >= 2`
- `c - b >= 2`
- `d - c >= 2`

The score is:

`nums[a] - nums[b] + nums[c] - nums[d]`

Return the maximum possible score among all valid protected quadruples. If no such quadruple exists, return `-1`.

Examples:

- `nums = [8, -5, 7, -4, 9, -3, -2]` → `24`
- `nums = [5, 4, 3, 2, 1]` → `-1`

The key constraint is scale: `n = 200000` makes `O(n^4)` impossible and `O(n^2)` generally too slow. The solution must exploit both the alternating-sign expression and the fixed one-element gap requirement.

## 🪜 How to Solve This
1. Read the expression carefully → it is not four independent picks. It is a staged objective: first maximize `nums[a]`, then maximize `nums[a] - nums[b]`, then maximize `nums[a] - nums[b] + nums[c]`, then finish with `- nums[d]`.

2. Notice the spacing rule → every next choice can only depend on states built at least two indices earlier. That immediately suggests rolling dynamic programming rather than pairwise search.

3. Reframe the problem as four layers:
   - best first pick ending before `i`
   - best first two picks ending before `i`
   - best first three picks ending before `i`
   - best full quadruple ending at `i`

4. For each layer, when processing index `i`, only consult the previous layer at `i-2` or earlier. That enforces protection without extra bookkeeping.

5. Since each layer only needs the best value seen so far, prefix maxima are enough. No heap, no segment tree, no backtracking.

6. The result is a linear scan with four DP arrays or rolling states. The insight is that the combinatorial search collapses into constant-width state transitions because the expression has fixed structure and fixed pick count.

## 🧩 Algorithm Walkthrough
1. **Reject impossible inputs early.**  
   A protected quadruple needs at least 7 positions: indices like `0,2,4,6`. If `n < 7`, return `-1`. This is both correct and useful for avoiding invalid-state handling later.

2. **Define staged DP states.**  
   Use the dynamic programming + prefix maximum pattern:
   - `dp1[i]`: best value of `nums[a]` with `a <= i`
   - `dp2[i]`: best value of `nums[a] - nums[b]` with `b <= i`
   - `dp3[i]`: best value of `nums[a] - nums[b] + nums[c]` with `c <= i`
   - `dp4[i]`: best value of `nums[a] - nums[b] + nums[c] - nums[d]` with `d <= i`

   Each array stores the best achievable partial score up to index `i`.

3. **Maintain prefix maxima by carry-forward.**  
   For every `i`, initialize `dpX[i] = dpX[i-1]`. This means “best value seen so far if we do not use index `i` for this stage.” The invariant is that each `dpX[i]` is the optimal stage-`X` score using only indices `<= i`.

4. **Apply transitions with a two-index gap.**  
   When using `i` as:
   - `b`, candidate is `dp1[i-2] - nums[i]`
   - `c`, candidate is `dp2[i-2] + nums[i]`
   - `d`, candidate is `dp3[i-2] - nums[i]`

   The `i-2` dependency is the entire protection rule encoded directly into the recurrence.

5. **Build left to right.**  
   Set `dp1[i] = max(dp1[i-1], nums[i])`. Then compute later stages only when `i >= 2`. Because each stage reads only finalized prefix-optimal states, every transition is correct and no valid quadruple is missed.

6. **Return `dp4[n-1]`.**  
   If no full state was ever formed, it remains negative infinity; return `-1`. Otherwise return the maximum score. This abstraction is right because the problem is fixed-width staged selection under local spacing constraints, which is exactly what prefix-max DP compresses well.

## 📊 Worked Example
Take `nums = [8, -5, 7, -4, 9, -3, -2]`.

| i | nums[i] | dp1 (best `a`) | dp2 (best `a-b`) | dp3 (best `a-b+c`) | dp4 (best full) |
|---|---------|----------------|------------------|--------------------|-----------------|
| 0 | 8       | 8              | -inf             | -inf               | -inf            |
| 1 | -5      | 8              | -inf             | -inf               | -inf            |
| 2 | 7       | 8              | 1 = 8-7          | -inf               | -inf            |
| 3 | -4      | 8              | 12 = 8-(-4)      | -inf               | -inf            |
| 4 | 9       | 9              | 12               | 10 = 1+9           | -inf            |
| 5 | -3      | 9              | 12               | 21 = 12+(-3)       | 4 = 1-(-3)      |
| 6 | -2      | 9              | 12               | 21                 | 24 = 21-(-2)    |

Trace:
1. `dp1` tracks the best first pick so far.
2. `dp2` uses `dp1[i-2]`, so `b` is always protected from `a`.
3. `dp3` uses `dp2[i-2]`, enforcing the gap between `b` and `c`.
4. `dp4` uses `dp3[i-2]`, enforcing the final gap.
5. Final answer: `24`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index performs a constant amount of work: carry forward prior maxima and evaluate up to three transitions. That is viable at `10^6` scale and still operationally predictable. By contrast, `O(n^2)` becomes infeasible quickly, and `O(n^4)` is purely academic for these limits.

### Space Complexity
`O(n)` with four DP arrays storing prefix-optimal states. The space is owned entirely by those arrays. It can be reduced to `O(1)` by keeping only rolling values for the needed prior positions, but array-based DP is often clearer and less error-prone during implementation.

## 💡 Key Takeaways
- If the objective is an alternating-sign expression over a fixed number of ordered picks, think staged dynamic programming rather than combinatorial search.
- If the constraints say “leave at least one unused element between picks,” look for transitions from `i-2` or earlier; that usually collapses spacing logic into the recurrence.
- The minimum valid length is `7`, not `4`; forgetting the mandatory gaps leads to invalid early transitions and bogus answers.
- Use a true negative-infinity sentinel for unreachable states; initializing with `0` corrupts cases where all valid scores are negative.
- At scale, many “pick k constrained events” problems are really small-state streaming optimizations: encode partial plans, maintain prefix-optimal summaries, and avoid revisiting the search space.

## 🚀 Variations & Further Practice
- Generalize from 4 picks to `2k` alternating-sign picks with the same protection rule. The twist is turning the fixed four-stage DP into a reusable `k`-stage transition system.
- Replace the fixed one-element gap with an arbitrary minimum distance `g`. The recurrence stays similar, but every transition shifts from `i-2` to `i-(g+1)`.
- Allow online updates to `nums` and repeated max-score queries. The harder part is moving from one-pass DP to a segment-tree or composable-state design that can merge partial intervals efficiently.