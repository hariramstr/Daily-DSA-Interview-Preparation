# Minimum Energy to Sync a Split Assembly Line

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Dynamic Programming &nbsp;|&nbsp; **Tags:** dynamic-programming, state-compression, array

---

## 🗂 Problem Overview
Given two per-station energy arrays `a` and `b`, choose exactly one lane at each of `n` stations to minimize total energy. The cost includes the chosen lane cost plus a penalty when consecutive stations use different lanes. Some stations are checkpoints, which force the lane at that station to differ from both immediate neighbors when those neighbors exist. Return the minimum valid total cost, or `-1` if no assignment satisfies all constraints. The challenge is enforcing local three-position constraints in linear time.

## 🌍 Engineering Impact
This pattern shows up in systems that make sequential binary decisions under local compatibility constraints: active/standby routing in streaming pipelines, CPU/GPU stage placement in inference graphs, primary/replica execution in storage engines, and compiler backend instruction-lane selection with transition penalties. At scale, brute-force search collapses immediately because each local choice affects the next transition and sometimes the previous one through checkpoint semantics. A compact DP turns an exponential policy space into a streaming linear pass, which is exactly what you want in schedulers, placement engines, and cost-based planners that must run inside hot control loops.

## 🔍 Problem Statement
You are given:

- `a[i]`: energy to process station `i` on lane A
- `b[i]`: energy to process station `i` on lane B
- `switchCost[i]`: penalty paid when the lane at station `i` differs from station `i-1` (`1 <= i < n`)
- `checkpoint[i]`: `1` if station `i` must differ from both neighbors, else `0`

Choose one lane for every station. If station `i` is a checkpoint, then:
- if `i > 0`, lane[`i`] != lane[`i-1`]
- if `i + 1 < n`, lane[`i`] != lane[`i+1`]

Return the minimum total energy, or `-1` if impossible.

Constraints:
- `1 <= n <= 200000`
- costs up to `10^9`
- answer may exceed 32-bit range

Examples:

```text
Input:
a = [3, 8, 4, 6]
b = [5, 2, 7, 3]
switchCost = [4, 1, 5]
checkpoint = [0, 1, 0, 0]
Output: 18
```

```text
Input:
a = [1, 1, 1]
b = [1, 1, 1]
switchCost = [2, 2]
checkpoint = [1, 1, 1]
Output: -1
```

The `n = 200000` bound rules out backtracking or full-state search; the solution must be linear.

## 🪜 How to Solve This
1. Read the constraints → every station has only two choices, but naive enumeration is still `2^n`, so this is a DP problem.

2. Notice what determines future cost → at station `i`, the only thing that matters from the past is the lane chosen at `i-1`. Transition cost depends only on whether we switch.

3. Then notice the checkpoint twist → validity of choosing lane `i` is affected by:
   - whether `checkpoint[i]` forces `i != i-1`
   - whether `checkpoint[i-1]` already forced `i != i-1`

4. That means each edge `(i-1, i)` may be constrained by either endpoint. So legality of a transition depends only on:
   - previous lane
   - current lane
   - `checkpoint[i-1]`
   - `checkpoint[i]`

5. Once that is clear, the state compresses naturally to:
   - minimum cost up to station `i`
   - ending on lane A or lane B

6. For each station, try both current lanes from both previous lanes, reject illegal transitions, add lane cost and optional switch penalty, and keep the minimum.

7. If both states become unreachable at some position, the instance is impossible.

## 🧩 Algorithm Walkthrough
1. **Use dynamic programming with state compression.**  
   Let `dpA` and `dpB` be the minimum total cost after processing stations up to `i-1`, ending on lane A or B respectively. This is the right abstraction because the problem has optimal substructure and the future depends only on the immediately previous lane.

2. **Initialize the first station.**  
   At `i = 0`, there is no previous station and no switch penalty. So:
   - `dpA = a[0]`
   - `dpB = b[0]`  
   This establishes the invariant: each DP value is the minimum valid cost for all processed stations ending in that lane.

3. **Process stations left to right.**  
   For each `i` from `1` to `n-1`, compute new values `nextA`, `nextB`, initialized to infinity.

4. **Enumerate the four transitions.**  
   Consider previous lane in `{A, B}` and current lane in `{A, B}`. A transition is legal iff all local constraints on edge `(i-1, i)` hold:
   - if `checkpoint[i-1] == 1`, then previous lane must differ from current lane
   - if `checkpoint[i] == 1`, then current lane must differ from previous lane  
   These are the same inequality, but checking both endpoints makes the rule explicit and robust.

5. **Accumulate cost for legal transitions.**  
   Add:
   - prior DP value
   - current lane energy (`a[i]` or `b[i]`)
   - `switchCost[i-1]` if the lane changed

6. **Take minima per ending lane.**  
   Update `nextA` or `nextB` with the minimum legal transition cost. This preserves the invariant for prefix `0..i`.

7. **Detect impossibility.**  
   If both `nextA` and `nextB` remain infinity, no valid assignment exists; return `-1`.

8. **Finish.**  
   After the final station, return `min(dpA, dpB)`.  
   This works because every checkpoint condition involving station `i` is enforced when processing edge(s) adjacent to `i`, so no deferred validation remains.

## 📊 Worked Example
Take:

```text
a = [3, 8, 4, 6]
b = [5, 2, 7, 3]
switchCost = [4, 1, 5]
checkpoint = [0, 1, 0, 0]
```

Checkpoint at station `1` forces station `1` to differ from both `0` and `2`.

| i | Allowed relation with `i-1` | dpA / dpB before | nextA | nextB |
|---|---|---:|---:|---:|
| 0 | start | - | 3 | 5 |
| 1 | must switch | 3 / 5 | 13 (`B→A`) | 9 (`A→B`) |
| 2 | must switch | 13 / 9 | 14 (`B→A`) | 21 (`A→B`) |
| 3 | free | 14 / 21 | 20 (`A→A`) | 22 (`A→B`) |

Trace:
1. Start with station `0`: A costs `3`, B costs `5`.
2. At station `1`, checkpoint forces a switch, so only `A→B` and `B→A` are legal.
3. At station `2`, station `1` still forces difference with its right neighbor, so another switch is mandatory.
4. At station `3`, no checkpoint constrains edge `(2,3)`, so either stay or switch.

Answer: `min(20, 22) = 20`.

## ⏱ Complexity Analysis
### Time Complexity
The algorithm runs in `O(n)` time. For each station, it evaluates a constant number of transitions: two previous lanes × two current lanes. There is no nested scan over prefixes or checkpoint ranges. At `10^6` elements this is still practical; at `10^9`, even linear time is too large, so the problem is fundamentally bounded by input size.

### Space Complexity
The DP uses `O(1)` auxiliary space: just the previous and current costs for the two lanes. Input arrays dominate total memory. You could store a full DP table for reconstruction, but that increases space to `O(n)` and is unnecessary if only the minimum cost is required.

## 💡 Key Takeaways
- If a sequence optimization problem has per-position choices plus penalties based only on adjacent choices, expect a left-to-right DP over the last decision.
- When constraints mention both `i-1` and `i+1`, check whether they still collapse to edge-local legality; that often enables state compression.
- The checkpoint rule is enforced across edges, not at a station in isolation; forgetting to validate both `(i-1,i)` and `(i,i+1)` implications leads to false positives.
- `switchCost[i]` applies between stations `i` and `i+1` conceptually, but in code it is paid when transitioning into station `i+1`; this indexing is the common off-by-one trap.
- In production planners, the winning pattern is often “streaming DP with compact state”: enough history to preserve correctness, nothing more.

## 🚀 Variations & Further Practice
- Add a third lane or `k` lanes. The conceptual twist is that the state remains “last lane,” but transitions become `O(k^2)` unless you optimize with best/second-best minima.
- Make checkpoints span windows of size 3 or 5 instead of immediate neighbors. Now the DP state must retain multiple previous lane choices, increasing state width.
- Require reconstruction of the actual lane assignment, not just the minimum cost. Same recurrence, but you need predecessor tracking or a compressed backpointer strategy.