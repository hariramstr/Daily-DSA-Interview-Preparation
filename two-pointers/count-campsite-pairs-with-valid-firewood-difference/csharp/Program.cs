/*
Title: Count Campsite Pairs With Valid Firewood Difference

Problem Description:
You are given an integer array firewood where firewood[i] represents the number of firewood bundles
stored at the i-th campsite. You are also given two integers lowDiff and highDiff.

A pair of campsites (i, j) is considered valid if:
- i < j
- the absolute difference between their firewood counts is between lowDiff and highDiff, inclusive

Return the total number of valid pairs.

Important notes:
- The input array is not guaranteed to be sorted.
- Campsites with the same firewood count can form valid pairs if 0 is within the allowed range.
- The answer may be larger than a 32-bit integer, so 64-bit arithmetic is required.

Key idea:
Because absolute difference on a sorted array becomes:
    |a[j] - a[i]| = a[j] - a[i]   for i < j
we can sort the array and count:
    pairs with difference <= highDiff
minus
    pairs with difference <= lowDiff - 1

That transforms the original "difference in [lowDiff, highDiff]" problem into two easier
"count pairs with difference <= limit" problems.

This is a classic two-pointers counting pattern.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting the array takes O(n log n)
    - Each two-pointer counting pass takes O(n)
    - We perform two counting passes
    - Total: O(n log n)

    Space Complexity:
    - If we sort the input array in place, the extra algorithmic space is O(1)
      (ignoring the internal stack/implementation details of the sorting routine)

    Beginner-friendly summary:
    1. Sort the values.
    2. Count how many pairs have difference <= highDiff.
    3. Count how many pairs have difference <= lowDiff - 1.
    4. Subtract the second count from the first.
    */
    public long CountValidPairs(int[] firewood, int lowDiff, int highDiff)
    {
        // Sorting is the foundation of the two-pointer strategy.
        // Why?
        // Because once the array is sorted, for any i < j:
        //     firewood[j] - firewood[i] >= 0
        // So the absolute difference becomes just a normal subtraction.
        //
        // This makes it possible to move pointers in one direction only,
        // which gives us an O(n) counting pass after sorting.
        Array.Sort(firewood);

        // Count all pairs whose difference is at most highDiff.
        long atMostHigh = CountPairsWithDifferenceAtMost(firewood, highDiff);

        // To count pairs whose difference is in [lowDiff, highDiff],
        // we subtract all pairs whose difference is <= lowDiff - 1.
        //
        // Example:
        // If we want differences in [2, 5], then:
        //   count(diff <= 5) - count(diff <= 1)
        // leaves exactly those with diff 2, 3, 4, 5.
        //
        // Special case:
        // If lowDiff is 0, then lowDiff - 1 = -1.
        // No pair can have difference <= -1, so that count should be 0.
        long belowLow = CountPairsWithDifferenceAtMost(firewood, (long)lowDiff - 1);

        // The final answer is the number of pairs in the desired inclusive range.
        return atMostHigh - belowLow;
    }

    private long CountPairsWithDifferenceAtMost(int[] sorted, long limit)
    {
        // If the limit is negative, no non-negative difference can satisfy it.
        // Since sorted[j] - sorted[i] is always >= 0 for j > i,
        // the answer is immediately 0.
        if (limit < 0)
        {
            return 0;
        }

        long count = 0;

        // We use a sliding window / two-pointer approach.
        //
        // left  = start of the current valid window
        // right = end of the current valid window
        //
        // For each right, we want the smallest left such that:
        //     sorted[right] - sorted[left] <= limit
        //
        // Then every index from left to right - 1 forms a valid pair with right.
        int left = 0;

        // Move right from left to right across the array exactly once.
        for (int right = 0; right < sorted.Length; right++)
        {
            // While the current pair difference is too large,
            // move left forward to shrink the window.
            //
            // Why is this correct?
            // Because the array is sorted.
            // If sorted[right] - sorted[left] > limit,
            // then this left is too far away in value from right.
            // Increasing left can only reduce the difference.
            while (left < right && (long)sorted[right] - sorted[left] > limit)
            {
                left++;
            }

            // At this point, the window [left, right] is the largest valid window ending at right
            // such that every index k in [left, right - 1] satisfies:
            //     sorted[right] - sorted[k] <= limit
            //
            // Number of valid pairs ending at 'right' is:
            //     right - left
            //
            // Why?
            // Because the valid previous indices are:
            //     left, left + 1, ..., right - 1
            // which is exactly (right - left) indices.
            count += right - left;
        }

        return count;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
int[] firewood1 = [4, 1, 7, 3, 9];
int lowDiff1 = 2;
int highDiff1 = 5;
long result1 = solution.CountValidPairs(firewood1, lowDiff1, highDiff1);
Console.WriteLine(result1); // Expected: 7

// Example 2
int[] firewood2 = [5, 5, 5, 8];
int lowDiff2 = 0;
int highDiff2 = 3;
long result2 = solution.CountValidPairs(firewood2, lowDiff2, highDiff2);
Console.WriteLine(result2); // Expected: 6

// Additional quick sanity check
int[] firewood3 = [1, 10, 20];
int lowDiff3 = 5;
int highDiff3 = 9;
long result3 = solution.CountValidPairs(firewood3, lowDiff3, highDiff3);
Console.WriteLine(result3); // Expected: 0