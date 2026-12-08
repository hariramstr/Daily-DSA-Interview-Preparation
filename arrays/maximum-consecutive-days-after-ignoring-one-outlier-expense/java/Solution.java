/*
Problem Title: Maximum Consecutive Days After Ignoring One Outlier Expense

Problem Description:
You are given an integer array expenses where expenses[i] is the amount spent on day i,
and an integer budget. A finance team wants to analyze the longest consecutive period of
days whose total spending stays within the given budget. However, they are allowed to mark
at most one day inside that period as an outlier and ignore that single day's expense when
computing the total.

Formally, for any contiguous subarray expenses[l..r], define its adjusted cost as the sum
of all values in that subarray minus the maximum value in that subarray, but only if you
choose to ignore one day. You may also choose not to ignore any day, in which case the
adjusted cost is just the normal sum. The goal is to return the maximum length of a
contiguous subarray whose adjusted cost is less than or equal to budget.

This models a realistic reporting rule where one unusually large reimbursement or equipment
purchase may be excluded from a rolling budget check.

Constraints:
- 1 <= expenses.length <= 200000
- 0 <= expenses[i] <= 1000000000
- 0 <= budget <= 100000000000000
- The answer must be computed efficiently for large inputs.

Example 1:
Input: expenses = [4, 2, 10, 3, 1], budget = 8
Output: 4
Explanation: Consider subarray [4, 2, 10, 3]. Its total is 19. If we ignore the outlier
expense 10, the adjusted cost becomes 9, which is still too large. But subarray
[2, 10, 3, 1] has total 16, and ignoring 10 gives 6, which is within budget.
So a valid answer is length 4.

Example 2:
Input: expenses = [7, 1, 2, 9, 2], budget = 5
Output: 3
Explanation: The subarray [1, 2, 9] has total 12, and ignoring 9 leaves 3, so length 3
is valid. No subarray of length 4 can achieve adjusted cost at most 5, even after
ignoring its largest value.
*/

import java.util.*;

public class Solution {

    /**
     * Computes the maximum length of a contiguous subarray whose adjusted cost is at most budget.
     *
     * The adjusted cost of a window is:
     * - either the full sum (if we choose not to ignore any day),
     * - or sum - maximum element (if we ignore one outlier day).
     *
     * Since ignoring one day is optional, the best possible adjusted cost for a fixed window is
     * always sum - max(window), because all values are non-negative. Ignoring the maximum gives
     * the smallest possible cost, and if we do not want to ignore any day, that cost would only
     * be larger or equal. Therefore the condition becomes:
     *
     *     sum(window) - max(window) <= budget
     *
     * We solve this efficiently with a sliding window:
     * - Maintain the current window sum.
     * - Maintain the current window maximum using a monotonic decreasing deque.
     * - Expand the right boundary one step at a time.
     * - While the window is invalid, move the left boundary forward.
     * - Track the largest valid window length.
     *
     * @param expenses the daily expenses array
     * @param budget the maximum allowed adjusted cost
     * @return the maximum valid contiguous subarray length
     * Time complexity: O(n), because each index enters and leaves the deque at most once.
     * Space complexity: O(n) in the worst case for the deque, though typically smaller.
     */
    public int maximumConsecutiveDays(int[] expenses, long budget) {
        int n = expenses.length;

        // This deque will store indices of elements in the current window.
        // We maintain it so that expenses[deque[0]] is always the maximum in the window.
        //
        // The values are kept in decreasing order:
        // - Before adding a new element at index 'right', we remove all smaller-or-equal
        //   elements from the back, because they can never become the maximum while the new
        //   larger element remains in the window.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        long windowSum = 0L;
        int left = 0;
        int best = 0;

        // Expand the window by moving 'right' from left to right across the array.
        for (int right = 0; right < n; right++) {
            // Add the new day's expense into the running sum.
            windowSum += expenses[right];

            // Maintain the deque in decreasing order of values.
            // Any index at the back with value <= current value is no longer useful.
            while (!maxDeque.isEmpty() && expenses[maxDeque.peekLast()] <= expenses[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            // Now the window is [left..right].
            // Its best adjusted cost is:
            //     windowSum - maximumValueInWindow
            //
            // If that exceeds budget, the window is invalid and we must shrink from the left.
            while (left <= right && windowSum - expenses[maxDeque.peekFirst()] > budget) {
                // If the outgoing left index is currently the maximum, remove it from deque.
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // Remove the leftmost expense from the running sum and move left forward.
                windowSum -= expenses[left];
                left++;
            }

            // After shrinking, the window is valid.
            // Update the best answer with its length.
            best = Math.max(best, right - left + 1);
        }

        return best;
    }

    /**
     * Convenience wrapper with the exact same logic, provided as an additional public method
     * to make the solution API beginner-friendly.
     *
     * @param expenses the daily expenses array
     * @param budget the maximum allowed adjusted cost
     * @return the maximum valid contiguous subarray length
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int solve(int[] expenses, long budget) {
        return maximumConsecutiveDays(expenses, budget);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * The printed outputs should be:
     * - Example 1: 4
     * - Example 2: 3
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) across each demonstrated test case
     * Space complexity: O(n) in the worst case per test case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] expenses1 = {4, 2, 10, 3, 1};
        long budget1 = 8L;
        int result1 = solution.maximumConsecutiveDays(expenses1, budget1);
        System.out.println(result1); // Expected: 4

        int[] expenses2 = {7, 1, 2, 9, 2};
        long budget2 = 5L;
        int result2 = solution.maximumConsecutiveDays(expenses2, budget2);
        System.out.println(result2); // Expected: 3

        // Additional quick sanity checks for beginners:
        int[] expenses3 = {5};
        long budget3 = 0L;
        int result3 = solution.maximumConsecutiveDays(expenses3, budget3);
        System.out.println(result3); // Expected: 1 (ignore the only day, adjusted cost = 0)

        int[] expenses4 = {1, 1, 1, 1};
        long budget4 = 2L;
        int result4 = solution.maximumConsecutiveDays(expenses4, budget4);
        System.out.println(result4); // Expected: 3 (sum 3, ignore one 1 => 2)
    }
}