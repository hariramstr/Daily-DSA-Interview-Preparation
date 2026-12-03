import java.util.*;

/*
Problem Title: Longest Snack Cart Run Within Allergy Limit

Problem Description:
A food delivery app records the allergy risk score of each snack added to a cart in the order the snacks were chosen.
You are given an integer array risk where risk[i] is the allergy risk score of the i-th snack, and an integer limit.
A cart segment is considered safe if the sum of risk scores in that contiguous segment is less than or equal to limit.

Return the length of the longest safe contiguous segment of snacks.

This problem models a common interview pattern: finding the longest subarray that satisfies a running constraint.
Because all risk scores are non-negative, you can use a sliding window approach with two pointers.
Expand the right pointer to include more snacks, and whenever the total risk becomes greater than limit,
move the left pointer forward until the segment becomes safe again.
Track the maximum window length seen during the process.

Constraints:
- 1 <= risk.length <= 100000
- 0 <= risk[i] <= 10000
- 0 <= limit <= 1000000000

Example 1:
Input: risk = [2, 1, 3, 2, 1], limit = 5
Output: 2
Explanation:
Valid safe segments include [2,1] with sum 3 and length 2.
Also, [3,2] has sum 5 and length 2, so it is valid as well.
No segment of length 3 has total risk at most 5.

Example 2:
Input: risk = [0, 1, 1, 0, 2], limit = 2
Output: 4
Explanation:
The segment [0,1,1,0] has total risk 2, so it is safe and has length 4.
Any longer segment would have total risk greater than 2.
*/

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray whose sum is less than or equal to the given limit.
     *
     * This method uses the sliding window / two-pointer technique.
     * The key reason this works is that all values in the array are non-negative.
     * Because of that:
     * - Expanding the window to the right can only keep the sum the same or increase it.
     * - Shrinking the window from the left can only keep the sum the same or decrease it.
     * This monotonic behavior makes the sliding window approach correct and efficient.
     *
     * @param risk the array of non-negative allergy risk scores for snacks
     * @param limit the maximum allowed sum for a safe contiguous segment
     * @return the maximum length of any contiguous segment whose sum is at most limit
     *
     * Time complexity: O(n), where n is the length of the array, because each element is added to the window once
     * and removed from the window at most once.
     * Space complexity: O(1), because only a few extra variables are used.
     */
    public int longestSafeSegment(int[] risk, int limit) {
        // 'left' marks the start of the current sliding window.
        int left = 0;

        // 'currentSum' stores the sum of the elements currently inside the window [left, right].
        long currentSum = 0;

        // 'maxLength' stores the best (largest) valid window length found so far.
        int maxLength = 0;

        // Move 'right' from left to right across the array.
        // At each step, we include risk[right] into the current window.
        for (int right = 0; right < risk.length; right++) {
            // Step 1: Expand the window by adding the new rightmost element.
            currentSum += risk[right];

            // Step 2: If the window is no longer valid (sum > limit),
            // shrink it from the left until it becomes valid again.
            //
            // We use a while loop, not an if statement, because removing just one element
            // may still leave the sum above the limit.
            while (currentSum > limit && left <= right) {
                // Remove the element at the current left boundary from the sum.
                currentSum -= risk[left];

                // Move the left boundary one step to the right.
                left++;
            }

            // Step 3: At this point, the window [left, right] is guaranteed to be valid
            // because currentSum <= limit.
            //
            // So we compute its length and update the answer if this window is the largest valid one seen so far.
            int currentLength = right - left + 1;
            maxLength = Math.max(maxLength, currentLength);
        }

        // After processing all possible right endpoints, maxLength is the answer.
        return maxLength;
    }

    /**
     * A helper method that prints an array in a beginner-friendly format.
     *
     * @param arr the integer array to print
     * @return a string representation of the array
     *
     * Time complexity: O(n), where n is the array length.
     * Space complexity: O(n), due to the string construction.
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Runs a single demonstration test case and prints the input and output.
     *
     * @param risk the array of risk scores
     * @param limit the maximum allowed sum
     * @return the computed longest safe segment length
     *
     * Time complexity: O(n), where n is the length of the input array.
     * Space complexity: O(1), excluding output formatting.
     */
    public int runDemo(int[] risk, int limit) {
        int result = longestSafeSegment(risk, limit);
        System.out.println("risk  = " + arrayToString(risk));
        System.out.println("limit = " + limit);
        System.out.println("longest safe segment length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method to demonstrate the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) across the demonstrated test cases.
     * Space complexity: O(1), excluding output formatting.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        // risk = [2, 1, 3, 2, 1], limit = 5
        // Expected output: 2
        int[] risk1 = {2, 1, 3, 2, 1};
        int limit1 = 5;
        int result1 = solution.runDemo(risk1, limit1);
        System.out.println("Expected: 2");
        System.out.println("Matches expected: " + (result1 == 2));
        System.out.println();

        // Sample 2
        // risk = [0, 1, 1, 0, 2], limit = 2
        // Expected output: 4
        int[] risk2 = {0, 1, 1, 0, 2};
        int limit2 = 2;
        int result2 = solution.runDemo(risk2, limit2);
        System.out.println("Expected: 4");
        System.out.println("Matches expected: " + (result2 == 4));
        System.out.println();

        // Additional quick checks for beginners:
        // Entire array fits within the limit.
        int[] risk3 = {1, 1, 1};
        int limit3 = 3;
        int result3 = solution.runDemo(risk3, limit3);
        System.out.println("Expected: 3");
        System.out.println("Matches expected: " + (result3 == 3));
        System.out.println();

        // No positive element can fit when limit is 0, but zeros can.
        int[] risk4 = {0, 0, 1, 0};
        int limit4 = 0;
        int result4 = solution.runDemo(risk4, limit4);
        System.out.println("Expected: 2");
        System.out.println("Matches expected: " + (result4 == 2));
    }
}