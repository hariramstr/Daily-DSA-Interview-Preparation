/*
Title: Count Matching Ends in a Sorted Ribbon Row
Difficulty: Easy
Topic: Two Pointers

Problem Description:
You are given a non-decreasing integer array ribbons representing ribbon lengths laid out in sorted order.
A pair of ribbons is considered a matching-end pair if one ribbon is chosen from the left side of the array
and one ribbon is chosen from the right side of the array, and both selected ribbons have the same length.

Your task is to count how many index pairs (i, j) satisfy:
- i < j
- ribbons[i] == ribbons[j]

Because the array is already sorted, equal values appear in consecutive groups. An efficient solution should
take advantage of this structure instead of checking every possible pair.

Return the total number of matching-end pairs.

Constraints:
- 1 <= ribbons.length <= 100000
- 0 <= ribbons[i] <= 1000000000
- ribbons is sorted in non-decreasing order

Example 1:
Input: ribbons = [1,1,2,2,2,3]
Output: 4
Explanation: The valid pairs are (0,1), (2,3), (2,4), and (3,4).

Example 2:
Input: ribbons = [4,4,4,4]
Output: 6
Explanation: Every pair of indices forms a valid pair. There are 4 choose 2 = 6 such pairs.
*/

using System;

public class Solution
{
    /*
        Time Complexity: O(n)
        - Each index is visited at most once while we scan through groups of equal values.
        - Because the array is sorted, we can count each block of equal numbers in one pass.

        Space Complexity: O(1)
        - We only use a few variables.
        - No extra arrays, hash maps, or other data structures are needed.

        Beginner-friendly idea:
        Since the array is sorted, equal numbers are grouped together.
        For each group of size k, the number of valid index pairs inside that group is:

            k * (k - 1) / 2

        Why?
        Because any two different indices inside the same equal-value group form a valid pair.

        Example:
        [2,2,2] has 3 equal elements.
        The pairs are:
        (0,1), (0,2), (1,2) => 3 pairs
        Formula gives:
        3 * 2 / 2 = 3
    */
    public long CountMatchingEndPairs(int[] ribbons)
    {
        // This variable stores the final total number of valid pairs.
        // We use long instead of int because the number of pairs can be large.
        // For example, if all 100000 elements are equal, the answer is:
        // 100000 * 99999 / 2 = 4,999,950,000
        // which does not fit in a 32-bit int.
        long totalPairs = 0;

        // This pointer walks from left to right through the sorted array.
        // Because the array is sorted, all equal values appear next to each other,
        // so we can process one entire group at a time.
        int i = 0;

        // Continue until we have processed every element.
        while (i < ribbons.Length)
        {
            // The current value whose group we are about to count.
            int currentValue = ribbons[i];

            // This pointer will move forward to find the end of the current group.
            int j = i;

            // Move j while we are still inside the array and still seeing the same value.
            // After this loop:
            // - the group of currentValue starts at index i
            // - the group ends at index j - 1
            // - j points to the first different value, or to the end of the array
            while (j < ribbons.Length && ribbons[j] == currentValue)
            {
                j++;
            }

            // The size of the current equal-value group.
            // Example:
            // if i = 2 and j = 5, then the group is indices 2,3,4 => size = 3
            long count = j - i;

            // Every pair of different indices inside this group is valid,
            // because all values in the group are equal.
            //
            // Number of ways to choose 2 indices from 'count' equal elements:
            // count * (count - 1) / 2
            totalPairs += count * (count - 1) / 2;

            // Move i to the start of the next group.
            // This skips all elements we already counted.
            i = j;
        }

        // After processing all groups, totalPairs contains the answer.
        return totalPairs;
    }

    /*
        Optional alternative explanation using the "two pointers" theme from the prompt:

        Because the array is sorted, equal values form consecutive blocks.
        A classic two-pointer mindset is:
        - one pointer marks the beginning of a block
        - another pointer expands to find the end of that block

        That is exactly what i and j are doing above.
        They are not checking every pair individually.
        Instead, they count an entire block in one step.
    */
}

// Demo code:
// Creates sample inputs, calls the solution, and prints results.

var solution = new Solution();

// Example 1
int[] ribbons1 = { 1, 1, 2, 2, 2, 3 };
long result1 = solution.CountMatchingEndPairs(ribbons1);
Console.WriteLine("Example 1:");
Console.WriteLine($"Input: [{string.Join(",", ribbons1)}]");
Console.WriteLine($"Output: {result1}");
Console.WriteLine("Expected: 4");
Console.WriteLine();

// Example 2
int[] ribbons2 = { 4, 4, 4, 4 };
long result2 = solution.CountMatchingEndPairs(ribbons2);
Console.WriteLine("Example 2:");
Console.WriteLine($"Input: [{string.Join(",", ribbons2)}]");
Console.WriteLine($"Output: {result2}");
Console.WriteLine("Expected: 6");
Console.WriteLine();

// Additional demo 1: single element
int[] ribbons3 = { 7 };
long result3 = solution.CountMatchingEndPairs(ribbons3);
Console.WriteLine("Additional Demo 1:");
Console.WriteLine($"Input: [{string.Join(",", ribbons3)}]");
Console.WriteLine($"Output: {result3}");
Console.WriteLine("Expected: 0");
Console.WriteLine();

// Additional demo 2: multiple groups
int[] ribbons4 = { 1, 1, 1, 2, 3, 3, 5, 5, 5, 5 };
long result4 = solution.CountMatchingEndPairs(ribbons4);
Console.WriteLine("Additional Demo 2:");
Console.WriteLine($"Input: [{string.Join(",", ribbons4)}]");
Console.WriteLine($"Output: {result4}");
Console.WriteLine("Expected: 3 + 1 + 6 = 10");
Console.WriteLine();

// Correctness trace comments:
//
// Example 1: [1,1,2,2,2,3]
// Group 1: [1,1] => size 2 => 2*1/2 = 1
// Group 2: [2,2,2] => size 3 => 3*2/2 = 3
// Group 3: [3] => size 1 => 1*0/2 = 0
// Total = 1 + 3 + 0 = 4
//
// Example 2: [4,4,4,4]
// Group 1: [4,4,4,4] => size 4 => 4*3/2 = 6
// Total = 6
//
// These match the required outputs.