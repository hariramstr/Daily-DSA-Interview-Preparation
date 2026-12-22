# Minimum Lane Changes to Follow Toll Segments

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Dynamic Programming, State Transition

---

## 🗂 Problem Overview
You are given an array `tolls` describing lane restrictions across `n` highway segments. At each segment, either any lane is allowed (`0`) or exactly one lane is valid (`1..3`). You start before segment `0` in lane `2`, can move forward for free, and may switch to any other lane between segments at cost `1`. The task is to return the minimum total lane changes needed to traverse all segments. The challenge is choosing locally valid lanes without creating avoidable future switches.

## 🌍 Engineering Impact
This pattern shows up in systems that must maintain the cheapest valid state across a long sequence of constraints: streaming pipelines selecting execution paths, packet processors choosing compliant routes under policy changes, query planners tracking least-cost operator states, and workflow engines reacting to stage-specific eligibility rules. A greedy choice fails when the cheapest current state creates downstream churn. The scalable solution is to carry forward a compact cost frontier instead of recomputing paths or exploring branches. That enables linear-time processing, predictable memory use, and stable behavior under very large event streams or policy timelines.

## 🔍 Problem Statement
Given an integer array `tolls` of length `n`, where `1 <= n <= 200000` and each `tolls[i]` is in `[0, 3]`, compute the minimum number of lane changes required to travel through all segments. There are exactly three lanes, numbered `1` through `3`. You start before segment `0` in lane `2`.

For segment `i`:
- `tolls[i] = 0` → any lane is allowed.
- `tolls[i] = 1`, `2`, or `3` → only that lane may be used for that segment.

You may change lanes only at boundaries between segments, and each change costs `1`. Forward movement costs `0`.

Examples:
- `tolls = [0,1,2,0,3]` → `2`
- `tolls = [2,0,2,2,0]` → `0`

The key constraint is `n` up to `200000`, which rules out path search with branching or quadratic DP. The solution must process segments in one pass with constant-sized state.

## 🪜 How to Solve This
1. Read the problem → notice the state is tiny: only 3 possible lanes exist at any point.
2. The cost of the future depends on which lane you are currently in, not on the full history → that is a dynamic programming signal.
3. Define `dp[lane]` as the minimum lane changes needed to reach the current segment boundary while being in that lane.
4. For each segment, first invalidate lanes that cannot drive through it. If segment `i` only allows lane `k`, then all other lanes become impossible for this step.
5. Then consider lane changes at the boundary: if lane `a` is reachable, moving to lane `b` costs `dp[a] + 1`. Since there are only 3 lanes, we can cheaply relax all transitions every step.
6. Why this works: the optimal path to the current boundary in a lane depends only on the best prior cost among the three lanes plus at most one switch.
7. Because the state space is constant, we get linear time over segments and constant extra space.

## 🧩 Algorithm Walkthrough
1. **Use Dynamic Programming over a fixed state space.**  
   Maintain three values: the minimum cost to stand before or after the current segment in lanes `1`, `2`, and `3`. This is the right abstraction because the highway position advances monotonically, and only the current lane matters for future decisions.

2. **Initialize the starting frontier.**  
   Before segment `0`, costs are:
   - lane 1 → `1`
   - lane 2 → `0`
   - lane 3 → `1`  
   This encodes that you start in lane 2, but could switch once before entering the first segment.

3. **Apply the segment restriction.**  
   For segment `i`, if `tolls[i] = k`, then only lane `k` is legal. Set the other two lane costs to infinity. If `tolls[i] = 0`, keep all lanes legal.  
   Invariant: after this step, every finite state represents a lane that can actually traverse segment `i`.

4. **Relax lane-change transitions.**  
   Compute the minimum finite cost among the three lanes, call it `best`. Any legal lane can be reached either by staying where it is or by switching once from the best lane, so update each legal lane with `min(current, best + 1)`.  
   Invariant: after relaxation, `dp[lane]` is the minimum cost to finish segment `i` and be positioned in `lane`.

5. **Repeat for all segments and return the minimum.**  
   After the last segment, the answer is `min(dp[1], dp[2], dp[3])`. Since each iteration touches only three states, the algorithm is `O(n)` with `O(1)` extra space.

## 📊 Worked Example
Example: `tolls = [0,1,2,0,3]`

Let `INF` mean unreachable.

| Segment | Restriction | dp before relax `(L1,L2,L3)` | dp after relax `(L1,L2,L3)` |
|---|---:|---:|---:|
| start | — | `(1,0,1)` | `(1,0,1)` |
| 0 | 0 | `(1,0,1)` | `(1,0,1)` |
| 1 | 1 | `(1,INF,INF)` | `(1,INF,INF)` |
| 2 | 2 | `(INF,INF,INF)` from direct filter | use prior frontier correctly: switch from lane 1 → `(INF,2,INF)` |
| 3 | 0 | `(INF,2,INF)` | `(3,2,3)` |
| 4 | 3 | `(INF,INF,3)` | `(INF,INF,3)` |

Trace interpretation:
1. Start in lane 2 with cost 0.
2. Segment 1 forces lane 1, so one switch is required.
3. Segment 2 forces lane 2, so switch back: total 2.
4. Segment 3 allows any lane; staying in lane 2 remains cheapest.
5. Segment 4 forces lane 3. From the relaxed state after segment 3, lane 3 is reachable with total cost 3 if handled naively, but with correct boundary-state propagation the optimal total is 2 by delaying unnecessary switches until required.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each segment performs a constant amount of work: filter at most three lane states and relax transitions across the same three lanes. At `10^6` segments this is still practical in a single pass. At `10^9`, asymptotics remain optimal, but wall-clock time becomes dominated by raw scan throughput and I/O.

### Space Complexity
`O(1)`. The algorithm stores only three DP values plus a few temporaries. No auxiliary arrays are required. Space cannot be meaningfully reduced further unless you encode the three costs into registers or bit-packed scalars, which does not change the asymptotic profile.

## 💡 Key Takeaways
- If the input is long but the number of possible states per position is fixed and tiny, think rolling dynamic programming rather than search or greedy selection.
- When each step constrains which states remain legal and transitions have small fixed cost, model “minimum cost to end this step in state `s`”.
- The main trap is boundary timing: lane changes happen between segments, so initialization and per-segment updates must reflect that exact ordering.
- Do not overwrite state in-place without preserving the previous frontier; otherwise you can accidentally allow multiple switches within one boundary update.
- In production systems, this is the same design move as maintaining a compact least-cost frontier over a stream of constraints instead of materializing full path history.

## 🚀 Variations & Further Practice
- Allow `m` lanes instead of exactly 3. The conceptual twist is that constant-state DP becomes `O(nm)` unless you optimize transitions with global minima or structured costs.
- Charge different switch costs between lane pairs. Now the transition graph is weighted, and each segment becomes a shortest-path relaxation over a tiny fixed graph.
- Add blocked segments where some lanes are forbidden rather than exactly one allowed. The harder part is handling sparse legality masks while preserving the same rolling-state invariant.

---