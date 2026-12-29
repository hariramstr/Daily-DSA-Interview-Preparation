# Minimum Energy to Process Orders with Packaging Modes

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** Dynamic Programming, Array, State Transition

---

## 🗂 Problem Overview
Given two arrays `standard` and `reinforced`, choose one packaging mode for each order in sequence to minimize total energy. Processing order `i` costs either `standard[i]` or `reinforced[i]`, and changing modes between adjacent orders adds `switchCost`. Return the minimum total energy over all valid mode assignments. The non-trivial part is that each local choice affects the next one through transition cost, so greedy per-order selection fails.

## 🌍 Engineering Impact
This pattern shows up anywhere a sequential workload can run in one of a few operating modes, but changing modes has non-negligible cost: storage tier transitions, CPU power-state changes, compiler optimization passes, video transcoding profiles, and streaming pipeline execution modes. At scale, naive local optimization thrashes between modes and burns budget on transitions rather than useful work. Dynamic programming gives the right abstraction when decisions are order-dependent but state is small. It enables linear-time planning over very large sequences while preserving exact optimality, which matters when these decisions sit on hot paths or batch schedulers.

## 🔍 Problem Statement
You are given two integer arrays, `standard` and `reinforced`, both of length `n`, where `1 <= n <= 100000`. For each order `i`, you must choose exactly one packaging mode:

- `Standard`, costing `standard[i]`
- `Reinforced`, costing `reinforced[i]`

Orders must be processed in the original order. If consecutive orders use different modes, add `switchCost` once for that boundary. There is no switching cost before the first order.

Return the minimum total energy required to process all orders. Costs can be as large as `10^9`, so the result must be computed in 64-bit arithmetic.

Examples:

- `standard = [4, 2, 7]`, `reinforced = [3, 8, 2]`, `switchCost = 5` → `13`
- `standard = [6, 1, 6, 1]`, `reinforced = [2, 9, 2, 9]`, `switchCost = 3` → `14`

The key constraint is `n = 100000`: any exponential search or quadratic transition exploration is immediately ruled out.

## 🪜 How to Solve This
1. Read the problem → each order has only two choices, but the cost of choosing one depends on what was chosen for the previous order.
2. That dependency on the immediately previous decision is the signal for **dynamic programming on sequence state**.
3. Ask: what information from the past actually matters? Not the full history — only whether the previous order ended in `Standard` or `Reinforced`.
4. So define two running best costs:
   - minimum energy up to index `i` if order `i` uses `Standard`
   - minimum energy up to index `i` if order `i` uses `Reinforced`
5. For the next order, each state can be reached in two ways:
   - stay in the same mode, no switch cost
   - come from the other mode, pay `switchCost`
6. Take the cheaper of those two transitions for each mode.
7. Initialize from the first order directly, since there is no prior switch.
8. Iterate once through the arrays and keep only the previous two values.

Once you see “fixed order + small state + transition penalty,” this DP is the obvious fit.

## 🧩 Algorithm Walkthrough
1. **Identify the pattern: Dynamic Programming with State Transition.**  
   The sequence order is fixed, and each decision depends only on the previous mode. That makes this a classic constant-state DP rather than graph search or greedy optimization.

2. **Define the DP states.**  
   Let:
   - `dpS` = minimum total energy after processing the current order if the current order is packed in `Standard`
   - `dpR` = minimum total energy after processing the current order if the current order is packed in `Reinforced`  
   Invariant: after processing order `i`, these values are globally optimal among all valid assignments ending in the respective mode.

3. **Initialize the base case.**  
   For order `0`:
   - `dpS = standard[0]`
   - `dpR = reinforced[0]`  
   This is correct because there is no prior order, so no switch cost applies.

4. **Transition for each subsequent order `i`.**  
   Compute:
   - `nextS = min(dpS + standard[i], dpR + switchCost + standard[i])`
   - `nextR = min(dpR + reinforced[i], dpS + switchCost + reinforced[i])`  
   Each expression considers the only two valid predecessors: same mode or switched mode.

5. **Advance the rolling state.**  
   Set `dpS = nextS`, `dpR = nextR`.  
   This preserves the invariant while using `O(1)` extra space, since only the previous row is needed.

6. **Return the final answer.**  
   After the last order, the optimal total energy is `min(dpS, dpR)` because the final mode is unconstrained.

This abstraction is correct because the problem has optimal substructure and a Markov-style dependency on just the previous mode.

## 📊 Worked Example
Use `standard = [4, 2, 7]`, `reinforced = [3, 8, 2]`, `switchCost = 5`.

| i | standard[i] | reinforced[i] | dpS calculation | dpR calculation | dpS | dpR |
|---|---:|---:|---|---|---:|---:|
| 0 | 4 | 3 | base | base | 4 | 3 |
| 1 | 2 | 8 | `min(4+2, 3+5+2)` | `min(3+8, 4+5+8)` | 6 | 11 |
| 2 | 7 | 2 | `min(6+7, 11+5+7)` | `min(11+2, 6+5+2)` | 13 | 13 |

Trace:
1. After order `0`, best ending in Standard is `4`, Reinforced is `3`.
2. For order `1`, staying Standard is cheaper than switching from Reinforced, so `dpS = 6`.
3. For order `2`, ending in Reinforced costs `13`, either by staying Reinforced from `11` or switching from Standard `6 + 5 + 2 = 13`.
4. Final answer is `min(13, 13) = 13`.

## ⏱ Complexity Analysis

### Time Complexity
The algorithm runs in `O(n)` time because each order performs a constant amount of work: two min-comparisons and a few additions. That scales cleanly to `10^6` elements. At `10^9`, linear work is still too large in wall-clock terms, but asymptotically this is already optimal since every input element must be read.

### Space Complexity
The algorithm uses `O(1)` extra space. The only additional storage is two rolling DP values for the previous order and two temporaries for the next state. A full `O(n)` DP table is unnecessary unless you need to reconstruct the actual mode sequence.

## 💡 Key Takeaways
- If choices are made over a fixed sequence and each choice only interacts with the immediately previous one, think small-state dynamic programming.
- A transition penalty between adjacent decisions is a strong signal that the right state is “best cost ending in each possible previous mode.”
- Do not add `switchCost` for the first order; the transition cost applies only between consecutive orders.
- Use 64-bit integers throughout; with `n = 100000` and per-step costs up to `10^9`, 32-bit arithmetic will overflow.
- In production scheduling and execution planning, exact linear-time DP is often the right middle ground between brittle greedy heuristics and over-engineered global optimization.

## 🚀 Variations & Further Practice
- Extend to `k` packaging modes instead of two. The conceptual twist is that each state now transitions from `k` previous states, requiring either `O(nk^2)` DP or optimization of the transition structure.
- Add a limit on the number of allowed switches. This introduces another DP dimension for switch count and turns a constant-state problem into a budgeted state-space optimization.
- Require reconstruction of the chosen mode sequence, not just the minimum cost. Same recurrence, but now you must store parent decisions or recompute them carefully from saved state.