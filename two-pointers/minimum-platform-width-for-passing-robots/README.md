# Minimum Platform Width for Passing Robots

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sliding Window, Array

---

## 🗂 Problem Overview
Given a sorted array of robot positions and an integer `k`, find the minimum width of a continuous corridor segment that contains at least `k` robots. Because positions are already sorted, the problem reduces to finding the tightest contiguous group of `k` positions and minimizing `positions[r] - positions[l]`. The non-trivial part is scale: with up to 200,000 robots, any pairwise or nested-window search is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere you need the smallest interval covering a required amount of ordered data: log windows containing at least `k` events, search ranking spans covering enough relevant hits, telemetry buckets with minimum latency spread, or genomic intervals covering enough markers. At scale, the difference between scanning once and repeatedly recomputing ranges is the difference between interactive and batch-only systems. Two-pointer windowing exploits sorted structure to turn a combinatorial search into a linear pass, which is exactly the kind of reduction that keeps hot paths predictable, cache-friendly, and operationally cheap.

## 🔍 Problem Statement
You are given a sorted integer array `positions`, where `positions[i]` is the location of the `i`-th robot on a corridor, and an integer `k`. You must return the minimum width of a continuous segment that covers at least `k` robots. A robot is covered if its position lies within the segment, including endpoints. Segment width is defined as `right - left`, so if `k = 1`, the answer is `0`.

Constraints:

- `1 <= positions.length <= 200000`
- `-10^9 <= positions[i] <= 10^9`
- `positions` is sorted in nondecreasing order
- `1 <= k <= positions.length`

Examples:

- `positions = [1, 3, 4, 9, 10], k = 3` → `3`
- `positions = [-5, -2, 0, 7, 8, 12], k = 2` → `1`

The key algorithmic constraint is input size: `O(n^2)` is not viable, so the solution must exploit sorted order and run in linear or near-linear time.

## 🪜 How to Solve This
1. Read the problem → the platform is a continuous segment, and robots are already sorted by position. That immediately suggests thinking in terms of contiguous windows in the array.

2. Ask what an optimal segment must look like → if a segment covers at least `k` robots, shrinking it to the leftmost and rightmost covered robots never makes it worse. So every candidate answer is defined by two robot positions.

3. Reduce “at least `k`” to the smallest useful case → for any window covering more than `k` robots, some subwindow of exactly `k` robots is at least as tight. So it is enough to check contiguous groups of exactly `k` robots.

4. Once that clicks, the problem becomes mechanical → for each right endpoint, the left endpoint of a size-`k` window is fixed at `right - k + 1`.

5. Compute the width of each such window and keep the minimum → `positions[right] - positions[left]`.

6. This is the sliding-window / two-pointer mental model, even though the window size is fixed by `k`. The sorted input is what makes the window meaningful and lets one pass suffice.

## 🧩 Algorithm Walkthrough
1. **Recognize the pattern: Two Pointers / Sliding Window over sorted data.**  
   The array is already sorted, so any set of robots covered by one segment corresponds to a contiguous block in the array. That makes interval search a window problem rather than a general subset problem.

2. **Use the smallest sufficient window: exactly `k` robots.**  
   If a segment covers `m > k` robots, then some contiguous subset of `k` covered robots lies inside it. The width of that subset is no larger than the original segment. Therefore, the optimum must appear among windows of exactly `k` consecutive positions.

3. **Scan all size-`k` windows.**  
   For each index `r` from `k - 1` to `n - 1`, define `l = r - k + 1`. This window contains exactly `k` robots: `positions[l] ... positions[r]`.

4. **Compute the candidate width.**  
   The tightest segment covering that window is `[positions[l], positions[r]]`, with width `positions[r] - positions[l]`. This is correct because any narrower segment would exclude one of the endpoints.

5. **Maintain the running minimum.**  
   Track `best = min(best, positions[r] - positions[l])` as you scan. The invariant is: after processing index `r`, `best` is the minimum width among all size-`k` windows ending at or before `r`.

6. **Handle edge cases naturally.**  
   When `k = 1`, every window has one element and width `0`. Duplicate positions also work: if multiple robots share a coordinate, width can be `0` even for `k > 1`.

## 📊 Worked Example
Example: `positions = [1, 3, 4, 9, 10], k = 3`

We scan every contiguous window of size 3.

| `r` | `l = r-k+1` | Window        | Width `positions[r] - positions[l]` | Best |
|---:|---:|----------------|----------------------------------------:|-----:|
| 2  | 0  | `[1, 3, 4]`    | `4 - 1 = 3`                             | 3    |
| 3  | 1  | `[3, 4, 9]`    | `9 - 3 = 6`                             | 3    |
| 4  | 2  | `[4, 9, 10]`   | `10 - 4 = 6`                            | 3    |

Trace:

1. First valid window ends at index 2 and gives width 3.
2. Shift the window right by one position each step.
3. Because the array is sorted, each window is a valid candidate segment.
4. No later window improves on width 3, so the answer is `3`.

The optimal platform is segment `[1, 4]`, which covers robots at positions `1, 3, 4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`, where `n = positions.length`. After the sorted input is given, the algorithm performs one linear scan and computes one subtraction and one minimum update per valid window. At `10^6` elements this is routine; at `10^9`, linear work is still too large for memory-bound systems, but asymptotically it is the only viable class here.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only a few indices and the current best width; the input array owns the memory footprint. Space cannot be meaningfully reduced below constant without changing the input representation, and no extra data structure is required.

## 💡 Key Takeaways
- If the input is sorted and the answer is a minimum-width interval covering enough items, think contiguous windows before considering any heavier structure.
- “Cover at least `k` elements” is often reducible to “check all windows of exactly `k` elements” when shrinking a valid interval cannot hurt.
- The left index for a size-`k` window is `r - k + 1`; most bugs here are simple index arithmetic errors.
- Do not special-case duplicates incorrectly: multiple robots at the same position can make the answer `0` even when `k > 1`.
- In production code, exploiting ordering to collapse search space from combinatorial to linear is often the highest-leverage optimization available.

## 🚀 Variations & Further Practice
- **Unsorted positions input**: now the conceptual twist is that you must sort first, making the full solution `O(n log n)` and forcing you to separate preprocessing cost from window cost.
- **Cover at least `k` robots with at most `w` width**: invert the problem into a feasibility check and use two pointers to count whether any window fits within width `w`.
- **2D version with robot coordinates on a plane**: the twist is that “minimum-width segment” becomes a geometric covering problem, and the clean 1D contiguous-window property no longer holds directly.