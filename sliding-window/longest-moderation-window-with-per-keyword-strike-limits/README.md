# Longest Moderation Window With Per-Keyword Strike Limits

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Frequency Counting

---

## 🗂 Problem Overview
Given a chronological array of keyword strings `flags` and an integer `limit`, find the maximum length of a contiguous subarray where every distinct keyword appears at most `limit` times. The output is a single integer: the longest valid window size. The challenge is scale: with up to `2 * 10^5` elements, checking every subarray or recomputing frequencies repeatedly is too expensive, so the solution must update validity incrementally as the window moves.

## 🌍 Engineering Impact
This pattern shows up in streaming moderation pipelines, per-tenant rate limiting, search query sessionization, fraud-event batching, and log analytics. The common requirement is to maintain a maximal contiguous segment under per-key frequency constraints without replaying history. At production scale, naive rescans turn linear ingestion into quadratic collapse, blowing latency budgets and cache behavior. A sliding-window plus frequency map design enables single-pass processing, bounded state tied to the active window, and predictable throughput under bursty skewed distributions where a few hot keys dominate the stream.

## 🔍 Problem Statement
You are given an array `flags` of lowercase strings, where `flags[i]` is the violation keyword for the `i`-th flagged post, and an integer `limit`. Return the length of the longest contiguous subarray `flags[l..r]` such that every distinct keyword in that subarray appears no more than `limit` times.

Constraints:

- `1 <= flags.length <= 2 * 10^5`
- `1 <= flags[i].length <= 20`
- `flags[i]` contains only lowercase English letters
- `1 <= limit <= flags.length`

Examples:

- `flags = ["spam","abuse","spam","scam","abuse","spam"], limit = 2` → `5`
- `flags = ["phish","phish","phish","bot","bot","malware"], limit = 1` → `3`

The key constraint is input size. Since there are `O(n^2)` contiguous subarrays, any approach that validates each candidate window independently will time out. The algorithm must preserve frequency state while moving through the array once.

## 🪜 How to Solve This
1. Read the requirement carefully → the subarray must be **contiguous**, so this is not a global counting problem. Sorting or regrouping destroys the ordering constraint.

2. Notice the rule is local to a window: every keyword count inside the current batch must stay `<= limit`. That strongly suggests maintaining a moving window instead of recomputing counts from scratch.

3. Expand the window to the right one post at a time. Each addition changes exactly one keyword count, so validity can only be broken by that newly added keyword.

4. Once a keyword exceeds `limit`, the current window is invalid. The only way to restore validity while preserving contiguity is to move the left boundary rightward, decrementing counts until the violating keyword is back within the limit.

5. Track the maximum valid window length after each repair. Because each index enters and leaves the window at most once, the process is linear.

6. Data structure choice follows directly: use a hash map from keyword → count, plus two pointers `left` and `right`.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` representing the current contiguous batch under consideration. This abstraction is correct because the problem asks for the longest contiguous segment satisfying a monotonic constraint: shrinking a window cannot increase any keyword frequency.

2. **Track frequencies with a hash map.**  
   When `right` advances, increment `count[flags[right]]`. This records the exact state of the active window without rescanning it.

3. **Detect the only possible violation.**  
   After adding `flags[right]`, only that keyword’s count could have crossed `limit`. No other count changed, so no other keyword can become newly invalid at this step.

4. **Repair the window by moving `left`.**  
   While `count[flags[right]] > limit`, decrement `count[flags[left]]` and increment `left`. This preserves the invariant that the map always matches the contents of `[left, right]`.

5. **Maintain the core invariant.**  
   After the repair loop finishes, every keyword in the window has frequency `<= limit`. That means `[left, right]` is valid, and its length is a legitimate candidate answer.

6. **Update the maximum length.**  
   Compute `right - left + 1` and compare it with the best seen so far. Because every valid window ending at `right` with a smaller left boundary would have been invalid, this is the longest valid window ending at `right`.

7. **Why this is optimal.**  
   Each element is added once and removed at most once. The algorithm avoids nested rescans and converts a combinatorial search over subarrays into a single linear pass.

## 📊 Worked Example
Example: `flags = ["spam","abuse","spam","scam","abuse","spam"]`, `limit = 2`

| right | flags[right] | action | left | counts | valid len | best |
|---|---|---|---:|---|---:|---:|
| 0 | spam | add spam | 0 | {spam:1} | 1 | 1 |
| 1 | abuse | add abuse | 0 | {spam:1, abuse:1} | 2 | 2 |
| 2 | spam | add spam | 0 | {spam:2, abuse:1} | 3 | 3 |
| 3 | scam | add scam | 0 | {spam:2, abuse:1, scam:1} | 4 | 4 |
| 4 | abuse | add abuse | 0 | {spam:2, abuse:2, scam:1} | 5 | 5 |
| 5 | spam | add spam → spam=3, invalid | 0 | {spam:3, abuse:2, scam:1} | - | 5 |
| 5 | spam | shrink: remove flags[0]=spam | 1 | {spam:2, abuse:2, scam:1} | 5 | 5 |

Final answer: `5`. The longest valid window is indices `[0..4]`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` expected time, where `n = flags.length`. Each post enters the window once when `right` advances and leaves at most once when `left` advances. Hash map increments and decrements dominate. At `10^6` elements this remains practical; at `10^9`, linear time is still expensive but fundamentally the right asymptotic shape for streaming-scale processing.

### Space Complexity
`O(k)` where `k` is the number of distinct keywords in the current window, bounded by `n`. The hash map owns essentially all auxiliary space. It cannot be reduced asymptotically without losing constant-time frequency updates; trading it away usually forces rescans or more specialized encoding assumptions.

## 💡 Key Takeaways
- If the problem asks for the **longest contiguous segment** under a frequency constraint, think sliding window before considering prefix sums or sorting.
- If validity changes only when one element is added or removed, that is a strong signal that a hash map plus two pointers will give an incremental solution.
- Shrink only while the newly added keyword exceeds `limit`; checking all keys on every step is unnecessary and degrades performance.
- Be precise with window length: after repair, the valid size is `right - left + 1`, not `right - left`.
- In production systems, this pattern is a general template for enforcing per-key limits over ordered streams with bounded mutable state and predictable throughput.

## 🚀 Variations & Further Practice
- Allow **different limits per keyword** via a map `keyword -> limit`; same window pattern, but validity depends on per-key thresholds instead of one global bound.
- Find the longest window where **at most `m` distinct keywords** appear; the twist is constraining cardinality rather than per-key frequency.
- Find the longest window where **replacing up to `k` items** can make it valid; the harder part is tracking a repair budget instead of enforcing strict counts directly.