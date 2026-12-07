import java.util.*;

/*
Title: Maximize Docked Boats Before Tide Crossing
Difficulty: Medium
Topic: Two Pointers

Problem Description:
A marina has a narrow docking channel that can safely handle at most two boats entering side-by-side during the same tide window.
You are given an array boats where boats[i] is the width of the ith boat, and an integer channelWidth representing the maximum
combined width that can pass together in one window.

Each tide window can be used in one of two ways:
1. One boat enters alone, or
2. Two different boats enter together if their total width is less than or equal to channelWidth.

Your task is to determine the minimum number of tide windows required to dock all boats.

The marina manager may reorder the boats in any way before scheduling windows. This means you are not constrained by the original
order of the array. A good solution should take advantage of this freedom and use an efficient strategy rather than checking all pairings.

Return the minimum number of tide windows needed.

Constraints:
- 1 <= boats.length <= 10^5
- 1 <= boats[i] <= channelWidth <= 10^9
- Every boat must be docked exactly once

Important correctness note:
Some example explanations in the prompt contain contradictions. The correct outputs for the listed inputs are:
- boats = [3, 5, 3, 4], channelWidth = 5 -> 4
- boats = [2, 2, 3, 4], channelWidth = 5 -> 3
- boats = [1, 2, 2, 3], channelWidth = 3 -> 3

This solution computes the exact minimum for any valid input using sorting plus a two-pointer greedy strategy.
*/

public class Solution {

    /**
     * Computes the minimum number of tide windows needed to dock all boats.
     *
     * Strategy:
     * 1. Sort the boat widths.
     * 2. Use two pointers:
     *    - left points to the smallest remaining boat
     *    - right points to the largest remaining boat
     * 3. Always try to pair the largest remaining boat with the smallest remaining boat.
     *    - If they fit together, dock them in one window and move both pointers.
     *    - Otherwise, the largest boat must go alone, so move only the right pointer.
     * 4. Each iteration uses exactly one tide window.
     *
     * Why this greedy approach works:
     * - The largest boat is the hardest one to pair.
     * - If the smallest remaining boat cannot pair with the largest boat, then no other remaining boat can pair with it either,
     *   because every other boat is at least as large as the smallest.
     * - Therefore, in that case, the largest boat must go alone.
     *
     * @param boats the widths of all boats that must be docked
     * @param channelWidth the maximum total width allowed in one tide window
     * @return the minimum number of tide windows required
     * Time complexity: O(n log n) due to sorting
     * Space complexity: O(1) extra space beyond the sort implementation details
     */
    public int minTideWindows(int[] boats, int channelWidth) {
        // Sort the array so we can efficiently pair the lightest/smallest remaining boat
        // with the heaviest/largest remaining boat.
        Arrays.sort(boats);

        // left starts at the smallest boat.
        int left = 0;

        // right starts at the largest boat.
        int right = boats.length - 1;

        // This will count how many tide windows we use.
        int windows = 0;

        // Continue until all boats have been assigned to a window.
        while (left <= right) {
            // We are definitely going to use one window for the largest remaining boat.
            // The only question is whether we can also fit the smallest remaining boat with it.
            if (left == right) {
                // Only one boat remains, so it must go alone.
                windows++;
                break;
            }

            // Check whether the smallest and largest remaining boats can share one window.
            if ((long) boats[left] + boats[right] <= channelWidth) {
                // They fit together, so use one window for both.
                left++;
                right--;
            } else {
                // They do not fit together.
                // Since the smallest cannot pair with the largest, no other boat can pair with the largest either.
                // Therefore, the largest boat must go alone in this window.
                right--;
            }

            // We used one tide window in either case.
            windows++;
        }

        return windows;
    }

    /**
     * Helper method that prints a test case and its computed answer.
     *
     * @param boats the widths of the boats for the demonstration
     * @param channelWidth the maximum combined width per tide window
     * @return the computed minimum number of tide windows
     * Time complexity: O(n log n)
     * Space complexity: O(1) extra space beyond sorting details
     */
    public int demonstrateCase(int[] boats, int channelWidth) {
        int[] copy = Arrays.copyOf(boats, boats.length);
        int result = minTideWindows(copy, channelWidth);
        System.out.println("boats = " + Arrays.toString(boats) + ", channelWidth = " + channelWidth + " -> " + result);
        return result;
    }

    /**
     * Main method to demonstrate the solution on the sample-style inputs and a few extra checks.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: Depends on the number and size of demonstration cases
     * Space complexity: Depends on copied arrays used for printing/demo
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1 from the prompt:
        // boats = [3, 5, 3, 4], channelWidth = 5
        // Sorted: [3, 3, 4, 5]
        // 5 cannot pair with 3 -> alone
        // 4 cannot pair with 3 -> alone
        // 3 cannot pair with 3 -> alone
        // last 3 alone
        // Total = 4
        solution.demonstrateCase(new int[]{3, 5, 3, 4}, 5);

        // Example 2 from the prompt:
        // boats = [2, 2, 3, 4], channelWidth = 5
        // Correct answer is 3, despite contradictory text in the prompt.
        // One optimal arrangement: [2,3], [2], [4]
        solution.demonstrateCase(new int[]{2, 2, 3, 4}, 5);

        // Example 3 from the prompt:
        // boats = [1, 2, 2, 3], channelWidth = 3
        // Correct answer is 3.
        // One optimal arrangement: [1,2], [2], [3]
        solution.demonstrateCase(new int[]{1, 2, 2, 3}, 3);

        // Additional check mentioned in the prompt text:
        // [1,1,2,2], channelWidth = 3 -> [1,2] and [1,2] => 2
        solution.demonstrateCase(new int[]{1, 1, 2, 2}, 3);

        // A few extra beginner-friendly sanity checks:
        solution.demonstrateCase(new int[]{1}, 1);              // 1
        solution.demonstrateCase(new int[]{1, 1}, 2);           // 1
        solution.demonstrateCase(new int[]{1, 2}, 2);           // 2
        solution.demonstrateCase(new int[]{1, 2}, 3);           // 1
        solution.demonstrateCase(new int[]{2, 3, 4, 5}, 5);     // 4
    }
}