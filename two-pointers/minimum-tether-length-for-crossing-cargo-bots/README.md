# Minimum Tether Length for Crossing Cargo Bots

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Binary Search, Greedy

---

## 🗂 Problem Overview
Given two sorted arrays `a` and `b`, find the minimum integer tether length `L` such that at least `k` one-to-one pairs can be formed with `|a[i] - b[j]| <= L`. Each element may be used at most once. Return `-1` if `k` pairs are impossible even with unlimited `L`. The non-trivial part is scale: arrays are large enough that explicit matching or graph-based maximum matching is far too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere two ordered streams must be matched under a tolerance budget: event correlation in observability pipelines, timestamp alignment in market data feeds, nearest-feasible assignment in fulfillment systems, and SLA-aware pairing in schedulers. At production scale, the wrong abstraction usually means building an unnecessary bipartite graph, then paying quadratic or superlinear costs in memory and latency. The right approach exploits sorted inputs and monotonic feasibility: a cheap linear checker wrapped in binary search. That changes the problem from “optimize a matching” to “search the smallest acceptable threshold,” which is often the difference between batch-only and online-capable systems.

## 🔍 Problem Statement
You are given two non-decreasing integer arrays `a` and `b` representing bot positions along a corridor, and an integer `k`. A safe pair consists of one element from `a` and one from `b` such that their absolute difference is at most `L`, where `L` is the tether length. Each bot can participate in at most one pair.

Return the minimum integer `L` for which at least `k` disjoint safe pairs can be formed. If forming `k` pairs is impossible regardless of `L`, return `-1`.

Constraints:
- `1 <= a.length, b.length <= 2 * 10^5`
- `0 <= a[i], b[j] <= 10^9`
- Arrays are already sorted
- `1 <= k <= 2 * 10^5`

Examples:
- `a = [1, 4, 8, 10]`, `b = [2, 6, 9]`, `k = 3` → `2`
- `a = [0, 5, 11]`, `b = [3, 4]`, `k = 3` → `-1`

The decisive constraint is input size: the solution must be near `O((n + m) log V)`, not combinatorial matching.

## 🪜 How to Solve This
1. Start with feasibility, not construction → the problem asks for the *minimum* `L`, which is a strong signal for binary search on the answer.
2. Ask whether feasibility is monotonic → if `L` works, any larger tether also works, because every valid pair under `L` remains valid. That gives a clean search space.
3. Reduce the problem to: “for a fixed `L`, can I form at least `k` disjoint pairs?” → now we need the fastest possible checker.
4. Notice both arrays are sorted → that usually suggests a two-pointer greedy scan instead of dynamic programming or graph matching.
5. Greedy rule: match the earliest possible bots whenever feasible. If `a[i]` is too small for `b[j]`, advance `i`; if `b[j]` is too small for `a[i]`, advance `j`; if they are within `L`, pair them and advance both.
6. Why this works → consuming the earliest feasible pair never hurts future options, because later elements are no smaller and cannot create a better use for an already-matchable earliest element.
7. Add one early impossibility check: if `k > min(n, m)`, return `-1` immediately.

## 🧩 Algorithm Walkthrough
1. **Reject impossible cardinality upfront.**  
   If `k > min(a.length, b.length)`, return `-1`. Even with infinite tether length, one-to-one matching caps the answer at the smaller array size.

2. **Define the search space for `L`.**  
   The minimum possible `L` is `0`. A safe upper bound is `max(max(a), max(b)) - min(min(a), min(b))`, which covers the largest possible coordinate gap. We binary search this integer range.

3. **Build a feasibility checker using the Two Pointers + Greedy pattern.**  
   For a candidate `L`, scan `a` and `b` with indices `i` and `j`. Maintain the invariant that all elements before `i` and `j` are already either matched or proven unusable for any earlier counterpart.

4. **Advance based on relative position.**  
   - If `a[i] < b[j] - L`, then `a[i]` is too far left to match `b[j]` or any later `b`; advance `i`.
   - If `b[j] < a[i] - L`, then `b[j]` is too far left to match `a[i]` or any later `a`; advance `j`.
   - Otherwise, `|a[i] - b[j]| <= L`, so greedily match them, increment the pair count, and advance both pointers.

5. **Why the greedy match is correct.**  
   When the earliest unmatched elements are compatible, delaying that match cannot increase the total number of pairs. Any alternative uses one of those elements with a later counterpart, which only reduces flexibility for the remaining suffixes.

6. **Use monotonicity to binary search.**  
   If the checker forms at least `k` pairs, try smaller `L`; otherwise try larger `L`. The first feasible `L` is the answer.

This is the right abstraction because sorted order turns matching from a general bipartite problem into a linear feasibility scan.

## 📊 Worked Example
Use `a = [1, 4, 8, 10]`, `b = [2, 6, 9]`, `k = 3`, and test `L = 2`.

| Step | `i` | `j` | `a[i]` | `b[j]` | Condition | Action | Pairs |
|---|---:|---:|---:|---:|---|---|---:|
| 1 | 0 | 0 | 1 | 2 | `|1-2| = 1 <= 2` | match, `i++`, `j++` | 1 |
| 2 | 1 | 1 | 4 | 6 | `|4-6| = 2 <= 2` | match, `i++`, `j++` | 2 |
| 3 | 2 | 2 | 8 | 9 | `|8-9| = 1 <= 2` | match, `i++`, `j++` | 3 |

We reached `3` pairs, so `L = 2` is feasible.

Now test `L = 1`:
- `(1,2)` matches.
- `4` and `6` differ by `2`, so `4` is too far left; advance `i`.
- `8` and `6` differ by `2`, so `6` is too far left; advance `j`.
- `(8,9)` matches.

Only `2` pairs are possible, so `L = 1` is infeasible. Therefore the minimum answer is `2`.

## ⏱ Complexity Analysis
### Time Complexity
Binary search runs over the coordinate range `V`, and each feasibility check is a single linear pass through both arrays. Total time is `O((n + m) log V)`. With `n, m ≈ 2 * 10^5`, this is comfortably practical; at `10^6` scale it remains viable, while quadratic matching does not.

### Space Complexity
`O(1)` auxiliary space beyond the input arrays. The checker uses only pointer indices and a counter. Space cannot be meaningfully reduced further unless input streaming constraints force external iteration, which complicates binary search because repeated passes are required.

## 💡 Key Takeaways
- If the problem asks for the minimum threshold that makes a condition possible, check for monotonic feasibility and consider binary search on the answer.
- If two inputs are already sorted and matching is one-to-one under a local compatibility rule, a greedy two-pointer scan is often the right first model.
- The feasibility check must use `<= L`, not `< L`; this boundary is the most common correctness bug.
- Be careful when discarding elements: advance `i` only when `a[i] < b[j] - L`, and advance `j` only when `b[j] < a[i] - L`.
- In production systems, exploiting order and monotonicity often converts an expensive global optimization problem into a cheap repeated feasibility test.

## 🚀 Variations & Further Practice
- Require exactly `k` pairs while minimizing the **maximum** and then the **sum** of pair distances; the second objective breaks the simple feasibility-only framing and pushes toward DP or min-cost matching.
- Allow bots to be inserted or removed online, with repeated minimum-`L` queries; the conceptual twist is maintaining matchability under updates rather than solving a static instance.
- Extend to pairing across multiple corridors or dimensions; once compatibility is no longer total-order-friendly, the two-pointer invariant disappears and the problem moves toward geometric matching or flow.