# Longest Lunch Break Within Spending Limit

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Two Pointers, Array

---

## 🗂 Problem Overview
Given an array `costs` and an integer `budget`, find the maximum length of any contiguous subarray whose sum is at most `budget`. The output is a single integer: the longest valid segment length, or `0` if every individual purchase exceeds the budget. The non-trivial constraint is scale: `costs.length` can reach `100000`, so checking every possible segment with nested loops is too slow. Because all costs are non-negative, a sliding window becomes valid and efficient.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must maintain the longest valid contiguous range under an additive constraint. In streaming pipelines, it is used to find the largest event window under memory or latency budgets. In rate-limiting and quota enforcement, it models the longest burst of requests whose cumulative cost stays within allowance. In observability systems, it appears when scanning logs or traces for the longest interval under error, size, or spend thresholds. At scale, brute-force range evaluation collapses under quadratic growth; the sliding-window approach enables single-pass processing, predictable latency, and bounded operational cost.

## 🔍 Problem Statement
You are given:

- `costs`, where `costs[i]` is the price of the `i`-th purchase in order
- `budget`, the maximum total spend allowed for a lunch break

A lunch break is any **contiguous** segment of purchases. Return the maximum number of consecutive purchases whose total cost is `<= budget`.

Constraints:

- `1 <= costs.length <= 100000`
- `0 <= costs[i] <= 10000`
- `0 <= budget <= 1000000000`

Examples:

```text
Input:  costs = [2, 1, 3, 2, 1], budget = 5
Output: 2
```

```text
Input:  costs = [4, 0, 1, 2, 1], budget = 3
Output: 3
```

Important edge cases:

- If `budget = 0`, only runs of zero-cost items are valid.
- If every `costs[i] > budget`, return `0`.
- Zero values matter: they allow the window to grow without increasing total cost.

The key algorithmic driver is that all values are non-negative, which guarantees that expanding the window never decreases the sum.

## 🪜 How to Solve This
1. Read the problem → the word **contiguous** immediately rules out sorting or arbitrary selection. We need a range in the original order.

2. Notice the objective: maximize window length while keeping `sum(window) <= budget`. That is the classic shape of a **sliding window** problem.

3. Ask whether sliding window is actually safe. It is, because all `costs[i]` are non-negative:
   - moving the right pointer right can only increase or preserve the sum
   - if the sum becomes too large, moving the left pointer right can only decrease or preserve it

4. Maintain a running sum for the current window `[left, right]`.

5. Expand `right` one step at a time, adding `costs[right]` to the sum.

6. Whenever the sum exceeds `budget`, shrink from the left until the window is valid again.

7. After restoring validity, update the best length seen so far.

This works because each element enters the window once and leaves once. No backtracking, no recomputation of subarray sums, no nested scanning. The non-negative constraint is the reason this simple linear strategy is correct.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Set `left = 0`, `windowSum = 0`, and `maxLen = 0`.  
   This defines an empty window and a best answer of zero.

2. **Scan with the right pointer**  
   For each index `right` from `0` to `n - 1`, add `costs[right]` to `windowSum`.  
   This extends the current contiguous segment by one purchase.

3. **Enforce the budget constraint**  
   While `windowSum > budget`, subtract `costs[left]` from `windowSum` and increment `left`.  
   This is the core **Two Pointers / Sliding Window** move: grow optimistically, then shrink until valid.

4. **Maintain the invariant**  
   After the shrinking loop finishes, the window `[left, right]` always satisfies:  
   `windowSum <= budget`.  
   That invariant is what makes the current window a candidate answer.

5. **Update the best length**  
   Compute `right - left + 1` and compare it with `maxLen`.  
   Since the current window is valid and ends at `right`, this is the longest valid window ending at this position.

6. **Why this is correct**  
   For a fixed `right`, any valid window starting left of the current `left` would have a sum at least as large, because all values are non-negative. So once we shrink to validity, we have the widest valid window ending at `right`.

7. **Why this is efficient**  
   Each element is added once when `right` advances and removed at most once when `left` advances. Total pointer movement is linear, giving `O(n)` time.

## 📊 Worked Example
Use `costs = [2, 1, 3, 2, 1]`, `budget = 5`.

| right | costs[right] | windowSum after add | shrink? | left after shrink | valid window | length | maxLen |
|---|---:|---:|---|---:|---|---:|---:|
| 0 | 2 | 2 | No | 0 | [2] | 1 | 1 |
| 1 | 1 | 3 | No | 0 | [2,1] | 2 | 2 |
| 2 | 3 | 6 | Yes: remove 2 | 1 | [1,3] | 2 | 2 |
| 3 | 2 | 6 | Yes: remove 1, then 3 | 3 | [2] | 1 | 2 |
| 4 | 1 | 3 | No | 3 | [2,1] | 2 | 2 |

Trace summary:

- We keep expanding until the budget is violated.
- Once violated, we advance `left` just enough to restore `windowSum <= budget`.
- At each position, we record the longest valid suffix ending at `right`.
- The final answer is `2`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n = costs.length`. The dominant work is pointer movement: `right` advances `n` times, and `left` advances at most `n` times total. At `10^6` elements this remains practical in a single pass; at `10^9`, it becomes throughput- and memory-bandwidth-bound rather than algorithmically inefficient.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only a few scalars: two pointers, a running sum, and the best length. Space cannot be meaningfully reduced further; the only trade-off is using prefix sums instead, which increases memory without improving asymptotic time here.

## 💡 Key Takeaways
- If the problem asks for the longest or shortest **contiguous** range under a threshold, consider Sliding Window before prefix sums or brute force.
- Non-negative values are the signal that makes a grow-right / shrink-left window monotonic and correct.
- Update the answer only after shrinking; measuring window length before restoring validity produces incorrect results.
- Be careful with the example set: the second sample’s correct answer is `3`, not `4`, because `[0,1,2,1]` exceeds the budget.
- In production systems, this pattern matters because monotonic constraints let you replace repeated range recomputation with single-pass state maintenance.

## 🚀 Variations & Further Practice
- **Shortest subarray with sum at least `K`** — harder because the optimization target flips, and with negative numbers you need prefix sums plus a monotonic deque.
- **Maximum consecutive requests under weighted quota with negative adjustments** — harder because negative values break the basic sliding-window invariant.
- **Count of subarrays with sum at most `budget`** — same window idea, but instead of tracking only the maximum length, you accumulate how many valid windows end at each `right`.