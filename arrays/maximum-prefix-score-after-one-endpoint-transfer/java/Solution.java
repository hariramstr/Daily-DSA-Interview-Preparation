import java.util.*;

/*
 * Title: Maximum Prefix Score After One Endpoint Transfer
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an integer array nums of length n. Define the prefix score of an array as the
 * number of indices i (0 <= i < n) such that the sum of the first i + 1 elements is strictly positive.
 * In other words, if prefixSum[i] = nums[0] + nums[1] + ... + nums[i], then index i contributes
 * to the score if prefixSum[i] > 0.
 *
 * You may perform at most one operation. In one operation, choose exactly one element from either
 * endpoint of the array (the first element or the last element), remove it from its current position,
 * and insert it at the opposite endpoint. That means you may either move nums[0] to the end,
 * or move nums[n - 1] to the beginning. You may also choose to do nothing.
 *
 * Return the maximum possible prefix score after applying at most one such operation.
 *
 * This problem asks you to reason about how a single endpoint transfer changes every prefix sum,
 * not just one position. A correct solution should be efficient enough for large arrays.
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - -10^9 <= nums[i] <= 10^9
 *
 * Key Observation:
 * Let original prefix sums be:
 *   P[i] = nums[0] + nums[1] + ... + nums[i]
 *
 * 1) Do nothing:
 *    Score = count of i where P[i] > 0
 *
 * 2) Move first element x = nums[0] to the end:
 *    New array becomes:
 *      [nums[1], nums[2], ..., nums[n-1], x]
 *
 *    For new prefixes:
 *      newPrefix[0]   = P[1] - x = P[1] - P[0]
 *      newPrefix[1]   = P[2] - x
 *      ...
 *      newPrefix[n-2] = P[n-1] - x
 *      newPrefix[n-1] = total sum = P[n-1]
 *
 *    Since x = P[0], for indices 0..n-2 the condition is:
 *      P[i+1] - P[0] > 0
 *      P[j] > P[0] for j in 1..n-1
 *    and the last prefix is positive iff total sum > 0.
 *
 *    Therefore:
 *      scoreMoveFirst = count of j in [1..n-1] with P[j] > P[0]
 *
 *    Notice the final total-sum prefix is already included when j = n-1.
 *
 * 3) Move last element y = nums[n-1] to the front:
 *    New array becomes:
 *      [y, nums[0], nums[1], ..., nums[n-2]]
 *
 *    New prefixes:
 *      newPrefix[0]   = y
 *      newPrefix[1]   = y + nums[0] = P[0] + y
 *      newPrefix[2]   = P[1] + y
 *      ...
 *      newPrefix[n-1] = total sum = P[n-1]
 *
 *    For index 0, positivity means:
 *      y > 0
 *    For indices 1..n-1:
 *      P[i-1] + y > 0
 *      P[k] > -y for k in 0..n-2
 *
 *    Therefore:
 *      scoreMoveLast = (y > 0 ? 1 : 0) + count of k in [0..n-2] with P[k] > -y
 *
 * Efficient Counting:
 * We need:
 *   - count of all positive prefix sums
 *   - count of prefix sums in suffix [1..n-1] greater than P[0]
 *   - count of prefix sums in prefix [0..n-2] greater than -nums[n-1]
 *
 * The first is easy in one pass.
 * The second and third can also be done in O(n) total:
 *   - second: scan j = 1..n-1 and count P[j] > P[0]
 *   - third: scan k = 0..n-2 and count P[k] > -nums[n-1]
 *
 * Total complexity is O(n), which is optimal for the input size.
 *
 * Important Note About the Provided Examples:
 * The textual explanations in the prompt contain arithmetic inconsistencies.
 * For correctness, this implementation follows the exact problem definition.
 *
 * Example 1:
 * nums = [4, -10, 3, 2]
 * Original prefix sums: [4, -6, -3, -1] => score = 1
 * Move first to end: [-10, 3, 2, 4]
 *   Prefix sums: [-10, -7, -5, -1] => score = 0
 * Move last to front: [2, 4, -10, 3]
 *   Prefix sums: [2, 6, -4, -1] => score = 2
 * Answer = 2
 *
 * Example 2:
 * nums = [-5, 7, 1, -2, 3]
 * Original prefix sums: [-5, 2, 3, 1, 4] => score = 4
 * Move first to end: [7, 1, -2, 3, -5]
 *   Prefix sums: [7, 8, 6, 9, 4] => score = 5
 * Move last to front: [3, -5, 7, 1, -2]
 *   Prefix sums: [3, -2, 5, 6, 4] => score = 4
 * Answer = 5
 */

/**
 * Complete runnable solution for:
 * Maximum Prefix Score After One Endpoint Transfer
 */
public class Solution {

    /**
     * Computes the maximum possible prefix score after applying at most one endpoint transfer.
     *
     * The method evaluates three possibilities:
     * 1. Do nothing
     * 2. Move the first element to the end
     * 3. Move the last element to the front
     *
     * It uses prefix sums and direct counting formulas derived from how each move transforms
     * every prefix sum.
     *
     * @param nums the input integer array
     * @return the maximum prefix score achievable after at most one allowed operation
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int maxPrefixScoreAfterOneEndpointTransfer(int[] nums) {
        int n = nums.length;

        // Build prefix sums using long to safely handle sums up to:
        // n * max(|nums[i]|) = 200000 * 1e9 = 2e14, which does not fit in int.
        long[] prefix = buildPrefixSums(nums);

        // ------------------------------------------------------------
        // Option 1: Do nothing
        // ------------------------------------------------------------
        // Count how many original prefix sums are strictly positive.
        int scoreDoNothing = countPositive(prefix);

        // ------------------------------------------------------------
        // Option 2: Move the first element nums[0] to the end
        // ------------------------------------------------------------
        // Let x = nums[0] = prefix[0].
        // New prefixes for positions 0..n-2 correspond to:
        //   prefix[1] - x, prefix[2] - x, ..., prefix[n-1] - x
        // A new prefix is positive iff prefix[j] > x for j in [1..n-1].
        long firstValue = nums[0];
        int scoreMoveFirstToEnd = 0;

        for (int j = 1; j < n; j++) {
            if (prefix[j] > firstValue) {
                scoreMoveFirstToEnd++;
            }
        }

        // ------------------------------------------------------------
        // Option 3: Move the last element nums[n-1] to the front
        // ------------------------------------------------------------
        // Let y = nums[n-1].
        // New prefix at index 0 is simply y.
        // For later positions, positivity is:
        //   prefix[k] + y > 0  <=>  prefix[k] > -y
        // for k in [0..n-2].
        long lastValue = nums[n - 1];
        int scoreMoveLastToFront = 0;

        // First prefix after the move is just the moved last element.
        if (lastValue > 0) {
            scoreMoveLastToFront++;
        }

        // Remaining prefixes correspond to original prefix sums shifted by +lastValue.
        for (int k = 0; k <= n - 2; k++) {
            if (prefix[k] > -lastValue) {
                scoreMoveLastToFront++;
            }
        }

        // Return the best among the three choices.
        return Math.max(scoreDoNothing, Math.max(scoreMoveFirstToEnd, scoreMoveLastToFront));
    }

    /**
     * Builds the prefix sum array using long arithmetic.
     *
     * prefix[i] = nums[0] + nums[1] + ... + nums[i]
     *
     * @param nums the input integer array
     * @return a long[] containing prefix sums
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long[] buildPrefixSums(int[] nums) {
        int n = nums.length;
        long[] prefix = new long[n];

        long runningSum = 0L;

        for (int i = 0; i < n; i++) {
            runningSum += nums[i];
            prefix[i] = runningSum;
        }

        return prefix;
    }

    /**
     * Counts how many values in the given prefix sum array are strictly positive.
     *
     * @param prefix the prefix sum array
     * @return the number of indices whose prefix sum is greater than zero
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public int countPositive(long[] prefix) {
        int count = 0;

        for (long value : prefix) {
            if (value > 0) {
                count++;
            }
        }

        return count;
    }

    /**
     * Helper method to print a test case and its computed answer.
     *
     * @param nums the input array to test
     * @return the computed maximum prefix score
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int demonstrate(int[] nums) {
        int answer = maxPrefixScoreAfterOneEndpointTransfer(nums);
        System.out.println("nums = " + Arrays.toString(nums));
        System.out.println("Maximum prefix score = " + answer);
        System.out.println();
        return answer;
    }

    /**
     * Main method demonstrating the solution on sample inputs and a few extra checks.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size of demonstrated examples)
     * Space complexity: O(max example size)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the prompt.
        // Correct answer by direct definition is 2.
        solution.demonstrate(new int[]{4, -10, 3, 2});

        // Sample 2 from the prompt.
        // Correct answer is 5.
        solution.demonstrate(new int[]{-5, 7, 1, -2, 3});

        // Additional sanity checks.

        // Single element: either do nothing or moving endpoint to endpoint changes nothing.
        solution.demonstrate(new int[]{5});   // expected 1
        solution.demonstrate(new int[]{-5});  // expected 0

        // Already all positive prefixes.
        solution.demonstrate(new int[]{1, 2, 3, 4}); // expected 4

        // Case where moving first to end helps.
        solution.demonstrate(new int[]{-5, 7, 1, -2, 3}); // expected 5

        // Case where moving last to front helps.
        solution.demonstrate(new int[]{4, -10, 3, 2}); // expected 2
    }
}