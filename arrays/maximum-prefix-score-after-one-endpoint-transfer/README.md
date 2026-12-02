# Maximum Prefix Score After One Endpoint Transfer

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Prefix Sum, Greedy

---

## 🗂 Problem Overview
Given an integer array, count how many prefixes have strictly positive sum. You may apply at most one endpoint transfer: move the first element to the end, move the last element to the front, or do nothing. Return the maximum achievable score. The challenge is that one move shifts the value of many prefix sums simultaneously, so a local comparison is insufficient. With `n` up to `2 * 10^5`, any recomputation per candidate arrangement is too expensive.

## 🌍 Engineering Impact
This pattern shows up anywhere a single boundary mutation reweights every downstream cumulative metric. Examples include streaming pipelines where one buffered event is reinserted at the opposite edge, distributed rate-limiters that evaluate cumulative budget health, and ranking or scheduling systems where moving one urgent task changes all subsequent running totals. At scale, brute-force recomputation turns a linear health check into repeated full scans, which is exactly how latency spikes and capacity waste appear in production. The useful abstraction is to model the move as a uniform shift over a range of prefix sums, then count threshold crossings efficiently.

## 🔍 Problem Statement
You are given an integer array `nums` of length `n`, where `1 <= n <= 200000` and `-10^9 <= nums[i] <= 10^9`.

Define `prefixSum[i] = nums[0] + ... + nums[i]`. The prefix score is the number of indices `i` such that `prefixSum[i] > 0`.

You may perform at most one operation:

- move `nums[0]` to the end, or
- move `nums[n - 1]` to the beginning, or
- do nothing.

Return the maximum possible prefix score.

Examples:

- `nums = [4, -10, 3, 2]` → `2`
- `nums = [-5, 7, 1, -2, 3]` → `5`

The key constraint is `n = 2e5`: you need an `O(n)` or `O(n log n)` solution. Rebuilding prefix sums for each possible move is unnecessary because there are only three candidate arrays, and each move transforms prefix sums in a structured way.

## 🪜 How to Solve This
1. Start with the obvious baseline: compute the original prefix sums and count how many are positive.

2. Then ask what an endpoint transfer really changes. It does **not** create arbitrary new prefixes; it shifts a whole block of prefix sums by one constant.

3. If you move the last element `x` to the front, every prefix except the final full-array prefix becomes `x + oldPrefix[i-1]`. So the new score depends on how many old prefix sums are greater than `-x`.

4. If you move the first element `y` to the back, the new prefixes become `oldPrefix[i+1] - y` for the first `n-1` positions. So now you need to know how many suffix-starting prefixes exceed `y`.

5. That observation turns the problem into counting threshold comparisons over the already computed prefix array.

6. Since there are only three scenarios—no move, last-to-front, first-to-back—you can evaluate each in one linear pass, or precompute the prefix sums once and derive all three scores directly.

7. The mental model is: one endpoint move induces a range-wide additive transform on prefix sums. Once you see that, the problem becomes prefix-sum algebra, not simulation.

## 🧩 Algorithm Walkthrough
1. **Build prefix sums** using a standard **Prefix Sum** pattern.  
   Let `pref[i]` be the sum of `nums[0..i]`. This gives the original score immediately by counting indices where `pref[i] > 0`.  
   Invariant: `pref[i]` exactly represents the cumulative sum up to `i`.

2. **Evaluate the “do nothing” case.**  
   This is the baseline answer.  
   Invariant: `ans` is the best score seen so far.

3. **Evaluate moving the last element to the front.**  
   Let `x = nums[n-1]`. The new array is `[x, nums[0], ..., nums[n-2]]`.  
   New prefix sums are:
   - at index `0`: `x`
   - at index `i >= 1`: `x + pref[i-1]`
   - final total remains `pref[n-1]`
   
   So the score is:
   - `1` if `x > 0`
   - plus the count of `i in [0, n-2]` where `x + pref[i] > 0`
   
   This is correct because every shifted prefix includes the moved element exactly once.

4. **Evaluate moving the first element to the end.**  
   Let `y = nums[0]`. The new array is `[nums[1], ..., nums[n-1], y]`.  
   New prefix sums are:
   - for `i in [0, n-2]`: `pref[i+1] - y`
   - final total remains `pref[n-1]`
   
   So count how many `pref[j] > y` for `j in [1, n-1]`.  
   This works because removing the first element subtracts `y` from every earlier cumulative sum in the rotated array.

5. **Take the maximum of the three scores.**  
   The pattern is **Prefix Sum + Greedy case analysis**: only three candidate states exist, and each can be scored from the same prefix array without rebuilding arrays.

## 📊 Worked Example
Take `nums = [-5, 7, 1, -2, 3]`.

Prefix sums:

| i | nums[i] | pref[i] |
|---|---------|---------|
| 0 | -5      | -5      |
| 1 | 7       | 2       |
| 2 | 1       | 3       |
| 3 | -2      | 1       |
| 4 | 3       | 4       |

1. **Do nothing**  
   Positive prefixes: `2, 3, 1, 4` → score `4`.

2. **Move last to front (`x = 3`)**  
   New prefixes are:
   - `3`
   - `3 + (-5) = -2`
   - `3 + 2 = 5`
   - `3 + 3 = 6`
   - `3 + 1 = 4`  
   Score = `4`.

3. **Move first to end (`y = -5`)**  
   Need `pref[j] > -5` for `j = 1..4`.  
   Values: `2, 3, 1, 4` → all `4` qualify, and the final total is also positive in that same set of prefixes.  
   New array is `[7, 1, -2, 3, -5]`, all `5` prefixes are positive.

Answer: `5`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Build the prefix sums once, then scan them to evaluate the original array, last-to-front, and first-to-back cases. The dominant work is a constant number of linear passes. At `10^6` elements this is routine; at `10^9`, array-resident processing is already infeasible regardless of algorithmic elegance.

### Space Complexity
`O(n)` if you materialize the full prefix array. That space is owned entirely by `pref`. It can be reduced to `O(1)` extra space by carefully streaming counts for the three cases, but the implementation becomes less transparent and easier to get wrong.

## 💡 Key Takeaways
- If a problem allows one boundary move and asks about all prefixes, look for a global transformation of cumulative sums rather than simulating the array mutation.
- When there are only a few legal mutations, treat them as separate algebraic cases and score each directly instead of searching over operations.
- The moved element affects different prefix ranges depending on direction; last-to-front adds a constant to earlier prefixes, first-to-back subtracts the old first element.
- Be careful with index mapping: after last-to-front, new prefix `i` corresponds to old prefix `i-1`; after first-to-back, new prefix `i` corresponds to old prefix `i+1`.
- In production systems, the scalable move is often to model a mutation as a bulk shift over derived metrics, then count threshold crossings without rebuilding state.

## 🚀 Variations & Further Practice
- Allow moving **any one element** to any position once. The harder part is that the prefix impact is no longer a single uniform shift over one contiguous range.
- Allow **up to k endpoint transfers**. This becomes a dynamic programming or state-compression problem because local greedy choices can interact.
- Replace “positive prefix count” with the **maximum prefix length satisfying a threshold** or multiple threshold queries. The twist is supporting fast threshold counting under transformed cumulative sums.