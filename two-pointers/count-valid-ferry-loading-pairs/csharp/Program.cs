/*
Title: Count Valid Ferry Loading Pairs
Difficulty: Medium
Topic: Two Pointers

Problem Description:
A ferry company has a line of vehicles waiting to board. Each vehicle has a length given in meters.
For safety reasons, the company wants to count how many pairs of vehicles can be loaded together
in the same lane, where the combined length of the two vehicles is within a permitted inclusive
range [minLength, maxLength].

You are given an integer array lengths where lengths[i] is the length of the i-th vehicle.
Count the number of index pairs (i, j) such that i < j and:

    minLength <= lengths[i] + lengths[j] <= maxLength

The array is not guaranteed to be sorted. A correct and efficient solution is expected for large
inputs, so a brute-force O(n^2) approach will not pass all test cases. Think carefully about how
sorting and a two-pointer counting strategy can help count valid pairs in bulk.

Return the total number of valid pairs.

Constraints:
- 2 <= lengths.length <= 200000
- 1 <= lengths[i] <= 1000000000
- 1 <= minLength <= maxLength <= 2000000000
- The answer may not fit in a 32-bit integer, so use 64-bit arithmetic where needed.

Example 1:
Input: lengths = [4, 7, 2, 9, 5], minLength = 10, maxLength = 12
Output: 3

Explanation:
The valid index pairs are:
- (0,1) => 4 + 7 = 11
- (1,4) => 7 + 5 = 12
- (2,3) => 2 + 9 = 11

So the correct answer is 3.

Example 2:
Input: lengths = [1, 3, 3, 6, 8], minLength = 6, maxLength = 9
Output: 5

Explanation:
The valid index pairs are:
- (0,3) => 1 + 6 = 7
- (0,4) => 1 + 8 = 9
- (1,2) => 3 + 3 = 6
- (1,3) => 3 + 6 = 9
- (2,3) => 3 + 6 = 9

So the correct answer is 5.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting the array takes O(n log n)
    - Counting pairs with the two-pointer helper runs in O(n)
    - We call the helper twice, so total remains O(n log n)

    Space Complexity:
    - O(1) extra space beyond the sort implementation details
    - The algorithm itself only uses a few variables
    */
    public long CountValidPairs(int[] lengths, int minLength, int maxLength)
    {
        // Step 1:
        // Sort the array so we can use the two-pointer technique efficiently.
        //
        // Why sorting is necessary:
        // Without sorting, we cannot make reliable decisions like:
        // "If this pair sum is small, move the left pointer right"
        // or
        // "If this pair sum is large enough, then all values between left and right also work."
        //
        // Sorting creates an ordered structure that allows us to count many pairs at once
        // instead of checking every pair individually.
        Array.Sort(lengths);

        // Step 2:
        // A very useful trick for range counting is:
        //
        // count of pairs with sum in [minLength, maxLength]
        // =
        // count of pairs with sum <= maxLength
        // -
        // count of pairs with sum <= (minLength - 1)
        //
        // This transforms an "inclusive range" problem into two simpler prefix-count problems.
        //
        // Example:
        // If there are 12 pairs with sum <= 12
        // and 7 pairs with sum <= 9,
        // then there must be 12 - 7 = 5 pairs with sum in [10, 12].
        long pairsUpToMax = CountPairsWithSumAtMost(lengths, maxLength);
        long pairsBelowMin = CountPairsWithSumAtMost(lengths, minLength - 1L);

        return pairsUpToMax - pairsBelowMin;
    }

    /*
    Time Complexity:
    - O(n), because each pointer only moves in one direction across the array once

    Space Complexity:
    - O(1), because we only use a few variables

    This helper counts how many index pairs (i, j), with i < j, satisfy:
        lengths[i] + lengths[j] <= limit
    */
    private long CountPairsWithSumAtMost(int[] lengths, long limit)
    {
        // We use two pointers:
        // - left starts at the beginning (smallest values)
        // - right starts at the end (largest values)
        //
        // Because the array is sorted:
        // - If lengths[left] + lengths[right] is small enough,
        //   then lengths[left] paired with ANY index from left+1 to right is also small enough.
        // - If the sum is too large, we must reduce it by moving right leftward.
        int left = 0;
        int right = lengths.Length - 1;

        // This variable stores the total number of valid pairs found so far.
        // It must be long because the number of pairs can be very large:
        // up to n * (n - 1) / 2, which exceeds 32-bit int for large n.
        long count = 0;

        // Continue while there are at least two different positions to form a pair.
        while (left < right)
        {
            // Compute the current pair sum using long arithmetic.
            //
            // Why long?
            // Each value can be up to 1,000,000,000.
            // Their sum can be up to 2,000,000,000, which still fits in int,
            // but using long is safer and consistent with the problem's 64-bit requirement.
            long sum = (long)lengths[left] + lengths[right];

            if (sum <= limit)
            {
                // Current step:
                // We discovered that the smallest value at 'left' can pair with the largest value
                // at 'right' without exceeding the limit.
                //
                // Why this is powerful:
                // Since the array is sorted, every value between left+1 and right is <= lengths[right].
                // Therefore:
                //
                // lengths[left] + lengths[left+1] <= lengths[left] + lengths[right]
                // lengths[left] + lengths[left+2] <= lengths[left] + lengths[right]
                // ...
                // lengths[left] + lengths[right] <= limit
                //
                // So ALL pairs:
                // (left, left+1), (left, left+2), ..., (left, right)
                // are valid.
                //
                // That is exactly (right - left) pairs.
                count += right - left;

                // After counting all pairs that start with this 'left',
                // we move left forward to consider the next starting value.
                //
                // Why move left?
                // Because we have already counted every valid pair involving the current 'left'
                // with all indices up to 'right'. There is nothing more to gain by keeping it.
                left++;
            }
            else
            {
                // Current step:
                // The sum is too large, so this pair is invalid for the current limit.
                //
                // Why move right?
                // Since the array is sorted, lengths[right] is the largest candidate.
                // If lengths[left] + lengths[right] is already too large,
                // then keeping the same right and moving left forward would only increase
                // or keep the left value, which would not help.
                //
                // The only way to reduce the sum is to use a smaller value on the right side.
                right--;
            }
        }

        return count;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] lengths1 = { 4, 7, 2, 9, 5 };
int minLength1 = 10;
int maxLength1 = 12;
long result1 = solution.CountValidPairs(lengths1, minLength1, maxLength1);
Console.WriteLine(result1); // Expected: 3

// Example 2
int[] lengths2 = { 1, 3, 3, 6, 8 };
int minLength2 = 6;
int maxLength2 = 9;
long result2 = solution.CountValidPairs(lengths2, minLength2, maxLength2);
Console.WriteLine(result2); // Expected: 5

// Additional quick check
int[] lengths3 = { 5, 5, 5, 5 };
int minLength3 = 10;
int maxLength3 = 10;
long result3 = solution.CountValidPairs(lengths3, minLength3, maxLength3);
Console.WriteLine(result3); // Expected: 6