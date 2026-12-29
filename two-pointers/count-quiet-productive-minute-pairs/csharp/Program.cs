/*
Title: Count Quiet Productive Minute Pairs

Problem Description:
You are given a sorted integer array minutes, where minutes[i] represents the number of tasks completed by an employee during minute i of a work session. Because the array is sorted in non-decreasing order, nearby values represent similar productivity levels.

Your goal is to count how many pairs of different minutes (i, j) with i < j are considered quiet productive pairs. A pair is quiet productive if the difference between the two task counts is less than or equal to a given integer limit.

Return the total number of valid pairs.

This problem is designed to be solved efficiently using the two pointers technique. A brute-force solution that checks every pair will be too slow for large inputs. Since the array is already sorted, you can maintain a sliding range of valid right endpoints for each left endpoint and count many pairs at once.

Constraints:
- 1 <= minutes.length <= 100000
- 0 <= minutes[i] <= 1000000000
- minutes is sorted in non-decreasing order
- 0 <= limit <= 1000000000

Example 1:
Input: minutes = [1, 2, 3, 6], limit = 2
Output: 3
Explanation:
Valid pairs are:
- (1, 2) difference = 1
- (1, 3) difference = 2
- (2, 3) difference = 1
Pairs involving 6 are not valid because their differences are greater than 2.

Example 2:
Input: minutes = [4, 4, 5, 7, 8], limit = 0
Output: 1
Explanation:
Only equal values can form a valid pair when limit = 0.
The only valid pair is the two 4s at indices 0 and 1.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    Why O(n)?
    - We use two pointers: left and right.
    - The left pointer moves from 0 to n - 1 exactly once.
    - The right pointer only moves forward and never moves backward.
    - Because each pointer advances at most n times, the total work is linear.

    Why O(1) extra space?
    - We only store a few variables such as pointers and the answer.
    - We do not create any extra arrays or collections.
    */
    public long CountQuietProductivePairs(int[] minutes, int limit)
    {
        // This variable will store the final number of valid pairs.
        // We use long instead of int because the number of pairs can be very large.
        // For example, if all 100000 values are valid with each other,
        // the number of pairs is 100000 * 99999 / 2 = 4,999,950,000,
        // which does not fit inside a 32-bit int.
        long totalPairs = 0;

        // "right" will represent the first index that is OUTSIDE the valid window
        // for the current "left".
        //
        // In other words:
        // - indices in the range [left + 1, right - 1] are valid partners for "left"
        // - index "right" is either:
        //   1) out of bounds, or
        //   2) the first index where the difference becomes too large
        //
        // This "exclusive right boundary" style is very common in sliding window code
        // because it makes counting easier.
        int right = 0;

        // We try every position as the left endpoint of a pair.
        for (int left = 0; left < minutes.Length; left++)
        {
            // Important safety step:
            // Make sure right is never behind left + 1.
            //
            // Why is this necessary?
            // - Since pairs require i < j, the smallest valid partner index for "left"
            //   is left + 1.
            // - Also, as left moves forward, right might still be smaller than left + 1.
            // - We correct that here so the window remains valid.
            if (right < left + 1)
            {
                right = left + 1;
            }

            // Expand the right pointer as far as possible while the pair remains valid.
            //
            // Because the array is sorted:
            // - minutes[right] - minutes[left] gets larger or stays the same as right increases.
            // - So once the difference becomes greater than limit, all later positions
            //   will also be invalid for this same left.
            //
            // This is exactly why two pointers works efficiently here.
            while (right < minutes.Length && (long)minutes[right] - minutes[left] <= limit)
            {
                right++;
            }

            // At this point:
            // - every index from left + 1 up to right - 1 is valid
            // - right itself is invalid or out of bounds
            //
            // So the number of valid partners for this left index is:
            //   (right - 1) - (left + 1) + 1
            // which simplifies to:
            //   right - left - 1
            //
            // Example:
            // if left = 0 and right = 3,
            // then valid partner indices are 1 and 2,
            // count = 3 - 0 - 1 = 2
            totalPairs += right - left - 1;
        }

        // Return the total number of valid pairs found.
        return totalPairs;
    }
}

// Demo code:
// We create sample inputs from the problem statement,
// call the solution method, and print the results.

var solution = new Solution();

// Example 1
int[] minutes1 = { 1, 2, 3, 6 };
int limit1 = 2;
long result1 = solution.CountQuietProductivePairs(minutes1, limit1);
Console.WriteLine(result1); // Expected: 3

// Manual trace for Example 1:
// left = 0 (value 1): valid with 2 and 3 => 2 pairs
// left = 1 (value 2): valid with 3 => 1 pair
// left = 2 (value 3): not valid with 6 => 0 pairs
// left = 3 (value 6): no right side => 0 pairs
// total = 3

// Example 2
int[] minutes2 = { 4, 4, 5, 7, 8 };
int limit2 = 0;
long result2 = solution.CountQuietProductivePairs(minutes2, limit2);
Console.WriteLine(result2); // Expected: 1

// Manual trace for Example 2:
// left = 0 (value 4): valid with next 4 only => 1 pair
// left = 1 (value 4): 5 is too large => 0 pairs
// left = 2 (value 5): 7 is too large => 0 pairs
// left = 3 (value 7): 8 is too large => 0 pairs
// left = 4 (value 8): no right side => 0 pairs
// total = 1