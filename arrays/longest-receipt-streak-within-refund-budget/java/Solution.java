import java.util.*;

/*
 * Title: Longest Receipt Streak Within Refund Budget
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an integer array receipts where receipts[i] represents the net dollar impact
 * of the i-th transaction in a chronological checkout log. A positive value means the store
 * earned money from that transaction, while a negative value means the store issued a refund
 * or loss. You are also given an integer refundBudget.
 *
 * Find the length of the longest contiguous streak of transactions such that the total refund
 * amount inside the streak does not exceed refundBudget. The refund amount of a streak is
 * defined as the sum of the absolute values of all negative numbers in that subarray.
 * Positive transactions do not consume any refund budget.
 *
 * For example, for the streak [5, -2, 4, -3], the refund amount is 2 + 3 = 5.
 *
 * Return the maximum possible length of such a contiguous streak.
 *
 * This is an arrays problem focused on identifying a valid window under a running cost
 * constraint. An efficient solution should avoid checking every possible subarray.
 *
 * Constraints:
 * - 1 <= receipts.length <= 100000
 * - -10000 <= receipts[i] <= 10000
 * - 0 <= refundBudget <= 1000000000
 *
 * Example 1:
 * Input: receipts = [4, -2, 3, -1, 2, -3, 5], refundBudget = 3
 * Output: 5
 * Explanation: The longest valid streak is [4, -2, 3, -1, 2]. Its total refund amount is
 * 2 + 1 = 3, which matches the budget. Any longer streak includes the -3 refund and exceeds
 * the budget.
 *
 * Example 2:
 * Input: receipts = [-4, 1, -2, 6, -1, 2], refundBudget = 4
 * Output: 4
 * Explanation: One optimal streak is [1, -2, 6, -1]. The total refund amount is 2 + 1 = 3.
 * The full array is invalid because its refund amount is 4 + 2 + 1 = 7.
 *
 * Notes:
 * - A streak may contain only positive numbers, in which case its refund amount is 0.
 * - If every single negative transaction exceeds the budget and there are no positive-only
 *   longer windows, the answer may still be 1 if a single non-negative transaction exists.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray whose total refund amount
     * (sum of absolute values of negative numbers only) does not exceed refundBudget.
     *
     * The key observation is:
     * - Positive and zero values do not increase the refund cost.
     * - A negative value contributes its absolute value to the refund cost.
     *
     * Because every transaction contributes a non-negative "cost" to the window
     * (either 0 for non-negative numbers or -value for negative numbers),
     * we can use the classic sliding window / two-pointer technique.
     *
     * @param receipts the array of transaction impacts in chronological order
     * @param refundBudget the maximum allowed total refund amount inside a valid streak
     * @return the length of the longest contiguous valid streak
     *
     * Time complexity: O(n), where n is receipts.length, because each index is visited
     * at most twice: once by the right pointer and once by the left pointer.
     * Space complexity: O(1), because only a few variables are used.
     */
    public int longestReceiptStreak(int[] receipts, int refundBudget) {
        // Left boundary of the current sliding window.
        int left = 0;

        // Best answer found so far.
        int maxLength = 0;

        // Running refund cost of the current window [left, right].
        // We use long for extra safety, even though int would also fit under constraints.
        long currentRefundCost = 0L;

        // Expand the window by moving "right" from left to right across the array.
        for (int right = 0; right < receipts.length; right++) {

            // Step 1:
            // Add the refund contribution of receipts[right] into the current window.
            //
            // If the value is negative, it consumes refund budget equal to its absolute value.
            // If the value is zero or positive, it consumes no refund budget.
            currentRefundCost += refundContribution(receipts[right]);

            // Step 2:
            // If the window has become invalid (refund cost too large),
            // shrink it from the left until it becomes valid again.
            //
            // This works because all refund contributions are non-negative.
            // Therefore, moving left forward can only keep or reduce the cost.
            while (currentRefundCost > refundBudget) {
                currentRefundCost -= refundContribution(receipts[left]);
                left++;
            }

            // Step 3:
            // At this point, the window [left, right] is valid.
            // Compute its length and update the best answer.
            int currentLength = right - left + 1;
            if (currentLength > maxLength) {
                maxLength = currentLength;
            }
        }

        return maxLength;
    }

    /**
     * Computes how much refund budget a single transaction consumes.
     *
     * Rules:
     * - Negative value x contributes |x|, which is -x.
     * - Non-negative value contributes 0.
     *
     * @param value one transaction value from the receipts array
     * @return the non-negative refund contribution of this transaction
     *
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public int refundContribution(int value) {
        return value < 0 ? -value : 0;
    }

    /**
     * Utility method to run one demonstration test case and print the result.
     *
     * @param receipts the input receipts array
     * @param refundBudget the allowed refund budget
     * @return the computed longest valid streak length
     *
     * Time complexity: O(n), where n is receipts.length
     * Space complexity: O(1)
     */
    public int demonstrateCase(int[] receipts, int refundBudget) {
        int result = longestReceiptStreak(receipts, refundBudget);
        System.out.println("receipts = " + Arrays.toString(receipts));
        System.out.println("refundBudget = " + refundBudget);
        System.out.println("Longest valid streak length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method demonstrating the solution on the sample inputs and a few extra cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(total input size of demonstrated test cases)
     * Space complexity: O(1) excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the problem statement.
        // Expected output: 5
        int[] receipts1 = {4, -2, 3, -1, 2, -3, 5};
        int budget1 = 3;
        int result1 = solution.demonstrateCase(receipts1, budget1);
        System.out.println("Expected: 5, Actual: " + result1);
        System.out.println();

        // Sample 2 from the problem statement.
        // Expected output: 4
        int[] receipts2 = {-4, 1, -2, 6, -1, 2};
        int budget2 = 4;
        int result2 = solution.demonstrateCase(receipts2, budget2);
        System.out.println("Expected: 4, Actual: " + result2);
        System.out.println();

        // Extra test: all positive values, entire array should be valid.
        int[] receipts3 = {2, 5, 1, 7};
        int budget3 = 0;
        int result3 = solution.demonstrateCase(receipts3, budget3);
        System.out.println("Expected: 4, Actual: " + result3);
        System.out.println();

        // Extra test: negatives too expensive individually, but a non-negative element exists.
        int[] receipts4 = {-5, 0, -6};
        int budget4 = 4;
        int result4 = solution.demonstrateCase(receipts4, budget4);
        System.out.println("Expected: 1, Actual: " + result4);
        System.out.println();

        // Extra test: single element valid negative.
        int[] receipts5 = {-3};
        int budget5 = 3;
        int result5 = solution.demonstrateCase(receipts5, budget5);
        System.out.println("Expected: 1, Actual: " + result5);
    }
}