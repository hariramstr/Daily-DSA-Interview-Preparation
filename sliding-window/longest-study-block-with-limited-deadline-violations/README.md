# Longest Study Block With Limited Deadline Violations

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Heap, Two Pointers

---

## 🗂 Problem Overview
Given an array `tasks`, find the maximum-length contiguous subarray whose total time can be reduced to at most `limit` by ignoring up to `k` elements inside that window. Ignored tasks still count toward window length; only their values are excluded from the sum check. The challenge is not scanning subarrays, but efficiently maintaining, for a moving window, which `k` task times should be ignored — always the largest ones — under input sizes up to `2 * 10^5`.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must maximize contiguous throughput while tolerating a bounded number of outliers: stream processing with limited late-event forgiveness, SLO windows that discount a few worst spikes, search or ranking pipelines that suppress a handful of pathological candidates, and admission-control systems that allow bounded deadline misses. At scale, brute-force recomputation of “best exceptions” per window collapses under quadratic behavior. A sliding window plus dynamic top-`k` maintenance turns an otherwise batch-style optimization into an online algorithm, enabling real-time planning, monitoring, and scheduling decisions over large streams.

## 🔍 Problem Statement
You are given:

- `tasks[i]`: minutes required for the `i`-th task, in order
- `limit`: maximum allowed sum of non-ignored task times
- `k`: maximum number of tasks that may be ignored inside a contiguous block

A subarray is feasible if, after excluding the values of at most `k` elements from that subarray, the remaining sum is `<= limit`. You must return the maximum feasible subarray length.

Constraints:

- `1 <= tasks.length <= 200000`
- `1 <= tasks[i] <= 1000000000`
- `0 <= k <= tasks.length`
- `1 <= limit <= 100000000000000`

Examples:

- `tasks = [4, 2, 8, 1, 3], limit = 7, k = 1` → `4`
- `tasks = [6, 5, 4, 3, 2], limit = 9, k = 2` → `5`

The key constraint is input size: `O(n^2)` window enumeration is impossible, so the solution must update feasibility incrementally as the window moves.

## 🪜 How to Solve This
1. Read the problem → we need the **longest contiguous block**, which is the first signal for a sliding window / two-pointers approach.

2. Ask what makes a window feasible → if we can ignore up to `k` tasks, the optimal choice is always to ignore the **largest `k` values** in the current window. Any smaller ignored value would only make the remaining sum worse.

3. Reformulate feasibility → for a window, track:
   - total sum of all elements
   - sum of the currently ignored elements  
   Then feasibility becomes:  
   `totalSum - ignoredSum <= limit`

4. Now the real problem appears → as the window expands and shrinks, the set of ignored elements changes dynamically. We need a structure that can maintain the top `k` values in the current window.

5. Split the window into two groups:
   - ignored set: the largest up to `k` elements
   - kept set: everything else

6. Maintain those groups while moving `right`, and shrink `left` whenever the kept-sum exceeds `limit`.

That gives an online `O(n log n)` solution: each element enters and leaves the window once, with heap rebalancing at each boundary movement.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` and try to extend `right` greedily. This is the right abstraction because feasibility is monotonic with respect to shrinking: if a window is invalid, moving `left` rightward is the only way to restore validity.

2. **Maintain two dynamic groups inside the window.**  
   Keep:
   - a structure for the `k` largest elements currently ignored
   - a structure for all remaining elements currently counted toward the limit  
   Also track:
   - `windowSum`
   - `ignoredSum`

3. **Invariant:** the ignored group always contains the largest `min(k, windowSize)` values in the window.  
   This is what makes `windowSum - ignoredSum` the minimum achievable remaining sum for that window, hence the correct feasibility test.

4. **When adding `tasks[right]`, insert it into one group, then rebalance.**  
   If the ignored group has room, place it there. Otherwise compare it with the smallest ignored element: if larger, swap them so ignored still holds the top `k`; otherwise keep it in the counted group.

5. **If the window becomes invalid, advance `left` until valid again.**  
   Remove `tasks[left]` from whichever group currently owns it, then rebalance so the ignored group still has the largest possible elements.

6. **Record the maximum window length after each valid expansion.**  
   Because each index is added once and removed once, the algorithm remains efficient.

A practical implementation usually uses two heaps with lazy deletion, or balanced multisets where available, to support insertion, removal, and boundary reclassification.

## 📊 Worked Example
Example: `tasks = [4, 2, 8, 1, 3]`, `limit = 7`, `k = 1`

| Step | Window | Ignored | Counted Sum | Valid? | Best |
|---|---|---:|---:|---|---:|
| Add 4 | `[4]` | `4` | `0` | Yes | 1 |
| Add 2 | `[4,2]` | `4` | `2` | Yes | 2 |
| Add 8 | `[4,2,8]` | `8` | `6` | Yes | 3 |
| Add 1 | `[4,2,8,1]` | `8` | `7` | Yes | 4 |
| Add 3 | `[4,2,8,1,3]` | `8` | `10` | No | 4 |
| Shrink remove 4 | `[2,8,1,3]` | `8` | `6` | Yes | 4 |

Trace notes:

- With `k = 1`, the ignored set always contains the single largest value in the current window.
- At window `[4,2,8,1]`, ignoring `8` leaves `4+2+1 = 7`, exactly at the limit.
- Extending to include `3` breaks feasibility, so we move `left` until the counted sum is back within `limit`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)`. Each task enters the window once and leaves once; every insert, delete, or rebalance operation on the heaps or ordered sets costs `O(log n)`. This scales comfortably to `10^6` elements in optimized environments, while `O(n^2)` is already unusable far below that. At `10^9`, even linear scans become a systems problem.

### Space Complexity
`O(n)` in the standard heap-with-lazy-deletion implementation, because the heaps and delayed-removal maps may temporarily retain stale entries. With balanced multisets and true deletions, live storage is `O(window size)`, still `O(n)` worst case. Reducing below this generally trades away update efficiency.

## 💡 Key Takeaways
- If the problem asks for the longest contiguous range under a budget-like constraint, start with sliding window before considering DP or brute force.
- If a window allows “ignore up to `k` items,” the hidden subproblem is usually dynamic maintenance of the top `k` elements in that window.
- The ignored set must contain the largest values, not just any `k` values; otherwise the feasibility check is wrong even if the window length looks plausible.
- Be careful when `k = 0` or when the window size is smaller than `k`; both cases change how rebalancing and validity checks behave.
- In production systems, bounded exception handling is often implemented by separating normal-path cost from a small dynamically maintained outlier set.

## 🚀 Variations & Further Practice
- Allow ignoring tasks with a **total ignored count and total ignored sum budget**; now the optimization is constrained by two dimensions, which breaks the simple top-`k` invariant.
- Replace “ignore up to `k` largest values” with “ignore any tasks matching a predicate that changes over time”; maintaining feasibility becomes a dynamic filtering problem rather than pure order statistics.
- Ask for the **number of feasible subarrays** instead of the maximum length; same sliding-window core, but now every valid right boundary contributes multiple windows and correctness depends on monotonicity.