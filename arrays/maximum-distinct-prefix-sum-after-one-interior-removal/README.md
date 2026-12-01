# Maximum Distinct Prefix Sum After One Interior Removal

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Prefix Sum, Sliding Window

---

## 🗂 Problem Overview
Given an integer array, remove exactly one non-empty contiguous segment, keeping at least one element. After concatenating the remaining prefix and suffix, compute prefix sums of the new array and require all of them to be distinct. Return the maximum possible remaining length.

The difficulty is that deleting a middle segment shifts every suffix prefix sum by the same offset, so validity depends on interactions between the kept left part and the shifted right part, not on either side independently.

## 🌍 Engineering Impact
This pattern shows up anywhere a cumulative state stream must remain collision-free after dropping a corrupted or low-value interval. Examples include streaming pipelines that splice out bad event ranges, financial ledgers that replay around invalid transaction windows, compiler or linker passes that remove instruction blocks while preserving unique cumulative offsets, and telemetry/rate-limiter systems that compact histories without reintroducing duplicate state checkpoints.

At scale, brute-force recomputation across all cut ranges collapses under quadratic behavior. The useful abstraction is not “remove a segment” but “maintain uniqueness under a moving affine shift of a suffix,” which enables linear-time windowing and predictable latency on large streams.

## 🔍 Problem Statement
You are given `nums` with `1 <= n <= 2 * 10^5` and `-10^9 <= nums[i] <= 10^9`. You must remove exactly one contiguous subarray `nums[l..r]`, where `0 <= l <= r < n`, but the removed segment cannot be the whole array. Concatenate the remaining left and right parts, then compute prefix sums of that new array. The result is valid only if no two prefix sums are numerically equal.

Return the maximum possible length of the remaining array.

Examples:

- `nums = [2, -2, 3, 1, -1]` → `3`  
  Remove `[3, 1]`, remaining `[2, -2, -1]`, prefix sums `[2, 0, -1]`.

- `nums = [1, 2, -3, 4, -1, 2]` → `5`  
  Remove `[-3]`, remaining `[1, 2, 4, -1, 2]`, prefix sums `[1, 3, 7, 6, 8]`.

The key constraint is `n = 2e5`: any approach that checks many candidate removals explicitly is too slow.

## 🪜 How to Solve This
1. Start with prefix sums of the original array. Distinct prefix sums in the kept result are the real condition, so rewrite everything in that language.

2. If we keep `nums[0..l-1]` and `nums[r+1..n-1]`, the left prefix sums stay unchanged. Every suffix prefix sum gets shifted by `prefix[l-1] - prefix[r]`.

3. That means a removal is valid iff:
   - the kept left prefix sums are internally distinct,
   - the kept suffix-derived prefix sums are internally distinct,
   - and the shifted suffix values do not collide with left values.

4. Internal distinctness of a contiguous prefix/suffix can be precomputed from original prefix sums. The hard part is cross-collision between left values and a suffix set under a moving shift.

5. This suggests a sliding-window view on the removed segment. As `r` expands, the kept suffix shrinks; as `l` moves, the shift changes. We need a data structure that tracks whether the current left set intersects the shifted suffix set.

6. Once validity is monotone for a fixed right boundary under pointer movement, two pointers give the maximum kept length in linear time.

## 🧩 Algorithm Walkthrough
1. **Build prefix sums.**  
   Let `P[i] = nums[0] + ... + nums[i]`. After removing `l..r`, the kept left prefix-sum set is `{P[0], ..., P[l-1]}`. The kept suffix contributes values `{P[j] - P[r] + P[l-1] | j > r}`. This algebra is the core reduction.

2. **Precompute maximal valid prefixes and suffixes.**  
   Using hash sets, find for each boundary whether `P[0..k]` is distinct and whether `P[k..n-1]` is distinct. This filters impossible states early: if either kept side already contains duplicates internally, no shift can fix it.

3. **Reframe cross-collision.**  
   A collision between left value `P[i]` (`i < l`) and shifted suffix value `P[j] - P[r] + P[l-1]` (`j > r`) occurs iff  
   `P[j] - P[r] = P[i] - P[l-1]`.  
   So we need disjointness between two sets of normalized values: left differences and suffix differences.

4. **Use a Two Pointers + Hash Counter window.**  
   Sweep `r` from left to right. Maintain the smallest `l` such that removing `l..r` is valid. As `l` moves right, one left-difference leaves and the suffix shift anchor changes; as `r` moves right, one suffix candidate leaves. Hash maps track frequencies of normalized values on both sides.

5. **Maintain invariants.**  
   At every step:
   - left kept prefix sums are distinct,
   - suffix kept prefix sums are distinct,
   - normalized left and suffix sets are disjoint.  
   If any invariant breaks, advance `l` until restored.

6. **Compute answer.**  
   For each valid `(l, r)`, remaining length is `n - (r - l + 1)`. Maximize it. Because each pointer moves at most `n` times and each update is O(1) average, the full algorithm is linear.

## 📊 Worked Example
Take `nums = [1, 2, -3, 4, -1, 2]`.

Prefix sums: `P = [1, 3, 0, 4, 3, 5]`

Try removing the shortest possible segment first.

| `l..r` removed | Remaining array     | New prefix sums | Distinct? |
|---|---|---|---|
| `0..0` | `[2, -3, 4, -1, 2]` | `[2, -1, 3, 2, 4]` | No |
| `1..1` | `[1, -3, 4, -1, 2]` | `[1, -2, 2, 1, 3]` | No |
| `2..2` | `[1, 2, 4, -1, 2]` | `[1, 3, 7, 6, 8]` | Yes |

The first valid removal has length `1`, so the kept length is `6 - 1 = 5`. That is already optimal because we must remove a non-empty segment. The sliding-window algorithm reaches the same conclusion without enumerating all cuts: once it finds a valid single-element deletion, no larger kept length is possible.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)` average time. Prefix construction is linear, and the two-pointer sweep moves each boundary at most `n` times total. Hash-map/set updates dominate and are amortized constant time. This is the difference between finishing comfortably at `10^6` operations and failing completely at `10^9+` style quadratic scans.

### Space Complexity
`O(n)` space. The cost comes from prefix sums plus hash-based structures storing seen values or normalized differences. You can reduce some auxiliary arrays with tighter in-place bookkeeping, but not below linear overall without sacrificing constant-time membership checks that make the sweep viable.

## 💡 Key Takeaways
- If removing a segment changes all values to its right by one shared offset, think in transformed prefix sums rather than raw array elements.
- When the goal is “longest kept portion after one deletion,” a two-pointers view over the removed window is often the right abstraction.
- The removed segment must be non-empty and cannot cover the full array; both constraints matter in final answer computation.
- Cross-collision is not checked on original suffix prefix sums directly; it must be checked after applying the shift induced by the deletion.
- At scale, the winning move is to convert recomputation after edits into incremental maintenance of invariants over moving boundaries.

## 🚀 Variations & Further Practice
- Allow removing up to `k` disjoint subarrays; the hard part becomes maintaining distinctness under multiple independent suffix shifts rather than one.
- Maximize remaining length when prefix sums must be unique modulo `M`; collisions become congruence-based, which changes the hash invariant.
- Support online updates to `nums` and repeated queries; this pushes the problem toward segment trees or balanced structures over prefix-sum transforms.