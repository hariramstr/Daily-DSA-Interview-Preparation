/*
Problem Title: Maximum Reward from Skipping Adjacent Garden Plots

Problem Description:
A community garden has a row of plots, and each plot can produce a certain reward if harvested today.
However, harvesting two adjacent plots on the same day is not allowed because the irrigation system
cannot support neighboring plots being used together.

You are given an integer array plots where plots[i] is the reward earned by harvesting the i-th plot.
Return the maximum total reward you can collect without harvesting two adjacent plots.

This is a classic decision-at-each-position dynamic programming problem. For every plot, you can either:
1. Skip it, keeping the best reward from previous plots, or
2. Harvest it, which means you must skip the previous plot.

Your task is to compute the maximum possible reward.

Constraints:
- 1 <= plots.length <= 100
- 0 <= plots[i] <= 1000

Example 1:
Input: plots = [3, 2, 5, 10, 7]
Output: 15
Explanation: Harvest plots with rewards 3, 5, and 7. Their total reward is 15, and no two chosen plots are adjacent.

Example 2:
Input: plots = [4, 1, 1, 9]
Output: 13
Explanation: Harvest the 1st and 4th plots for a total of 4 + 9 = 13.

Notes:
- If there is only one plot, the answer is simply its reward.
- Some plots may have reward 0, and skipping them may be optimal.
- An O(n) dynamic programming solution is expected, and it can be optimized to O(1) extra space.
*/

import java.util.*;

public class Solution {

    /**
     * Computes the maximum total reward that can be collected without choosing
     * two adjacent garden plots.
     *
     * This method uses dynamic programming with O(1) extra space.
     * At each plot, we decide between:
     * - skipping the current plot, or
     * - harvesting the current plot and adding its reward to the best result
     *   from two plots back.
     *
     * @param plots an array where plots[i] is the reward from the i-th plot
     * @return the maximum reward obtainable without harvesting adjacent plots
     * Time complexity: O(n), where n is the number of plots
     * Space complexity: O(1), excluding input storage
     */
    public int maxReward(int[] plots) {
        // Defensive handling for null or empty input.
        // The problem guarantees at least one element, but this makes the method safer.
        if (plots == null || plots.length == 0) {
            return 0;
        }

        // If there is only one plot, the best we can do is harvest it.
        if (plots.length == 1) {
            return plots[0];
        }

        // prevTwo stores the best answer up to index i - 2.
        // Initially, before processing any plot, that value is 0.
        int prevTwo = 0;

        // prevOne stores the best answer up to index i - 1.
        // Before the loop starts, we have not processed any plot yet, so this is also 0.
        int prevOne = 0;

        // Process each plot from left to right.
        for (int reward : plots) {
            // Option 1: skip the current plot.
            // If we skip it, the best total remains whatever we had up to the previous plot.
            int skipCurrent = prevOne;

            // Option 2: harvest the current plot.
            // If we harvest it, we cannot harvest the previous plot,
            // so we add the current reward to the best total from two plots back.
            int takeCurrent = prevTwo + reward;

            // The best answer including this position is the better of:
            // - skipping the current plot
            // - harvesting the current plot
            int currentBest = Math.max(skipCurrent, takeCurrent);

            // Move the sliding window forward:
            // - old prevOne becomes new prevTwo
            // - currentBest becomes new prevOne
            prevTwo = prevOne;
            prevOne = currentBest;
        }

        // After processing all plots, prevOne holds the final answer.
        return prevOne;
    }

    /**
     * Computes the maximum total reward using a full dynamic programming array.
     *
     * This version is more explicit and beginner-friendly because it stores
     * the best answer for every position.
     *
     * dp[i] means:
     * the maximum reward obtainable from the first i plots.
     *
     * Transition:
     * dp[i] = max(
     *     dp[i - 1],                  // skip current plot
     *     dp[i - 2] + plots[i - 1]    // harvest current plot
     * )
     *
     * @param plots an array where plots[i] is the reward from the i-th plot
     * @return the maximum reward obtainable without harvesting adjacent plots
     * Time complexity: O(n), where n is the number of plots
     * Space complexity: O(n), for the DP array
     */
    public int maxRewardWithDPArray(int[] plots) {
        if (plots == null || plots.length == 0) {
            return 0;
        }

        int n = plots.length;

        // dp[i] represents the best answer using the first i plots.
        // So dp has size n + 1 to make indexing easier.
        int[] dp = new int[n + 1];

        // Base case:
        // With 0 plots, reward is 0.
        dp[0] = 0;

        // Base case:
        // With 1 plot, the best reward is simply that plot's reward.
        dp[1] = plots[0];

        // Fill the DP table from left to right.
        for (int i = 2; i <= n; i++) {
            // If we skip the current plot (which is plots[i - 1]),
            // then the best reward is the same as using the first i - 1 plots.
            int skipCurrent = dp[i - 1];

            // If we harvest the current plot,
            // then we must skip the previous one,
            // so we add plots[i - 1] to dp[i - 2].
            int takeCurrent = dp[i - 2] + plots[i - 1];

            // Choose the better of the two options.
            dp[i] = Math.max(skipCurrent, takeCurrent);
        }

        // The answer for all n plots is stored in dp[n].
        return dp[n];
    }

    /**
     * Converts an integer array to a readable string.
     *
     * @param array the input integer array
     * @return a string representation of the array
     * Time complexity: O(n), where n is the array length
     * Space complexity: O(n), due to string construction
     */
    public String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution on sample inputs from the problem statement
     * and prints the results.
     *
     * Also includes expected outputs so it is easy to verify correctness.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demo inputs shown here
     * Space complexity: O(1), excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1 from the problem statement:
        // plots = [3, 2, 5, 10, 7]
        // Best choice is 3 + 5 + 7 = 15
        int[] plots1 = {3, 2, 5, 10, 7};
        int result1 = solution.maxReward(plots1);
        System.out.println("Input: " + solution.arrayToString(plots1));
        System.out.println("Maximum reward: " + result1);
        System.out.println("Expected: 15");
        System.out.println();

        // Example 2 from the problem statement:
        // plots = [4, 1, 1, 9]
        // Best choice is 4 + 9 = 13
        int[] plots2 = {4, 1, 1, 9};
        int result2 = solution.maxReward(plots2);
        System.out.println("Input: " + solution.arrayToString(plots2));
        System.out.println("Maximum reward: " + result2);
        System.out.println("Expected: 13");
        System.out.println();

        // Additional demonstration: single plot
        int[] plots3 = {8};
        int result3 = solution.maxReward(plots3);
        System.out.println("Input: " + solution.arrayToString(plots3));
        System.out.println("Maximum reward: " + result3);
        System.out.println("Expected: 8");
        System.out.println();

        // Additional demonstration: includes zero values
        int[] plots4 = {0, 0, 10, 0, 5};
        int result4 = solution.maxReward(plots4);
        System.out.println("Input: " + solution.arrayToString(plots4));
        System.out.println("Maximum reward: " + result4);
        System.out.println("Expected: 15");
        System.out.println();

        // Show that both implementations produce the same result.
        System.out.println("Verification using DP array method:");
        System.out.println("Example 1: " + solution.maxRewardWithDPArray(plots1));
        System.out.println("Example 2: " + solution.maxRewardWithDPArray(plots2));
    }
}