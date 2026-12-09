/*
Title: Minimum Removals to Fit a Two-Ended Cargo Ramp

Problem Description:
A shipping company loads containers onto a temporary ramp from either the left end or the right end of a line of containers.
The containers are arranged in an array `weights`, where `weights[i]` is the weight of the `i`-th container.

Before loading begins, the company may discard some containers, but only by repeatedly removing a container from the far
left end or the far right end of the current line.

After all removals, the remaining contiguous block of containers must satisfy a safety rule:
the difference between the heaviest and lightest remaining container must be at most `limit`.

Return the minimum number of containers that must be removed so that the remaining contiguous subarray satisfies:

    max(remaining) - min(remaining) <= limit

Key Insight:
Because we are only allowed to remove containers from the two ends, the final remaining containers must form one contiguous
subarray of the original array. So instead of directly thinking about "how many to remove", we can think about:

    "What is the longest contiguous subarray we can keep such that max - min <= limit?"

If the longest valid subarray has length L, and the total array length is N, then the minimum removals is:

    N - L

This transforms the problem into finding the longest valid sliding window.

Constraints:
- 1 <= weights.length <= 2 * 10^5
- 0 <= weights[i] <= 10^9
- 0 <= limit <= 10^9
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - O(n), where n is the length of the array.
      Each index is added to and removed from each deque at most once.

    Space Complexity:
    - O(n) in the worst case for the deques.

    Beginner-friendly summary:
    We use a sliding window [left..right].
    For each right position, we expand the window.
    We must quickly know:
      - the maximum value in the current window
      - the minimum value in the current window

    To do that efficiently, we use two monotonic deques:
      1. maxDeque: stores indices in decreasing order of values
         -> front always points to the maximum value in the window
      2. minDeque: stores indices in increasing order of values
         -> front always points to the minimum value in the window

    If max - min becomes larger than limit, the window is invalid,
    so we move left forward until the window becomes valid again.

    While doing this, we track the longest valid window length.
    The answer is total length - longest valid window length.
    */
    public int MinimumRemovals(int[] weights, int limit)
    {
        int n = weights.Length;

        // These linked lists are used as deques (double-ended queues).
        // We store INDICES, not values, because:
        // 1. We need to know whether an element has moved out of the sliding window.
        // 2. The index lets us compare positions against the current left boundary.
        LinkedList<int> maxDeque = new LinkedList<int>();
        LinkedList<int> minDeque = new LinkedList<int>();

        // left is the starting index of the current sliding window.
        int left = 0;

        // bestLength stores the length of the longest valid window found so far.
        int bestLength = 0;

        // We expand the window one element at a time by moving right from 0 to n - 1.
        for (int right = 0; right < n; right++)
        {
            // ------------------------------------------------------------
            // STEP 1: Insert weights[right] into maxDeque
            // ------------------------------------------------------------
            // maxDeque must remain in decreasing order of values.
            // That means:
            // - The front is always the largest value in the current window.
            // - Before adding the new index 'right', we remove all smaller values
            //   from the back, because they can never become the maximum while
            //   this new larger (or equal) value is still in the window.
            while (maxDeque.Count > 0 && weights[maxDeque.Last!.Value] < weights[right])
            {
                maxDeque.RemoveLast();
            }
            maxDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert weights[right] into minDeque
            // ------------------------------------------------------------
            // minDeque must remain in increasing order of values.
            // That means:
            // - The front is always the smallest value in the current window.
            // - Before adding the new index 'right', we remove all larger values
            //   from the back, because they can never become the minimum while
            //   this new smaller (or equal) value is still in the window.
            while (minDeque.Count > 0 && weights[minDeque.Last!.Value] > weights[right])
            {
                minDeque.RemoveLast();
            }
            minDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid
            // ------------------------------------------------------------
            // The current window is [left..right].
            // It is valid only if:
            //     max(window) - min(window) <= limit
            //
            // Because:
            // - maxDeque.First gives the index of the maximum value
            // - minDeque.First gives the index of the minimum value
            //
            // We can check validity in O(1).
            while (weights[maxDeque.First!.Value] - weights[minDeque.First!.Value] > limit)
            {
                // If the leftmost index of the window is exactly the one stored
                // at the front of maxDeque, then that maximum is leaving the window,
                // so we must remove it from the deque.
                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // Similarly, if the leftmost index is the current minimum,
                // remove it from minDeque as it leaves the window.
                if (minDeque.First!.Value == left)
                {
                    minDeque.RemoveFirst();
                }

                // Move the left boundary rightward to make the window smaller.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: Record the best valid window length
            // ------------------------------------------------------------
            // At this point, the window [left..right] is guaranteed valid.
            // So we compute its length and update the best answer if needed.
            int currentLength = right - left + 1;
            if (currentLength > bestLength)
            {
                bestLength = currentLength;
            }
        }

        // The longest valid subarray has length bestLength.
        // Since we keep that subarray and remove everything else from the ends,
        // the minimum removals is total length minus kept length.
        return n - bestLength;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1:
// weights = [8, 2, 4, 7], limit = 4
// Longest valid subarray is [2, 4] with length 2.
// Minimum removals = 4 - 2 = 2.
int[] weights1 = { 8, 2, 4, 7 };
int limit1 = 4;
int result1 = solution.MinimumRemovals(weights1, limit1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 2

// Example 2:
// weights = [10, 1, 2, 4, 7, 2], limit = 5
// Longest valid subarray is [2, 4, 7, 2] with length 4.
// Minimum removals = 6 - 4 = 2.
int[] weights2 = { 10, 1, 2, 4, 7, 2 };
int limit2 = 5;
int result2 = solution.MinimumRemovals(weights2, limit2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 2

// Additional quick sanity checks
int[] weights3 = { 5 };
int limit3 = 0;
int result3 = solution.MinimumRemovals(weights3, limit3);
Console.WriteLine($"Single Element Result: {result3}"); // Expected: 0

int[] weights4 = { 1, 1, 1, 1 };
int limit4 = 0;
int result4 = solution.MinimumRemovals(weights4, limit4);
Console.WriteLine($"All Equal Result: {result4}"); // Expected: 0

int[] weights5 = { 1, 10, 20 };
int limit5 = 0;
int result5 = solution.MinimumRemovals(weights5, limit5);
Console.WriteLine($"Strict Limit Result: {result5}"); // Expected: 2