/*
Title: Find the First Day With No Sales Drop
Difficulty: Easy
Topic: Arrays

Problem Description:
You are given an integer array sales where sales[i] represents the number of items sold on day i.
A day is considered stable if its sales value is greater than or equal to the previous day's sales.
The first day (index 0) has no previous day, so it is never considered as an answer.

Return the index of the first stable day in the array. In other words, find the smallest index i
such that i > 0 and sales[i] >= sales[i - 1]. If no such day exists, return -1.

This problem models a simple monitoring task in which a manager wants to know the earliest day
when sales stop dropping compared with the day before. You only need to scan the array once from
left to right and compare each value with the previous one.

Constraints:
- 1 <= sales.length <= 100000
- 0 <= sales[i] <= 1000000

Example 1:
Input: sales = [12, 9, 7, 7, 5]
Output: 3
Explanation: Sales keep dropping from day 0 to day 2. On day 3, sales[3] = 7 and sales[2] = 7,
so sales do not drop. The first stable day is index 3.

Example 2:
Input: sales = [20, 18, 15, 10]
Output: -1
Explanation: Every day has fewer sales than the previous day, so there is no stable day.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - We scan the array once from left to right.
    - For each index i, we do only a constant amount of work: one comparison.

    Space Complexity: O(1)
    - We use only a few extra variables regardless of input size.
    - No extra arrays, lists, or other data structures are needed.
    */
    public int FirstStableDay(int[] sales)
    {
        // We start from index 1 because:
        // 1. The problem says index 0 can never be the answer.
        // 2. To decide whether a day is stable, we must compare it with the previous day.
        //    Index 0 has no previous day, so it cannot be checked in the same way.
        for (int i = 1; i < sales.Length; i++)
        {
            // At this step, we compare the current day's sales with the previous day's sales.
            //
            // What this is doing:
            // - sales[i] is today's sales.
            // - sales[i - 1] is yesterday's sales.
            // - If today's sales are greater than or equal to yesterday's sales,
            //   then sales did NOT drop, so this day is stable.
            //
            // Why this step is necessary:
            // - The definition of a stable day is exactly based on this comparison.
            // - We are looking for the FIRST such day, so the moment we find one,
            //   we should return its index immediately.
            //
            // Why returning immediately is correct:
            // - We are scanning from left to right in increasing index order.
            // - Therefore, the first stable day we encounter is guaranteed to be
            //   the smallest valid index.
            if (sales[i] >= sales[i - 1])
            {
                return i;
            }

            // If we reach this point, then sales[i] < sales[i - 1].
            // That means sales dropped on this day, so this day is NOT stable.
            // We continue checking the next day.
        }

        // If the loop finishes, it means we checked every day from index 1 onward
        // and never found a day where sales[i] >= sales[i - 1].
        //
        // Therefore:
        // - Every day had fewer sales than the previous day.
        // - No stable day exists.
        // - We return -1 as required by the problem statement.
        return -1;
    }
}

// Demo code:
// We create sample inputs, call the solution method, and print the results.

var solution = new Solution();

// Example 1:
// sales = [12, 9, 7, 7, 5]
// Compare day 1 with day 0: 9 >= 12 ? No
// Compare day 2 with day 1: 7 >= 9 ? No
// Compare day 3 with day 2: 7 >= 7 ? Yes
// First stable day is index 3
int[] sales1 = { 12, 9, 7, 7, 5 };
int result1 = solution.FirstStableDay(sales1);
Console.WriteLine(result1); // Expected: 3

// Example 2:
// sales = [20, 18, 15, 10]
// Compare day 1 with day 0: 18 >= 20 ? No
// Compare day 2 with day 1: 15 >= 18 ? No
// Compare day 3 with day 2: 10 >= 15 ? No
// No stable day exists
int[] sales2 = { 20, 18, 15, 10 };
int result2 = solution.FirstStableDay(sales2);
Console.WriteLine(result2); // Expected: -1

// Additional beginner-friendly test:
// sales = [5]
// There is only day 0, and day 0 can never be an answer.
// So the correct result is -1.
int[] sales3 = { 5 };
int result3 = solution.FirstStableDay(sales3);
Console.WriteLine(result3); // Expected: -1

// Additional test:
// sales = [3, 3, 2, 1]
// Day 1 is stable because 3 >= 3
// So the answer should be 1.
int[] sales4 = { 3, 3, 2, 1 };
int result4 = solution.FirstStableDay(sales4);
Console.WriteLine(result4); // Expected: 1