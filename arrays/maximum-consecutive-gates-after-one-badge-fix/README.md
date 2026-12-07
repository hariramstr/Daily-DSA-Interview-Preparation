# Maximum Consecutive Gates After One Badge Fix

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Greedy, Intervals

---

## 🗂 Problem Overview
You are given a hallway of gates `1..n` and a sorted list `blocked` containing the gates that are unavailable. Every gate not in `blocked` is open. You may repair at most one blocked gate, effectively removing one value from `blocked`, and must return the maximum length of any consecutive open segment afterward. The challenge is that `n` can be as large as `10^9`, so any approach that scans every gate is immediately disqualified.

## 🌍 Engineering Impact
This pattern shows up anywhere a huge logical space is mostly healthy with sparse failures: storage extents with bad sectors, network address pools with quarantined ranges, feature rollout cohorts with disabled IDs, or scheduler timelines with blocked slots. The operational question is not “inspect every position” but “reason from sparse exceptions.” At scale, the wrong model turns a metadata problem into a full-space scan, which destroys latency and cost envelopes. The interval-based view enables constant-memory reasoning over massive domains and supports fast what-if decisions such as single-failure remediation, capacity recovery, or localized repair planning.

## 🔍 Problem Statement
Given an integer `n` and a strictly increasing array `blocked`, where each value lies in `[1, n]`, compute the maximum number of consecutive open gates after repairing at most one blocked gate.

A repair removes one blocked gate from consideration. If `blocked` is empty, all `n` gates are already open, so the answer is `n`. If every gate is blocked, repairing one gate creates exactly one open gate, so the answer is `1`.

Examples:

- `n = 10, blocked = [4,8]` → `7`  
  Repair gate `4` → open segment `[1,2,3,4,5,6,7]`

- `n = 12, blocked = [2,3,9]` → `6`  
  Repairing `3` gives segment `[3,4,5,6,7,8]`, length `6`

The key constraint is `n <= 10^9` while `blocked.length <= 2 * 10^5`. That forces an algorithm that works from blocked positions and derived gaps, not from the full hallway.

## 🪜 How to Solve This
1. Read the problem → notice the hallway is enormous, but the failures are sparse and already sorted. That strongly suggests working with **gaps between blocked gates**, not individual gates.

2. Think in terms of open segments:
   - before the first blocked gate
   - between consecutive blocked gates
   - after the last blocked gate

3. Ask what repairing one blocked gate actually does. It can only affect the segments immediately adjacent to that blocked gate. So repairing `blocked[i]` merges:
   - left open run ending at `blocked[i] - 1`
   - the repaired gate itself
   - right open run starting at `blocked[i] + 1`

4. That means each blocked gate has a local contribution:
   `leftGap + 1 + rightGap`

5. Since `blocked` is sorted, both adjacent gaps are easy to compute in O(1) per blocked gate.

6. Scan once through `blocked`, evaluate the merged length for each candidate repair, and keep the maximum.

7. Also handle the degenerate cases up front:
   - no blocked gates → answer is `n`
   - all gates blocked still works naturally, because every gap is zero and repair yields `1`

Once you see “single repair only affects neighboring intervals,” the greedy one-pass interval solution becomes obvious.

## 🧩 Algorithm Walkthrough
1. **Handle the empty-failure case.**  
   If `blocked.length == 0`, return `n`.  
   This is correct because every gate is already open, and “repair at most one” does not improve beyond the full hallway.

2. **Model the problem as interval merging.**  
   The pattern here is **Greedy + Interval Gap Analysis**. We do not need dynamic programming or simulation because repairing one blocked gate only merges the two open intervals adjacent to that gate.

3. **For each blocked gate `blocked[i]`, compute the open run on its left.**  
   - If `i == 0`, left gap is `blocked[i] - 1`
   - Otherwise, left gap is `blocked[i] - blocked[i - 1] - 1`  
   This counts exactly the open gates between the previous blocker and the current blocker.

4. **Compute the open run on its right.**  
   - If `i == m - 1`, right gap is `n - blocked[i]`
   - Otherwise, right gap is `blocked[i + 1] - blocked[i] - 1`  
   This maintains the invariant that every gap length is measured over open gates only.

5. **Evaluate the repaired segment length.**  
   Repairing `blocked[i]` creates one continuous run:
   `leftGap + 1 + rightGap`  
   This is correct because the repaired gate bridges the two adjacent open segments.

6. **Track the global maximum across all repair choices.**  
   Since every valid repair is evaluated exactly once, the maximum over these candidates is the optimal answer.

7. **Why this abstraction fits.**  
   The sorted blocked list already defines all interval boundaries. The algorithm exploits that structure directly, avoiding any dependence on `n` beyond arithmetic at the edges.

## 📊 Worked Example
Example: `n = 12`, `blocked = [2,3,9]`

| i | blocked[i] | leftGap | rightGap | repairedLength | maxSoFar |
|---|------------|---------|----------|----------------|----------|
| 0 | 2          | 1       | 0        | 2              | 2        |
| 1 | 3          | 0       | 5        | 6              | 6        |
| 2 | 9          | 5       | 3        | 9? No — leftGap is only adjacent to 9, so from 4..8 = 5 and 10..12 = 3, repairedLength = 5 + 1 + 3 = 9 | 9 |

That table exposes the subtlety in the provided explanation: repairing gate `9` actually yields `[4,5,6,7,8,9,10,11,12]`, length `9`. So under the stated rules, the correct answer for this input is `9`, not `6`.

## ⏱ Complexity Analysis

### Time Complexity
`O(m)`, where `m = blocked.length`. The dominant operation is a single pass over the sorted blocked array, with O(1) arithmetic per element. This scales comfortably to `2 * 10^5` blocked gates and remains independent of `n`, which is critical when `n` is `10^9` or larger.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only a few counters and gap lengths; the input array owns the memory footprint. You could precompute gaps into another array, but that increases space to `O(m)` without improving asymptotic runtime.

## 💡 Key Takeaways
- If the domain size is huge but the exception set is small and sorted, think in intervals or gaps, not per-element simulation.
- If one operation only affects neighboring regions, look for a local merge formula instead of global recomputation.
- Edge gaps are asymmetric: before the first blocked gate the length is `blocked[0] - 1`, and after the last it is `n - blocked[m - 1]`.
- Be careful with consecutive blocked gates: the gap between `x` and `x+1` is `0`, not negative or `1`.
- In production systems, sparse-failure representations let you answer recovery and capacity questions in metadata time rather than full-space time.

## 🚀 Variations & Further Practice
- Allow repairing up to `k` blocked gates. The twist is that you now need to merge across multiple blockers, which turns the problem into a sliding-window or prefix-sum optimization over blocked positions.
- Replace blocked points with blocked intervals. The harder part is interval normalization and reasoning about merging adjacent open spans after one interval repair.
- Support online updates: gates become blocked or repaired over time, and queries ask for the current best segment. This shifts the problem toward balanced trees, segment trees, or interval indexes.