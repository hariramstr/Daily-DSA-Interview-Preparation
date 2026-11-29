# Longest Sensor Window With Required Alert Diversity

**Difficulty:** Hard &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Two Pointers

---

## 🗂 Problem Overview
Given a stream of alert types, find the longest contiguous window whose counts satisfy every required minimum in `need` while keeping total distinct alert types at or below `maxDistinct`. Return that maximum length, or `0` if no window qualifies. The difficulty is that both constraints are window-local and dynamic: expanding helps satisfy required counts but can also violate the distinct-type cap, so brute-force enumeration is infeasible at the given scale.

## 🌍 Engineering Impact
This pattern shows up in streaming observability pipelines, fraud/event correlation engines, SIEM rule evaluation, ad-serving eligibility windows, and distributed rate-limiters with category quotas. You need to detect the largest recent segment meeting mandatory signal coverage without exceeding diversity or cardinality budgets. At scale, naive rescans turn into quadratic latency, cache churn, and unbounded memory pressure. A single-pass sliding window lets you evaluate long log streams online, preserve throughput under high-cardinality inputs, and make bounded-cost decisions suitable for real-time monitoring and ingestion systems.

## 🔍 Problem Statement
You are given `alerts`, an array of length `n`, where `alerts[i]` is the alert type at time `i`. You are also given `need`, where each pair `[type, minCount]` requires any valid window to contain that `type` at least `minCount` times. The window may also contain unrelated types, but the total number of distinct alert types in the window must be at most `maxDistinct`.

Return the length of the longest contiguous subarray satisfying both constraints, or `0` if none exists.

Constraints:
- `1 <= n <= 200000`
- `1 <= need.length <= 100000`
- alert and type values can be as large as `10^9`
- all required types are unique

Example 1:
- `alerts = [4,1,2,1,3,2,1,4,3,2]`
- `need = [[1,2],[2,2],[3,1]]`
- `maxDistinct = 4`
- Output: `8`

Example 2:
- `alerts = [7,5,7,8,5,9,7,5]`
- `need = [[7,2],[5,2],[8,1]]`
- `maxDistinct = 3`
- Output: `5`

The key algorithmic driver is scale: checking all subarrays is `O(n^2)` and will time out.

## 🪜 How to Solve This
1. Read the constraints → `n` is up to `200000`, so any solution that revisits many subarrays is dead on arrival.

2. Notice both rules are about a contiguous window:
   - required types must reach minimum counts
   - total distinct types must stay within a cap  
   That is a classic signal for a sliding window with two pointers.

3. Ask what state the window must maintain:
   - frequency of every alert type currently inside
   - current distinct-type count
   - how many required types are already satisfied

4. Expand the right pointer to gain counts. This can only help with required minima, but it may break the distinct limit.

5. When distinct types exceed `maxDistinct`, shrink from the left until feasibility is restored. That keeps the window admissible on the distinct-count dimension.

6. Once the window is feasible and all required types are satisfied, it is valid. Record its length, then keep expanding; shrinking at that point is unnecessary unless distinct count is violated.

7. The core insight: one constraint is enforced eagerly (`distinct <= maxDistinct`), while the other is tracked as a completion metric (`all requirements satisfied`).

## 🧩 Algorithm Walkthrough
1. **Preprocess requirements using a hash map.**  
   Store `required[type] = minCount`. Let `requiredKinds = need.length`. This gives `O(1)` expected lookup for whether an alert type matters and what threshold it must hit.

2. **Initialize the sliding window state.**  
   Use the **Two Pointers / Sliding Window** pattern with `left = 0`. Maintain:
   - `windowCount[type]`
   - `distinctCount`
   - `satisfiedKinds`, the number of required types whose current count is at least their minimum

3. **Expand with the right pointer.**  
   For each `alerts[right]`, increment its count. If its count changes from `0 -> 1`, increment `distinctCount`. If it is a required type and its count reaches exactly `required[type]`, increment `satisfiedKinds`.  
   Invariant: counts reflect exactly `alerts[left..right]`.

4. **Restore feasibility when distinct types exceed the cap.**  
   While `distinctCount > maxDistinct`, remove `alerts[left]` and advance `left`. If a required type drops from exactly `required[type]` to below it, decrement `satisfiedKinds`. If any type count becomes zero, decrement `distinctCount`.  
   Invariant: after this loop, the window is the longest suffix ending at `right` that satisfies the distinct constraint.

5. **Check validity.**  
   If `satisfiedKinds == requiredKinds`, then every required minimum is met and the distinct cap already holds, so the current window is valid. Update the answer with `right - left + 1`.

6. **Why this is correct.**  
   Each element enters the window once and leaves once. The left pointer only moves forward, so we never miss a longer valid window ending at a given `right`: after enforcing distinct feasibility, the current `[left..right]` is the widest feasible candidate for that endpoint.

## 📊 Worked Example
Using Example 1: `alerts = [4,1,2,1,3,2,1,4,3,2]`, `need = {1:2, 2:2, 3:1}`, `maxDistinct = 4`.

| right | alert | left | distinct | satisfiedKinds | valid? | best |
|---|---:|---:|---:|---:|---:|---:|
| 0 | 4 | 0 | 1 | 0 | no | 0 |
| 1 | 1 | 0 | 2 | 0 | no | 0 |
| 2 | 2 | 0 | 3 | 0 | no | 0 |
| 3 | 1 | 0 | 3 | 1 | no | 0 |
| 4 | 3 | 0 | 4 | 2 | no | 0 |
| 5 | 2 | 0 | 4 | 3 | yes | 6 |
| 6 | 1 | 0 | 4 | 3 | yes | 7 |
| 7 | 4 | 0 | 4 | 3 | yes | 8 |
| 8 | 3 | 0 | 4 | 3 | yes | 9 |
| 9 | 2 | 0 | 4 | 3 | yes | 10 |

For this input, the full window is valid, so the maximum is `10`. The same mechanics handle cases where expansion introduces a new fifth type and forces left-shrinks until distinct count returns to `4`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n + m)` expected time. Building the requirement map costs `O(m)`, and the sliding window processes each alert at most twice: once when `right` includes it and once when `left` removes it. At `10^6` scale this remains linear and practical; at `10^9`, throughput becomes an infrastructure problem, not an algorithmic one.

### Space Complexity
`O(m + d)` expected space, where `m` is the number of required types and `d` is the number of distinct alert types that ever appear in the active window. The hash maps own the space. You can compress IDs first, but that mainly changes constants, not asymptotics.

## 💡 Key Takeaways
- If the problem asks for a longest contiguous segment under dynamic count constraints, think sliding window before considering anything heavier.
- When one condition is a hard feasibility bound and another is an accumulation threshold, maintain the bound eagerly and track threshold completion incrementally.
- Update `satisfiedKinds` only on threshold crossings: exactly when a required count reaches `minCount`, and exactly when it falls below during shrink.
- Distinct-count maintenance is easy to get wrong: increment only on `0 -> 1`, decrement only on `1 -> 0`.
- In production stream processing, this pattern is valuable because it turns repeated rescans into bounded incremental state, which is the difference between online evaluation and backlog growth.

## 🚀 Variations & Further Practice
- Allow each required type to have both a minimum and maximum count. The twist is that expansion can now violate requirement feasibility even without breaking distinct-count limits.
- Ask for the number of valid windows instead of the longest one. The harder part is converting endpoint-local validity into a counting strategy without double-counting.
- Add weighted alert types and cap total window cost instead of distinct count. Same sliding-window skeleton, but feasibility depends on aggregate weight rather than cardinality.