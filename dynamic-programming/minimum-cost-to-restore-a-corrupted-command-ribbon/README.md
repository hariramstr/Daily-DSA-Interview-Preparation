# Minimum Cost to Restore a Corrupted Command Ribbon

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, string, optimization

---

## 🗂 Problem Overview
Given a ribbon string of length `n` over `{'L','R','S','?'}` and a `3 x 3` transition-cost matrix, replace every `?` with `L`, `R`, or `S` to minimize the sum of costs across adjacent pairs. Fixed characters cannot change. The output is the minimum total penalty as a 64-bit integer. The challenge is that each local choice affects future transition costs, so independent or greedy replacement is not correct.

## 🌍 Engineering Impact
This pattern shows up anywhere a sequence must be repaired or completed under pairwise transition costs: Viterbi-style decoding in communication systems, compiler instruction selection with adjacency penalties, search ranking pipelines with diversity constraints, robotics motion smoothing, and DNA/base-call correction. At scale, naive branching explodes exponentially, while greedy heuristics lock in locally cheap states that create expensive downstream transitions. Dynamic programming gives a bounded-state, streaming-friendly solution: linear in sequence length, stable under large inputs, and easy to adapt when the alphabet is small but the sequence is massive.

## 🔍 Problem Statement
You are given a string `ribbon` of length `n` where each character is one of `'L'`, `'R'`, `'S'`, or `'?'`. You are also given a `3 x 3` integer matrix `cost`, where commands are indexed as `L=0`, `R=1`, `S=2`, and `cost[a][b]` is the penalty for placing command `b` immediately after command `a`.

Replace every `'?'` with one of the three commands so that the total penalty across all adjacent pairs is minimized. If `n = 1`, there are no adjacent pairs, so the answer is `0`.

Constraints:
- `1 <= n <= 200000`
- `0 <= cost[i][j] <= 10^9`
- Result fits in signed 64-bit integer

Examples:

- `ribbon = "L?S?"`, `cost = [[5,1,4],[2,3,6],[7,2,1]]` → `7`
- `ribbon = "??"`, `cost = [[8,2,5],[1,7,4],[3,6,9]]` → `1`

The key constraint is large `n`: exponential search is impossible, and even quadratic work is unnecessary.

## 🪜 How to Solve This
1. Read the objective carefully → the total cost is only the sum of adjacent transitions. That means position `i` only interacts directly with position `i-1` and `i+1`.

2. Notice the alphabet is tiny → only 3 possible commands per position. Large `n`, tiny state space is a classic dynamic programming signal.

3. Define the right state → “minimum cost to build the prefix ending at position `i` if the chosen character at `i` is `c`.” Once you know the last character, the full earlier history is irrelevant.

4. Handle fixed vs unknown characters → if `ribbon[i]` is fixed, only one state is allowed; if it is `?`, all three are candidates.

5. Transition naturally → for each allowed current character `cur`, try all allowed previous characters `prev` and add `cost[prev][cur]`.

6. Compress memory → each row depends only on the previous row, so keep just 3 values instead of an `n x 3` table.

That yields linear time with constant extra space.

## 🧩 Algorithm Walkthrough
1. **Map commands to indices.**  
   Use `L -> 0`, `R -> 1`, `S -> 2`. This aligns the string domain with the `cost` matrix and avoids branching-heavy logic later.

2. **Define the DP pattern explicitly: finite-state dynamic programming.**  
   Let `dp[c]` mean: minimum penalty for the processed prefix, assuming the last chosen command is `c`. This is the right abstraction because the objective depends only on adjacent pairs, so the last symbol is a sufficient summary of the prefix.

3. **Initialize the first position.**  
   For position `0`, any allowed character gets cost `0`, because no transition exists yet. Disallowed characters get `INF`.  
   Invariant: after initialization, `dp[c]` is correct for prefix length `1`.

4. **Process positions left to right.**  
   For each position `i`, build `next[3] = INF`. For every allowed current command `cur`, compute:  
   `next[cur] = min(dp[prev] + cost[prev][cur])` over all `prev` with finite `dp[prev]`.  
   If the ribbon character is fixed, only its matching `cur` is considered.

5. **Maintain the invariant.**  
   After processing index `i`, `next[c]` equals the minimum cost for `ribbon[0..i]` ending in command `c`. This holds because every valid full prefix ending in `c` must come from some valid prefix ending in `prev`, plus exactly one transition cost.

6. **Roll the state forward.**  
   Assign `dp = next` and continue. Only the previous row matters, so full-table storage is unnecessary.

7. **Return the final minimum.**  
   The answer is `min(dp[0], dp[1], dp[2])` after the last position, restricted implicitly by fixed-character feasibility.

## 📊 Worked Example
Take `ribbon = "L?S?"` and:

| From\To | L | R | S |
|---|---:|---:|---:|
| L | 5 | 1 | 4 |
| R | 2 | 3 | 6 |
| S | 7 | 2 | 1 |

Trace:

| i | char | dp[L] | dp[R] | dp[S] |
|---|---|---:|---:|---:|
| 0 | L | 0 | INF | INF |
| 1 | ? | 5 | 1 | 4 |
| 2 | S | INF | INF | 5 |
| 3 | ? | 12 | 7 | 6 |

Explanation:
1. At `i=0`, only `L` is allowed, cost `0`.
2. At `i=1`, try all three choices after `L`: `L=5`, `R=1`, `S=4`.
3. At `i=2`, only `S` is allowed. Best predecessor is `S` with `4 + cost[S][S] = 5`.
4. At `i=3`, from prior `S=5`:  
   `L=12`, `R=7`, `S=6`.

Minimum final cost is `6`, achieved by `LSSS`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n * 3 * 3)`, which is effectively `O(n)` because the alphabet size is constant. Each position evaluates at most 9 transitions. At `10^6` elements this is still practical; at `10^9`, even linear scans become infrastructure problems rather than algorithm problems.

### Space Complexity
`O(1)` auxiliary space. The algorithm stores only two arrays of size 3 (`dp` and `next`) plus a few scalars. You could store the full `n x 3` table only if you also needed reconstruction of the chosen ribbon, trading constant space for path recovery.

## 💡 Key Takeaways
- If the objective is a sum over adjacent pairs, the last symbol is often a sufficient DP state.
- Large sequence length plus tiny fixed alphabet is a strong signal for finite-state dynamic programming.
- Initialize position `0` with zero cost, not self-transition cost; there is no incoming edge to the first character.
- Respect fixed characters by marking disallowed states as `INF`; do not “skip” them or you will admit invalid paths.
- At scale, the transferable design insight is state compression: when history can be summarized by a bounded interface, stream the computation instead of materializing the whole search space.

## 🚀 Variations & Further Practice
- Add a reconstruction requirement: return both minimum cost and one optimal completed ribbon. Same DP, but now you need predecessor tracking or divide-and-conquer path recovery.
- Generalize from 3 commands to an alphabet of size `k`. The conceptual twist is that time becomes `O(nk^2)`, forcing thought about sparsity, matrix structure, or min-plus optimization.
- Add position-specific assignment costs in addition to transition costs. This turns the recurrence into state cost + edge cost, closer to HMM/Viterbi decoding and many production sequence-labeling systems.