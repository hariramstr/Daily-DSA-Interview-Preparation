import java.util.*;

/*
 * Title: Longest Snack Cart Run Within Vegan Limit
 * Difficulty: Easy
 * Topic: Sliding Window
 *
 * Problem Description:
 * A stadium has a row of snack carts, and each cart is labeled with either 0 or 1.
 * A value of 1 means the cart offers at least one vegan option, while 0 means it does not.
 * You are given an integer array carts and an integer k. Your task is to find the length
 * of the longest contiguous segment of carts that contains at most k carts without vegan options.
 *
 * In other words, you want the largest window of consecutive carts where the number of 0s
 * is no more than k. This is useful for planning a walking route for a fan who wants to stay
 * near mostly vegan-friendly carts while allowing a small number of exceptions.
 *
 * Return the maximum possible length of such a segment.
 *
 * A contiguous segment means the carts must appear next to each other in the original array.
 *
 * Constraints:
 * - 1 <= carts.length <= 100000
 * - carts[i] is either 0 or 1
 * - 0 <= k <= carts.length
 *
 * Example 1:
 * Input: carts = [1,1,0,1,0,1,1], k = 1
 * Output: 4
 * Explanation: The longest valid segment is [1,1,0,1] or [1,0,1,1].
 * Each contains only one cart without vegan options.
 *
 * Example 2:
 * Input: carts = [0,1,1,0,0,1,1,1], k = 2
 * Output: 6
 * Explanation: One longest valid segment is [1,1,0,0,1,1].
 * It contains exactly two carts without vegan options, which is allowed.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray that contains at most k zeroes.
     *
     * The idea is to use the sliding window technique:
     * - Expand the right end of the window one step at a time.
     * - Count how many zeroes are currently inside the window.
     * - If the number of zeroes becomes greater than k, move the left end forward
     *   until the window becomes valid again.
     * - Track the largest valid window length seen during the process.
     *
     * @param carts the input array where 1 means vegan-friendly cart and 0 means not vegan-friendly
     * @param k the maximum number of zeroes allowed in the chosen contiguous segment
     * @return the length of the longest contiguous segment containing at most k zeroes
     *
     * Time complexity: O(n), because each index is visited at most twice
     * (once by the right pointer and once by the left pointer).
     * Space complexity: O(1), because only a few extra variables are used.
     */
    public int longestSnackCartRunWithinVeganLimit(int[] carts, int k) {
        // Left boundary of the current sliding window.
        int left = 0;

        // Number of zeroes currently inside the window [left, right].
        int zeroCount = 0;

        // Best answer found so far.
        int maxLength = 0;

        // Move the right boundary from left to right across the entire array.
        for (int right = 0; right < carts.length; right++) {

            // If the new element entering the window is 0,
            // then the count of non-vegan carts in the window increases.
            if (carts[right] == 0) {
                zeroCount++;
            }

            // If the window now contains too many zeroes,
            // it is invalid and must be shrunk from the left.
            //
            // We keep moving left forward until the window has at most k zeroes again.
            while (zeroCount > k) {

                // If the element leaving the window is 0,
                // then we must decrease the zero count.
                if (carts[left] == 0) {
                    zeroCount--;
                }

                // Move the left boundary one step to the right.
                left++;
            }

            // At this point, the window [left, right] is guaranteed to be valid:
            // it contains at most k zeroes.
            //
            // So we compute its length and update the best answer if needed.
            int currentLength = right - left + 1;
            maxLength = Math.max(maxLength, currentLength);
        }

        // Return the largest valid window length found.
        return maxLength;
    }

    /**
     * Helper method to print an integer array in a beginner-friendly format.
     *
     * @param arr the array to print
     * @return a string representation of the array
     *
     * Time complexity: O(n), where n is the array length.
     * Space complexity: O(n), due to building the output string.
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * This method also prints the expected outputs so it is easy to compare and verify correctness.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) overall for the demonstrated test cases.
     * Space complexity: O(1) extra, excluding output formatting.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample Input 1
        int[] carts1 = {1, 1, 0, 1, 0, 1, 1};
        int k1 = 1;
        int result1 = solution.longestSnackCartRunWithinVeganLimit(carts1, k1);

        System.out.println("Example 1:");
        System.out.println("carts = " + solution.arrayToString(carts1));
        System.out.println("k = " + k1);
        System.out.println("Output: " + result1);
        System.out.println("Expected: 4");
        System.out.println();

        // Sample Input 2
        int[] carts2 = {0, 1, 1, 0, 0, 1, 1, 1};
        int k2 = 2;
        int result2 = solution.longestSnackCartRunWithinVeganLimit(carts2, k2);

        System.out.println("Example 2:");
        System.out.println("carts = " + solution.arrayToString(carts2));
        System.out.println("k = " + k2);
        System.out.println("Output: " + result2);
        System.out.println("Expected: 6");
        System.out.println();

        // Additional quick checks for beginners.

        int[] carts3 = {1, 1, 1, 1};
        int k3 = 0;
        int result3 = solution.longestSnackCartRunWithinVeganLimit(carts3, k3);

        System.out.println("Additional Test 1:");
        System.out.println("carts = " + solution.arrayToString(carts3));
        System.out.println("k = " + k3);
        System.out.println("Output: " + result3);
        System.out.println("Expected: 4");
        System.out.println();

        int[] carts4 = {0, 0, 0, 0};
        int k4 = 2;
        int result4 = solution.longestSnackCartRunWithinVeganLimit(carts4, k4);

        System.out.println("Additional Test 2:");
        System.out.println("carts = " + solution.arrayToString(carts4));
        System.out.println("k = " + k4);
        System.out.println("Output: " + result4);
        System.out.println("Expected: 2");
    }
}