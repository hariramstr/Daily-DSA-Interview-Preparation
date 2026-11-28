# Minimum Cost to Restore a Chord Progression with Key Changes

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, prefix-sums, partition-dp

---

## 🗂 Problem Overview
You are given a sequence of measures, each with a chord root `roots[i]` and style label `styles[i]`. Partition the sequence into contiguous sections, assign one musical key `k ∈ [0,11]` to each section, and minimize total cost. A section pays root-to-key circular distance plus `P` for every adjacent style mismatch inside it. Neighboring sections pay `S` only if their assigned keys differ. With `n <= 2000`, brute-force partition enumeration is infeasible; the solution requires structured dynamic programming with fast section-cost queries.

## 🌍 Engineering Impact
This is a classic segmented optimization problem with transition penalties, which shows up in speech diarization, video scene segmentation, compiler phase partitioning, storage tiering, and time-series regime detection. The shape is always the same: contiguous partitions, local segment cost, and cross-boundary transition cost. At small scale, teams often ship greedy heuristics that look plausible but fail badly when local optima interact across boundaries. The DP formulation matters because it gives globally optimal segmentation under explicit business costs. At scale, prefix-precomputed segment costs and low-cardinality state spaces are what make these models operational instead of academic.

## 🔍 Problem Statement
Given:

- `roots[i]` in `[0, 11]`, the chord root for measure `i`
- `styles[i]`, a lowercase letter
- style mismatch penalty `P`
- key-change penalty `S`

Partition the `n` measures (`1 <= n <= 2000`) into one or more contiguous sections. Assign each section a key `k` from `0` to `11`.

For a section `[l..r]` with key `k`, cost is:

1. `sum(circularDistance(roots[i], k))` for `i in [l..r]`
2. `P` times the number of adjacent indices `i` in `[l, r-1]` where `styles[i] != styles[i+1]`

For every boundary between consecutive sections, add `S` if their keys differ.

Return the minimum total cost.

Examples:

- `roots = [0,2,1,7], styles = "aabb", P = 4, S = 3 -> 5`
- `roots = [11,0,1,2], styles = "abca", P = 2, S = 10 -> 5`

The decisive constraint is `n = 2000`: large enough to rule out naive partition search, small enough for `O(n^2 * constant-state)` DP.

## 🪜 How to Solve This
1. Read the problem → this is not just “pick a best key per measure.” Costs depend on **contiguous sections**, so the real choice is where to cut and what key each segment uses.

2. Notice the section cost decomposes cleanly:
   - root-distance cost depends on `(l, r, k)`
   - style penalty depends only on `(l, r)`
   That immediately suggests prefix sums so any segment cost can be queried in `O(1)`.

3. The boundary penalty depends on whether the previous section’s key equals the current section’s key. That means the DP state must remember the **key of the last section**, not just the position.

4. Define `dp[i][k]` = minimum cost to restore prefix `0..i-1` where the last section ends at `i-1` and uses key `k`.

5. Transition by choosing the start `j` of the last section:
   - pay segment cost for `[j..i-1]` with key `k`
   - add the best previous prefix ending at `j-1`, with either same key (no `S`) or different key (`+S`)

6. Because there are only 12 keys, “best previous different key” is still constant-time per transition.

That turns an exponential partition problem into a manageable partition DP.

## 🧩 Algorithm Walkthrough
1. **Precompute circular distances**  
   Build `dist[root][k]` for all `12 x 12` pairs using `min(abs(root-k), 12-abs(root-k))`.  
   This isolates the only non-linear-looking part into a tiny constant table.

2. **Build prefix sums for root costs per key**  
   For each key `k`, compute `rootPrefix[k][i+1] = sum(dist[roots[t]][k])` for `t < i+1`.  
   Then root cost of section `[l..r]` under key `k` is  
   `rootPrefix[k][r+1] - rootPrefix[k][l]`.  
   Invariant: every `(l, r, k)` root cost is queryable in `O(1)`.

3. **Build prefix sums for style changes**  
   Let `styleBreak[i] = 1` if `styles[i] != styles[i+1]`, else `0`, for `0 <= i < n-1`.  
   Prefix these so style penalty inside `[l..r]` is  
   `P * (breakPrefix[r] - breakPrefix[l])`, equivalent to counting breaks between adjacent pairs fully inside the section.

4. **Define the partition DP**  
   Let `dp[i][k]` be the minimum cost for the first `i` measures, where the last section uses key `k`.  
   Pattern: **Partition DP with finite end-state dimension**. This is the right abstraction because each solution is “some previous optimal prefix + one final segment.”

5. **Transition over last-section start**  
   For each `i in [1..n]`, each key `k`, and each `j in [1..i]`, consider last section `[j-1..i-1]`.  
   Segment cost is computed from prefixes.  
   Previous cost is:
   - `0` if `j == 1`
   - otherwise `min(dp[j-1][k], min_{k' != k}(dp[j-1][k'] + S))`

6. **Optimize the cross-key lookup**  
   Since keys are only 12, for each prefix length `t` you can precompute:
   - smallest `dp[t][*]`
   - second smallest `dp[t][*]`
   Then `min_{k' != k}` is `best` unless best uses `k`, in which case use `secondBest`.  
   This preserves correctness while keeping each transition constant-time.

7. **Return the best final state**  
   Answer is `min_k dp[n][k]`.  
   Invariant at completion: every possible partition and final key has been considered exactly once through its last segment.

## 📊 Worked Example
Use `roots = [0,2,1,7]`, `styles = "aabb"`, `P = 4`, `S = 3`.

Style breaks are between indices `(1,2)` only, so:

| Section | Style penalty |
|---|---:|
| `[0..0]` | 0 |
| `[0..1]` | 0 |
| `[0..2]` | 4 |
| `[2..3]` | 0 |

Now trace a few key DP states:

| Prefix `i` | Last key | Best choice |
|---|---:|---|
| 1 | 0 | `[0]` in key 0 → cost 0 |
| 2 | 1 | `[0..1]` in key 1 → `1+1=2` |
| 3 | 1 | extend to `[0..2]` in key 1 → root `2`, style `4`, total `6`; or split as `[0]`,`[1..2]` → `0 + 1 + 0 + 3 = 4` |
| 4 | 7 | finish with `[3]` in key 7 from best prefix at `i=3` |

The DP checks all starts `j` for each ending position and key. Prefix-summed segment costs make those checks cheap, and the minimum over final keys yields the global optimum `5`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n^2 * 12)`, which is effectively `O(n^2)` because the key space is fixed. The dominant work is enumerating every segment end `i`, every segment start `j`, and every current key. At `n = 2000`, this is practical. At `10^6`, quadratic partition DP is dead on arrival; at `10^9`, only heavily constrained streaming approximations would survive.

### Space Complexity
`O(n * 12)` for the DP table plus `O(n * 12)` for root-cost prefixes and `O(n)` for style-break prefixes. Space is owned by prefix-indexed state, not the input. You can reduce DP storage to rolling rows only if transitions stop needing arbitrary earlier prefixes; here they do not, so full prefix state is justified.

## 💡 Key Takeaways
- If a problem asks for an optimal partition into contiguous segments with a per-segment cost, default to partition DP before considering greedy strategies.
- If the boundary cost depends on a small categorical state like “last key,” carry that state in the DP instead of trying to fold it into segment cost.
- The style penalty counts adjacent mismatches **strictly inside** a section; for `[l..r]`, only pairs `(i, i+1)` with `l <= i < r` qualify.
- Be careful with section indexing: using `dp[i]` for the first `i` elements makes the last section `[j-1..i-1]`, which is where most off-by-one bugs happen.
- In production systems, this pattern is the difference between ad hoc local heuristics and globally optimal segmentation under explicit, auditable transition costs.

## 🚀 Variations & Further Practice
- Add a fixed penalty per section, regardless of key change. This introduces a second incentive to avoid over-segmentation and changes the transition economics.
- Replace the 12 fixed keys with an arbitrary large key domain or learned latent states. The same DP shape remains, but the constant-state optimization disappears and transition acceleration becomes the core challenge.
- Make section cost depend on the median or mode of values inside the segment instead of a fixed key. This shifts the problem toward harder segment-statistics DP with more expensive preprocessing.