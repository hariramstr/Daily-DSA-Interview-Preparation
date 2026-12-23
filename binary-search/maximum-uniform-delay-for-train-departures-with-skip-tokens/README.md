# Maximum Uniform Delay for Train Departures with Skip Tokens

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Scheduling

---

## 🗂 Problem Overview
Given trains processed in fixed index order through a single shared tunnel, compute the smallest non-negative integer delay `D` such that, after adding `D` to every train’s deadline, at most `k` trains still finish late. A skipped train still consumes tunnel time and preserves ordering; the skip only forgives deadline failure. The non-trivial part is scale: `n` is up to `200000`, times are up to `10^18`, and reordering is forbidden.

## 🌍 Engineering Impact
This pattern shows up anywhere a fixed-capacity pipeline must absorb uniform slack while tolerating a bounded number of violations: batch schedulers, CI/CD execution queues, streaming operators with lateness budgets, warehouse picking lanes, and admission control in shared accelerators. The key architectural question is not “can I optimize each job independently,” but “what is the minimum global buffer that makes the whole ordered system viable?” Without exploiting monotonic feasibility, teams end up with repeated full simulations or ad hoc heuristics that collapse under large backlogs, long-tail durations, and 64-bit time domains.

## 🔍 Problem Statement
You are given three arrays of length `n`: `arrivals[i]`, `inspect[i]`, and `deadline[i]`, plus an integer `k`. Trains must be processed in the given index order through one inspection tunnel. Train `i` cannot start before `arrivals[i]`, takes `inspect[i]` time, and the next train starts only after the previous one finishes. If train `i` finishes at time `f`, it is on time when `f <= deadline[i] + D`, where `D` is the same integer delay applied to every train. You may forgive at most `k` late trains using skip tokens, but skipped trains still occupy the tunnel normally.

Return the minimum non-negative integer `D` that makes the schedule feasible.

Constraints: `1 <= n <= 200000`, `0 <= k <= n`, and all time values are in `[0, 10^18]`.

Examples:
- `arrivals=[0,2,4], inspect=[3,2,1], deadline=[2,6,7], k=1` → `0`
- `arrivals=[5,5,20,21], inspect=[10,3,4,2], deadline=[12,14,25,26], k=1` → `3`

The deciding constraint is monotonicity over a huge answer space, which rules out linear search.

## 🪜 How to Solve This
1. Simulate the tunnel once mentally → the processing order is fixed, so there is no scheduling choice to optimize. Start time is always `max(current_finish, arrivals[i])`, then finish is `start + inspect[i]`.

2. Ask what `D` changes → only whether each already-determined finish time counts as late. The tunnel timeline itself does **not** depend on `D` or on which trains are skipped.

3. Reframe feasibility for a fixed `D` → count how many trains satisfy `finish[i] > deadline[i] + D`. If that count is `<= k`, then `D` works.

4. Notice monotonicity → if some `D` is feasible, any larger `D` is also feasible because every delayed deadline only moves right.

5. Monotone predicate over integer answer space → binary search is the obvious tool.

6. Make the check linear → either precompute all finish times once, or compute them during each check. Since the schedule is independent of `D`, precomputing is cleaner and avoids repeated max/add work.

7. Search the minimum feasible `D` over `[0, high]`, where `high` is any safe upper bound, e.g. `max(0, max(finish[i] - deadline[i]))`.

## 🧩 Algorithm Walkthrough
1. **Build the fixed schedule.**  
   Iterate from `0` to `n-1` with `curFinish`. For each train, `start = max(curFinish, arrivals[i])`, `finish[i] = start + inspect[i]`, then update `curFinish = finish[i]`.  
   **Invariant:** after processing index `i`, `curFinish` is the earliest possible completion time of train `i` under the required order.

2. **Convert schedule to lateness requirements.**  
   For each train, the minimum delay needed to make it on time is `need[i] = max(0, finish[i] - deadline[i])`.  
   A train is late under delay `D` exactly when `need[i] > D`.  
   **Why this is correct:** `finish[i] <= deadline[i] + D` is equivalent to `finish[i] - deadline[i] <= D`.

3. **Define the monotone predicate.**  
   `feasible(D)` returns true if the number of indices with `need[i] > D` is at most `k`.  
   **Invariant:** skip tokens are used optimally by assigning them to any late trains; only the count matters.

4. **Apply Binary Search on Answer.**  
   Search the smallest `D` such that `feasible(D)` is true. Use `lo = 0`, `hi = max(need)`. If all `need[i] = 0`, answer is `0`.  
   **Pattern:** *Binary Search on Monotone Predicate*. This is the right abstraction because feasibility transitions once from false to true as `D` increases.

5. **Why Greedy is enough inside the check.**  
   There is no combinatorial choice in the schedule and no benefit in deciding skips early. Since skipped trains still consume time, skips do not alter future state. The feasibility check reduces to counting violations, not selecting a subset that changes execution.

## 📊 Worked Example
Use `arrivals=[5,5,20,21]`, `inspect=[10,3,4,2]`, `deadline=[12,14,25,26]`, `k=1`.

| i | arrival | inspect | start | finish | deadline | need = max(0, finish-deadline) |
|---|---------|---------|-------|--------|----------|--------------------------------|
| 0 | 5 | 10 | 5  | 15 | 12 | 3 |
| 1 | 5 | 3  | 15 | 18 | 14 | 4 |
| 2 | 20| 4  | 20 | 24 | 25 | 0 |
| 3 | 21| 2  | 24 | 26 | 26 | 0 |

Now test delays:

- `D=2` → late trains are those with `need > 2`: trains `0,1` → `2` late > `k`, infeasible.
- `D=3` → late trains with `need > 3`: only train `1` → `1` late, feasible.
- Since feasibility is monotone, the minimum feasible delay is `3`.

This example also shows why skips do not affect timing: train `0` being skipped does not change train `1`’s start time.

## ⏱ Complexity Analysis
### Time Complexity
Precomputing finish times is `O(n)`. Each feasibility check is `O(n)` if done by scanning `need`, and binary search performs `O(log U)` checks where `U` is the answer range, at most about 61 for 64-bit integers. Total complexity is `O(n log U)`, which is practical at `2e5` and still predictable at million-scale inputs.

### Space Complexity
`O(n)` if you store `finish` or `need`. The dominant structure is the per-train derived array. It can be reduced to `O(1)` extra space by recomputing counts during checks, but that trades memory for repeated schedule simulation and less transparent code.

## 💡 Key Takeaways
- If the schedule is fixed and the question asks for the minimum global threshold making a predicate true, look for binary search on the answer.
- When increasing the answer can only turn failures into successes, you have a monotone feasibility boundary and should stop thinking in terms of exhaustive search.
- Do not let skip tokens mislead you into subset optimization; here they forgive violations but do not change execution order or tunnel occupancy.
- Use 64-bit or wider arithmetic carefully: `max(curFinish, arrivals[i]) + inspect[i]` and `deadline[i] + D` can exceed 32-bit ranges immediately.
- In production schedulers, separate immutable pipeline dynamics from policy thresholds; once the timeline is fixed, many “optimization” problems collapse into counting against a monotone budget.

## 🚀 Variations & Further Practice
- Allow reordering of trains to minimize the required delay with at most `k` skips. The twist is that the schedule is no longer fixed, so the problem shifts toward deadline scheduling and becomes substantially harder.
- Replace uniform delay `D` with a total slack budget distributed arbitrarily across trains. The monotone scalar answer disappears, and the problem becomes a resource-allocation feasibility problem.
- Let skipping a train remove its tunnel occupancy entirely. Now skip decisions affect downstream start times, so the feasibility check is no longer a simple count and typically requires DP or more complex greedy structure.