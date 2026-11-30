# Minimum Lamp Radius for Riverside Benches

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Sorting, Arrays

---

## 🗂 Problem Overview
Given bench positions and lamp positions on a 1D number line, compute the smallest integer lamp radius that ensures every bench is illuminated by at least one lamp. Arrays may be unsorted, positions may be negative, and input sizes reach 100,000 each. The non-trivial part is scale: checking every bench against every lamp is too expensive, so the solution must exploit ordering and fast nearest-neighbor lookup.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must assign each event, key, or coordinate to its nearest indexed resource under tight latency bounds. Examples include geo-partition routing, nearest edge-node selection, compiler symbol lookup in ordered tables, and time-series alignment against checkpoint boundaries. At scale, brute-force nearest-neighbor scans collapse under quadratic work and poor cache behavior. Sorting once and answering each query with binary search turns an unbounded matching problem into predictable logarithmic lookup, which is exactly the kind of shape you want in request-path services, schedulers, and streaming infrastructure.

## 🔍 Problem Statement
You are given two integer arrays: `benches`, the positions that must be illuminated, and `lamps`, the installed lamp positions. A lamp with radius `r` covers every bench within absolute distance `r`. Return the minimum integer `r` such that every bench is covered by at least one lamp.

Constraints:

- `1 <= benches.length <= 100000`
- `1 <= lamps.length <= 100000`
- `-10^9 <= benches[i], lamps[i] <= 10^9`
- Both arrays may be unsorted
- The result fits in a 32-bit signed integer

Examples:

- `benches = [2, 8, 14], lamps = [5, 11]` → `3`
- `benches = [-7, -2, 4, 13], lamps = [-5, 10]` → `6`

The key constraint is input size. A naive `O(B * L)` comparison between every bench and every lamp is not viable, so the algorithm must reduce nearest-lamp lookup to logarithmic time after preprocessing.

## 🪜 How to Solve This
1. Read the problem → the output is a single global radius, but that radius is determined by the worst-covered bench.

2. For any single bench, the only thing that matters is its distance to the nearest lamp. If you knew that nearest distance for every bench, the answer would just be the maximum of those values.

3. That reframes the problem: not “simulate coverage,” but “find nearest lamp for each bench efficiently.”

4. Nearest-neighbor lookup on an unsorted array is linear, which is too slow across 100,000 benches. So sort the lamp positions first.

5. Once lamps are sorted, each bench only needs to inspect the insertion point where it would fit among lamps. The nearest lamp must be either:
   - the lamp immediately to the left, or
   - the lamp immediately to the right.

6. That is exactly what binary search gives you: the first lamp `>= bench`. From there, compare left and right distances, take the smaller one, then update the global maximum.

7. Repeat for all benches. The maximum nearest-lamp distance is the minimum radius that covers everything.

## 🧩 Algorithm Walkthrough
1. **Sort the lamp positions**  
   This is the enabling preprocessing step. After sorting, lamp positions form an ordered search space where nearest candidates around any bench are localized. The pattern is **Binary Search on a Sorted Array**.

2. **Iterate through each bench**  
   Each bench is an independent query: “What is my nearest lamp?” The global answer is the maximum over all these local answers.

3. **Binary search for the lower bound**  
   For a bench position `b`, find the first lamp index `i` such that `lamps[i] >= b`. This partitions the sorted array into lamps left of `b` and lamps at or right of `b`.

4. **Check the two only relevant candidates**  
   The nearest lamp cannot be anywhere except:
   - `lamps[i]` if `i` exists, and
   - `lamps[i - 1]` if `i - 1` exists.  
   This is correct because sorted order guarantees all other lamps are farther away than one of these boundary neighbors.

5. **Compute the bench’s required radius**  
   Let `leftDist` and `rightDist` be distances to those candidates, using infinity when one side does not exist. The bench needs `min(leftDist, rightDist)`.

6. **Maintain the invariant**  
   After processing the first `k` benches, `answer` equals the minimum radius required to cover exactly those `k` benches. Updating with `max(answer, nearestDist)` preserves that invariant.

7. **Return the final maximum**  
   Once all benches are processed, `answer` is the smallest radius that covers every bench, because any smaller radius would fail at least the farthest-from-any-lamp bench.

## 📊 Worked Example
Use `benches = [-7, -2, 4, 13]`, `lamps = [-5, 10]`.

Sorted lamps: `[-5, 10]`

| Bench | Lower-bound index | Left lamp | Right lamp | Nearest distance | Running answer |
|------:|-------------------:|----------:|-----------:|-----------------:|---------------:|
| -7    | 0                  | —         | -5         | 2                | 2              |
| -2    | 1                  | -5        | 10         | 3                | 3              |
| 4     | 1                  | -5        | 10         | 6                | 6              |
| 13    | 2                  | 10        | —          | 3                | 6              |

Trace:
1. Bench `-7` has only a right candidate `-5`, distance `2`.
2. Bench `-2` sits between `-5` and `10`; nearest is `-5`, distance `3`.
3. Bench `4` is also between them; nearest is `10`, distance `6`.
4. Bench `13` has only a left candidate `10`, distance `3`.

The maximum nearest distance is `6`, so the minimum valid radius is `6`.

## ⏱ Complexity Analysis
### Time Complexity
Sorting lamps costs `O(L log L)`. Each of the `B` benches performs one binary search over lamps, costing `O(log L)`, for total time `O(L log L + B log L)`. At million-scale inputs this remains practical; at billion-scale, even sorted-array search becomes constrained by memory layout and preprocessing cost.

### Space Complexity
If sorting is done in place, auxiliary space is `O(1)` beyond the input arrays, ignoring language-specific sort stack overhead. The dominant storage is the lamp array itself. You could avoid mutation by copying before sorting, but that raises space to `O(L)`.

## 💡 Key Takeaways
- If the problem asks for the minimum global threshold that satisfies all points, check whether it is really the maximum of per-point nearest distances.
- When nearest lookup is repeated many times against a mostly static set, sort once and binary-search each query instead of scanning.
- Lower-bound search must handle edge benches correctly: insertion index `0` means no left lamp, and index `lamps.length` means no right lamp.
- Be careful with distance computation around negative coordinates; use absolute differences or ordered subtraction only when the side is known.
- The production lesson is standard: pay one preprocessing cost to convert repeated expensive matching into cheap indexed queries with predictable latency.

## 🚀 Variations & Further Practice
- Return, for each bench, the identity of the nearest lamp as well as the minimum radius; the twist is preserving tie-breaking rules consistently.
- Benches and lamps both arrive as sorted streams; solve with a two-pointer sweep instead of per-bench binary search, optimizing for sequential I/O.
- Extend from 1D to 2D coordinates; the conceptual jump is that simple sorting no longer gives nearest-neighbor lookup, forcing spatial indexes such as k-d trees or Voronoi-style reasoning.