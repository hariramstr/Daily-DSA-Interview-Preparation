import java.util.*;

/*
 * Title: Closest Fare Pair for a Round Trip
 * Difficulty: Medium
 * Topic: Two Pointers
 *
 * Problem Description:
 * You are planning a round trip using two separate lists of ticket prices.
 * The first list, outbound, contains prices for flights leaving your city,
 * and the second list, returnFare, contains prices for flights coming back.
 * Both lists are sorted in non-decreasing order. You are also given an integer
 * budget representing the maximum total amount you want to spend.
 *
 * Choose exactly one price from outbound and exactly one price from returnFare
 * such that their sum is as close as possible to budget without exceeding it.
 * Return the total price of the best pair. If no valid pair exists, return -1.
 *
 * If multiple pairs produce the same best total price, you only need to return
 * that total, not the actual pair.
 *
 * The solution should be efficient enough for large inputs, so a brute-force
 * O(n * m) approach may not pass. This problem is intended to test whether you
 * can use a two-pointer strategy on sorted arrays to shrink the search space
 * intelligently.
 *
 * Constraints:
 * - 1 <= outbound.length, returnFare.length <= 200000
 * - 1 <= outbound[i], returnFare[i] <= 1000000000
 * - 1 <= budget <= 2000000000
 * - outbound is sorted in non-decreasing order
 * - returnFare is sorted in non-decreasing order
 *
 * Example 1:
 * Input: outbound = [90, 120, 140, 200], returnFare = [80, 110, 130], budget = 250
 * Output: 250
 * Explanation: The pair 120 + 130 = 250 exactly matches the budget, so it is the best possible answer.
 *
 * Example 2:
 * Input: outbound = [150, 180, 220], returnFare = [90, 100, 140], budget = 200
 * Output: -1
 * Explanation: Every possible pair exceeds the budget, so there is no valid round-trip combination.
 */

public class Solution {

    /**
     * Finds the maximum possible total fare formed by choosing exactly one value
     * from outbound and exactly one value from returnFare such that:
     * 1) the total does not exceed budget
     * 2) the total is as large as possible
     *
     * This method uses the classic two-pointer technique on two sorted arrays.
     *
     * @param outbound the sorted array of outbound flight fares
     * @param returnFare the sorted array of return flight fares
     * @param budget the maximum allowed total fare
     * @return the best total fare not exceeding budget, or -1 if no valid pair exists
     *
     * Time complexity: O(n + m), where n is outbound.length and m is returnFare.length
     * Space complexity: O(1), ignoring input storage
     */
    public int closestFarePair(int[] outbound, int[] returnFare, int budget) {
        // Defensive check:
        // Although the problem guarantees valid input sizes, adding this makes the
        // method safer and easier for beginners to understand in real-world usage.
        if (outbound == null || returnFare == null || outbound.length == 0 || returnFare.length == 0) {
            return -1;
        }

        // We will use two pointers:
        // - i starts at the beginning of outbound (smallest outbound fare)
        // - j starts at the end of returnFare (largest return fare)
        //
        // Why this works:
        // Because both arrays are sorted.
        // If the current sum is too large, we must reduce it, so we move j left.
        // If the current sum is valid (<= budget), it is a candidate answer,
        // and to possibly get closer to budget, we move i right to try a larger outbound fare.
        int i = 0;
        int j = returnFare.length - 1;

        // best stores the best valid total found so far.
        // Start with -1 to represent "no valid pair found yet".
        int best = -1;

        // Continue while both pointers are within valid bounds.
        while (i < outbound.length && j >= 0) {
            // Use long for the addition to avoid any accidental overflow during summation,
            // even though the final valid answer fits in int under the given constraints.
            long sum = (long) outbound[i] + returnFare[j];

            // Case 1: sum is within budget.
            if (sum <= budget) {
                // This is a valid round-trip total.
                // Since we want the largest valid total, update best if this sum is better.
                if (sum > best) {
                    best = (int) sum;
                }

                // Important optimization:
                // Because outbound is sorted, moving i to the right increases or keeps the same
                // outbound fare. Since current sum is valid, a larger outbound fare may produce
                // a larger valid sum, possibly closer to budget.
                i++;

                // If we already matched the budget exactly, this is the best possible answer.
                // No sum can exceed budget, and no valid sum can be better than an exact match.
                if (best == budget) {
                    return best;
                }
            } else {
                // Case 2: sum exceeds budget.
                // Since returnFare[j] is too large when paired with outbound[i],
                // we must reduce the sum by moving j left to a smaller return fare.
                j--;
            }
        }

        // If no valid pair was found, best remains -1.
        return best;
    }

    /**
     * Helper method to print an integer array in a beginner-friendly format.
     *
     * @param arr the array to print
     * @return a string representation of the array
     *
     * Time complexity: O(n), where n is arr.length
     * Space complexity: O(n) due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(1) for the fixed demo setup, excluding the called algorithm
     * Space complexity: O(1), excluding input arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        // outbound = [90, 120, 140, 200]
        // returnFare = [80, 110, 130]
        // budget = 250
        //
        // Valid pairs include:
        // 90 + 80 = 170
        // 90 + 110 = 200
        // 90 + 130 = 220
        // 120 + 80 = 200
        // 120 + 110 = 230
        // 120 + 130 = 250  <-- exact match, best possible
        // 140 + 80 = 220
        // 140 + 110 = 250  <-- also exact match
        // 140 + 130 = 270  (too large)
        // 200 + anything is too large except none fit under 250
        //
        // Expected output: 250
        int[] outbound1 = {90, 120, 140, 200};
        int[] returnFare1 = {80, 110, 130};
        int budget1 = 250;
        int result1 = solution.closestFarePair(outbound1, returnFare1, budget1);

        System.out.println("Example 1");
        System.out.println("Outbound: " + solution.arrayToString(outbound1));
        System.out.println("Return:   " + solution.arrayToString(returnFare1));
        System.out.println("Budget:   " + budget1);
        System.out.println("Best total fare: " + result1);
        System.out.println();

        // Example 2
        // outbound = [150, 180, 220]
        // returnFare = [90, 100, 140]
        // budget = 200
        //
        // Smallest possible pair is 150 + 90 = 240, which already exceeds 200.
        // Therefore, no valid pair exists.
        //
        // Expected output: -1
        int[] outbound2 = {150, 180, 220};
        int[] returnFare2 = {90, 100, 140};
        int budget2 = 200;
        int result2 = solution.closestFarePair(outbound2, returnFare2, budget2);

        System.out.println("Example 2");
        System.out.println("Outbound: " + solution.arrayToString(outbound2));
        System.out.println("Return:   " + solution.arrayToString(returnFare2));
        System.out.println("Budget:   " + budget2);
        System.out.println("Best total fare: " + result2);
        System.out.println();

        // Additional quick demonstration
        int[] outbound3 = {50, 75, 100};
        int[] returnFare3 = {20, 30, 60, 90};
        int budget3 = 130;
        int result3 = solution.closestFarePair(outbound3, returnFare3, budget3);

        System.out.println("Additional Demo");
        System.out.println("Outbound: " + solution.arrayToString(outbound3));
        System.out.println("Return:   " + solution.arrayToString(returnFare3));
        System.out.println("Budget:   " + budget3);
        System.out.println("Best total fare: " + result3);
    }
}