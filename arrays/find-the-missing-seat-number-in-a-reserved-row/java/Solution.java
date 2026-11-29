import java.util.*;

/*
 * Title: Find the Missing Seat Number in a Reserved Row
 * Difficulty: Easy
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an array `seats` representing reserved seat numbers in a theater row.
 * The row should contain every seat number from `0` to `n`, but exactly one seat number
 * is missing from the reservations list. Your task is to return the missing seat number.
 *
 * The array has length `n`, which means there should be `n + 1` possible seat numbers
 * in total. All values in `seats` are distinct, and each value is guaranteed to be in
 * the range `[0, n]`.
 *
 * This problem is useful in systems that validate numbered resources, such as seats,
 * lockers, tickets, or storage bins, where one expected identifier was skipped or lost.
 * You should solve it efficiently using the properties of the array values rather than
 * sorting unless necessary.
 *
 * Constraints:
 * - 1 <= seats.length <= 10^5
 * - 0 <= seats[i] <= seats.length
 * - All values in `seats` are unique
 *
 * Example 1:
 * Input: seats = [3, 0, 1]
 * Output: 2
 * Explanation: The full range should be [0, 1, 2, 3], so seat 2 is missing.
 *
 * Example 2:
 * Input: seats = [0, 1]
 * Output: 2
 * Explanation: The full range should be [0, 1, 2], so seat 2 is missing.
 */

public class Solution {

    /**
     * Finds the single missing seat number using the arithmetic sum formula.
     *
     * The key idea:
     * - If the row should contain every number from 0 to n, then the expected total sum is:
     *   n * (n + 1) / 2
     * - We compute the actual sum of the given reserved seat numbers.
     * - The difference between expected sum and actual sum is the missing seat number.
     *
     * Example:
     * seats = [3, 0, 1]
     * n = 3
     * Expected numbers are 0, 1, 2, 3
     * Expected sum = 3 * 4 / 2 = 6
     * Actual sum = 3 + 0 + 1 = 4
     * Missing seat = 6 - 4 = 2
     *
     * @param seats the array of distinct reserved seat numbers, containing all values from 0 to n except one
     * @return the missing seat number in the range [0, n]
     * Time complexity: O(n), because we scan the array once
     * Space complexity: O(1), because we use only a few extra variables
     */
    public int missingSeatNumber(int[] seats) {
        // The length of the array is n.
        // That means the complete range of seat numbers should be from 0 to n inclusive.
        int n = seats.length;

        // We use long instead of int for safety during the sum calculation.
        // Even though the final answer fits in int, the intermediate sum could be large.
        long expectedSum = (long) n * (n + 1) / 2;

        // This variable will store the sum of all seat numbers actually present in the array.
        long actualSum = 0;

        // Go through every reserved seat number and add it to actualSum.
        for (int seat : seats) {
            actualSum += seat;
        }

        // The missing seat number is exactly the difference between:
        // 1. what the sum should have been
        // 2. what the sum actually is
        return (int) (expectedSum - actualSum);
    }

    /**
     * Finds the missing seat number using XOR.
     *
     * Why XOR works:
     * - x ^ x = 0
     * - x ^ 0 = x
     * - XOR is commutative and associative, so order does not matter
     *
     * If we XOR all numbers from 0 to n and also XOR all values in the array,
     * every number that appears in both places cancels out.
     * The only value left is the missing seat number.
     *
     * Example:
     * seats = [3, 0, 1]
     * n = 3
     * XOR of full range: 0 ^ 1 ^ 2 ^ 3
     * XOR of array:      3 ^ 0 ^ 1
     * After cancellation, only 2 remains
     *
     * @param seats the array of distinct reserved seat numbers, containing all values from 0 to n except one
     * @return the missing seat number in the range [0, n]
     * Time complexity: O(n), because we process the array once
     * Space complexity: O(1), because we use constant extra memory
     */
    public int missingSeatNumberXor(int[] seats) {
        // Start with n because the complete range is 0 through n.
        // We will XOR this with every index and every seat value.
        int xor = seats.length;

        // Step-by-step idea:
        // For each position i:
        // - XOR with i
        // - XOR with seats[i]
        //
        // Since the full set should contain every number from 0 to n,
        // and the array contains every number except one,
        // all matching values cancel out, leaving only the missing one.
        for (int i = 0; i < seats.length; i++) {
            xor ^= i;
            xor ^= seats[i];
        }

        return xor;
    }

    /**
     * Utility method to print an array in a beginner-friendly format.
     *
     * @param seats the array to print
     * @return a string representation of the array
     * Time complexity: O(n), because Arrays.toString reads all elements
     * Space complexity: O(n), because the produced string stores all elements
     */
    public String arrayToString(int[] seats) {
        return Arrays.toString(seats);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * This method also shows both implementations:
     * 1. Sum formula approach
     * 2. XOR approach
     *
     * Verified examples:
     * - [3, 0, 1] -> 2
     * - [0, 1] -> 2
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) overall for each demonstrated test case
     * Space complexity: O(1) extra, excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1 from the problem description
        int[] seats1 = {3, 0, 1};

        // Trace:
        // n = 3
        // Full range should be [0, 1, 2, 3]
        // Missing seat is 2
        int result1Sum = solution.missingSeatNumber(seats1);
        int result1Xor = solution.missingSeatNumberXor(seats1);

        System.out.println("Example 1:");
        System.out.println("Input: seats = " + solution.arrayToString(seats1));
        System.out.println("Output using sum formula: " + result1Sum);
        System.out.println("Output using XOR: " + result1Xor);
        System.out.println();

        // Example 2 from the problem description
        int[] seats2 = {0, 1};

        // Trace:
        // n = 2
        // Full range should be [0, 1, 2]
        // Missing seat is 2
        int result2Sum = solution.missingSeatNumber(seats2);
        int result2Xor = solution.missingSeatNumberXor(seats2);

        System.out.println("Example 2:");
        System.out.println("Input: seats = " + solution.arrayToString(seats2));
        System.out.println("Output using sum formula: " + result2Sum);
        System.out.println("Output using XOR: " + result2Xor);
        System.out.println();

        // Additional beginner-friendly test cases

        // Missing seat is 0
        int[] seats3 = {1, 2, 3};
        System.out.println("Additional Test 1:");
        System.out.println("Input: seats = " + solution.arrayToString(seats3));
        System.out.println("Output using sum formula: " + solution.missingSeatNumber(seats3));
        System.out.println("Output using XOR: " + solution.missingSeatNumberXor(seats3));
        System.out.println();

        // Missing seat is in the middle
        int[] seats4 = {4, 2, 1, 0};
        System.out.println("Additional Test 2:");
        System.out.println("Input: seats = " + solution.arrayToString(seats4));
        System.out.println("Output using sum formula: " + solution.missingSeatNumber(seats4));
        System.out.println("Output using XOR: " + solution.missingSeatNumberXor(seats4));
    }
}