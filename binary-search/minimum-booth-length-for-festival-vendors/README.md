# Minimum Booth Length for Festival Vendors

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Two Pointers, Greedy

---

## 🗂 Problem Overview
Given a sorted array of vendor spot coordinates and an integer `k`, find the minimum booth length `L` such that some contiguous segment `[x, x + L]` contains at least `k` spots. You may choose any `k` spots inside that segment, and duplicate coordinates count separately. The challenge is scale: with up to `2 * 10^5` positions, brute-forcing all candidate segments is too expensive, so the solution must exploit monotonicity.

## 🌍 Engineering Impact
This pattern shows up whenever you need the smallest resource envelope that can cover a required amount of demand: minimum shard range covering `k` keys, smallest latency window containing `k` events in observability pipelines, narrowest geo-fence serving enough drivers, or shortest time interval satisfying quorum in distributed telemetry. At scale, naive enumeration collapses under quadratic scans or oversized state. Search-on-answer plus a linear feasibility check turns an optimization problem into a predictable, bounded control loop. That matters operationally: stable latency, simple correctness arguments, and easy adaptation when the feasibility predicate evolves with business rules.

## 🔍 Problem Statement
You are given a sorted array `positions` of length `n`, where each entry is a valid vendor spot on a road, and each spot can hold exactly one vendor. You must place exactly `k` vendors on some of these spots. All chosen vendors must fit inside a single contiguous booth zone of fixed length `L`, meaning there must exist some segment `[x, x + L]` containing at least `k` entries from `positions`.

Return the minimum possible `L`.

Constraints:

- `1 <= positions.length <= 2 * 10^5`
- `positions` is sorted in non-decreasing order
- `0 <= positions[i] <= 10^9`
- `1 <= k <= positions.length`

Examples:

- `positions = [1, 3, 6, 10, 15], k = 3` → `5`
- `positions = [2, 2, 4, 7, 9, 11], k = 4` → `5`

The key constraint is input size. An `O(n^2)` scan over all windows is not viable, so the algorithm must leverage the monotonic nature of the answer.

## 🪜 How to Solve This
1. Read the requirement carefully → we are not asked to return the segment, only the minimum length that makes placement possible.

2. Notice the monotonic property → if length `L` can cover at least `k` spots, then any larger length also works. That is the classic trigger for binary search on the answer.

3. Reduce the problem to a feasibility question:  
   “Given a candidate length `L`, can any segment of that length contain at least `k` spots?”

4. Since `positions` is already sorted, feasibility becomes a sliding-window problem. For each left index, move the right index as far as possible while `positions[right] - positions[left] <= L`. If any window size reaches `k`, `L` works.

5. Combine both ideas → binary search over `L` from `0` to `positions[n - 1] - positions[0]`, and use the linear two-pointer check as the predicate.

6. Why this is the right path: binary search shrinks the answer space logarithmically, and the sorted input lets each feasibility check run in `O(n)` instead of restarting scans from scratch.

## 🧩 Algorithm Walkthrough
1. **Define the search space.**  
   The minimum possible booth length is `0`; the maximum needed is `positions[n - 1] - positions[0]`. This bounds the answer without missing any valid solution.

2. **Use Binary Search on Answer.**  
   Let `mid` be a candidate length `L`. We ask whether `mid` is sufficient. This works because feasibility is monotonic: once some `L` works, every larger length works too.

3. **Implement the feasibility check with Two Pointers.**  
   Maintain a window `[left, right]` over the sorted array such that all spots in the window fit inside length `L`, i.e. `positions[right] - positions[left] <= L`.  
   As `right` advances, increment `left` only when the window becomes too wide. This preserves the invariant that the current window is always valid.

4. **Check the window size.**  
   At each step, compute `right - left + 1`. If it is at least `k`, then some segment of length `L` contains enough spots, so the predicate returns true.

5. **Tighten the binary search.**  
   If `mid` works, search the lower half because we want the minimum valid length. Otherwise, search the upper half.

6. **Return the first feasible value.**  
   Binary search converges to the smallest `L` whose feasibility predicate is true.

This combines **Binary Search** with **Two Pointers**. Binary search handles optimization over a monotonic answer space; two pointers make each feasibility check linear by exploiting sorted coordinates.

## 📊 Worked Example
Example: `positions = [1, 3, 6, 10, 15]`, `k = 3`

Binary search range: `low = 0`, `high = 14`

| mid | Window trace | Feasible? |
|---|---|---|
| 7 | `[1,3,6]` size 3 immediately fits since `6 - 1 = 5 <= 7` | Yes |
| 3 | `[1,3]` fits, adding `6` breaks (`6 - 1 = 5`), later windows max at size 2 | No |
| 5 | `[1,3,6]` fits since `6 - 1 = 5`, size 3 | Yes |
| 4 | `[1,3]` fits, `6` breaks; `[3,6]` fits, `10` breaks; max size 2 | No |

So the smallest feasible length is `5`.

Two-pointer state for `L = 5`:
1. `left = 0`, `right = 0..2` gives window `[1,3,6]`, size `3`
2. Since size reaches `k`, feasibility succeeds
3. Binary search keeps the smallest successful `L`

## ⏱ Complexity Analysis
### Time Complexity
`O(n log D)`, where `n` is the number of positions and `D = positions[n - 1] - positions[0]`. Each binary-search step performs one linear two-pointer scan. In practice, `log D` is at most about 31 for `10^9` coordinates, so the runtime is effectively a few dozen passes over the array, which remains tractable even when `n` approaches `10^6`.

### Space Complexity
`O(1)` auxiliary space. The algorithm uses only index pointers and binary-search bounds; no extra arrays or heaps are required. Space cannot be meaningfully reduced further without changing the input representation.

## 💡 Key Takeaways
- If the problem asks for a minimum or maximum numeric value and “if `X` works, anything larger/smaller also works,” think binary search on the answer.
- If the input is sorted and the predicate is “does any contiguous range satisfy a width constraint,” think two pointers before considering nested loops.
- Be precise about inclusivity: a segment of length `L` allows `positions[right] - positions[left] <= L`, not `< L`.
- Duplicates are separate spots; do not deduplicate the array or you will undercount feasible windows.
- In production systems, turning optimization into a monotonic feasibility check is often the difference between an elegant bounded algorithm and an unscalable exhaustive search.

## 🚀 Variations & Further Practice
- Require placing **exactly** `k` vendors with an added per-spot cost budget; feasibility becomes multi-constraint and may need prefix sums alongside two pointers.
- Extend from 1D positions to **2D coordinates** with axis-aligned rectangles; monotonicity may remain, but the feasibility check is no longer a simple linear window.
- Ask for the **number of distinct minimum-length segments** that can host at least `k` spots; after finding the optimum, a second pass must count valid windows without double-counting duplicates.