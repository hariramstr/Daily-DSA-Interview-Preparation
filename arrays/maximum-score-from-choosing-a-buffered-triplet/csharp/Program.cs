/*
Title: Maximum Score from Choosing a Buffered Triplet

Problem Description:
You are given an integer array nums representing quality scores of checkpoints along a route.
Your task is to choose three indices i, j, and k such that:

    i < j < k
    j - i >= 2
    k - j >= 2

This means there must be at least one unused checkpoint between every pair of chosen indices.

The score of a valid triplet is:

    nums[i] + nums[j] + nums[k]

Return the maximum possible score among all valid triplets.
If no valid triplet exists, return -1.

Key idea:
A valid middle index j can only pair with:
- some left index i where i <= j - 2
- some right index k where k >= j + 2

So for every possible middle position j, we want:
- the best value available on the left with enough gap
- the best value available on the right with enough gap

Then we combine them:
    bestLeftBeforeBufferedGap + nums[j] + bestRightAfterBufferedGap

If no such triplet exists, return -1.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Explanation:
    - We build a prefix maximum array in O(n), where prefixMax[x] stores the maximum
      value from nums[0] through nums[x].
    - We build a suffix maximum array in O(n), where suffixMax[x] stores the maximum
      value from nums[x] through nums[n - 1].
    - Then we scan each possible middle index j once in O(n) and compute the best
      valid triplet using:
          prefixMax[j - 2] + nums[j] + suffixMax[j + 2]
    - Total work is linear.
    */
    public long MaximumBufferedTripletScore(int[] nums)
    {
        // Step 1:
        // Read the array length once so we do not repeatedly access nums.Length.
        // This is a tiny optimization and also makes the code easier to read.
        int n = nums.Length;

        // Step 2:
        // We need at least 5 elements to pick indices like:
        // i, _, j, _, k
        // That is the smallest possible valid layout because there must be one unused
        // element between i and j, and one unused element between j and k.
        //
        // Example of minimum valid positions:
        // 0, 1, 2, 3, 4
        // choose i = 0, j = 2, k = 4
        //
        // If n < 5, it is impossible to form any valid triplet.
        if (n < 5)
        {
            return -1;
        }

        // Step 3:
        // Build prefixMax.
        //
        // prefixMax[x] will store the maximum value among nums[0..x].
        //
        // Why do we need this?
        // For a chosen middle index j, the left index i must satisfy i <= j - 2.
        // Among all such valid left positions, we want the largest nums[i].
        // That value is exactly prefixMax[j - 2].
        //
        // This lets us answer "what is the best left value for this middle j?"
        // in O(1) time after preprocessing.
        long[] prefixMax = new long[n];
        prefixMax[0] = nums[0];

        for (int i = 1; i < n; i++)
        {
            // At each position i, the best value seen so far is either:
            // - the previous best prefix maximum, or
            // - the current element nums[i]
            prefixMax[i] = Math.Max(prefixMax[i - 1], nums[i]);
        }

        // Step 4:
        // Build suffixMax.
        //
        // suffixMax[x] will store the maximum value among nums[x..n-1].
        //
        // Why do we need this?
        // For a chosen middle index j, the right index k must satisfy k >= j + 2.
        // Among all such valid right positions, we want the largest nums[k].
        // That value is exactly suffixMax[j + 2].
        //
        // This lets us answer "what is the best right value for this middle j?"
        // in O(1) time after preprocessing.
        long[] suffixMax = new long[n];
        suffixMax[n - 1] = nums[n - 1];

        for (int i = n - 2; i >= 0; i--)
        {
            // At each position i, the best value from i to the end is either:
            // - the current element nums[i], or
            // - the best suffix maximum starting at i + 1
            suffixMax[i] = Math.Max(nums[i], suffixMax[i + 1]);
        }

        // Step 5:
        // Now evaluate every possible middle index j.
        //
        // Because j needs room for:
        // - a left index at most j - 2
        // - a right index at least j + 2
        //
        // the valid range for j is:
        // 2 through n - 3 inclusive
        //
        // For each such j:
        // - best left contribution = prefixMax[j - 2]
        // - middle contribution    = nums[j]
        // - best right contribution= suffixMax[j + 2]
        //
        // Their sum is the best triplet score using j as the middle index.
        long bestAnswer = long.MinValue;

        for (int j = 2; j <= n - 3; j++)
        {
            // Best possible left value that still respects the required gap.
            long bestLeft = prefixMax[j - 2];

            // Best possible right value that still respects the required gap.
            long bestRight = suffixMax[j + 2];

            // Compute the best score with j fixed as the middle checkpoint.
            long currentScore = bestLeft + nums[j] + bestRight;

            // Keep the global maximum over all valid middle positions.
            if (currentScore > bestAnswer)
            {
                bestAnswer = currentScore;
            }
        }

        // Step 6:
        // Since n >= 5, there is always at least one valid middle index and therefore
        // at least one valid triplet. So bestAnswer has been updated.
        //
        // We return the maximum score found.
        return bestAnswer;
    }
}

// Demo code:
// Creates sample inputs, calls the solution, and prints the results.

var solution = new Solution();

// Example 1
// nums = [5, 1, 9, 2, 7, 3, 8]
//
// Valid best choice is indices (2, 4, 6):
// 9 + 7 + 8 = 24
int[] nums1 = { 5, 1, 9, 2, 7, 3, 8 };
Console.WriteLine(solution.MaximumBufferedTripletScore(nums1)); // Expected: 24

// Example 2
// nums = [4, 10, 6, 1]
//
// Array length is 4, which is too short to fit i, _, j, _, k.
// So the answer is -1.
int[] nums2 = { 4, 10, 6, 1 };
Console.WriteLine(solution.MaximumBufferedTripletScore(nums2)); // Expected: -1

// Additional demo 1
// Minimum length valid case: choose indices (0, 2, 4)
int[] nums3 = { 1, 100, 2, 100, 3 };
Console.WriteLine(solution.MaximumBufferedTripletScore(nums3)); // Expected: 6

// Additional demo 2
// Works correctly even with negative values.
int[] nums4 = { -5, -1, -3, -2, -4, -6, -7 };
Console.WriteLine(solution.MaximumBufferedTripletScore(nums4)); // Expected: -12

// Additional demo 3
// A case where the best values are not simply the three largest adjacent candidates;
// positions and gaps matter.
int[] nums5 = { 10, 1, 8, 1, 9, 1, 7 };
Console.WriteLine(solution.MaximumBufferedTripletScore(nums5)); // Expected: 27