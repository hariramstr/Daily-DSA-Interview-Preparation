# Find the First Toll Booth Reaching a Vehicle Height

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Array, Lower Bound

---

## 🗂 Problem Overview
Given a sorted array `clearances`, return the smallest index `i` such that `clearances[i] >= h`, where `h` is the incoming vehicle height. If no booth satisfies that condition, return `-1`. The challenge is not checking for exact equality, but finding the leftmost valid position in a monotonic array. That monotonicity makes binary search the intended solution, reducing query time from linear to logarithmic.

## 🌍 Engineering Impact
This is the same lower-bound lookup used in production indexing and scheduling systems. Search engines use it to find the first posting list entry at or beyond a document ID; compilers use it in sorted symbol metadata; rate-limiters and quota systems use it to find the first threshold bucket meeting a request size. At scale, replacing linear scans with logarithmic boundary search changes tail latency and CPU cost materially, especially for hot-path queries over large immutable arrays. The deeper lesson is exploiting sorted structure rather than re-deriving answers through repeated scans.

## 🔍 Problem Statement
You are given a sorted integer array `clearances` of length `n`, where `clearances[i]` is the maximum clearance height of the `i`-th toll booth and the values are in non-decreasing order. Given a vehicle height `h`, return the smallest index `i` such that `clearances[i] >= h`. If every booth has clearance smaller than `h`, return `-1`.

Constraints:

- `1 <= clearances.length <= 10^5`
- `1 <= clearances[i] <= 10^9`
- `clearances` is sorted in non-decreasing order
- `1 <= h <= 10^9`

Examples:

- `clearances = [8, 9, 11, 11, 15], h = 10` → `2`
- `clearances = [4, 6, 6, 7], h = 8` → `-1`

The key constraint is that the array is already sorted. That makes a lower-bound binary search the right algorithmic choice instead of a full scan.

## 🪜 How to Solve This
1. Read the requirement carefully → this is not “find `h`” and not “find any booth that works.” It is “find the first booth whose clearance is at least `h`.”
2. Notice the array is sorted in non-decreasing order → that means the predicate `clearances[i] >= h` is monotonic: once it becomes true, it stays true for all later indices.
3. Monotonic predicate over indices → think binary search, specifically a **lower bound** search.
4. Define the search space as all indices in the array. At each midpoint:
   - If `clearances[mid] >= h`, the answer could be `mid` or something earlier, so move left.
   - If `clearances[mid] < h`, `mid` cannot be the answer, so move right.
5. Keep shrinking until the search space collapses to the first valid position.
6. After the loop, verify whether that position is still inside the array. If not, every clearance was too small, so return `-1`.

The key mental move is recognizing “leftmost index satisfying a condition” as lower bound, not generic binary search for equality.

## 🧩 Algorithm Walkthrough
1. **Identify the pattern: Lower Bound Binary Search.**  
   The array is sorted, and the boolean condition `clearances[i] >= h` transitions from false to true at most once. That single transition point is exactly what lower-bound binary search finds.

2. **Initialize two pointers over the full search interval.**  
   Set `left = 0` and `right = n - 1`. Also keep an `answer = -1` or use a half-open interval formulation that converges directly to the insertion point. The invariant is that any valid answer must lie within the current interval or in the recorded candidate.

3. **Pick the midpoint safely.**  
   Compute `mid = left + (right - left) / 2`. This avoids overflow in languages with fixed-width integers and is the standard production-safe midpoint formula.

4. **Evaluate the monotonic predicate at `mid`.**  
   If `clearances[mid] >= h`, then `mid` is a valid booth. But it may not be the first one, so record it as a candidate and continue searching the left half. This preserves the invariant that `answer`, if set, is valid.

5. **Discard impossible regions aggressively.**  
   If `clearances[mid] < h`, then neither `mid` nor anything left of it can be the first valid booth. Move `left` to `mid + 1`. This preserves correctness because the array is sorted.

6. **Terminate when the interval is exhausted.**  
   Once `left > right`, the smallest valid index has either been recorded or does not exist. Return the recorded index, or `-1` if no candidate was found.

This works because each comparison cuts the remaining search space roughly in half while maintaining a precise boundary invariant.

## 📊 Worked Example
Example: `clearances = [8, 9, 11, 11, 15]`, `h = 10`

| Step | left | right | mid | clearances[mid] | Decision | answer |
|------|------|-------|-----|-----------------|----------|--------|
| 1 | 0 | 4 | 2 | 11 | valid, search left half | 2 |
| 2 | 0 | 1 | 0 | 8 | too small, search right half | 2 |
| 3 | 1 | 1 | 1 | 9 | too small, search right half | 2 |

Loop ends when `left = 2` and `right = 1`.

Trace summary:
1. Midpoint `2` works because `11 >= 10`, so index `2` is a candidate.
2. We still search left because there may be an earlier valid booth.
3. Indices `0` and `1` fail, so no earlier valid index exists.
4. Return `2`.

This illustrates the core idea: once a valid midpoint is found, the search does not stop; it narrows left to find the first valid occurrence.

## ⏱ Complexity Analysis
### Time Complexity
Binary search runs in `O(log n)` time because each comparison halves the remaining search interval. With `10^6` elements, that is about 20 comparisons; with `10^9`, about 30. The dominant operation is midpoint comparison, which makes this approach viable even for very large sorted datasets.

### Space Complexity
The algorithm uses `O(1)` extra space. It only stores a few index variables and, optionally, a candidate answer. Space cannot be meaningfully reduced further; the main trade-off is iterative versus recursive binary search, where recursion would add call-stack overhead.

## 💡 Key Takeaways
- If the input is sorted and the requirement says “first index where condition becomes true,” this is a lower-bound binary search signal.
- If exact equality is not required and duplicates exist, think boundary search rather than membership search.
- When `clearances[mid] >= h`, do not return immediately; keep searching left for the earliest valid index.
- Be explicit about the “not found” case: if all values are smaller than `h`, the correct result is `-1`, not the last index or insertion point.
- In production systems, sorted immutable structures are most valuable when queries are written to exploit monotonicity, not treated like unsorted collections.

## 🚀 Variations & Further Practice
- Return the insertion index instead of `-1` when no booth fits; the twist is shifting from problem-specific semantics to the generic lower-bound contract.
- Find the last booth with clearance `<= h`; this becomes an upper-bound / rightmost-valid binary search with mirrored boundary updates.
- Answer many height queries efficiently; the twist is moving from single-query logic to batched query design, where preprocessing and API shape start to matter.