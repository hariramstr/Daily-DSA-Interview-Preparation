import java.util.*;

/*
 * Title: Count Valid Ferry Loading Pairs
 * Difficulty: Medium
 * Topic: Two Pointers
 *
 * Problem Description:
 * A ferry company has a line of vehicles waiting to board. Each vehicle has a length given in meters.
 * For safety reasons, the company wants to count how many pairs of vehicles can be loaded together
 * in the same lane, where the combined length of the two vehicles is within a permitted inclusive
 * range [minLength, maxLength].
 *
 * You are given an integer array lengths where lengths[i] is the length of the i-th vehicle.
 * Count the number of index pairs (i, j) such that i < j and
 * minLength <= lengths[i] + lengths[j] <= maxLength.
 *
 * The array is not guaranteed to be sorted. A correct and efficient solution is expected for large
 * inputs, so a brute-force O(n^2) approach will not pass all test cases. Think carefully about how
 * sorting and a two-pointer counting strategy can help count valid pairs in bulk.
 *
 * Return the total number of valid pairs.
 *
 * Constraints:
 * - 2 <= lengths.length <= 200000
 * - 1 <= lengths[i] <= 1000000000
 * - 1 <= minLength <= maxLength <= 2000000000
 * - The answer may not fit in a 32-bit integer, so use 64-bit arithmetic where needed.
 *
 * Example 1:
 * Input: lengths = [4, 7, 2, 9, 5], minLength = 10, maxLength = 12
 * Output: 3
 * Explanation:
 * Distinct valid index pairs are:
 * (0,1) -> 4 + 7 = 11
 * (1,4) -> 7 + 5 = 12
 * (2,3) -> 2 + 9 = 11
 * So the correct answer is 3.
 *
 * Example 2:
 * Input: lengths = [1, 3, 3, 6, 8], minLength = 6, maxLength = 9
 * Output: 5
 * Explanation:
 * Valid index pairs are:
 * (0,3) -> 1 + 6 = 7
 * (0,4) -> 1 + 8 = 9
 * (1,2) -> 3 + 3 = 6
 * (1,3) -> 3 + 6 = 9
 * (2,3) -> 3 + 6 = 9
 * So the correct answer is 5.
 */

public class Solution {

    /**
     * Counts how many index pairs (i, j), with i < j, have a sum within the inclusive range
     * [minLength, maxLength].
     *
     * Core idea:
     * 1. Sort the array.
     * 2. Count how many pairs have sum <= maxLength.
     * 3. Count how many pairs have sum <= (minLength - 1).
     * 4. Subtract the second count from the first.
     *
     * Why this works:
     * - "sum in [minLength, maxLength]" is the same as:
     *   "sum <= maxLength" minus "sum <= minLength - 1"
     *
     * @param lengths the array of vehicle lengths
     * @param minLength the minimum allowed combined length (inclusive)
     * @param maxLength the maximum allowed combined length (inclusive)
     * @return the total number of valid index pairs as a long
     *
     * Time complexity: O(n log n), due to sorting; the two-pointer scans are O(n)
     * Space complexity: O(n), because we copy the input array before sorting
     */
    public long countValidPairs(int[] lengths, int minLength, int maxLength) {
        // We copy the input array so that the original data remains unchanged.
        // This is often a beginner-friendly and safer practice when sorting is needed.
        int[] sorted = Arrays.copyOf(lengths, lengths.length);

        // Sorting is the key step that enables the efficient two-pointer counting strategy.
        Arrays.sort(sorted);

        // Count all pairs with sum <= maxLength.
        long atMostMax = countPairsWithSumAtMost(sorted, maxLength);

        // Count all pairs with sum <= minLength - 1.
        // We cast to long before subtracting to avoid any accidental integer issues.
        long belowMin = countPairsWithSumAtMost(sorted, (long) minLength - 1L);

        // The valid range count is:
        // pairs with sum <= maxLength
        // minus
        // pairs with sum < minLength
        return atMostMax - belowMin;
    }

    /**
     * Counts how many pairs (i, j), with i < j, have sum <= limit in a sorted array.
     *
     * Detailed two-pointer idea:
     * - Start one pointer at the left end and one at the right end.
     * - If sorted[left] + sorted[right] <= limit:
     *   then every element between left+1 and right can pair with sorted[left],
     *   because the array is sorted and those values are <= sorted[right].
     *   So we can add (right - left) pairs at once.
     *   Then move left forward.
     * - Otherwise, the sum is too large, so move right backward to reduce the sum.
     *
     * This counts pairs in bulk, which is why it is O(n) instead of O(n^2).
     *
     * @param sorted a sorted array of vehicle lengths
     * @param limit the maximum allowed pair sum for this helper method
     * @return the number of pairs with sum <= limit
     *
     * Time complexity: O(n)
     * Space complexity: O(1), ignoring the input array storage
     */
    public long countPairsWithSumAtMost(int[] sorted, long limit) {
        int left = 0;
        int right = sorted.length - 1;
        long count = 0L;

        // Continue while there are at least two distinct indices to form a pair.
        while (left < right) {
            // Use long arithmetic for the sum because values can be large,
            // and the answer itself definitely requires 64-bit storage.
            long sum = (long) sorted[left] + sorted[right];

            if (sum <= limit) {
                // IMPORTANT OBSERVATION:
                // Because the array is sorted:
                // sorted[left] + sorted[right] <= limit
                // implies
                // sorted[left] + sorted[k] <= limit for every k in [left+1, right]
                //
                // So all these pairs are valid:
                // (left, left+1), (left, left+2), ..., (left, right)
                //
                // Number of such pairs = right - left
                count += (right - left);

                // We have counted every valid pair that starts with 'left',
                // so we move left forward to consider the next starting element.
                left++;
            } else {
                // The current sum is too large.
                // Since sorted[right] is the largest candidate on the right side,
                // keeping left fixed and moving right leftward is the only way
                // to possibly reduce the sum enough.
                right--;
            }
        }

        return count;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     *
     * @return nothing
     *
     * Time complexity: O(n log n) for each demonstration call
     * Space complexity: O(n) for each demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] lengths1 = {4, 7, 2, 9, 5};
        int minLength1 = 10;
        int maxLength1 = 12;
        long result1 = solution.countValidPairs(lengths1, minLength1, maxLength1);
        System.out.println("Example 1 Result: " + result1); // Expected: 3

        // Example 2
        int[] lengths2 = {1, 3, 3, 6, 8};
        int minLength2 = 6;
        int maxLength2 = 9;
        long result2 = solution.countValidPairs(lengths2, minLength2, maxLength2);
        System.out.println("Example 2 Result: " + result2); // Expected: 5

        // Additional quick checks for beginners:

        // All pairs valid
        int[] lengths3 = {2, 2, 2, 2};
        long result3 = solution.countValidPairs(lengths3, 4, 4);
        System.out.println("Additional Check 1: " + result3); // Expected: 6

        // No pairs valid
        int[] lengths4 = {1, 1, 1, 1};
        long result4 = solution.countValidPairs(lengths4, 5, 10);
        System.out.println("Additional Check 2: " + result4); // Expected: 0
    }
}