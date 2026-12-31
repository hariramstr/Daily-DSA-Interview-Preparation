# Pair Couriers for a Tandem Elevator

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Sorting, Greedy

---

## 🗂 Problem Overview
Given courier weights and an elevator capacity, form the maximum number of disjoint pairs such that each pair contains exactly two different couriers and their combined weight does not exceed `limit`. You may reorder couriers arbitrarily, but each courier can appear in at most one pair. The challenge is optimization under large input sizes: with up to `2 * 10^5` couriers, exhaustive pairing or graph-style matching is unnecessary and too slow. The goal is the count of optimal pairs, not the pair list.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must maximize feasible pairings under a hard capacity constraint: bin-packing approximations in warehouse automation, co-scheduling jobs onto constrained workers, pairing requests in ride-sharing or batch dispatch, and admission control in resource-limited queues. At scale, brute-force matching collapses under combinatorial growth and introduces latency spikes, unpredictable CPU burn, and poor tail behavior. A sort-plus-greedy scan gives deterministic performance, bounded memory, and operational simplicity. That matters in production systems where pairing decisions sit on hot paths and must remain explainable, testable, and cheap under bursty load.

## 🔍 Problem Statement
You are given an integer array `weights` and an integer `limit`. Each element represents one courier’s weight. You may reorder the couriers in any way, then form pairs of exactly two distinct couriers. A pair is valid only if its total weight is `<= limit`, and each courier may be used in at most one pair.

Return the maximum number of valid disjoint pairs.

Constraints:

- `1 <= weights.length <= 2 * 10^5`
- `1 <= weights[i] <= 10^9`
- `1 <= limit <= 10^9`

Examples:

- `weights = [40, 55, 60, 65, 80]`, `limit = 120` → `2`
- `weights = [30, 30, 45, 70, 75, 90]`, `limit = 105` → `2`

Important edge cases: duplicate weights, all couriers too heavy to pair, all couriers pairable, odd-length arrays, and large values where only algorithmic efficiency prevents timeout. The input size rules out checking all pair combinations.

## 🪜 How to Solve This
1. Read the objective carefully → we do **not** need the actual pairing set, only the maximum count of valid disjoint pairs.

2. Notice the freedom to reorder → that is a strong signal that sorting is probably useful.

3. Ask what makes a courier hard to place → the heaviest couriers. If a heavy courier cannot pair with the lightest remaining courier, it cannot pair with anyone.

4. That observation suggests a greedy strategy after sorting:
   - try to save every heavy courier by matching it with the lightest courier that still fits;
   - if even that fails, discard the heavy courier from consideration.

5. Why this works → pairing a heavy courier with anything heavier only makes feasibility worse. So the lightest remaining courier is the only candidate worth testing first.

6. This naturally becomes a **Two Pointers** scan:
   - left pointer at the lightest courier,
   - right pointer at the heaviest courier.

7. At each step:
   - if `weights[left] + weights[right] <= limit`, form a pair and move both pointers;
   - otherwise, the heaviest courier is unusable in any pair, so move only `right`.

That yields the optimal count in `O(n log n)` time from sorting, with a linear scan afterward.

## 🧩 Algorithm Walkthrough
1. **Sort the weights in non-decreasing order.**  
   This creates structure: the lightest available courier is always at the left end, the heaviest at the right. Sorting is what makes local greedy decisions globally meaningful.

2. **Initialize two pointers:** `left = 0`, `right = n - 1`, and `pairs = 0`.  
   The active window `[left, right]` represents couriers not yet processed. The invariant is that everything outside this window has already been either paired optimally or discarded correctly.

3. **Check the lightest and heaviest remaining couriers.**  
   Compute `weights[left] + weights[right]`. This is the best possible chance to place the heaviest courier, because any alternative partner would be at least as heavy as `weights[left]`.

4. **If the sum fits, form the pair.**  
   Increment `pairs`, then move `left++` and `right--`.  
   Why correct: using the lightest feasible partner preserves heavier candidates for other future pairings and does not reduce the maximum achievable count.

5. **If the sum exceeds `limit`, discard the heaviest courier.**  
   Move `right--` only.  
   Why correct: if the heaviest courier cannot pair with the lightest remaining courier, it cannot pair with any remaining courier at all. Keeping it would never help.

6. **Repeat while `left < right`.**  
   The loop stops when fewer than two couriers remain. At every iteration, the algorithm makes an irreversible but safe decision, maintaining the invariant that no better solution exists using already-processed couriers.

This is a textbook **Two Pointers + Greedy** pattern: sorted order gives monotonic structure, and the greedy choice is justified by dominance of the lightest partner for the heaviest item.

## 📊 Worked Example
Example: `weights = [30, 30, 45, 70, 75, 90]`, `limit = 105`

Sorted weights are already: `[30, 30, 45, 70, 75, 90]`

| Step | left | right | Pair Tried | Valid? | Action | pairs |
|---|---:|---:|---|---|---|---:|
| 1 | 0 (`30`) | 5 (`90`) | `30 + 90 = 120` | No | discard `90`, `right--` | 0 |
| 2 | 0 (`30`) | 4 (`75`) | `30 + 75 = 105` | Yes | pair them, `left++`, `right--` | 1 |
| 3 | 1 (`30`) | 3 (`70`) | `30 + 70 = 100` | Yes | pair them, `left++`, `right--` | 2 |

Now `left = 2`, `right = 2`, so stop. One courier (`45`) remains unpaired.

Result: `2`

The key moment is step 1: once `90` fails with the lightest available `30`, it is impossible for `90` to pair with `45`, `70`, or `75`, so discarding it is provably safe.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` due to sorting; the two-pointer scan is `O(n)`. Sorting dominates. At `10^6` elements this is still practical in most languages with optimized sort implementations; at `10^9`, neither memory nor sort cost is realistic, so the problem fundamentally assumes in-memory batch processing at moderate large scale.

### Space Complexity
`O(1)` auxiliary space if sorting in place is allowed, excluding the sort implementation’s internal stack or buffer costs. If immutability is required, copying the array makes it `O(n)`. The space trade-off is between preserving input and minimizing memory footprint.

## 💡 Key Takeaways
- If the problem asks for the maximum number of disjoint pairs under a sum constraint and allows reordering, think **sorting + two pointers** before considering matching algorithms.
- When the decision hinges on whether the heaviest item can be saved, testing it against the lightest remaining item is the strongest signal for a greedy proof.
- Use `while left < right`, not `<=`, because a courier cannot pair with itself; this is the most common boundary bug here.
- On a failed sum check, move only `right`; advancing `left` would incorrectly discard a light courier that may still enable future valid pairs.
- In production systems, exploiting monotonic structure after sorting often replaces expensive global optimization with a deterministic greedy pass that is easier to reason about, scale, and operate.

## 🚀 Variations & Further Practice
- **Minimize the number of elevators/boats/gondolas needed to carry everyone**: same sorted two-pointer core, but the objective flips from maximizing pairs to minimizing containers, which changes how unpaired items are counted.
- **Count all valid pairs with sum `<= limit`**: still uses sorting and pointer movement, but now you count combinations rather than build disjoint matches; the combinatorial counting step is the twist.
- **Pair items under multiple constraints** such as weight and volume or skill and capacity: the single-dimensional greedy proof breaks, often requiring balanced trees, DP, or matching-based formulations.