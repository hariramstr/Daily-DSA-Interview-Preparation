# Longest Snack Cart Run Within Allergy Limit

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** sliding-window, two-pointers, array

---

## 🗂 Problem Overview
Given an array `risk`, where each value is the allergy risk score of a snack in cart order, and an integer `limit`, find the maximum length of any contiguous segment whose total risk is at most `limit`. The challenge is not computing one segment sum, but finding the longest valid one efficiently across up to `100000` elements. The key property is that all risk scores are non-negative, which makes a shrinking/expanding window valid.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need the longest contiguous run under a cumulative budget: request bursts under rate limits, streaming events within memory or latency envelopes, ad-slot packing under impression caps, and telemetry windows constrained by cost. At scale, brute-force range evaluation collapses under quadratic behavior and destroys tail latency. The sliding-window formulation turns a potentially unbounded scan of overlapping ranges into a single-pass state machine. That matters in production because it enables online processing, predictable memory use, and straightforward integration into stream processors, ingestion services, and real-time policy evaluators.

## 🔍 Problem Statement
You are given an integer array `risk` and an integer `limit`.

- `risk[i]` is the allergy risk score of the `i`-th snack.
- A contiguous cart segment is **safe** if the sum of its values is `<= limit`.
- Return the length of the longest safe contiguous segment.

Constraints:

- `1 <= risk.length <= 100000`
- `0 <= risk[i] <= 10000`
- `0 <= limit <= 1000000000`

Examples:

```text
Input:  risk = [2, 1, 3, 2, 1], limit = 5
Output: 2
Explanation: Segments like [2,1] and [3,2] are valid with sum 3 and 5.
No length-3 segment stays within the limit.
```

```text
Input:  risk = [0, 1, 1, 0, 2], limit = 2
Output: 4
Explanation: [0,1,1,0] has sum 2, so length 4 is valid.
Any longer segment exceeds the limit.
```

The decisive constraint is non-negative values: once a window exceeds `limit`, moving the left edge right is the only way to restore validity.

## 🪜 How to Solve This
1. Read the problem → we need the **longest contiguous subarray** under a sum constraint, not arbitrary elements.

2. Notice all values are **non-negative** → that is the signal for a sliding window. If adding a new element makes the sum too large, extending further right will never fix it.

3. Maintain a window `[left, right]` and its running sum.  
   - Expand `right` one step at a time.
   - Add `risk[right]` to the sum.

4. If the sum now exceeds `limit`, the current window is invalid. Because values are non-negative, the only corrective move is to advance `left`, subtracting elements until the sum is valid again.

5. After re-validating the window, compute its length and update the best answer.

6. Why this works: every element enters the window once and leaves once. That avoids recomputing sums for overlapping ranges and collapses the search from quadratic to linear time.

This is the standard mental model: monotonic growth on the right, corrective shrink on the left, always preserving a valid window before measuring it.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Set `left = 0`, `windowSum = 0`, and `maxLen = 0`.  
   This defines the current candidate window and the best valid length seen so far.

2. **Iterate `right` from `0` to `n - 1`**  
   Add `risk[right]` into `windowSum`.  
   This is the expansion phase of the **Sliding Window / Two Pointers** pattern: try to include as many consecutive elements as possible.

3. **Restore validity when the budget is exceeded**  
   While `windowSum > limit`, subtract `risk[left]` and increment `left`.  
   This is correct because all values are non-negative. Once the sum is too large, no future extension can reduce it; only removing items from the left can.

4. **Maintain the invariant**  
   After the shrink loop, the window `[left, right]` always satisfies `windowSum <= limit`.  
   That invariant is the foundation of correctness: every time you measure length, you are measuring a valid segment.

5. **Update the answer**  
   Compute `right - left + 1` and compare it with `maxLen`.  
   Since the current window is the longest valid window ending at `right`, taking the maximum over all `right` positions yields the global optimum.

6. **Return `maxLen`**  
   The algorithm is linear because each pointer only moves forward. Each element is added once and removed at most once, so the total work is proportional to the array length.

## 📊 Worked Example
Example: `risk = [0, 1, 1, 0, 2]`, `limit = 2`

| right | risk[right] | action                            | left | windowSum | window         | maxLen |
|------:|------------:|-----------------------------------|-----:|----------:|----------------|-------:|
| 0     | 0           | expand                            | 0    | 0         | [0]            | 1      |
| 1     | 1           | expand                            | 0    | 1         | [0,1]          | 2      |
| 2     | 1           | expand                            | 0    | 2         | [0,1,1]        | 3      |
| 3     | 0           | expand                            | 0    | 2         | [0,1,1,0]      | 4      |
| 4     | 2           | expand → sum=4, then shrink twice | 2    | 3         | [1,0,2]        | 4      |
| 4     | 2           | still too large, shrink once more | 3    | 2         | [0,2]          | 4      |

The longest valid window encountered is `[0,1,1,0]`, length `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n = risk.length`. The right pointer advances `n` times, and the left pointer also advances at most `n` times total. There is no nested reprocessing of the same range. At `10^6` elements this is practical in memory-resident services; at `10^9`, the algorithm is still linear but becomes constrained by I/O and streaming architecture.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only pointer indices, a running sum, and the best length. No prefix array or extra data structure is required. You cannot meaningfully reduce below constant extra space without losing the running-state optimization.

## 💡 Key Takeaways
- If the problem asks for the longest contiguous segment under a cumulative threshold and all values are non-negative, think sliding window immediately.
- The strongest recognition signal is monotonicity: adding elements can only increase or preserve the running sum, so left-shrink is sufficient to recover validity.
- Update `maxLen` only after the shrink loop; measuring before restoring `windowSum <= limit` records invalid windows.
- Be careful with window length calculation: for inclusive endpoints, it is `right - left + 1`, not `right - left`.
- In production systems, this pattern is valuable because it converts repeated overlapping range evaluation into a single-pass online algorithm with stable memory behavior.

## 🚀 Variations & Further Practice
- **Shortest subarray with sum at least `K`**: the objective flips, and non-negative-only assumptions may not hold; this often requires prefix sums plus a monotonic deque.
- **Longest subarray with at most `K` distinct values**: same sliding-window skeleton, but the constraint is cardinality, so you maintain a frequency map instead of a scalar sum.
- **Maximum consecutive ones after flipping at most `K` zeros**: conceptually identical window control, but the budget is on transformed events rather than numeric accumulation.