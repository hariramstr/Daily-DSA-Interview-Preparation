# Find the First Defective Battery Batch

**Difficulty:** Easy &nbsp;|&nbsp; **Topic:** Binary Search &nbsp;|&nbsp; **Tags:** Binary Search, Interactive API, Monotonic Array

---

## 🗂 Problem Overview
Given batches numbered `1..n` and an API `isDefective(batchNumber)`, find the smallest batch index that returns `true`. The defect property is monotonic: once one batch is defective, every later batch is also defective. Return that first defective batch, or `-1` if no defective batch exists. The challenge is not scanning correctness but minimizing expensive API calls, which rules out linear search when `n` can be as large as `10^9`.

## 🌍 Engineering Impact
This pattern shows up anywhere a system transitions once from healthy to unhealthy across an ordered space. Examples include finding the first bad deploy in CI/CD pipelines, the earliest failing Kafka offset in a stream, the first timestamp where a rate-limiter misconfiguration starts rejecting traffic, or the first build artifact corrupted after a toolchain change. At scale, linear probing is operationally expensive: each check may hit storage, trigger a remote validation, or consume test capacity. Binary search turns an otherwise noisy, high-latency diagnostic workflow into a bounded, predictable one, which matters for incident response, rollout safety, and automated remediation.

## 🔍 Problem Statement
You are given an integer `n` representing battery batches produced in chronological order from `1` to `n`, and access to an API:

- `isDefective(batchNumber) -> boolean`

The API is monotonic over the range: there exists some position `p` such that all batches `< p` are good and all batches `>= p` are defective. Your task is to return the smallest defective batch number. If every batch is good, return `-1`.

Constraints:

- `1 <= n <= 10^9`
- `isDefective(batchNumber)` is monotonic on `[1, n]`
- Target time: `O(log n)`
- Extra space: `O(1)`

Examples:

- `n = 8`, first defective = `5` → output `5`
- `n = 6`, no defective batch → output `-1`

The monotonic boundary is the decisive constraint: it converts the problem from search over arbitrary values into boundary detection over an ordered boolean predicate.

## 🪜 How to Solve This
1. Read the problem → notice the array is implicit, not materialized. You cannot inspect values directly; you only ask a yes/no question through `isDefective`.
2. Observe the structure → results look like `false false false true true true`. That is a monotonic predicate with a single transition point.
3. Once you see a single transition in sorted order, think binary search — not for a value, but for the **leftmost `true`**.
4. Maintain a search interval `[left, right]` over possible batch numbers.
5. Probe the midpoint:
   - If `isDefective(mid)` is `true`, the first defective batch is at `mid` or earlier → keep the left half.
   - If `false`, the first defective batch must be after `mid` → keep the right half.
6. Continue until the interval collapses to one candidate.
7. Because the problem allows “no defective batch,” validate the final candidate before returning it. If even that batch is good, return `-1`.

The key mental move is recognizing that the API answers define an ordered boolean boundary, and binary search is the cheapest way to isolate that boundary.

## 🧩 Algorithm Walkthrough
1. **Model the problem as boundary search.**  
   Treat `isDefective(i)` as a monotonic predicate over indices `1..n`: all `false` before some boundary, all `true` after it. This is the classic **Binary Search on Answer / Leftmost True** pattern. It is the right abstraction because we are not searching for equality; we are locating the first index where a predicate flips.

2. **Initialize the search range.**  
   Set `left = 1` and `right = n`. The invariant is: if a defective batch exists, the first defective batch lies within `[left, right]`.

3. **Compute midpoint safely.**  
   Use `mid = left + (right - left) // 2` to avoid overflow in languages with fixed-width integers. With `n` up to `10^9`, this is still good discipline and scales to larger domains.

4. **Shrink based on the predicate.**  
   - If `isDefective(mid)` is `true`, then `mid` could be the answer, but anything after `mid` cannot be the first. Set `right = mid`.  
   - If `false`, then no index `<= mid` can be the first defective batch. Set `left = mid + 1`.

   The invariant becomes tighter each iteration: the first possible defective index, if it exists, remains inside the interval.

5. **Terminate when `left == right`.**  
   At this point there is exactly one candidate boundary index left.

6. **Handle the “no defective batch” case explicitly.**  
   Since the search always converges to some index in `1..n`, call `isDefective(left)` once more. If it is `true`, return `left`; otherwise return `-1`.

This algorithm is correct because each decision discards only indices proven unable to contain the first `true`, while preserving any valid boundary.

## 📊 Worked Example
Example: `n = 8`, first defective batch = `5`

| Step | left | right | mid | isDefective(mid) | Action |
|---|---:|---:|---:|---|---|
| 1 | 1 | 8 | 4 | false | First defective must be after 4 → `left = 5` |
| 2 | 5 | 8 | 6 | true | 6 may be defective, but first could be earlier → `right = 6` |
| 3 | 5 | 6 | 5 | true | 5 may be the first defective → `right = 5` |

Now `left == right == 5`, so the search stops.

Final validation:
- `isDefective(5) == true` → return `5`

Why this works:
- After step 1, batches `1..4` are eliminated.
- After step 2, batches `7..8` are eliminated.
- After step 3, only batch `5` remains as the earliest possible defective batch.

The interval always preserves the first possible `true`.

## ⏱ Complexity Analysis
### Time Complexity
`O(log n)`. Each API call halves the remaining search interval, so the dominant cost is the number of `isDefective` invocations. For `10^6` batches, this is about 20 checks; for `10^9`, about 30. That bounded growth is exactly why binary search is the required strategy.

### Space Complexity
`O(1)`. The algorithm stores only a few scalar variables: `left`, `right`, and `mid`. No auxiliary array or recursion stack is required. Space cannot be meaningfully reduced further without changing the execution model; the real optimization target here is API-call count, not memory.

## 💡 Key Takeaways
- If a problem gives an ordered domain and a predicate that flips once from `false` to `true`, it is almost certainly a left-boundary binary search.
- Interactive APIs with monotonic behavior are a strong signal to optimize for query count rather than raw iteration simplicity.
- Use `right = mid`, not `mid - 1`, when `mid` itself could still be the first defective batch.
- If “no valid answer” is allowed, do not assume the converged index is correct; validate the final candidate and return `-1` when needed.
- In production systems, monotonic state transitions let you replace expensive sequential diagnosis with logarithmic boundary isolation.

## 🚀 Variations & Further Practice
- **First bad version without the `-1` case**: simpler boundary search, but the conceptual twist is proving the answer always exists and removing the final validation.
- **Search in rotated sorted array**: still binary search, but the twist is that global order is broken and must be reconstructed from local comparisons.
- **Find first failing timestamp in a distributed job history**: same monotonic predicate, but harder because each probe may be remote, eventually consistent, or expensive enough to require caching and retry logic.