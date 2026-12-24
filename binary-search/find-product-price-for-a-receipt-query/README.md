# Find Product Price for a Receipt Query

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Array, Searching

---

## 🗂 Problem Overview
Given a sorted array of product prices and a list of receipt query amounts, return the index of a price equal to each query, or `-1` if no exact match exists. The output is one answer per query. The non-trivial constraint is scale: both arrays can be large, so repeated linear scans are too expensive. The sorted input is the key signal that each lookup should use binary search in `O(log n)` time.

## 🌍 Engineering Impact
This pattern shows up anywhere a read-heavy system performs exact lookups over sorted data: catalog services resolving price points, time-series systems locating exact timestamps, compiler symbol tables over sorted identifiers, storage engines probing immutable SSTables, and search infrastructure mapping IDs to ranked postings. At small scale, linear scans are invisible; at large scale, they dominate latency and CPU. Binary search turns sorted structure into predictable logarithmic lookup cost, enabling batch query handling, lower tail latency, and simpler capacity planning without introducing heavier indexing structures.

## 🔍 Problem Statement
You are given:

- `prices`: a sorted array in non-decreasing order
- `queries`: an array of receipt amounts to look up

For each query, return an index `i` such that `prices[i] == query`. If no such index exists, return `-1`. If the value appears multiple times, any valid index is acceptable.

Constraints:

- `1 <= prices.length <= 100000`
- `1 <= queries.length <= 100000`
- `0 <= prices[i], queries[i] <= 1000000000`
- `prices` is sorted in non-decreasing order

Examples:

- `prices = [5, 12, 18, 21, 30]`, `queries = [18, 7, 30]` → `[2, -1, 4]`
- `prices = [3, 3, 8, 10, 14]`, `queries = [3, 14, 9]` → `[0, 4, -1]`

The decisive constraint is that `prices` is already sorted. That rules out linear search as the intended approach and points directly to binary search for each query.

## 🪜 How to Solve This
1. Read the problem → we need repeated exact lookups, not aggregation, sorting, or range computation.

2. Notice the strongest signal: `prices` is already sorted. A sorted array plus exact membership query is the classic trigger for binary search.

3. Ask what the naive solution costs → for each query, scan all prices. That is `O(n * q)`, which becomes unacceptable when both arrays approach `100000`.

4. Replace each scan with a binary search:
   - Compare the query with the middle price.
   - If equal, return the index.
   - If the query is smaller, discard the right half.
   - If larger, discard the left half.

5. Repeat this independently for every query and collect results.

6. Duplicates do not complicate the core problem because any matching index is valid. That means we do not need lower-bound or upper-bound logic unless the specification asks for first or last occurrence.

7. The reasoning is simple: sorted order lets us eliminate half the remaining search space on every comparison, giving `O(log n)` per query with constant extra space.

## 🧩 Algorithm Walkthrough
**Pattern:** Binary Search

Binary search is the right abstraction because the array is sorted and the task is exact lookup. The core invariant is that if the target exists, it must remain inside the current search interval.

1. Initialize an empty result array.  
   We need one output per query, in the same order as input queries.

2. For each query amount, start a binary search on `prices`.  
   Set `left = 0` and `right = prices.length - 1`.  
   Invariant: if the target exists, it lies within `[left, right]`.

3. Compute `mid = left + Math.floor((right - left) / 2)`.  
   This avoids overflow in languages where `left + right` may exceed integer bounds.

4. Compare `prices[mid]` with the query.  
   - If equal, append `mid` to the result and stop this search.  
   - If `prices[mid] < query`, move `left = mid + 1`. Everything at or left of `mid` is too small.  
   - If `prices[mid] > query`, move `right = mid - 1`. Everything at or right of `mid` is too large.

5. Continue until `left > right`.  
   At that point, the interval is empty, so the target cannot exist. Append `-1`.

6. Repeat for all queries.  
   Correctness follows from preserving the interval invariant on every step and only discarding regions that cannot contain the target.

Because duplicates are allowed and any valid index is acceptable, the first equality check can return immediately without further refinement.

## 📊 Worked Example
Take `prices = [5, 12, 18, 21, 30]` and query `18`.

| Step | left | right | mid | prices[mid] | Action |
|---|---:|---:|---:|---:|---|
| 1 | 0 | 4 | 2 | 18 | Match found, return 2 |

Now query `7`:

| Step | left | right | mid | prices[mid] | Action |
|---|---:|---:|---:|---:|---|
| 1 | 0 | 4 | 2 | 18 | `18 > 7`, move right to 1 |
| 2 | 0 | 1 | 0 | 5 | `5 < 7`, move left to 1 |
| 3 | 1 | 1 | 1 | 12 | `12 > 7`, move right to 0 |

Now `left = 1`, `right = 0`, so the interval is empty. Return `-1`.

For query `30`:

- Start with `mid = 2` → `18 < 30`, search right half.
- Next `mid = 3` → `21 < 30`, search right half.
- Next `mid = 4` → `30 == 30`, return `4`.

Final output: `[2, -1, 4]`.

## ⏱ Complexity Analysis
### Time Complexity
For each query, binary search performs `O(log n)` comparisons over the sorted `prices` array. Across `q` queries, total time is `O(q log n)`. At `10^6` elements, lookup depth is about 20 comparisons; at `10^9`, about 30. That logarithmic growth is why this approach remains operationally cheap as catalogs scale.

### Space Complexity
The search itself uses `O(1)` auxiliary space per query. Total output storage is `O(q)` because the result array holds one answer for each query. Space cannot be reduced below that unless results are streamed instead of materialized, trading simplicity for interface complexity.

## 💡 Key Takeaways
- A sorted array plus repeated exact-match lookups is a strong signal for binary search instead of linear scanning.
- If constraints allow `10^5` to `10^6` scale and the input is already ordered, expect the intended solution to exploit that ordering.
- Use `mid = left + (right - left) / 2` to avoid overflow-prone midpoint calculation in fixed-width integer languages.
- Be precise about loop conditions and interval updates; `left = mid + 1` and `right = mid - 1` are what prevent infinite loops.
- In production systems, preserving sorted structure often eliminates the need for heavier indexing, giving predictable low-latency reads with minimal memory overhead.

## 🚀 Variations & Further Practice
- Return the **first** or **last** occurrence of a duplicated price. The twist is that equality no longer ends the search; you must continue toward one boundary.
- Return the **insertion position** for each query if no exact match exists. This becomes a lower-bound search rather than pure membership testing.
- Extend from exact lookup to **range counting**: for each query interval `[L, R]`, count how many prices fall inside it using two boundary binary searches.