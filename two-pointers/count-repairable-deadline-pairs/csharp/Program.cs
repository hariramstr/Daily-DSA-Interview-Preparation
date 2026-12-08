/*
Title: Count Repairable Deadline Pairs
Difficulty: Medium
Topic: Two Pointers

Problem Description:
You are given an array deadlines of n integers where deadlines[i] represents the scheduled completion time of the i-th job in minutes.
Two jobs can be handled by the same technician if the difference between their deadlines is at most d minutes, since the technician
can adjust both jobs within that tolerance window.

Your task is to count how many distinct pairs of jobs (i, j) with i < j are repairable together, meaning:
|deadlines[i] - deadlines[j]| <= d

The input array is not guaranteed to be sorted. Because n can be large, an O(n^2) solution will be too slow.
A more efficient approach is expected.

Return the total number of valid pairs.

Constraints:
- 1 <= n <= 200000
- 0 <= deadlines[i] <= 1000000000
- 0 <= d <= 1000000000
- The answer may be larger than 32-bit integer range, so use a 64-bit integer type where necessary.

Example 1:
Input: deadlines = [12, 5, 9, 13, 20], d = 4
Output: 4
Explanation:
After sorting, deadlines become [5, 9, 12, 13, 20].
Valid pairs are:
(5,9), (9,12), (9,13), and (12,13)

Example 2:
Input: deadlines = [7, 7, 7, 10], d = 0
Output: 3
Explanation:
Only pairs with exactly equal deadlines are valid.
The three jobs with deadline 7 form 3 valid pairs.

Approach Summary:
1. Sort the array.
2. Use a sliding window / two-pointer technique.
3. For each right pointer, move the left pointer forward until the window satisfies:
   deadlines[right] - deadlines[left] <= d
4. Once valid, every index from left to right - 1 can pair with right.
   That contributes (right - left) new pairs.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n log n)
    - Sorting takes O(n log n)
    - The sliding window scan takes O(n), because each pointer only moves forward

    Space Complexity: O(1) extra space beyond the sort implementation details
    - We sort the input array in place
    - We only use a few variables for pointers and the answer
    */
    public long CountRepairablePairs(int[] deadlines, int d)
    {
        // Defensive handling:
        // If the array has fewer than 2 jobs, no pair can exist.
        if (deadlines == null || deadlines.Length < 2)
        {
            return 0;
        }

        // Step 1: Sort the deadlines.
        //
        // Why sorting helps:
        // The condition is based on absolute difference:
        // |deadlines[i] - deadlines[j]| <= d
        //
        // After sorting, for any left <= right:
        // deadlines[right] >= deadlines[left]
        //
        // So the absolute value is no longer needed inside the window:
        // deadlines[right] - deadlines[left] <= d
        //
        // This sorted order allows us to use a sliding window efficiently.
        Array.Sort(deadlines);

        // This will store the total number of valid pairs.
        //
        // We use long because the number of pairs can be very large.
        // In the worst case, if all pairs are valid:
        // n * (n - 1) / 2
        // For n = 200000, this exceeds 32-bit int range.
        long totalPairs = 0;

        // The left pointer marks the beginning of the current valid window.
        //
        // The idea:
        // For each right pointer, we want the smallest left such that
        // deadlines[right] - deadlines[left] <= d
        //
        // Then all elements between left and right-1 can pair with right.
        int left = 0;

        // Step 2: Expand the window by moving the right pointer from left to right.
        for (int right = 0; right < deadlines.Length; right++)
        {
            // Step 3: Shrink the window from the left while it is invalid.
            //
            // Current window is [left, right].
            // If the difference between the largest value in the window
            // (deadlines[right]) and the smallest value in the window
            // (deadlines[left]) is greater than d, then this window is too wide.
            //
            // Because the array is sorted, moving left forward is the only way
            // to reduce that difference while keeping right fixed.
            while (deadlines[right] - deadlines[left] > d)
            {
                left++;
            }

            // Step 4: Count how many new valid pairs end at index "right".
            //
            // At this point, the window [left, right] is valid, meaning:
            // deadlines[right] - deadlines[left] <= d
            //
            // Since the array is sorted, every element between left and right
            // also differs from deadlines[right] by at most d.
            //
            // Therefore, the current element at index right can form valid pairs with:
            // left, left+1, ..., right-1
            //
            // Number of such indices = right - left
            //
            // We add that count to the answer.
            totalPairs += right - left;
        }

        return totalPairs;
    }
}

// Demo code:
// Creates sample inputs, calls the solution, and prints the results.

var solution = new Solution();

// Example 1
int[] deadlines1 = { 12, 5, 9, 13, 20 };
int d1 = 4;
long result1 = solution.CountRepairablePairs(deadlines1, d1);
Console.WriteLine(result1); // Expected: 4

// Example 2
int[] deadlines2 = { 7, 7, 7, 10 };
int d2 = 0;
long result2 = solution.CountRepairablePairs(deadlines2, d2);
Console.WriteLine(result2); // Expected: 3

// Additional quick checks

int[] deadlines3 = { 1 };
int d3 = 10;
long result3 = solution.CountRepairablePairs(deadlines3, d3);
Console.WriteLine(result3); // Expected: 0

int[] deadlines4 = { 1, 2, 3, 4, 5 };
int d4 = 10;
long result4 = solution.CountRepairablePairs(deadlines4, d4);
Console.WriteLine(result4); // Expected: 10

int[] deadlines5 = { 1, 10, 20, 30 };
int d5 = 5;
long result5 = solution.CountRepairablePairs(deadlines5, d5);
Console.WriteLine(result5); // Expected: 0