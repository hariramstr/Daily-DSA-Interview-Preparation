# Minimum Cost to Encode a Headline Banner with Reusable Phrases

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, trie, string-matching

---

## 🗂 Problem Overview
Given a target string and a library of reusable phrases with individual costs, compute the minimum total cost to assemble the entire target from left to right. A phrase can be used any number of times, but only when it exactly matches the next substring at the current position. Return the minimum cost, or `-1` if no full construction exists. The hard part is scale: naive phrase-by-phrase matching is too slow for `10^5` target length and `2 * 10^5` total phrase characters.

## 🌍 Engineering Impact
This pattern shows up in dictionary-based compression, template expansion engines, compiler tokenization, search query rewriting, and content assembly pipelines where reusable fragments have non-uniform costs. At small scale, brute-force matching works; at production scale, it collapses under repeated prefix checks and combinatorial branching. The right design combines fast multi-pattern prefix matching with global optimization over positions. That enables predictable latency on large inputs, supports duplicate phrases with different pricing or weights, and avoids local-greedy mistakes that look valid early but create expensive or impossible suffixes later.

## 🔍 Problem Statement
You are given a string `target`, an array `phrases`, and an array `costs` where `costs[i]` is the cost of using `phrases[i]`. You may reuse any phrase unlimited times. Starting from index `0`, you may place a phrase only if it exactly matches `target` at the current position. Your goal is to cover the entire target with such placements while minimizing total cost.

Return the minimum total cost, or `-1` if the target cannot be fully formed.

Constraints:
- `1 <= target.length <= 10^5`
- `1 <= phrases.length <= 10^5`
- `1 <= sum(phrases[i].length) <= 2 * 10^5`
- lowercase English letters only
- `1 <= costs[i] <= 10^9`

Examples:
- `target = "dailyupdate"`, `phrases = ["day","daily","up","update","lyup"]`, `costs = [4,5,2,6,3]` → `11`
- `target = "marketflash"`, `phrases = ["mark","market","flash","ketf","lash"]`, `costs = [3,8,4,10,2]` → `12`

The decisive constraint is large total input size, which rules out checking every phrase at every target position.

## 🪜 How to Solve This
1. Read the problem → this is not plain greedy segmentation. A cheap phrase now can block or worsen the suffix, so we need global optimization over prefix positions.
2. Global optimization over prefixes → think dynamic programming: `dp[i]` = minimum cost to build `target[0:i]`.
3. Transition question → from position `i`, which phrases match `target[i:]`? Doing this by scanning all phrases per position is too expensive.
4. Many strings, shared prefixes → build a Trie. It lets us walk the target from each reachable position and enumerate only phrases that actually match that prefix.
5. Duplicate phrases with different costs → store the minimum terminal cost for each exact phrase in the Trie; higher duplicates are never useful.
6. DP + Trie together → for each reachable `i`, walk forward in the Trie along `target[i], target[i+1], ...`. Every terminal node gives a valid transition to `dp[j+1]`.
7. If `dp[n]` stays infinite, return `-1`; otherwise return `dp[n]`.

This is the natural composition: Trie for efficient candidate generation, DP for optimal composition.

## 🧩 Algorithm Walkthrough
1. **Preprocess phrases into a Trie**  
   Insert every phrase character by character. At the terminal node, store the minimum cost among duplicates. This is correct because identical strings differ only by price; only the cheapest copy can ever be part of an optimal solution.  
   **Invariant:** each Trie path represents a phrase prefix; each terminal stores the best cost for that exact phrase.

2. **Define the DP state**  
   Let `dp[i]` be the minimum cost to construct the first `i` characters of `target`. Initialize `dp[0] = 0`, all others to infinity.  
   **Invariant:** before processing transitions from `i`, `dp[i]` is already the best known cost for prefix `target[0:i]`.

3. **Enumerate valid transitions with Trie-guided matching**  
   For each position `i` where `dp[i]` is finite, start at the Trie root and scan `target[i:]` one character at a time. If the next character is missing in the Trie, stop immediately. If the current Trie node is terminal at position `j`, update `dp[j+1] = min(dp[j+1], dp[i] + terminalCost)`.  
   This is the key **Dynamic Programming + Trie string matching** pattern: generate only feasible phrase matches, not all phrases.

4. **Why this is correct**  
   Every legal construction of the target corresponds to a sequence of phrase matches starting at increasing positions. The Trie finds exactly the phrases that can start at `i`, and DP takes the cheapest path over all such choices. No valid segmentation is skipped, and no invalid segmentation is introduced.

5. **Return the result**  
   If `dp[n]` is still infinity, no full cover exists, so return `-1`. Otherwise return `dp[n]`.  
   **Invariant at termination:** `dp[n]` is the minimum cost over all complete phrase decompositions of `target`.

## 📊 Worked Example
Use `target = "dailyupdate"`.

| Step | Position `i` | `dp[i]` | Trie matches from `i` | Updates |
|---|---:|---:|---|---|
| Init | 0 | 0 | — | `dp[0]=0` |
| 1 | 0 | 0 | `"day"(4)`, `"daily"(5)` | `dp[3]=4`, `dp[5]=5` |
| 2 | 3 | 4 | `"lyup"(3)` | `dp[7]=7` |
| 3 | 5 | 5 | `"up"(2)`, `"update"(6)` | `dp[7]=min(7,7)=7`, `dp[11]=11` |
| 4 | 7 | 7 | no phrase starts with `"d"` path here | no change |
| End | 11 | 11 | complete target | answer `11` |

Trace summary:
1. From index `0`, both `"day"` and `"daily"` are valid.
2. `"day"` allows `"lyup"`, reaching index `7` with cost `7`.
3. `"daily"` allows `"up"` and `"update"`.
4. The direct jump `"daily" + "update"` reaches the end with total cost `11`, which is optimal.

## ⏱ Complexity Analysis

### Time Complexity
Building the Trie costs `O(sum(len(phrases[i])))`. The DP phase performs Trie walks from reachable target positions; in the standard implementation this is `O(total matched traversals)` and worst-case `O(n * L)` where `L` is the maximum phrase length. With the given aggregate phrase size bound, this is practical, and far better than `O(n * number_of_phrases)` brute force. At `10^6`-scale inputs, candidate generation dominates; at `10^9`, neither approach is viable without stronger indexing or streaming constraints.

### Space Complexity
`O(sum(len(phrases[i])) + n)` for the Trie plus the DP array. The Trie owns most of the structural space; `dp` is linear in target length. You can reduce DP to sparse state only if reachability is very low, but that complicates updates and usually does not improve worst-case behavior.

## 💡 Key Takeaways
- If the problem asks for minimum cost to build a string from reusable dictionary entries, think **prefix DP** rather than greedy segmentation.
- If transitions require finding many dictionary strings that match the current suffix, shared-prefix structure is a strong signal for a **Trie-backed DP**.
- Deduplicate identical phrases by keeping only the minimum terminal cost; failing to do this wastes work and can obscure correctness reasoning.
- Be precise about indices: `dp[i]` usually means first `i` characters built, so a match ending at target index `j` updates `dp[j+1]`.
- In production systems, separate **candidate generation** from **global optimization**: the Trie answers “what can start here,” while DP answers “what should we choose overall.”

## 🚀 Variations & Further Practice
- Allow arbitrary per-use penalties or discounts based on the previously chosen phrase; this turns simple prefix DP into DP with expanded state over phrase history.
- Support wildcard characters or typo-tolerant matching in phrases; exact Trie traversal no longer works directly, pushing the solution toward automata or edit-distance-aware indexing.
- Minimize cost while also minimizing the number of phrases among equal-cost solutions; this adds lexicographic optimization and requires careful tie-handling in DP.