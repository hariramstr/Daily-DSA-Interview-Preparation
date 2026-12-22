import java.util.*;

/*
Problem Title: Minimize Unused Space in a Shared Storage Row

Problem Description:
A company is loading equipment cases into a long storage row. Each case has a positive integer width,
and the row has a fixed capacity limit. You are given an array widths where widths[i] is the width
of the i-th case in the current order, and an integer capacity representing the maximum total width
that can fit in the row at one time.

You may choose exactly one contiguous group of cases to place into the row. The total width of the
chosen group must be less than or equal to capacity. Your goal is to maximize the used width, which
is equivalent to minimizing the unused space left in the row.

Return the minimum unused space after choosing the best contiguous group. If no single case can fit,
return capacity.

This problem is intended to be solved efficiently using the two pointers / sliding window technique.
Since all widths are positive, once a window exceeds capacity, moving the left pointer forward is
enough to restore validity.

Constraints:
- 1 <= widths.length <= 200000
- 1 <= widths[i] <= 1000000000
- 1 <= capacity <= 1000000000
- All values are integers

Example 1:
Input: widths = [4, 2, 7, 1, 3], capacity = 8
Output: 0
Explanation: The contiguous group [7, 1] uses exactly 8 units, so no space is wasted.

Example 2:
Input: widths = [5, 6, 2], capacity = 4
Output: 2
Explanation: No case fits within capacity 4. Therefore, no group can be chosen, and the unused
space remains 4. However, the best valid group is [2], which uses 2 units, leaving 2 unused units.
*/

public class Solution {

    /**
     * Computes the minimum unused space left in the storage row after choosing the best
     * contiguous group of cases whose total width does not exceed the given capacity.
     *
     * The key observation is that all widths are positive. Because of that:
     * - Expanding the right side of the window always increases the sum.
     * - If the sum becomes too large, moving the left side forward is sufficient to reduce it.
     *
     * This makes the sliding window / two pointers technique both correct and efficient.
     *
     * @param widths the array of positive case widths in their fixed order
     * @param capacity the maximum total width allowed for the chosen contiguous group
     * @return the minimum unused space, equal to capacity - bestValidWindowSum
     * Time complexity: O(n), where n is widths.length, because each index is visited at most twice
     * Space complexity: O(1), ignoring input storage
     */
    public int minUnusedSpace(int[] widths, int capacity) {
        // We use long for the running sum to be extra safe.
        // Even though capacity fits in int, the temporary window sum can exceed int
        // while we are expanding and before we shrink.
        long currentSum = 0L;

        // This stores the largest valid window sum found so far.
        // "Valid" means <= capacity.
        long bestUsedWidth = 0L;

        // Left boundary of the sliding window.
        int left = 0;

        // Move the right boundary from left to right across the array.
        for (int right = 0; right < widths.length; right++) {
            // Step 1: include the new element at index "right" into the current window.
            currentSum += widths[right];

            // Step 2: if the window is too large, shrink it from the left
            // until it becomes valid again.
            //
            // This works because all widths are positive:
            // removing elements from the left strictly decreases the sum.
            while (currentSum > capacity && left <= right) {
                currentSum -= widths[left];
                left++;
            }

            // Step 3: after the shrinking loop, the window [left..right] is valid
            // (or empty in edge-like transitions, though here it remains a standard valid window).
            //
            // We now update the best used width if this valid window is better.
            if (currentSum <= capacity) {
                bestUsedWidth = Math.max(bestUsedWidth, currentSum);
            }
        }

        // The answer is the unused space left after using the best possible valid width.
        return (int) (capacity - bestUsedWidth);
    }

    /**
     * A helper method that prints the input and the computed result in a beginner-friendly way.
     *
     * @param widths the array of case widths
     * @param capacity the storage row capacity
     * @return the computed minimum unused space
     * Time complexity: O(n), because it calls the main algorithm once
     * Space complexity: O(1), excluding the space used by Arrays.toString for display
     */
    public int demonstrateCase(int[] widths, int capacity) {
        int result = minUnusedSpace(widths, capacity);
        System.out.println("widths = " + Arrays.toString(widths) + ", capacity = " + capacity);
        System.out.println("Minimum unused space = " + result);
        System.out.println();
        return result;
    }

    /**
     * Runs sample demonstrations for the problem.
     *
     * This method verifies the examples from the prompt:
     * 1) widths = [4, 2, 7, 1, 3], capacity = 8
     *    Best contiguous group is [7, 1] with sum 8, so unused space is 0.
     *
     * 2) widths = [5, 6, 2], capacity = 4
     *    Only [2] fits, so used width is 2 and unused space is 2.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size of demonstrated test cases)
     * Space complexity: O(1), excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        // Trace:
        // [4] -> sum 4, best 4
        // [4,2] -> sum 6, best 6
        // [4,2,7] -> sum 13 > 8, shrink:
        //   remove 4 => 9 > 8
        //   remove 2 => 7 <= 8
        // valid window [7], best remains 7
        // add 1 => [7,1] sum 8, best 8
        // add 3 => [7,1,3] sum 11 > 8, shrink:
        //   remove 7 => 4 <= 8
        // best remains 8
        // answer = 8 - 8 = 0
        solution.demonstrateCase(new int[]{4, 2, 7, 1, 3}, 8);

        // Example 2
        // Trace:
        // [5] -> too large, shrink to empty
        // [6] -> too large, shrink to empty
        // [2] -> valid, best 2
        // answer = 4 - 2 = 2
        solution.demonstrateCase(new int[]{5, 6, 2}, 4);

        // Additional quick checks
        solution.demonstrateCase(new int[]{1, 2, 3, 4}, 6);   // best [1,2,3] or [2,4 not contiguous], answer 0 via [1,2,3]
        solution.demonstrateCase(new int[]{10, 20, 30}, 5);   // nothing fits, answer 5
        solution.demonstrateCase(new int[]{8}, 8);            // exact fit, answer 0
    }
}