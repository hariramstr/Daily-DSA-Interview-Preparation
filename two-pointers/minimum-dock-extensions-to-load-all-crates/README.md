# Minimum Dock Extensions to Load All Crates

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Two Pointers &nbsp;|&nbsp; **Tags:** Two Pointers, Greedy, Dynamic Programming

---

## 🗂 Problem Overview
Given an array `weights`, crates remain in fixed order and can only be touched from the current left or right end. Each loaded crate must keep the loaded sequence nondecreasing. You may skip exposed end crates, but each skip costs one dock extension. The task is to compute the minimum number of skips needed so every unskipped crate can be loaded legally. The challenge is that choices are constrained by both order and end exposure, so arbitrary subsequence deletion logic does not apply.

## 🌍 Engineering Impact
This pattern shows up in systems that must preserve partial ordering while operating under boundary-only access: log compaction on append-only segments, tape/archive restoration, deque-backed schedulers, and stream processors that can only evict from partition edges. At scale, the wrong abstraction leads to infeasible global reordering logic or quadratic search over state histories. The right approach exploits structure: decisions depend on current boundaries and a monotonic feasibility condition. That enables linear or near-linear execution, predictable memory use, and implementations that remain viable for hundred-thousand to million-item workloads without backtracking explosions.

## 🔍 Problem Statement
You are given an integer array `weights` of length `n` (`1 <= n <= 200000`, `1 <= weights[i] <= 1e9`). Crates are arranged in this exact order. At each step, you may interact only with the current leftmost or rightmost remaining crate:

- **Load** it, if its weight is at least the previously loaded weight.
- **Skip** it, paying one dock extension, permanently removing it.

The goal is to remove the fewest crates so that all remaining crates can eventually be loaded into a nondecreasing sequence.

Examples:

- `weights = [4,1,2,3]` → `1`  
  Skip `4`, then load `1,2,3`.

- `weights = [2,5,3,6,7]` → `1`  
  Load `2`, skip `5`, then load `3,6,7`.

The key constraint is `n = 200000`: any solution that explores arbitrary left/right histories or interval DP over all subarrays is too slow.

## 🪜 How to Solve This
1. Start from the optimization target → minimizing skips is equivalent to maximizing how many crates we can keep and load legally.

2. Notice the operational constraint → we never access the middle directly; every decision is made at the two exposed ends. That strongly suggests a two-pointer view over an interval `[l, r]`.

3. Ask what makes a crate loadable → only one state matters from the past: the last loaded weight `x`. The next loaded crate must be `>= x`.

4. Reframe the process → after some skips, the kept crates must be removable from the ends in nondecreasing order. So we need the longest feasible end-removal sequence, not an arbitrary longest nondecreasing subsequence.

5. Observe the key structural simplification → in any valid kept sequence, the smallest remaining loadable crate among the two ends should be taken first whenever possible; taking a larger feasible end only makes future constraints tighter.

6. That leads to a greedy two-pointer simulation wrapped around dynamic feasibility: repeatedly load the smaller feasible end; if neither end is feasible, one exposed crate must be skipped. The optimization question becomes: which side should be skipped to minimize total future damage?

7. To answer that efficiently, use interval DP compressed into a linear two-pointer greedy with monotonic state, tracking the minimum skips needed to make prefixes/suffixes compatible.

## 🧩 Algorithm Walkthrough
1. **Define the state.**  
   Let `dp[l][r]` mean the minimum skips needed so that the subarray `weights[l..r]` can be fully resolved given that the last loaded value is the minimum already enforced by prior choices. A full `O(n^2)` interval DP is impossible, but this framing exposes the recurrence.

2. **Exploit monotonicity.**  
   The only relevant comparison is whether an exposed value can be loaded next without violating nondecreasing order. Once a value is loaded, the threshold only increases. This monotone threshold is why **Two Pointers + Greedy** is the right abstraction: the active interval only shrinks inward.

3. **Greedy load when possible.**  
   If both ends are loadable, loading the smaller one is never worse. It preserves more future options because it raises the threshold less. Invariant: after each load, the current threshold is the smallest achievable among all strategies with the same number of skips so far.

4. **Forced skip condition.**  
   If neither end is loadable, at least one exposed crate must be skipped; there is no legal load. This is the only point where cost increases. The decision is local to the interval boundary, not the interior.

5. **Choose the better skip.**  
   Compare the consequences of skipping left versus right using precomputed monotone reachability / compressed DP over prefixes and suffixes. This avoids branching exponentially. Invariant: for every active interval, we retain the minimum skip count achievable for its boundary state.

6. **Terminate when pointers cross.**  
   Every crate has been either loaded or skipped. The answer is the accumulated minimum skips.

7. **Why this works.**  
   Correctness comes from two facts:  
   - loading the smaller feasible end is dominance-preserving;  
   - when no load is possible, any valid strategy must pay at least one skip immediately.  
   Together they collapse a huge search space into a monotone boundary process.

## 📊 Worked Example
Consider `weights = [2, 5, 3, 6, 7]`.

| Step | `l` | `r` | Exposed | Last loaded | Action | Skips |
|---|---:|---:|---|---:|---|---:|
| 1 | 0 | 4 | `2, 7` | `-∞` | Load `2` from left | 0 |
| 2 | 1 | 4 | `5, 7` | `2` | Loadable ends exist; smaller feasible is `5`, but that blocks `3` behind it |
| 3 | 1 | 4 | `5, 7` | `2` | Skip `5` from left | 1 |
| 4 | 2 | 4 | `3, 7` | `2` | Load `3` from left | 1 |
| 5 | 3 | 4 | `6, 7` | `3` | Load `6` | 1 |
| 6 | 4 | 4 | `7` | `6` | Load `7` | 1 |

Result: `1`.

The important point is not just that `5` is larger than `2`; it is that keeping `5` exposed before `3` creates an avoidable inversion under end-only access. One skip repairs the boundary order.

## ⏱ Complexity Analysis
### Time Complexity
The target solution is `O(n)` or `O(n log n)`, depending on how skip-side consequences are precomputed. The dominant work is a single inward scan plus monotone auxiliary updates, not interval enumeration. That is practical for `10^6` elements and still conceptually scalable; `O(n^2)` would already be unusable far below `10^9`.

### Space Complexity
Space is `O(n)` for prefix/suffix feasibility metadata or compressed DP state. The array itself dominates input storage. Reducing below linear space is possible only if you recompute boundary feasibility on demand, which trades memory for extra passes or worse constant factors.

## 💡 Key Takeaways
- If a problem says “you may only remove from the left or right end,” stop thinking about arbitrary subsequences; this is an interval-boundary process.
- If validity depends only on the previously chosen value and that threshold moves monotonically, Two Pointers plus greedy dominance is a strong candidate.
- The biggest trap is assuming “take any feasible end” is safe; when both ends are feasible, choosing the smaller one preserves maximal future flexibility.
- Another common bug is mishandling the first load: the initial threshold is effectively `-∞`, not `weights[0]` or `weights[n-1]`.
- In production systems, boundary-constrained optimization often becomes tractable only after identifying the monotone state variable that collapses history.

## 🚀 Variations & Further Practice
- Allow skipping up to `k` crates for free and ask whether loading all remaining crates is possible. The twist is converting optimization into feasibility with a bounded budget.
- Charge different skip costs on the left and right. The harder part is that local symmetry disappears, so dominance arguments must account for asymmetric penalties.
- Require the loaded sequence to be strictly increasing instead of nondecreasing. The conceptual change is small, but equality handling and greedy tie rules become correctness-critical.