/*
Title: Maximum Quiet Days in a Temperature Band

Problem Description:
A city operations team tracks the noise level for each day of a month using an integer array `noise`,
where `noise[i]` is the measured noise level on day `i`.

The team wants to identify the longest consecutive period that was considered "quiet" under a flexible rule:
during the chosen period, the difference between the highest and lowest noise levels must be at most `limit`.

Your task is to return the length of the longest contiguous subarray of `noise` such that:

    max(noise[l..r]) - min(noise[l..r]) <= limit

This models a realistic monitoring system where small variation is acceptable, but large spikes or drops
break the quiet period. The subarray must be contiguous, because the team only cares about uninterrupted
stretches of days.

Constraints:
- 1 <= noise.length <= 100000
- 0 <= noise[i] <= 1000000000
- 0 <= limit <= 1000000000

Important note about the examples:
Some of the narrative text in the prompt is inconsistent with the stated outputs.
For example:
- In Example 1, [4, 7, 5, 6, 8] has max-min = 8-4 = 4, so it is invalid for limit = 3.
  The correct longest valid length is 4, for example [4, 7, 5, 6] or [7, 5, 6, 8].
- In Example 2, the full array [10, 10, 11, 12, 9, 10] has max-min = 12-9 = 3, so it is invalid for limit = 2.
  The correct longest valid length is 4, for example [10, 10, 11, 12].

This solution follows the formal problem statement exactly and therefore returns the correct answers.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(n)
    Each element is added to and removed from each deque at most once.

    Space Complexity:
    O(n)
    In the worst case, the deques can together store up to n indices.

    Beginner-friendly idea:
    We use a sliding window [left..right].
    As we expand the window to the right, we need to know the current maximum and minimum values quickly.
    To do that efficiently, we maintain:
    - a decreasing deque for maximum candidates
    - an increasing deque for minimum candidates

    Why deques?
    - The front of the decreasing deque always holds the index of the maximum value in the current window.
    - The front of the increasing deque always holds the index of the minimum value in the current window.
    - This lets us check max - min in O(1) time for each window.
    */
    public int LongestSubarray(int[] noise, int limit)
    {
        // This deque will store indices of elements in decreasing order of their values.
        // That means:
        // - The largest value's index in the current window is always at the front.
        // - If a new value is larger than values at the back, those smaller values can never
        //   become the maximum while the new value remains in the window, so we remove them.
        LinkedList<int> maxDeque = new LinkedList<int>();

        // This deque will store indices of elements in increasing order of their values.
        // That means:
        // - The smallest value's index in the current window is always at the front.
        // - If a new value is smaller than values at the back, those larger values can never
        //   become the minimum while the new value remains in the window, so we remove them.
        LinkedList<int> minDeque = new LinkedList<int>();

        // left is the start of our current sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // We expand the window one element at a time by moving right from 0 to noise.Length - 1.
        for (int right = 0; right < noise.Length; right++)
        {
            // ------------------------------------------------------------
            // STEP 1: Insert noise[right] into the max deque.
            // ------------------------------------------------------------
            // We want maxDeque to remain decreasing by value.
            // So while the last element in the deque has a value smaller than the new value,
            // we remove it from the back.
            //
            // Why is this safe?
            // Because if noise[right] is larger, then any smaller value behind it can never be
            // the maximum for any future window that includes noise[right].
            while (maxDeque.Count > 0 && noise[maxDeque.Last!.Value] < noise[right])
            {
                maxDeque.RemoveLast();
            }

            // Add the current index to the back after removing weaker candidates.
            maxDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert noise[right] into the min deque.
            // ------------------------------------------------------------
            // We want minDeque to remain increasing by value.
            // So while the last element in the deque has a value larger than the new value,
            // we remove it from the back.
            //
            // Why is this safe?
            // Because if noise[right] is smaller, then any larger value behind it can never be
            // the minimum for any future window that includes noise[right].
            while (minDeque.Count > 0 && noise[minDeque.Last!.Value] > noise[right])
            {
                minDeque.RemoveLast();
            }

            // Add the current index to the back after removing weaker candidates.
            minDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid.
            // ------------------------------------------------------------
            // The current maximum is at maxDeque.First.
            // The current minimum is at minDeque.First.
            //
            // If max - min > limit, then the current window [left..right] is not allowed.
            // We must move left forward until the window becomes valid again.
            while (noise[maxDeque.First!.Value] - noise[minDeque.First!.Value] > limit)
            {
                // If the element leaving the window is exactly the current maximum,
                // then its index will be at the front of maxDeque, so we remove it.
                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // If the element leaving the window is exactly the current minimum,
                // then its index will be at the front of minDeque, so we remove it.
                if (minDeque.First!.Value == left)
                {
                    minDeque.RemoveFirst();
                }

                // Move the left boundary rightward to shrink the window.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: Update the best answer.
            // ------------------------------------------------------------
            // At this point, the window [left..right] is guaranteed to be valid.
            // So its length is a candidate answer.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        // After processing all positions, best is the length of the longest valid subarray.
        return best;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1 from the prompt.
// Correct evaluation:
// noise = [4, 7, 5, 6, 8, 3, 4], limit = 3
// Longest valid length is 4.
// Valid examples: [4, 7, 5, 6] and [7, 5, 6, 8]
int[] noise1 = { 4, 7, 5, 6, 8, 3, 4 };
int limit1 = 3;
int result1 = solution.LongestSubarray(noise1, limit1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2 from the prompt.
// Correct evaluation:
// noise = [10, 10, 11, 12, 9, 10], limit = 2
// Longest valid length is 4.
// Valid example: [10, 10, 11, 12]
int[] noise2 = { 10, 10, 11, 12, 9, 10 };
int limit2 = 2;
int result2 = solution.LongestSubarray(noise2, limit2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional edge case: single element array.
// Any single element window is always valid, so answer is 1.
int[] noise3 = { 42 };
int limit3 = 0;
int result3 = solution.LongestSubarray(noise3, limit3);
Console.WriteLine($"Single Element Result: {result3}");

// Additional edge case: all equal values.
// Entire array is valid because max - min = 0.
int[] noise4 = { 5, 5, 5, 5, 5 };
int limit4 = 0;
int result4 = solution.LongestSubarray(noise4, limit4);
Console.WriteLine($"All Equal Result: {result4}");

// Additional edge case: very large limit.
// Entire array should be valid.
int[] noise5 = { 1, 100, 50, 75, 25 };
int limit5 = 1_000_000_000;
int result5 = solution.LongestSubarray(noise5, limit5);
Console.WriteLine($"Large Limit Result: {result5}");