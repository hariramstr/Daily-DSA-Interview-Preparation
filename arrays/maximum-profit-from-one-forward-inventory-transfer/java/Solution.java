import java.util.*;

/*
 * Title: Maximum Profit From One Forward Inventory Transfer
 * Difficulty: Hard
 * Topic: Arrays
 *
 * Problem Description:
 * A retailer tracks the projected profit contribution of each warehouse for the next n days
 * in an integer array profits, where profits[i] may be positive, zero, or negative.
 * The company is allowed to perform at most one forward inventory transfer:
 * choose a single day i and move its value to a later position j (where i < j).
 * All elements between i+1 and j shift one position to the left.
 * If no transfer is helpful, the company may leave the array unchanged.
 *
 * After this optional transfer, the company evaluates the best contiguous operating window
 * and records the maximum possible subarray sum of the resulting array.
 * Your task is to compute that maximum achievable value.
 *
 * In other words, you may take one element and reinsert it somewhere strictly to its right
 * at most once, then choose any non-empty contiguous subarray in the modified array.
 * Return the largest possible sum.
 *
 * This is a hard array optimization problem because the moved element can either be included
 * in the chosen window, removed from the middle of a bad segment, or pushed past the window
 * boundary to improve contiguity elsewhere. A brute-force solution over all (i, j) pairs is too slow.
 *
 * Constraints:
 * - 1 <= profits.length <= 200000
 * - -10^9 <= profits[i] <= 10^9
 * - The answer fits in a signed 64-bit integer.
 *
 * Example 1:
 * Input: profits = [5, -100, 6, 7]
 * Output: 18
 * Explanation: Move -100 from index 1 to the end, producing [5, 6, 7, -100].
 * The best contiguous subarray is [5, 6, 7] with sum 18.
 *
 * Example 2:
 * Input: profits = [8, -3, 4, -2, 5]
 * Output: 15
 * Explanation: Move -3 after the last element, producing [8, 4, -2, 5, -3].
 * The best contiguous subarray is [8, 4, -2, 5] with sum 15.
 * Leaving the array unchanged gives only 12, so one forward transfer improves the result.
 */

public class Solution {

    /**
     * Computes the maximum possible subarray sum after performing at most one forward move:
     * choose one element at index i and reinsert it at some later position j (i < j).
     *
     * Core idea:
     * 1. If the moved element is NOT inside the final chosen subarray, then the chosen subarray
     *    in the modified array corresponds to taking two non-overlapping pieces in the original array:
     *    a suffix ending at i-1 and a prefix starting at i+1, effectively "skipping" one element.
     *    This is the classic "maximum subarray sum with at most one deletion".
     *
     * 2. If the moved element IS inside the final chosen subarray, then because the move is only forward,
     *    the final chosen subarray corresponds in the original array to:
     *       [L ... i-1] + [i+1 ... R] + [i]
     *    where i <= R.
     *    In words:
     *    - we take a left part ending just before i,
     *    - then a middle/right part starting just after i,
     *    - and finally append the moved value a[i] at the end of the chosen window.
     *
     *    The best value for a fixed i becomes:
     *       bestSuffixEndingAt(i-1) + bestPrefixStartingAt(i+1..some R) + a[i]
     *
     *    The middle/right part may be empty only if the moved element itself forms the subarray,
     *    but that case is already covered by the normal maximum subarray and by the formulas below.
     *
     * We precompute:
     * - endHere[i]: maximum subarray sum ending exactly at i
     * - startHere[i]: maximum subarray sum starting exactly at i
     *
     * Then:
     * - no move / irrelevant move answer = max over endHere[i]
     * - move an element out of the chosen subarray = max over endHere[i-1] + startHere[i+1]
     * - move an element to the end of the chosen subarray = max over
     *       max(0, endHere[i-1]) + max(0, startHere[i+1]) + profits[i]
     *   but because the moved element must move to a later position, there must exist some later slot,
     *   so i cannot be the last index for this case.
     *
     * @param profits the array of projected profit contributions
     * @return the largest possible non-empty contiguous subarray sum after at most one forward transfer
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long maximumProfitAfterOneForwardTransfer(int[] profits) {
        int n = profits.length;

        // Convert to long immediately to avoid overflow during summation.
        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            a[i] = profits[i];
        }

        // endHere[i] = maximum subarray sum ending exactly at index i.
        long[] endHere = new long[n];

        // startHere[i] = maximum subarray sum starting exactly at index i.
        long[] startHere = new long[n];

        // Standard Kadane-style DP from left to right.
        endHere[0] = a[0];
        long answer = endHere[0];

        for (int i = 1; i < n; i++) {
            // Either extend the previous subarray ending at i-1, or start fresh at i.
            endHere[i] = Math.max(a[i], endHere[i - 1] + a[i]);

            // Track the best normal maximum subarray sum with no move.
            answer = Math.max(answer, endHere[i]);
        }

        // Standard Kadane-style DP from right to left.
        startHere[n - 1] = a[n - 1];
        for (int i = n - 2; i >= 0; i--) {
            // Either extend the subarray starting at i+1, or start fresh at i.
            startHere[i] = Math.max(a[i], a[i] + startHere[i + 1]);
        }

        // Case 1:
        // Remove one element from inside the chosen subarray by moving it to the right,
        // so the chosen subarray in the modified array becomes the concatenation of:
        //   best subarray ending at i-1
        //   +
        //   best subarray starting at i+1
        //
        // This is exactly "maximum subarray sum with one deletion".
        for (int i = 1; i <= n - 2; i++) {
            long candidate = endHere[i - 1] + startHere[i + 1];
            answer = Math.max(answer, candidate);
        }

        // Case 2:
        // The moved element a[i] is INCLUDED in the final chosen subarray.
        //
        // After moving a[i] to some later position, the chosen subarray can end with a[i].
        // Before that moved element, the chosen subarray consists of:
        //   - optionally, a best subarray ending at i-1
        //   - followed immediately by
        //   - optionally, a best subarray starting at i+1
        //
        // Because the moved element must go to a strictly later position, i must not be the last index.
        //
        // We allow either side to be empty by taking max(0, ...).
        for (int i = 0; i <= n - 2; i++) {
            long left = (i > 0) ? Math.max(0L, endHere[i - 1]) : 0L;
            long right = Math.max(0L, startHere[i + 1]);
            long candidate = left + right + a[i];
            answer = Math.max(answer, candidate);
        }

        return answer;
    }

    /**
     * A convenience wrapper matching the problem wording.
     *
     * @param profits the array of projected profit contributions
     * @return the maximum achievable contiguous subarray sum after at most one forward transfer
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long solve(int[] profits) {
        return maximumProfitAfterOneForwardTransfer(profits);
    }

    /**
     * Demonstrates the solution on the sample test cases from the problem statement.
     *
     * Expected:
     * - [5, -100, 6, 7] -> 18
     * - [8, -3, 4, -2, 5] -> 15
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstration call
     * Space complexity: O(n) per demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] profits1 = {5, -100, 6, 7};
        long result1 = solution.solve(profits1);
        System.out.println("Input: " + Arrays.toString(profits1));
        System.out.println("Output: " + result1);
        System.out.println("Expected: 18");
        System.out.println();

        int[] profits2 = {8, -3, 4, -2, 5};
        long result2 = solution.solve(profits2);
        System.out.println("Input: " + Arrays.toString(profits2));
        System.out.println("Output: " + result2);
        System.out.println("Expected: 15");
        System.out.println();

        int[] profits3 = {-5};
        long result3 = solution.solve(profits3);
        System.out.println("Input: " + Arrays.toString(profits3));
        System.out.println("Output: " + result3);
        System.out.println("Expected: -5");
        System.out.println();

        int[] profits4 = {1, 2, 3};
        long result4 = solution.solve(profits4);
        System.out.println("Input: " + Arrays.toString(profits4));
        System.out.println("Output: " + result4);
        System.out.println("Expected: 6");
        System.out.println();

        int[] profits5 = {10, -1, -1, 10};
        long result5 = solution.solve(profits5);
        System.out.println("Input: " + Arrays.toString(profits5));
        System.out.println("Output: " + result5);
        System.out.println("Expected: 20");
    }
}