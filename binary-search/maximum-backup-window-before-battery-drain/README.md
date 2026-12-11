# Maximum Backup Window Before Battery Drain

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Prefix Sum, Sliding Window

---

## 🗂 Problem Overview
Given two arrays, `time` and `power`, each task consumes `time[i] * power[i]` battery units. You must choose a contiguous block of tasks and run them in order within a single battery budget `B`. The goal is to return the maximum feasible block length. The challenge is scale: with up to 200,000 tasks, checking every subarray is too slow, so the solution must exploit monotonicity and efficient range-sum evaluation.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need the longest feasible contiguous run under a hard resource budget: batch scheduling in storage appliances, stream processors enforcing memory or CPU envelopes, media transcoders packing jobs into thermal or power windows, and rate-limited API gateways grouping requests into bounded execution slices. At production scale, brute-force window enumeration collapses under latency and cost constraints. The binary-search-on-answer pattern matters because it converts an optimization problem into repeated feasibility checks, which is often the difference between an algorithm that works in staging and one that survives real traffic, large tenants, and tight SLOs.

## 🔍 Problem Statement
You are given `time[]`, `power[]`, and a battery capacity `B`. Define task energy as:

`energy[i] = time[i] * power[i]`

You must select a **contiguous** subarray and execute every task in that block fully, without reordering or recharging. For a window `[l..r]`, total energy is:

`sum(energy[k]) for l <= k <= r`

Return the largest integer `L` such that **at least one** contiguous subarray of length `L` has total energy at most `B`.

Constraints:
- `1 <= n == time.length == power.length <= 200000`
- `1 <= time[i], power[i] <= 100000`
- `1 <= B <= 10^18`

Examples:
- `time = [3,2,4,1], power = [5,2,3,4], B = 23` → energies `[15,4,12,4]` → answer `3`
- `time = [7,1,2,6,3], power = [1,8,2,1,3], B = 16` → energies `[7,8,4,6,9]` → answer `2`

The key constraint is `n = 200000`: quadratic subarray scanning is not viable.

## 🪜 How to Solve This
1. Read the objective carefully → we are not asked to return the window itself, only the **maximum feasible length**.
2. That phrasing is a signal for **binary search on the answer**: if some length `L` is feasible, then every smaller length is also feasible, because any valid window can be shortened.
3. So the problem reduces to: for a candidate length `L`, can we check whether **any** window of size `L` has total energy `<= B`?
4. Compute per-task energy once: `energy[i] = time[i] * power[i]`.
5. To test a fixed `L`, we need fast window sums. Two standard options work:
   - prefix sums for O(1) range queries, or
   - a sliding window that updates the current sum in O(1) per shift.
6. That makes each feasibility check O(n).
7. Binary search over `L` from `0` to `n`. Each midpoint asks one O(n) question.
8. Total cost becomes O(n log n), which is comfortably within bounds for 200k elements.

The core insight is separating optimization from validation.

## 🧩 Algorithm Walkthrough
1. **Precompute task energies**  
   Build `energy[i] = 1L * time[i] * power[i]`.  
   Why: the original two-array representation is irrelevant once energy per task is known.  
   Invariant: `energy[i]` exactly matches the battery cost of executing task `i`. Use 64-bit arithmetic because products can exceed 32-bit range.

2. **Build prefix sums**  
   Let `prefix[0] = 0`, and `prefix[i + 1] = prefix[i] + energy[i]`.  
   Why: any window sum `[l..r]` becomes `prefix[r + 1] - prefix[l]` in O(1).  
   Invariant: `prefix[k]` stores total energy of the first `k` tasks.

3. **Define a feasibility check for length `L`**  
   Scan all windows of size `L`. For each start `l`, compute  
   `windowSum = prefix[l + L] - prefix[l]`.  
   If any `windowSum <= B`, return true.  
   Why: the problem asks whether at least one contiguous block of that length fits.  
   Invariant: after scanning starts `0..i`, all windows in that range have been evaluated exactly once.

4. **Apply Binary Search on Answer**  
   Search `L` in `[0, n]`. If `feasible(mid)` is true, move right; otherwise move left.  
   Why: feasibility is monotonic. A valid length implies all shorter lengths are valid.  
   Pattern: **Binary Search on Monotonic Predicate** + **Prefix Sum**. This is the right abstraction because the expensive part is evaluating candidate sizes, not ordering data.

5. **Return the largest feasible `L`**  
   The binary search maintains the invariant that the left side is feasible and the right side beyond the boundary is infeasible.

## 📊 Worked Example
Use `time = [3,2,4,1]`, `power = [5,2,3,4]`, `B = 23`.

Energies: `[15, 4, 12, 4]`  
Prefix: `[0, 15, 19, 31, 35]`

Binary search trace:

| mid = L | Windows checked | Window sums | Feasible? |
|---|---|---|---|
| 2 | `[0..1]`, `[1..2]`, `[2..3]` | `19, 16, 16` | Yes |
| 3 | `[0..2]`, `[1..3]` | `31, 20` | Yes |
| 4 | `[0..3]` | `35` | No |

Reasoning:
1. `L = 2` works immediately because multiple windows are under budget.
2. Since `2` is feasible, search larger lengths.
3. `L = 3` also works because window `[1..3]` costs `20`.
4. Try `L = 4`; total cost is `35`, which exceeds `23`.
5. Largest feasible length is `3`.

This example also exposes why careful reading matters: one infeasible window does not invalidate the length if another window of the same size fits.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)`. Computing energies and prefix sums is `O(n)`. Each feasibility check scans all windows once, so it is `O(n)`, and binary search performs `O(log n)` such checks. At `10^6` elements this is still practical; at `10^9`, even linear scans become system-level operations rather than in-memory routines.

### Space Complexity
`O(n)` for the energy and/or prefix-sum arrays. The prefix array owns the extra space. It can be reduced to `O(1)` auxiliary space by using a pure sliding-window sum inside each feasibility check, but prefix sums often make correctness and debugging simpler.

## 💡 Key Takeaways
- If the question asks for the **maximum feasible length/value** and feasibility is monotonic, think binary search on the answer.
- If each candidate answer requires repeated contiguous-range aggregation, pair binary search with prefix sums or a sliding window.
- Use 64-bit arithmetic everywhere: `time[i] * power[i]` and cumulative sums can overflow 32-bit integers.
- Be precise about the predicate: a length is feasible if **any one** window of that length fits, not if all windows fit.
- At scale, converting optimization into a monotonic feasibility check is a reusable design move for schedulers, quota systems, and bounded-resource planners.

## 🚀 Variations & Further Practice
- Add online updates to `time[i]` or `power[i]` between queries; now feasibility checks need segment trees or Fenwick trees instead of static prefix sums.
- Change the cost model from additive `sum(energy)` to something like `max(power in window) * sum(time)`; the feasibility check then combines sliding windows with a monotonic deque.
- Ask for the number of feasible windows for each length, not just the maximum length; this shifts the problem from decision + search to full distribution analysis.