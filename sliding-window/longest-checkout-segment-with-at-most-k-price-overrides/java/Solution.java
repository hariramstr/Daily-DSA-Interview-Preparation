import java.util.*;

/*
 * Title: Longest Checkout Segment With At Most K Price Overrides
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * A retail system records the price category of each scanned item in a checkout session as an integer array
 * prices, where prices[i] is the category code of the i-th scanned item. A store manager wants to analyze
 * the longest contiguous segment of the session that could be made consistent enough for a promotional audit.
 *
 * A segment is considered audit-friendly if, by overriding the category code of at most k items inside that
 * segment, all items in the segment can be made to have the same category code. Your task is to return the
 * length of the longest such contiguous segment.
 *
 * In other words, for any chosen window, you may change the value of up to k elements to match the most
 * frequent category already present in that window. Find the maximum possible window length.
 *
 * This problem should be solved efficiently for large inputs, so solutions that check every subarray will
 * not pass.
 *
 * Constraints:
 * - 1 <= prices.length <= 100000
 * - 0 <= prices[i] <= 100000
 * - 0 <= k <= prices.length
 *
 * Example 1:
 * Input: prices = [4,4,2,4,3,4,4], k = 1
 * Output: 4
 * Explanation:
 * The segment [4,2,4,3,4] would need 2 overrides, so it is invalid for k = 1.
 * But [4,4,2,4] can be made all 4s by overriding the single 2, so the answer is 4.
 *
 * Example 2:
 * Input: prices = [1,2,2,2,1,1,2], k = 2
 * Output: 5
 * Explanation:
 * The segment [2,2,2,1,1] can be turned into all 2s with 2 overrides, or all 1s with 3 overrides.
 * Since 2 overrides are allowed, this window is valid and has length 5.
 *
 * Return only the maximum length of a contiguous segment that can be made uniform using at most k overrides.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous segment that can be made uniform
     * by overriding at most k elements.
     *
     * Core idea:
     * - Use a sliding window [left, right].
     * - Track how many times each category appears inside the current window.
     * - Also track the highest frequency of any single category seen in the current window history.
     * - For a window of length windowLength, the minimum number of overrides needed is:
     *   windowLength - maxFrequencyInWindow
     * - If that value is greater than k, the window is too expensive to fix, so we shrink it from the left.
     *
     * Important implementation detail:
     * - We do not decrease maxFrequency when shrinking the window.
     * - This is a standard optimization for this problem and still leads to a correct final answer.
     * - Even if maxFrequency becomes "stale" temporarily, the algorithm never misses the optimal answer.
     *
     * @param prices the array of category codes for scanned items
     * @param k the maximum number of allowed overrides inside a chosen segment
     * @return the length of the longest valid contiguous segment
     * Time complexity: O(n), where n is prices.length
     * Space complexity: O(m), where m is the number of distinct category codes in the window/history
     */
    public int longestAuditFriendlySegment(int[] prices, int k) {
        // Frequency map:
        // key   -> category code
        // value -> how many times that category appears in the current sliding window
        Map<Integer, Integer> frequency = new HashMap<>();

        // Left boundary of the sliding window.
        int left = 0;

        // This stores the largest count of any single category we have seen while expanding the window.
        // Example:
        // If current window has counts {4 -> 3, 2 -> 1}, then maxFrequency = 3.
        int maxFrequency = 0;

        // Best answer found so far.
        int bestLength = 0;

        // Expand the window one element at a time using 'right'.
        for (int right = 0; right < prices.length; right++) {
            int currentValue = prices[right];

            // Add the new rightmost element into the frequency map.
            int newCount = frequency.getOrDefault(currentValue, 0) + 1;
            frequency.put(currentValue, newCount);

            // Update maxFrequency if this category now becomes the most frequent one seen in the window.
            maxFrequency = Math.max(maxFrequency, newCount);

            // Current window length is from left to right inclusive.
            int windowLength = right - left + 1;

            // Number of overrides needed to make the whole window equal to the most frequent category:
            // windowLength - maxFrequency
            //
            // If this exceeds k, the window is invalid and must be shrunk.
            while (windowLength - maxFrequency > k) {
                int leftValue = prices[left];

                // Remove the leftmost element from the window frequency.
                frequency.put(leftValue, frequency.get(leftValue) - 1);

                // Move left boundary rightward to shrink the window.
                left++;

                // Recompute current window length after shrinking.
                windowLength = right - left + 1;
            }

            // At this point, the window is valid under the sliding-window logic.
            // Update the best answer.
            bestLength = Math.max(bestLength, windowLength);
        }

        return bestLength;
    }

    /**
     * A helper method that runs and prints one test case in a beginner-friendly format.
     *
     * @param prices the input array of category codes
     * @param k the maximum number of allowed overrides
     * @return the computed maximum valid segment length
     * Time complexity: O(n), where n is prices.length
     * Space complexity: O(m), where m is the number of distinct category codes tracked
     */
    public int demonstrateCase(int[] prices, int k) {
        int result = longestAuditFriendlySegment(prices, k);
        System.out.println("prices = " + Arrays.toString(prices));
        System.out.println("k = " + k);
        System.out.println("Longest audit-friendly segment length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method to demonstrate the solution on the sample inputs from the problem statement.
     *
     * Verified examples:
     * - [4,4,2,4,3,4,4], k = 1 -> 4
     * - [1,2,2,2,1,1,2], k = 2 -> 5
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstrated test case
     * Space complexity: O(m) per demonstrated test case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] prices1 = {4, 4, 2, 4, 3, 4, 4};
        int k1 = 1;
        int result1 = solution.demonstrateCase(prices1, k1);
        System.out.println("Expected: 4");
        System.out.println("Actual:   " + result1);
        System.out.println();

        int[] prices2 = {1, 2, 2, 2, 1, 1, 2};
        int k2 = 2;
        int result2 = solution.demonstrateCase(prices2, k2);
        System.out.println("Expected: 5");
        System.out.println("Actual:   " + result2);
        System.out.println();

        int[] prices3 = {7};
        int k3 = 0;
        int result3 = solution.demonstrateCase(prices3, k3);
        System.out.println("Expected: 1");
        System.out.println("Actual:   " + result3);
        System.out.println();

        int[] prices4 = {1, 3, 3, 3, 2, 3, 3};
        int k4 = 1;
        int result4 = solution.demonstrateCase(prices4, k4);
        System.out.println("Expected: 6");
        System.out.println("Actual:   " + result4);
    }
}