# Find the Missing Seat Number in a Reserved Row

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Math, Bit Manipulation

---

## 🗂 Problem Overview
Given an array `seats` of length `n`, containing distinct reserved seat numbers drawn from the range `[0, n]`, return the single seat number that is missing. The output is one integer. The non-trivial part is that the complete range has `n + 1` values while the array holds only `n`, so exactly one identifier is absent. The goal is to exploit arithmetic or bit properties for a linear-time, constant-space solution.

## 🌍 Engineering Impact
This pattern shows up anywhere a system expects a contiguous identifier space and needs to detect a single gap cheaply: ticketing platforms reconciling issued vs. scanned seats, warehouse bin audits, shard or partition assignment validation, compiler or linker symbol indexing, and stream-processing systems checking sequence continuity. At scale, sorting or materializing auxiliary sets adds avoidable latency, memory pressure, and cache-unfriendly behavior. A linear pass with constant extra space is the difference between a validation step that stays on the hot path and one that becomes an operational bottleneck during reconciliation, ingestion, or integrity checks.

## 🔍 Problem Statement
You are given an integer array `seats` where:

- `1 <= seats.length <= 10^5`
- Let `n = seats.length`
- Every value is unique
- Each `seats[i]` is in the range `[0, n]`

The row is supposed to contain every seat number from `0` through `n`, inclusive. Since the array has only `n` elements, exactly one seat number from that full range is missing. Return that missing value.

Examples:

- `seats = [3, 0, 1]` → `2`  
  Full range is `[0, 1, 2, 3]`; `2` is absent.

- `seats = [0, 1]` → `2`  
  Full range is `[0, 1, 2]`; `2` is absent.

Edge cases matter: the missing seat can be `0`, can be `n`, or can be anywhere in between. The key constraint driving the algorithm is uniqueness plus the guaranteed complete range except for one missing value.

## 🪜 How to Solve This
1. Read the problem → notice the values are not arbitrary. They are supposed to be exactly the numbers `0..n`, with one missing.

2. That immediately suggests comparing two things:
   - what the full range should contribute
   - what the array actually contributes

3. First idea: sort and scan for the gap. That works, but sorting is `O(n log n)` and throws away the stronger structure already given.

4. Better idea → aggregate. If every number from `0` to `n` should appear once, then:
   - the expected sum is known
   - the expected XOR is known
   - subtracting or XORing the observed values isolates the missing one

5. Why this works: duplicates do not exist, and there is exactly one missing value. That makes cancellation exact.

6. The cleanest mental model is: “complete set minus observed set.”  
   With sum, cancellation happens arithmetically.  
   With XOR, cancellation happens bitwise.

7. For implementation, a single pass is enough. Compute the expected total and subtract each seat, or XOR indices and values as you go. Both give linear time and constant extra space.

## 🧩 Algorithm Walkthrough
1. **Choose the pattern: arithmetic invariant or XOR cancellation.**  
   This is an **array invariant** problem, not a search or sorting problem. The right abstraction is: the full domain `[0..n]` has a known aggregate signature, and the observed array is missing exactly one member.

2. **Initialize the expected aggregate.**  
   For the sum-based approach, compute `expected = n * (n + 1) / 2`. This is the sum of all integers from `0` to `n`. The invariant is that `expected` represents the complete row before any observed seats are removed.

3. **Scan the array once.**  
   For each `seat` in `seats`, subtract it from `expected`. After processing `k` elements, the invariant is: `expected` equals the sum of all still-unmatched values from the full range.

4. **Finish with the remaining value.**  
   After all elements are processed, every present seat has been canceled exactly once. Because values are unique and exactly one is missing, the remaining number is the missing seat.

5. **Why this is correct.**  
   The full range contains every integer once. The input contains the same set except one omitted value. Subtracting all observed values from the full-range sum leaves precisely that omitted value.

6. **Alternative: XOR pattern.**  
   XOR all integers `0..n` and XOR all values in `seats`; equal values cancel because `a ^ a = 0`. The remainder is the missing seat. This avoids overflow concerns in languages with fixed-width integer arithmetic.

## 📊 Worked Example
Using `seats = [3, 0, 1]`

Let `n = 3`  
Expected full-range sum = `3 * 4 / 2 = 6`

| Step | Current seat | Expected before | Expected after |
|------|--------------|-----------------|----------------|
| Init | —            | —               | 6              |
| 1    | 3            | 6               | 3              |
| 2    | 0            | 3               | 3              |
| 3    | 1            | 3               | 2              |

Final result: `2`

Trace interpretation:

1. Start with the sum of the complete range `[0, 1, 2, 3]`.
2. Remove each observed reservation from that total.
3. `3` cancels one expected value.
4. `0` changes nothing numerically, but it is still a valid processed seat.
5. `1` cancels another expected value.
6. The only value not canceled is `2`, so that is the missing seat.

## ⏱ Complexity Analysis

### Time Complexity
`O(n)`. The dominant operation is a single pass over the array, with constant-time arithmetic or XOR per element. At `10^6` elements this is comfortably cheap and cache-friendly. At `10^9`, the algorithm is still asymptotically optimal, though total scan time becomes bounded by memory bandwidth and I/O rather than computation.

### Space Complexity
`O(1)`. The algorithm stores only a few scalar variables such as `n` and the running sum or XOR accumulator. No auxiliary array, hash set, or sort buffer is required. You could trade this for a sorting-based approach, but only by increasing both runtime and memory movement.

## 💡 Key Takeaways
- If the input is “all values from a known contiguous range except one,” think aggregate invariants before thinking sort or hash set.
- Distinct values plus exactly one missing element is a strong signal for sum/XOR cancellation patterns.
- The range is `0..n`, not `0..n-1`; that extra endpoint is the most common off-by-one mistake.
- If you use the sum formula in a fixed-width language, check integer overflow behavior; XOR avoids that class of bug.
- In production systems, exploiting domain guarantees beats generic processing: integrity checks stay linear, branch-light, and memory-efficient.

## 🚀 Variations & Further Practice
- **Find the duplicate and missing number**: one value appears twice and one is absent; cancellation alone is no longer sufficient, so you need stronger algebraic or marking-based reasoning.
- **Find multiple missing numbers in `0..n`**: the single-gap invariant breaks; typical solutions use bitsets, in-place marking, or partitioned XOR strategies.
- **First missing positive**: the expected range is no longer fixed to `0..n`, which forces index-placement or in-place hashing techniques instead of direct arithmetic cancellation.