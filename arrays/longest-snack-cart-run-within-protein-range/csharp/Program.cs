/*
Title: Longest Snack Cart Run Within Protein Range
Difficulty: Medium
Topic: Arrays

Problem Description:
A campus cafeteria records the protein grams of each snack placed on a moving cart throughout the day.
You are given an integer array proteins where proteins[i] is the protein content of the i-th snack in order.

The nutrition team wants to analyze the longest contiguous run of snacks such that the difference between
the highest protein value and the lowest protein value in that run is at most limit.

Return the length of the longest contiguous subarray satisfying this rule.

A contiguous run means you must choose snacks that appear next to each other in the original array.
The selected run can contain duplicate values. If the array has only one element, the answer is 1.

Your solution should be efficient enough for large inputs, so approaches that check every possible subarray
will likely be too slow.

Constraints:
- 1 <= proteins.length <= 100000
- 0 <= proteins[i] <= 1000000000
- 0 <= limit <= 1000000000

Example 1:
Input: proteins = [8, 5, 6, 7, 9], limit = 3
Output: 4
Explanation:
The subarray [5, 6, 7, 9] has max = 9 and min = 5, so its range is 4, which is too large.
But [8, 5, 6, 7] has max = 8 and min = 5, range = 3, so it is valid with length 4.
No longer valid subarray exists.

Example 2:
Input: proteins = [4, 4, 4, 10, 6, 7, 8], limit = 2
Output: 3
Explanation:
The subarray [4, 4, 4] is valid with range 0 and length 3.
Later, [6, 7, 8] is also valid with range 2 and length 3.
Any subarray of length 4 includes values whose difference exceeds 2.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(n), where n is the length of the array.
    Each element is added to and removed from each deque at most one time.

    Space Complexity:
    O(n) in the worst case for the two deques.
    */

    public int LongestSubarray(int[] proteins, int limit)
    {
        // We will use the "sliding window" technique.
        //
        // The idea:
        // - We maintain a window [left, right] that represents a contiguous subarray.
        // - We expand the window by moving "right" forward one step at a time.
        // - If the window becomes invalid (max - min > limit), we shrink it from the left.
        //
        // The challenge:
        // - We need to know the current minimum and maximum values inside the window quickly.
        // - Recomputing min and max by scanning the window every time would be too slow.
        //
        // To solve that efficiently, we use two deques:
        // 1. minDeque: stores indices of elements in increasing value order.
        //    The front always points to the smallest value in the current window.
        // 2. maxDeque: stores indices of elements in decreasing value order.
        //    The front always points to the largest value in the current window.
        //
        // Why store indices instead of values?
        // - Because when the left side of the window moves forward, we need to know whether
        //   the element leaving the window is currently at the front of one of the deques.
        // - Indices let us check whether an element is still inside the current window.

        var minDeque = new LinkedList<int>();
        var maxDeque = new LinkedList<int>();

        int left = 0;
        int bestLength = 0;

        // Move the right boundary of the window from left to right across the array.
        for (int right = 0; right < proteins.Length; right++)
        {
            // ------------------------------------------------------------
            // STEP 1: Insert the new element at index "right" into minDeque
            // ------------------------------------------------------------
            //
            // minDeque must remain increasing by value.
            // That means:
            // - If the new value is smaller than values at the back,
            //   those larger values can never become the minimum while the new value
            //   is still in the window, because the new value is both:
            //   1. smaller
            //   2. more recent (farther to the right)
            //
            // So we remove all larger values from the back.
            while (minDeque.Count > 0 && proteins[minDeque.Last!.Value] > proteins[right])
            {
                minDeque.RemoveLast();
            }

            // After removing all larger values, we add the current index.
            minDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert the new element at index "right" into maxDeque
            // ------------------------------------------------------------
            //
            // maxDeque must remain decreasing by value.
            // That means:
            // - If the new value is larger than values at the back,
            //   those smaller values can never become the maximum while the new value
            //   is still in the window.
            //
            // So we remove all smaller values from the back.
            while (maxDeque.Count > 0 && proteins[maxDeque.Last!.Value] < proteins[right])
            {
                maxDeque.RemoveLast();
            }

            // After removing all smaller values, we add the current index.
            maxDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 3: Check whether the current window is valid
            // ------------------------------------------------------------
            //
            // The smallest value in the current window is at minDeque.First.
            // The largest value in the current window is at maxDeque.First.
            //
            // If max - min > limit, the window is invalid and must be shrunk.
            while (proteins[maxDeque.First!.Value] - proteins[minDeque.First!.Value] > limit)
            {
                // We are about to move the left boundary forward by one.
                // Before doing that, we must remove the old left index from the fronts
                // of the deques if it is currently there.
                //
                // Why only the front?
                // Because only the front can represent the current min or max.
                // If the leaving index is deeper inside the deque, it is not currently
                // controlling the min/max, and it will naturally become irrelevant later.
                if (minDeque.First!.Value == left)
                {
                    minDeque.RemoveFirst();
                }

                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // Now actually shrink the window from the left.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: Update the best answer
            // ------------------------------------------------------------
            //
            // At this point, the window [left, right] is guaranteed to be valid.
            // So we compute its length and compare it with the best length found so far.
            int currentLength = right - left + 1;
            if (currentLength > bestLength)
            {
                bestLength = currentLength;
            }
        }

        return bestLength;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
int[] proteins1 = { 8, 5, 6, 7, 9 };
int limit1 = 3;
int result1 = solution.LongestSubarray(proteins1, limit1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 4

// Example 2
int[] proteins2 = { 4, 4, 4, 10, 6, 7, 8 };
int limit2 = 2;
int result2 = solution.LongestSubarray(proteins2, limit2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 3

// Additional small test: single element
int[] proteins3 = { 42 };
int limit3 = 0;
int result3 = solution.LongestSubarray(proteins3, limit3);
Console.WriteLine("Single Element Result: " + result3); // Expected: 1