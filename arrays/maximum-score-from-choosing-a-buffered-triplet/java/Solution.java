import java.util.*;

/*
Problem Title: Maximum Score from Choosing a Buffered Triplet

Problem Description:
You are given an integer array nums representing quality scores of checkpoints along a route.
Your task is to choose three indices i, j, and k such that i < j < k and there is at least one
unused checkpoint between every chosen pair. In other words, j - i >= 2 and k - j >= 2.
This spacing rule ensures the middle checkpoint is buffered from both ends.

The score of a valid triplet is defined as nums[i] + nums[j] + nums[k].
Return the maximum possible score among all valid triplets.
If no valid triplet exists, return -1.

This problem is not asking for any three large values. The positions matter because the chosen
indices must respect both order and the required gaps. A correct solution should be efficient
enough for large arrays.

Constraints:
- 1 <= nums.length <= 200000
- -1000000000 <= nums[i] <= 1000000000
- Return -1 if it is impossible to choose three indices satisfying the spacing rule.

Example 1:
Input: nums = [5, 1, 9, 2, 7, 3, 8]
Output: 24

Explanation:
Choose indices (0, 2, 6), which satisfies the gap requirements since 2 - 0 = 2 and 6 - 2 = 4.
The score is 5 + 9 + 8 = 22.
A better choice is (0, 4, 6), which is valid and gives 5 + 7 + 8 = 20.
The best valid triplet is (2, 4, 6), which is valid and gives 9 + 7 + 8 = 24.

Example 2:
Input: nums = [4, 10, 6, 1]
Output: -1

Explanation:
The array is too short to choose three indices with at least one unused element between
consecutive chosen positions. Therefore, no valid triplet exists.
*/

public class Solution {

    /**
     * Computes the maximum possible score of a buffered triplet.
     *
     * A buffered triplet consists of indices (i, j, k) such that:
     * - i < j < k
     * - j - i >= 2
     * - k - j >= 2
     *
     * The score is nums[i] + nums[j] + nums[k].
     * If no such triplet exists, this method returns -1.
     *
     * Time complexity: O(n), where n is nums.length
     * Space complexity: O(n), for prefix and suffix maximum arrays
     *
     * @param nums the array of checkpoint quality scores
     * @return the maximum valid triplet score, or -1 if no valid triplet exists
     */
    public long maximumScore(int[] nums) {
        int n = nums.length;

        // The smallest valid index pattern is (0, 2, 4), which requires length at least 5.
        if (n < 5) {
            return -1;
        }

        // leftMax[i] will store the maximum value among nums[0..i].
        // This helps us quickly answer:
        // "What is the best possible left endpoint value available before the middle index j,
        // while still leaving at least one unused element?"
        //
        // For a fixed middle index j, the left index i must satisfy i <= j - 2.
        // Therefore, the best left contribution for j is leftMax[j - 2].
        long[] leftMax = new long[n];
        leftMax[0] = nums[0];
        for (int i = 1; i < n; i++) {
            leftMax[i] = Math.max(leftMax[i - 1], nums[i]);
        }

        // rightMax[i] will store the maximum value among nums[i..n-1].
        // This helps us quickly answer:
        // "What is the best possible right endpoint value available after the middle index j,
        // while still leaving at least one unused element?"
        //
        // For a fixed middle index j, the right index k must satisfy k >= j + 2.
        // Therefore, the best right contribution for j is rightMax[j + 2].
        long[] rightMax = new long[n];
        rightMax[n - 1] = nums[n - 1];
        for (int i = n - 2; i >= 0; i--) {
            rightMax[i] = Math.max(rightMax[i + 1], nums[i]);
        }

        // We now try every possible middle index j.
        //
        // Since we need at least one index before i and one gap between i and j,
        // j must be at least 2.
        //
        // Since we also need one gap between j and k and then k itself,
        // j must be at most n - 3.
        //
        // So valid middle indices are j in [2, n - 3].
        long answer = Long.MIN_VALUE;

        for (int j = 2; j <= n - 3; j++) {
            // Best possible left value using an index at most j - 2.
            long bestLeft = leftMax[j - 2];

            // Best possible right value using an index at least j + 2.
            long bestRight = rightMax[j + 2];

            // Total score if we choose j as the middle checkpoint.
            long currentScore = bestLeft + nums[j] + bestRight;

            // Update the global best answer.
            answer = Math.max(answer, currentScore);
        }

        return answer;
    }

    /**
     * A helper method that prints the input array and the computed maximum score.
     *
     * Time complexity: O(n), due to array-to-string conversion for printing
     * Space complexity: O(n), due to string creation during printing
     *
     * @param nums the input array to test
     * @return the computed maximum score for the provided array
     */
    public long demonstrate(int[] nums) {
        long result = maximumScore(nums);
        System.out.println("nums = " + Arrays.toString(nums));
        System.out.println("maximum buffered triplet score = " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method to demonstrate the solution on sample inputs.
     *
     * Time complexity: O(total number of elements across demonstrated test cases)
     * Space complexity: O(max size of a demonstrated test case), excluding output
     *
     * @param args command-line arguments (not used)
     * @return nothing
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1 from the prompt.
        // nums = [5, 1, 9, 2, 7, 3, 8]
        // Best valid triplet is (2, 4, 6) => 9 + 7 + 8 = 24
        solution.demonstrate(new int[]{5, 1, 9, 2, 7, 3, 8});

        // Example 2 from the prompt.
        // nums = [4, 10, 6, 1]
        // Length is 4, which is too short to form indices like (0, 2, 4)
        // Therefore answer is -1
        solution.demonstrate(new int[]{4, 10, 6, 1});

        // Additional quick checks.
        solution.demonstrate(new int[]{1, 2, 3, 4, 5});      // Only valid triplet is (0,2,4) => 9
        solution.demonstrate(new int[]{-5, -1, -3, -2, -4}); // Valid triplet (0,2,4) => -12
        solution.demonstrate(new int[]{10, 1, 1, 1, 10});    // (0,2,4) => 21
    }
}