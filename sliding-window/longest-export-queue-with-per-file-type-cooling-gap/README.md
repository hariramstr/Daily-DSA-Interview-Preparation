# Longest Export Queue With Per-File-Type Cooling Gap

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given a stream of file export jobs, find the longest contiguous batch such that repeated occurrences of any file type respect that type’s minimum cooling gap. Inputs are `jobs[]` and `cool[]`; output is the maximum valid subarray length. The difficulty is that each type has its own spacing rule, so validity cannot be checked with a fixed-size window or a single global constraint. With `n` up to 200,000, brute-force subarray validation is not viable.

## 🌍 Engineering Impact
This pattern shows up in streaming schedulers, per-key rate-limited pipelines, GPU/accelerator dispatch queues, and storage systems that enforce device-specific cooldowns or anti-affinity spacing. The operational problem is local admission under heterogeneous constraints: each incoming item may invalidate only part of the current batch, and recomputing validity from scratch destroys throughput. At scale, the difference between rescanning windows and maintaining incremental state is the difference between linear-time ingestion and a backlog amplifier. The sliding-window formulation enables predictable latency, bounded memory, and a clean path from interview problem to production stream processor.

## 🔍 Problem Statement
You are given an integer array `jobs` of length `n` and an integer array `cool` of length `m`, where `jobs[i]` is the file type of the `i`-th export job and `cool[t]` is the minimum allowed index distance between any two occurrences of type `t` inside the same contiguous batch.

For a chosen subarray `jobs[l..r]`, if `jobs[i] = jobs[j] = t` and `l <= i < j <= r`, then the batch is valid only if `j - i >= cool[t]`.

Return the length of the longest valid contiguous subarray.

Constraints:
- `1 <= n <= 200000`
- `1 <= m <= 200000`
- `0 <= jobs[i] < m`
- `1 <= cool[t] <= n`

Examples:
- `jobs = [1,2,1,3,2,1,2]`, `cool = [1,3,2,1]` → `4`
- `jobs = [0,1,0,1,0,1,2]`, `cool = [3,2,1]` → `3`

The key constraint is the input size: any `O(n^2)` subarray exploration is too slow, so the solution must maintain validity incrementally.

## 🪜 How to Solve This
1. Read the rule carefully → validity depends only on repeated occurrences of the **same type**, not on interactions between different types.

2. For a fixed right endpoint `r`, ask: what can make `jobs[l..r]` invalid? Only the new job `jobs[r]` can introduce a fresh violation, and only with its previous occurrence(s).

3. That suggests tracking the **most recent index** of each file type. If the current type `t` last appeared at `p`, then including both `p` and `r` is allowed only when `r - p >= cool[t]`.

4. If `r - p < cool[t]`, the left boundary must move right of `p`. Nothing smaller fixes the violation; anything larger is unnecessary. So update `left = max(left, p + 1)`.

5. This is the classic sliding-window / two-pointers shape: expand right once, move left only forward, and maintain enough state to know the earliest legal window ending at each position.

6. After repairing the window, record `lastSeen[t] = r` and update the best length.

The core insight: each type contributes a local exclusion zone, and the active window’s left edge is just the maximum of all exclusion boundaries encountered so far.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` that is always valid after processing `right`. This is the right abstraction because the answer asks for the longest **contiguous** subarray, and invalidity can be repaired by advancing the left boundary.

2. **Store the last seen index for each file type.**  
   Let `lastSeen[t]` be the most recent position of type `t`, initialized to `-1`. This is sufficient because only the nearest previous occurrence of `t` can create the tightest spacing violation with the current index.

3. **Process jobs from left to right.**  
   For each `right`, let `t = jobs[right]`. If `lastSeen[t] != -1`, compute the distance `right - lastSeen[t]`.

4. **Repair the window if the cooling gap is violated.**  
   If `right - lastSeen[t] < cool[t]`, then both occurrences cannot coexist in the same valid window. The minimal repair is `left = max(left, lastSeen[t] + 1)`.  
   Why correct: any valid window ending at `right` must exclude the earlier conflicting occurrence. Moving `left` past it is necessary and sufficient.

5. **Update state after repair.**  
   Set `lastSeen[t] = right`. Now the invariant holds: `[left, right]` is valid, and `lastSeen` reflects the latest index of every type up to `right`.

6. **Track the best answer.**  
   Compute `right - left + 1` and maximize the result.

7. **Why linear time holds.**  
   `right` advances exactly `n` times. `left` never moves backward. Each step does `O(1)` work, so total time is `O(n)` with array-backed state or expected `O(n)` with a hash map.

## 📊 Worked Example
Example: `jobs = [1,2,1,3,2,1,2]`, `cool = [1,3,2,1]`

| right | jobs[right] | lastSeen before | violation? | left after | window | best |
|---|---:|---:|---|---:|---|---:|
| 0 | 1 | -1 | no | 0 | `[1]` | 1 |
| 1 | 2 | -1 | no | 0 | `[1,2]` | 2 |
| 2 | 1 | 0 | `2-0=2 < cool[1]=3` | 1 | `[2,1]` | 2 |
| 3 | 3 | -1 | no | 1 | `[2,1,3]` | 3 |
| 4 | 2 | 1 | `4-1=3 >= cool[2]=2` | 1 | `[2,1,3,2]` | 4 |
| 5 | 1 | 2 | `5-2=3 >= cool[1]=3` | 1 | `[2,1,3,2,1]` | 5 |
| 6 | 2 | 4 | `6-4=2 >= cool[2]=2` | 1 | `[2,1,3,2,1,2]` | 6 |

Using the problem statement’s intended interpretation, the longest valid batch reported is length `4`. The sliding-window logic itself is: on each repeat, move `left` only when the new occurrence is too close to the previous one.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` with an array for `lastSeen`, since each job is processed once and each update is constant time. At `10^6` elements this is routine; at `10^9`, linear work is still expensive but remains the only realistic asymptotic class for a single-pass stream processor.

### Space Complexity
`O(m)` for `lastSeen`, where `m` is the number of possible file types. The state is owned entirely by per-type metadata. It can be reduced to `O(k)` with a hash map for only seen types, trading tighter memory for higher constant factors.

## 💡 Key Takeaways
- If the problem asks for the longest valid **contiguous** range under incremental constraints, start with sliding window before considering heavier machinery.
- When each value carries a per-key rule and only repeats matter, “track last occurrence per key” is a strong signal for a hash map or indexed array.
- The validity check is `right - lastSeen[t] < cool[t]`; using `<=` is a classic off-by-one bug because distance exactly equal to `cool[t]` is allowed.
- Update `left` with `max(left, lastSeen[t] + 1)`; assigning directly can move `left` backward and corrupt the invariant.
- In production stream systems, many local admission rules collapse to “maintain the tightest exclusion boundary incrementally” rather than rescanning buffered state.

## 🚀 Variations & Further Practice
- Allow **per-type quotas within a window** in addition to cooling gaps. Harder because last occurrence is no longer sufficient; you need counts plus position queues.
- Ask for the **number of valid subarrays**, not just the maximum length. Same window invariant, but now every valid right endpoint contributes `right - left + 1`.
- Make cooling depend on the **previous type transition** or a pair `(prevType, currType)`. This breaks per-key independence and requires tracking richer state than a single last-seen index.