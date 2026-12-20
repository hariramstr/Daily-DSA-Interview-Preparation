import java.util.*;

/*
 * Title: Longest Expense Run Within Daily Budget Drift
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * A finance team tracks daily operating expenses in an integer array expenses,
 * where expenses[i] is the cost recorded on day i. The team wants to identify
 * the longest contiguous run of days that looks financially stable.
 *
 * A run is considered stable if the difference between the highest expense and
 * the lowest expense inside that run is at most limit.
 *
 * Your task is to return the length of the longest contiguous subarray of
 * expenses such that:
 *
 *     max(expenses[l..r]) - min(expenses[l..r]) <= limit
 *
 * This models a realistic monitoring rule: even if expenses fluctuate, the
 * entire window is acceptable as long as the spread between the largest and
 * smallest values stays within the allowed budget drift.
 *
 * You should design an algorithm that works efficiently for large inputs.
 * A brute-force check of every subarray will be too slow.
 *
 * Constraints:
 * - 1 <= expenses.length <= 200000
 * - 0 <= expenses[i] <= 1000000000
 * - 0 <= limit <= 1000000000
 *
 * Example 1:
 * Input: expenses = [18, 21, 20, 19, 24, 22], limit = 3
 * Output: 4
 * Explanation:
 * The longest valid run is [18, 21, 20, 19].
 * Its maximum is 21 and minimum is 18, so the difference is 3.
 * Any longer window exceeds the allowed drift.
 *
 * Example 2:
 * Input: expenses = [7, 7, 7, 10, 8, 9, 6], limit = 2
 * Output: 4
 * Explanation:
 * One valid longest run is [7, 7, 7, 8], with maximum 8 and minimum 7,
 * so the difference is 1.
 *
 * Return only the maximum length of a stable run.
 */

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray such that the difference
     * between the maximum and minimum values inside the subarray is at most limit.
     *
     * This method uses a sliding window together with two monotonic deques:
     * 1. A decreasing deque to track the current window maximum
     * 2. An increasing deque to track the current window minimum
     *
     * The key idea:
     * - Expand the right side of the window one element at a time.
     * - Keep both deques updated so their front elements always represent the
     *   maximum and minimum values of the current window.
     * - If the window becomes invalid (max - min > limit), move the left side
     *   forward until the window becomes valid again.
     * - Track the largest valid window length seen during the process.
     *
     * @param expenses the array of daily expenses
     * @param limit the maximum allowed difference between the largest and smallest
     *              expense in a valid contiguous run
     * @return the maximum length of a contiguous stable run
     *
     * Time complexity: O(n), because each element is added to and removed from
     * the deques at most once.
     * Space complexity: O(n) in the worst case for the deques.
     */
    public int longestSubarray(int[] expenses, int limit) {
        // Deque for maximum values:
        // We store indices, and the values at those indices are kept in decreasing order.
        // That means the front of the deque always points to the largest value
        // currently inside the sliding window.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Deque for minimum values:
        // We store indices, and the values at those indices are kept in increasing order.
        // That means the front of the deque always points to the smallest value
        // currently inside the sliding window.
        Deque<Integer> minDeque = new ArrayDeque<>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int bestLength = 0;

        // Expand the window by moving the right boundary from left to right.
        for (int right = 0; right < expenses.length; right++) {
            // ------------------------------------------------------------
            // STEP 1: Insert expenses[right] into the max deque
            // ------------------------------------------------------------
            // We want maxDeque to remain decreasing by value.
            // So while the last element in the deque has a value smaller than
            // the current value, it can never become the maximum for any future
            // window that includes the current element.
            while (!maxDeque.isEmpty() && expenses[maxDeque.peekLast()] < expenses[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert expenses[right] into the min deque
            // ------------------------------------------------------------
            // We want minDeque to remain increasing by value.
            // So while the last element in the deque has a value larger than
            // the current value, it can never become the minimum for any future
            // window that includes the current element.
            while (!minDeque.isEmpty() && expenses[minDeque.peekLast()] > expenses[right]) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid
            // ------------------------------------------------------------
            // The window is invalid if:
            // current maximum - current minimum > limit
            //
            // maxDeque.peekFirst() gives the index of the current maximum.
            // minDeque.peekFirst() gives the index of the current minimum.
            while ((long) expenses[maxDeque.peekFirst()] - (long) expenses[minDeque.peekFirst()] > limit) {
                // If the leftmost index is exactly the one stored at the front
                // of maxDeque, then that maximum is leaving the window.
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // If the leftmost index is exactly the one stored at the front
                // of minDeque, then that minimum is leaving the window.
                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }

                // Move the left boundary to the right, shrinking the window.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: Update the best valid window length
            // ------------------------------------------------------------
            // At this point, the window [left, right] is guaranteed to be valid.
            int currentLength = right - left + 1;
            if (currentLength > bestLength) {
                bestLength = currentLength;
            }
        }

        return bestLength;
    }

    /**
     * Runs a single demonstration test case and prints the result.
     *
     * @param expenses the input expenses array
     * @param limit the allowed maximum drift
     * @return the computed longest stable run length
     *
     * Time complexity: O(n), delegated to longestSubarray.
     * Space complexity: O(n), delegated to longestSubarray.
     */
    public int runDemo(int[] expenses, int limit) {
        int result = longestSubarray(expenses, limit);
        System.out.println("Expenses: " + Arrays.toString(expenses));
        System.out.println("Limit: " + limit);
        System.out.println("Longest stable run length: " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method to demonstrate the solution using sample inputs from the problem.
     *
     * Verified examples:
     * Example 1:
     * expenses = [18, 21, 20, 19, 24, 22], limit = 3
     * Correct output = 4
     *
     * Example 2:
     * expenses = [7, 7, 7, 10, 8, 9, 6], limit = 2
     * Correct output = 4
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(n) per demonstrated test case.
     * Space complexity: O(n) per demonstrated test case.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample input 1 from the problem statement.
        int[] expenses1 = {18, 21, 20, 19, 24, 22};
        int limit1 = 3;
        int result1 = solution.runDemo(expenses1, limit1);
        System.out.println("Expected: 4, Actual: " + result1);
        System.out.println("Matches expected: " + (result1 == 4));
        System.out.println();

        // Sample input 2 from the problem statement.
        int[] expenses2 = {7, 7, 7, 10, 8, 9, 6};
        int limit2 = 2;
        int result2 = solution.runDemo(expenses2, limit2);
        System.out.println("Expected: 4, Actual: " + result2);
        System.out.println("Matches expected: " + (result2 == 4));
        System.out.println();

        // Additional quick sanity checks.
        int[] expenses3 = {5};
        int limit3 = 0;
        int result3 = solution.runDemo(expenses3, limit3);
        System.out.println("Expected: 1, Actual: " + result3);
        System.out.println("Matches expected: " + (result3 == 1));
        System.out.println();

        int[] expenses4 = {1, 5, 6, 7, 8, 10, 6, 5, 6};
        int limit4 = 4;
        int result4 = solution.runDemo(expenses4, limit4);
        System.out.println("Expected: 5, Actual: " + result4);
        System.out.println("Matches expected: " + (result4 == 5));
    }
}