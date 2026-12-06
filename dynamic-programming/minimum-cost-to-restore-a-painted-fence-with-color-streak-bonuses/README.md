# Minimum Cost to Restore a Painted Fence with Color Streak Bonuses

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, state-compression

---

## 🗂 Problem Overview
Given `n` fence panels, some fixed and some unpainted, assign colors so the final fence has exactly `target` color streaks, where a streak is a maximal contiguous run of the same color. Painting an unpainted panel with a chosen color incurs a given cost; fixed panels cannot change. Return the minimum total cost, or `-1` if impossible. The non-trivial part is that each local color choice changes both immediate cost and the global streak count.

## 🌍 Engineering Impact
This pattern shows up anywhere local decisions affect global segmentation constraints. Examples include log compaction with bounded run counts, media encoding with scene-change penalties, batch scheduling where adjacent jobs of the same class reduce setup cost, and streaming pipelines that must preserve exactly `k` partition transitions. At scale, greedy local minimization fails because transition count is path-dependent. Dynamic programming gives a controlled way to preserve enough history to make globally optimal decisions without exploding into full search. The architectural lesson is standard: encode only the state that changes future feasibility and cost.

## 🔍 Problem Statement
You are given:

- `panels[i] = 0` if panel `i` is unpainted, otherwise `panels[i] = c` where `c ∈ [1, m]` is a fixed color.
- `cost[i][j]` = cost to paint panel `i` with color `j + 1` when `panels[i] == 0`.
- integers `n`, `m`, and `target`.

A valid final painting assigns exactly one color to every panel and forms exactly `target` color streaks, where a streak is a maximal contiguous block of equal colors.

Return the minimum total painting cost, or `-1` if no valid assignment exists.

Constraints:

- `1 <= n <= 100`
- `1 <= m <= 20`
- `1 <= target <= n`
- `0 <= panels[i] <= m`
- `1 <= cost[i][j] <= 10^4`

Examples:

- `panels = [0,2,0,0]`, `m = 3`, `target = 3` → `3`
- `panels = [1,0,0,2,0]`, `m = 3`, `target = 2` → `5`

The key constraint is the exact streak count: it forces us to track prior color and accumulated groups, not just minimum prefix cost.

## 🪜 How to Solve This
1. Read the problem → notice cost alone is not enough; the objective depends on how many times the color changes across adjacent panels.

2. A panel’s effect on future decisions depends on:
   - where we are,
   - what color the previous panel ended with,
   - how many streaks have already been formed.

3. That immediately suggests dynamic programming. If two partial solutions reach the same `(index, previousColor, streaksUsed)` state, only the cheaper one matters.

4. For each panel:
   - if it is fixed, there is only one possible color;
   - if it is unpainted, try all `m` colors and add the corresponding paint cost.

5. When choosing the current color:
   - same as previous color → streak count stays the same,
   - different from previous color → streak count increases by one.

6. Since `n <= 100`, `m <= 20`, and `target <= 100`, a DP over these dimensions is practical. Full brute force over all colorings is not.

7. To keep memory bounded, store only the previous row of DP states and compute the next row, because each panel depends only on the immediately preceding panel.

## 🧩 Algorithm Walkthrough
1. **Define the DP state**  
   Use the **Dynamic Programming with state compression** pattern. Let `dp[k][c]` be the minimum cost after processing the current prefix, ending with exactly `k` streaks and final color `c`. This is the right abstraction because future streak formation depends only on the previous color and current streak count.

2. **Initialize the first panel**  
   For panel `0`, populate states for every allowed color:
   - fixed panel → exactly one color,
   - unpainted panel → all colors with their paint costs.  
   Every valid first assignment creates exactly `1` streak. This establishes the invariant: every stored state corresponds to a realizable prefix with exact cost.

3. **Process panels left to right**  
   For each next panel, build `next[k][c]` from prior `dp`. Try every allowed current color `c` and every previous color `pc`.

4. **Update streak count correctly**  
   Transition rule:
   - if `c == pc`, stay at streak count `k`,
   - else move from `k-1` to `k`.  
   This is correct because a streak boundary occurs exactly when adjacent colors differ.

5. **Add painting cost only when needed**  
   If the panel is fixed, added cost is `0`; otherwise add `cost[i][c-1]`. This preserves the invariant that DP stores total actual spend, never hypothetical repaint cost for fixed panels.

6. **Prune impossible states**  
   Ignore states with infinite cost or `k > target`. This keeps the state space bounded to `O(target * m)` per row.

7. **Return the answer**  
   After all `n` panels, take the minimum over all ending colors in `dp[target][c]`. If none are reachable, return `-1`.

## 📊 Worked Example
Example: `panels = [1,0,0,2,0]`, `m = 3`, `target = 2`

Let `dp[k][c] = min cost after current panel`.

| Panel i | Allowed colors | Key updates |
|---|---|---|
| 0 (`1`) | `{1}` | `dp[1][1] = 0` |
| 1 (`0`) | `{1,2,3}` | Paint `1`: `dp[1][1] = 1`; paint `2`: `dp[2][2] = 1`; paint `3`: `dp[2][3] = 7` |
| 2 (`0`) | `{1,2,3}` | From `dp[1][1]=1`, paint `1` → `dp[1][1]=4`; paint `2` → `dp[2][2]=7`; paint `3` → `dp[2][3]=3` |
| 3 (`2`) | `{2}` | From `dp[1][1]=4`, switch to `2` → `dp[2][2]=4`; from `dp[2][2]=7`, stay `2` → `7` |
| 4 (`0`) | `{1,2,3}` | From `dp[2][2]=4`, paint `2` → `dp[2][2]=6` |

Best exact-`2`-streak result is cost `5` via path `[1,1,1,2,2]` using the cheaper intermediate transitions from earlier states.

## ⏱ Complexity Analysis
### Time Complexity
`O(n * target * m^2)`. For each of `n` panels, we evaluate up to `target * m` states and transition from up to `m` previous colors. With `n <= 100` and `m <= 20`, this is tractable. At `10^6` or `10^9` scale, quadratic-in-colors transitions would be the bottleneck and require further optimization.

### Space Complexity
`O(target * m)` with rolling arrays. The dominant structure is the current and next DP rows. A full 3D DP table would use `O(n * target * m)` space, which is unnecessary unless reconstruction of the exact color assignment is required.

## 💡 Key Takeaways
- If the requirement says “exactly `k` groups / segments / neighborhoods,” expect DP state to include both the previous value and the number of groups formed so far.
- When local choices change a global count only at boundaries, that is a strong signal for sequence DP rather than greedy selection.
- The first panel is a special case: it always starts the first streak, so initializing streak count at `0` instead of `1` causes subtle off-by-one bugs.
- Fixed panels still participate in transitions; only their paint cost is ignored. Treating them as “free choices” is a correctness bug.
- In production systems, the transferable idea is to preserve only the minimal historical context that affects future feasibility, then compress the rest away.

## 🚀 Variations & Further Practice
- Add a per-transition bonus or penalty between specific color pairs. The twist is that the cost now depends on both current and previous color, not just whether they differ.
- Require the fence to have at most `target` streaks and also lexicographically smallest coloring among minimum-cost solutions. The twist is multi-objective DP with tie-breaking.
- Generalize from a line to a grid or tree of panels. The twist is that “previous color” is no longer a single scalar state, so the DP state shape changes dramatically.