import java.util.*;

/*
 * Title: Count Repairable Deadline Pairs
 * Difficulty: Medium
 * Topic: Two Pointers
 *
 * Problem Description:
 * You are given an array deadlines of n integers where deadlines[i] represents the scheduled
 * completion time of the i-th job in minutes. Two jobs can be handled by the same technician
 * if the difference between their deadlines is at most d minutes, since the technician can
 * adjust both jobs within that tolerance window.
 *
 * Your task is to count how many distinct pairs of jobs (i, j) with i < j are repairable
 * together, meaning |deadlines[i] - deadlines[j]| <= d.
 *
 * The input array is not guaranteed to be sorted. Because n can be large, an O(n^2) solution
 * will be too slow. A more efficient approach is expected.
 *
 * Return the total number of valid pairs.
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - 0 <= deadlines[i] <= 1000000000
 * - 0 <= d <= 1000000000
 * - The answer may be larger than 32-bit integer range, so use a 64-bit integer type where necessary.
 *
 * Example 1:
 * Input: deadlines = [12, 5, 9, 13, 20], d = 4
 * Output: 4
 * Explanation: After sorting, deadlines become [5, 9, 12, 13, 20]. Valid pairs are
 * (5,9), (9,12), (9,13), and (12,13). No pair involving 20 is within 4 minutes of another deadline.
 *
 * Example 2:
 * Input: deadlines = [7, 7, 7, 10], d = 0
 * Output: 3
 * Explanation: Only pairs with exactly equal deadlines are valid. The three jobs with deadline 7
 * form 3 valid pairs: choosing any 2 of the 3 jobs.
 */

public class Solution {

    /**
     * Counts how many distinct pairs of jobs have deadline difference at most d.
     *
     * Algorithm idea:
     * 1. Sort the deadlines.
     * 2. Use a sliding window with two pointers:
     *    - right expands one step at a time
     *    - left moves forward only when the window becomes invalid
     * 3. For each right index, once the window [left, right] is valid, every index from left to right - 1
     *    can pair with right, because the array is sorted and all those values are within d of deadlines[right].
     * 4. Add (right - left) to the answer.
     *
     * @param deadlines the array of job deadlines in minutes
     * @param d the maximum allowed difference between two deadlines
     * @return the total number of valid pairs as a long
     * Time complexity: O(n log n) due to sorting, with O(n) for the sliding window scan
     * Space complexity: O(n) if counting the cloned array, or O(1) extra beyond the sort implementation details
     */
    public long countRepairablePairs(int[] deadlines, int d) {
        if (deadlines == null || deadlines.length < 2) {
            return 0L;
        }

        // We clone the input so the original array remains unchanged for demonstration purposes.
        int[] sorted = deadlines.clone();
        Arrays.sort(sorted);

        long pairCount = 0L;

        // 'left' marks the smallest index that can still form a valid pair with the current 'right'.
        int left = 0;

        // We move 'right' from left to right through the sorted array.
        for (int right = 0; right < sorted.length; right++) {

            // While the current window is invalid, move 'left' forward.
            //
            // Because the array is sorted:
            // - sorted[right] is the largest value in the current window
            // - sorted[left] is the smallest value in the current window
            //
            // So if sorted[right] - sorted[left] > d, then the pair (left, right) is invalid,
            // and therefore the window must be shrunk from the left side.
            while ((long) sorted[right] - sorted[left] > d) {
                left++;
            }

            // At this point, the window [left, right] is valid:
            // sorted[right] - sorted[left] <= d
            //
            // Since the array is sorted, every index k in [left, right - 1] also satisfies:
            // sorted[right] - sorted[k] <= d
            //
            // Therefore, the current element at 'right' forms a valid pair with exactly:
            // right - left
            // earlier elements.
            pairCount += (right - left);
        }

        return pairCount;
    }

    /**
     * Utility method that returns a sorted copy of the given array.
     * This is used only for demonstration and beginner-friendly output in main.
     *
     * @param deadlines the original deadlines array
     * @return a new sorted array
     * Time complexity: O(n log n)
     * Space complexity: O(n)
     */
    public int[] sortedCopy(int[] deadlines) {
        int[] copy = deadlines.clone();
        Arrays.sort(copy);
        return copy;
    }

    /**
     * Converts an int array to a readable string.
     *
     * @param array the array to print
     * @return a string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n) for the produced string
     */
    public String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n log n) per demonstration case
     * Space complexity: O(n) per demonstration case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] deadlines1 = {12, 5, 9, 13, 20};
        int d1 = 4;
        long result1 = solution.countRepairablePairs(deadlines1, d1);

        System.out.println("Example 1:");
        System.out.println("Original deadlines: " + solution.arrayToString(deadlines1));
        System.out.println("Sorted deadlines:   " + solution.arrayToString(solution.sortedCopy(deadlines1)));
        System.out.println("d = " + d1);
        System.out.println("Output: " + result1);
        System.out.println("Expected: 4");
        System.out.println();

        // Example 2
        int[] deadlines2 = {7, 7, 7, 10};
        int d2 = 0;
        long result2 = solution.countRepairablePairs(deadlines2, d2);

        System.out.println("Example 2:");
        System.out.println("Original deadlines: " + solution.arrayToString(deadlines2));
        System.out.println("Sorted deadlines:   " + solution.arrayToString(solution.sortedCopy(deadlines2)));
        System.out.println("d = " + d2);
        System.out.println("Output: " + result2);
        System.out.println("Expected: 3");
        System.out.println();

        // Additional quick checks
        int[] deadlines3 = {1};
        int d3 = 100;
        System.out.println("Additional Check 1:");
        System.out.println("Original deadlines: " + solution.arrayToString(deadlines3));
        System.out.println("d = " + d3);
        System.out.println("Output: " + solution.countRepairablePairs(deadlines3, d3));
        System.out.println("Expected: 0");
        System.out.println();

        int[] deadlines4 = {1, 2, 3, 4};
        int d4 = 10;
        System.out.println("Additional Check 2:");
        System.out.println("Original deadlines: " + solution.arrayToString(deadlines4));
        System.out.println("Sorted deadlines:   " + solution.arrayToString(solution.sortedCopy(deadlines4)));
        System.out.println("d = " + d4);
        System.out.println("Output: " + solution.countRepairablePairs(deadlines4, d4));
        System.out.println("Expected: 6");
    }
}