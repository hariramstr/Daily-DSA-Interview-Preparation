# Minimum Latency to Compile a Fragmented Build Script

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, trie, string-matching

---

## 🗂 Problem Overview
Given a target string `target` and reusable fragments `parts[i]` with compile latencies `cost[i]`, compute the minimum total cost to assemble `target` exactly from left to right. A fragment can be appended only if it matches the next characters of `target` exactly, and fragments may be reused arbitrarily. Return the minimum cost, or `-1` if assembly is impossible. The challenge is scale: up to `10^5` target characters and `10^5` fragments, so checking every fragment at every position is not viable.

## 🌍 Engineering Impact
This pattern shows up in compilers, package managers, streaming parsers, and search/query rewriting systems: build a final artifact from reusable tokens while minimizing some weighted objective. In production, naive matching explodes when dictionaries are large and prefixes overlap heavily, as in symbol tables, code completion indexes, or rule engines. The right approach combines prefix-sharing data structures with dynamic programming so matching work is proportional to actual reachable states, not the Cartesian product of positions and fragments. That difference determines whether a service survives real input skew, burst traffic, and large rule sets.

## 🔍 Problem Statement
You are given a string `target` of length `n` and `m` fragment strings `parts`, where fragment `parts[i]` has cost `cost[i]`. Starting from an empty string, repeatedly append any fragment whose characters exactly match the next unmatched portion of `target`. Fragments may be reused any number of times. The goal is to form all of `target` with minimum total cost.

Return the minimum total cost, or `-1` if no exact assembly exists.

Constraints:

- `1 <= n <= 10^5`
- `1 <= m <= 10^5`
- `1 <= sum(parts[i].length) <= 2 * 10^5`
- lowercase English letters only
- `1 <= cost[i] <= 10^9`

Example 1:
- `target = "ababa"`
- `parts = ["ab", "aba", "ba", "a"]`
- `cost = [4, 5, 2, 10]`
- Output: `7`

Example 2:
- `target = "codecode"`
- `parts = ["co", "de", "code", "odec"]`
- Valid assembly depends on exact boundary matches; fragments that match only from interior positions do not help unless the DP reaches that boundary.

The key constraint is large input size with many overlapping prefixes, which rules out naive nested matching.

## 🪜 How to Solve This
1. Read the problem → this is shortest-path-style dynamic programming on string positions. Position `i` means “minimum cost to build `target[0..i)`”.

2. From any reachable position `i`, we need all fragments that match `target[i...]`. Doing that by scanning every fragment each time is `O(n * m)` or worse, so matching must be prefix-indexed.

3. Prefix-indexed dictionary of strings → think **Trie**. Shared prefixes are stored once, and walking from `target[i]` forward enumerates exactly the fragments that can start at `i`.

4. Define `dp[i] = min cost to build first i characters`. Initialize `dp[0] = 0`, everything else to infinity.

5. For each position `i` with finite `dp[i]`, walk the trie along `target[i], target[i+1], ...` until the path breaks. Every trie node that marks the end of a fragment gives a transition:
   `dp[j + 1] = min(dp[j + 1], dp[i] + fragmentCost)`.

6. Why this works: every valid assembly is a sequence of exact fragment matches, and every such match is represented as one DP transition. The trie makes those transitions efficient enough for the input bounds.

## 🧩 Algorithm Walkthrough
1. **Build a Trie of all fragments**  
   Insert every string in `parts` into a trie. At the terminal node, store the minimum cost among duplicate fragments with identical text. This matters because only the cheapest version of the same fragment is ever useful.

2. **Define the DP state**  
   Use **Dynamic Programming on prefixes**: `dp[i]` is the minimum cost to assemble `target[0..i)`. The invariant is: once all transitions from positions `< i` are processed, `dp[i]` is the best known cost to reach boundary `i`.

3. **Initialize base conditions**  
   Set `dp[0] = 0` and all other entries to a large sentinel (`INF`). This encodes that the empty prefix costs nothing and all other prefixes are initially unreachable.

4. **Enumerate valid next fragments with trie traversal**  
   For each `i` from `0` to `n - 1`, skip if `dp[i] == INF`. Otherwise, start from the trie root and advance `j = i, i+1, ...` while `target[j]` exists as a trie edge. This traversal enumerates all fragment strings matching `target[i..j]`.

5. **Relax DP transitions**  
   Whenever the current trie node is terminal with fragment cost `c`, update `dp[j + 1] = min(dp[j + 1], dp[i] + c)`. The invariant is preserved: every reachable prefix boundary stores the cheapest assembly found so far.

6. **Return the answer**  
   If `dp[n]` is still `INF`, return `-1`; otherwise return `dp[n]`.

This is the right abstraction because the problem is exactly “minimum-cost path over prefix boundaries,” and the trie turns expensive repeated string matching into shared-prefix traversal.

## 📊 Worked Example
Use Example 1:

- `target = "ababa"`
- `parts = ["ab", "aba", "ba", "a"]`
- `cost = [4, 5, 2, 10]`

`dp[0] = 0`, others = `INF`

| Start `i` | Trie matches from `i` | Updates |
|---|---|---|
| 0 | `"a"` (10), `"ab"` (4), `"aba"` (5) | `dp[1]=10`, `dp[2]=4`, `dp[3]=5` |
| 1 | no match starting with `'b'` except `"ba"` | from `dp[1]=10`: `dp[3]=min(5,12)=5` |
| 2 | `"a"` (10), `"ab"` (4), `"aba"` (5) | from `dp[2]=4`: `dp[3]=5`, `dp[4]=8`, `dp[5]=9` |
| 3 | `"ba"` (2) | from `dp[3]=5`: `dp[5]=min(9,7)=7` |
| 4 | `"a"` (10) | from `dp[4]=8`: `dp[5]=min(7,18)=7` |

Final answer: `dp[5] = 7`, using `"aba"` + `"ba"`.

## ⏱ Complexity Analysis
### Time Complexity
Building the trie costs `O(sumLen)`, where `sumLen = sum(parts[i].length)`. The DP performs a trie walk from each reachable target position, so worst-case time is `O(n * L)` where `L` is the maximum match depth before failure, bounded by total useful traversal over target prefixes. In adversarial inputs this can still be large, but it is dramatically better than `O(n * m * avgLen)` and is the expected interview-grade solution for these constraints.

### Space Complexity
`O(sumLen + n)`. The trie owns `O(sumLen)` nodes across all shared prefixes, and the DP array uses `O(n)`. Space can be reduced only marginally; dropping the DP array would require revisiting states or changing the formulation, which is usually not worth the complexity.

## 💡 Key Takeaways
- If the state is “how far into the target have we built?” and transitions are exact string matches, think prefix DP immediately.
- If many candidate strings share prefixes and must be matched repeatedly against a long target, a trie is usually the right indexing structure.
- Store the minimum cost at terminal trie nodes for duplicate fragment strings; keeping all duplicates just adds useless transitions.
- Be precise about boundaries: `dp[i]` represents `target[0..i)`, so a match ending at index `j` updates `dp[j + 1]`.
- The production lesson is broader than this problem: combine a state-space optimizer (DP) with a domain-specific index (trie) so compute scales with reachable structure, not raw input cross-product.

## 🚀 Variations & Further Practice
- Allow deleting or substituting characters with penalties instead of exact matches. This turns simple prefix DP into weighted automaton or edit-distance-style DP over trie states.
- Add a limit on how many times each fragment may be used. The state now includes inventory or counts, which can blow up dimensionality and forces different pruning strategies.
- Return not just the minimum cost but the number of distinct minimum-cost assemblies. Same transition graph, but now DP must track both best cost and count under tie conditions.