import java.util.*;

/*
 * Title: Count Campsite Pairs With Valid Firewood Difference
 * Difficulty: Medium
 * Topic: Two Pointers
 *
 * Problem Description:
 * You are given an integer array firewood where firewood[i] represents the number of
 * firewood bundles stored at the i-th campsite. You are also given two integers
 * lowDiff and highDiff. A pair of campsites (i, j) is considered valid if i < j and
 * the absolute difference between their firewood counts is between lowDiff and
 * highDiff, inclusive.
 *
 * Return the total number of valid pairs.
 *
 * Because the number of campsites can be large, a brute-force O(n^2) solution may be
 * too slow. The intended solution should take advantage of sorting and a two-pointers
 * style counting strategy.
 *
 * Note that campsites with the same firewood count may still form a valid pair if 0
 * lies within the allowed difference range. Also note that the array is not guaranteed
 * to be sorted.
 *
 * Constraints:
 * - 1 <= firewood.length <= 100000
 * - 0 <= firewood[i] <= 1000000000
 * - 0 <= lowDiff <= highDiff <= 1000000000
 * - The answer may not fit in a 32-bit integer, so use 64-bit arithmetic where needed.
 *
 * Example 1:
 * Input: firewood = [4, 1, 7, 3, 9], lowDiff = 2, highDiff = 5
 * Output: 7
 *
 * Example 2:
 * Input: firewood = [5, 5, 5, 8], lowDiff = 0, highDiff = 3
 * Output: 6
 */

public class Solution {

    /**
     * Counts the number of valid campsite pairs whose absolute firewood difference
     * lies in the inclusive range [lowDiff, highDiff].
     *
     * Core idea:
     * 1. Sort the array.
     * 2. In a sorted array, for any pair (i, j) with i < j, we have:
     *    absolute difference = firewood[j] - firewood[i]
     *    because firewood[j] >= firewood[i].
     * 3. So the problem becomes counting pairs with:
     *    lowDiff <= firewood[j] - firewood[i] <= highDiff
     * 4. We can compute:
     *    count(diff <= highDiff) - count(diff <= lowDiff - 1)
     *
     * This transforms the original range-counting problem into two easier
     * "count pairs with difference at most limit" problems.
     *
     * @param firewood the array of firewood bundle counts at each campsite
     * @param lowDiff the minimum allowed absolute difference, inclusive
     * @param highDiff the maximum allowed absolute difference, inclusive
     * @return the total number of valid pairs as a long
     *
     * Time complexity: O(n log n), due to sorting; the two-pointer counting itself is O(n)
     * Space complexity: O(n), because we clone the input array before sorting
     */
    public long countValidPairs(int[] firewood, int lowDiff, int highDiff) {
        // We clone the input array so that the original input remains unchanged.
        // This is often a beginner-friendly and safer practice unless in-place
        // modification is explicitly acceptable.
        int[] sorted = firewood.clone();

        // Sorting is essential because it lets us replace absolute difference
        // with a simple subtraction for i < j.
        Arrays.sort(sorted);

        // Count pairs with difference <= highDiff.
        long atMostHigh = countPairsWithDifferenceAtMost(sorted, highDiff);

        // Count pairs with difference <= lowDiff - 1.
        // Important detail:
        // If lowDiff == 0, then lowDiff - 1 == -1.
        // No pair can have a difference <= -1, so that count should be 0.
        long belowLow = countPairsWithDifferenceAtMost(sorted, (long) lowDiff - 1L);

        // The desired count is exactly those pairs whose difference is in [lowDiff, highDiff].
        return atMostHigh - belowLow;
    }

    /**
     * Counts how many pairs (i, j) with i < j in a sorted array satisfy:
     * sorted[j] - sorted[i] <= limit
     *
     * This method uses the classic two-pointer / sliding window technique.
     *
     * Detailed intuition:
     * - Because the array is sorted, for a fixed right pointer j, if
     *   sorted[j] - sorted[left] <= limit, then every index k in [left, j-1]
     *   also works with j, since:
     *   sorted[j] - sorted[k] <= sorted[j] - sorted[left] <= limit
     * - Therefore, once we find the smallest valid left boundary for each j,
     *   we can add all valid pairs ending at j in O(1).
     *
     * @param sorted a sorted array of firewood counts
     * @param limit the maximum allowed difference
     * @return the number of pairs with difference at most limit
     *
     * Time complexity: O(n), because each pointer moves at most n times
     * Space complexity: O(1), ignoring the input array itself
     */
    public long countPairsWithDifferenceAtMost(int[] sorted, long limit) {
        // If limit is negative, no non-negative difference can satisfy it.
        // Since the array is sorted and j > i implies sorted[j] - sorted[i] >= 0,
        // the answer is immediately 0.
        if (limit < 0) {
            return 0L;
        }

        long count = 0L;

        // 'left' marks the smallest index that can still form a valid pair
        // with the current 'right'.
        int left = 0;

        // We move 'right' from left to right through the array.
        for (int right = 0; right < sorted.length; right++) {

            // While the current window violates the condition
            // sorted[right] - sorted[left] <= limit,
            // we must move 'left' forward to shrink the window.
            //
            // Because the array is sorted, increasing 'left' can only decrease
            // the difference with 'right', so this eventually restores validity.
            while (left < right && (long) sorted[right] - sorted[left] > limit) {
                left++;
            }

            // At this point, every index from 'left' to 'right - 1' forms a valid pair
            // with 'right', because:
            // sorted[right] - sorted[index] <= limit
            //
            // Number of such indices = right - left
            count += (right - left);
        }

        return count;
    }

    /**
     * Runs a demonstration of the solution on the sample inputs from the problem.
     *
     * This method prints:
     * - the input arrays
     * - the low/high difference bounds
     * - the computed result
     * - the expected result
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(1) for the fixed demo size, excluding the called algorithm
     * Space complexity: O(1), excluding the called algorithm
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] firewood1 = {4, 1, 7, 3, 9};
        int lowDiff1 = 2;
        int highDiff1 = 5;
        long result1 = solution.countValidPairs(firewood1, lowDiff1, highDiff1);

        System.out.println("Example 1:");
        System.out.println("firewood = " + Arrays.toString(firewood1));
        System.out.println("lowDiff = " + lowDiff1 + ", highDiff = " + highDiff1);
        System.out.println("Output   = " + result1);
        System.out.println("Expected = 7");
        System.out.println();

        int[] firewood2 = {5, 5, 5, 8};
        int lowDiff2 = 0;
        int highDiff2 = 3;
        long result2 = solution.countValidPairs(firewood2, lowDiff2, highDiff2);

        System.out.println("Example 2:");
        System.out.println("firewood = " + Arrays.toString(firewood2));
        System.out.println("lowDiff = " + lowDiff2 + ", highDiff = " + highDiff2);
        System.out.println("Output   = " + result2);
        System.out.println("Expected = 6");
        System.out.println();

        // Additional quick sanity check:
        // If all values are the same and lowDiff > 0, then no pair is valid.
        int[] firewood3 = {5, 5, 5, 5};
        int lowDiff3 = 1;
        int highDiff3 = 2;
        long result3 = solution.countValidPairs(firewood3, lowDiff3, highDiff3);

        System.out.println("Additional Check:");
        System.out.println("firewood = " + Arrays.toString(firewood3));
        System.out.println("lowDiff = " + lowDiff3 + ", highDiff = " + highDiff3);
        System.out.println("Output   = " + result3);
        System.out.println("Expected = 0");
    }
}