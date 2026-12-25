# Minimum Warmup Speed for Sequential 3D Print Jobs

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Math

---

## 🗂 Problem Overview
Given `layers[i]` and `deadline[i]` for sequential print jobs, find the minimum integer printer speed `s` such that every job finishes by its own deadline. Each job takes `2 * ceil(layers[i] / s)` minutes: one warmup phase and one printing phase, both speed-dependent. Jobs cannot overlap or reorder. The challenge is scale: up to `2e5` jobs and values up to `1e18`, which rules out linear search over speeds or any scheduling strategy more expensive than near-linear.

## 🌍 Engineering Impact
This pattern shows up anywhere throughput is tunable but completion guarantees are deadline-constrained and strictly ordered: CI/CD pipelines with per-stage startup overhead, streaming ETL jobs with batch initialization costs, GPU inference queues with model warmup, and manufacturing or robotics controllers with calibration before execution. At scale, guessing capacity or simulating every possible rate is operationally useless. Binary search over a monotonic feasibility function gives a decision-grade answer fast enough for admission control, autoscaling, and SLA validation. Without that framing, systems either overprovision blindly or miss deadlines under bursty, sequential workloads.

## 🔍 Problem Statement
You are given two arrays of length `n`:

- `layers[i]`: number of layers in job `i`
- `deadline[i]`: latest allowed completion time for job `i`, measured from time `0`

Jobs must run in the given order on a single printer. At integer speed `s >= 1`, a job with `w` layers requires:

- warmup time = `ceil(w / s)`
- printing time = `ceil(w / s)`

So total time contributed by job `i` is `2 * ceil(layers[i] / s)`. Let `T[i]` be cumulative elapsed time after finishing job `i`; we need `T[i] <= deadline[i]` for all `i`.

Return the minimum valid speed, or `-1` if impossible even at arbitrarily large speed.

**Constraints**
- `1 <= n <= 200000`
- `1 <= layers[i] <= 10^12`
- `1 <= deadline[i] <= 10^18`

**Examples**
- `layers = [8,5,10], deadline = [6,10,18]` → `3`
- `layers = [4,4,4], deadline = [1,100,100]` → `-1`

The key constraint is monotonicity under huge numeric bounds: feasibility improves as speed increases, which strongly suggests binary search on the answer.

## 🪜 How to Solve This
1. Read the timing formula → each job contributes `2 * ceil(layers[i] / s)` at speed `s`. Since jobs are sequential, total completion time is just a running sum.

2. Ask what changes when `s` increases → `ceil(layers[i] / s)` never increases, so every job’s duration stays the same or decreases. Therefore, if some speed works, every larger speed also works.

3. That monotonic yes/no property is the signal for **binary search on the answer**. We do not search schedules; the order is fixed. We only search capacity.

4. Define a feasibility check for a candidate speed `s` → scan jobs left to right, accumulate `time += 2 * ceil(layers[i] / s)`, and fail immediately if `time > deadline[i]`.

5. Handle impossibility first → even with infinite speed, each job still costs at least `2` minutes (`1` warmup + `1` print). So if cumulative minimum time `2, 4, 6, ...` already violates any deadline, return `-1`.

6. Find a safe upper bound → doubling (`1, 2, 4, 8, ...`) until feasibility becomes true avoids brittle math and works with large values.

7. Run binary search on that range to get the minimum feasible speed.

## 🧩 Algorithm Walkthrough
1. **Pre-check absolute impossibility.**  
   For job `i`, the theoretical minimum cumulative time is `2 * (i + 1)`, because `ceil(w / s) >= 1` for any finite positive `w` and integer `s`. If `2 * (i + 1) > deadline[i]` for any `i`, no speed can work. This establishes a hard lower bound independent of `layers`.

2. **Define the feasibility predicate `canFinish(s)`.**  
   This is the greedy simulation. Iterate jobs in order, compute  
   `jobTime = 2 * ((layers[i] + s - 1) // s)`,  
   add it to `elapsed`, and stop as soon as `elapsed > deadline[i]`.  
   The invariant is: after processing index `i`, `elapsed` equals the earliest possible completion time of job `i` at speed `s`, since there is no reordering or overlap.

3. **Use the monotonic pattern explicitly: Binary Search on Answer.**  
   If `canFinish(s)` is true, then `canFinish(s + 1)` is also true because every term `ceil(layers[i] / s)` is non-increasing in `s`. That makes the feasible region a suffix of positive integers.

4. **Find an upper bound by exponential search.**  
   Start with `hi = 1` and double until `canFinish(hi)` is true. This is robust under large constraints and avoids guessing a max speed.

5. **Binary search the first feasible speed.**  
   Maintain `[lo, hi]` where `lo` is infeasible and `hi` is feasible, or use the standard inclusive variant. At each midpoint, evaluate `canFinish(mid)` and shrink toward the first true value. Correctness follows from monotonicity and the maintained boundary invariant.

## 📊 Worked Example
Example: `layers = [8, 5, 10]`, `deadline = [6, 10, 18]`

Check `s = 3`:

| Job `i` | `layers[i]` | `ceil(layers[i]/3)` | Job Time `2*ceil(...)` | Cumulative Time | Deadline | Pass? |
|---|---:|---:|---:|---:|---:|---|
| 0 | 8  | 3 | 6 | 6  | 6  | Yes |
| 1 | 5  | 2 | 4 | 10 | 10 | Yes |
| 2 | 10 | 4 | 8 | 18 | 18 | Yes |

Now check `s = 2`:

- Job 0: `2 * ceil(8/2) = 8`, cumulative `8` > deadline `6` → fail immediately.

Binary search interpretation:
- `s = 2` is infeasible
- `s = 3` is feasible
- because feasibility is monotonic, the minimum valid speed is `3`

This is exactly why the O(n) simulation is enough inside a logarithmic search over speeds.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log S)`, where `S` is the minimum feasible speed’s search range width, typically bounded via exponential search then binary search. Each feasibility check is a single pass over `n` jobs. At `10^6` elements, this remains practical; at `10^9`, even one scan is too expensive, so the bottleneck is input size, not the search strategy.

### Space Complexity
`O(1)` auxiliary space beyond the input arrays. The algorithm stores only running totals and binary-search bounds. This cannot be meaningfully reduced further; the only trade-off is whether inputs are streamed or materialized, but the core check itself is constant-space.

## 💡 Key Takeaways
- If the question asks for a **minimum rate/capacity/threshold** and “works at `x`” implies “works at any larger `x`,” think binary search on the answer immediately.
- When order is fixed and overlap is forbidden, feasibility often collapses to a single left-to-right greedy simulation rather than a scheduling problem.
- Do not forget the **infinite-speed lower bound**: each job still costs `2` minutes, so some instances are impossible before you ever binary-search.
- Use integer ceiling safely as `(w + s - 1) // s`; floating-point division here is unnecessary and risky under `1e12`/`1e18` scale.
- In production systems, monotonic feasibility checks are valuable because they turn expensive capacity planning into a deterministic decision procedure with predictable runtime.

## 🚀 Variations & Further Practice
- Allow jobs to be reordered before execution. The twist is that feasibility may now depend on sorting strategy, and the problem shifts toward deadline scheduling rather than pure binary search.
- Make warmup depend on the previous job or on speed changes, e.g. `warmup = ceil(abs(w_i - w_{i-1}) / s)`. The twist is that local costs become stateful, weakening the simple per-job additive structure.
- Add multiple identical printers and ask for the minimum shared speed. The twist is that the feasibility check becomes a parallel scheduling problem, not just a single cumulative scan.