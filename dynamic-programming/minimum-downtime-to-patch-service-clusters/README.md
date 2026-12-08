# Minimum Downtime to Patch Service Clusters

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, partition-dp

---

## 🗂 Problem Overview
You are given an array `downtime` and a fixed `setupCost`. Every cluster must be patched exactly once, in original order, by partitioning the array into non-empty contiguous batches. A batch covering indices `j..i` costs `max(downtime[j..i]) + setupCost`. The goal is to minimize total downtime across all batches. The problem is non-trivial because every split decision changes both the number of setup charges paid and the maximum downtime absorbed inside each batch.

## 🌍 Engineering Impact
This pattern shows up anywhere a linear workload can be coalesced into contiguous execution windows with a shared fixed overhead: rolling service maintenance, storage compaction windows, stream micro-batching, CI job bundling, and distributed checkpoint scheduling. At scale, greedy local grouping fails because fixed overhead and peak-cost amortization interact globally. Dynamic programming gives the right decision boundary: the best plan for a prefix can be reused safely. Without that structure, systems either over-fragment work and pay setup repeatedly, or over-batch and absorb unnecessary peak latency, harming throughput, SLOs, or maintenance windows.

## 🔍 Problem Statement
Given `n` service clusters in fixed left-to-right order, patch all of them exactly once. Patching cluster `i` alone costs `downtime[i]`. You may instead patch any contiguous range `j..i` as one batch, with batch cost:

`max(downtime[j], ..., downtime[i]) + setupCost`

You may partition the array into any number of non-empty contiguous batches. Clusters cannot be skipped, reordered, or assigned to multiple batches. Return the minimum total downtime.

**Constraints**
- `1 <= n <= 1000`
- `1 <= downtime[i] <= 10^6`
- `0 <= setupCost <= 10^6`
- Answer fits in 64-bit signed integer

**Examples**
- `downtime = [4, 2, 7, 3], setupCost = 2` → `9`
- `downtime = [1, 10, 1, 10], setupCost = 3` → `13`

The key constraint is `n <= 1000`: large enough to rule out exponential partition search, small enough for quadratic dynamic programming.

## 🪜 How to Solve This
1. Read the problem → this is not about choosing arbitrary subsets; it is about splitting a sequence into contiguous groups.
2. Contiguous grouping with a cost per segment usually points to **partition DP**: compute the best answer for every prefix.
3. Define `dp[i]` as the minimum downtime to patch the first `i` clusters. Then the last batch must end at position `i - 1`.
4. If that last batch starts at `j`, its cost is `max(downtime[j..i-1]) + setupCost`, and everything before `j` is optimally handled by `dp[j]`.
5. So each `dp[i]` is the minimum over all possible `j`:  
   `dp[j] + max(downtime[j..i-1]) + setupCost`.
6. The only remaining issue is evaluating segment maxima efficiently while scanning possible starts. For a fixed end `i - 1`, walk `j` backward and maintain a running maximum.
7. That yields an `O(n^2)` solution: simple, correct, and fully acceptable for `n <= 1000`.

This is the standard mental model: “best partition ending here = best earlier prefix + cost of final segment.”

## 🧩 Algorithm Walkthrough
1. **Choose the pattern: Partition Dynamic Programming.**  
   The array order is fixed, batches must be contiguous, and each solution is a partition of prefixes. That is exactly the shape where `dp[i]` represents the optimal answer for the first `i` elements.

2. **Define state precisely.**  
   Let `dp[i]` be the minimum total downtime for clusters `0..i-1`.  
   Invariant: after computing `dp[i]`, it is the true optimum for that prefix and never needs revision.

3. **Set the base case.**  
   `dp[0] = 0`, because patching zero clusters costs nothing.  
   This anchors transitions where the first batch starts at index `0`.

4. **Enumerate the last batch.**  
   For each `i` from `1` to `n`, consider every possible start `j` of the final batch covering `j..i-1`.  
   Candidate cost: `dp[j] + batchCost(j, i-1)`.

5. **Maintain the batch maximum incrementally.**  
   Scan `j` backward from `i-1` to `0`, updating  
   `currentMax = max(currentMax, downtime[j])`.  
   Then `batchCost = currentMax + setupCost`.  
   This avoids recomputing `max(downtime[j..i-1])` from scratch.

6. **Take the minimum transition.**  
   Update  
   `dp[i] = min(dp[i], dp[j] + currentMax + setupCost)`.  
   Invariant: after finishing all `j`, `dp[i]` reflects the cheapest valid partition ending at `i-1`.

7. **Return the full-prefix answer.**  
   The final result is `dp[n]`, the optimum for the entire array.

Why this is correct: every valid partition has exactly one last batch, and the prefix before that batch is independent once its boundary is fixed. That optimal-substructure property is what makes partition DP the right abstraction here.

## 📊 Worked Example
Take `downtime = [4, 2, 7, 3]`, `setupCost = 2`.

| `i` | Prefix | Backward scan for last batch | `dp[i]` |
|---|---|---|---|
| 0 | `[]` | base case | 0 |
| 1 | `[4]` | `j=0`: max=4 → `dp[0]+6=6` | 6 |
| 2 | `[4,2]` | `j=1`: max=2 → `dp[1]+4=10`; `j=0`: max=4 → `dp[0]+6=6` | 6 |
| 3 | `[4,2,7]` | `j=2`: max=7 → `dp[2]+9=15`; `j=1`: max=7 → `dp[1]+9=15`; `j=0`: max=7 → `dp[0]+9=9` | 9 |
| 4 | `[4,2,7,3]` | `j=3`: max=3 → `dp[3]+5=14`; `j=2`: max=7 → `dp[2]+9=15`; `j=1`: max=7 → `dp[1]+9=15`; `j=0`: max=7 → `dp[0]+9=9` | 9 |

Final answer: `dp[4] = 9`, achieved by patching all clusters in one batch.

## ⏱ Complexity Analysis
### Time Complexity
`O(n^2)`. For each end position `i`, we scan all possible batch starts `j` backward once, updating a running maximum in `O(1)`. With `n <= 1000`, this is practical. At `10^6` or `10^9` elements, quadratic work is infeasible, so the constraint is what makes this DP viable.

### Space Complexity
`O(n)` for the `dp` array storing the best cost for each prefix. Auxiliary state is constant aside from that. Space cannot be reduced below linear if you want all prior prefix values available for transitions, unless the recurrence itself changes.

## 💡 Key Takeaways
- If the problem says “split an array into contiguous groups” and asks for a minimum total cost, think partition DP immediately.
- If segment cost depends only on the chosen interval plus the optimal cost of the prefix before it, you likely have a prefix-based recurrence.
- Use `dp[i]` for the first `i` elements, not index `i`; that avoids awkward base cases and boundary bugs.
- When scanning possible starts of the last segment, update the segment maximum incrementally; recomputing it inside the loop silently turns the solution cubic.
- In production scheduling and batching systems, fixed per-batch overhead plus peak-per-batch cost is a strong signal that global optimization beats local greedy heuristics.

## 🚀 Variations & Further Practice
- Add a hard cap on batch length. Same partition DP, but transitions are limited to the last `k` starts; this changes both pruning and operational interpretation.
- Replace `max(downtime[j..i])` with `sum`, `min`, or a nonlinear penalty such as `(max - min) + setupCost`; the twist is whether interval cost can still be maintained incrementally.
- Require exactly `m` batches. This adds another DP dimension: prefix length plus number of batches used, turning a 1D partition DP into a 2D constrained partition problem.