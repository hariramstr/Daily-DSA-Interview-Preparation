import java.util.*;

/*
 * Title: Longest Lunch Break Within Spending Limit
 * Difficulty: Easy
 * Topic: Sliding Window
 *
 * Problem Description:
 * You are given an array costs where costs[i] is the price of the i-th food item
 * bought during a workday, in the exact order the items were purchased.
 * You are also given an integer budget.
 *
 * A lunch break is defined as any contiguous segment of purchases.
 * Your task is to find the maximum number of consecutive purchases that can fit
 * within the given budget, meaning the sum of the chosen segment is less than
 * or equal to budget.
 *
 * Return the length of the longest such contiguous segment.
 * If no single purchase can be afforded, return 0.
 *
 * Since all costs are non-negative, we can use a sliding window:
 * - Expand the right end of the window
 * - Keep track of the running sum
 * - If the sum becomes too large, shrink the left end until the window is valid again
 * - Track the maximum valid window length seen so far
 *
 * Constraints:
 * - 1 <= costs.length <= 100000
 * - 0 <= costs[i] <= 10000
 * - 0 <= budget <= 1000000000
 *
 * Important correctness note about Example 2:
 * The originally provided explanation is inconsistent, but the correct answer is 3.
 * For costs = [4, 0, 1, 2, 1] and budget = 3:
 * - [0, 1, 2] has sum 3 and length 3
 * - No valid contiguous segment of length 4 exists within budget 3
 * Therefore, the correct output is 3.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray whose sum is less than or equal to budget.
     *
     * This method uses the classic sliding window technique, which works efficiently here
     * because all values in the array are non-negative. That non-negative property is crucial:
     * when the sum becomes too large, moving the left pointer to the right can only decrease
     * or keep the same total sum, so we can safely restore validity.
     *
     * @param costs the array of non-negative purchase costs in the order they were made
     * @param budget the maximum allowed total cost for a contiguous segment
     * @return the length of the longest contiguous segment whose sum is at most budget;
     *         returns 0 if no purchase can be included within the budget
     *
     * Time complexity: O(n), because each index is visited at most twice
     *                  (once by the right pointer and once by the left pointer).
     * Space complexity: O(1), because only a few extra variables are used.
     */
    public int longestLunchBreak(int[] costs, int budget) {
        // Left boundary of the current sliding window.
        int left = 0;

        // This stores the best (maximum) valid window length found so far.
        int maxLength = 0;

        // Running sum of the current window costs[left...right].
        // We use long for extra safety, even though int would still fit under given constraints.
        long currentSum = 0;

        // Move the right boundary from left to right across the array.
        for (int right = 0; right < costs.length; right++) {
            // Step 1:
            // Include the new element at index 'right' into the current window.
            currentSum += costs[right];

            // Step 2:
            // If the current window is too expensive, shrink it from the left side
            // until the total cost is within the allowed budget again.
            //
            // Because all numbers are non-negative:
            // - adding elements can only increase or keep the sum
            // - removing elements from the left can only decrease or keep the sum
            //
            // This guarantees the sliding window approach is correct.
            while (currentSum > budget && left <= right) {
                currentSum -= costs[left];
                left++;
            }

            // Step 3:
            // At this point, the window costs[left...right] is valid:
            // currentSum <= budget
            //
            // So we compute its length and update the answer if this window is longer
            // than any valid window we have seen before.
            int currentLength = right - left + 1;
            if (currentLength > maxLength) {
                maxLength = currentLength;
            }
        }

        // If no valid single item existed, maxLength remains 0.
        return maxLength;
    }

    /**
     * A helper method that prints an input array in a readable format and shows the computed result.
     *
     * @param costs the array of purchase costs
     * @param budget the spending limit
     * @return the computed longest valid contiguous segment length
     *
     * Time complexity: O(n), dominated by the call to longestLunchBreak.
     * Space complexity: O(1), excluding the temporary string created for printing.
     */
    public int demonstrateCase(int[] costs, int budget) {
        int result = longestLunchBreak(costs, budget);
        System.out.println("costs = " + Arrays.toString(costs) + ", budget = " + budget);
        System.out.println("Longest valid contiguous segment length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Program entry point.
     *
     * Demonstrates the solution on the sample-style inputs and a few additional checks.
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(total number of elements across demonstrated test cases).
     * Space complexity: O(1), excluding output formatting.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1 from the prompt:
        // costs = [2, 1, 3, 2, 1], budget = 5
        // Correct answer: 2
        solution.demonstrateCase(new int[]{2, 1, 3, 2, 1}, 5);

        // Example 2 from the prompt:
        // The prompt's stated output is inconsistent with its own explanation.
        // Correct answer is 3:
        // [0,1,2] has sum 3 and length 3.
        solution.demonstrateCase(new int[]{4, 0, 1, 2, 1}, 3);

        // Additional beginner-friendly checks:

        // No item can be afforded.
        solution.demonstrateCase(new int[]{5, 6, 7}, 4);

        // Entire array fits within budget.
        solution.demonstrateCase(new int[]{1, 1, 1, 1}, 10);

        // Budget is zero, but zeros can still be included.
        solution.demonstrateCase(new int[]{0, 0, 1, 0}, 0);
    }
}