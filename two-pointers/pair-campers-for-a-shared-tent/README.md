# Pair Campers for a Shared Tent

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Greedy

---

## 🗂 Problem Overview
Given an array of camper gear weights and a tent weight limit, assign every camper to a tent so that each tent holds at most two campers and the combined weight in any tent does not exceed the limit. Return the minimum number of tents required. The challenge is minimizing tent count efficiently under input sizes up to 50,000, which rules out brute-force pairing and pushes toward a greedy strategy after sorting.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must pack bounded-capacity units with minimal resource usage: batching jobs onto workers, assigning requests to fixed-capacity rate-limit buckets, placing workloads on nodes with strict pairwise constraints, or grouping shipments into containers. At scale, naive matching explodes into quadratic scans or unstable heuristics that waste capacity and drive cost. The sorted two-pointer approach matters because it converts a combinatorial-looking packing problem into a deterministic, cache-friendly pass after sort. That enables predictable latency, simpler correctness reasoning, and lower infrastructure overhead when the objective is “use the fewest slots possible” under a small per-bin capacity.

## 🔍 Problem Statement
You are given:

- `weights[i]`: the gear weight of the `i`-th camper
- `limit`: the maximum total gear weight allowed in one tent

Each tent can hold **at most two campers**. Every camper must be assigned to exactly one tent, either alone or paired with one other camper. Return the **minimum number of tents** needed.

Constraints:

- `1 <= weights.length <= 50000`
- `1 <= weights[i] <= limit <= 100000`
- At most two campers per tent

Examples:

```text
Input:  weights = [3, 2, 2, 1], limit = 3
Output: 3
Explanation: [1,2], [2], [3]
```

```text
Input:  weights = [1, 2, 4, 3], limit = 4
Output: 3
Explanation: [1,3], [2], [4]
```

The key constraint is the two-person maximum per tent. That sharply limits the search space and makes a sorted greedy pairing strategy optimal, unlike more general bin-packing variants.

## 🪜 How to Solve This
1. Read the problem → the objective is not to find *any* valid assignment, but the one using the fewest tents.

2. Notice the hard constraint → each tent holds at most two campers. That means every decision is really about whether the heaviest remaining camper can share or must go alone.

3. Ask what the best partner for the heaviest camper is → if they can pair with anyone, pairing them with the lightest feasible camper is safest, because it preserves heavier campers for future tents.

4. That immediately suggests sorting → once weights are ordered, feasibility of a pair becomes easy to test using the two extremes.

5. Use two pointers:
   - left = lightest remaining camper
   - right = heaviest remaining camper

6. If `weights[left] + weights[right] <= limit`, pair them and move both pointers.
   Otherwise, the heaviest camper cannot pair with anyone, so assign them alone and move only `right`.

7. Count one tent per iteration until all campers are assigned.

The key intuition: after sorting, every step resolves the heaviest remaining camper optimally without revisiting earlier choices.

## 🧩 Algorithm Walkthrough
1. **Sort the weights in nondecreasing order.**  
   This enables ordered reasoning about who can pair with whom. Without sorting, you would need repeated searches or more complex bookkeeping. The invariant established here is: all unassigned campers lie in the subarray `weights[left...right]`.

2. **Initialize two pointers: `left = 0`, `right = n - 1`.**  
   `left` tracks the lightest unassigned camper; `right` tracks the heaviest. Also initialize `tents = 0`.

3. **Process the heaviest remaining camper first.**  
   This is the core greedy move. The heaviest camper is the hardest to place. If they cannot pair with the lightest camper, they cannot pair with anyone, because every other remaining camper is heavier than `weights[left]`.

4. **Check whether `weights[left] + weights[right] <= limit`.**  
   - If true, place both in one tent and increment `left`.  
   - In all cases, decrement `right`, because the heaviest camper is now assigned.

5. **Increment `tents` once per iteration.**  
   Each loop assigns exactly one tent, either with one camper or two.

6. **Continue until `left > right`.**  
   The invariant throughout: all campers outside the pointer window are already assigned optimally relative to the remaining set.

This is a classic **Two Pointers + Greedy** pattern. Two pointers are the right abstraction because sorting induces monotonic structure: as the heaviest decreases or the lightest increases, pair feasibility changes predictably. The greedy choice is correct because every iteration makes the only decision that matters for the current maximum-weight camper.

## 📊 Worked Example
Example: `weights = [3, 2, 2, 1]`, `limit = 3`

After sorting: `[1, 2, 2, 3]`

| Step | left | right | Pair Checked | Decision      | Tents |
|------|------|-------|--------------|---------------|-------|
| 1    | 0    | 3     | 1 + 3 = 4    | 3 goes alone  | 1     |
| 2    | 0    | 2     | 1 + 2 = 3    | pair 1 and 2  | 2     |
| 3    | 1    | 1     | single 2     | 2 goes alone  | 3     |

Trace:
1. The heaviest camper `3` cannot share with the lightest `1`, so `3` must take a tent alone.
2. Now the heaviest remaining `2` can pair with `1`, which is the best possible use of capacity.
3. One camper of weight `2` remains, so they take the final tent.

Result: `3` tents.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` due to sorting, followed by an `O(n)` two-pointer scan. Sorting dominates. At `10^6` elements, this is still operationally practical in most environments; at `10^9`, sorting cost and memory bandwidth become the real bottlenecks, so distributed or external sorting would be required.

### Space Complexity
`O(1)` auxiliary space if sorting is done in place, excluding the sort implementation’s internal stack or runtime overhead. The algorithm itself only maintains two pointers and a counter. If immutable input must be preserved, copying the array raises practical space usage to `O(n)`.

## 💡 Key Takeaways
- If the problem says “at most two per group” and asks to minimize the number of groups under a capacity limit, sorted greedy pairing should be one of the first patterns you test.
- When feasibility depends only on the smallest and largest remaining values, that is a strong signal for a two-pointer solution after sorting.
- Be careful with the loop condition: when `left == right`, one camper remains and still needs exactly one tent.
- Only move `left` when a valid pair is formed; always move `right` because the heaviest camper is assigned on every iteration.
- The broader design lesson: constrained packing problems often become tractable when you exploit monotonic order and make irreversible decisions on the hardest-to-place item first.

## 🚀 Variations & Further Practice
- **Boats to Save People**: identical core pattern; useful for reinforcing why pairing the heaviest with the lightest feasible partner is optimal.
- **General bin packing with more than two items per container**: harder because the two-pointer greedy proof breaks; the problem shifts toward NP-hard packing heuristics or approximation algorithms.
- **Minimize containers with additional constraints** such as incompatibility rules or per-item metadata: sorting alone is no longer sufficient, and you may need matching, DP, or graph-based formulations.