import java.util.*;

/*
Title: Count Matching Ends in a Sorted Ribbon Row
Difficulty: Easy
Topic: Two Pointers

Problem Description:
You are given a non-decreasing integer array ribbons representing ribbon lengths laid out in sorted order.
A pair of ribbons is considered a matching-end pair if one ribbon is chosen from the left side of the array
and one ribbon is chosen from the right side of the array, and both selected ribbons have the same length.

Your task is to count how many index pairs (i, j) satisfy:
- i < j
- ribbons[i] == ribbons[j]

Because the array is already sorted, equal values appear in consecutive groups. An efficient solution should
take advantage of this structure instead of checking every possible pair. A common approach uses two pointers,
one starting at the beginning and one at the end, and moves inward while counting how many equal values appear
on each side.

Return the total number of matching-end pairs.

Constraints:
- 1 <= ribbons.length <= 100000
- 0 <= ribbons[i] <= 1000000000
- ribbons is sorted in non-decreasing order

Example 1:
Input: ribbons = [1,1,2,2,2,3]
Output: 4
Explanation: The valid pairs are (0,1), (2,3), (2,4), and (3,4).

Example 2:
Input: ribbons = [4,4,4,4]
Output: 6
Explanation: Every pair of indices forms a valid pair. There are 4 choose 2 = 6 such pairs.
*/

public class Solution {

    /**
     * Counts how many index pairs (i, j) satisfy i < j and ribbons[i] == ribbons[j].
     *
     * This method uses the fact that the input array is already sorted.
     * Therefore, equal values appear in one contiguous block.
     * For each block of size k, the number of valid pairs inside that block is:
     * k * (k - 1) / 2
     *
     * We scan the array once, identify each group of equal values, compute its contribution,
     * and add it to the final answer.
     *
     * @param ribbons the sorted array of ribbon lengths
     * @return the total number of matching index pairs
     * Time complexity: O(n), where n is the length of the array
     * Space complexity: O(1), ignoring the input array
     */
    public long countMatchingEndPairs(int[] ribbons) {
        long totalPairs = 0L;
        int n = ribbons.length;

        // This pointer marks the beginning of the current group of equal values.
        int left = 0;

        // We process one equal-value block at a time.
        while (left < n) {
            // Start another pointer at the same position.
            // It will move forward until it reaches the end of the current equal block.
            int right = left;

            // Move right while the value stays the same.
            // Because the array is sorted, all equal values are consecutive.
            while (right < n && ribbons[right] == ribbons[left]) {
                right++;
            }

            // Now the block is from index left to right - 1.
            // Its size is:
            long count = right - left;

            // If a value appears 'count' times, then the number of ways to choose
            // 2 indices from that block is:
            // count * (count - 1) / 2
            totalPairs += count * (count - 1) / 2;

            // Move to the next block.
            left = right;
        }

        return totalPairs;
    }

    /**
     * Counts matching pairs using an explicit two-pointer style from both ends.
     *
     * This version is included because the problem mentions a two-pointer approach.
     * It works as follows:
     * - If the values at both ends are different, move the pointer pointing to the smaller value.
     * - If the values are equal:
     *   1. Count how many copies of that value exist consecutively on the left side.
     *   2. Count how many copies of that value exist consecutively on the right side.
     *   3. If both pointers are inside the same block, then all remaining elements are equal,
     *      so we add nC2 for that whole block and finish.
     *   4. Otherwise, add leftCount * rightCount and continue inward.
     *
     * For a sorted array, this also correctly counts all equal pairs.
     *
     * @param ribbons the sorted array of ribbon lengths
     * @return the total number of matching index pairs
     * Time complexity: O(n), because each pointer moves inward at most n times
     * Space complexity: O(1), ignoring the input array
     */
    public long countMatchingEndPairsTwoPointers(int[] ribbons) {
        int left = 0;
        int right = ribbons.length - 1;
        long totalPairs = 0L;

        while (left < right) {
            if (ribbons[left] < ribbons[right]) {
                // The left value is smaller, so it cannot match anything at the far right.
                // Since the array is sorted, it also cannot match any value beyond the current right
                // if the current right is already larger. So we move left forward.
                left++;
            } else if (ribbons[left] > ribbons[right]) {
                // Symmetric reasoning: the right value is smaller, so move right backward.
                right--;
            } else {
                // The values at both ends are equal.
                int value = ribbons[left];

                // Special case:
                // If the entire remaining segment consists of the same value,
                // then every pair inside [left, right] is valid.
                if (ribbons[left] == ribbons[right]) {
                    int l = left;
                    int r = right;

                    // Count how many equal values from the left.
                    while (l <= r && ribbons[l] == value) {
                        l++;
                    }

                    // If l passed r, then the whole segment [left, right] was the same value.
                    if (l > r) {
                        long count = right - left + 1L;
                        totalPairs += count * (count - 1) / 2;
                        break;
                    }

                    // Otherwise, count equal values on both ends separately.
                    long leftCount = l - left;

                    while (r >= l && ribbons[r] == value) {
                        r--;
                    }

                    long rightCount = right - r;

                    totalPairs += leftCount * rightCount;

                    left = l;
                    right = r;
                }
            }
        }

        return totalPairs;
    }

    /**
     * Helper method to print an array in a readable format.
     *
     * @param arr the array to print
     * @return a string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n) for the produced string
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution on the sample inputs and a few extra test cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total number of elements across demo arrays)
     * Space complexity: O(1), excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] ribbons1 = {1, 1, 2, 2, 2, 3};
        int[] ribbons2 = {4, 4, 4, 4};
        int[] ribbons3 = {1};
        int[] ribbons4 = {1, 2, 3, 4, 5};
        int[] ribbons5 = {1, 1, 1, 2, 2, 3, 3, 3};

        System.out.println("Input:  " + solution.arrayToString(ribbons1));
        System.out.println("Output: " + solution.countMatchingEndPairs(ribbons1));
        System.out.println("Expected: 4");
        System.out.println();

        System.out.println("Input:  " + solution.arrayToString(ribbons2));
        System.out.println("Output: " + solution.countMatchingEndPairs(ribbons2));
        System.out.println("Expected: 6");
        System.out.println();

        System.out.println("Input:  " + solution.arrayToString(ribbons3));
        System.out.println("Output: " + solution.countMatchingEndPairs(ribbons3));
        System.out.println("Expected: 0");
        System.out.println();

        System.out.println("Input:  " + solution.arrayToString(ribbons4));
        System.out.println("Output: " + solution.countMatchingEndPairs(ribbons4));
        System.out.println("Expected: 0");
        System.out.println();

        System.out.println("Input:  " + solution.arrayToString(ribbons5));
        System.out.println("Output: " + solution.countMatchingEndPairs(ribbons5));
        System.out.println("Expected: 7");
        System.out.println();

        // Optional verification that the explicit two-pointer version gives the same answers.
        System.out.println("Two-pointer verification:");
        System.out.println(solution.countMatchingEndPairsTwoPointers(ribbons1) + " (expected 4)");
        System.out.println(solution.countMatchingEndPairsTwoPointers(ribbons2) + " (expected 6)");
        System.out.println(solution.countMatchingEndPairsTwoPointers(ribbons3) + " (expected 0)");
        System.out.println(solution.countMatchingEndPairsTwoPointers(ribbons4) + " (expected 0)");
        System.out.println(solution.countMatchingEndPairsTwoPointers(ribbons5) + " (expected 7)");
    }
}