/*
Title: Maximum Prefix Score After One Endpoint Transfer

Problem Description:
You are given an integer array nums of length n. Define the prefix score of an array as the number of indices i (0 <= i < n) such that the sum of the first i + 1 elements is strictly positive.

Formally:
prefixSum[i] = nums[0] + nums[1] + ... + nums[i]
Index i contributes to the score if prefixSum[i] > 0.

You may perform at most one operation:
- Move nums[0] to the end, or
- Move nums[n - 1] to the beginning, or
- Do nothing

Return the maximum possible prefix score after applying at most one such operation.

Constraints:
- 1 <= n <= 200000
- -10^9 <= nums[i] <= 10^9

Key idea:
A single endpoint transfer changes many prefix sums at once, so we must reason about all affected prefixes efficiently.
We want an O(n) or O(n log n) solution.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Explanation of the strategy:

    Let original prefix sums be:
    pref[i] = nums[0] + nums[1] + ... + nums[i]

    1) Do nothing:
       Score = count of i such that pref[i] > 0

    2) Move first element x = nums[0] to the end:
       New array = [nums[1], nums[2], ..., nums[n-1], x]

       New prefix sums:
       - For positions 0..n-2:
         newPref[i] = pref[i+1] - x
         because we removed the first element from those prefixes.
       - For position n-1:
         newPref[n-1] = total sum = pref[n-1]

       So score becomes:
       count of i in [1..n-1] with pref[i] - x > 0
       plus 1 if total sum > 0

    3) Move last element y = nums[n-1] to the front:
       New array = [y, nums[0], nums[1], ..., nums[n-2]]

       New prefix sums:
       - At position 0:
         newPref[0] = y
       - For positions 1..n-1:
         newPref[i] = y + pref[i-1]

       So score becomes:
       1 if y > 0
       plus count of j in [0..n-2] with pref[j] + y > 0

    We can compute all three scores in linear time.
    */
    public int MaxPrefixScoreAfterOneEndpointTransfer(int[] nums)
    {
        int n = nums.Length;

        // We store prefix sums in long because:
        // - nums[i] can be as large as 1e9 in magnitude
        // - n can be as large as 2e5
        // - cumulative sums can exceed the range of int
        long[] pref = new long[n];

        // Build prefix sums step by step.
        // pref[i] = sum of nums[0..i]
        long running = 0;
        for (int i = 0; i < n; i++)
        {
            running += nums[i];
            pref[i] = running;
        }

        // ------------------------------------------------------------
        // Case 1: Do nothing
        // ------------------------------------------------------------
        // We simply count how many original prefix sums are strictly positive.
        int scoreDoNothing = 0;
        for (int i = 0; i < n; i++)
        {
            if (pref[i] > 0)
            {
                scoreDoNothing++;
            }
        }

        // ------------------------------------------------------------
        // Case 2: Move the first element to the end
        // ------------------------------------------------------------
        // Let x = nums[0].
        // For every new prefix except the full array:
        // newPref[i] = pref[i+1] - x
        //
        // Why?
        // Original pref[i+1] includes nums[0] + nums[1] + ... + nums[i+1]
        // After moving nums[0] away from the front, the corresponding prefix
        // becomes nums[1] + nums[2] + ... + nums[i+1]
        // which is exactly pref[i+1] - nums[0].
        //
        // The final prefix (whole array) is still the total sum, unchanged.
        int scoreMoveFirstToEnd = 0;
        long first = nums[0];

        // Count positivity of prefixes 0..n-2 in the transformed array.
        // These correspond to original indices 1..n-1.
        for (int i = 1; i < n; i++)
        {
            long transformedPrefix = pref[i] - first;
            if (transformedPrefix > 0)
            {
                scoreMoveFirstToEnd++;
            }
        }

        // The last prefix is the total sum of the whole array.
        if (pref[n - 1] > 0)
        {
            scoreMoveFirstToEnd++;
        }

        // ------------------------------------------------------------
        // Case 3: Move the last element to the front
        // ------------------------------------------------------------
        // Let y = nums[n-1].
        //
        // New array starts with y, so:
        // newPref[0] = y
        //
        // For later positions:
        // newPref[i] = y + pref[i-1]
        //
        // Why?
        // The first i+1 elements of the new array are:
        // [y, nums[0], nums[1], ..., nums[i-1]]
        // Their sum is y + (nums[0] + ... + nums[i-1]) = y + pref[i-1]
        int scoreMoveLastToFront = 0;
        long last = nums[n - 1];

        // First prefix in the transformed array contains only the moved last element.
        if (last > 0)
        {
            scoreMoveLastToFront++;
        }

        // Remaining prefixes correspond to original prefix sums shifted by +last.
        for (int i = 0; i <= n - 2; i++)
        {
            long transformedPrefix = pref[i] + last;
            if (transformedPrefix > 0)
            {
                scoreMoveLastToFront++;
            }
        }

        // The answer is the best among the three possibilities.
        return Math.Max(scoreDoNothing, Math.Max(scoreMoveFirstToEnd, scoreMoveLastToFront));
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
int[] nums1 = { 4, -10, 3, 2 };
int result1 = solution.MaxPrefixScoreAfterOneEndpointTransfer(nums1);
Console.WriteLine(result1); // Expected: 2

// Example 2
int[] nums2 = { -5, 7, 1, -2, 3 };
int result2 = solution.MaxPrefixScoreAfterOneEndpointTransfer(nums2);
Console.WriteLine(result2); // Expected: 5

// Additional quick checks
int[] nums3 = { 1 };
Console.WriteLine(solution.MaxPrefixScoreAfterOneEndpointTransfer(nums3)); // Expected: 1

int[] nums4 = { -1 };
Console.WriteLine(solution.MaxPrefixScoreAfterOneEndpointTransfer(nums4)); // Expected: 0

int[] nums5 = { 0, 0, 0 };
Console.WriteLine(solution.MaxPrefixScoreAfterOneEndpointTransfer(nums5)); // Expected: 0