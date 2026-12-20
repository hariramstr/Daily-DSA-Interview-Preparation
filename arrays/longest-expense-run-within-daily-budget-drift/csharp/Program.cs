/*
Title: Longest Expense Run Within Daily Budget Drift

Problem Description:
A finance team tracks daily operating expenses in an integer array expenses, where expenses[i] is the cost recorded on day i.
The team wants to identify the longest contiguous run of days that looks financially stable.
A run is considered stable if the difference between the highest expense and the lowest expense inside that run is at most limit.

Your task is to return the length of the longest contiguous subarray of expenses such that:
max(expenses[l..r]) - min(expenses[l..r]) <= limit

This models a realistic monitoring rule: even if expenses fluctuate, the entire window is acceptable
as long as the spread between the largest and smallest values stays within the allowed budget drift.

Constraints:
- 1 <= expenses.length <= 200000
- 0 <= expenses[i] <= 1000000000
- 0 <= limit <= 1000000000

Examples:
1) expenses = [18, 21, 20, 19, 24, 22], limit = 3
   Output: 4
   Explanation:
   The longest valid run is [18, 21, 20, 19].
   max = 21, min = 18, difference = 3.

2) expenses = [7, 7, 7, 10, 8, 9, 6], limit = 2
   Output: 4
   Explanation:
   A valid longest run is [7, 7, 7, 8], where max = 8 and min = 7, difference = 1.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Why O(n)?
    - Each array element is added to each deque at most once.
    - Each array element is removed from each deque at most once.
    - The left and right pointers each move only forward.
    - Therefore, the total work across the whole algorithm is linear.

    Why O(n) space?
    - In the worst case, the deques can together store up to O(n) indices.
    */
    public int LongestSubarray(int[] expenses, int limit)
    {
        // We will use the "sliding window" technique.
        //
        // The idea:
        // - We maintain a window [left..right].
        // - We try to expand the window by moving "right" one step at a time.
        // - If the window becomes invalid (max - min > limit), we shrink it from the left.
        // - At every step, we record the largest valid window length.
        //
        // The challenge:
        // - For every window, we need to know its current maximum and minimum quickly.
        // - If we recompute max/min by scanning the window every time, that would be too slow.
        //
        // Efficient solution:
        // - Use two deques (double-ended queues) storing indices:
        //   1) maxDeque: indices of elements in decreasing value order
        //      -> front always points to the maximum value in the current window
        //   2) minDeque: indices of elements in increasing value order
        //      -> front always points to the minimum value in the current window
        //
        // We store indices instead of values because:
        // - We need to know when an element leaves the window.
        // - If an index is smaller than "left", it is no longer inside the current window.

        int n = expenses.Length;

        // Deque for tracking maximum values in the current window.
        // Values at these indices are kept in decreasing order.
        LinkedList<int> maxDeque = new LinkedList<int>();

        // Deque for tracking minimum values in the current window.
        // Values at these indices are kept in increasing order.
        LinkedList<int> minDeque = new LinkedList<int>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int best = 0;

        // Move the right boundary from left to right across the array.
        for (int right = 0; right < n; right++)
        {
            // ------------------------------------------------------------
            // STEP 1: Insert expenses[right] into the maxDeque
            // ------------------------------------------------------------
            //
            // maxDeque must remain in decreasing order of values.
            // That means:
            // - While the new value is greater than the values at the back,
            //   those smaller values can never become the maximum for any future
            //   window that includes the new value.
            //
            // Example:
            // If the deque back has value 19 and new value is 24,
            // then 19 is useless behind 24 because:
            // - 24 is newer (stays in the window longer)
            // - 24 is larger (better candidate for maximum)
            //
            // So we remove smaller values from the back.
            while (maxDeque.Count > 0 && expenses[maxDeque.Last!.Value] < expenses[right])
            {
                maxDeque.RemoveLast();
            }

            // Add the current index to the back.
            maxDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert expenses[right] into the minDeque
            // ------------------------------------------------------------
            //
            // minDeque must remain in increasing order of values.
            // That means:
            // - While the new value is smaller than the values at the back,
            //   those larger values can never become the minimum for any future
            //   window that includes the new value.
            //
            // Example:
            // If the deque back has value 10 and new value is 8,
            // then 10 is useless behind 8 because:
            // - 8 is newer (stays in the window longer)
            // - 8 is smaller (better candidate for minimum)
            //
            // So we remove larger values from the back.
            while (minDeque.Count > 0 && expenses[minDeque.Last!.Value] > expenses[right])
            {
                minDeque.RemoveLast();
            }

            // Add the current index to the back.
            minDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 3: Check whether the current window is valid
            // ------------------------------------------------------------
            //
            // The current maximum is at the front of maxDeque.
            // The current minimum is at the front of minDeque.
            //
            // If max - min > limit, the window is invalid and must be shrunk.
            //
            // We use a while loop, not an if statement, because shrinking once
            // may still leave the window invalid. We keep shrinking until valid.
            while (expenses[maxDeque.First!.Value] - expenses[minDeque.First!.Value] > limit)
            {
                // --------------------------------------------------------
                // STEP 3a: If the leftmost element is exactly the one stored
                // at the front of maxDeque, it is leaving the window.
                // Therefore, remove it from maxDeque.
                // --------------------------------------------------------
                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // --------------------------------------------------------
                // STEP 3b: If the leftmost element is exactly the one stored
                // at the front of minDeque, it is leaving the window.
                // Therefore, remove it from minDeque.
                // --------------------------------------------------------
                if (minDeque.First!.Value == left)
                {
                    minDeque.RemoveFirst();
                }

                // --------------------------------------------------------
                // STEP 3c: Move the left boundary rightward by one.
                // This shrinks the window.
                // --------------------------------------------------------
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: The window [left..right] is now valid.
            // Update the best answer.
            // ------------------------------------------------------------
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        // After processing all right positions, "best" holds the maximum length
        // of any valid contiguous subarray.
        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] expenses1 = { 18, 21, 20, 19, 24, 22 };
int limit1 = 3;
int result1 = solution.LongestSubarray(expenses1, limit1);
Console.WriteLine(result1); // Expected: 4

// Example 2
int[] expenses2 = { 7, 7, 7, 10, 8, 9, 6 };
int limit2 = 2;
int result2 = solution.LongestSubarray(expenses2, limit2);
Console.WriteLine(result2); // Expected: 4

// Additional quick checks
int[] expenses3 = { 5 };
int limit3 = 0;
Console.WriteLine(solution.LongestSubarray(expenses3, limit3)); // Expected: 1

int[] expenses4 = { 1, 5, 6, 7, 8, 10, 6, 5, 6 };
int limit4 = 4;
Console.WriteLine(solution.LongestSubarray(expenses4, limit4)); // Expected: 5