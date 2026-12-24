import java.util.*;

/*
 * Title: Find the First Day With No Sales Drop
 * Difficulty: Easy
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an integer array sales where sales[i] represents the number of items sold on day i.
 * A day is considered stable if its sales value is greater than or equal to the previous day's sales.
 * The first day (index 0) has no previous day, so it is never considered as an answer.
 *
 * Return the index of the first stable day in the array. In other words, find the smallest index i
 * such that i > 0 and sales[i] >= sales[i - 1]. If no such day exists, return -1.
 *
 * This problem models a simple monitoring task in which a manager wants to know the earliest day
 * when sales stop dropping compared with the day before. You only need to scan the array once
 * from left to right and compare each value with the previous one.
 *
 * Constraints:
 * - 1 <= sales.length <= 100000
 * - 0 <= sales[i] <= 1000000
 *
 * Example 1:
 * Input: sales = [12, 9, 7, 7, 5]
 * Output: 3
 * Explanation: Sales keep dropping from day 0 to day 2. On day 3, sales[3] = 7 and sales[2] = 7,
 * so sales do not drop. The first stable day is index 3.
 *
 * Example 2:
 * Input: sales = [20, 18, 15, 10]
 * Output: -1
 * Explanation: Every day has fewer sales than the previous day, so there is no stable day.
 */

public class Solution {

    /**
     * Finds the index of the first day where sales do not decrease compared with the previous day.
     *
     * The method scans the array from left to right starting at index 1, because index 0 has no
     * previous day and therefore cannot be considered a valid answer. For each day i, it checks
     * whether sales[i] is greater than or equal to sales[i - 1]. The first index that satisfies
     * this condition is returned immediately. If the scan finishes without finding such a day,
     * the method returns -1.
     *
     * @param sales an array where sales[i] is the number of items sold on day i
     * @return the smallest index i such that i > 0 and sales[i] >= sales[i - 1], or -1 if no such day exists
     * Time complexity: O(n), where n is the length of the sales array
     * Space complexity: O(1), because only a constant amount of extra space is used
     */
    public int firstStableDay(int[] sales) {
        // We start from index 1 because:
        // - index 0 is the first day
        // - the first day has no previous day to compare against
        // - therefore, index 0 can never be the answer
        for (int i = 1; i < sales.length; i++) {

            // Compare the current day's sales with the previous day's sales.
            // A day is "stable" if today's sales are:
            // - greater than yesterday's sales, or
            // - exactly equal to yesterday's sales
            //
            // In code, that condition is:
            // sales[i] >= sales[i - 1]
            if (sales[i] >= sales[i - 1]) {
                // The problem asks for the FIRST such day.
                // Since we are scanning from left to right,
                // the first time we find a stable day, we can return immediately.
                return i;
            }

            // If we reach here, then sales[i] < sales[i - 1],
            // which means sales dropped on this day.
            // So we continue checking the next day.
        }

        // If the loop finishes, then every day after day 0 had lower sales
        // than the day before it. That means no stable day exists.
        return -1;
    }

    /**
     * Converts an integer array to a readable string representation.
     *
     * This helper method is used only for demonstration in main so that the sample
     * inputs can be printed clearly.
     *
     * @param arr the integer array to convert to a string
     * @return a string representation of the array, such as [1, 2, 3]
     * Time complexity: O(n), where n is the length of the array
     * Space complexity: O(n), due to the created string content
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * It prints each input array and the computed result. The expected outputs are:
     * - For [12, 9, 7, 7, 5], the answer is 3
     * - For [20, 18, 15, 10], the answer is -1
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) overall for each demonstrated test case
     * Space complexity: O(1) extra algorithmic space, excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] sales1 = {12, 9, 7, 7, 5};
        int[] sales2 = {20, 18, 15, 10};

        int result1 = solution.firstStableDay(sales1);
        int result2 = solution.firstStableDay(sales2);

        System.out.println("Input: sales = " + solution.arrayToString(sales1));
        System.out.println("Output: " + result1);
        System.out.println("Expected: 3");
        System.out.println();

        System.out.println("Input: sales = " + solution.arrayToString(sales2));
        System.out.println("Output: " + result2);
        System.out.println("Expected: -1");
        System.out.println();

        // Additional beginner-friendly examples to further illustrate behavior.
        int[] sales3 = {5, 5};
        int[] sales4 = {3, 8, 2, 4};
        int[] sales5 = {9};

        System.out.println("Input: sales = " + solution.arrayToString(sales3));
        System.out.println("Output: " + solution.firstStableDay(sales3));
        System.out.println("Explanation: Day 1 has sales equal to day 0, so index 1 is stable.");
        System.out.println();

        System.out.println("Input: sales = " + solution.arrayToString(sales4));
        System.out.println("Output: " + solution.firstStableDay(sales4));
        System.out.println("Explanation: Day 1 has higher sales than day 0, so the first stable day is index 1.");
        System.out.println();

        System.out.println("Input: sales = " + solution.arrayToString(sales5));
        System.out.println("Output: " + solution.firstStableDay(sales5));
        System.out.println("Explanation: There is only one day, and day 0 cannot be an answer, so output is -1.");
    }
}