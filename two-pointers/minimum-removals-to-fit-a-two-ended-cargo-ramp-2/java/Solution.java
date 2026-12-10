import java.util.*;

/*
Problem Title: Minimum Removals to Fit a Two-Ended Cargo Ramp

Problem Description:
A loading team needs to place a contiguous block of cargo containers onto a special ramp.
The ramp can be adjusted only at its two ends: one support sets the minimum allowed
container height and the other sets the maximum allowed container height. For safety,
the tallest and shortest containers in the chosen block must differ by at most limit.

You are given an integer array heights, where heights[i] is the height of the i-th
container in a fixed loading order. You may remove containers only from the left end
or the right end of the array, one at a time, until the remaining containers form a
contiguous block. Your task is to return the minimum total number of removals needed
so that in the remaining block:

max(remaining) - min(remaining) <= limit

If the original array already satisfies the condition, the answer is 0.
If only one container remains, it is always valid.

This is not the same as choosing any subsequence: the remaining containers must stay
contiguous after trimming from the two ends only. A correct solution is expected to
handle very large inputs efficiently.

Constraints:
- 1 <= heights.length <= 200000
- 0 <= heights[i] <= 1000000000
- 0 <= limit <= 1000000000

Example 1:
Input: heights = [8, 1, 4, 7, 6], limit = 3
Output: 2
Explanation: Remove 8 from the left and 1 from the left. The remaining block is
[4, 7, 6], where max - min = 7 - 4 = 3, so it is valid. No solution with only
1 removal exists.

Example 2:
Input: heights = [10, 3, 5, 6, 12, 8, 9], limit = 4
Output: 3
Explanation: A valid optimal trimming is removing 10 from the left, then 3 from the
left, then 12 from the right, leaving [5, 6, 8, 9], where max - min = 9 - 5 = 4.
Thus the minimum number of removals is 3.
*/

public class Solution {

    /**
     * Computes the minimum number of removals from the left and/or right ends
     * so that the remaining contiguous block satisfies:
     * max(block) - min(block) <= limit.
     *
     * Core idea:
     * Removing only from the two ends means the final remaining containers must form
     * some contiguous subarray of the original array. Therefore:
     *
     * minimum removals = total length - maximum length of a valid contiguous subarray
     *
     * So the problem becomes:
     * Find the longest contiguous subarray whose max - min <= limit.
     *
     * We solve that efficiently using a sliding window plus two monotonic deques:
     * - one deque stores indices in increasing value order, so its front is the minimum
     * - one deque stores indices in decreasing value order, so its front is the maximum
     *
     * As we expand the right end of the window:
     * - we insert the new element into both deques while preserving monotonic order
     * - if the window becomes invalid, we move the left end rightward until valid again
     * - throughout the process, we track the longest valid window length
     *
     * @param heights the array of container heights in fixed order
     * @param limit the maximum allowed difference between tallest and shortest container
     *              in the remaining contiguous block
     * @return the minimum number of removals needed from the two ends
     *
     * Time complexity: O(n), where n is heights.length, because each index is added
     * and removed from each deque at most once.
     * Space complexity: O(n) in the worst case for the deques.
     */
    public int minimumRemovals(int[] heights, int limit) {
        int n = heights.length;

        // Deque for candidate minimum values in the current window.
        // It stores indices, and the values at those indices are kept in non-decreasing order.
        // Therefore, the front always points to the smallest value in the window.
        Deque<Integer> minDeque = new ArrayDeque<>();

        // Deque for candidate maximum values in the current window.
        // It stores indices, and the values at those indices are kept in non-increasing order.
        // Therefore, the front always points to the largest value in the window.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best (maximum) valid window length found so far.
        int longestValidLength = 0;

        // Expand the window one element at a time using 'right'.
        for (int right = 0; right < n; right++) {
            int currentValue = heights[right];

            // -----------------------------
            // Step 1: Insert current index into minDeque
            // -----------------------------
            // We want minDeque values to remain non-decreasing.
            // If the last value is greater than the current value, it can never become
            // the minimum while the current value is still in the window, so we remove it.
            while (!minDeque.isEmpty() && heights[minDeque.peekLast()] > currentValue) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            // -----------------------------
            // Step 2: Insert current index into maxDeque
            // -----------------------------
            // We want maxDeque values to remain non-increasing.
            // If the last value is smaller than the current value, it can never become
            // the maximum while the current value is still in the window, so we remove it.
            while (!maxDeque.isEmpty() && heights[maxDeque.peekLast()] < currentValue) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            // -----------------------------
            // Step 3: Shrink window from the left until it becomes valid
            // -----------------------------
            // The current window is [left, right].
            // It is invalid if max - min > limit.
            //
            // Since heights values can be large, cast to long before subtraction
            // to avoid any accidental overflow in more general settings.
            while ((long) heights[maxDeque.peekFirst()] - heights[minDeque.peekFirst()] > limit) {
                // If the outgoing left index is currently the minimum, remove it from minDeque.
                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }

                // If the outgoing left index is currently the maximum, remove it from maxDeque.
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // Move the left boundary rightward by one position.
                left++;
            }

            // -----------------------------
            // Step 4: Update the best valid window length
            // -----------------------------
            // At this point, [left, right] is guaranteed valid.
            int currentWindowLength = right - left + 1;
            if (currentWindowLength > longestValidLength) {
                longestValidLength = currentWindowLength;
            }
        }

        // If the longest valid contiguous block has length L,
        // then we remove everything outside it:
        // removals = n - L
        return n - longestValidLength;
    }

    /**
     * A helper method that returns the length of the longest contiguous subarray
     * whose maximum and minimum differ by at most limit.
     *
     * This method is not strictly necessary for solving the problem, but it is useful
     * for clarity, testing, and educational purposes.
     *
     * @param heights the array of container heights
     * @param limit the maximum allowed difference between max and min in a valid window
     * @return the maximum length of any valid contiguous subarray
     *
     * Time complexity: O(n), where n is heights.length.
     * Space complexity: O(n) in the worst case.
     */
    public int longestValidBlockLength(int[] heights, int limit) {
        int n = heights.length;
        Deque<Integer> minDeque = new ArrayDeque<>();
        Deque<Integer> maxDeque = new ArrayDeque<>();
        int left = 0;
        int best = 0;

        for (int right = 0; right < n; right++) {
            while (!minDeque.isEmpty() && heights[minDeque.peekLast()] > heights[right]) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            while (!maxDeque.isEmpty() && heights[maxDeque.peekLast()] < heights[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            while ((long) heights[maxDeque.peekFirst()] - heights[minDeque.peekFirst()] > limit) {
                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }
                left++;
            }

            best = Math.max(best, right - left + 1);
        }

        return best;
    }

    /**
     * Utility method to print an integer array in a beginner-friendly format.
     *
     * @param arr the array to convert to a string
     * @return a string representation such as [1, 2, 3]
     *
     * Time complexity: O(n), where n is arr.length.
     * Space complexity: O(n), due to string construction.
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and prints the results.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(1) for the fixed demo cases shown here, excluding the
     * complexity of the called algorithm on each sample.
     * Space complexity: O(1), excluding the algorithm's internal data structures.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        int[] heights1 = {8, 1, 4, 7, 6};
        int limit1 = 3;
        int result1 = solution.minimumRemovals(heights1, limit1);
        System.out.println("Sample 1:");
        System.out.println("heights = " + solution.arrayToString(heights1));
        System.out.println("limit = " + limit1);
        System.out.println("Minimum removals = " + result1);
        System.out.println("Expected = 2");
        System.out.println();

        // Sample 2
        int[] heights2 = {10, 3, 5, 6, 12, 8, 9};
        int limit2 = 4;
        int result2 = solution.minimumRemovals(heights2, limit2);
        System.out.println("Sample 2:");
        System.out.println("heights = " + solution.arrayToString(heights2));
        System.out.println("limit = " + limit2);
        System.out.println("Minimum removals = " + result2);
        System.out.println("Expected = 3");
        System.out.println();

        // Additional quick sanity checks
        int[] heights3 = {5};
        int limit3 = 0;
        System.out.println("Additional Test 1:");
        System.out.println("heights = " + solution.arrayToString(heights3));
        System.out.println("limit = " + limit3);
        System.out.println("Minimum removals = " + solution.minimumRemovals(heights3, limit3));
        System.out.println("Expected = 0");
        System.out.println();

        int[] heights4 = {1, 2, 3, 4};
        int limit4 = 10;
        System.out.println("Additional Test 2:");
        System.out.println("heights = " + solution.arrayToString(heights4));
        System.out.println("limit = " + limit4);
        System.out.println("Minimum removals = " + solution.minimumRemovals(heights4, limit4));
        System.out.println("Expected = 0");
        System.out.println();

        int[] heights5 = {1, 10, 1};
        int limit5 = 0;
        System.out.println("Additional Test 3:");
        System.out.println("heights = " + solution.arrayToString(heights5));
        System.out.println("limit = " + limit5);
        System.out.println("Minimum removals = " + solution.minimumRemovals(heights5, limit5));
        System.out.println("Expected = 1");
    }
}