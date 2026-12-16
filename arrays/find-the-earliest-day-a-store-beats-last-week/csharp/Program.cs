/*
Title: Find the Earliest Day a Store Beats Last Week

Problem Description:
A retail team tracks daily sales for two equal-length periods: last week and this week.
You are given two integer arrays, lastWeek and thisWeek, where lastWeek[i] is the sales
total on day i of the previous week and thisWeek[i] is the sales total on the corresponding
day this week.

Your task is to return the smallest index i such that:
    thisWeek[i] > lastWeek[i]

If there is no such day, return -1.

This is a simple array scanning problem that tests careful comparison logic and handling
of edge cases. The answer must be the earliest matching day, not just any day where this
week's sales are higher. If the arrays contain only equal values or this week's values are
always lower, the result is -1.

Constraints:
- 1 <= lastWeek.length == thisWeek.length <= 100000
- 0 <= lastWeek[i], thisWeek[i] <= 1000000

Example 1:
Input:  lastWeek = [120, 150, 130, 160], thisWeek = [110, 155, 140, 150]
Output: 1
Explanation:
- Index 0: 110 is not greater than 120
- Index 1: 155 is greater than 150
So the earliest valid index is 1.

Example 2:
Input:  lastWeek = [90, 80, 70], thisWeek = [90, 80, 70]
Output: -1
Explanation:
No value in thisWeek is strictly greater than the corresponding value in lastWeek.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - We scan through the arrays once from left to right.
    - At each index, we do a constant-time comparison.

    Space Complexity: O(1)
    - We use only a small fixed amount of extra memory.
    - No additional data structures are needed.

    Why this works:
    - We need the smallest index where thisWeek[i] > lastWeek[i].
    - The best strategy is to check indices in increasing order.
    - The first index that satisfies the condition is automatically the earliest one.
    */
    public int EarliestDayBeatsLastWeek(int[] lastWeek, int[] thisWeek)
    {
        // We iterate from the beginning of the arrays because the problem asks for
        // the earliest day (the smallest index). Scanning left to right guarantees
        // that the first valid match we find is the correct answer.
        for (int i = 0; i < lastWeek.Length; i++)
        {
            // At the current index i, we compare this week's sales to last week's sales.
            // This is the exact condition from the problem statement:
            // return the first i such that thisWeek[i] > lastWeek[i].
            //
            // Why this comparison is necessary:
            // - If thisWeek[i] is greater, then day i is a candidate answer.
            // - Because we are scanning from left to right, the first such candidate
            //   must be the earliest valid day.
            if (thisWeek[i] > lastWeek[i])
            {
                // As soon as we find a valid index, we return it immediately.
                // There is no need to continue scanning because any later index
                // would be larger and therefore not earlier.
                return i;
            }

            // If we reach this point, then thisWeek[i] was not greater than lastWeek[i].
            // That means index i is not a valid answer, so we continue checking the next day.
        }

        // If the loop finishes, then no index satisfied thisWeek[i] > lastWeek[i].
        // According to the problem statement, in that case we must return -1.
        return -1;
    }
}

// Demo code: create sample inputs, call the solution, and print the results.

var solution = new Solution();

// Example 1:
// lastWeek = [120, 150, 130, 160]
// thisWeek = [110, 155, 140, 150]
// Expected output: 1
int[] lastWeek1 = { 120, 150, 130, 160 };
int[] thisWeek1 = { 110, 155, 140, 150 };
int result1 = solution.EarliestDayBeatsLastWeek(lastWeek1, thisWeek1);
Console.WriteLine(result1);

// Example 2:
// lastWeek = [90, 80, 70]
// thisWeek = [90, 80, 70]
// Expected output: -1
int[] lastWeek2 = { 90, 80, 70 };
int[] thisWeek2 = { 90, 80, 70 };
int result2 = solution.EarliestDayBeatsLastWeek(lastWeek2, thisWeek2);
Console.WriteLine(result2);