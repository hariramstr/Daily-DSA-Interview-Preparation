import java.util.*;

/*
Title: Find Product Price for a Receipt Query
Difficulty: Easy
Topic: Binary Search

Problem Description:
You are given a sorted list of product prices from a store catalog and several customer receipt queries.
For each query amount, return the index of the product whose price is exactly equal to that amount.
If no product has that exact price, return -1.

The prices array is sorted in non-decreasing order, and duplicate prices may exist.
If the queried price appears multiple times, you may return any valid index where that price occurs.

Your task is to implement an efficient solution using binary search rather than scanning the array linearly.
This is a common interview scenario where the input is already sorted, so the expected time for each lookup is O(log n).

Write a function that takes the sorted array of prices and a list of query amounts, and returns an array of answers
where each answer is the index of the matching price or -1 if it does not exist.

Constraints:
- 1 <= prices.length <= 100000
- 1 <= queries.length <= 100000
- 0 <= prices[i], queries[i] <= 1000000000
- prices is sorted in non-decreasing order

Example 1:
Input: prices = [5, 12, 18, 21, 30], queries = [18, 7, 30]
Output: [2, -1, 4]
Explanation: 18 is found at index 2, 7 does not exist in the array, and 30 is found at index 4.

Example 2:
Input: prices = [3, 3, 8, 10, 14], queries = [3, 14, 9]
Output: [0, 4, -1]
Explanation: Price 3 appears more than once, so any valid index such as 0 or 1 is acceptable.
Price 14 is at index 4, and 9 is not present.
*/

public class Solution {

    /**
     * Finds the index for each query value in the sorted prices array.
     *
     * This method processes every query one by one. For each query, it calls a binary search
     * helper method to efficiently locate the target price in the sorted prices array.
     * If the target exists, its index is stored in the result array.
     * Otherwise, -1 is stored.
     *
     * @param prices the sorted array of product prices
     * @param queries the array of query amounts to search for
     * @return an array where each element is the index of the matching price in prices, or -1 if not found
     * Time complexity: O(q log n), where q is queries.length and n is prices.length
     * Space complexity: O(q) for the output array
     */
    public int[] findProductPriceIndices(int[] prices, int[] queries) {
        // Create an answer array with the same length as the number of queries.
        // Each position in this array will store the result for the corresponding query.
        int[] result = new int[queries.length];

        // Go through every query one by one.
        for (int i = 0; i < queries.length; i++) {
            // For the current query value, perform binary search on the sorted prices array.
            // The returned value will be:
            // - a valid index if the query exists in prices
            // - -1 if the query does not exist
            result[i] = binarySearch(prices, queries[i]);
        }

        // Return the completed result array.
        return result;
    }

    /**
     * Performs binary search on a sorted array to find a target value.
     *
     * The array is sorted in non-decreasing order, which allows us to repeatedly cut
     * the search space in half. If the target is found, the method returns its index.
     * If duplicates exist, any valid matching index may be returned.
     * If the target does not exist, the method returns -1.
     *
     * @param prices the sorted array of product prices
     * @param target the query amount to search for
     * @return the index of target in prices if found; otherwise -1
     * Time complexity: O(log n), where n is prices.length
     * Space complexity: O(1)
     */
    public int binarySearch(int[] prices, int target) {
        // 'left' points to the beginning of the current search range.
        int left = 0;

        // 'right' points to the end of the current search range.
        int right = prices.length - 1;

        // Continue searching as long as there is a valid range to inspect.
        // When left becomes greater than right, the target is not present.
        while (left <= right) {
            // Compute the middle index safely.
            // We use left + (right - left) / 2 instead of (left + right) / 2
            // to avoid possible integer overflow in general.
            int mid = left + (right - left) / 2;

            // If the middle value is exactly the target, we found a valid answer.
            // Since the problem allows returning any valid index for duplicates,
            // we can immediately return mid.
            if (prices[mid] == target) {
                return mid;
            }

            // If the middle value is smaller than the target,
            // then the target can only be in the right half.
            // So we move 'left' to mid + 1 to discard the left half including mid.
            if (prices[mid] < target) {
                left = mid + 1;
            } else {
                // Otherwise, the middle value is greater than the target.
                // That means the target, if it exists, must be in the left half.
                // So we move 'right' to mid - 1 to discard the right half including mid.
                right = mid - 1;
            }
        }

        // If we exit the loop, the target was not found in the array.
        return -1;
    }

    /**
     * Converts an integer array into a readable string representation.
     *
     * This helper method is used only for printing demonstration output in main.
     *
     * @param array the array to convert to string
     * @return a string representation of the array, such as [1, 2, 3]
     * Time complexity: O(n), where n is array.length
     * Space complexity: O(n) due to string construction
     */
    public static String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * It creates example price arrays and query arrays, runs the binary-search-based solution,
     * and prints the results to standard output.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(q log n) per demonstration case
     * Space complexity: O(q) for each result array
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] prices1 = {5, 12, 18, 21, 30};
        int[] queries1 = {18, 7, 30};
        int[] result1 = solution.findProductPriceIndices(prices1, queries1);

        System.out.println("Example 1:");
        System.out.println("Prices:  " + arrayToString(prices1));
        System.out.println("Queries: " + arrayToString(queries1));
        System.out.println("Output:  " + arrayToString(result1));
        System.out.println("Expected: [2, -1, 4]");
        System.out.println();

        // Example 2
        int[] prices2 = {3, 3, 8, 10, 14};
        int[] queries2 = {3, 14, 9};
        int[] result2 = solution.findProductPriceIndices(prices2, queries2);

        System.out.println("Example 2:");
        System.out.println("Prices:  " + arrayToString(prices2));
        System.out.println("Queries: " + arrayToString(queries2));
        System.out.println("Output:  " + arrayToString(result2));
        System.out.println("Expected: [0, 4, -1] or [1, 4, -1] for the first query because duplicates are allowed");
        System.out.println();

        // Additional quick demonstration
        int[] prices3 = {1, 4, 4, 4, 9, 15, 20};
        int[] queries3 = {4, 20, 2, 1, 15};
        int[] result3 = solution.findProductPriceIndices(prices3, queries3);

        System.out.println("Additional Demo:");
        System.out.println("Prices:  " + arrayToString(prices3));
        System.out.println("Queries: " + arrayToString(queries3));
        System.out.println("Output:  " + arrayToString(result3));
    }
}