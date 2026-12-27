# Longest Receipt Streak Within Refund Budget

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Sliding Window, Two Pointers

---

## 🗂 Problem Overview
Given a chronological array of transaction impacts, find the longest contiguous subarray whose total refund cost stays within a fixed budget. Only negative values consume budget, and they contribute their absolute value; positive values are free. Return the maximum valid window length. The challenge is that `receipts.length` can reach `100000`, so brute-forcing all subarrays is too slow. The problem is really about maintaining a running cost constraint over a moving contiguous window.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must maximize contiguous throughput under bounded “badness” or cost: streaming fraud windows, observability pipelines tolerating limited error volume, ad-serving sessions with capped policy violations, and rate-limiters that permit bursts while bounding debt. At scale, naive subarray enumeration collapses under quadratic work and destroys latency budgets. The sliding-window formulation turns an offline combinatorial search into a linear scan with stable memory, which is exactly the difference between something that works on production event streams and something that only survives toy datasets.

## 🔍 Problem Statement
You are given an integer array `receipts` where each element is the net dollar impact of one transaction in chronological order. Positive values represent revenue; negative values represent refunds or losses. You are also given `refundBudget`.

For any contiguous streak, its refund amount is the sum of the absolute values of all negative numbers in that streak. Positive numbers contribute nothing to this cost. Return the maximum length of a contiguous streak whose refund amount is at most `refundBudget`.

Constraints:

- `1 <= receipts.length <= 100000`
- `-10000 <= receipts[i] <= 10000`
- `0 <= refundBudget <= 1000000000`

Examples:

- `receipts = [4, -2, 3, -1, 2, -3, 5], refundBudget = 3` → `5`
- `receipts = [-4, 1, -2, 6, -1, 2], refundBudget = 4` → `4`

The key constraint is input size: `O(n^2)` subarray checking is not viable, so the solution must exploit monotonic window behavior.

## 🪜 How to Solve This
1. Read the problem → we need a **contiguous** streak, so this is immediately a window problem, not a subset or DP problem.

2. Define the window cost carefully → only negatives matter, and each contributes `-receipts[i]` to the refund total. Positives are effectively zero-cost.

3. Ask whether the window property is monotonic → if a window exceeds budget, extending it further cannot fix it; we must move the left edge rightward. That is the key signal for a sliding window / two-pointers approach.

4. Maintain a running refund sum while expanding the right pointer one step at a time.

5. Whenever the refund sum exceeds `refundBudget`, shrink from the left until the window becomes valid again. If the element leaving the window was negative, subtract its absolute value from the running refund sum.

6. After revalidating the window, update the best length with `right - left + 1`.

7. Why this works → each index enters the window once and leaves once. That gives linear time, which is the only practical complexity under the given constraints.

## 🧩 Algorithm Walkthrough
1. **Initialize two pointers and state.**  
   Set `left = 0`, `refundUsed = 0`, and `best = 0`. The active window is `receipts[left..right]`. The invariant is: before recording `best`, the window must satisfy `refundUsed <= refundBudget`.

2. **Expand the window with the right pointer.**  
   For each `right` from `0` to `n - 1`, inspect `receipts[right]`. If it is negative, add its absolute value to `refundUsed`; otherwise add nothing. This models the exact refund cost of the current window.

3. **Repair invalid windows by shrinking from the left.**  
   While `refundUsed > refundBudget`, advance `left`. If `receipts[left]` is negative, subtract its absolute value from `refundUsed` before incrementing `left`. This is correct because removing elements from the left is the only way to restore validity while preserving contiguity.

4. **Record the longest valid window.**  
   Once the while-loop finishes, the window is valid again. Update `best = max(best, right - left + 1)`. The invariant now holds: `best` is the maximum length among all valid windows seen so far.

5. **Why the pattern fits.**  
   This is a classic **Two Pointers / Sliding Window** problem because the window cost is additive and monotonic under expansion/shrinkage. There is no need for prefix sums plus binary search or nested scans; the budget violation can be corrected incrementally.

6. **Why it is linear.**  
   Each element is processed at most twice: once when `right` includes it, once when `left` excludes it. That bounded movement is the core scalability property.

## 📊 Worked Example
Example: `receipts = [4, -2, 3, -1, 2, -3, 5]`, `refundBudget = 3`

| right | value | refundUsed after add | left after shrink | valid window              | length | best |
|------:|------:|---------------------:|------------------:|---------------------------|-------:|-----:|
| 0     | 4     | 0                    | 0                 | `[4]`                     | 1      | 1    |
| 1     | -2    | 2                    | 0                 | `[4, -2]`                 | 2      | 2    |
| 2     | 3     | 2                    | 0                 | `[4, -2, 3]`              | 3      | 3    |
| 3     | -1    | 3                    | 0                 | `[4, -2, 3, -1]`          | 4      | 4    |
| 4     | 2     | 3                    | 0                 | `[4, -2, 3, -1, 2]`       | 5      | 5    |
| 5     | -3    | 6                    | 2                 | `[3, -1, 2, -3]`          | 4      | 5    |
| 6     | 5     | 4                    | 3                 | `[-1, 2, -3, 5]`          | 4      | 5    |

At `right = 5`, adding `-3` breaks the budget, so the window shrinks from the left until refund cost drops back to `<= 3`. The maximum valid streak remains length `5`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. The dominant work is the single pass with two pointers: `right` advances `n` times, and `left` also advances at most `n` times total. At `10^6` elements this is still practical in memory-resident workloads; at `10^9`, linear time is only feasible in streaming or heavily optimized batch contexts.

### Space Complexity
`O(1)`. The algorithm stores only a few integers: two pointers, the running refund total, and the best length. No auxiliary arrays or maps are required. You cannot reduce asymptotically below constant space without changing the execution model.

## 💡 Key Takeaways
- If the problem asks for the longest **contiguous** segment under a running additive constraint, sliding window should be your first hypothesis.
- If invalid windows can be repaired only by moving one boundary forward, you likely have the monotonicity needed for two pointers.
- Refund cost is **not** the subarray sum; it is the sum of absolute values of negative entries only. Mixing those definitions produces subtle wrong answers.
- Update the best length only **after** shrinking back to a valid window; doing it earlier records illegal states.
- In production systems, this pattern is the difference between quadratic retrospective analysis and linear online admission logic over event streams.

## 🚀 Variations & Further Practice
- Allow up to `k` refunds instead of a refund-dollar budget. The twist is that the window constraint becomes a count of negative elements, not a weighted sum.
- Ask for the longest streak where the **net sum** stays above a threshold. The monotonicity breaks, often requiring prefix sums plus a monotonic deque or binary search.
- Support point updates to `receipts` and repeated longest-window queries. The harder twist is moving from one-pass streaming logic to indexed data structures or offline query strategies.