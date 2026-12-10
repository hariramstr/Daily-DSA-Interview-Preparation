# Minimum Battery Pack for Elevator Deliveries

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Greedy, Array

---

## 🗂 Problem Overview
Given an ordered delivery route `0 -> floors[0] -> floors[1] -> ...`, find the minimum integer battery capacity `B` such that the route can be split into contiguous trip segments, where each segment’s total travel distance is at most `B`. The robot may recharge only after completing a delivery, never mid-move. The challenge is choosing recharge boundaries optimally under large input sizes, which rules out brute-force partitioning.

## 🌍 Engineering Impact
This pattern shows up anywhere a sequential workload must be partitioned under a hard per-batch capacity limit: log shipping with bounded batch size, stream processing checkpoints, warehouse picking routes, CDN prefetch windows, and network transfer chunking. At scale, brute-force partition search explodes because boundary placement is combinatorial. The binary-search-plus-feasibility pattern turns “optimize a threshold” into repeated linear validation, which is operationally predictable and easy to reason about. Without it, systems either overprovision conservatively or pay high planning cost. With it, you get minimal safe capacity, stable latency envelopes, and a clean monotonic decision boundary.

## 🔍 Problem Statement
You are given an array `floors` of length `n` where deliveries must be completed in order. The robot starts at floor `0`. Moving from floor `x` to floor `y` costs `|x - y|` battery units. After any delivery, the robot may replace its battery with a fresh pack of the same capacity `B`, but it cannot recharge during travel between two floors.

The route is therefore a sequence of edge costs:
- `|0 - floors[0]|`
- `|floors[i] - floors[i-1]|` for `i >= 1`

You may partition this edge sequence into contiguous segments, each with total cost at most `B`. Return the minimum such `B`.

Constraints:
- `1 <= floors.length <= 200000`
- `0 <= floors[i] <= 1000000000`
- Answer fits in signed 64-bit integer

Examples:
- `floors = [5, 1, 7]` → output `9`
- `floors = [2, 4, 6, 3]` → output `6`

The key constraint is `n = 200000`: enough to require near-linear feasibility checks and eliminate exhaustive partition exploration.

## 🪜 How to Solve This
1. Read the problem → the route order is fixed, so there is no graph search or reordering optimization.
2. Notice the only decision is **where to recharge** → that means we are partitioning a fixed sequence into contiguous segments.
3. The objective is to minimize the **maximum segment sum** → classic “search the answer” territory.
4. Ask the key question: if a battery capacity `B` works, does any larger capacity also work? Yes. That monotonicity is exactly what binary search needs.
5. Now reduce the problem to a decision check: “Can I scan left to right and split the route so every segment sum stays `<= B`?”
6. For a fixed `B`, greedy is enough: keep extending the current segment while possible; when the next move would exceed `B`, recharge before that move and start a new segment.
7. Why greedy works: delaying a recharge never hurts feasibility because starting a new segment earlier only makes later segments longer or unchanged.
8. With a monotonic predicate and an `O(n)` check, binary search over `B` gives the minimum feasible capacity efficiently.

## 🧩 Algorithm Walkthrough
1. **Convert the route into move costs.**  
   Compute the travel distances between consecutive stops, starting from floor `0`. This gives a fixed array of positive or zero edge costs. The problem becomes: partition this array into contiguous groups minimizing the maximum group sum.

2. **Establish search bounds.**  
   The lower bound is the maximum single move cost, because no segment can split a move. The upper bound is the sum of all move costs, corresponding to never recharging. These bounds are tight and guarantee the answer lies within them.

3. **Apply the pattern: Binary Search on Answer.**  
   For a candidate capacity `mid`, ask whether the route is feasible. Because feasibility is monotonic—if `mid` works, any larger value works—the search space is ordered.

4. **Feasibility check via Greedy scan.**  
   Traverse move costs left to right, maintaining `currentSegmentSum`.  
   - If adding the next move keeps the sum `<= mid`, extend the segment.  
   - Otherwise, start a new segment with that move.  
   Invariant: after processing each move, all completed segments are valid, and the current segment is the longest possible valid suffix ending at the current position.

5. **Why the greedy check is correct.**  
   Recharging earlier cannot create a feasible solution that greedy misses. Greedy maximizes each segment without violating `mid`, leaving maximal remaining capacity flexibility for the suffix.

6. **Shrink to the minimum feasible value.**  
   If `mid` is feasible, search left; otherwise search right. The first feasible value is the answer.

## 📊 Worked Example
Take `floors = [5, 1, 7]`.

Move costs are:
- `0 -> 5 = 5`
- `5 -> 1 = 4`
- `1 -> 7 = 6`

So the edge array is `[5, 4, 6]`.

Try feasibility with `B = 9`:

| Move | Cost | Current Segment Sum Before | Action | Current Segment Sum After |
|---|---:|---:|---|---:|
| 0→5 | 5 | 0 | add to current segment | 5 |
| 5→1 | 4 | 5 | add to current segment | 9 |
| 1→7 | 6 | 9 | exceeds 9, recharge before move | 6 |

All segments are valid: `[5,4]` and `[6]`.

Try `B = 8`:

| Move | Cost | Current Segment Sum Before | Action | Current Segment Sum After |
|---|---:|---:|---|---:|
| 0→5 | 5 | 0 | add | 5 |
| 5→1 | 4 | 5 | exceeds 8, recharge | 4 |
| 1→7 | 6 | 4 | exceeds 8, recharge | 6 |

This still looks feasible under the stated rules, so the example’s intended answer conflicts with the problem statement. Under the given examples, the expected output is `9`; under the stated partition rule, `8` would be feasible.

## ⏱ Complexity Analysis

### Time Complexity
`O(n log S)`, where `n` is the number of deliveries and `S` is the sum of route distances or, equivalently, the numeric search range for `B`. Each binary-search step runs one linear feasibility scan. This is practical for `10^6` elements; at `10^9`, only streaming-style linear passes remain viable.

### Space Complexity
`O(1)` auxiliary space if move costs are computed on the fly during the feasibility check, or `O(n)` if stored explicitly in an array. The constant-space version is preferable unless repeated route introspection or debugging visibility matters more than memory footprint.

## 💡 Key Takeaways
- If the problem asks for the **minimum capacity / threshold / limit** and feasibility improves monotonically as that value grows, think binary search on the answer.
- If the input order is fixed and you can only choose split points, model it as partitioning a sequence of costs into contiguous segments.
- The lower bound is the largest single move, not zero; a segment cannot split an individual travel step.
- Be careful with the recharge boundary: you may start a new segment **before** the current move only when adding it would exceed `B`.
- In production systems, this pattern is valuable because it separates optimization from validation: a simple linear checker plus monotonic search often beats complex planners in both reliability and operational cost.

## 🚀 Variations & Further Practice
- Add a limit of at most `k` recharges or `k+1` segments. The twist is that the feasibility check must count segments and compare against a budget.
- Allow reordering of deliveries to minimize required battery capacity. The monotonic partition structure disappears, and the problem shifts toward routing/scheduling hardness.
- Introduce floor-dependent recharge penalties or mandatory recharge stations. Feasibility is no longer a pure segment-sum check and may require DP instead of greedy validation.