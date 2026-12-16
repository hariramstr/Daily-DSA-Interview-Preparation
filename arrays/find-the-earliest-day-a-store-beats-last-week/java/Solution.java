import java.util.*;

/*
Problem Title: Find the Earliest Day a Store Beats Last Week

Problem Description:
A retail team tracks daily sales for two equal-length periods: last week and this week.
You are given two integer arrays, lastWeek and thisWeek, where lastWeek[i] is the sales
total on day i of the previous week and thisWeek[i] is the sales total on the corresponding
day this week.

Your task is to return the smallest index i such that thisWeek[i] > lastWeek[i].
If there is no such day, return -1.

This is a simple array scanning problem that tests careful comparison logic and handling
of edge cases. The answer must be the earliest matching day, not just any day where this
week's sales are higher. If the arrays contain only equal values or this week's values are
always lower, the result is -1.

You may assume both arrays are valid and have the same length. A linear-time solution is expected.

Constraints:
- 1 <= lastWeek.length == thisWeek.length <= 100000
- 0 <= lastWeek[i], thisWeek[i] <= 1000000

Example 1:
Input: lastWeek = [120, 150, 130, 160], thisWeek = [110, 155, 140, 150]
Output: 1
Explanation:
- At index 0, thisWeek[0] = 110 is not greater than lastWeek[0] = 120
- At index 1, thisWeek[1] = 155 is greater than lastWeek[1] = 150
So the earliest day is 1.

Example 2:
Input: lastWeek = [90, 80, 70], thisWeek = [90, 80, 70]
Output: -1
Explanation:
No day in this week has sales strictly greater than the corresponding day in last week.
*/

public class Solution {

    /**
     * Finds the earliest index where this week's sales are strictly greater than last week's sales.
     *
     * The method scans both arrays from left to right. The moment it finds an index i such that
     * thisWeek[i] > lastWeek[i], it immediately returns i because that is guaranteed to be the
     * smallest such index due to the left-to-right traversal.
     *
     * @param lastWeek the sales totals for last week; lastWeek[i] is the sales on day i
     * @param thisWeek the sales totals for this week; thisWeek[i] is the sales on day i
     * @return the smallest index i where thisWeek[i] > lastWeek[i], or -1 if no such index exists
     * Time complexity: O(n), where n is the length of the arrays, because we inspect each index at most once.
     * Space complexity: O(1), because we use only a constant amount of extra memory.
     */
    public int earliestDayBeatsLastWeek(int[] lastWeek, int[] thisWeek) {
        // We move through the arrays one index at a time, starting from the beginning.
        // This is important because the problem asks for the earliest index, not just any index.
        for (int i = 0; i < lastWeek.length; i++) {

            // At each position i, compare this week's sales with last week's sales.
            // We need a STRICT comparison:
            // - If thisWeek[i] > lastWeek[i], then this week beat last week on day i.
            // - If they are equal, that does NOT count.
            // - If thisWeek[i] < lastWeek[i], that also does NOT count.
            if (thisWeek[i] > lastWeek[i]) {

                // Because we are scanning from left to right, the first valid index we find
                // is automatically the smallest valid index.
                return i;
            }
        }

        // If the loop finishes, it means we checked every day and never found a day where
        // this week's sales were strictly greater than last week's sales.
        return -1;
    }

    /**
     * Converts an integer array into a readable string representation.
     * This helper method is used only for demonstration output in main.
     *
     * @param array the integer array to convert to a string
     * @return a string representation of the array, such as [1, 2, 3]
     * Time complexity: O(n), where n is the length of the array.
     * Space complexity: O(n), due to the string construction.
     */
    public String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * @param args command-line arguments; not used in this program
     * @return nothing
     * Time complexity: O(n) overall for each demonstrated test case due to array scanning.
     * Space complexity: O(1) extra space for the algorithm itself, excluding output formatting.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample Input 1
        int[] lastWeek1 = {120, 150, 130, 160};
        int[] thisWeek1 = {110, 155, 140, 150};

        // Trace for Example 1:
        // i = 0 -> 110 > 120 ? No
        // i = 1 -> 155 > 150 ? Yes
        // Therefore, answer should be 1
        int result1 = solution.earliestDayBeatsLastWeek(lastWeek1, thisWeek1);

        System.out.println("Example 1:");
        System.out.println("lastWeek = " + solution.arrayToString(lastWeek1));
        System.out.println("thisWeek = " + solution.arrayToString(thisWeek1));
        System.out.println("Output: " + result1);
        System.out.println("Expected: 1");
        System.out.println();

        // Sample Input 2
        int[] lastWeek2 = {90, 80, 70};
        int[] thisWeek2 = {90, 80, 70};

        // Trace for Example 2:
        // i = 0 -> 90 > 90 ? No
        // i = 1 -> 80 > 80 ? No
        // i = 2 -> 70 > 70 ? No
        // No valid index exists, so answer should be -1
        int result2 = solution.earliestDayBeatsLastWeek(lastWeek2, thisWeek2);

        System.out.println("Example 2:");
        System.out.println("lastWeek = " + solution.arrayToString(lastWeek2));
        System.out.println("thisWeek = " + solution.arrayToString(thisWeek2));
        System.out.println("Output: " + result2);
        System.out.println("Expected: -1");
        System.out.println();

        // Additional beginner-friendly test:
        // The very first day already beats last week, so the answer should be 0.
        int[] lastWeek3 = {50, 60, 70};
        int[] thisWeek3 = {51, 60, 65};
        int result3 = solution.earliestDayBeatsLastWeek(lastWeek3, thisWeek3);

        System.out.println("Additional Test:");
        System.out.println("lastWeek = " + solution.arrayToString(lastWeek3));
        System.out.println("thisWeek = " + solution.arrayToString(thisWeek3));
        System.out.println("Output: " + result3);
        System.out.println("Expected: 0");
    }
}