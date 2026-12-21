# Longest Snack Cart Run Within Vegan Limit

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Two Pointers, Array

---

## 🗂 Problem Overview
Given a binary array `carts` and an integer `k`, find the maximum length of a contiguous subarray containing at most `k` zeroes. Here, `1` means vegan-friendly and `0` means not vegan-friendly. The output is a single integer: the longest valid window size. The non-trivial part is the input size — up to `100000` elements — which rules out checking all subarrays and pushes toward a linear-time windowing strategy.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need the longest continuous run under a bounded error budget. Examples include streaming pipelines tolerating a limited number of malformed events, observability systems finding the longest healthy interval with at most `k` failed probes, search or recommendation pipelines allowing a small number of low-quality results in a ranked segment, and network telemetry detecting sustained service quality despite sparse packet loss. Without a sliding-window approach, implementations degrade into quadratic scans that collapse under production-scale streams. The linear-time version enables online processing, predictable latency, and bounded memory, which matters in hot paths and real-time analytics.

## 🔍 Problem Statement
You are given:

- `carts`: an array of length `n`, where `1 <= n <= 100000`
- `carts[i] ∈ {0, 1}`
- `k`: an integer where `0 <= k <= n`

A value of `1` means the cart has at least one vegan option; `0` means it does not. Return the length of the longest contiguous segment containing at most `k` zeroes.

Examples:

- `carts = [1,1,0,1,0,1,1], k = 1` → `4`
- `carts = [0,1,1,0,0,1,1,1], k = 2` → `6`

Edge cases matter:

- `k = 0`: only all-`1` runs are valid
- all elements are `0`: answer is at most `k`
- all elements are `1`: answer is `n`

The key constraint is `n = 100000`, which makes `O(n^2)` subarray enumeration too expensive and strongly suggests a single-pass window.

## 🪜 How to Solve This
1. Read the problem → we need a **contiguous** segment, so this is immediately a window problem, not a counting or sorting problem.

2. Notice the rule is “at most `k` zeroes” → that means a window is valid as long as one tracked metric stays within a threshold.

3. Ask what changes when the window grows by one element → only one new cart enters, so the zero count can be updated in `O(1)`.

4. Ask what to do when the window becomes invalid → move the left boundary rightward until the zero count is back within limit.

5. This leads directly to **Two Pointers / Sliding Window**:
   - expand right to explore larger segments
   - shrink left only when required
   - record the largest valid width seen

6. Why this works: both pointers move monotonically forward. No element is processed more than a constant number of times, so the whole scan stays linear.

7. The mental model is simple: maintain the largest currently valid interval, and repair it lazily only when the zero budget is exceeded.

## 🧩 Algorithm Walkthrough
1. Initialize `left = 0`, `zeros = 0`, and `maxLen = 0`.  
   This defines an empty sliding window. The invariant we want is: the current window `carts[left...right]` contains at most `k` zeroes after repair.

2. Iterate `right` from `0` to `n - 1`.  
   Each step extends the window by one cart. This is the standard **Two Pointers / Sliding Window** pattern for contiguous optimization under a bounded constraint.

3. If `carts[right] == 0`, increment `zeros`.  
   This updates the only property that determines validity. We do not need counts of ones or any auxiliary structure.

4. If `zeros > k`, the window is invalid, so shrink from the left.  
   While invalid:
   - if `carts[left] == 0`, decrement `zeros`
   - increment `left`

   This repair step is correct because removing elements from the left is the only way to restore validity while preserving contiguity.

5. After the shrink loop, the window is valid again.  
   At this point, the invariant holds: `carts[left...right]` has at most `k` zeroes.

6. Compute `windowLen = right - left + 1` and update `maxLen`.  
   This is safe because every recorded length corresponds to a valid window.

7. Finish the scan and return `maxLen`.  
   Correctness follows from exploring every possible right boundary and maintaining the widest valid left boundary for each. Efficiency comes from monotonic pointer movement: each index is entered and removed at most once.

## 📊 Worked Example
Example: `carts = [0,1,1,0,0,1,1,1], k = 2`

| right | carts[right] | zeros | left after shrink | valid window        | len | maxLen |
|------:|--------------:|------:|------------------:|---------------------|----:|-------:|
| 0     | 0             | 1     | 0                 | `[0]`               | 1   | 1      |
| 1     | 1             | 1     | 0                 | `[0,1]`             | 2   | 2      |
| 2     | 1             | 1     | 0                 | `[0,1,1]`           | 3   | 3      |
| 3     | 0             | 2     | 0                 | `[0,1,1,0]`         | 4   | 4      |
| 4     | 0             | 3     | 1                 | `[1,1,0,0]`         | 4   | 4      |
| 5     | 1             | 2     | 1                 | `[1,1,0,0,1]`       | 5   | 5      |
| 6     | 1             | 2     | 1                 | `[1,1,0,0,1,1]`     | 6   | 6      |
| 7     | 1             | 2     | 1                 | `[1,1,0,0,1,1,1]`   | 7   | 7      |

The table shows the core behavior: expand right aggressively, shrink left only when the zero budget is exceeded. The longest valid segment here is length `7`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. The dominant work is the single left-to-right scan, plus occasional left-pointer advances. Because both pointers only move forward, each element is touched a constant number of times. At `10^6` elements this is routine; at `10^9`, the algorithm is still asymptotically right but runtime becomes dominated by raw I/O and memory bandwidth.

### Space Complexity
`O(1)`. The algorithm stores only a few integers: two pointers, a zero counter, and the best length. No auxiliary array or map is required. Space cannot be meaningfully reduced further without changing the execution model.

## 💡 Key Takeaways
- If the problem asks for the longest or shortest **contiguous** segment under an “at most / at least” constraint, sliding window should be the default candidate.
- A binary array with a budget like “at most `k` zeroes” is a strong signal that one running counter is enough to maintain window validity.
- The most common bug is updating `maxLen` before shrinking an invalid window; only measure after the zero count is back within budget.
- Another common trap is mishandling the left pointer when removing a zero; decrement `zeros` before or as you advance past that element.
- At scale, this pattern matters because it turns policy checks over streams into online, bounded-memory computation instead of batch-style quadratic rescans.

## 🚀 Variations & Further Practice
- Longest subarray with at most `k` distinct values: same window pattern, but validity depends on a frequency map rather than a single zero counter.
- Max consecutive ones after flipping at most `k` zeroes: equivalent formulation, but the framing emphasizes transformation budget rather than direct validity.
- Minimum-size subarray with sum at least target: still sliding window, but the objective flips from maximizing a valid window to minimizing one, which changes when you shrink.