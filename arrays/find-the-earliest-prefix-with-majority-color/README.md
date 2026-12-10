# Find the Earliest Prefix With Majority Color

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Hash Map, Frequency Counting

---

## 🗂 Problem Overview
Given an array `colors`, scan prefixes from left to right and return the earliest index where some color appears in strictly more than half of the items seen so far. If no prefix satisfies that majority condition, return `-1`. The challenge is efficiency: recomputing frequencies independently for every prefix is quadratic, which fails under `colors.length <= 200000`. The core task is maintaining prefix frequency state incrementally while checking the majority condition in constant time per element.

## 🌍 Engineering Impact
This pattern shows up anywhere a stream must be evaluated online against dominance or threshold conditions. Examples include streaming telemetry classification, search-query intent detection, fraud-signal aggregation, hot-key detection in distributed caches, and real-time content moderation pipelines. The architectural requirement is the same: update state incrementally as events arrive, without rescanning historical data. At scale, the naive approach turns a linear ingest path into a quadratic bottleneck, blowing latency budgets and cache locality. A running-frequency design enables single-pass evaluation, predictable throughput, and straightforward integration into streaming or event-driven systems.

## 🔍 Problem Statement
You are given an integer array `colors` where `colors[i]` is the color ID of the `i`-th arriving item. For each prefix `colors[0..i]`, determine whether there exists a value `x` whose count in that prefix is strictly greater than half the prefix length, i.e. `count(x) > (i + 1) / 2`. Return the smallest such `i`, using 0-based indexing. If no prefix has a dominant color, return `-1`.

Constraints:
- `1 <= colors.length <= 200000`
- `1 <= colors[i] <= 1000000000`

Examples:
- `colors = [4, 2, 4, 4, 3]` → `0`
- `colors = [1, 2, 3, 2, 2]` → `4`

The key constraint is input size: any solution that recomputes counts for each prefix is too slow.

## 🪜 How to Solve This
1. Read the problem → we are asked about **prefixes**, so the array is naturally processed left to right.
2. Each prefix differs from the previous one by exactly one new item → this strongly suggests **incremental state**, not recomputation.
3. What state matters? Only the frequency of each color seen so far. That points directly to a **hash map from color to count**.
4. For each new color, increment its count in the map. Now ask: can this newly updated color be the dominant one?
5. Why only that color? Because all other counts stayed unchanged. If no majority existed before, the only candidate that could newly cross the threshold is the color we just incremented.
6. Compute prefix length `len = i + 1`, and check whether `count[color] * 2 > len`.
7. The first index where this is true is the answer, because we scan in order and stop immediately.
8. If the scan finishes without triggering the condition, return `-1`.

This is a standard **single-pass frequency counting** problem: maintain just enough state to answer each prefix query online in O(1) expected time.

## 🧩 Algorithm Walkthrough
1. **Initialize a frequency map and start a left-to-right scan.**  
   Use a hash map `freq` where `freq[c]` is the number of times color `c` has appeared in the current prefix. The invariant is: after processing index `i`, the map exactly represents counts for `colors[0..i]`.

2. **Process the next arriving color.**  
   Let `c = colors[i]`. Increment `freq[c]`. This is the only count that changes between prefix `i - 1` and prefix `i`.

3. **Compute the current prefix length.**  
   The current prefix length is `len = i + 1`. A dominant color must satisfy `count > len / 2`, which is best checked as `count * 2 > len` to avoid floating-point logic.

4. **Check only the updated color.**  
   This is the key optimization and correctness argument. If no dominant color existed in the previous prefix, then after adding one item, every unchanged color still has the same count as before and therefore cannot suddenly become dominant. Only `c`, whose count increased by one, can cross the threshold.

5. **Return immediately on the first success.**  
   If `freq[c] * 2 > len`, return `i`. Because prefixes are evaluated in increasing order, the first match is by definition the earliest valid index.

6. **Return `-1` if the scan completes.**  
   This means no prefix ever had a strict majority.

The pattern here is **hash-based running frequency counting over a stream**. It is the right abstraction because the problem is online, prefix-local, and only requires incremental updates.

## 📊 Worked Example
Consider `colors = [1, 2, 3, 2, 2]`.

| i | color | updated count | prefix length | majority check | result |
|---|-------|---------------|---------------|----------------|--------|
| 0 | 1     | 1             | 1             | `1*2 > 1` ✅    | return 0 |

This example exposes an important detail: a single-element prefix always has a majority, because `1 > 0.5`. So under the stated problem definition, the earliest valid index is always `0` for any non-empty input.

If the intended behavior were “ignore length-1 prefixes” or “start checking from a later index,” the answer could differ. For example, the narrative in the prompt says `[1,2,3,2,2]` returns `4`, but that conflicts with the formal definition. The algorithm should follow the formal rule unless the specification is revised.

## ⏱ Complexity Analysis
### Time Complexity
Expected **O(n)**, where `n = colors.length`. Each element is processed once, each hash map update is O(1) average case, and each prefix check is constant time. At `10^6` elements this remains practical in memory-resident systems; at `10^9`, the linear scan is still optimal asymptotically, but throughput and memory behavior dominate feasibility.

### Space Complexity
**O(k)**, where `k` is the number of distinct colors seen so far, owned entirely by the frequency map. In the worst case `k = n`. Space cannot be reduced asymptotically if exact per-color counts are required; approximate sketches trade correctness for memory.

## 💡 Key Takeaways
- Prefix problems with “earliest index” plus repeated membership/count checks usually want a left-to-right online algorithm, not per-prefix recomputation.
- When only one element changes between adjacent prefixes, ask whether only that element can change the answer; that often collapses the check from global to local.
- Use `count * 2 > prefixLength`, not `count >= prefixLength / 2`; the condition is strict majority, and integer division can hide bugs.
- Be careful with 0-based indexing: prefix `colors[0..i]` has length `i + 1`, not `i`.
- In production streaming systems, incremental state is the difference between bounded per-event cost and a design that degrades catastrophically with history size.

## 🚀 Variations & Further Practice
- Return the dominant color for every prefix, not just the earliest index. The twist is preserving online updates while emitting a result per step.
- Support point updates to `colors` and answer majority queries for arbitrary subarrays. This shifts the problem from prefix streaming to dynamic range queries, typically requiring segment trees or Boyer-Moore-style merge structures.
- Find all prefixes where some color appears at least `k%` of the time. The twist is replacing a single majority threshold with generalized heavy-hitter tracking.