import java.util.*;

/*
Problem Title: Minimum Processing Rate for Chunked Report Export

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

Example 2:
Input: reports = [8, 5, 8], h = 2
Output: -1
Explanation:
There are 3 non-empty reports, and each one needs at least 1 hour regardless of rate.
Since h = 2, finishing all exports is impossible.
*/

public class Solution {

    /**
     * Finds the minimum integer processing rate needed to finish all reports within h hours.
     *
     * The key idea is binary search on the answer:
     * - If a rate r is enough to finish within h hours, then any rate larger than r is also enough.
     * - If a rate r is not enough, then any smaller rate is also not enough.
     * This monotonic behavior allows us to search efficiently.
     *
     * @param reports an array where reports[i] is the size of the i-th report in megabytes
     * @param h the maximum total number of hours allowed
     * @return the minimum integer processing rate that finishes within h hours, or -1 if impossible
     * Time complexity: O(n log M), where n is reports.length and M is the maximum report size
     * Space complexity: O(1)
     */
    public int minProcessingRate(int[] reports, int h) {
        // Step 1:
        // If there are more reports than available hours, the task is impossible.
        // Why?
        // Because each non-empty report requires at least 1 whole hour, even with an extremely large rate.
        if (reports == null || reports.length == 0) {
            return -1;
        }

        if (h < reports.length) {
            return -1;
        }

        // Step 2:
        // Determine the search boundaries for binary search.
        //
        // Lowest possible rate:
        // - At minimum, the exporter can process 1 MB per hour.
        //
        // Highest possible rate:
        // - It never needs to exceed the size of the largest report.
        // - If the rate equals the largest report size, every report finishes in at most 1 hour.
        int left = 1;
        int right = 0;

        for (int report : reports) {
            right = Math.max(right, report);
        }

        // Step 3:
        // Binary search for the smallest feasible rate.
        //
        // Invariant:
        // - We are searching for the first rate that is "good enough".
        while (left < right) {
            // Use this form to avoid overflow:
            int mid = left + (right - left) / 2;

            // Step 4:
            // Check whether this candidate rate can finish all reports within h hours.
            if (canFinish(reports, h, mid)) {
                // If mid works, it might be the answer,
                // but maybe there is an even smaller working rate.
                // So we keep searching on the left half, including mid.
                right = mid;
            } else {
                // If mid does not work, then every smaller rate also does not work.
                // So we must search strictly to the right of mid.
                left = mid + 1;
            }
        }

        // At the end of binary search, left == right,
        // and this is the smallest feasible rate.
        return left;
    }

    /**
     * Checks whether all reports can be processed within h hours at a given rate.
     *
     * For each report of size x, the required hours are ceil(x / rate).
     * We compute that using integer arithmetic:
     * ceil(x / rate) = (x + rate - 1) / rate
     *
     * We use long for the running total because the sum of hours can exceed int range
     * during intermediate computation.
     *
     * @param reports an array of report sizes
     * @param h the maximum allowed hours
     * @param rate the candidate processing rate in megabytes per hour
     * @return true if all reports can be finished within h hours at this rate, otherwise false
     * Time complexity: O(n), where n is reports.length
     * Space complexity: O(1)
     */
    public boolean canFinish(int[] reports, int h, int rate) {
        long totalHours = 0L;

        // Process each report independently because leftover time in an hour is wasted.
        for (int report : reports) {
            // Compute ceil(report / rate) using integer math.
            totalHours += (report + (long) rate - 1) / rate;

            // Important optimization:
            // If we already exceeded h, we can stop early.
            // No need to continue because the answer is already "not feasible".
            if (totalHours > h) {
                return false;
            }
        }

        return totalHours <= h;
    }

    /**
     * Runs sample demonstrations of the algorithm and prints the results.
     *
     * This method verifies the examples from the problem statement:
     * - reports = [30, 11, 23, 4, 20], h = 6 => 23
     * - reports = [8, 5, 8], h = 2 => -1
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n log M) per demonstration call
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] reports1 = {30, 11, 23, 4, 20};
        int h1 = 6;
        int result1 = solution.minProcessingRate(reports1, h1);
        System.out.println("Example 1:");
        System.out.println("reports = " + Arrays.toString(reports1) + ", h = " + h1);
        System.out.println("Minimum processing rate = " + result1);
        System.out.println("Expected = 23");
        System.out.println();

        int[] reports2 = {8, 5, 8};
        int h2 = 2;
        int result2 = solution.minProcessingRate(reports2, h2);
        System.out.println("Example 2:");
        System.out.println("reports = " + Arrays.toString(reports2) + ", h = " + h2);
        System.out.println("Minimum processing rate = " + result2);
        System.out.println("Expected = -1");
        System.out.println();

        // Additional quick checks for beginner-friendly demonstration.
        int[] reports3 = {3, 6, 7, 11};
        int h3 = 8;
        int result3 = solution.minProcessingRate(reports3, h3);
        System.out.println("Additional Example 3:");
        System.out.println("reports = " + Arrays.toString(reports3) + ", h = " + h3);
        System.out.println("Minimum processing rate = " + result3);
        System.out.println();

        int[] reports4 = {1000000000};
        int h4 = 1;
        int result4 = solution.minProcessingRate(reports4, h4);
        System.out.println("Additional Example 4:");
        System.out.println("reports = " + Arrays.toString(reports4) + ", h = " + h4);
        System.out.println("Minimum processing rate = " + result4);
    }
}