# Maximize Docked Boats Before Tide Crossing

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Greedy, Sorting

---

## 🗂 Problem Overview
Given boat widths and a channel width limit, compute the minimum number of tide windows needed to dock every boat when each window can carry either one boat or at most two boats whose combined width does not exceed the limit. Boats may be reordered arbitrarily, so the problem is not about preserving sequence but about maximizing valid pairings. The challenge is finding the optimal pairing strategy efficiently for up to `10^5` boats.

## 🌍 Engineering Impact
This pattern shows up anywhere a system must pack work into fixed-capacity slots while minimizing slot count: batching requests under payload limits, pairing jobs onto constrained executors, coalescing network frames, or assigning tasks to dual-capacity windows in logistics and warehouse systems. At scale, brute-force pairing collapses into quadratic behavior and becomes operationally irrelevant. The right greedy strategy turns an intractable matching search into a predictable `O(n log n)` pipeline dominated by sorting. That matters when the scheduling path sits on hot request flows, batch planners, or admission-control services where latency and throughput both matter.

## 🔍 Problem Statement
You are given an integer array `boats` where `boats[i]` is the width of the `i`th boat, and an integer `channelWidth` representing the maximum total width allowed in one tide window. Each window can dock either:

- one boat alone, or
- two different boats together if their widths sum to at most `channelWidth`.

You may reorder boats arbitrarily before scheduling. Return the minimum number of tide windows required to dock all boats exactly once.

Constraints:

- `1 <= boats.length <= 10^5`
- `1 <= boats[i] <= channelWidth <= 10^9`

Examples:

- `boats = [3, 5, 3, 4], channelWidth = 5` → `4`
- `boats = [2, 2, 3, 4], channelWidth = 5` → `3`
- `boats = [1, 2, 2, 3], channelWidth = 3` → `3`

The key constraint is input size: `10^5` rules out checking all possible pairings, so the solution must avoid quadratic matching.

## 🪜 How to Solve This
1. Read the problem → the objective is to minimize windows, which is equivalent to maximizing valid pairs.
2. Reordering is allowed → original positions are irrelevant, so sorting is immediately useful.
3. After sorting, the hardest boats to place are the widest ones → if a wide boat cannot pair with the narrowest remaining boat, it cannot pair with any other remaining boat either.
4. That observation suggests a greedy decision from both ends:
   - try to pair the lightest and heaviest remaining boats;
   - if they fit, use one window and move both pointers;
   - if they do not fit, the heaviest must go alone, so move only the right pointer.
5. Repeat until all boats are assigned.
6. Why this works → every step makes the locally safest decision for the largest remaining boat, which is the most constrained item. Pair it when possible; otherwise, stop wasting search effort because no alternative partner can help.
7. This naturally leads to a sorted two-pointer scan: simple, fast, and optimal.

## 🧩 Algorithm Walkthrough
1. **Sort the boat widths in non-decreasing order.**  
   This enables ordered reasoning about which boats are easiest and hardest to pair. The left side holds the narrowest boats; the right side holds the widest.

2. **Initialize two pointers:** `left = 0`, `right = n - 1`, and `windows = 0`.  
   The invariant is that all boats outside `[left, right]` have already been assigned to windows optimally under the greedy strategy.

3. **Inspect the widest remaining boat at `right`.**  
   This boat is the most constrained. If it cannot pair with the narrowest remaining boat, it cannot pair with any other remaining boat because all others are at least as wide.

4. **Attempt the best possible pairing for the widest boat.**  
   If `boats[left] + boats[right] <= channelWidth`, pair them in one window, increment `left`, decrement `right`, and increment `windows`.  
   This is correct because using the narrowest feasible partner preserves larger boats for future decisions and never blocks a better outcome.

5. **Otherwise, send the widest boat alone.**  
   If the sum exceeds `channelWidth`, decrement `right` and increment `windows`.  
   This maintains correctness because no valid partner exists for that widest boat among the remaining set.

6. **Continue until `left > right`.**  
   If `left == right`, one boat remains and consumes one final window.

This is the canonical **Two Pointers + Greedy** pattern: sorting creates monotonic structure, and the greedy choice is justified by the feasibility boundary around the heaviest remaining item.

## 📊 Worked Example
Use `boats = [2, 2, 3, 4]`, `channelWidth = 5`.

Sorted boats: `[2, 2, 3, 4]`

| Step | left | right | Pair Checked | Decision | windows |
|---|---:|---:|---|---|---:|
| 1 | 0 | 3 | `2 + 4 = 6` | Too wide, `4` goes alone | 1 |
| 2 | 0 | 2 | `2 + 3 = 5` | Pair `2` and `3` | 2 |
| 3 | 1 | 1 | only `2` left | `2` goes alone | 3 |

Result: `3`.

Why this trace matters: a naive greedy choice like pairing the two smallest first would produce `[2,2]`, leaving `3` and `4` alone, still `3` windows here, but that heuristic fails on nearby inputs. The correct strategy is anchored on the widest remaining boat, because that is where feasibility is tightest and mistakes are hardest to recover from.

## ⏱ Complexity Analysis
### Time Complexity
`O(n log n)` due to sorting, followed by an `O(n)` two-pointer scan. Sorting dominates. At `10^5` or even `10^6` elements, this remains practical in production and interview settings. At `10^9` elements, the issue is no longer algorithmic elegance but memory, I/O, and external-sort architecture.

### Space Complexity
`O(1)` auxiliary space beyond the sort, if the language runtime sorts in place or with bounded stack overhead. In practice, actual memory depends on the sorting implementation. You can reduce explicit extra structures to zero; the trade-off is that sorting mutates the input array.

## 💡 Key Takeaways
- If reordering is allowed and each group has capacity for at most two items, that is a strong signal for sorting plus a two-pointer feasibility scan.
- When the objective is minimizing containers/windows, reframe it as maximizing valid pairings; that often exposes the greedy structure.
- Do not try to pair the current largest boat with anything other than the smallest remaining candidate first; that check is the entire correctness hinge.
- Handle the `left == right` case carefully: one unpaired boat still consumes exactly one window.
- The transferable design insight is to attack constrained packing problems by ordering items so infeasibility becomes monotonic, turning combinatorial search into deterministic greedy decisions.

## 🚀 Variations & Further Practice
- **Boats to Save People**: same core problem; useful for reinforcing why “heaviest with lightest” is the right greedy invariant.
- **Capacity with up to `k` items per window**: the two-pointer trick no longer fully solves it; the problem shifts toward bin packing or constrained batching heuristics.
- **Preserve original order while minimizing windows**: removing reorder freedom changes the problem class entirely and can require dynamic programming or streaming approximations.