# Minimum Router Radius for Riverside Cafes

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Sorting, Arrays

---

## 🗂 Problem Overview
Given unsorted cafe positions and unsorted router positions on a 1D number line, compute the smallest integer radius `r` such that every cafe lies within distance `r` of at least one router. The output is a single integer: the maximum nearest-router distance across all cafes. The problem becomes non-trivial because both arrays can contain up to `2 * 10^5` elements, making an all-pairs distance check too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a large set of demand points must be matched to the nearest supply point on an ordered axis: CDN edge-to-user latency envelopes, warehouse-to-delivery-zone coverage, cellular tower planning, geospatial indexing, and time-based nearest-event lookup in observability systems. At scale, the difference between `O(n * m)` and `O(n log m)` is the difference between an online query path and an offline batch job. Sorting plus binary search turns an otherwise quadratic matching problem into a predictable, cache-friendly pipeline and enables deterministic latency under high cardinality.

## 🔍 Problem Statement
You are given two integer arrays: `cafes`, where `cafes[i]` is the position of a cafe on a 1D number line, and `routers`, where `routers[j]` is the position of an installed Wi-Fi router. A router with radius `r` covers any cafe whose absolute distance from that router is at most `r`.

Return the minimum integer radius required so that every cafe is covered by at least one router.

Constraints:
- `1 <= cafes.length, routers.length <= 2 * 10^5`
- `-10^9 <= cafes[i], routers[j] <= 10^9`
- Positions may be negative
- Duplicates are allowed in either array
- The answer fits in a 32-bit signed integer

Examples:
- `cafes = [1, 5, 9]`, `routers = [2, 8]` → `3`
- `cafes = [-4, 0, 7, 15]`, `routers = [-2, 10]` → `5`

The key constraint is input size: comparing every cafe against every router is too slow.

## 🪜 How to Solve This
1. Read the problem → the answer depends on each cafe’s **nearest** router, not all routers.
2. Brute force would compare every cafe with every router → `O(c * r)` is unacceptable at `2 * 10^5`.
3. Nearest-neighbor on a 1D line usually means **sort first**. Once routers are sorted, the closest router to any cafe must be either:
   - the first router `>= cafe`, or
   - the router immediately before it.
4. That observation suggests **binary search** for each cafe. We do not need full distance scans; we only need the insertion point in the sorted router array.
5. For each cafe, compute distance to the right candidate and left candidate, take the smaller one.
6. The global radius must cover the worst-served cafe, so take the maximum of those nearest distances.
7. This works because coverage is independent per cafe: the minimum feasible global radius is exactly the largest minimum local distance.

Once you see “nearest point on a sorted line,” binary search is the natural move.

## 🧩 Algorithm Walkthrough
1. **Sort the router positions.**  
   This is the enabling step for the **Binary Search on a sorted array** pattern. After sorting, routers have a total order, so nearest-neighbor lookup becomes local instead of global.

2. **Iterate through each cafe position.**  
   For each cafe, we need the minimum distance to any router. The invariant is: after processing `k` cafes, `answer` equals the maximum nearest-router distance among those `k` cafes.

3. **Binary search for the insertion point of the cafe in `routers`.**  
   Find the first router position `>= cafe`. This partitions routers into:
   - left side: all routers `< cafe`
   - right side: all routers `>= cafe`

4. **Check at most two candidates.**  
   The nearest router can only be:
   - `routers[idx]` if `idx` is in bounds
   - `routers[idx - 1]` if `idx > 0`  
   This is correct because any router farther left than `idx - 1` or farther right than `idx` is strictly farther away on a sorted line.

5. **Compute the cafe’s nearest distance.**  
   Take the minimum of the valid candidate distances. Handle edge cases where the cafe lies before the first router or after the last router.

6. **Update the global answer.**  
   Set `answer = max(answer, nearestDistance)`.  
   This preserves the invariant that `answer` is the minimum radius needed to cover all cafes processed so far.

7. **Return `answer`.**  
   The final value is the smallest radius that covers every cafe, because any smaller radius would fail for the cafe with the maximum nearest-router distance.

## 📊 Worked Example
Example: `cafes = [-4, 0, 7, 15]`, `routers = [-2, 10]`

Sorted routers: `[-2, 10]`

| Cafe | Insertion Index (`first >= cafe`) | Left Router | Right Router | Nearest Distance | Running Answer |
|------|-----------------------------------|-------------|--------------|------------------|----------------|
| -4   | 0                                 | —           | -2           | 2                | 2              |
| 0    | 1                                 | -2          | 10           | min(2, 10) = 2   | 2              |
| 7    | 1                                 | -2          | 10           | min(9, 3) = 3    | 3              |
| 15   | 2                                 | 10          | —            | 5                | 5              |

Trace:
1. `-4` is left of all routers, so only `-2` matters.
2. `0` falls between `-2` and `10`; nearest is `-2`.
3. `7` also falls between them; nearest is `10`.
4. `15` is right of all routers, so only `10` matters.

Final answer: `5`.

## ⏱ Complexity Analysis
### Time Complexity
Sorting routers costs `O(m log m)`, where `m = routers.length`. Then each of `n` cafes performs a binary search over routers in `O(log m)`, for total time `O(m log m + n log m)`. This scales comfortably to millions of elements, while quadratic approaches collapse long before `10^9` comparisons.

### Space Complexity
Space is `O(1)` auxiliary if sorting in place is allowed, excluding the sort implementation’s internal stack or buffer. The dominant storage is the input arrays themselves. You could sort a copied router array instead, but that trades immutability for `O(m)` extra space.

## 💡 Key Takeaways
- If the problem asks for the nearest element on a 1D line and the input is unsorted, “sort + binary search neighbors” should be an immediate candidate.
- When the final answer is “minimum global threshold covering all items,” look for a per-item local metric and then take a max or min reduction over it.
- The binary search result is an insertion point, not necessarily an exact match; you must inspect both adjacent routers.
- Boundary cases matter: cafes before the first router or after the last router have only one valid nearest-router candidate.
- In production systems, pre-sorting reference points converts repeated nearest-match queries from quadratic scans into stable logarithmic lookups.

## 🚀 Variations & Further Practice
- **Return per-cafe nearest router assignments instead of just the radius.** Same core idea, but now tie-breaking and output reconstruction matter.
- **Routers can be added dynamically between queries.** Static sorting is no longer enough; this pushes toward balanced BSTs, interval trees, or ordered sets.
- **Minimize the number of routers needed for a fixed radius.** This flips the optimization direction and becomes a greedy coverage problem rather than nearest-neighbor lookup.