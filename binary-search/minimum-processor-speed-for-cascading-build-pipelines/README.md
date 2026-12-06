# Minimum Processor Speed for Cascading Build Pipelines

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Array

---

## 🗂 Problem Overview
Given `buildUnits[]`, an upper bound of `k` contiguous pipeline stages, and a per-stage time budget `T`, find the smallest integer processor speed `s` such that the modules can be partitioned into at most `k` contiguous groups and every group finishes within `T` minutes. For a fixed speed, module `i` costs `ceil(buildUnits[i] / s)` minutes. The challenge is that feasibility depends on both integer rounding and contiguous partitioning, making brute-force search over speeds too expensive.

## 🌍 Engineering Impact
This pattern shows up in build orchestration, distributed ingestion pipelines, video transcoding batches, and log-processing DAGs where work must preserve order but can be split into bounded contiguous segments. The decision is rarely “can one worker finish?”; it is “what minimum capacity makes a partitioned schedule viable under an SLO?” Without a monotonic feasibility test plus binary search, capacity planning devolves into linear probing across huge parameter ranges, which is operationally useless when workloads are bursty, item sizes are skewed, and provisioning decisions must be fast enough to sit inside schedulers, autoscalers, or admission-control loops.

## 🔍 Problem Statement
You are given:

- `n` modules in fixed order, `1 <= n <= 200000`
- `buildUnits[i]`, where `1 <= buildUnits[i] <= 10^12`
- `k`, the maximum number of contiguous stages, where `1 <= k <= n`
- `T`, the maximum allowed time for any stage, where `1 <= T <= 10^18`

A processor speed `s` means one module `i` takes `ceil(buildUnits[i] / s)` minutes. Partition the array into at most `k` contiguous stages. The time of a stage is the sum of its module times, and the nightly build completes in the maximum stage time. Return the minimum integer `s` such that some valid partition has every stage time `<= T`. The answer is guaranteed to exist.

Examples:

- `buildUnits = [8,5,10,7], k = 2, T = 7` → `3`
- `buildUnits = [15,1,1,1,15], k = 3, T = 4` → `4`

The decisive constraint is the search space: speeds can range up to `10^12`, so checking every candidate is not viable.

## 🪜 How to Solve This
1. Read the objective carefully → we are not minimizing stage count or stage time directly; we are minimizing **speed** subject to a feasibility condition.
2. Ask whether feasibility changes monotonically with speed → yes. If speed `s` works, any larger speed also works because every `ceil(buildUnits[i] / s)` stays the same or decreases.
3. That monotonicity is the signal for **binary search on the answer**.
4. Now define the predicate: for a fixed `s`, can we split the modules into at most `k` contiguous stages so each stage sum is `<= T`?
5. Since all per-module times are positive, the best way to minimize the number of stages is greedy: scan left to right, keep adding modules to the current stage until the next one would exceed `T`, then start a new stage.
6. Why greedy works → delaying a split as long as possible can only reduce or preserve the number of stages; splitting earlier never helps.
7. So the full solution is: binary-search `s`, and inside each check run one linear greedy pass counting required stages.
8. That turns an impossible brute-force search into `O(n log U)`, where `U` is the speed search range.

## 🧩 Algorithm Walkthrough
1. **Search bounds**  
   Use **Binary Search on Answer**. The minimum speed is `1`. A safe upper bound is `max(buildUnits)`, because then every module takes exactly `1` minute, and the answer is guaranteed to exist. This bounds the search to a finite monotonic domain.

2. **Define per-module cost at speed `s`**  
   For each module, compute `time = ceil(buildUnits[i] / s)`, implemented as `(buildUnits[i] + s - 1) // s`. This preserves integer arithmetic and avoids floating-point error.

3. **Early infeasibility check per module**  
   If any single module has `time > T`, then no partition can work at this speed, because every stage containing that module already violates the budget. This is the strongest local failure condition.

4. **Greedy stage construction**  
   Scan left to right, accumulating module times into `currentStage`. If adding the next module would make `currentStage + time > T`, start a new stage and place the module there. Maintain the invariant: every closed stage is as full as possible without exceeding `T`.

5. **Count required stages**  
   This greedy pass yields the minimum number of contiguous stages needed for speed `s`. The invariant is crucial: any alternative that splits earlier cannot use fewer stages because all costs are positive.

6. **Feasibility predicate**  
   Speed `s` is feasible iff the greedy pass finishes with `stagesUsed <= k`. This predicate is monotonic in `s`, which is exactly what binary search requires.

7. **Binary search update**  
   If `s` is feasible, search left for a smaller speed. Otherwise, search right. Terminate when `lo == hi`; that value is the minimum feasible speed.

## 📊 Worked Example
Take `buildUnits = [8, 5, 10, 7]`, `k = 2`, `T = 7`.

Check `s = 3`:

| Module | Units | `ceil(units / 3)` | Current Stage Sum | Action | Stages Used |
|---|---:|---:|---:|---|---:|
| 0 | 8  | 3 | 3 | add to stage 1 | 1 |
| 1 | 5  | 2 | 5 | add to stage 1 | 1 |
| 2 | 10 | 4 | 5 | `5 + 4 > 7`, start stage 2 | 2 |
| 3 | 7  | 3 | 7 | add to stage 2 | 2 |

Result: 2 stages, so `s = 3` is feasible.

Check `s = 2`:

Per-module times are `[4, 3, 5, 4]`.

- Stage 1: `4 + 3 = 7`
- Next module is `5`, so stage 2 starts with `5`
- Last module is `4`, but `5 + 4 > 7`, forcing stage 3

Now 3 stages are required, which exceeds `k = 2`, so `s = 2` is infeasible. Therefore the minimum feasible speed is `3`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log M)`, where `M = max(buildUnits)`. Each binary-search step runs one linear greedy feasibility scan over `n` modules. With `n = 2e5` and `log2(1e12) ≈ 40`, this is comfortably practical; at `10^6` scale it remains fine, while linear probing across `10^9+` candidate speeds is obviously not.

### Space Complexity
`O(1)` auxiliary space beyond the input. The feasibility check keeps only running sums, stage count, and binary-search bounds. You could precompute nothing useful here; reducing space further is irrelevant unless the input itself is streamed, in which case the same logic still works online.

## 💡 Key Takeaways
- If the question asks for the **minimum integer capacity/rate** that makes a schedule possible, look for a monotonic feasibility predicate and binary-search the answer.
- If items must stay in order and groups are contiguous with a per-group cap, a left-to-right greedy packing pass is often the right feasibility checker.
- Use integer ceiling as `(x + s - 1) // s`; floating-point division here is unnecessary and risky at `10^12` to `10^18` scale.
- Be careful with the partition condition: the problem allows **at most** `k` stages, not exactly `k`; fewer stages are valid.
- In production capacity planning, the key move is separating optimization from validation: binary search chooses the control variable, while a cheap deterministic predicate models operational feasibility.

## 🚀 Variations & Further Practice
- Require **exactly `k` stages** instead of at most `k`; the feasibility logic changes because “fewer is fine” no longer holds without additional reasoning about splitting.
- Replace contiguous stages with arbitrary assignment to `k` workers; this becomes a different load-balancing problem where greedy-by-order is no longer correct.
- Optimize for the minimum possible **maximum stage time** given fixed speed `s`; this flips the searched dimension and becomes classic partition-DP or binary search on partition cost.