# Minimum Signal Delay to Sync Beacon Rings

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Graphs, Reachability

---

## 🗂 Problem Overview
Given strictly increasing ring positions and per-ring broadcast multipliers, choose the smallest non-negative integer delay `D` such that the induced directed reachability graph has at least one node that can reach every other node. An edge `i -> j` exists when `|positions[i] - positions[j]| <= powers[i] * D`. The challenge is not graph traversal itself, but testing reachability efficiently for a candidate `D` under `n <= 2 * 10^5`, which rules out rebuilding and searching the full graph naively.

## 🌍 Engineering Impact
This pattern shows up whenever a tunable system parameter controls directional connectivity over an ordered domain: replication lag budgets in distributed storage, propagation thresholds in event-driven pipelines, radio/power planning in edge networks, and dependency activation in compilers or build graphs. At scale, the wrong approach explodes into repeated graph construction and `O(n^2)` reachability checks. The right approach exploits monotonicity plus structure in the data layout to turn “find the minimum viable global threshold” into a bounded search with a linear or near-linear feasibility test. That difference is what makes control-plane optimization practical under production-sized inputs.

## 🔍 Problem Statement
You are given `n` beacon rings on a line, with strictly increasing `positions[i]` and positive `powers[i]`. For a chosen integer delay `D >= 0`, ring `i` can directly synchronize ring `j` if `i != j` and:

`|positions[i] - positions[j]| <= powers[i] * D`

This defines a directed graph because reach depends on the sender’s power. The network is fully synchronized if there exists at least one starting ring from which all other rings are reachable through zero or more directed edges. Return the minimum such `D`.

Constraints:
- `1 <= n <= 2 * 10^5`
- `0 <= positions[i] <= 10^9`
- `positions` is strictly increasing
- `1 <= powers[i] <= 10^9`
- answer fits in signed 64-bit

Examples:

- `positions = [0, 4, 9], powers = [2, 1, 3]` → `2`
- `positions = [1, 3, 8, 14], powers = [1, 2, 1, 10]` → `1`

The decisive constraint is `n = 2e5`: brute-forcing delays or materializing all edges per check is too slow.

## 🪜 How to Solve This
1. Read the condition carefully → for a fixed `D`, each ring reaches a **contiguous interval of indices** because positions are sorted. That immediately suggests we should reason about intervals, not arbitrary graph edges.

2. Notice the optimization target → “minimum `D` such that property holds.” If a delay works, any larger delay also works because every direct reach only expands. That is the monotonic property needed for **binary search on the answer**.

3. So the real problem becomes: given `D`, can some node reach the whole array through chained interval expansion?

4. For each ring, compute the leftmost and rightmost indices it can directly hit. Since positions are sorted, these come from binary searches on coordinates.

5. Now collapse graph traversal into interval propagation:
   - left-to-right, compute how far a start inside prefix `[0..i]` can push reach to the right;
   - right-to-left, compute how far a start inside suffix `[i..n-1]` can push reach to the left.

6. A valid start exists if some index can cover both sides after transitive expansion. That gives an efficient feasibility test, which binary search wraps to find the minimum delay.

## 🧩 Algorithm Walkthrough
1. **Binary search the answer space.**  
   Use `lo = 0`, `hi` large enough to be feasible, for example doubling `hi` until the check passes. The predicate is monotone: if delay `D` works, any `D' > D` also works because every node’s direct interval only widens.

2. **For a fixed `D`, compute direct reach intervals.**  
   For each ring `i`, let `radius = powers[i] * D` in 64-bit arithmetic. Using binary search on `positions`, find:
   - `L[i]`: first index with `positions[idx] >= positions[i] - radius`
   - `R[i]`: last index with `positions[idx] <= positions[i] + radius`  
   This is the **sorted-array interval reduction** that replaces explicit edge construction.

3. **Propagate reach from left to right.**  
   Build `rightCover[i]`: the furthest index reachable by starting from some node within prefix `[0..i]` and staying inside the already-covered region while extending outward.  
   Recurrence: maintain the best right boundary seen so far, and when index `i` is itself reachable from the current covered prefix, merge in `R[i]`. Invariant: `rightCover[i]` is the maximal transitive right expansion obtainable from the left side up to `i`.

4. **Propagate symmetrically from right to left.**  
   Build `leftCover[i]`: the smallest index reachable by starting from some node within suffix `[i..n-1]`. Same idea, reversed. Invariant: it captures maximal transitive left expansion from the right side.

5. **Test whether some start covers all nodes.**  
   If there exists an index `i` such that transitive propagation from `i` can absorb both directions—equivalently, the left expansion reaches `0` and the right expansion reaches `n-1` through the interval DP—then `D` is feasible.

6. **Return the first feasible delay.**  
   Standard lower-bound binary search yields the minimum integer `D`.

This is fundamentally **Binary Search on Answer + Reachability over ordered intervals**. The ordering is what makes the feasibility check tractable.

## 📊 Worked Example
Take `positions = [1, 3, 8, 14]`, `powers = [1, 2, 1, 10]`, test `D = 1`.

| i | pos | power | radius | direct interval by position | index interval |
|---|-----|-------|--------|-----------------------------|----------------|
| 0 | 1   | 1     | 1      | [0, 2]                      | [0, 0]         |
| 1 | 3   | 2     | 2      | [1, 5]                      | [0, 1]         |
| 2 | 8   | 1     | 1      | [7, 9]                      | [2, 2]         |
| 3 | 14  | 10    | 10     | [4, 24]                     | [2, 3]         |

Trace the propagation from ring `3`:
1. Start at index `3` → direct reach covers `[2, 3]`.
2. Index `2` adds nothing new.
3. Since `3` already reaches `2`, and the covered region includes index `1` through transitive expansion from reachable nodes on the left boundary, ring `1` contributes `[0, 1]`.
4. Covered set becomes `[0, 3]`.

So `D = 1` is feasible. Since `0` is the smallest non-negative candidate lower than `1`, and `0` clearly fails here, the answer is `1`.

## ⏱ Complexity Analysis
### Time Complexity
For each candidate delay, computing all direct intervals costs `O(n log n)` via binary search on sorted positions. The interval propagation pass is `O(n)`. Wrapping that in binary search over a 64-bit answer range gives `O(n log n log U)`, where `U` is the answer bound. At `10^6` scale, quadratic checks are dead; this remains operational. At `10^9`, only logarithmic dependence on value range is acceptable.

### Space Complexity
`O(n)` auxiliary space for the interval arrays and directional propagation state. The dominant owners are `L`, `R`, and the left/right cover structures. You can compress some arrays into streaming state, but that usually makes the feasibility logic harder to audit and more error-prone.

## 💡 Key Takeaways
- If the problem asks for the minimum global threshold making a property true, check for monotonicity first; that is a strong signal for binary search on the answer.
- If graph edges are induced by distance over a sorted axis, look for interval structure before thinking in terms of generic graph traversal.
- Use 64-bit arithmetic for `powers[i] * D`; this multiplication is the easiest place to silently overflow.
- Be precise about inclusive bounds when converting coordinate reach into index intervals; `lower_bound`/`upper_bound` off-by-one errors will invalidate feasibility checks.
- The transferable design insight is to replace repeated expensive graph materialization with a monotone control parameter plus a compact feasibility model derived from data ordering.

## 🚀 Variations & Further Practice
- Require **every** ring to be able to reach all others at delay `D`, not just one. The twist is checking universal strong source capability instead of existence of a single source.
- Move from a line to a **2D plane** with Euclidean reach. The interval reduction disappears, so the feasibility test becomes substantially harder even though answer monotonicity remains.
- Allow positions to change online and answer many minimum-delay queries. The challenge shifts from one-shot feasibility to dynamic indexing and incremental reachability maintenance.