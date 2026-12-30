import java.util.*;

/*
 * Title: Longest Transit Log With Limited Line Repeats
 * Difficulty: Hard
 * Topic: Sliding Window
 *
 * Problem Description:
 * A city transit team stores a passenger's travel history as an array `lines`,
 * where `lines[i]` is the transit line ID used for the `i`-th ride in chronological order.
 * To detect suspicious pass sharing, the team wants to find the longest contiguous block
 * of rides that looks "diverse enough". A block is considered valid if no single line ID
 * appears more than `limit` times inside that block.
 *
 * Your task is to return the length of the longest contiguous subarray of `lines` such that,
 * for every distinct line ID in the chosen window, its frequency is at most `limit`.
 *
 * This is harder than simply counting distinct values: a valid window may contain many repeated
 * line IDs, but each individual line must stay within the allowed cap. The input can be very large,
 * so solutions that check all subarrays will time out.
 *
 * Return `0` if `lines` is empty.
 *
 * Constraints:
 * - 0 <= lines.length <= 2 * 10^5
 * - 1 <= lines[i] <= 10^9
 * - 1 <= limit <= lines.length + 1
 * - The answer must be computed in better than O(n^2) time.
 *
 * Example 1:
 * Input: lines = [5,1,5,2,5,1,2,2], limit = 2
 * Output: 5
 * Explanation:
 * One longest valid window is [1,5,2,5,1].
 * In this window, line 1 appears 2 times, line 5 appears 2 times, and line 2 appears 1 time.
 * Any longer window would force some line to appear more than 2 times.
 *
 * Example 2:
 * Input: lines = [7,7,7,8,8,9,7,8], limit = 1
 * Output: 3
 * Explanation:
 * With limit = 1, every line ID may appear at most once in the window.
 * A longest valid window is [7,8,9] or [9,7,8], both of length 3.
 */

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray such that
     * every distinct value appears at most {@code limit} times.
     *
     * This method uses the classic sliding window technique:
     * - Expand the right boundary one element at a time.
     * - Track frequencies of values inside the current window.
     * - If the newly added value makes the window invalid, move the left boundary
     *   rightward until the window becomes valid again.
     * - Record the maximum valid window length seen so far.
     *
     * Why this works:
     * - At any moment, the window [left, right] is maintained so that it is valid.
     * - Each index enters the window once and leaves the window once.
     * - Therefore, the total work is linear.
     *
     * @param lines the array of transit line IDs in chronological order
     * @param limit the maximum allowed frequency for any single line ID inside a valid window
     * @return the length of the longest valid contiguous subarray; returns 0 if the array is empty
     *
     * Time complexity: O(n), where n is lines.length, because each pointer moves at most n times.
     * Space complexity: O(k), where k is the number of distinct line IDs currently tracked in the map,
     * and in the worst case O(n).
     */
    public int longestTransitLogWithLimitedRepeats(int[] lines, int limit) {
        // If the input array is empty, there is no subarray at all.
        // The problem explicitly asks us to return 0 in this case.
        if (lines == null || lines.length == 0) {
            return 0;
        }

        // This map stores:
        // key   -> a line ID
        // value -> how many times that line ID currently appears in the sliding window
        Map<Integer, Integer> frequency = new HashMap<>();

        // left marks the start of the current sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // We expand the window by moving right from 0 to n - 1.
        for (int right = 0; right < lines.length; right++) {
            int currentLine = lines[right];

            // Step 1: include lines[right] in the window.
            // Increase its frequency in the map.
            frequency.put(currentLine, frequency.getOrDefault(currentLine, 0) + 1);

            // Step 2: if adding this element caused its frequency to exceed the limit,
            // then the window is invalid.
            //
            // Important observation:
            // Before adding currentLine, the window was valid.
            // After adding it, only currentLine can possibly violate the rule,
            // because no other frequency changed.
            //
            // So we only need to shrink while frequency.get(currentLine) > limit.
            while (frequency.get(currentLine) > limit) {
                int leftLine = lines[left];

                // Remove one occurrence of the value at the left boundary
                // because we are about to move left forward.
                frequency.put(leftLine, frequency.get(leftLine) - 1);

                // Optional cleanup:
                // if a count becomes 0, remove it from the map.
                // This is not required for correctness, but keeps the map cleaner.
                if (frequency.get(leftLine) == 0) {
                    frequency.remove(leftLine);
                }

                // Move the left boundary rightward by one position.
                left++;
            }

            // Step 3: now the window [left, right] is valid again.
            // Compute its length and update the best answer if needed.
            int currentWindowLength = right - left + 1;
            best = Math.max(best, currentWindowLength);
        }

        return best;
    }

    /**
     * A second public method name that may feel more generic for interview use.
     * It delegates to the main implementation above.
     *
     * @param lines the array of transit line IDs
     * @param limit the maximum allowed frequency of any value in a valid window
     * @return the maximum length of a valid contiguous subarray
     *
     * Time complexity: O(n), where n is lines.length.
     * Space complexity: O(n) in the worst case due to the frequency map.
     */
    public int maxSubarrayLength(int[] lines, int limit) {
        return longestTransitLogWithLimitedRepeats(lines, limit);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * It prints:
     * - the input array
     * - the limit
     * - the computed answer
     * - the expected answer for easy verification
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) across each demonstration call.
     * Space complexity: O(n) in the worst case for the frequency map used by the algorithm.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        int[] lines1 = {5, 1, 5, 2, 5, 1, 2, 2};
        int limit1 = 2;
        int result1 = solution.longestTransitLogWithLimitedRepeats(lines1, limit1);
        System.out.println("Sample 1:");
        System.out.println("lines = " + Arrays.toString(lines1));
        System.out.println("limit = " + limit1);
        System.out.println("Output = " + result1);
        System.out.println("Expected = 5");
        System.out.println();

        // Sample 2
        int[] lines2 = {7, 7, 7, 8, 8, 9, 7, 8};
        int limit2 = 1;
        int result2 = solution.longestTransitLogWithLimitedRepeats(lines2, limit2);
        System.out.println("Sample 2:");
        System.out.println("lines = " + Arrays.toString(lines2));
        System.out.println("limit = " + limit2);
        System.out.println("Output = " + result2);
        System.out.println("Expected = 3");
        System.out.println();

        // Extra edge case: empty array
        int[] lines3 = {};
        int limit3 = 1;
        int result3 = solution.longestTransitLogWithLimitedRepeats(lines3, limit3);
        System.out.println("Edge Case:");
        System.out.println("lines = " + Arrays.toString(lines3));
        System.out.println("limit = " + limit3);
        System.out.println("Output = " + result3);
        System.out.println("Expected = 0");
    }
}