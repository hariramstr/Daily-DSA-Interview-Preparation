import java.util.*;

/*
 * Title: Longest Snack Cart Run Within Protein Range
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * A campus cafeteria records the protein grams of each snack placed on a moving cart
 * throughout the day. You are given an integer array proteins where proteins[i] is the
 * protein content of the i-th snack in order. The nutrition team wants to analyze the
 * longest contiguous run of snacks such that the difference between the highest protein
 * value and the lowest protein value in that run is at most limit.
 *
 * Return the length of the longest contiguous subarray satisfying this rule.
 *
 * A contiguous run means you must choose snacks that appear next to each other in the
 * original array. The selected run can contain duplicate values. If the array has only
 * one element, the answer is 1.
 *
 * Your solution should be efficient enough for large inputs, so approaches that check
 * every possible subarray will likely be too slow.
 *
 * Constraints:
 * - 1 <= proteins.length <= 100000
 * - 0 <= proteins[i] <= 1000000000
 * - 0 <= limit <= 1000000000
 *
 * Example 1:
 * Input: proteins = [8, 5, 6, 7, 9], limit = 3
 * Output: 4
 * Explanation: The subarray [5, 6, 7, 9] has max = 9 and min = 5, so its range is 4,
 * which is too large. But [8, 5, 6, 7] has max = 8 and min = 5, range = 3, so it is
 * valid with length 4. No longer valid subarray exists.
 *
 * Example 2:
 * Input: proteins = [4, 4, 4, 10, 6, 7, 8], limit = 2
 * Output: 3
 * Explanation: The subarray [4, 4, 4] is valid with range 0 and length 3. Later,
 * [6, 7, 8] is also valid with range 2 and length 3. Any subarray of length 4 includes
 * values whose difference exceeds 2.
 *
 * Your task is to compute the maximum possible length of such a contiguous run.
 */

public class Solution {

    /**
     * Computes the length of the longest contiguous subarray such that
     * max value - min value <= limit.
     *
     * This method uses a sliding window together with two monotonic deques:
     * 1. One deque keeps values in decreasing order so its front is always the maximum.
     * 2. One deque keeps values in increasing order so its front is always the minimum.
     *
     * As we expand the right end of the window, we insert the new value into both deques
     * while preserving their monotonic order. If the window becomes invalid
     * (current max - current min > limit), we move the left end forward until the window
     * becomes valid again.
     *
     * @param proteins the array of protein values for snacks in their original order
     * @param limit the maximum allowed difference between the highest and lowest values
     *              inside a valid contiguous run
     * @return the maximum length of any contiguous subarray whose max-min is at most limit
     *
     * Time complexity: O(n), because each element is added to and removed from each deque
     * at most once.
     * Space complexity: O(n) in the worst case for the deques.
     */
    public int longestSubarray(int[] proteins, int limit) {
        // Deque for tracking possible maximum values in the current window.
        // We maintain it in decreasing order:
        // front = largest value currently in the window.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Deque for tracking possible minimum values in the current window.
        // We maintain it in increasing order:
        // front = smallest value currently in the window.
        Deque<Integer> minDeque = new ArrayDeque<>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best valid window length found so far.
        int best = 0;

        // Expand the window by moving "right" from left to right across the array.
        for (int right = 0; right < proteins.length; right++) {
            int current = proteins[right];

            // ------------------------------------------------------------
            // STEP 1: Insert current value into maxDeque.
            // ------------------------------------------------------------
            // We want maxDeque to stay in decreasing order.
            // So while the last element is smaller than the current value,
            // it can never become the maximum for any future window that also
            // contains "current", because "current" is newer and larger.
            while (!maxDeque.isEmpty() && maxDeque.peekLast() < current) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(current);

            // ------------------------------------------------------------
            // STEP 2: Insert current value into minDeque.
            // ------------------------------------------------------------
            // We want minDeque to stay in increasing order.
            // So while the last element is larger than the current value,
            // it can never become the minimum for any future window that also
            // contains "current", because "current" is newer and smaller.
            while (!minDeque.isEmpty() && minDeque.peekLast() > current) {
                minDeque.pollLast();
            }
            minDeque.offerLast(current);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid.
            // ------------------------------------------------------------
            // The current window is [left, right].
            // It is invalid if:
            // current maximum - current minimum > limit
            //
            // maxDeque.peekFirst() gives the maximum in the window.
            // minDeque.peekFirst() gives the minimum in the window.
            while (!maxDeque.isEmpty() && !minDeque.isEmpty()
                    && (long) maxDeque.peekFirst() - (long) minDeque.peekFirst() > limit) {

                int outgoing = proteins[left];

                // If the outgoing value is exactly the current maximum
                // stored at the front of maxDeque, remove it because it is
                // leaving the window.
                if (outgoing == maxDeque.peekFirst()) {
                    maxDeque.pollFirst();
                }

                // If the outgoing value is exactly the current minimum
                // stored at the front of minDeque, remove it because it is
                // leaving the window.
                if (outgoing == minDeque.peekFirst()) {
                    minDeque.pollFirst();
                }

                // Move left boundary forward to shrink the window.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: At this point, the window [left, right] is valid.
            // Update the best answer.
            // ------------------------------------------------------------
            int windowLength = right - left + 1;
            if (windowLength > best) {
                best = windowLength;
            }
        }

        return best;
    }

    /**
     * Convenience wrapper using the exact problem wording variable names.
     *
     * @param proteins the protein values of snacks on the cart
     * @param limit the allowed maximum difference between highest and lowest values
     * @return the length of the longest valid contiguous run
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int longestSnackCartRunWithinProteinRange(int[] proteins, int limit) {
        return longestSubarray(proteins, limit);
    }

    /**
     * Prints an integer array in a beginner-friendly format.
     *
     * @param arr the array to print
     * @return a string representation of the array
     *
     * Time complexity: O(n)
     * Space complexity: O(n) due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and prints the results.
     *
     * It also includes the expected outputs so it is easy to verify correctness.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) across the demonstrated test cases
     * Space complexity: O(n) in the worst case for the deques used by the algorithm
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        int[] proteins1 = {8, 5, 6, 7, 9};
        int limit1 = 3;
        int result1 = solution.longestSnackCartRunWithinProteinRange(proteins1, limit1);

        System.out.println("Sample 1");
        System.out.println("proteins = " + solution.arrayToString(proteins1));
        System.out.println("limit = " + limit1);
        System.out.println("Expected = 4");
        System.out.println("Actual = " + result1);
        System.out.println();

        // Sample 2
        int[] proteins2 = {4, 4, 4, 10, 6, 7, 8};
        int limit2 = 2;
        int result2 = solution.longestSnackCartRunWithinProteinRange(proteins2, limit2);

        System.out.println("Sample 2");
        System.out.println("proteins = " + solution.arrayToString(proteins2));
        System.out.println("limit = " + limit2);
        System.out.println("Expected = 3");
        System.out.println("Actual = " + result2);
        System.out.println();

        // Additional quick sanity check: single element array
        int[] proteins3 = {42};
        int limit3 = 0;
        int result3 = solution.longestSnackCartRunWithinProteinRange(proteins3, limit3);

        System.out.println("Additional Test");
        System.out.println("proteins = " + solution.arrayToString(proteins3));
        System.out.println("limit = " + limit3);
        System.out.println("Expected = 1");
        System.out.println("Actual = " + result3);
    }
}