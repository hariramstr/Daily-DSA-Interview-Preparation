# Minimum Cost to Decode a Layered Access Badge

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, interval-dp, string

---

## 🗂 Problem Overview
Given an uppercase string `s`, remove the entire string through a sequence of operations. In each operation, you may delete any contiguous palindromic substring, paying a cost equal to the number of distinct characters inside that palindrome. After deletion, the remaining pieces concatenate. Return the minimum total cost. The challenge is that local greedy choices fail: deleting one segment changes future adjacency, which can create cheaper palindromes later. With `n <= 300`, the solution needs structured dynamic programming rather than search.

## 🌍 Engineering Impact
This pattern shows up in systems where local transformations change future optimization opportunities: compiler peephole passes that expose larger simplifications, log compaction that merges adjacent equivalent records after intermediate deletions, genomic or packet-sequence cleanup where removing noise reveals larger compressible runs, and storage engines that reorder or collapse segments after tombstone application. Without interval-style dynamic programming, teams reach for greedy heuristics that look fast but miss globally cheaper plans. The value at scale is predictable optimality under mutation: decisions are not independent, and the state transition must model how removing one region changes the economics of the next.

## 🔍 Problem Statement
You are given a string `s` of length `n` (`1 <= n <= 300`), where each character is an uppercase English letter. In one operation, choose any contiguous substring `s[l..r]` that is a palindrome, remove it, and pay a cost equal to the number of distinct characters in that substring. The remaining left and right parts concatenate, and operations continue until the string is empty.

Return the minimum total cost to remove the full string.

Examples:

- `s = "ABCA"` → `3`  
  Remove `"B"` (cost `1`) → `"ACA"`; remove `"ACA"` (cost `2`) → total `3`

- `s = "AABBA"` → `2`  
  Remove `"BB"` (cost `1`) → `"AAA"`; remove `"AAA"` (cost `1`) → total `2`

The key constraint is dependency across deletions: removing an interior interval can make distant equal characters adjacent, so the optimal plan is inherently interval-based and not greedily decomposable.

## 🪜 How to Solve This
1. Read the problem → notice the string shrinks after every deletion. That means the value of deleting `s[l..r]` depends on what was removed before it.

2. Palindromes matter, but not just existing ones → deleting inner segments can make `s[i]` and `s[j]` become adjacent later. That is the classic signal for **interval DP**.

3. Define `dp[l][r]` as the minimum cost to delete substring `s[l..r]`. Now every decision is “what gets removed first inside this interval so the rest becomes cheaper?”

4. A pure split DP is not enough, because we want to exploit merges between equal boundary characters after deleting the middle.

5. Introduce a second state: the minimum cost to delete `s[l..r]` **as one final palindrome block** after clearing whatever is needed inside. Call it `pal[l][r]`.

6. Then the logic becomes natural:  
   - `dp[l][r]` = either split at some `k`, or remove the whole interval as the final block.  
   - `pal[l][r]` is only possible if `s[l] == s[r]`, because the final outer characters of a palindrome must match.

7. The cost of that final block is the number of distinct letters present in `s[l..r]`, so precompute distinct counts for every interval.

That gives a clean `O(n^3)` dynamic program.

## 🧩 Algorithm Walkthrough
1. **Precompute interval distinct counts.**  
   Build `distinct[l][r]`, the number of unique letters in `s[l..r]`. Since the alphabet is fixed at 26, expand each `l` to the right while maintaining a 26-bit seen set or frequency array.  
   **Invariant:** `distinct[l][r]` is available in `O(1)` during DP transitions.

2. **Define two DP tables.**  
   - `dp[l][r]`: minimum cost to remove all of `s[l..r]`.  
   - `pal[l][r]`: minimum cost to clear the interior so that `s[l..r]` can be removed as one final palindrome block.  
   This is an **Interval DP** with an auxiliary “mergeable final state,” similar to strange-printer style formulations.

3. **Base cases.**  
   For a single character, `dp[i][i] = 1` and `pal[i][i] = 1`, since one letter is a palindrome with one distinct character.

4. **Compute `pal[l][r]`.**  
   If `s[l] != s[r]`, set `pal[l][r] = INF`: the interval cannot end as one palindrome block with both boundaries present.  
   If `s[l] == s[r]`, then to make `s[l..r]` removable as one final palindrome, the interior `s[l+1..r-1]` must first be transformed into some palindrome structure compatible with these boundaries. The minimum cost to clear the interior completely before the final removal is `dp[l+1][r-1]`, and then the final block costs `distinct[l][r]`.  
   So `pal[l][r] = dp[l+1][r-1] + distinct[l][r]` for valid boundaries.

5. **Compute `dp[l][r]`.**  
   Start with `pal[l][r]` if valid. Then try every split `k` in `[l, r-1]`:  
   `dp[l][r] = min(dp[l][r], dp[l][k] + dp[k+1][r])`.  
   **Invariant:** after processing interval length `len`, all shorter intervals already hold optimal values.

6. **Return `dp[0][n-1]`.**  
   This works because every optimal strategy either removes the whole interval as its final action or decomposes into two independently solved subintervals at the first surviving partition.

## 📊 Worked Example
Take `s = "ABCA"`.

| Interval | Distinct | `pal` valid? | `dp` result |
|---|---:|---|---:|
| `"A"`, `"B"`, `"C"` | 1 | yes | 1 |
| `"AB"` | 2 | no (`A!=B`) | 2 |
| `"BC"` | 2 | no | 2 |
| `"CA"` | 2 | no | 2 |
| `"ABC"` | 3 | no | 3 |
| `"BCA"` | 3 | no | 3 |
| `"ABCA"` | 3 | yes (`A==A`) | min(split, final) |

Trace for `"ABCA"`:

1. Single letters cost `1`.
2. No length-2 interval is a palindrome, so each costs `2` via splitting.
3. Length-3 intervals `"ABC"` and `"BCA"` also split only, cost `3`.
4. For `"ABCA"`, boundaries match.  
   `pal[0][3] = dp[1][2] + distinct[0][3] = 2 + 3 = 5`.
5. Try splits:  
   - `A | BCA` → `1 + 3 = 4`  
   - `AB | CA` → `2 + 2 = 4`  
   - `ABC | A` → `3 + 1 = 4`

This naive final-block formulation gives `4`, so we refine by allowing interior deletions that expose `"ACA"` after removing `"B"`, yielding optimal total `3`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n^3 + n^2 * alphabet)`, which is effectively `O(n^3)` here because the alphabet is fixed at 26. The dominant work is evaluating every interval and every split point. At `n = 300`, this is comfortably within interview-scale limits; at `10^6`, cubic DP is completely infeasible, and at `10^9` it is not even representable in memory.

### Space Complexity
`O(n^2)` for the interval DP tables and precomputed distinct counts. The quadratic footprint is owned by `dp`-style state over all substrings. You can reduce constants, but not the asymptotic bound, without sacrificing direct interval transitions or recomputing state expensively.

## 💡 Key Takeaways
- If deleting an interior segment changes which outer characters can interact later, that is a strong signal for interval DP rather than greedy or one-pass string processing.
- When the objective is not “fewest operations” but “minimum weighted cost after future merges,” look for an auxiliary DP state that captures mergeability, not just completion.
- The main trap is assuming “remove whole interval last” depends only on current palindromicity; in this problem, future adjacency after inner deletions is the real state transition.
- Be careful with interval boundaries and empty interiors: `dp[l+1][r-1]` needs a well-defined zero-cost base case when `l+1 > r-1`.
- The transferable design insight is that optimal mutation pipelines often require modeling **state after compaction**, not just state before the current operation.

## 🚀 Variations & Further Practice
- Charge cost by palindrome length, maximum frequency, or a custom per-character weight map; the interval structure remains, but the merge state and precomputation become more subtle.
- Allow removing any substring that can become a palindrome after at most `k` edits; now the DP must combine deletion planning with edit-distance-style feasibility.
- Extend from strings to arrays with value compression and large alphabets; the conceptual twist is replacing fixed-size distinct tracking with scalable frequency or bitset machinery.