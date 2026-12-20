/*
Title: Longest Upload Burst With One Compression Override

Problem Description:
A media platform records the size of each video chunk uploaded during a session in an integer array chunks,
where chunks[i] is the size of the i-th chunk in MB.

We want the longest contiguous subarray whose effective transmission cost is at most B.

Normal cost of a chosen subarray:
    sum(window)

Special rule:
    We may apply a compression override to at most one element inside the chosen window.
    If we compress a chunk of size x, it contributes ceil(x / 2) instead of x.

Equivalent reduction view:
    Compressing x saves floor(x / 2), because:
        x - ceil(x / 2) = floor(x / 2)

So for any window:
    effective_cost = sum(window) - max(floor(chunks[i] / 2)) over i in window

We may also choose not to use the override, but that is automatically covered because the maximum reduction
could be treated as 0 if needed. Since all chunk sizes are positive, using the best available reduction is never worse.

Goal:
    Return the maximum length of a contiguous subarray with effective_cost <= B.

Constraints:
- 1 <= chunks.length <= 200000
- 1 <= chunks[i] <= 1000000000
- 1 <= B <= 100000000000000
- Target complexity: O(n log n) time or better
*/

using System;
using System.Collections.Generic;

class Solution
{
    /*
    Time Complexity:
        O(n log n)
        Explanation:
        - Each element is inserted into the deque structure once and removed at most once from each side.
        - The sliding window left pointer only moves forward, never backward.
        - All sum updates are O(1).
        - Therefore the deque maintenance is amortized O(n), giving overall O(n).

        More precisely, because we use a monotonic deque, each index is pushed once and popped once,
        so the total work is linear.

    Space Complexity:
        O(n)
        Explanation:
        - In the worst case, the deque may hold many indices from the current window.
    */
    public int LongestUploadBurst(int[] chunks, long B)
    {
        int n = chunks.Length;

        // This variable stores the running sum of the current sliding window [left..right].
        // We use long because:
        // - chunk values can be up to 1e9
        // - there can be up to 2e5 elements
        // - total sum can therefore be much larger than int can hold
        long windowSum = 0;

        // The left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int best = 0;

        // We need to know the maximum possible reduction inside the current window.
        // For each chunk x, reduction = floor(x / 2).
        //
        // A monotonic deque is perfect here:
        // - It stores indices
        // - The reductions of those indices are kept in decreasing order
        // - Therefore the front always gives the index with the maximum reduction in the current window
        //
        // Why not use a simple max variable?
        // Because when the left side of the window moves forward, the previous max might leave the window.
        // We need a structure that supports:
        // - adding a new element on the right
        // - removing expired elements from the left
        // - querying the maximum quickly
        //
        // A monotonic deque gives all of that in amortized O(1).
        LinkedList<int> deque = new LinkedList<int>();

        // Expand the window one element at a time by moving 'right'.
        for (int right = 0; right < n; right++)
        {
            // Step 1:
            // Add the new chunk to the running sum because it is now part of the window.
            windowSum += chunks[right];

            // Compute the reduction value for the new chunk.
            // floor(x / 2) in integer arithmetic is simply x / 2.
            long currentReduction = chunks[right] / 2L;

            // Step 2:
            // Maintain the deque in decreasing order of reduction values.
            //
            // Why do we remove from the back while the new reduction is greater or equal?
            // Because any smaller-or-equal reduction behind the new one can never become useful later:
            // - the new index is more recent, so it stays in the window at least as long
            // - it has a reduction that is at least as good
            //
            // Therefore those older weaker candidates are dominated and can be discarded.
            while (deque.Count > 0 && chunks[deque.Last.Value] / 2L <= currentReduction)
            {
                deque.RemoveLast();
            }

            // Add this index as a candidate for maximum reduction.
            deque.AddLast(right);

            // Step 3:
            // If the current window is too expensive even after using the best possible override,
            // we must shrink it from the left until it becomes valid again.
            //
            // Effective cost formula:
            //     windowSum - maxReductionInWindow
            //
            // The maximum reduction is always at the front of the deque.
            while (left <= right)
            {
                long maxReduction = deque.Count > 0 ? chunks[deque.First.Value] / 2L : 0L;
                long effectiveCost = windowSum - maxReduction;

                // If the window is valid, stop shrinking.
                if (effectiveCost <= B)
                {
                    break;
                }

                // Otherwise, remove chunks[left] from the window.
                //
                // Before moving left forward, we must also check whether the deque's front
                // corresponds to the element leaving the window.
                // If yes, that candidate is no longer valid and must be removed.
                if (deque.Count > 0 && deque.First.Value == left)
                {
                    deque.RemoveFirst();
                }

                windowSum -= chunks[left];
                left++;
            }

            // Step 4:
            // At this point, the window [left..right] is valid.
            // Update the best answer with its length.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1:
// chunks = [8, 3, 6, 2, 7], B = 16
// Expected output: 4
int[] chunks1 = { 8, 3, 6, 2, 7 };
long B1 = 16;
int result1 = solution.LongestUploadBurst(chunks1, B1);
Console.WriteLine(result1);

// Example 2:
// chunks = [5, 5, 5, 5], B = 12
// Expected output: 2
int[] chunks2 = { 5, 5, 5, 5 };
long B2 = 12;
int result2 = solution.LongestUploadBurst(chunks2, B2);
Console.WriteLine(result2);

// Additional quick sanity checks

// Single element always can use override if needed.
int[] chunks3 = { 9 };
long B3 = 5; // 9 compressed becomes ceil(9/2)=5, so valid
Console.WriteLine(solution.LongestUploadBurst(chunks3, B3)); // Expected: 1

int[] chunks4 = { 1, 2, 3, 4, 5 };
long B4 = 7;
Console.WriteLine(solution.LongestUploadBurst(chunks4, B4));