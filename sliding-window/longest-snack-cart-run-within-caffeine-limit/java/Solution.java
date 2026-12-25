import java.util.*;

/*
 * Title: Longest Snack Cart Run Within Caffeine Limit
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * A campus snack cart records the caffeine content of each drink sold during a day
 * in the order the drinks were purchased. You are given an integer array drinks
 * where drinks[i] is the caffeine amount in milligrams of the i-th drink, and an
 * integer limit representing the maximum total caffeine allowed for a promotional bundle.
 *
 * Your task is to find the length of the longest contiguous sequence of purchases
 * that can be grouped into one bundle such that the sum of caffeine values in that
 * sequence is less than or equal to limit.
 *
 * In other words, return the maximum size of a contiguous subarray whose sum does
 * not exceed limit.
 *
 * This problem models a common interview pattern: maintaining a valid moving range
 * while expanding and shrinking it efficiently. A brute-force solution that checks
 * all subarrays will be too slow for large inputs.
 *
 * Constraints:
 * - 1 <= drinks.length <= 100000
 * - 0 <= drinks[i] <= 10000
 * - 0 <= limit <= 1000000000
 * - All caffeine values are non-negative
 *
 * Example 1:
 * Input: drinks = [40, 30, 20, 50, 10], limit = 80
 * Output: 3
 * Explanation:
 * The subarray [40, 30, 20] has sum 90, so it is invalid.
 * The valid subarray [20, 50, 10] has sum 80, so the answer is 3.
 *
 * Example 2:
 * Input: drinks = [15, 15, 15, 15], limit = 30
 * Output: 2
 * Explanation:
 * Any two consecutive drinks sum to 30, which is allowed.
 * Any three consecutive drinks sum to 45, which exceeds the limit,
 * so the maximum length is 2.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray whose sum is less than or equal to limit.
     *
     * This method uses the sliding window technique, which works efficiently here because
     * all values in the array are non-negative. That non-negative property is important:
     * when we expand the window, the sum can only stay the same or increase; when we shrink
     * the window, the sum can only stay the same or decrease. This makes it possible to
     * maintain a valid window in linear time.
     *
     * @param drinks the array of caffeine amounts for drinks purchased in order
     * @param limit the maximum allowed total caffeine for a valid contiguous bundle
     * @return the length of the longest contiguous subarray with sum less than or equal to limit
     * Time complexity: O(n), where n is the length of the drinks array
     * Space complexity: O(1), ignoring input storage
     */
    public int longestSnackCartRun(int[] drinks, int limit) {
        // Left boundary of the current sliding window.
        int left = 0;

        // This will store the running sum of the current window [left..right].
        long currentSum = 0;

        // This will store the best (maximum) valid window length found so far.
        int maxLength = 0;

        // Move the right boundary from left to right across the array.
        for (int right = 0; right < drinks.length; right++) {
            // Step 1:
            // Expand the window by including drinks[right].
            currentSum += drinks[right];

            // Step 2:
            // If the window sum is now too large, shrink the window from the left
            // until the sum becomes valid again (<= limit).
            //
            // Because all numbers are non-negative, removing elements from the left
            // is guaranteed to not increase the sum, so this process will eventually
            // restore validity.
            while (currentSum > limit && left <= right) {
                currentSum -= drinks[left];
                left++;
            }

            // Step 3:
            // At this point, the window [left..right] is valid.
            // Compute its length.
            int currentLength = right - left + 1;

            // Step 4:
            // Update the best answer if this valid window is longer than any seen before.
            if (currentLength > maxLength) {
                maxLength = currentLength;
            }
        }

        // Return the maximum valid window length found.
        return maxLength;
    }

    /**
     * A helper method that prints a test case and the computed result.
     *
     * @param drinks the array of caffeine amounts
     * @param limit the maximum allowed sum
     * @return the computed longest valid contiguous subarray length
     * Time complexity: O(n), where n is the length of the drinks array
     * Space complexity: O(1), ignoring input storage
     */
    public int demonstrateCase(int[] drinks, int limit) {
        int result = longestSnackCartRun(drinks, limit);
        System.out.println("drinks = " + Arrays.toString(drinks) + ", limit = " + limit);
        System.out.println("Longest valid contiguous bundle length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method to demonstrate the solution on sample inputs and a few extra checks.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstrated test case
     * Space complexity: O(1), ignoring input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the problem statement.
        // drinks = [40, 30, 20, 50, 10], limit = 80
        //
        // Let's verify carefully:
        // [40] = 40 valid
        // [40,30] = 70 valid
        // [40,30,20] = 90 invalid
        // [30,20] = 50 valid
        // [30,20,50] = 100 invalid
        // [20,50,10] = 80 valid => length 3
        //
        // So the correct answer is 3.
        solution.demonstrateCase(new int[]{40, 30, 20, 50, 10}, 80);

        // Sample 2 from the problem statement.
        // drinks = [15, 15, 15, 15], limit = 30
        //
        // Any 2 consecutive drinks sum to 30 => valid
        // Any 3 consecutive drinks sum to 45 => invalid
        // So the correct answer is 2.
        solution.demonstrateCase(new int[]{15, 15, 15, 15}, 30);

        // Extra example: all zeroes, limit zero.
        // Entire array is valid.
        solution.demonstrateCase(new int[]{0, 0, 0, 0}, 0);

        // Extra example: single element larger than limit.
        // No non-empty valid subarray including that element if limit is smaller.
        // Since all values are non-negative and we seek contiguous subarrays,
        // the best valid length here is 0.
        solution.demonstrateCase(new int[]{5}, 3);

        // Extra example: mixed values.
        solution.demonstrateCase(new int[]{10, 20, 30, 5, 5, 5}, 40);
    }
}