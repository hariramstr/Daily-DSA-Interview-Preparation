# Maximum Consecutive Free Lockers After One Reassignment

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Greedy, Prefix Maximum

---

## 🗂 Problem Overview
Given `n` lockers and a sorted list `occupied` of currently taken positions, compute the largest possible length of a consecutive free segment after optionally moving one student from one occupied locker to any other free locker. The challenge is that `n` can be as large as `10^9`, so any solution that models every locker is dead on arrival. The only usable structure is the set of gaps induced by occupied positions.

## 🌍 Engineering Impact
This pattern shows up anywhere sparse occupancy over a huge logical address space matters: memory allocators managing free extents, storage engines tracking unused page ranges, seat or slot schedulers, and distributed systems placing work into sparse capacity windows. At scale, the mistake is treating the domain size as the problem size. What matters is the number of occupied boundaries, not the total coordinate range. The gap-centric view enables sublinear-in-domain solutions, better cache behavior, and predictable latency even when the address space is effectively unbounded.

## 🔍 Problem Statement
You are given an integer `n` and a strictly increasing array `occupied`, where each value is a locker index in `[1, n]`. A locker not listed in `occupied` is free. You may perform at most one reassignment: choose one occupied locker, free it, and move that student into any currently free locker. You may also skip the move.

Return the maximum possible length of the longest consecutive block of free lockers after this operation.

Constraints:

- `1 <= n <= 10^9`
- `1 <= occupied.length <= min(n, 2 * 10^5)`
- `occupied` is strictly increasing

Examples:

- `n = 12, occupied = [3, 8]` → `9`
- `n = 10, occupied = [2, 5, 9]` → `6`

The key constraint is `n` up to `10^9`, which forces an algorithm based on occupied positions and gap lengths rather than scanning lockers.

## 🪜 How to Solve This
1. Read the problem → the state is defined by **free gaps** between occupied lockers, plus the two edge gaps before the first occupied locker and after the last.
2. Ask what moving one occupied locker does → removing an occupied locker can merge its left and right neighboring free gaps, plus the locker itself, into one larger interval.
3. But there is a catch → the moved student must be placed into some free locker, which consumes one free position somewhere.
4. Therefore each occupied locker has two cases:
   - there exists some **other** free gap where we can place the student, so the merged interval stays intact;
   - no such external gap exists, so we must place the student inside the merged interval, shrinking the result by `1`.
5. That reduces the problem to local gap arithmetic plus one global query: “is there any free gap outside the two adjacent gaps of this occupied locker?”
6. To answer that efficiently for every occupied locker, precompute gap lengths and maintain prefix/suffix maxima over those gaps.
7. Then evaluate each occupied locker in O(1), take the best answer, and never touch the full `[1..n]` space.

## 🧩 Algorithm Walkthrough
1. **Model the hallway as gaps.**  
   Build an array `gaps` of length `m + 1`, where `m = occupied.length`.  
   - `gaps[0] = occupied[0] - 1`
   - `gaps[i] = occupied[i] - occupied[i - 1] - 1` for `1 <= i < m`
   - `gaps[m] = n - occupied[m - 1]`  
   Each `gaps[i]` is the count of free lockers in one maximal segment. This is the core **gap decomposition** pattern.

2. **Track the baseline answer.**  
   Without any move, the best answer is simply `max(gaps)`. This preserves correctness when moving is useless or impossible.

3. **Precompute prefix and suffix maxima.**  
   Build `pref[i] = max(gaps[0..i])` and `suff[i] = max(gaps[i..m])`.  
   Invariant: after preprocessing, the largest gap outside any local neighborhood can be queried in O(1). This is the **Prefix Maximum / Suffix Maximum** pattern.

4. **Evaluate removing each occupied locker.**  
   For occupied locker `occupied[i]`, its adjacent free gaps are `gaps[i]` on the left and `gaps[i + 1]` on the right. If we remove that student, these merge into  
   `merged = gaps[i] + 1 + gaps[i + 1]`.

5. **Check whether relocation can happen outside the merged interval.**  
   Query the maximum gap excluding `gaps[i]` and `gaps[i + 1]`. If that external maximum is at least `1`, we can place the student elsewhere and keep `merged` intact. Otherwise, we must consume one locker inside the merged interval, yielding `merged - 1`.

6. **Take the global maximum.**  
   For each `i`, compute the candidate result and update the answer. Since every legal move corresponds to removing exactly one occupied locker and relocating into some free locker, this enumeration is complete.

## 📊 Worked Example
Take `n = 10`, `occupied = [2, 5, 9]`.

First compute gaps:

| Segment | Free lockers | Length |
|---|---:|---:|
| before 2 | `[1]` | 1 |
| between 2 and 5 | `[3,4]` | 2 |
| between 5 and 9 | `[6,7,8]` | 3 |
| after 9 | `[10]` | 1 |

So `gaps = [1, 2, 3, 1]`, baseline answer = `3`.

Now test each occupied locker:

1. Remove `2` → adjacent gaps `1` and `2`, so `merged = 1 + 1 + 2 = 4`.  
   External gaps include lengths `3` and `1`, so relocation can happen outside. Candidate = `4`.

2. Remove `5` → adjacent gaps `2` and `3`, so `merged = 2 + 1 + 3 = 6`.  
   External gaps include lengths `1` and `1`, so relocation can happen outside. Candidate = `6`.

3. Remove `9` → adjacent gaps `3` and `1`, so `merged = 3 + 1 + 1 = 5`.  
   External gaps include lengths `1` and `2`, so candidate = `5`.

Best result: `6`.

## ⏱ Complexity Analysis
### Time Complexity
`O(m)`, where `m = occupied.length`. Building the gap array is linear, prefix/suffix maxima are linear, and evaluating all occupied lockers is another linear pass. This scales comfortably to `2 * 10^5` occupied lockers. The crucial point is that runtime is independent of `n`, so even `n = 10^9` is irrelevant.

### Space Complexity
`O(m)` for the `gaps`, `pref`, and `suff` arrays. This is already modest for the constraint size. You can reduce auxiliary space slightly by using only one directional max array plus rolling state, but the simpler `O(m)` version is usually the better trade-off.

## 💡 Key Takeaways
- If the coordinate space is huge but the occupied positions are sparse and sorted, convert the problem into operations on gaps, not positions.
- When each local decision depends on “best value outside this neighborhood,” prefix/suffix maxima are usually the right constant-time query tool.
- The merged free interval after removing `occupied[i]` is `gaps[i] + 1 + gaps[i+1]`; forgetting the freed locker itself is a classic undercount.
- You cannot assume the merged interval is always achievable: if no other free locker exists, the relocated student must consume one spot inside it, so the candidate becomes `merged - 1`.
- The production lesson is to model sparse state by boundaries and extents; once you do that, large logical domains become cheap to reason about.

## 🚀 Variations & Further Practice
- Allow up to `k` reassignments instead of one. The twist is that local merges start interacting globally, pushing the problem toward interval DP or greedy selection over merge gains.
- Make `occupied` dynamic with insertions and deletions, and answer the maximum-free-block query online. The harder part is maintaining gap structure and global maxima under updates.
- Add weighted lockers or relocation costs. Now maximizing free span competes with movement cost, turning a pure gap-merge problem into an optimization problem with trade-offs.