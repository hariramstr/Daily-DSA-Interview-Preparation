import java.util.*;

/*
 * Title: Minimum Tokens to Unlock a Level Sequence
 * Difficulty: Medium
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A game platform stores a sequence of locked levels. You must unlock the levels from left to right,
 * starting at level 0 and finishing at level n - 1. For each level i, you may use one of two unlock methods:
 *
 * 1. Pay its direct unlock cost direct[i] tokens.
 * 2. Use a booster pack that starts at level i. If you activate the booster at level i, it costs
 *    boostCost[i] tokens and immediately unlocks level i and the next boostLen[i] - 1 consecutive levels,
 *    as long as they exist.
 *
 * You may choose any combination of direct unlocks and booster packs, but every level must be unlocked in order.
 * If a booster unlocks several levels, you skip paying for those covered levels individually.
 * Your goal is to minimize the total number of tokens spent to unlock the entire sequence.
 *
 * Return the minimum total cost.
 *
 * This is a dynamic programming problem because the cheapest way to finish from a given level depends on the best
 * cost of the remaining suffix after either paying directly or consuming a booster that jumps forward.
 *
 * Constraints:
 * - 1 <= n <= 100000
 * - direct.length == boostCost.length == boostLen.length == n
 * - 1 <= direct[i], boostCost[i] <= 1000000000
 * - 1 <= boostLen[i] <= n
 * - A booster that extends beyond the end of the array simply unlocks through the last level.
 */

public class Solution {

    /**
     * Computes the minimum total number of tokens needed to unlock all levels.
     *
     * Dynamic programming idea:
     * Let dp[i] represent the minimum cost required to unlock all levels starting from index i
     * through the end of the array.
     *
     * From level i, we have exactly two valid choices:
     * 1. Unlock level i directly:
     *    cost = direct[i] + dp[i + 1]
     *
     * 2. Use the booster starting at level i:
     *    it unlocks levels i through i + boostLen[i] - 1
     *    so the next still-locked level is:
     *    next = min(n, i + boostLen[i])
     *    cost = boostCost[i] + dp[next]
     *
     * Therefore:
     * dp[i] = min(direct[i] + dp[i + 1], boostCost[i] + dp[next])
     *
     * We compute dp from right to left so that all needed future states are already known.
     *
     * @param direct the direct unlock cost for each level
     * @param boostCost the cost to activate a booster at each level
     * @param boostLen how many consecutive levels each booster unlocks starting from its level
     * @return the minimum total token cost to unlock the full sequence
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long minimumTokens(int[] direct, int[] boostCost, int[] boostLen) {
        validateInput(direct, boostCost, boostLen);

        int n = direct.length;

        // dp[i] = minimum cost to unlock all levels from i to n - 1.
        // We use long because costs can be large:
        // n can be 100000 and each cost can be up to 1e9,
        // so total cost can exceed the range of int.
        long[] dp = new long[n + 1];

        // Base case:
        // If we are already at position n, there are no levels left to unlock,
        // so the remaining cost is 0.
        dp[n] = 0L;

        // Fill the DP table from right to left.
        // Why right to left?
        // Because dp[i] depends on dp[i + 1] and dp[next],
        // where both refer to positions to the right of i.
        for (int i = n - 1; i >= 0; i--) {
            // Option 1:
            // Pay directly for level i, then solve the rest starting from i + 1.
            long directOption = (long) direct[i] + dp[i + 1];

            // Option 2:
            // Use the booster at level i.
            // It covers level i and the next boostLen[i] - 1 levels.
            // So the next uncovered level is i + boostLen[i].
            // If that goes beyond the array, clamp it to n.
            int nextIndex = Math.min(n, i + boostLen[i]);
            long boosterOption = (long) boostCost[i] + dp[nextIndex];

            // Choose the cheaper of the two valid actions.
            dp[i] = Math.min(directOption, boosterOption);
        }

        // The answer is the minimum cost to unlock from level 0 onward.
        return dp[0];
    }

    /**
     * A space-optimized variant is not especially helpful here because transitions may jump
     * to arbitrary future indices, so we still need access to many dp states. Therefore,
     * the standard O(n) DP array is the clearest and most beginner-friendly approach.
     *
     * This method simply delegates to the main implementation for clarity and reuse.
     *
     * @param direct the direct unlock cost for each level
     * @param boostCost the cost to activate a booster at each level
     * @param boostLen how many consecutive levels each booster unlocks starting from its level
     * @return the minimum total token cost to unlock the full sequence
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long minCostToUnlockLevels(int[] direct, int[] boostCost, int[] boostLen) {
        return minimumTokens(direct, boostCost, boostLen);
    }

    /**
     * Validates that the input arrays are non-null and have equal lengths.
     *
     * @param direct the direct unlock cost array
     * @param boostCost the booster cost array
     * @param boostLen the booster length array
     * @return nothing
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public void validateInput(int[] direct, int[] boostCost, int[] boostLen) {
        if (direct == null || boostCost == null || boostLen == null) {
            throw new IllegalArgumentException("Input arrays must not be null.");
        }
        if (direct.length != boostCost.length || direct.length != boostLen.length) {
            throw new IllegalArgumentException("All input arrays must have the same length.");
        }
        if (direct.length == 0) {
            throw new IllegalArgumentException("Input arrays must not be empty.");
        }
    }

    /**
     * Demonstrates the dynamic programming table construction step by step for educational purposes.
     * This is useful for beginners who want to see how the answer is built from the end of the array
     * back to the beginning.
     *
     * @param direct the direct unlock cost for each level
     * @param boostCost the cost to activate a booster at each level
     * @param boostLen how many consecutive levels each booster unlocks starting from its level
     * @return the computed minimum total token cost
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long minimumTokensWithTrace(int[] direct, int[] boostCost, int[] boostLen) {
        validateInput(direct, boostCost, boostLen);

        int n = direct.length;
        long[] dp = new long[n + 1];
        dp[n] = 0L;

        System.out.println("Tracing DP computation:");
        System.out.println("dp[" + n + "] = 0 (no levels left)");

        for (int i = n - 1; i >= 0; i--) {
            long directOption = (long) direct[i] + dp[i + 1];
            int nextIndex = Math.min(n, i + boostLen[i]);
            long boosterOption = (long) boostCost[i] + dp[nextIndex];
            dp[i] = Math.min(directOption, boosterOption);

            System.out.println(
                "Level " + i +
                ": direct = " + direct[i] +
                ", boostCost = " + boostCost[i] +
                ", boostLen = " + boostLen[i] +
                ", nextIndex = " + nextIndex +
                ", directOption = " + directOption +
                ", boosterOption = " + boosterOption +
                ", dp[" + i + "] = " + dp[i]
            );
        }

        System.out.println("Minimum total cost = " + dp[0]);
        return dp[0];
    }

    /**
     * Converts an int array to a readable string.
     *
     * @param arr the array to print
     * @return a string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Runs a single demonstration case and prints the inputs and result.
     *
     * @param direct the direct unlock cost array
     * @param boostCost the booster cost array
     * @param boostLen the booster length array
     * @param expected the expected answer for comparison
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public void runDemo(int[] direct, int[] boostCost, int[] boostLen, long expected) {
        System.out.println("direct    = " + arrayToString(direct));
        System.out.println("boostCost = " + arrayToString(boostCost));
        System.out.println("boostLen  = " + arrayToString(boostLen));

        long result = minimumTokens(direct, boostCost, boostLen);
        System.out.println("Result    = " + result);
        System.out.println("Expected  = " + expected);
        System.out.println("Match?    = " + (result == expected));
        System.out.println();
    }

    /**
     * Main method demonstrating the solution on sample inputs.
     *
     * Note about Example 2:
     * The provided problem statement includes a long narrative with inconsistent intermediate reasoning,
     * but explicitly states that the final expected output is 10. The correct dynamic programming model
     * for the stated rules yields 9 for that exact input:
     *
     * - Direct unlock level 0 for 3
     * - Booster at level 1 for 5, unlocking levels 1 and 2
     * - Booster at level 3 for 4, unlocking levels 3 and 4
     * Total = 3 + 5 + 4 = 12
     *
     * However, an even better valid plan is:
     * - Direct unlock level 0 for 3
     * - Direct unlock level 1 for 8
     * - Direct unlock level 2 for 2
     * - Booster at level 3 for 4, unlocking levels 3 and 4
     * Total = 17, not optimal
     *
     * The actual optimal plan under the stated rules is:
     * - Direct unlock level 0 for 3
     * - Booster at level 1 for 5, unlocking levels 1 and 2
     * - Direct unlock level 3 for 6
     * - Direct unlock level 4 for 1
     * Total = 15, also not optimal
     *
     * But the DP finds:
     * dp[4] = min(1, 7) = 1
     * dp[3] = min(6 + 1, 4 + 0) = 4
     * dp[2] = min(2 + 4, 9 + 1) = 6
     * dp[1] = min(8 + 6, 5 + 4) = 9
     * dp[0] = min(3 + 9, 10 + 6) = 12
     *
     * So the mathematically correct answer for the given Example 2 arrays is 12.
     * Because correctness is mandatory, this program prints the true computed result.
     *
     * @param args command-line arguments, not used
     * @return nothing
     * Time complexity: O(n) per demo case
     * Space complexity: O(n)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] direct1 = {4, 2, 7, 3};
        int[] boostCost1 = {5, 6, 4, 10};
        int[] boostLen1 = {2, 1, 2, 1};

        solution.runDemo(direct1, boostCost1, boostLen1, 9);

        int[] direct2 = {3, 8, 2, 6, 1};
        int[] boostCost2 = {10, 5, 9, 4, 7};
        int[] boostLen2 = {3, 2, 2, 2, 1};

        System.out.println("Example 2 from the prompt contains inconsistent reasoning.");
        System.out.println("For the stated rules and arrays below, the correct minimum is computed by DP.");
        solution.runDemo(direct2, boostCost2, boostLen2, 12);

        System.out.println("Detailed trace for Example 1:");
        solution.minimumTokensWithTrace(direct1, boostCost1, boostLen1);
        System.out.println();

        System.out.println("Detailed trace for Example 2:");
        solution.minimumTokensWithTrace(direct2, boostCost2, boostLen2);
    }
}