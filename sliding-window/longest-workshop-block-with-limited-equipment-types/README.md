# Longest Workshop Block With Limited Equipment Types

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given a time-ordered array of equipment types and an integer `k`, find the maximum length of any contiguous block containing at most `k` distinct strings. You must preserve order and only consider continuous ranges, so sorting or regrouping is invalid. The challenge is maintaining this constraint efficiently across up to `100000` elements without re-scanning every candidate subarray, which rules out naive quadratic enumeration.

## 🌍 Engineering Impact
This pattern shows up anywhere systems must enforce bounded diversity over a moving stream: per-tenant rate-limiter buckets, observability pipelines limiting active label cardinality, search/session analytics over event streams, and real-time scheduling windows with constrained resource classes. At scale, brute-force window validation collapses under throughput and latency targets because each boundary shift triggers repeated recounting. A sliding window with incremental state turns an otherwise quadratic scan into a linear pass, enabling online processing, predictable memory growth, and straightforward integration into streaming or near-real-time services.

## 🔍 Problem Statement
You are given an array `equipment` where `equipment[i]` is the equipment type used during minute `i`, and an integer `k`. Return the length of the longest contiguous subarray containing no more than `k` distinct equipment types.

Constraints:
- `1 <= equipment.length <= 100000`
- `0 <= k <= equipment.length`
- `1 <= equipment[i].length <= 20`
- `equipment[i]` contains lowercase English letters

Important edge cases:
- If `k == 0`, no equipment types are allowed, so the answer is `0`.
- Repeated occurrences of the same string count as one distinct type.
- Only contiguous time blocks are valid.

Examples:
- `equipment = ["camera","laptop","camera","tablet","camera","laptop"]`, `k = 2` → `3`
- `equipment = ["drill","drill","saw","saw","saw","meter","drill"]`, `k = 2` → `5`

The scale constraint is the key driver: checking every subarray is too expensive, so the solution must update validity incrementally.

## 🪜 How to Solve This
1. Read the problem → we need the longest **contiguous** segment under a constraint on **distinct values**. That immediately suggests a window, not sorting or grouping globally.

2. Ask what changes when the window grows by one minute → only one equipment type is added. That means we can maintain a frequency map instead of recomputing distinct counts from scratch.

3. Expand the right boundary one step at a time → if the window still has at most `k` distinct types, it remains valid and is a candidate answer.

4. If adding the new item pushes us above `k` distinct types → the window is invalid, so move the left boundary forward until validity is restored.

5. Why this works → every index enters the window once and leaves once. We never need to revisit old subarrays because shrinking is only done to recover the invariant.

6. Data structure choice → a hash map from equipment type to count gives constant-time updates for add/remove and lets us know when a type becomes newly present or disappears entirely.

This is the standard sliding-window mental model: grow optimistically, shrink only when forced.

## 🧩 Algorithm Walkthrough
1. **Handle the trivial edge case.**  
   If `k == 0`, return `0` immediately. No non-empty window can satisfy the constraint.

2. **Initialize the sliding window state.**  
   Use two pointers: `left = 0` and iterate `right` from `0` to `n - 1`. Maintain a hash map `freq` storing counts of equipment types inside the current window. The invariant is: `freq` exactly reflects `equipment[left..right]`.

3. **Expand the window to the right.**  
   For each `equipment[right]`, increment its count in `freq`. If this is the first occurrence in the window, the number of distinct types increases by one. This is the only way distinctness changes during expansion.

4. **Restore validity when needed.**  
   While the window contains more than `k` distinct types, move `left` forward. Decrement `freq[equipment[left]]`; if its count drops to zero, remove that key from the map. This maintains the invariant that the map contains only active types in the current window.

5. **Record the best valid window.**  
   After shrinking, the window is guaranteed valid: it has at most `k` distinct types. Compute `right - left + 1` and update the maximum length.

6. **Why this pattern fits.**  
   This is a classic **Two Pointers / Sliding Window** problem because the validity of a range can be maintained incrementally as boundaries move. The key property is monotonic repair: once a window is invalid, advancing `left` is the only operation needed to make it valid again.

7. **Correctness intuition.**  
   Every maximal valid window ending at `right` is considered after the shrink loop. Since all possible right endpoints are processed, the global maximum is found.

## 📊 Worked Example
Example: `equipment = ["camera","laptop","camera","tablet","camera","laptop"]`, `k = 2`

| right | item      | action                          | left | freq                              | best |
|------:|-----------|----------------------------------|-----:|-----------------------------------|-----:|
| 0     | camera    | add                              | 0    | {camera: 1}                       | 1    |
| 1     | laptop    | add                              | 0    | {camera: 1, laptop: 1}            | 2    |
| 2     | camera    | add                              | 0    | {camera: 2, laptop: 1}            | 3    |
| 3     | tablet    | add, now 3 distinct → shrink     | 2    | {camera: 1, tablet: 1}            | 3    |
| 4     | camera    | add                              | 2    | {camera: 2, tablet: 1}            | 3    |
| 5     | laptop    | add, now 3 distinct → shrink     | 4    | {camera: 1, laptop: 1}            | 3    |

The longest valid window length is `3`, for example `["camera","laptop","camera"]`.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)` where `n = equipment.length`. Each element is added to the window once when `right` advances and removed at most once when `left` advances. Hash map updates dominate and are constant-time on average. At `10^6` elements this remains practical; at `10^9`, throughput and memory locality become the real bottlenecks, not asymptotic behavior.

### Space Complexity
`O(min(n, k))` in practice, or more precisely `O(d)` where `d` is the number of distinct equipment types in the current window. The hash map owns the extra space. You cannot reduce this much further without losing constant-time distinct-count maintenance.

## 💡 Key Takeaways
- If the problem asks for a **longest contiguous range** under a **bounded distinct-count** constraint, think sliding window plus frequency map immediately.
- When validity can be restored only by moving the left boundary forward, that monotonic behavior is a strong Two Pointers signal.
- Do not update the answer before shrinking; only windows with `distinct <= k` are valid.
- When a frequency drops to zero, remove the key or decrement the distinct counter correctly; stale keys are a common bug source.
- The production-grade insight is incremental state maintenance: recompute nothing you can update locally as the stream advances.

## 🚀 Variations & Further Practice
- **Longest substring with at most `k` distinct characters**: same pattern, but over a string; the twist is tighter constant-factor optimization and character-domain assumptions.
- **Minimum window substring**: still sliding window, but now you optimize for the smallest valid range and track required counts, not just distinctness.
- **Subarrays with exactly `k` distinct values**: harder because “exactly” is awkward directly; the standard trick is `atMost(k) - atMost(k - 1)`.