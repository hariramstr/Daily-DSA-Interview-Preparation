/*
Title: Maximum Score From Choosing a Buffered Quadruple

Problem Description:
You are given an integer array nums of length n. A trading system wants to choose four indices a, b, c, and d such that a < b < c < d, and there is at least one unused element between every consecutive chosen index. In other words, b - a >= 2, c - b >= 2, and d - c >= 2. Such a selection is called a buffered quadruple.

The score of a buffered quadruple is defined as:

nums[a] - nums[b] + nums[c] - nums[d]

Return the maximum possible score among all valid buffered quadruples.

If no buffered quadruple exists, return -1.

This problem is designed for large inputs, so an O(n^4) or O(n^3) solution will not pass. A strong solution usually involves preprocessing the best choices for earlier positions and combining them efficiently while scanning the array.

Constraints:
- 1 <= n <= 200000
- -10^9 <= nums[i] <= 10^9

Examples:
Example 1:
Input: nums = [8, 1, 7, 2, 9, 3, 4]
Output: 11

Example 2:
Input: nums = [5, -2, 4, -1, 6, -3, 2, -5]
Output: 18
*/

using System;

public class Solution
{
    /*
        Time Complexity: O(n)
        Space Complexity: O(n)

        High-level idea:
        We want the maximum value of:

            nums[a] - nums[b] + nums[c] - nums[d]

        with spacing constraints:
            b >= a + 2
            c >= b + 2
            d >= c + 2

        We build the answer in stages, from left to right:

        1) bestA[i]
           = best possible value of nums[a] using indices a in range [0..i]
           This is simply a prefix maximum of nums.

        2) bestAB[i]
           = best possible value of nums[a] - nums[b] where b is exactly i
             and a <= i - 2
           So:
             bestAB[i] = bestA[i - 2] - nums[i]

        3) prefixBestAB[i]
           = best possible value of nums[a] - nums[b] using any valid b in [0..i]
           This is a prefix maximum over bestAB.

        4) bestABC[i]
           = best possible value of nums[a] - nums[b] + nums[c] where c is exactly i
             and b <= i - 2
           So:
             bestABC[i] = prefixBestAB[i - 2] + nums[i]

        5) prefixBestABC[i]
           = best possible value of nums[a] - nums[b] + nums[c] using any valid c in [0..i]

        6) answer for d = i
           = prefixBestABC[i - 2] - nums[i]

        This guarantees every chosen index is separated by at least one unused element.
    */
    public long MaximumScore(int[] nums)
    {
        int n = nums.Length;

        // A buffered quadruple needs at least 4 chosen positions with a gap of at least 1
        // between each consecutive pair:
        //
        // smallest possible indices are:
        // a = 0, b = 2, c = 4, d = 6
        //
        // So the minimum array length is 7.
        if (n < 7)
        {
            return -1;
        }

        // We use long because nums[i] can be as large as 1e9 or as small as -1e9.
        // Combining four such values can exceed int range.
        long[] bestA = new long[n];
        long[] bestABExactB = new long[n];
        long[] prefixBestAB = new long[n];
        long[] bestABCExactC = new long[n];
        long[] prefixBestABC = new long[n];

        // A very small sentinel value used to represent "not possible yet".
        long negInf = long.MinValue / 4;

        // ------------------------------------------------------------
        // Step 1: Build bestA
        // ------------------------------------------------------------
        // bestA[i] = maximum value of nums[a] for any a in [0..i]
        //
        // Why do we need this?
        // When we later choose b, we need the best possible a that is at least
        // 2 positions before b. A prefix maximum lets us answer that instantly.
        bestA[0] = nums[0];
        for (int i = 1; i < n; i++)
        {
            bestA[i] = Math.Max(bestA[i - 1], nums[i]);
        }

        // ------------------------------------------------------------
        // Step 2: Build bestABExactB and prefixBestAB
        // ------------------------------------------------------------
        // bestABExactB[i] means:
        //   the best value of nums[a] - nums[b] when b is exactly i
        //
        // Since b - a >= 2, valid a values are in [0..i-2].
        // The best nums[a] among those is bestA[i - 2].
        //
        // Therefore:
        //   bestABExactB[i] = bestA[i - 2] - nums[i]
        //
        // prefixBestAB[i] means:
        //   the best value of nums[a] - nums[b] using any valid b in [0..i]
        //
        // This prefix maximum is needed so that when we later choose c,
        // we can instantly know the best earlier (a, b) pair with b <= c - 2.
        for (int i = 0; i < n; i++)
        {
            bestABExactB[i] = negInf;
            prefixBestAB[i] = negInf;
        }

        for (int b = 2; b < n; b++)
        {
            bestABExactB[b] = bestA[b - 2] - nums[b];
        }

        prefixBestAB[0] = bestABExactB[0];
        for (int i = 1; i < n; i++)
        {
            prefixBestAB[i] = Math.Max(prefixBestAB[i - 1], bestABExactB[i]);
        }

        // ------------------------------------------------------------
        // Step 3: Build bestABCExactC and prefixBestABC
        // ------------------------------------------------------------
        // bestABCExactC[i] means:
        //   the best value of nums[a] - nums[b] + nums[c] when c is exactly i
        //
        // Because c - b >= 2, valid b values must satisfy b <= i - 2.
        // The best possible nums[a] - nums[b] among those is prefixBestAB[i - 2].
        //
        // Therefore:
        //   bestABCExactC[i] = prefixBestAB[i - 2] + nums[i]
        //
        // prefixBestABC[i] means:
        //   the best value of nums[a] - nums[b] + nums[c] using any valid c in [0..i]
        //
        // This will let us instantly evaluate each possible d later.
        for (int i = 0; i < n; i++)
        {
            bestABCExactC[i] = negInf;
            prefixBestABC[i] = negInf;
        }

        for (int c = 4; c < n; c++)
        {
            bestABCExactC[c] = prefixBestAB[c - 2] + nums[c];
        }

        prefixBestABC[0] = bestABCExactC[0];
        for (int i = 1; i < n; i++)
        {
            prefixBestABC[i] = Math.Max(prefixBestABC[i - 1], bestABCExactC[i]);
        }

        // ------------------------------------------------------------
        // Step 4: Try every possible d and compute the final answer
        // ------------------------------------------------------------
        // For a fixed d, we want:
        //
        //   nums[a] - nums[b] + nums[c] - nums[d]
        //
        // with d - c >= 2, so valid c values satisfy c <= d - 2.
        // The best earlier triple value is prefixBestABC[d - 2].
        //
        // Therefore:
        //   candidate = prefixBestABC[d - 2] - nums[d]
        //
        // We take the maximum over all valid d.
        long answer = negInf;

        for (int d = 6; d < n; d++)
        {
            long candidate = prefixBestABC[d - 2] - nums[d];
            answer = Math.Max(answer, candidate);
        }

        // If answer was never updated, no valid quadruple existed.
        // For n >= 7 this should not happen, but keeping the check makes the method robust.
        return answer == negInf ? -1 : answer;
    }
}

// Demo code
var solution = new Solution();

int[] nums1 = { 8, 1, 7, 2, 9, 3, 4 };
long result1 = solution.MaximumScore(nums1);
Console.WriteLine(result1);

int[] nums2 = { 5, -2, 4, -1, 6, -3, 2, -5 };
long result2 = solution.MaximumScore(nums2);
Console.WriteLine(result2);

int[] nums3 = { 1, 2, 3, 4, 5, 6 };
long result3 = solution.MaximumScore(nums3);
Console.WriteLine(result3);