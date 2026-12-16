import java.util.*;

/*
 * Title: Maximum Archived Logs Within Cooling Budget
 * Difficulty: Hard
 * Topic: Two Pointers
 *
 * Problem Description:
 * A data center archives logs in chronological order. The i-th log produces heat heat[i]
 * when compressed. To avoid overheating, the archive system may only process a contiguous
 * block of logs if the total cooling cost of that block does not exceed a given budget B.
 *
 * For any chosen contiguous block heat[l..r], define its cooling cost as:
 *
 *     (r - l + 1) * max(heat[l..r]) + sum(heat[l..r])
 *
 * In other words, the system pays a baseline cooling charge equal to the block length
 * multiplied by the maximum heat inside the block, plus the sum of all heat values in
 * the block.
 *
 * Your task is to return the maximum number of consecutive logs that can be archived
 * without exceeding the cooling budget B.
 *
 * Constraints:
 * - 1 <= heat.length <= 200000
 * - 1 <= heat[i] <= 10^9
 * - 1 <= B <= 10^18
 * - The answer must be computed in better than O(n^2) time.
 *
 * Example 1:
 * Input: heat = [3, 1, 4, 2], B = 16
 * Output: 2
 * Explanation:
 * - [3,1] has cost 2 * 3 + (3+1) = 10
 * - [1,4] has cost 2 * 4 + (1+4) = 13
 * - [4,2] has cost 2 * 4 + (4+2) = 14
 * Any block of length 3 exceeds the budget, so the answer is 2.
 *
 * Example 2:
 * Input: heat = [5, 5, 5], B = 20
 * Output: 2
 * Explanation:
 * - Length 2 block cost = 2 * 5 + 10 = 20, valid
 * - Length 3 block cost = 3 * 5 + 15 = 30, invalid
 *
 * Core idea:
 * Use a sliding window with two pointers:
 * - Maintain the sum of the current window
 * - Maintain the maximum of the current window efficiently using a monotonic deque
 *
 * This allows each element to be added and removed at most once, giving O(n) time.
 */
public class Solution {

    /**
     * Returns the maximum length of a contiguous subarray whose cooling cost is at most the given budget.
     *
     * The cooling cost of a window [l..r] is:
     *     windowLength * max(window) + sum(window)
     *
     * We solve this using a classic sliding window / two-pointers technique:
     * 1. Expand the right boundary one element at a time.
     * 2. Keep track of:
     *    - the running sum of the window
     *    - the maximum value in the window using a decreasing deque
     * 3. If the current window cost exceeds the budget, move the left boundary rightward
     *    until the window becomes valid again.
     * 4. Record the largest valid window size seen.
     *
     * Why a deque?
     * - We need the maximum value in the current window quickly.
     * - A monotonic decreasing deque stores indices whose values are in decreasing order.
     * - The front of the deque always holds the index of the maximum element in the window.
     *
     * @param heat the array of heat values for logs
     * @param budget the maximum allowed cooling cost
     * @return the maximum size of a contiguous subarray with cooling cost <= budget
     *
     * Time complexity: O(n), where n is heat.length, because each index is inserted
     * and removed from the deque at most once.
     * Space complexity: O(n) in the worst case for the deque.
     */
    public int maximumArchivedLogs(int[] heat, long budget) {
        int n = heat.length;

        // This deque will store indices of elements in decreasing order of heat value.
        // Example:
        // If current window values are [7, 3, 5], the deque will be adjusted so that
        // the largest value's index stays at the front.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Running sum of the current sliding window.
        long windowSum = 0L;

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int best = 0;

        // Expand the window by moving "right" from 0 to n - 1.
        for (int right = 0; right < n; right++) {
            // Add the new element to the running sum because it is now part of the window.
            windowSum += heat[right];

            // Maintain the deque in decreasing order of heat values.
            // While the new value is greater than or equal to the values at the back,
            // those smaller/equal values can never become the maximum for any future window
            // that includes the new element, so we remove them.
            while (!maxDeque.isEmpty() && heat[maxDeque.peekLast()] <= heat[right]) {
                maxDeque.pollLast();
            }

            // Add the current index to the back of the deque.
            maxDeque.offerLast(right);

            // Now the window is [left..right].
            // If its cost is too large, we must shrink from the left until it becomes valid.
            while (left <= right && coolingCost(windowSum, heat[maxDeque.peekFirst()], right - left + 1) > budget) {
                // Before moving left forward, remove heat[left] from the running sum
                // because it will leave the window.
                windowSum -= heat[left];

                // If the outgoing index is currently the maximum (front of deque),
                // remove it from the deque as well.
                if (!maxDeque.isEmpty() && maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // Shrink the window from the left.
                left++;
            }

            // At this point, the window [left..right] is valid.
            // Update the best answer with its length.
            best = Math.max(best, right - left + 1);
        }

        return best;
    }

    /**
     * Computes the cooling cost for a window.
     *
     * Formula:
     *     length * maxValue + sum
     *
     * All arithmetic is done using long because:
     * - heat[i] can be up to 1e9
     * - length can be up to 2e5
     * - sum can be large
     * - budget can be up to 1e18
     *
     * @param sum the sum of all values in the current window
     * @param maxValue the maximum value in the current window
     * @param length the number of elements in the current window
     * @return the cooling cost of the window
     *
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public long coolingCost(long sum, int maxValue, int length) {
        return (long) length * maxValue + sum;
    }

    /**
     * Helper method to run one demonstration case and print the result.
     *
     * @param heat the input heat array
     * @param budget the budget limit
     * @return the computed maximum valid contiguous length
     *
     * Time complexity: O(n), delegated to maximumArchivedLogs
     * Space complexity: O(n), delegated to maximumArchivedLogs
     */
    public int runDemo(int[] heat, long budget) {
        int result = maximumArchivedLogs(heat, budget);
        System.out.println("heat = " + Arrays.toString(heat));
        System.out.println("B = " + budget);
        System.out.println("Maximum archived logs = " + result);
        System.out.println();
        return result;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * - Example 1: 2
     * - Example 2: 2
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(total input size of demo cases)
     * Space complexity: O(n) for the largest demo case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        // heat = [3, 1, 4, 2], B = 16
        // Valid length-2 windows:
        // [3,1] -> 2*3 + 4 = 10
        // [1,4] -> 2*4 + 5 = 13
        // [4,2] -> 2*4 + 6 = 14
        // Any length-3 window exceeds 16, so answer is 2.
        solution.runDemo(new int[]{3, 1, 4, 2}, 16L);

        // Example 2
        // heat = [5, 5, 5], B = 20
        // Length 2 -> 2*5 + 10 = 20, valid
        // Length 3 -> 3*5 + 15 = 30, invalid
        // Answer is 2.
        solution.runDemo(new int[]{5, 5, 5}, 20L);
    }
}