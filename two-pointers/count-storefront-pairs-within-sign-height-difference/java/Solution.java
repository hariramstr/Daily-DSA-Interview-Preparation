import java.util.*;

/*
Title: Count Storefront Pairs Within Sign Height Difference
Difficulty: Easy
Topic: Two Pointers

Problem Description:
You are given an array heights of n integers representing the heights of storefront signs
along a street. You are also given an integer k. Two storefronts form a valid pair if the
absolute difference between their sign heights is less than or equal to k.

Your task is to return the total number of valid pairs (i, j) such that:
0 <= i < j < n
and
|heights[i] - heights[j]| <= k

The input array is not guaranteed to be sorted. An efficient solution should take advantage
of sorting and the two-pointers technique rather than checking every possible pair.

For example, if many storefronts have similar sign heights, one storefront may form valid
pairs with several nearby heights after sorting. Once the array is sorted, you can expand
a right pointer while the height difference stays within k, and count how many valid
left-side choices are available.

Constraints:
- 1 <= n <= 100000
- 0 <= heights[i] <= 1000000000
- 0 <= k <= 1000000000
- The answer may be large, so use a 64-bit integer type if your language requires it.

Example 1:
Input: heights = [10, 13, 7, 12], k = 3
Output: 5
Explanation:
After sorting, the heights are [7, 10, 12, 13].
Valid pairs are:
(7,10), (7,12), (10,12), (10,13), (12,13)

Example 2:
Input: heights = [2, 8, 15, 16, 20], k = 1
Output: 1
Explanation:
The only valid pair is (15,16). All other pairs differ by more than 1.
*/

public class Solution {

    /**
     * Counts how many pairs of storefront sign heights have absolute difference
     * less than or equal to k.
     *
     * The method first sorts the array. After sorting, for any pair where i < j,
     * we know heights[j] >= heights[i], so:
     * |heights[i] - heights[j]| = heights[j] - heights[i]
     *
     * Then we use the two-pointers / sliding window idea:
     * - Maintain a left pointer and a right pointer.
     * - For each right pointer position, move left forward until the window
     *   satisfies heights[right] - heights[left] <= k.
     * - Once valid, every index from left to right - 1 forms a valid pair with right.
     *
     * @param heights the array of storefront sign heights
     * @param k the maximum allowed absolute difference between two heights
     * @return the total number of valid pairs as a long
     * Time complexity: O(n log n) because of sorting, plus O(n) for the two-pointer scan
     * Space complexity: O(1) extra space beyond the sorting implementation details
     */
    public long countValidPairs(int[] heights, int k) {
        // Defensive handling: if the array has fewer than 2 elements,
        // there cannot be any pair at all.
        if (heights == null || heights.length < 2) {
            return 0L;
        }

        // Sort the heights so that nearby values become adjacent.
        // This is the key step that allows the two-pointer technique to work.
        Arrays.sort(heights);

        // This variable stores the final answer.
        // We use long because the number of pairs can be as large as n * (n - 1) / 2,
        // which may exceed the range of int for large n.
        long pairCount = 0L;

        // left marks the smallest index currently allowed in the valid window.
        int left = 0;

        // We expand the right pointer one step at a time.
        for (int right = 0; right < heights.length; right++) {

            // While the current window is invalid, move left forward.
            //
            // Because the array is sorted:
            // heights[right] - heights[left] is the maximum difference involving
            // the smallest value in the current window and the current right value.
            //
            // If that difference is greater than k, then left cannot stay in the window.
            // We keep shrinking from the left until the window becomes valid again.
            while (heights[right] - heights[left] > k) {
                left++;
            }

            // At this point, the window [left ... right] is valid in the sense that:
            // heights[right] - heights[left] <= k
            //
            // Since the array is sorted, that means every index i in [left, right - 1]
            // also satisfies:
            // heights[right] - heights[i] <= k
            //
            // Therefore, the current element at index right forms valid pairs with
            // exactly (right - left) earlier elements.
            pairCount += (right - left);
        }

        return pairCount;
    }

    /**
     * Creates a copy of the input array and counts valid pairs on the copy.
     * This helper is useful when you want to preserve the original input order
     * because the main algorithm sorts the array in-place.
     *
     * @param heights the array of storefront sign heights
     * @param k the maximum allowed absolute difference between two heights
     * @return the total number of valid pairs as a long
     * Time complexity: O(n log n)
     * Space complexity: O(n) because of the copied array
     */
    public long countValidPairsWithoutModifyingInput(int[] heights, int k) {
        if (heights == null) {
            return 0L;
        }

        int[] copy = Arrays.copyOf(heights, heights.length);
        return countValidPairs(copy, k);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demo setup, excluding the algorithm calls
     * Space complexity: O(1) extra space for the demo variables
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        int[] heights1 = {10, 13, 7, 12};
        int k1 = 3;
        long result1 = solution.countValidPairsWithoutModifyingInput(heights1, k1);
        System.out.println("Sample 1:");
        System.out.println("heights = " + Arrays.toString(heights1) + ", k = " + k1);
        System.out.println("Valid pairs count = " + result1);
        System.out.println("Expected = 5");
        System.out.println();

        // Sample 2
        int[] heights2 = {2, 8, 15, 16, 20};
        int k2 = 1;
        long result2 = solution.countValidPairsWithoutModifyingInput(heights2, k2);
        System.out.println("Sample 2:");
        System.out.println("heights = " + Arrays.toString(heights2) + ", k = " + k2);
        System.out.println("Valid pairs count = " + result2);
        System.out.println("Expected = 1");
        System.out.println();

        // Additional beginner-friendly checks
        int[] heights3 = {5};
        int k3 = 10;
        long result3 = solution.countValidPairsWithoutModifyingInput(heights3, k3);
        System.out.println("Additional Test 1:");
        System.out.println("heights = " + Arrays.toString(heights3) + ", k = " + k3);
        System.out.println("Valid pairs count = " + result3);
        System.out.println("Expected = 0");
        System.out.println();

        int[] heights4 = {4, 4, 4, 4};
        int k4 = 0;
        long result4 = solution.countValidPairsWithoutModifyingInput(heights4, k4);
        System.out.println("Additional Test 2:");
        System.out.println("heights = " + Arrays.toString(heights4) + ", k = " + k4);
        System.out.println("Valid pairs count = " + result4);
        System.out.println("Expected = 6");
    }
}