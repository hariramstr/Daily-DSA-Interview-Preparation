# Longest Restock Span Within Shelf Capacity

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Arrays &nbsp;|&nbsp; **Tags:** Arrays, Sliding Window, Two Pointers

---

## 🗂 Problem Overview
Given an array `boxes` of positive integers and an integer `capacity`, find the maximum length of any contiguous subarray whose sum is at most `capacity`. The output is just that length, not the subarray itself. The challenge is scale: `boxes.length` can reach `100000`, so brute-force enumeration of all ranges is too slow. Because all values are positive, expanding a range only increases its sum, which is the key property that enables an efficient linear-time solution.

## 🌍 Engineering Impact
This pattern shows up anywhere systems need the largest consecutive workload segment that stays within a hard budget: streaming batch formation under memory caps, network packet coalescing under MTU-like limits, log shipping windows under payload ceilings, and rate-limited request grouping in API gateways. At scale, naive range scanning turns into quadratic latency and cache-hostile behavior. The sliding-window approach exploits monotonicity to keep throughput predictable and memory flat. Architecturally, it enables online processing: decisions can be made incrementally as data arrives, without retaining or recomputing the full history for every candidate interval.

## 🔍 Problem Statement
You are given:

- `boxes`, an array where `boxes[i]` is the number of boxes in the `i`-th incoming pallet
- `capacity`, the maximum total number of boxes the temporary shelf can hold

Return the length of the longest contiguous subarray of `boxes` whose sum is less than or equal to `capacity`.

Constraints:

- `1 <= boxes.length <= 100000`
- `1 <= boxes[i] <= 10000`
- `1 <= capacity <= 10^9`
- All values are positive integers

If no single pallet fits, return `0`.

Examples:

- `boxes = [4, 2, 1, 7, 3, 2]`, `capacity = 8` → `3`
- `boxes = [9, 1, 2, 3, 1]`, `capacity = 6` → `3`

The decisive constraint is that the input can be large, ruling out `O(n^2)` range enumeration. The fact that all values are positive is what makes a linear sliding-window solution possible.

## 🪜 How to Solve This
1. Read the problem → we need a **contiguous** block, so this is about ranges, not subsets.
2. The condition is based on the **sum of the current range** being `<= capacity`.
3. Brute force would try every start and end index, but that is `O(n^2)`, which is too expensive for `100000` elements.
4. Notice the crucial constraint: **all numbers are positive**. That means:
   - extending the window to the right can only increase the sum
   - shrinking from the left can only decrease the sum
5. That monotonic behavior is the signal for a **sliding window / two pointers** approach.
6. Keep a window `[left, right]` and a running sum.
7. Expand `right` one pallet at a time.
8. If the sum exceeds `capacity`, move `left` forward until the window becomes valid again.
9. Every time the window is valid, update the best length seen so far.

The reason this works is that once a positive-sum window is too large, no larger window with the same left boundary can become valid again. So each index only needs to enter and leave the window once.

## 🧩 Algorithm Walkthrough
1. **Initialize state**  
   Set `left = 0`, `currentSum = 0`, and `maxLen = 0`. These track the active window, its sum, and the best answer found so far.

2. **Iterate `right` from `0` to `n - 1`**  
   Add `boxes[right]` to `currentSum`. This expands the window by one element on the right. The abstraction here is **Two Pointers / Sliding Window**: one pointer grows the candidate range, the other restores validity when constraints are violated.

3. **Restore the window invariant**  
   While `currentSum > capacity`, subtract `boxes[left]` from `currentSum` and increment `left`.  
   Invariant: after this loop finishes, the window `[left, right]` is the longest valid window ending at `right` with the current left boundary minimized enough to satisfy the capacity constraint.

4. **Update the answer**  
   If the window is valid, compute `right - left + 1` and update `maxLen`. This is correct because every valid window ending at `right` and starting before `left` would have had an even larger sum, so it cannot be valid.

5. **Why linear time holds**  
   `right` advances `n` times. `left` also advances at most `n` times total across the entire run. No index is processed more than twice: once when entering the window, once when leaving it.

6. **Why positivity matters**  
   This method depends on monotonicity. With negative numbers, shrinking the window would not reliably decrease the sum, and the invariant would break. Then prefix sums plus a different data structure would be required.

## 📊 Worked Example
Example: `boxes = [4, 2, 1, 7, 3, 2]`, `capacity = 8`

| right | boxes[right] | currentSum after add | left after shrink | valid window     | length | maxLen |
|------:|-------------:|---------------------:|------------------:|------------------|-------:|-------:|
| 0     | 4            | 4                    | 0                 | `[4]`            | 1      | 1      |
| 1     | 2            | 6                    | 0                 | `[4,2]`          | 2      | 2      |
| 2     | 1            | 7                    | 0                 | `[4,2,1]`        | 3      | 3      |
| 3     | 7            | 14                   | 3                 | `[7]`            | 1      | 3      |
| 4     | 3            | 10                   | 4                 | `[3]`            | 1      | 3      |
| 5     | 2            | 5                    | 4                 | `[3,2]`          | 2      | 3      |

At `right = 3`, adding `7` breaks the capacity, so the window shrinks repeatedly from the left until the sum is back within `8`. The longest valid span remains length `3`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each pallet is added to the running sum once when `right` advances and removed at most once when `left` advances. There is no nested reprocessing of ranges. At `10^6` elements this remains practical; at `10^9`, linear work is still expensive but fundamentally better than any quadratic alternative.

### Space Complexity
`O(1)`. The algorithm stores only a few scalar variables: two indices, a running sum, and the best length. No auxiliary array or heap is required. Space cannot be meaningfully reduced further without changing the execution model.

## 💡 Key Takeaways
- If the problem asks for the longest or shortest **contiguous** range under a threshold and all values are positive, sliding window should be the default candidate.
- The strongest recognition signal is monotonicity: expanding increases the metric, shrinking decreases it, so two pointers can maintain validity incrementally.
- Update `maxLen` only **after** shrinking the window back to `currentSum <= capacity`; doing it earlier records invalid ranges.
- Be careful with the window length formula: for inclusive bounds, it is `right - left + 1`, not `right - left`.
- In production systems, this pattern matters because it converts repeated budget checks over overlapping ranges into a single streaming pass with stable latency and constant memory.

## 🚀 Variations & Further Practice
- Allow negative numbers in `boxes`: sliding window no longer works because sum monotonicity disappears; this pushes the solution toward prefix sums plus ordered structures or binary search variants.
- Find the **minimum-length** contiguous subarray with sum **at least** a target: same two-pointer pattern, but the optimization direction and update condition invert.
- Process a circular array of pallets: the wrap-around constraint complicates pointer movement and requires careful handling to avoid counting more than `n` elements.