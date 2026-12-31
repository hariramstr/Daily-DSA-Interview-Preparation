import java.util.*;

/*
 * Title: Find the First Toll Booth Reaching a Vehicle Height
 * Difficulty: Easy
 * Topic: Binary Search
 *
 * Problem Description:
 * A highway operator stores the maximum clearance height of toll booths along a route
 * in a sorted array clearances, where clearances[i] is the clearance of the i-th booth
 * in non-decreasing order. For an incoming vehicle with height h, return the index of
 * the first toll booth whose clearance is greater than or equal to h. If no booth can
 * fit the vehicle, return -1.
 *
 * The goal is to return the smallest index i such that clearances[i] >= h.
 * If every value in clearances is smaller than h, return -1.
 *
 * Example 1:
 * Input: clearances = [8, 9, 11, 11, 15], h = 10
 * Output: 2
 *
 * Example 2:
 * Input: clearances = [4, 6, 6, 7], h = 8
 * Output: -1
 */

public class Solution {

    /**
     * Finds the smallest index i such that clearances[i] >= h using binary search.
     *
     * @param clearances a sorted array of toll booth clearances in non-decreasing order
     * @param h the vehicle height that must fit under a booth
     * @return the first index whose clearance is at least h; returns -1 if no such index exists
     *
     * Time Complexity: O(log n), where n is clearances.length
     * Space Complexity: O(1)
     */
    public int firstTollBoothAtLeastHeight(int[] clearances, int h) {
        // We will search only within valid array boundaries.
        int left = 0;
        int right = clearances.length - 1;

        // This variable stores the best answer found so far.
        // We start with -1, meaning "not found yet".
        int answer = -1;

        // Standard binary search loop:
        // Continue while there is still a valid search range.
        while (left <= right) {
            // Compute the middle index safely.
            // This avoids potential integer overflow that could happen with (left + right) / 2.
            int mid = left + (right - left) / 2;

            // If the middle booth is tall enough, then mid is a valid candidate.
            if (clearances[mid] >= h) {
                // Record this index as a possible answer.
                answer = mid;

                // But we are not done yet:
                // We need the FIRST such index, so we continue searching to the LEFT
                // to see whether an earlier booth also satisfies the condition.
                right = mid - 1;
            } else {
                // If clearances[mid] < h, then this booth is too short.
                // Because the array is sorted, every booth to the LEFT of mid is also
                // less than or equal to clearances[mid], so they are also too short.
                // Therefore, we must search only in the RIGHT half.
                left = mid + 1;
            }
        }

        // If answer stayed -1, no booth had clearance >= h.
        // Otherwise, answer is the leftmost valid index.
        return answer;
    }

    /**
     * Helper method to print an array in a beginner-friendly format.
     *
     * @param arr the integer array to print
     * @return a string representation of the array
     *
     * Time Complexity: O(n), where n is arr.length
     * Space Complexity: O(n), due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     *
     * @return nothing
     *
     * Time Complexity: O(log n) per demonstrated query
     * Space Complexity: O(1), excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] clearances1 = {8, 9, 11, 11, 15};
        int h1 = 10;
        int result1 = solution.firstTollBoothAtLeastHeight(clearances1, h1);

        System.out.println("Example 1:");
        System.out.println("clearances = " + solution.arrayToString(clearances1));
        System.out.println("h = " + h1);
        System.out.println("Output: " + result1);
        System.out.println("Expected: 2");
        System.out.println();

        // Example 2
        int[] clearances2 = {4, 6, 6, 7};
        int h2 = 8;
        int result2 = solution.firstTollBoothAtLeastHeight(clearances2, h2);

        System.out.println("Example 2:");
        System.out.println("clearances = " + solution.arrayToString(clearances2));
        System.out.println("h = " + h2);
        System.out.println("Output: " + result2);
        System.out.println("Expected: -1");
        System.out.println();

        // Additional quick checks for clarity

        int[] clearances3 = {5, 5, 5, 5};
        int h3 = 5;
        int result3 = solution.firstTollBoothAtLeastHeight(clearances3, h3);

        System.out.println("Additional Example 3:");
        System.out.println("clearances = " + solution.arrayToString(clearances3));
        System.out.println("h = " + h3);
        System.out.println("Output: " + result3);
        System.out.println("Expected: 0");
        System.out.println();

        int[] clearances4 = {3, 7, 10, 14};
        int h4 = 1;
        int result4 = solution.firstTollBoothAtLeastHeight(clearances4, h4);

        System.out.println("Additional Example 4:");
        System.out.println("clearances = " + solution.arrayToString(clearances4));
        System.out.println("h = " + h4);
        System.out.println("Output: " + result4);
        System.out.println("Expected: 0");
    }
}