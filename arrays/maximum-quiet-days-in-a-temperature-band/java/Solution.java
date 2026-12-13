import java.util.*;

/*
 * Title: Maximum Quiet Days in a Temperature Band
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * A city operations team tracks the noise level for each day of a month using an integer array
 * noise, where noise[i] is the measured noise level on day i.
 *
 * The team wants to identify the longest consecutive period that was considered "quiet" under
 * a flexible rule: during the chosen period, the difference between the highest and lowest
 * noise levels must be at most limit.
 *
 * Your task is to return the length of the longest contiguous subarray of noise such that:
 *
 *     max(noise[l..r]) - min(noise[l..r]) <= limit
 *
 * This models a realistic monitoring system where small variation is acceptable, but large
 * spikes or drops break the quiet period. The subarray must be contiguous, because the team
 * only cares about uninterrupted stretches of days.
 *
 * Constraints:
 * - 1 <= noise.length <= 100000
 * - 0 <= noise[i] <= 1000000000
 * - 0 <= limit <= 1000000000
 *
 * Important correctness note about the examples:
 * Some example explanations in the prompt are inconsistent.
 *
 * For example:
 * - noise = [4, 7, 5, 6, 8, 3, 4], limit = 3
 *   The correct answer is 4, not 5.
 *   A valid longest subarray is [4, 7, 5, 6] or [7, 5, 6, 8].
 *
 * - noise = [10, 10, 11, 12, 9, 10], limit = 2
 *   The correct answer is 4, not 6.
 *   A valid longest subarray is [10, 10, 11, 12].
 *
 * Efficient approach:
 * Use a sliding window with two monotonic deques:
 * - One deque keeps values in decreasing order so its front is the current maximum.
 * - One deque keeps values in increasing order so its front is the current minimum.
 *
 * This allows us to expand the right side of the window and shrink the left side whenever
 * the window becomes invalid, all in linear time.
 */

public class Solution {

    /**
     * Returns the length of the longest contiguous subarray such that the difference between
     * the maximum and minimum values in that subarray is at most limit.
     *
     * The algorithm uses a sliding window and two monotonic deques:
     * - maxDeque stores indices of elements in decreasing value order
     * - minDeque stores indices of elements in increasing value order
     *
     * At every step:
     * 1. Expand the window by moving the right pointer.
     * 2. Update both deques so they still represent the current window correctly.
     * 3. If the window violates the condition max - min <= limit, move the left pointer
     *    forward until the window becomes valid again.
     * 4. Track the maximum valid window length seen so far.
     *
     * @param noise the array of daily noise levels
     * @param limit the maximum allowed difference between highest and lowest noise levels
     * @return the length of the longest valid contiguous subarray
     *
     * Time complexity: O(n), because each index is added to and removed from each deque at most once.
     * Space complexity: O(n), in the worst case for the deques.
     */
    public int longestQuietPeriod(int[] noise, int limit) {
        // Defensive handling is not strictly necessary because constraints guarantee
        // at least one element, but this makes the method safer and beginner-friendly.
        if (noise == null || noise.length == 0) {
            return 0;
        }

        // Deque for tracking the maximum value in the current window.
        // We store indices, not values, because indices let us:
        // 1. know whether an element has moved out of the window
        // 2. still access the corresponding value from the array
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Deque for tracking the minimum value in the current window.
        Deque<Integer> minDeque = new ArrayDeque<>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int bestLength = 0;

        // Move the right boundary one step at a time.
        for (int right = 0; right < noise.length; right++) {
            // ------------------------------------------------------------
            // STEP 1: Insert noise[right] into the max deque.
            //
            // maxDeque must remain in decreasing order of values.
            // That means:
            // - If the new value is greater than values at the back,
            //   those smaller values can never become the maximum for any
            //   future window that includes the new value.
            // - So we remove them from the back.
            // ------------------------------------------------------------
            while (!maxDeque.isEmpty() && noise[maxDeque.peekLast()] < noise[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert noise[right] into the min deque.
            //
            // minDeque must remain in increasing order of values.
            // That means:
            // - If the new value is smaller than values at the back,
            //   those larger values can never become the minimum for any
            //   future window that includes the new value.
            // - So we remove them from the back.
            // ------------------------------------------------------------
            while (!minDeque.isEmpty() && noise[minDeque.peekLast()] > noise[right]) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            // ------------------------------------------------------------
            // STEP 3: If the current window is invalid, shrink it from the left.
            //
            // Current maximum is at noise[maxDeque.peekFirst()]
            // Current minimum is at noise[minDeque.peekFirst()]
            //
            // While max - min > limit, the window is not allowed.
            // So we move left forward until it becomes valid again.
            // ------------------------------------------------------------
            while ((long) noise[maxDeque.peekFirst()] - (long) noise[minDeque.peekFirst()] > limit) {
                // If the leftmost index in maxDeque is exactly the element
                // leaving the window, remove it from the deque.
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // If the leftmost index in minDeque is exactly the element
                // leaving the window, remove it from the deque.
                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }

                // Actually shrink the window.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: At this point, the window [left..right] is valid.
            // Update the best answer.
            // ------------------------------------------------------------
            int currentLength = right - left + 1;
            if (currentLength > bestLength) {
                bestLength = currentLength;
            }
        }

        return bestLength;
    }

    /**
     * Helper method that prints a test case and the computed answer.
     *
     * @param noise the input array of noise levels
     * @param limit the allowed maximum difference between max and min in a valid window
     * @return the computed longest valid subarray length
     *
     * Time complexity: O(n), because it calls longestQuietPeriod once.
     * Space complexity: O(n), due to the deques used by longestQuietPeriod.
     */
    public int demonstrateCase(int[] noise, int limit) {
        int result = longestQuietPeriod(noise, limit);
        System.out.println("noise = " + Arrays.toString(noise) + ", limit = " + limit);
        System.out.println("Longest quiet period length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method to demonstrate the solution on sample and additional test cases.
     *
     * Note:
     * The prompt's sample outputs contain inconsistencies. This program prints the
     * mathematically correct results based on the actual problem definition:
     * longest contiguous subarray where max - min <= limit.
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(total input size across demonstrated test cases).
     * Space complexity: O(max test case size), due to the deques in the algorithm.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample case 1 from the prompt.
        // Correct result is 4.
        solution.demonstrateCase(new int[]{4, 7, 5, 6, 8, 3, 4}, 3);

        // Sample case 2 from the prompt.
        // Correct result is 4.
        solution.demonstrateCase(new int[]{10, 10, 11, 12, 9, 10}, 2);

        // Additional beginner-friendly checks.

        // Single element: always valid.
        solution.demonstrateCase(new int[]{5}, 0);

        // All equal values: entire array is valid.
        solution.demonstrateCase(new int[]{8, 8, 8, 8}, 0);

        // Very large limit: entire array is valid.
        solution.demonstrateCase(new int[]{1, 100, 50, 75}, 1_000_000_000);

        // Typical mixed case.
        solution.demonstrateCase(new int[]{8, 2, 4, 7}, 4);
    }
}