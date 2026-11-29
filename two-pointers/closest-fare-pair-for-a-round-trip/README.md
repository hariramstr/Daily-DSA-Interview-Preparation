# Closest Fare Pair for a Round Trip

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorted Array, Greedy

---

## 🗂 Problem Overview
Given two sorted fare lists, `outbound` and `returnFare`, choose exactly one value from each so their sum is the largest possible total that does not exceed `budget`. Return that total, or `-1` if every pair is too expensive. The non-trivial part is scale: each array can contain up to 200,000 elements, so checking all `n * m` combinations is not viable. The sorted-input guarantee is the lever that enables an efficient two-pointer scan.

## 🌍 Engineering Impact
This pattern shows up anywhere two ordered datasets must be paired under a hard cap: travel pricing, ad auction budget matching, storage tier placement, marketplace order crossing, and recommendation systems combining independent cost signals. At production scale, brute force turns a simple selection problem into a latency and cost problem, especially inside request paths or batch joins over millions of candidates. Exploiting sorted structure changes the architecture: instead of materializing Cartesian products, you stream through both inputs once, preserve cache locality, and keep memory flat. That is the difference between a service that degrades quadratically and one that remains predictable under load.

## 🔍 Problem Statement
You are given two integer arrays, `outbound` and `returnFare`, each sorted in non-decreasing order, and an integer `budget`. Select exactly one fare from each array such that:

- the total cost is `<= budget`
- among all valid pairs, the total is as large as possible

Return that best total. If no pair satisfies the budget, return `-1`.

Constraints:

- `1 <= outbound.length, returnFare.length <= 200000`
- `1 <= outbound[i], returnFare[i] <= 1000000000`
- `1 <= budget <= 2000000000`

Examples:

- `outbound = [90, 120, 140, 200]`, `returnFare = [80, 110, 130]`, `budget = 250` → `250`
- `outbound = [150, 180, 220]`, `returnFare = [90, 100, 140]`, `budget = 200` → `-1`

The key constraint is input size: `O(n * m)` is too slow, so the sorted arrays must drive the algorithmic choice.

## 🪜 How to Solve This
1. Start with the objective: maximize `outbound[i] + returnFare[j]` subject to `<= budget`. That is not asking for all valid pairs, only the best one.

2. Notice both arrays are already sorted. That should immediately rule out brute-force enumeration and suggest a directional scan.

3. Ask what happens if you fix one pointer at the cheapest outbound fare and another at the most expensive return fare.  
   → If the sum is too large, increasing either value is impossible, so the only useful move is to reduce the return fare.  
   → If the sum fits, it is a candidate answer, and the only way to possibly improve it is to increase the outbound fare.

4. That monotonic behavior means each pointer moves in only one direction. No backtracking is needed.

5. So the search becomes: walk the arrays from opposite ends, shrinking the space greedily while preserving the possibility of finding the optimum.

6. This gives linear time over the two arrays, which is exactly what the constraints demand.

## 🧩 Algorithm Walkthrough
1. **Initialize two pointers** using the **Two Pointers** pattern:  
   `i = 0` at the start of `outbound`, and `j = returnFare.length - 1` at the end of `returnFare`.  
   This positions us at the smallest outbound fare and largest return fare.

2. **Track the best valid total** seen so far, initialized to `-1`.  
   This invariant means: after every step, `best` is the largest sum `<= budget` among all pairs already ruled in.

3. **Compute `sum = outbound[i] + returnFare[j]`**.  
   There are only two meaningful cases because arrays are sorted.

4. **If `sum > budget`**, decrement `j`.  
   Why correct: for the current `i`, any return fare to the right of `j` is even larger and therefore invalid. Moving left is the only action that can restore feasibility.  
   Invariant maintained: no discarded pair could become valid later for this same `i`.

5. **If `sum <= budget`**, update `best = max(best, sum)`, then increment `i`.  
   Why correct: this pair is valid, but any smaller outbound fare with the same `j` cannot improve the total. To search for a better valid sum, we must try a larger outbound fare.  
   Invariant maintained: all pairs with outbound indices `< i` have been fully processed against the best feasible return positions.

6. **Stop when either pointer exits its array**.  
   At that point, every relevant candidate has been considered exactly once through pointer movement, and `best` is the optimal answer.

This is the right abstraction because sorted order creates a monotonic decision boundary: too large means move left, valid means move right.

## 📊 Worked Example
Example: `outbound = [90, 120, 140, 200]`, `returnFare = [80, 110, 130]`, `budget = 250`

| Step | `i` | `outbound[i]` | `j` | `returnFare[j]` | Sum | Action | `best` |
|---|---:|---:|---:|---:|---:|---|---:|
| 1 | 0 | 90  | 2 | 130 | 220 | valid → record, move `i++` | 220 |
| 2 | 1 | 120 | 2 | 130 | 250 | valid → record, move `i++` | 250 |
| 3 | 2 | 140 | 2 | 130 | 270 | too high → move `j--` | 250 |
| 4 | 2 | 140 | 1 | 110 | 250 | valid → record, move `i++` | 250 |
| 5 | 3 | 200 | 1 | 110 | 310 | too high → move `j--` | 250 |
| 6 | 3 | 200 | 0 | 80  | 280 | too high → move `j--` | 250 |

`j` becomes `-1`, so the scan ends. The best valid total found is `250`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n + m)`, where `n = outbound.length` and `m = returnFare.length`. Each pointer moves monotonically across its array at most once, so the dominant work is a single linear scan. At million-element scale this remains practical; at billion-pair Cartesian scale, brute force is completely infeasible.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only two indices and the current best total; the input arrays own all data. Space cannot be meaningfully reduced further unless you change the input representation itself.

## 💡 Key Takeaways
- If two arrays are sorted and the goal is to optimize a pairwise sum under a threshold, that is a strong signal for a two-pointer scan from opposite ends.
- When one move always increases the sum and the other always decreases it, you likely have a monotonic search boundary that eliminates nested loops.
- Initialize the answer to `-1`, not `0`; the problem requires signaling “no valid pair,” and `0` may be an invalid fabricated result.
- Be careful to move the correct pointer: `sum > budget` means decrease the larger-side pointer; `sum <= budget` means record and try increasing the smaller-side pointer.
- In production systems, exploiting sorted structure avoids materializing Cartesian products, which is often the difference between linear streaming behavior and quadratic collapse.

## 🚀 Variations & Further Practice
- Return the actual fare pair or all pairs achieving the best total; the twist is handling duplicates without missing valid combinations or emitting redundant results.
- Remove the sorted-input guarantee; now the problem becomes sort-then-scan, shifting complexity to `O(n log n + m log m)` and raising questions about mutability and preprocessing cost.
- Extend from two lists to `k` lists under a shared budget; the conceptual jump is that simple two-pointer monotonicity breaks, and you need meet-in-the-middle, heaps, or bounded search strategies.