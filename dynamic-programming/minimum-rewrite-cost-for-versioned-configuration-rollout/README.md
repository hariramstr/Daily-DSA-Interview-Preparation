# Minimum Rewrite Cost for Versioned Configuration Rollout

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, string, rolling-hash

---

## 🗂 Problem Overview
Given a target string, cover it exactly from left to right using reusable templates, each with a fixed base cost. A template may be rewritten in up to `k` positions per use, paying `penalty` per changed character. The goal is to minimize total cost or return `-1` if no exact partition exists. The challenge is not the DP itself, but making substring-template mismatch checks fast enough under `n = 10^4` and hundreds of templates.

## 🌍 Engineering Impact
This pattern shows up in config rollout systems, binary patching, compiler lowering, DNA/read alignment, and log or event normalization pipelines: assemble a long artifact from reusable fragments while tolerating bounded local edits. At small scale, brute-force matching is acceptable; at production scale, repeated approximate substring checks dominate latency and cost. The useful abstraction is “prefix optimization with expensive local compatibility tests.” Solving it well means separating global planning from local match evaluation, then precomputing enough structure to keep the planner linear-ish instead of quadratic in the rollout length.

## 🔍 Problem Statement
You are given a string `target` of length `n`, an array `templates`, a parallel array `cost`, and integers `k` and `penalty`. You must partition `target` into contiguous blocks, where each block is covered by one template of the same length. A template can be reused arbitrarily many times. For one application of template `i` to substring `target[p..p+L-1]`, where `L = templates[i].length`, the number of mismatched characters must be at most `k`, and the application cost is:

`cost[i] + penalty * mismatches`.

Return the minimum total cost to cover all of `target`, or `-1` if impossible.

Constraints: `n <= 10^4`, up to `500` templates, each template length at most `100`, and total template length at most `2 * 10^4`. That last combination rules out naive per-position full rescans.

Examples:

- `target = "abcaab"`, `templates = ["abc","aab","aca","bb"]`, `cost = [4,3,2,10]`, `k = 1`, `penalty = 5` → `7`
- `target = "aaaa"`, `templates = ["ab","ba","bbb"]`, `cost = [1,1,4]`, `k = 1`, `penalty = 2` → `6`

## 🪜 How to Solve This
1. Read the problem → this is a left-to-right exact cover problem, so prefix DP is the natural outer structure: `dp[pos] = min cost to build target[0..pos-1]`.

2. Then notice the real bottleneck → from each `pos`, every template asks: “how many mismatches against `target[pos..pos+L-1]`?” Doing that character-by-character everywhere is the expensive part.

3. Separate concerns:
   - global decision: which template ends each prefix? → DP
   - local compatibility: how many mismatches does this template have here? → preprocessing / fast query

4. Because template lengths are small but positions are many, precompute mismatch information per template across all valid start positions. A practical route is rolling hash or LCP-style jumping: compare template and target substring in chunks, skip equal runs, and count only mismatch boundaries.

5. Once mismatch count for `(template, position)` is available, the transition is obvious:
   `dp[pos + L] = min(dp[pos + L], dp[pos] + baseCost + penalty * mismatches)` whenever `mismatches <= k`.

6. The final shape is “prefix DP over positions, accelerated by fast approximate string matching.” That is the scalable mental model.

## 🧩 Algorithm Walkthrough
1. **Define the DP state.**  
   Let `dp[i]` be the minimum cost to cover the first `i` characters of `target`. Initialize `dp[0] = 0`, all others to infinity. The invariant: if `dp[i]` is finite, then `target[0..i-1]` can be covered exactly with non-overlapping template applications.

2. **Precompute rolling hashes.**  
   Build prefix hashes for `target` and for each template. This enables `O(1)` substring equality checks after `O(total length)` preprocessing. The pattern here is **Dynamic Programming + Rolling Hash accelerated mismatch counting**.

3. **Implement fast mismatch counting.**  
   For a template `s` of length `L` at target position `p`, compare `s` with `target[p..p+L-1]`. Use binary search on longest common prefix via hashes, jump over equal segments, then advance past one mismatch. Repeat until either all characters are consumed or mismatches exceed `k`. This avoids rescanning equal runs.

4. **Enumerate valid transitions.**  
   For every reachable `i`, try each template whose length `L` satisfies `i + L <= n`. Compute mismatches between the template and `target[i..i+L-1]`. If mismatches `<= k`, update:
   `dp[i + L] = min(dp[i + L], dp[i] + cost[t] + penalty * mismatches)`.

5. **Maintain correctness.**  
   Every transition covers exactly one next contiguous block, so overlaps cannot occur. Because all coverings are partitions of prefixes, the DP explores every legal construction exactly through its last block.

6. **Return the answer.**  
   If `dp[n]` is still infinity, no exact cover exists; otherwise return `dp[n]`. The invariant at termination: `dp[n]` is the minimum cost over all valid full partitions.

## 📊 Worked Example
Use Example 1:

`target = "abcaab"`, `templates = ["abc","aab","aca","bb"]`, `cost = [4,3,2,10]`, `k = 1`, `penalty = 5`

| Position `i` | Reachable cost `dp[i]` | Template tried | Mismatches | Transition cost | Updated state |
|---|---:|---|---:|---:|---|
| 0 | 0 | `"abc"` on `"abc"` | 0 | 4 | `dp[3] = 4` |
| 0 | 0 | `"aca"` on `"abc"` | 1 | 7 | `dp[3] = min(4, 7)` |
| 0 | 0 | `"aab"` on `"abc"` | 2 | invalid | skip |
| 3 | 4 | `"aab"` on `"aab"` | 0 | 3 | `dp[6] = 7` |
| 3 | 4 | `"abc"` on `"aab"` | 2 | invalid | skip |
| 3 | 4 | `"bb"` on `"aa"` | 2 | invalid | skip |

Final DP states of interest: `dp[0] = 0`, `dp[3] = 4`, `dp[6] = 7`.

Answer: `7`.

## ⏱ Complexity Analysis
### Time Complexity
With prefix DP plus fast mismatch counting via rolling hash and LCP jumping, the runtime is `O(n * m * (k + 1) * log L)` in the practical bounded-mismatch formulation, where `m` is the number of templates and `L <= 100`. The dominant work is repeated mismatch queries, not the DP table itself. This is tractable at `10^4` positions; a naive full character rescan per transition scales much worse.

### Space Complexity
Space is `O(n + totalTemplateLength + n)` depending on hash storage and the `dp` array, effectively `O(n + totalTemplateLength)`. The main owners are prefix hashes and DP. You can reduce constant factors by grouping templates by length, but not the asymptotic footprint without recomputing match structure on demand.

## 💡 Key Takeaways
- If the problem says “cover a string exactly from left to right with reusable pieces,” think prefix DP immediately.
- If each DP transition requires repeated substring/template comparison, look for a preprocessing layer: rolling hash, Z-function, suffix tools, or bitset matching.
- Be careful that a template application is valid only when it stays inside bounds: `pos + template.length <= n`.
- Count mismatches against the aligned target substring, not against arbitrary occurrences; this is a positional comparison problem, not substring search.
- At scale, the winning design is often a two-layer system: a global optimizer over states and a specialized local compatibility oracle that makes transitions cheap.

## 🚀 Variations & Further Practice
- Allow insertions and deletions, not just substitutions. The local check becomes edit distance instead of Hamming distance, and the transition oracle is substantially more expensive.
- Add a per-template usage cap or cooldown. The DP state must then encode resource constraints, turning a simple prefix DP into a higher-dimensional optimization problem.
- Let templates overlap with “best write wins” semantics. The problem stops being a clean partition DP and starts looking like interval scheduling plus conflict resolution.