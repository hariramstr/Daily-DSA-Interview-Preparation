# Maximum Profit From One Delayed Sell Window

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Prefix Minimum, Greedy

---

## 🗂 Problem Overview
Given an array `prices` and an integer `delay`, compute the maximum profit from exactly one buy and one later sell, where selling is allowed only if the sell day is at least `delay` days after the buy day. Return the best positive profit, or `0` if none exists. The non-trivial part is that for each sell day `j`, the eligible buy days are only in the prefix `0..j-delay`, so the usable minimum buy price shifts with `j`.

## 🌍 Engineering Impact
This pattern shows up anywhere a decision at time `t` can only reference state older than a fixed lag: delayed settlement in trading systems, event-time joins in streaming pipelines, cooldown windows in distributed rate-limiters, retention-gated metrics in observability backends, and feature eligibility in ranking systems. At scale, brute-force pair evaluation collapses under quadratic work and cache-unfriendly scans. The prefix-minimum view turns a constrained historical search into a single pass with stable memory, which is exactly the kind of transformation that keeps hot paths predictable, vectorizable, and operationally cheap under millions of events per second.

## 🔍 Problem Statement
You are given an integer array `prices` where `prices[i]` is the commodity price on day `i`, and an integer `delay` with `1 <= delay < prices.length`. You must perform at most one valid transaction consisting of one buy day `i` and one sell day `j`, subject to `j > i` and `j - i >= delay`. Return the maximum achievable profit `prices[j] - prices[i]`; if every valid transaction is non-profitable, return `0`.

Constraints:

- `1 <= prices.length <= 200000`
- `0 <= prices[i] <= 1000000000`
- `1 <= delay < prices.length`

Examples:

- `prices = [8, 3, 6, 1, 9, 4, 12], delay = 2` → `11`
- `prices = [10, 9, 8, 7, 6], delay = 1` → `0`

The key constraint is that the eligible buy set for sell day `j` is not all prior days, but only the prefix ending at `j - delay`. That structure rules out naive pair checking and points directly to a rolling prefix minimum.

## 🪜 How to Solve This
1. Start from the sell day, not the buy day → for any fixed sell day `j`, the best buy is simply the minimum price among all valid buy days.
2. Ask which buy days are valid for `j` → exactly indices `0..j-delay`.
3. That means each sell day needs the minimum of a growing prefix, not an arbitrary range query.
4. Growing prefix minimums are cheap → maintain `minBuy = min(prices[0..j-delay])` as `j` advances.
5. For each `j`, compute `profit = prices[j] - minBuy` and update the global answer.
6. Then move to the next day → the eligible prefix expands by one element, so only one new candidate buy price needs to be folded into `minBuy`.
7. This avoids nested loops because we never re-scan historical prices; we only extend the prefix once per day.
8. The mental model is: “sell window slides right, valid buy frontier trails by `delay`, prefix minimum summarizes everything behind that frontier.”
9. If all computed profits are negative or zero, return `0`.

Once you see that the valid buy region is a monotonic prefix, the problem becomes a one-pass greedy scan.

## 🧩 Algorithm Walkthrough
1. **Recognize the pattern: Prefix Minimum + Greedy scan.**  
   For each sell day `j`, the optimal buy is the cheapest valid day in `0..j-delay`. Because this range only grows as `j` increases, a prefix minimum is the right abstraction.

2. **Initialize the first valid state.**  
   The earliest sell day is `delay`, since no earlier day has a legal buy-sell gap. For `j = delay`, the only eligible buy prefix is `0..0`, so initialize `minBuy = prices[0]` and `best = 0`.

3. **Iterate sell days from `delay` to `n - 1`.**  
   Before evaluating sell day `j`, ensure `minBuy` equals `min(prices[0..j-delay])`. This is the core invariant: it summarizes every legal buy candidate for the current sell day.

4. **Compute candidate profit.**  
   Evaluate `prices[j] - minBuy`. This is correct because any valid transaction ending at `j` must buy somewhere in the eligible prefix, and `minBuy` is the cheapest such buy.

5. **Update the global maximum.**  
   Set `best = max(best, prices[j] - minBuy)`. This maintains the invariant that `best` is the maximum profit over all processed sell days.

6. **Advance the buy frontier.**  
   For the next sell day `j + 1`, the eligible prefix extends to index `(j + 1) - delay = j - delay + 1`. Fold in that new element with `minBuy = min(minBuy, prices[j - delay + 1])`.

7. **Return `best`.**  
   Since `best` starts at `0`, non-profitable cases naturally collapse to `0` without special handling.

This works in linear time because each price participates in at most one prefix-min update and one sell-profit evaluation.

## 📊 Worked Example
Use `prices = [8, 3, 6, 1, 9, 4, 12]`, `delay = 2`.

| Sell day `j` | Sell price | Newly eligible buy index | `minBuy` after update | Profit `sell - minBuy` | `best` |
|---|---:|---:|---:|---:|---:|
| 2 | 6  | 0 | 8 | -2 | 0 |
| 3 | 1  | 1 | 3 | -2 | 0 |
| 4 | 9  | 2 | 3 | 6  | 6 |
| 5 | 4  | 3 | 1 | 3  | 6 |
| 6 | 12 | 4 | 1 | 11 | 11 |

Trace:

1. At `j = 2`, only day `0` is a legal buy, so `minBuy = 8`.
2. At `j = 3`, day `1` becomes eligible; `minBuy` drops to `3`.
3. At `j = 4`, selling at `9` yields profit `6`.
4. At `j = 5`, day `3` becomes eligible; `minBuy` drops again to `1`.
5. At `j = 6`, selling at `12` against `minBuy = 1` gives the optimal profit `11`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. The array is scanned once across sell days, and each step performs constant-time work: one profit computation and one prefix-minimum update. At `10^6` elements this is routine in memory-resident workloads; at `10^9`, the bottleneck becomes I/O and memory bandwidth rather than algorithmic complexity.

### Space Complexity
`O(1)`. The algorithm stores only a few scalars: current prefix minimum, current profit, and global best. No auxiliary arrays are required. You could materialize prefix minima in `O(n)` space for debugging or offline analysis, but it provides no asymptotic runtime benefit.

## 💡 Key Takeaways
- If each position asks for the best value from a historical prefix that expands monotonically, think prefix aggregates instead of nested scans.
- When the valid comparison set is “all earlier items up to a moving boundary,” this is usually a greedy one-pass problem, not a dynamic-programming table.
- The eligible buy index for sell day `j` is `j - delay`, not `j - delay - 1`; that boundary is the main off-by-one trap.
- Update the prefix minimum with the newly eligible buy day at the correct point in the loop; mixing “before sell evaluation” vs “after sell evaluation” changes correctness.
- In production systems, lag-constrained optimization often becomes tractable once you replace raw history with a monotonic summary of the admissible past.

## 🚀 Variations & Further Practice
- Allow multiple transactions with the same delay constraint; the harder twist is that local greedy choices interact, pushing the problem toward DP with state transitions.
- Replace fixed `delay` with per-day minimum holding periods; the harder twist is that the valid buy frontier no longer advances uniformly.
- Support online updates and queries over changing prices; the harder twist is maintaining delayed range minima under mutation, which typically requires segment trees or Fenwick-like structures.