# Minimum Cooldown Gap for Factory Machine Repairs

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Array

---

## 🗂 Problem Overview
Given a sorted array of machine positions, choose exactly `k` machines so that the minimum distance between any two chosen machines is as large as possible. Return that maximum feasible integer gap. The challenge is not selecting a subset directly, but recognizing that feasibility for a candidate gap is monotonic: if gap `d` works, every smaller gap also works. That turns a combinatorial optimization problem into binary search over the answer.

## 🌍 Engineering Impact
This pattern shows up whenever systems need to maximize separation under hard capacity constraints: placing replicas across failure domains, spacing maintenance windows in fleet schedulers, selecting sampling points in telemetry pipelines, or assigning jobs to reduce thermal or power contention in datacenters. At scale, brute-force subset search collapses immediately; you need a decision procedure with monotonic behavior and an optimization loop around it. The combination of greedy feasibility plus binary search is what makes these problems operationally tractable, predictable under large input sizes, and easy to reason about in latency-sensitive services.

## 🔍 Problem Statement
You are given `n` machine positions along a line in strictly increasing order: `positions[i]`. You must choose exactly `k` machines for repair such that every pair of chosen machines is at least `d` units apart, for some integer `d`. The goal is to maximize `d` and return the largest feasible value.

Constraints:
- `2 <= n <= 200000`
- `2 <= k <= n`
- `0 <= positions[i] <= 10^18`
- `positions` is sorted and strictly increasing
- Answer fits in signed 64-bit integer

Examples:
- `positions = [1, 2, 8, 12, 17], k = 3` → `7`
- `positions = [0, 4, 7, 10, 14, 20], k = 4` → `4`

The decisive constraint is input size: `n` is large and coordinates are huge, so enumerating subsets or using quadratic checks is not viable. The intended solution is `O(n log R)`, where `R = positions[n-1] - positions[0]`.

## 🪜 How to Solve This
1. Read the objective carefully → we are maximizing a minimum gap, which usually suggests “search on the answer” rather than constructing the optimal subset directly.

2. Ask the decision version first → for a fixed gap `d`, can we choose `k` machines so every chosen machine is at least `d` away from the previous one?

3. Notice the array is already sorted → if we want to maximize how many machines fit under a required gap, the best local choice is always to take the earliest possible machine, then keep taking the next machine that is at least `d` away.

4. That greedy check is linear → scan left to right, count how many machines can be selected.

5. Observe monotonicity → if gap `d` is feasible, then any smaller gap is also feasible. If `d` is infeasible, any larger gap is also infeasible.

6. Monotonic feasibility + bounded integer answer space → binary search over `d` from `0` to `positions[n-1] - positions[0]`.

7. Keep the largest feasible midpoint → this yields the maximum minimum gap without exploring subsets.

## 🧩 Algorithm Walkthrough
1. **Define the search space.**  
   The minimum gap cannot be negative, and the largest possible gap is the distance between the first and last machine. So search `d` in `[0, positions[n-1] - positions[0]]`. This is the classic **Binary Search on Answer** pattern.

2. **Implement a feasibility check `canPlace(d)`.**  
   Start by selecting the first machine. Then scan left to right and greedily select the next machine whose position is at least `d` away from the last selected one. Maintain the invariant: after processing index `i`, the chosen set is the earliest possible feasible set of that size.

3. **Why the greedy check is correct.**  
   Choosing an earlier valid machine never hurts future choices; it leaves at least as much room as choosing a later one. So this greedy strategy maximizes the number of machines selectable for a fixed `d`.

4. **Use monotonicity.**  
   If `canPlace(d)` returns true, then every smaller gap is also feasible. If it returns false, every larger gap is impossible. This gives the sorted true/false boundary required for binary search.

5. **Binary search for the last true value.**  
   Compute `mid`, run `canPlace(mid)`, and move:
   - feasible → record `mid`, search right
   - infeasible → search left

6. **Return the best feasible gap.**  
   The final answer is the maximum `d` for which the greedy feasibility check succeeds.

## 📊 Worked Example
Example: `positions = [1, 2, 8, 12, 17], k = 3`

Binary search over `d` in `[0, 16]`.

| mid | Greedy picks                  | count | feasible? |
|-----|-------------------------------|-------|-----------|
| 8   | 1, 12                         | 2     | No        |
| 3   | 1, 8, 12, 17                  | 4     | Yes       |
| 5   | 1, 8, 17                      | 3     | Yes       |
| 6   | 1, 8, 17                      | 3     | Yes       |
| 7   | 1, 8, 17                      | 3     | Yes       |

Trace:
1. `d = 8` fails because after choosing `1` and `12`, no third machine is far enough.
2. `d = 3, 5, 6` all succeed.
3. `d = 7` also succeeds with picks `1, 8, 17`.
4. Since `8` fails and `7` succeeds, the maximum feasible minimum gap is `7`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log R)`, where `R = positions[n-1] - positions[0]`. Each binary-search step runs one linear greedy scan over `n` positions, and there are `O(log R)` candidate gaps to test. This remains practical for `n = 2e5`; by contrast, quadratic or subset-based approaches fail long before `10^6`, and are irrelevant at `10^9` scale.

### Space Complexity
`O(1)` auxiliary space. The algorithm uses a few counters and index/value trackers; the input array dominates storage. Space cannot be meaningfully reduced below constant without changing the input representation, and doing so offers no algorithmic benefit here.

## 💡 Key Takeaways
- If a problem asks to maximize a minimum threshold and feasibility becomes easier as the threshold decreases, think binary search on the answer.
- If the data is sorted and the decision check is “pick as many as possible under spacing constraints,” greedy left-to-right selection is a strong signal.
- Be precise about the binary-search variant: this is a “find the last feasible value” problem, not just “find any match.”
- Use 64-bit arithmetic for distances and midpoint calculations; positions can be up to `10^18`, so `int` is unsafe.
- The production-grade insight is to separate optimization from feasibility: once you can prove a monotone decision check, large search spaces become manageable.

## 🚀 Variations & Further Practice
- Allow machine positions to be unsorted in the input. The core idea survives, but preprocessing with sort changes the full complexity profile and becomes part of the correctness story.
- Replace “choose exactly `k` machines” with “minimize the number of machines needed to achieve gap `d` across a coverage target.” The monotonic dimension changes, and the greedy proof must be reworked.
- Extend from 1D positions to 2D facility placement or graph distances. The feasibility check is no longer a simple linear scan, so the same binary-search shell requires a much harder inner decision procedure.