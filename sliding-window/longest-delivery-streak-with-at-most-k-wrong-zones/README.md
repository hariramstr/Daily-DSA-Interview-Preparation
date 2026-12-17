# Longest Delivery Streak With At Most K Wrong Zones

**Difficulty:** Medium &nbsp;|&nbsp; **Topic:** Sliding Window &nbsp;|&nbsp; **Tags:** Sliding Window, Hash Map, Frequency Counting

---

## 🗂 Problem Overview
Given an array of zone labels in delivery order and an integer `k`, find the longest contiguous segment that can be made uniform by changing at most `k` labels. For any chosen window, the cheapest target label is the one already appearing most often inside it. The challenge is to compute the maximum valid window length efficiently under `zones.length <= 100000`, which rules out checking all subarrays.

## 🌍 Engineering Impact
This pattern shows up anywhere a system needs the longest mostly-consistent run under bounded correction: noisy event streams, observability pipelines, clickstream session classification, OCR cleanup, packet labeling, or fraud heuristics over contiguous activity windows. At scale, brute-force rescanning every candidate segment collapses under throughput and latency targets. The sliding-window formulation enables single-pass processing with bounded state, which matters for stream processors, edge services, and online analytics. Architecturally, it turns an expensive retrospective computation into an incremental one, making real-time anomaly tolerance and “dominant label with limited noise” decisions operationally feasible.

## 🔍 Problem Statement
You are given `zones`, an array of uppercase English letters, and an integer `k`. Return the length of the longest contiguous subarray that can be converted into a segment of identical labels by changing at most `k` elements.

A window is valid if:

- you choose one target label for that window, and
- the number of positions not equal to that target is at most `k`.

Equivalently, for any window of length `L`, if the most frequent label appears `maxFreq` times, then the window is valid when `L - maxFreq <= k`.

Constraints:

- `1 <= zones.length <= 100000`
- `0 <= k <= zones.length`
- `zones[i]` is an uppercase English letter

Examples:

- `zones = ["A","B","A","A","C","A","A"], k = 1` → `5`
- `zones = ["D","D","E","D","F","D","D","D"], k = 2` → `8`

The key constraint is input size: any `O(n^2)` enumeration of subarrays will time out.

## 🪜 How to Solve This
1. Start from the validity condition: a window is fixable if everything except its most common label fits within the `k` allowed changes. That gives the test `windowSize - maxFreq <= k`.

2. Once the problem is expressed as “find the longest contiguous window satisfying a condition,” the right pattern is Sliding Window / Two Pointers. We want to expand greedily and only shrink when the condition breaks.

3. As the right pointer moves, maintain frequency counts of labels inside the current window. That lets us know how many copies of the dominant label we already have.

4. The expensive part would be recomputing the true maximum frequency every time the left pointer moves. The standard optimization is to keep a non-decreasing `maxFreq` seen during expansion. Even if it becomes stale, it never breaks correctness for the final maximum length.

5. So the loop becomes: expand right → update count and `maxFreq` → if too many replacements are needed, move left until valid enough → record best length.

6. This yields a linear pass with constant-size alphabet storage, which is exactly what the constraints demand.

## 🧩 Algorithm Walkthrough
1. **Use the Sliding Window / Two Pointers pattern.**  
   Maintain a window `[left, right]` representing the current contiguous segment under consideration. This is the right abstraction because validity depends only on aggregate state inside a contiguous range, and both pointers move monotonically.

2. **Track per-label frequency inside the window.**  
   Use a hash map or fixed-size array of length 26. When `right` advances, increment the count for `zones[right]`. This gives the frequency distribution needed to evaluate how many edits the window requires.

3. **Maintain `maxFreq`, the highest single-label count seen in the current expansion history.**  
   Update it with `max(maxFreq, count[zones[right]])`. This captures the dominant label candidate. The invariant is: `maxFreq` is at least the true dominant count of some recent window and never decreases.

4. **Check whether the window needs too many replacements.**  
   If `(right - left + 1) - maxFreq > k`, the window cannot be justified under the allowed mistake budget, so advance `left` and decrement that outgoing label’s count.

5. **Shrink only until the window is acceptable again.**  
   The core invariant becomes: after the shrink step, the current window is the largest suffix ending at `right` that satisfies the relaxed validity test. Because both pointers only move forward, total work stays linear.

6. **Record the maximum window length seen.**  
   After each iteration, update `best = max(best, right - left + 1)`.

7. **Why stale `maxFreq` is safe.**  
   We do not recompute `maxFreq` when shrinking. That can temporarily make the window look more valid than it truly is, but it never causes us to miss the optimal answer. It only delays shrinking, and the algorithm still converges to the correct maximum length while preserving `O(n)` time.

## 📊 Worked Example
Example: `zones = ["A","B","A","A","C","A","A"]`, `k = 1`

| right | zone | counts(A/B/C) | maxFreq | window `[left..right]` | size | size - maxFreq | action |
|---|---|---|---:|---|---:|---:|---|
| 0 | A | 1/0/0 | 1 | `[0..0]` | 1 | 0 | keep |
| 1 | B | 1/1/0 | 1 | `[0..1]` | 2 | 1 | keep |
| 2 | A | 2/1/0 | 2 | `[0..2]` | 3 | 1 | keep |
| 3 | A | 3/1/0 | 3 | `[0..3]` | 4 | 1 | keep |
| 4 | C | 3/1/1 | 3 | `[0..4]` | 5 | 2 | shrink left |
| 4 | C | 2/1/1 | 3 | `[1..4]` | 4 | 1 | keep |
| 5 | A | 3/1/1 | 3 | `[1..5]` | 5 | 2 | shrink left |
| 5 | A | 3/0/1 | 3 | `[2..5]` | 4 | 1 | keep |
| 6 | A | 4/0/1 | 4 | `[2..6]` | 5 | 1 | keep |

Best length is `5`, from window `["A","A","C","A","A"]`.

## ⏱ Complexity Analysis
### Time Complexity
`O(n)`. Each element enters the window once when `right` advances and leaves at most once when `left` advances. Frequency updates are `O(1)`, so the dominant cost is a single linear scan. At `10^6` elements this is practical; at `10^9`, throughput and memory locality become the real bottlenecks, not asymptotics.

### Space Complexity
`O(1)` if implemented with a 26-slot array for uppercase letters, or `O(Σ)` for alphabet size in the generalized case. The frequency structure owns the space. You can reduce constant factors with an array instead of a hash map, trading generality for tighter performance.

## 💡 Key Takeaways
• If the problem asks for the longest contiguous segment that stays valid under a bounded number of edits, think sliding window immediately.  
• If validity can be expressed as `window size - dominant frequency <= budget`, frequency counting plus two pointers is usually the right model.  
• The classic trap is shrinking on `>= k` instead of `> k`; exactly `k` replacements is still valid.  
• Another trap is trying to recompute `maxFreq` on every shrink, which preserves correctness but needlessly degrades performance.  
• The transferable design insight is to convert expensive global rescans into incremental state maintenance over a moving boundary.

## 🚀 Variations & Further Practice
- **Longest Repeating Character Replacement**: same core problem on strings; the twist is recognizing that stale `maxFreq` is an intentional optimization, not a bug.
- **Max Consecutive Ones III**: binary version where the “dominant label” collapses to one target value; simpler state, same window invariant.
- **Longest Subarray with At Most K Distinct Elements**: related window pattern, but the constraint shifts from replacement budget to cardinality of the frequency map, changing the shrink condition.