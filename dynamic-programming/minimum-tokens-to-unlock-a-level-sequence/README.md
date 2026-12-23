# Minimum Tokens to Unlock a Level Sequence

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, array, optimization

---

## 🗂 Problem Overview
You must unlock a linear sequence of `n` levels from left to right. At each index `i`, either pay `direct[i]` to unlock only that level, or pay `boostCost[i]` to unlock level `i` plus the next `boostLen[i] - 1` levels. Return the minimum total token cost to unlock every level through `n - 1`. The problem is non-trivial because each choice changes the starting point of the remaining suffix, so locally cheap decisions can produce globally worse outcomes.

## 🌍 Engineering Impact
This pattern shows up anywhere a system chooses between fine-grained work and a bundled operation with forward coverage. Examples include CDN cache prewarming versus per-object fetches, storage compaction versus per-segment cleanup, batch API calls versus single-request execution, and streaming systems deciding between record-level handling and windowed processing. At scale, greedy local choices overpay because they ignore suffix effects: a bundle that looks expensive now may eliminate substantial downstream cost. Dynamic programming gives a stable way to price future work, enabling predictable optimization under large input sizes and avoiding combinatorial explosion in planning logic.

## 🔍 Problem Statement
Given three arrays of length `n`:

- `direct[i]`: token cost to unlock only level `i`
- `boostCost[i]`: token cost to activate a booster starting at `i`
- `boostLen[i]`: number of consecutive levels unlocked by that booster

You begin at level `0` and must unlock levels in order until level `n - 1`. A booster used at `i` unlocks levels `i` through `min(n - 1, i + boostLen[i] - 1)`. Covered levels require no additional direct payment.

Return the minimum total cost.

Constraints:

- `1 <= n <= 100000`
- `direct.length == boostCost.length == boostLen.length == n`
- `1 <= direct[i], boostCost[i] <= 1000000000`
- `1 <= boostLen[i] <= n`

Examples:

- `direct = [4,2,7,3]`, `boostCost = [5,6,4,10]`, `boostLen = [2,1,2,1]` → `9`
- `direct = [3,8,2,6,1]`, `boostCost = [10,5,9,4,7]`, `boostLen = [3,2,2,2,1]` → `10`

The key constraint is `n = 100000`: exhaustive search is infeasible, so the solution must be linear or near-linear.

## 🪜 How to Solve This
1. Read the problem → every decision is made at the current leftmost locked level.
2. Notice the structure → from level `i`, there are only two meaningful actions:
   - unlock just `i`
   - unlock a whole block starting at `i`
3. Ask what remains after either action → always a suffix starting at some later index.
4. That means the problem has optimal substructure: if we knew the cheapest cost to finish from every later index, we could price the current choice immediately.
5. Define `dp[i]` = minimum cost to unlock levels from `i` to the end.
6. Then:
   - direct option: `direct[i] + dp[i + 1]`
   - booster option: `boostCost[i] + dp[min(n, i + boostLen[i])]`
7. Take the minimum of those two.
8. Compute from right to left, because `dp[i]` depends only on larger indices.
9. Base case: `dp[n] = 0`, meaning no cost after all levels are already unlocked.

This is the standard “minimum cost over a suffix with jump choices” dynamic programming pattern.

## 🧩 Algorithm Walkthrough
1. **Model the state with suffix DP.**  
   Let `dp[i]` be the minimum cost to unlock every level from index `i` onward. This is the right abstraction because once levels `0..i-1` are handled, their exact history no longer matters; only the next locked index matters.

2. **Set the terminal condition.**  
   Define `dp[n] = 0`. This is correct because if the next index is past the last level, there is nothing left to pay. It anchors all backward transitions.

3. **Evaluate the direct-unlock transition.**  
   If you pay `direct[i]`, only level `i` is consumed, so the next unresolved index is `i + 1`.  
   Transition: `directCost = direct[i] + dp[i + 1]`  
   Invariant: this cost fully unlocks `i..n-1` assuming `dp[i + 1]` is already optimal.

4. **Evaluate the booster transition.**  
   A booster starting at `i` covers `boostLen[i]` levels, capped at the array end. The next unresolved index is `next = min(n, i + boostLen[i])`.  
   Transition: `boostedCost = boostCost[i] + dp[next]`  
   Invariant: all levels before `next` are guaranteed unlocked, so the suffix decomposition remains valid.

5. **Choose the cheaper action.**  
   Set `dp[i] = min(directCost, boostedCost)`. This is correct by optimal substructure: any optimal plan from `i` must begin with one of these two actions.

6. **Iterate right to left.**  
   Since each state depends only on larger indices, reverse iteration ensures dependencies are already computed. This yields an `O(n)` bottom-up dynamic programming solution.

7. **Return `dp[0]`.**  
   That is the minimum cost to unlock the full sequence from the first level.

## 📊 Worked Example
Use Example 1:

- `direct = [4, 2, 7, 3]`
- `boostCost = [5, 6, 4, 10]`
- `boostLen = [2, 1, 2, 1]`

Let `dp[4] = 0`.

| i | direct option | booster reaches | booster option | dp[i] |
|---|---:|---:|---:|---:|
| 3 | `3 + dp[4] = 3` | `4` | `10 + dp[4] = 10` | `3` |
| 2 | `7 + dp[3] = 10` | `4` | `4 + dp[4] = 4` | `4` |
| 1 | `2 + dp[2] = 6` | `2` | `6 + dp[2] = 10` | `6` |
| 0 | `4 + dp[1] = 10` | `2` | `5 + dp[2] = 9` | `9` |

So `dp[0] = 9`.

Interpretation:
- At `0`, booster is better than direct.
- That jumps to `2`.
- At `2`, booster is again better.
- Total cost is `5 + 4 = 9`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each index performs constant work: one direct transition, one booster transition, one `min`, and one bounded jump calculation. This scales comfortably to `10^6` elements in typical environments, while `10^9` elements would be dominated by memory and I/O rather than arithmetic.

### Space Complexity
`O(n)` for the DP array of size `n + 1`. The space is owned entirely by suffix-cost storage. It can be reduced only if additional structure exists in transitions; for arbitrary jump lengths, retaining future states is the simplest and safest trade-off.

## 💡 Key Takeaways
- If each decision at index `i` advances to a later index and asks for the cheapest way to finish the remaining suffix, think one-dimensional DP.
- “Choose one action now, then solve the rest optimally” is the strongest signal that optimal substructure is present.
- Clamp the booster destination with `min(n, i + boostLen[i])`; the DP state is indexed by the next unresolved position, not the last covered one.
- Use 64-bit arithmetic for totals: individual costs fit in 32 bits, but cumulative sums across `100000` levels do not.
- In production planning systems, bundled operations should be priced by downstream impact, not immediate cost; suffix DP is the compact form of that reasoning.

## 🚀 Variations & Further Practice
- Add a limit on how many boosters may be used. The twist is introducing a second DP dimension for remaining booster budget.
- Allow boosters to overlap but require paying a penalty for unused coverage. The harder part is modeling state when forward coverage and waste both matter.
- Make booster cost depend on how many levels remain locked globally, not just on `i`. This breaks simple suffix independence and forces richer state design or alternative optimization techniques.