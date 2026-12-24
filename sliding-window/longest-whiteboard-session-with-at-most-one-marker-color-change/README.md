# Longest Whiteboard Session With At Most One Marker Color Change

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** sliding-window, two-pointers, string

---

## 🗂 Problem Overview
Given a string `colors` containing only `'B'` and `'R'`, return the length of the longest contiguous substring that can be made uniform by changing at most one character. The output is a single integer, with `0` for an empty string. The non-trivial part is finding this maximum interval efficiently under `colors.length <= 100000`, which rules out checking all substrings and pushes the solution toward a linear-time sliding window.

## 🌍 Engineering Impact
This pattern shows up anywhere you need the longest mostly-consistent run with a small error budget: log sanitization in streaming pipelines, noisy sensor-state compression, clickstream sessionization, DNA/base-call cleanup, and observability systems that tolerate isolated bad samples. At scale, brute-force substring scans collapse under quadratic growth and become unusable in hot paths or online processing. A sliding-window formulation enables single-pass evaluation, bounded memory, and straightforward streaming adaptation. Architecturally, that means predictable latency, lower CPU burn, and a reusable mechanism for “longest segment under at-most-k violations” constraints.

## 🔍 Problem Statement
You are given a string `colors` where each character is either `'B'` or `'R'`, representing the marker color used in each minute of a whiteboard session. Find the length of the longest contiguous substring that can become all one color after changing at most one character.

A substring must be contiguous. If `colors` is empty, return `0`.

Constraints:

- `0 <= colors.length <= 100000`
- `colors[i]` is either `'B'` or `'R'`

Examples:

- Input: `colors = "BBRBBB"`  
  Output: `6`  
  Explanation: Change the single `'R'` to `'B'`.

- Input: `colors = "RBRRBR"`  
  Output: `4`  
  Explanation: `"RBRR"` becomes all `'R'` after one change.

The key constraint is the input size: with up to `10^5` characters, any `O(n^2)` substring enumeration is unnecessary and avoidable. The right solution is linear-time sliding window over the string.

## 🪜 How to Solve This
1. Read the problem → the target substring must be contiguous, so this is immediately a window problem, not a counting or sorting problem.

2. Notice the phrase “change at most one character” → that means a valid window may contain at most one mismatch relative to the target uniform color.

3. There are only two target outcomes: all `'B'` or all `'R'` → instead of solving a generic multi-symbol problem, solve two very small subproblems:
   - longest window with at most one `'R'` if targeting all `'B'`
   - longest window with at most one `'B'` if targeting all `'R'`

4. For each target, scan once with two pointers:
   - expand the right pointer
   - count mismatches inside the window
   - if mismatches exceed one, move the left pointer until the window is valid again

5. Track the maximum valid window length during the scan.

6. Take the larger result from the two passes.

The key mental move is translating “can be fixed with one change” into “window may contain at most one wrong character.”

## 🧩 Algorithm Walkthrough
1. **Choose the pattern: Sliding Window / Two Pointers.**  
   We need the longest contiguous region satisfying a local constraint: at most one character differs from a chosen target color. Two pointers are the right abstraction because the validity of a window changes incrementally as we expand or shrink it.

2. **Define a helper for one target color.**  
   Suppose we want a window that can become all `'B'`. Then every `'R'` inside the window is a mismatch. The window is valid iff mismatch count `<= 1`.

3. **Initialize state.**  
   Set `left = 0`, `mismatches = 0`, `best = 0`. These variables maintain the current window `[left, right]`, the number of characters that would need flipping, and the longest valid window seen so far.

4. **Expand with `right`.**  
   For each character at `right`, increment `mismatches` if it is not the target color. This preserves the invariant that `mismatches` equals the number of fix-required positions in the current window.

5. **Restore validity when needed.**  
   If `mismatches > 1`, advance `left` until the window again contains at most one mismatch. When removing a mismatching character from the left edge, decrement `mismatches`. The invariant after shrinking is: current window is the longest valid window ending at `right` with this `left`.

6. **Update the answer.**  
   After each expansion/shrink cycle, compute `right - left + 1` and update `best`. This is correct because every valid window ending at `right` and starting before `left` would violate the mismatch budget.

7. **Run twice and take the max.**  
   Execute the same logic targeting `'B'`, then targeting `'R'`. Since the final uniform substring must be one of those two colors, the maximum of the two results is the global optimum.

## 📊 Worked Example
Example: `colors = "RBRRBR"`  
Trace target = all `'R'` (so `'B'` is a mismatch)

| right | char | left | mismatches | window  | best |
|------:|:----:|-----:|-----------:|:--------|-----:|
| 0 | R | 0 | 0 | `R` | 1 |
| 1 | B | 0 | 1 | `RB` | 2 |
| 2 | R | 0 | 1 | `RBR` | 3 |
| 3 | R | 0 | 1 | `RBRR` | 4 |
| 4 | B | 0 | 2 | invalid | 4 |
| 4 | B | 2 | 1 | `RRB` | 4 |
| 5 | R | 2 | 1 | `RRBR` | 4 |

At `right = 4`, the window contains two `'B'` characters relative to the all-`'R'` target, so it exceeds the one-change budget. Move `left` forward until only one mismatch remains. The best valid length seen is `4`, corresponding to `"RBRR"` or `"RRBR"`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in `O(n)` time. Each character is processed at most twice per pass: once when `right` includes it and once when `left` excludes it. With two passes, the constant factor doubles but the complexity remains linear. At `10^6` elements this is routine; at `10^9`, it is still bandwidth-bound rather than combinatorially infeasible.

### Space Complexity
The space complexity is `O(1)`. The algorithm stores only pointer indices, a mismatch counter, and the running maximum. No auxiliary arrays or maps are required. You could compress the two passes into one formulation, but it would not materially improve memory usage.

## 💡 Key Takeaways
- If the problem asks for the **longest contiguous segment** under an **at-most-k violations** rule, sliding window should be your first candidate.
- When the target state has a tiny domain, split the problem into a few simple passes instead of building a more abstract but less readable generalization.
- Be precise about what counts as a mismatch: for target `'B'`, only `'R'` increments the violation count, and vice versa.
- Update the best length only after shrinking back to a valid window; otherwise you may record invalid intervals and overcount.
- The production-grade insight is to model noisy data cleanup as a bounded-error window, which gives you single-pass, low-memory behavior suitable for streaming and high-throughput systems.

## 🚀 Variations & Further Practice
- Allow up to `k` color changes instead of one. Same sliding-window pattern, but the mismatch budget becomes a parameter and changes the shrink condition.
- Generalize from two colors to arbitrary characters and ask for the longest substring that can be made uniform with at most `k` replacements. The harder part is tracking the dominant character frequency efficiently.
- Ask for the actual substring indices, or all maximal windows, not just the length. The algorithm stays linear, but output semantics and tie-handling become the main complexity.