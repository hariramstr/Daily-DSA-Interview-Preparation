/*
Title: Minimum Processing Rate for Chunked Report Export
Difficulty: Medium
Topic: Binary Search

Problem Description:
A reporting service must export n data reports in order. The i-th report contains reports[i] megabytes of data.
The exporter works at a fixed integer processing rate r megabytes per hour. In one hour, it can process up to
r megabytes from the current report only. If a report finishes before the hour ends, the remaining time in that
hour is wasted and the next report cannot start until the next hour. This means each report takes
ceil(reports[i] / r) hours.

You are also given an integer h representing the maximum total number of hours allowed to finish all exports.
Return the minimum integer processing rate r such that all reports can be exported within h hours.
If it is impossible even with arbitrarily large r, return -1.

This problem is designed to test whether you can recognize a monotonic search space:
if a rate r is sufficient, then any larger rate is also sufficient. Use that property to search efficiently
instead of trying every possible rate.

Constraints:
- 1 <= reports.length <= 100000
- 1 <= reports[i] <= 1000000000
- 1 <= h <= 1000000000
- Reports must be processed in the given order
- The answer must be an integer

Note:
Since each non-empty report needs at least one full hour, if h < reports.length, the answer is impossible.

Example 1:
Input: reports = [30, 11, 23, 4, 20], h = 6
Output: 23

Explanation:
At rate 23, the required time is:
ceil(30/23) + ceil(11/23) + ceil(23/23) + ceil(4/23) + ceil(20/23)
= 2 + 1 + 1 + 1 + 1
= 6

Any smaller rate needs more than 6 hours.

Example 2:
Input: reports = [8, 5, 8], h = 2
Output: -1

Explanation:
There are 3 non-empty reports, and each one needs at least 1 hour regardless of rate.
Since h = 2, finishing all exports is impossible.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(n * log M)
      where:
      n = number of reports
      M = maximum report size
    Explanation:
    - For each binary search step, we scan the reports once to compute total hours.
    - The binary search range is from 1 to max(reports), so it takes log M steps.

    Space Complexity:
    - O(1) extra space
    Explanation:
    - We only use a few variables and do not allocate extra data structures proportional to input size.
    */
    public int MinProcessingRate(int[] reports, int h)
    {
        // Step 1:
        // Before doing any binary search, check if the task is fundamentally impossible.
        //
        // Why this is necessary:
        // Each report is non-empty, and because the exporter can only work on one report per hour,
        // every report requires at least 1 full hour no matter how large the rate is.
        //
        // So if we have more reports than available hours, there is no possible rate that can help.
        if (h < reports.Length)
        {
            return -1;
        }

        // Step 2:
        // Establish the search boundaries for binary search.
        //
        // We want the minimum integer rate r that allows finishing within h hours.
        //
        // Lower bound:
        // - The smallest meaningful rate is 1 MB/hour.
        //
        // Upper bound:
        // - The largest report size is enough as an upper bound.
        //   Why?
        //   If rate = max report size, then every report finishes in exactly 1 hour,
        //   because ceil(reports[i] / rate) will be 1 for every report.
        //   Since we already checked h >= number of reports, this upper bound is always sufficient.
        int left = 1;
        int right = 0;

        // We scan once to find the maximum report size.
        // This gives us a safe upper bound for binary search.
        foreach (int report in reports)
        {
            if (report > right)
            {
                right = report;
            }
        }

        // Step 3:
        // Perform binary search on the answer.
        //
        // Why binary search works:
        // The search space is monotonic.
        // - If a rate r is sufficient, then any larger rate is also sufficient.
        // - If a rate r is not sufficient, then any smaller rate is also not sufficient.
        //
        // This monotonic property is exactly what binary search needs.
        while (left < right)
        {
            // Compute the middle rate safely.
            // Using left + (right - left) / 2 avoids overflow in general.
            int mid = left + (right - left) / 2;

            // Step 4:
            // Check how many total hours are needed if we use rate = mid.
            //
            // We use long for totalHours because:
            // - reports.Length can be up to 100000
            // - each ceil division can be large
            // - the sum could exceed int range in intermediate calculations
            long totalHours = 0;

            // We iterate through reports in order.
            // Note:
            // The order does not change the total here because each report contributes
            // ceil(reports[i] / mid) independently, but the problem states they must be processed in order.
            foreach (int report in reports)
            {
                // Step 4a:
                // Compute ceil(report / mid) using integer arithmetic.
                //
                // Formula:
                // ceil(a / b) = (a + b - 1) / b
                //
                // Why use this formula:
                // - It avoids floating-point math
                // - It is exact for positive integers
                //
                // Example:
                // report = 30, mid = 23
                // ceil(30 / 23) = (30 + 23 - 1) / 23 = 52 / 23 = 2
                totalHours += (report + (long)mid - 1) / mid;

                // Step 4b:
                // Small optimization:
                // If totalHours already exceeds h, we can stop early.
                //
                // Why this is useful:
                // We only care whether the current rate is sufficient or not.
                // Once we know it needs more than h hours, there is no reason to continue summing.
                if (totalHours > h)
                {
                    break;
                }
            }

            // Step 5:
            // Decide which half of the search space to keep.
            if (totalHours <= h)
            {
                // Current rate mid is sufficient.
                //
                // But we are looking for the MINIMUM sufficient rate,
                // so we keep mid in the search space and continue searching left half.
                right = mid;
            }
            else
            {
                // Current rate mid is too slow.
                //
                // Therefore, all rates <= mid are also too slow due to monotonicity.
                // So we must search strictly to the right.
                left = mid + 1;
            }
        }

        // Step 6:
        // When left == right, binary search has converged to the smallest sufficient rate.
        return left;
    }
}

// Demo code:
// Create sample inputs, call the solution, and print results.

var solution = new Solution();

// Example 1
int[] reports1 = { 30, 11, 23, 4, 20 };
int h1 = 6;
int result1 = solution.MinProcessingRate(reports1, h1);
Console.WriteLine(result1); // Expected: 23

// Example 2
int[] reports2 = { 8, 5, 8 };
int h2 = 2;
int result2 = solution.MinProcessingRate(reports2, h2);
Console.WriteLine(result2); // Expected: -1

// Additional quick sanity check
int[] reports3 = { 3, 6, 7, 11 };
int h3 = 8;
int result3 = solution.MinProcessingRate(reports3, h3);
Console.WriteLine(result3); // Expected: 4