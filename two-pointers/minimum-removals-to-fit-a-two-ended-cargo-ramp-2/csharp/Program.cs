/*
Title: Minimum Removals to Fit a Two-Ended Cargo Ramp

Problem Description:
A loading team needs to place a contiguous block of cargo containers onto a special ramp.
The ramp can be adjusted only at its two ends: one support sets the minimum allowed
container height and the other sets the maximum allowed container height. For safety,
the tallest and shortest containers in the chosen block must differ by at most limit.

You are given an integer array heights, where heights[i] is the height of the i-th
container in a fixed loading order. You may remove containers only from the left end
or the right end of the array, one at a time, until the remaining containers form a
contiguous block. Your task is to return the minimum total number of removals needed
so that in the remaining block:

max(remaining) - min(remaining) <= limit

If the original array already satisfies the condition, the answer is 0.
If only one container remains, it is always valid.

This is not the same as choosing any subsequence: the remaining containers must stay
contiguous after trimming from the two ends only. A correct solution is expected to
handle very large inputs efficiently.

Key Observation:
Removing items only from the left and/or right means the final remaining containers
must be one contiguous subarray of the original array.

So instead of directly thinking:
"How many do I remove from both ends?"

we can think:
"What is the longest contiguous subarray whose max - min <= limit?"

If the longest valid contiguous subarray has length L, then:
minimum removals = n - L

This transforms the problem into the classic sliding window problem:
find the longest subarray where max(window) - min(window) <= limit.

To do that efficiently, we maintain:
- a deque of indices whose values are in increasing order -> front gives minimum
- a deque of indices whose values are in decreasing order -> front gives maximum

This allows us to know the current window's min and max in O(1),
while each index is added and removed at most once, giving O(n) total time.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each index is inserted into and removed from each deque at most one time.
    - The sliding window left and right pointers each move only forward.

    Space Complexity: O(n)
    - In the worst case, the deques can together store O(n) indices.
    */
    public int MinimumRemovals(int[] heights, int limit)
    {
        // The array length.
        int n = heights.Length;

        // If there is only one container, it is always valid because
        // max == min, so the difference is 0 <= limit.
        if (n <= 1)
        {
            return 0;
        }

        // We will use the sliding window technique.
        //
        // The current window is [left, right].
        // We want this window to always satisfy:
        // max(heights[left..right]) - min(heights[left..right]) <= limit
        //
        // Among all valid windows, we want the longest one.
        // Then the answer is:
        // total length - longest valid window length

        int left = 0;
        int longestValidLength = 1;

        // minDeque:
        // Stores indices of elements in increasing value order.
        // That means heights[minDeque[0]] is always the minimum value in the current window.
        //
        // Why store indices instead of values?
        // Because when the left side of the window moves forward,
        // we need to know whether the element leaving the window is currently
        // sitting at the front of the deque.
        LinkedList<int> minDeque = new LinkedList<int>();

        // maxDeque:
        // Stores indices of elements in decreasing value order.
        // That means heights[maxDeque[0]] is always the maximum value in the current window.
        LinkedList<int> maxDeque = new LinkedList<int>();

        // Expand the window by moving 'right' from left to right across the array.
        for (int right = 0; right < n; right++)
        {
            // ------------------------------------------------------------
            // STEP 1: Insert heights[right] into minDeque
            // ------------------------------------------------------------
            //
            // We want minDeque to remain increasing by value.
            // So while the last element in the deque has a value greater than
            // the new value heights[right], that last element can never again
            // be the minimum for any future window that includes heights[right].
            //
            // Why?
            // Because heights[right] is smaller and also more recent,
            // so the older larger value is dominated.
            while (minDeque.Count > 0 && heights[minDeque.Last!.Value] > heights[right])
            {
                minDeque.RemoveLast();
            }

            // Now append the current index.
            minDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert heights[right] into maxDeque
            // ------------------------------------------------------------
            //
            // We want maxDeque to remain decreasing by value.
            // So while the last element in the deque has a value smaller than
            // the new value heights[right], that last element can never again
            // be the maximum for any future window that includes heights[right].
            //
            // Why?
            // Because heights[right] is larger and also more recent,
            // so the older smaller value is dominated.
            while (maxDeque.Count > 0 && heights[maxDeque.Last!.Value] < heights[right])
            {
                maxDeque.RemoveLast();
            }

            // Now append the current index.
            maxDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid
            // ------------------------------------------------------------
            //
            // The current minimum is at minDeque.First
            // The current maximum is at maxDeque.First
            //
            // If max - min > limit, the window is invalid and we must move 'left'
            // forward until the window becomes valid again.
            while (heights[maxDeque.First!.Value] - heights[minDeque.First!.Value] > limit)
            {
                // If the element leaving the window is exactly the current minimum,
                // remove it from the front of minDeque.
                if (minDeque.First!.Value == left)
                {
                    minDeque.RemoveFirst();
                }

                // If the element leaving the window is exactly the current maximum,
                // remove it from the front of maxDeque.
                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // Move the left boundary rightward by one position.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: The window [left, right] is now valid
            // ------------------------------------------------------------
            //
            // Compute its length and update the best answer if this is the
            // longest valid window seen so far.
            int currentLength = right - left + 1;
            if (currentLength > longestValidLength)
            {
                longestValidLength = currentLength;
            }
        }

        // The longest valid contiguous block can remain.
        // Everything else must be removed from the left and/or right.
        return n - longestValidLength;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
int[] heights1 = { 8, 1, 4, 7, 6 };
int limit1 = 3;
int result1 = solution.MinimumRemovals(heights1, limit1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 2

// Example 2
int[] heights2 = { 10, 3, 5, 6, 12, 8, 9 };
int limit2 = 4;
int result2 = solution.MinimumRemovals(heights2, limit2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 3

// Additional quick checks

// Already valid entire array
int[] heights3 = { 4, 5, 6, 7 };
int limit3 = 3;
int result3 = solution.MinimumRemovals(heights3, limit3);
Console.WriteLine($"Already Valid Result: {result3}"); // Expected: 0

// Single element
int[] heights4 = { 42 };
int limit4 = 0;
int result4 = solution.MinimumRemovals(heights4, limit4);
Console.WriteLine($"Single Element Result: {result4}"); // Expected: 0

// Need to keep only one element
int[] heights5 = { 1, 100, 200 };
int limit5 = 0;
int result5 = solution.MinimumRemovals(heights5, limit5);
Console.WriteLine($"Keep One Element Result: {result5}"); // Expected: 2