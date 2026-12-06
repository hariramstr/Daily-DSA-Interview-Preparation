import java.util.*;

/*
 * Title: Longest Workout Segment With Bounded Pace Drift
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * You are given an array `pace` where `pace[i]` is the number of seconds per kilometer
 * recorded for the `i`-th minute of a runner's workout. A coach considers a contiguous
 * segment of the workout to be consistent if the difference between the slowest pace and
 * the fastest pace inside that segment is at most `limit` seconds.
 *
 * In other words, for a segment pace[l..r], it is valid if:
 *     max(pace[l..r]) - min(pace[l..r]) <= limit
 *
 * Your task is to return the length of the longest contiguous segment that is consistent.
 *
 * This is a classic sliding window problem where we must efficiently track both the
 * minimum and maximum values in the current window while expanding and shrinking it.
 * A brute-force approach that checks all subarrays would be too slow for the input limits.
 *
 * Constraints:
 * - 1 <= pace.length <= 100000
 * - 1 <= pace[i] <= 1000000000
 * - 0 <= limit <= 1000000000
 *
 * Example 1:
 * Input: pace = [300, 305, 299, 310, 306, 304], limit = 6
 * Output: 3
 *
 * Explanation:
 * [300, 305, 299] is valid because max = 305 and min = 299, so difference = 6.
 * [310, 306, 304] is also valid because max = 310 and min = 304, so difference = 6.
 * Therefore, the longest valid segment length is 3.
 *
 * Example 2:
 * Input: pace = [420, 418, 417, 416, 430, 431, 432], limit = 2
 * Output: 3
 *
 * Explanation:
 * [420, 418, 417, 416] is NOT valid because max = 420 and min = 416, so difference = 4.
 * Valid longest segments include [418, 417, 416] and [430, 431, 432], both of length 3.
 * Therefore, the correct answer is 3.
 */

public class Solution {

    /**
     * Returns the length of the longest contiguous segment such that the difference
     * between the maximum and minimum pace values in that segment is at most {@code limit}.
     *
     * This method uses a sliding window together with two monotonic deques:
     * - One deque keeps values in decreasing order so its front is always the maximum.
     * - One deque keeps values in increasing order so its front is always the minimum.
     *
     * As we expand the right side of the window, we insert the new value into both deques
     * while preserving their monotonic properties. If the window becomes invalid
     * (max - min > limit), we move the left side forward until the window becomes valid again.
     *
     * @param pace the array of pace values, where pace[i] is the pace recorded at minute i
     * @param limit the maximum allowed difference between the slowest and fastest pace
     *              inside a valid segment
     * @return the maximum length of a contiguous valid segment
     *
     * Time complexity: O(n), because each element is added to and removed from each deque at most once.
     * Space complexity: O(n), in the worst case for the deques.
     */
    public int longestConsistentSegment(int[] pace, int limit) {
        // Deque for tracking the maximum values in the current window.
        // We store indices, not values, because indices help us determine
        // whether an element has moved out of the sliding window.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Deque for tracking the minimum values in the current window.
        // Again, we store indices for efficient window maintenance.
        Deque<Integer> minDeque = new ArrayDeque<>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int bestLength = 0;

        // Expand the window by moving the right boundary from left to right.
        for (int right = 0; right < pace.length; right++) {
            // ------------------------------------------------------------
            // STEP 1: Insert pace[right] into the max deque.
            //
            // We want maxDeque to be monotonic decreasing by value:
            // pace[maxDeque[0]] >= pace[maxDeque[1]] >= ...
            //
            // If the new value is greater than values at the back,
            // those smaller values can never become the maximum for any
            // future window that includes the new value, so we remove them.
            // ------------------------------------------------------------
            while (!maxDeque.isEmpty() && pace[maxDeque.peekLast()] < pace[right]) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert pace[right] into the min deque.
            //
            // We want minDeque to be monotonic increasing by value:
            // pace[minDeque[0]] <= pace[minDeque[1]] <= ...
            //
            // If the new value is smaller than values at the back,
            // those larger values can never become the minimum for any
            // future window that includes the new value, so we remove them.
            // ------------------------------------------------------------
            while (!minDeque.isEmpty() && pace[minDeque.peekLast()] > pace[right]) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid.
            //
            // The current maximum is at the front of maxDeque.
            // The current minimum is at the front of minDeque.
            //
            // If max - min > limit, the window violates the condition,
            // so we must move left forward until it becomes valid again.
            // ------------------------------------------------------------
            while ((long) pace[maxDeque.peekFirst()] - (long) pace[minDeque.peekFirst()] > limit) {
                // If the leftmost index is exactly the one at the front of maxDeque,
                // it is leaving the window, so remove it from maxDeque.
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // If the leftmost index is exactly the one at the front of minDeque,
                // it is leaving the window, so remove it from minDeque.
                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }

                // Move the left boundary rightward to shrink the window.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: At this point, the window [left..right] is valid.
            // Update the best answer using its length.
            // ------------------------------------------------------------
            int currentLength = right - left + 1;
            bestLength = Math.max(bestLength, currentLength);
        }

        return bestLength;
    }

    /**
     * A convenience wrapper matching a common interview-style method name.
     *
     * @param pace the array of pace values
     * @param limit the maximum allowed difference between max and min in a valid segment
     * @return the length of the longest valid contiguous segment
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int longestSubarray(int[] pace, int limit) {
        return longestConsistentSegment(pace, limit);
    }

    /**
     * Demonstrates the algorithm on the sample inputs from the problem statement
     * and prints the results.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) per demonstration call
     * Space complexity: O(n) per demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] pace1 = {300, 305, 299, 310, 306, 304};
        int limit1 = 6;
        int result1 = solution.longestConsistentSegment(pace1, limit1);
        System.out.println("Example 1 result: " + result1);
        System.out.println("Expected: 3");

        int[] pace2 = {420, 418, 417, 416, 430, 431, 432};
        int limit2 = 2;
        int result2 = solution.longestConsistentSegment(pace2, limit2);
        System.out.println("Example 2 result: " + result2);
        System.out.println("Expected: 3");

        int[] extra1 = {5};
        int extraLimit1 = 0;
        System.out.println("Extra test 1 result: " + solution.longestConsistentSegment(extra1, extraLimit1));
        System.out.println("Expected: 1");

        int[] extra2 = {8, 8, 8, 8};
        int extraLimit2 = 0;
        System.out.println("Extra test 2 result: " + solution.longestConsistentSegment(extra2, extraLimit2));
        System.out.println("Expected: 4");

        int[] extra3 = {1, 10, 1, 10, 1};
        int extraLimit3 = 0;
        System.out.println("Extra test 3 result: " + solution.longestConsistentSegment(extra3, extraLimit3));
        System.out.println("Expected: 1");
    }
}