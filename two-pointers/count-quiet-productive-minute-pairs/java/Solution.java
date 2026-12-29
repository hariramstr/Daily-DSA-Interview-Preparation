import java.util.*;

/*
 * Title: Count Quiet Productive Minute Pairs
 * Difficulty: Easy
 * Topic: Two Pointers
 *
 * Problem Description:
 * You are given a sorted integer array minutes, where minutes[i] represents the number of tasks
 * completed by an employee during minute i of a work session. Because the array is sorted in
 * non-decreasing order, nearby values represent similar productivity levels.
 *
 * Your goal is to count how many pairs of different minutes (i, j) with i < j are considered
 * quiet productive pairs. A pair is quiet productive if the difference between the two task counts
 * is less than or equal to a given integer limit.
 *
 * Return the total number of valid pairs.
 *
 * This problem is designed to be solved efficiently using the two pointers technique. A brute-force
 * solution that checks every pair will be too slow for large inputs. Since the array is already
 * sorted, you can maintain a sliding range of valid right endpoints for each left endpoint and
 * count many pairs at once.
 *
 * Constraints:
 * - 1 <= minutes.length <= 100000
 * - 0 <= minutes[i] <= 1000000000
 * - minutes is sorted in non-decreasing order
 * - 0 <= limit <= 1000000000
 *
 * Example 1:
 * Input: minutes = [1, 2, 3, 6], limit = 2
 * Output: 3
 * Explanation:
 * Valid pairs are:
 * - (1, 2) difference = 1
 * - (1, 3) difference = 2
 * - (2, 3) difference = 1
 * Pairs involving 6 are not valid because their differences are greater than 2.
 *
 * Example 2:
 * Input: minutes = [4, 4, 5, 7, 8], limit = 0
 * Output: 1
 * Explanation:
 * Only equal values can form a valid pair when limit = 0.
 * The only valid pair is the two 4s at indices 0 and 1.
 */

public class Solution {

    /**
     * Counts how many pairs (i, j) with i < j satisfy:
     * minutes[j] - minutes[i] <= limit.
     *
     * Because the array is already sorted in non-decreasing order, for each left index i,
     * all valid right indices form one continuous range. We use a two-pointers / sliding-window
     * approach to find that range efficiently.
     *
     * @param minutes the sorted array of task counts per minute
     * @param limit the maximum allowed difference between two paired values
     * @return the total number of quiet productive pairs
     *
     * Time complexity: O(n), where n is the length of the array, because each pointer
     * moves from left to right at most n times.
     * Space complexity: O(1), ignoring the input array, because only a few variables are used.
     */
    public long countQuietProductivePairs(int[] minutes, int limit) {
        int n = minutes.length;

        // We store the answer in a long because the number of pairs can be large.
        // For example, if all 100000 values are valid with each other, the number of pairs is:
        // 100000 * 99999 / 2 = 4,999,950,000
        // which does not fit in an int.
        long totalPairs = 0L;

        // right will represent the first index that is NOT valid for the current left.
        // Therefore, valid right endpoints for a given left are in the range:
        // [left + 1, right - 1]
        //
        // Important optimization:
        // right never moves backward. Since the array is sorted, when left increases,
        // the valid window can only stay the same or move forward.
        int right = 0;

        // Try every position as the left endpoint of the pair.
        for (int left = 0; left < n; left++) {
            // Make sure right is always at least left + 1.
            // This guarantees we only count pairs with i < j.
            if (right < left + 1) {
                right = left + 1;
            }

            // Expand right as far as possible while the pair (left, right) is valid.
            //
            // Since the array is sorted:
            // minutes[right] - minutes[left] is the difference we care about.
            //
            // We cast to long before subtraction to be extra safe and explicit,
            // even though int subtraction is safe under these constraints.
            while (right < n && (long) minutes[right] - minutes[left] <= limit) {
                right++;
            }

            // At this point:
            // - right is either n, or
            // - right is the first index where the difference became too large
            //
            // So the valid indices are:
            // left + 1, left + 2, ..., right - 1
            //
            // Count of valid partners for this left:
            // (right - 1) - (left + 1) + 1 = right - left - 1
            totalPairs += (right - left - 1);
        }

        return totalPairs;
    }

    /**
     * A simple helper method to print one demonstration case clearly.
     *
     * @param minutes the sorted input array
     * @param limit the maximum allowed difference
     * @return the computed number of valid pairs for the given input
     *
     * Time complexity: O(n), where n is the length of the array.
     * Space complexity: O(1), excluding the input array.
     */
    public long demonstrateCase(int[] minutes, int limit) {
        long result = countQuietProductivePairs(minutes, limit);
        System.out.println("minutes = " + Arrays.toString(minutes));
        System.out.println("limit = " + limit);
        System.out.println("quiet productive pairs = " + result);
        System.out.println();
        return result;
    }

    /**
     * Runs sample demonstrations from the problem statement.
     *
     * Example 1:
     * minutes = [1, 2, 3, 6], limit = 2
     * Expected output: 3
     *
     * Example 2:
     * minutes = [4, 4, 5, 7, 8], limit = 0
     * Expected output: 1
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) per demonstrated test case.
     * Space complexity: O(1), excluding the input arrays.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample input 1 from the problem statement.
        // Valid pairs:
        // (1,2), (1,3), (2,3) -> total = 3
        solution.demonstrateCase(new int[]{1, 2, 3, 6}, 2);

        // Sample input 2 from the problem statement.
        // Only the two 4s form a valid pair when limit = 0 -> total = 1
        solution.demonstrateCase(new int[]{4, 4, 5, 7, 8}, 0);

        // A few extra beginner-friendly checks.
        solution.demonstrateCase(new int[]{5}, 10);                 // No pair possible -> 0
        solution.demonstrateCase(new int[]{2, 2, 2, 2}, 0);        // All equal -> 6
        solution.demonstrateCase(new int[]{1, 10, 20, 30}, 5);     // No valid pairs -> 0
    }
}