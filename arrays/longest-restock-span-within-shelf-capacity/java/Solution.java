import java.util.*;

/*
 * Title: Longest Restock Span Within Shelf Capacity
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * A grocery warehouse receives a sequence of incoming restock pallets throughout the day.
 * The i-th pallet contains boxes[i] boxes, and pallets must be processed in the same order
 * they arrive. The warehouse wants to choose one contiguous block of pallets to unload onto
 * a temporary shelf before moving them deeper into storage. However, the temporary shelf can
 * hold at most capacity boxes in total.
 *
 * Your task is to return the length of the longest contiguous subarray of boxes whose sum is
 * less than or equal to capacity.
 *
 * If no pallet can fit on the shelf by itself, return 0.
 *
 * This problem models finding the largest consecutive processing window that stays within a
 * fixed resource limit. An efficient solution is expected because the number of pallets can
 * be large.
 *
 * Constraints:
 * - 1 <= boxes.length <= 100000
 * - 1 <= boxes[i] <= 10000
 * - 1 <= capacity <= 10^9
 * - All values are positive integers.
 *
 * Example 1:
 * Input: boxes = [4, 2, 1, 7, 3, 2], capacity = 8
 * Output: 3
 * Explanation: The longest valid span is [4, 2, 1] with total 7. Any longer contiguous span
 * exceeds the shelf capacity.
 *
 * Example 2:
 * Input: boxes = [9, 1, 2, 3, 1], capacity = 6
 * Output: 3
 * Explanation: Pallet 9 cannot fit, but the subarray [2, 3, 1] has sum 6, so the maximum
 * length is 3.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray whose sum is less than or equal to
     * the given capacity.
     *
     * This solution uses the sliding window / two-pointer technique. Because all values in
     * the array are positive, once the current window sum becomes too large, moving the left
     * pointer to the right is guaranteed to reduce the sum. That property makes this approach
     * both correct and efficient.
     *
     * @param boxes the array where boxes[i] is the number of boxes on the i-th pallet
     * @param capacity the maximum total number of boxes the temporary shelf can hold
     * @return the maximum number of consecutive pallets whose total boxes do not exceed capacity
     * Time complexity: O(n), where n is boxes.length, because each index is visited at most twice
     * Space complexity: O(1), because only a few extra variables are used
     */
    public int longestRestockSpan(int[] boxes, int capacity) {
        // Left boundary of the current sliding window.
        int left = 0;

        // This will store the running sum of the current window boxes[left...right].
        long currentSum = 0;

        // This stores the best (maximum) valid window length found so far.
        int maxLength = 0;

        // Expand the window one element at a time by moving 'right' from left to right.
        for (int right = 0; right < boxes.length; right++) {
            // Step 1:
            // Include the new pallet at index 'right' into the current window.
            currentSum += boxes[right];

            // Step 2:
            // If the window sum is now too large, we must shrink the window from the left
            // until the sum becomes valid again (<= capacity).
            //
            // This works because all numbers are positive:
            // removing elements from the left always decreases the sum.
            while (currentSum > capacity && left <= right) {
                currentSum -= boxes[left];
                left++;
            }

            // Step 3:
            // At this point, the window boxes[left...right] is valid, meaning:
            // currentSum <= capacity
            //
            // So we compute its length and update the answer if this window is longer.
            int currentLength = right - left + 1;
            if (currentLength > maxLength) {
                maxLength = currentLength;
            }
        }

        // If no single pallet fits, maxLength will remain 0, which matches the requirement.
        return maxLength;
    }

    /**
     * A helper method that prints an example input and the computed result.
     *
     * @param boxes the pallet box counts
     * @param capacity the shelf capacity
     * @return the computed maximum valid contiguous span length
     * Time complexity: O(n), because it delegates to the main algorithm once
     * Space complexity: O(1), excluding the input array
     */
    public int demonstrate(int[] boxes, int capacity) {
        int result = longestRestockSpan(boxes, capacity);
        System.out.println("boxes = " + Arrays.toString(boxes));
        System.out.println("capacity = " + capacity);
        System.out.println("Longest valid span length = " + result);
        System.out.println();
        return result;
    }

    /**
     * Runs sample demonstrations for the problem.
     *
     * This main method verifies the examples from the prompt:
     * 1) [4, 2, 1, 7, 3, 2], capacity = 8  -> 3
     * 2) [9, 1, 2, 3, 1], capacity = 6     -> 3
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstration case
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Valid longest span is [4, 2, 1] with sum 7 and length 3.
        int[] boxes1 = {4, 2, 1, 7, 3, 2};
        int capacity1 = 8;
        int result1 = solution.demonstrate(boxes1, capacity1);
        System.out.println("Expected: 3, Actual: " + result1);
        System.out.println();

        // Example 2:
        // Pallet 9 alone does not fit.
        // The longest valid span is [2, 3, 1] with sum 6 and length 3.
        int[] boxes2 = {9, 1, 2, 3, 1};
        int capacity2 = 6;
        int result2 = solution.demonstrate(boxes2, capacity2);
        System.out.println("Expected: 3, Actual: " + result2);
        System.out.println();

        // Additional beginner-friendly checks.
        int[] boxes3 = {10, 11, 12};
        int capacity3 = 9;
        int result3 = solution.demonstrate(boxes3, capacity3);
        System.out.println("Expected: 0, Actual: " + result3);
        System.out.println();

        int[] boxes4 = {1, 2, 3, 4};
        int capacity4 = 10;
        int result4 = solution.demonstrate(boxes4, capacity4);
        System.out.println("Expected: 4, Actual: " + result4);
    }
}