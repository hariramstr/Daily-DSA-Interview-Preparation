# Longest Checkout Segment With At Most K Price Overrides

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Frequency Counting

---

## 🗂 Problem Overview
Given an integer array `prices` and an integer `k`, find the maximum length of a contiguous segment that can be made uniform by changing at most `k` elements. For any window, the cheapest way to make all values equal is to keep the most frequent category and override the rest. The challenge is to compute the longest valid window efficiently under input sizes up to `100000`, where brute-force enumeration of all subarrays is too slow.

## 🌍 Engineering Impact
This pattern shows up anywhere a system needs the longest recent interval that is “close enough” to a dominant state: noisy telemetry streams, fraud or anomaly suppression windows, clickstream session normalization, log classification, and packet inspection pipelines. At scale, the difference between rescanning every candidate interval and maintaining incremental window state is the difference between linear throughput and collapse under load. The sliding-window plus frequency-count approach enables single-pass processing, bounded per-event work, and predictable latency—properties that matter in streaming systems, online analytics, and real-time operational dashboards.

## 🔍 Problem Statement
You are given an array `prices` where `prices[i]` is the category code of the `i`-th scanned item, and an integer `k` representing the maximum number of allowed overrides. Return the length of the longest contiguous segment such that, after changing at most `k` elements inside that segment, all elements in the segment become equal.

For any window, the number of required overrides is:

`window_length - max_frequency_in_window`

A window is valid if that value is `<= k`.

Constraints:

- `1 <= prices.length <= 100000`
- `0 <= prices[i] <= 100000`
- `0 <= k <= prices.length`

Examples:

- `prices = [4,4,2,4,3,4,4], k = 1` → `4`
- `prices = [1,2,2,2,1,1,2], k = 2` → `5`

The key constraint is array length up to `100000`, which rules out checking every subarray in `O(n^2)` or worse.

## 🪜 How to Solve This
1. Read the requirement carefully → we need the **longest contiguous** segment, so sorting is irrelevant because order must be preserved.

2. Ask what makes a window valid → if one category appears `maxFreq` times in the window, then every other item would need to be overridden. So required overrides are `windowSize - maxFreq`.

3. That immediately suggests a sliding window → expand the right boundary while tracking frequencies, and only shrink from the left when the window becomes invalid.

4. We need `maxFreq` for the current window → maintain a frequency map and update the count for `prices[right]` as the window grows.

5. Important optimization → keep a running `maxFreq` that only increases. Even if it becomes stale after shrinking, correctness still holds because it only delays shrinking, never causes us to miss the optimal answer.

6. Once the window satisfies `windowSize - maxFreq <= k`, record its length and continue. Each index enters and leaves the window at most once, giving linear time.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` over `prices`. This is the right abstraction because validity depends on a contiguous range and can be updated incrementally as the range grows or shrinks.

2. **Track per-category frequency inside the current window.**  
   Use a hash map or array-based counter keyed by category code. When `right` advances, increment `freq[prices[right]]`.

3. **Maintain `maxFreq`, the highest frequency seen for any value in the active window growth path.**  
   Update it as:  
   `maxFreq = max(maxFreq, freq[prices[right]])`  
   This captures the dominant category candidate for the current or recent window.

4. **Check validity using the invariant:**  
   `windowSize - maxFreq <= k`  
   If false, the window needs too many overrides, so move `left` forward and decrement `freq[prices[left]]` until the condition holds again.

5. **Why stale `maxFreq` is acceptable.**  
   After shrinking, `maxFreq` may no longer equal the true maximum frequency in the current window. That is fine: it may temporarily make the window look more valid than it really is, but it never causes the algorithm to miss the optimal length. The standard proof relies on the fact that `right` only moves forward and `maxFreq` only increases, preserving amortized linear behavior.

6. **Update the answer after restoring validity.**  
   Record `max(answer, right - left + 1)`.

7. **Termination and correctness.**  
   Every element is added once and removed at most once. The algorithm explores all maximal valid windows reachable under this invariant, so the recorded maximum is the correct answer.

## 📊 Worked Example
Example: `prices = [4,4,2,4,3,4,4], k = 1`

| right | prices[right] | freq summary     | maxFreq | left | window         | size | valid? |
|------:|---------------:|------------------|--------:|-----:|----------------|-----:|:------:|
| 0     | 4              | {4:1}            | 1       | 0    | [4]            | 1    | yes    |
| 1     | 4              | {4:2}            | 2       | 0    | [4,4]          | 2    | yes    |
| 2     | 2              | {4:2,2:1}        | 2       | 0    | [4,4,2]        | 3    | yes    |
| 3     | 4              | {4:3,2:1}        | 3       | 0    | [4,4,2,4]      | 4    | yes    |
| 4     | 3              | {4:3,2:1,3:1}    | 3       | 0    | [4,4,2,4,3]    | 5    | no     |
|       | shrink         | {4:2,2:1,3:1}    | 3       | 1    | [4,2,4,3]      | 4    | yes    |
| 5     | 4              | {4:3,2:1,3:1}    | 3       | 1    | [4,2,4,3,4]    | 5    | no     |
|       | shrink         | {4:2,2:1,3:1}    | 3       | 2    | [2,4,3,4]      | 4    | yes    |

Maximum valid length observed: `4`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)`. Each item is processed once when the right pointer expands the window and at most once when the left pointer shrinks it. Frequency updates are `O(1)` average-case. At `10^6` elements this remains practical; at `10^9`, linear work is still large but fundamentally the right asymptotic shape for streaming-scale processing.

### Space Complexity
`O(m)`, where `m` is the number of distinct category codes present in the current scan, bounded by `min(n, 100001)`. The frequency table owns the space. If the value domain is known and dense, an array can replace a hash map for lower constant factors at the cost of fixed-size allocation.

## 💡 Key Takeaways
- If the prompt asks for the longest contiguous range that stays valid under a bounded number of edits, replacements, or violations, think sliding window immediately.
- If validity can be expressed as `window_size - best_group_count <= budget`, the problem is usually a frequency-counting window, not DP or brute force.
- The most common bug is shrinking on the wrong condition; the invalid case is strictly `windowSize - maxFreq > k`.
- Another common trap is mishandling window length as `right - left` instead of `right - left + 1`.
- In production code, this pattern matters because incremental state maintenance turns expensive repeated recomputation into predictable single-pass processing.

## 🚀 Variations & Further Practice
- **Longest Repeating Character Replacement**: same core pattern on strings; the twist is recognizing that characters are just a smaller key space for the same frequency-window invariant.
- **Max Consecutive Ones III**: binary specialization where the “non-dominant” count collapses to counting zeros, simplifying the frequency model.
- **Longest Subarray with Absolute Diff Less Than or Equal to Limit**: still a sliding window, but validity depends on dynamic min/max rather than frequency, requiring monotonic deques instead of a hash map.