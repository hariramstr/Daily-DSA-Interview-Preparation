import java.util.*;

/*
 * Title: Minimum Energy to Process Orders with Packaging Modes
 * Difficulty: Medium
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A fulfillment center must process a sequence of customer orders in the given order.
 * For each order, the machine can use exactly one of two packaging modes:
 * Standard or Reinforced.
 *
 * If order i is packed in Standard mode, it consumes standard[i] units of energy.
 * If it is packed in Reinforced mode, it consumes reinforced[i] units of energy.
 *
 * However, switching the machine's packaging mode between two consecutive orders is expensive.
 * If order i - 1 and order i are packed using different modes, an additional switchCost
 * units of energy are consumed for that transition. There is no switching cost before the first order.
 *
 * Your task is to compute the minimum total energy required to process all orders.
 *
 * This is not a reordering problem: the orders must remain in their original sequence.
 * You only choose which mode is used for each order. A correct solution should be efficient
 * enough for large input sizes.
 *
 * Constraints:
 * - 1 <= n <= 100000
 * - standard.length == reinforced.length == n
 * - 1 <= standard[i], reinforced[i] <= 1000000000
 * - 0 <= switchCost <= 1000000000
 * - The answer fits in a 64-bit signed integer.
 *
 * Example 1:
 * Input: standard = [4, 2, 7], reinforced = [3, 8, 2], switchCost = 5
 * Output: 13
 *
 * Example 2:
 * Input: standard = [6, 1, 6, 1], reinforced = [2, 9, 2, 9], switchCost = 3
 * Output: 14
 */

public class Solution {

    /**
     * Computes the minimum total energy required to process all orders.
     *
     * Dynamic programming idea:
     * For each order index i, we track two values:
     * 1. The minimum total energy if order i is processed in Standard mode.
     * 2. The minimum total energy if order i is processed in Reinforced mode.
     *
     * Transition:
     * - To end at Standard for order i:
     *   either previous order was Standard (no switch cost),
     *   or previous order was Reinforced (pay switch cost).
     *
     * - To end at Reinforced for order i:
     *   either previous order was Reinforced (no switch cost),
     *   or previous order was Standard (pay switch cost).
     *
     * Because each state only depends on the previous order, we only need O(1) extra space.
     *
     * @param standard the energy cost of processing each order in Standard mode
     * @param reinforced the energy cost of processing each order in Reinforced mode
     * @param switchCost the extra energy cost when switching modes between consecutive orders
     * @return the minimum possible total energy to process all orders in order
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public long minimumEnergy(int[] standard, int[] reinforced, int switchCost) {
        validateInput(standard, reinforced);

        int n = standard.length;

        // Base case for the very first order:
        // There is no previous order, so there is no switching cost yet.
        // If we choose Standard for order 0, total energy is simply standard[0].
        // If we choose Reinforced for order 0, total energy is simply reinforced[0].
        long dpStandard = standard[0];
        long dpReinforced = reinforced[0];

        // Process each remaining order from left to right.
        for (int i = 1; i < n; i++) {
            // If current order i is processed in Standard mode, there are two possibilities:
            //
            // 1) Previous order was also Standard:
            //    total = previous best ending in Standard + current Standard cost
            //
            // 2) Previous order was Reinforced:
            //    total = previous best ending in Reinforced + switchCost + current Standard cost
            //
            // We take the smaller of these two possibilities.
            long nextStandard = Math.min(
                    dpStandard + standard[i],
                    dpReinforced + (long) switchCost + standard[i]
            );

            // If current order i is processed in Reinforced mode, similarly:
            //
            // 1) Previous order was also Reinforced:
            //    total = previous best ending in Reinforced + current Reinforced cost
            //
            // 2) Previous order was Standard:
            //    total = previous best ending in Standard + switchCost + current Reinforced cost
            //
            // Again, take the minimum.
            long nextReinforced = Math.min(
                    dpReinforced + reinforced[i],
                    dpStandard + (long) switchCost + reinforced[i]
            );

            // Move the rolling DP window forward:
            // the "current" results become the "previous" results for the next iteration.
            dpStandard = nextStandard;
            dpReinforced = nextReinforced;
        }

        // After processing all orders, the answer is the better of:
        // - minimum energy ending in Standard
        // - minimum energy ending in Reinforced
        return Math.min(dpStandard, dpReinforced);
    }

    /**
     * A helper method that computes the same result using a full DP table.
     * This version is more explicit and educational, though it uses O(n) space.
     *
     * dp[i][0] = minimum energy to process orders 0..i, with order i in Standard mode
     * dp[i][1] = minimum energy to process orders 0..i, with order i in Reinforced mode
     *
     * @param standard the energy cost of processing each order in Standard mode
     * @param reinforced the energy cost of processing each order in Reinforced mode
     * @param switchCost the extra energy cost when switching modes between consecutive orders
     * @return the minimum possible total energy to process all orders in order
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long minimumEnergyWithTable(int[] standard, int[] reinforced, int switchCost) {
        validateInput(standard, reinforced);

        int n = standard.length;
        long[][] dp = new long[n][2];

        // Initialization for the first order.
        dp[0][0] = standard[0];
        dp[0][1] = reinforced[0];

        for (int i = 1; i < n; i++) {
            dp[i][0] = Math.min(
                    dp[i - 1][0] + standard[i],
                    dp[i - 1][1] + (long) switchCost + standard[i]
            );

            dp[i][1] = Math.min(
                    dp[i - 1][1] + reinforced[i],
                    dp[i - 1][0] + (long) switchCost + reinforced[i]
            );
        }

        return Math.min(dp[n - 1][0], dp[n - 1][1]);
    }

    /**
     * Validates the input arrays.
     *
     * @param standard the Standard mode costs
     * @param reinforced the Reinforced mode costs
     * @return nothing
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public void validateInput(int[] standard, int[] reinforced) {
        if (standard == null || reinforced == null) {
            throw new IllegalArgumentException("Input arrays must not be null.");
        }
        if (standard.length == 0 || reinforced.length == 0) {
            throw new IllegalArgumentException("Input arrays must not be empty.");
        }
        if (standard.length != reinforced.length) {
            throw new IllegalArgumentException("Input arrays must have the same length.");
        }
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * It also prints the expected values so the output can be visually verified.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) for each demonstration call
     * Space complexity: O(1) for the optimized method calls
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] standard1 = {4, 2, 7};
        int[] reinforced1 = {3, 8, 2};
        int switchCost1 = 5;

        long result1 = solution.minimumEnergy(standard1, reinforced1, switchCost1);
        System.out.println("Example 1 Result: " + result1);
        System.out.println("Example 1 Expected: 13");

        // Quick manual verification for Example 1:
        // Standard, Standard, Reinforced = 4 + 2 + 5 + 2 = 13
        // The DP should therefore return 13.

        // Example 2
        int[] standard2 = {6, 1, 6, 1};
        int[] reinforced2 = {2, 9, 2, 9};
        int switchCost2 = 3;

        long result2 = solution.minimumEnergy(standard2, reinforced2, switchCost2);
        System.out.println("Example 2 Result: " + result2);
        System.out.println("Example 2 Expected: 14");

        // Quick manual verification for Example 2:
        // Standard, Standard, Standard, Standard = 6 + 1 + 6 + 1 = 14
        // Other combinations such as alternating modes cost more because of repeated switch costs.
        // The DP should therefore return 14.

        // Optional: show that the table-based version matches the optimized version.
        long result1Table = solution.minimumEnergyWithTable(standard1, reinforced1, switchCost1);
        long result2Table = solution.minimumEnergyWithTable(standard2, reinforced2, switchCost2);

        System.out.println("Example 1 Table DP Result: " + result1Table);
        System.out.println("Example 2 Table DP Result: " + result2Table);
    }
}