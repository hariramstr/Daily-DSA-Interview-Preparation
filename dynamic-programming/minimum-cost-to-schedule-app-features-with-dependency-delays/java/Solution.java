import java.util.*;

/*
 * Title: Minimum Cost to Schedule App Features with Dependency Delays
 * Difficulty: Medium
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A mobile team wants to release exactly one feature per week over the next n weeks.
 * There are n candidate features, and feature i must be released in week i or later
 * if selected at that position in the final order. Releasing feature i in week w incurs
 * a base implementation cost cost[i][w], where 1 <= i, w <= n.
 *
 * In addition, some features depend on others being released earlier, and delaying a
 * feature too far after its prerequisite creates a user-experience penalty.
 *
 * You are given an array delayPenalty where delayPenalty[d] is the penalty added whenever
 * a feature is released d weeks after the most recently released dependent feature in the
 * chosen schedule. More precisely, if feature A must appear before feature B and B is
 * released d weeks after A, then delayPenalty[d] is added once for that dependency.
 *
 * All dependencies form a chain in the product roadmap:
 * feature 1 must be before feature 2, feature 2 before feature 3, and so on up to feature n.
 *
 * You may still choose the exact release week of each feature as long as the weeks are
 * strictly increasing and each week contains exactly one released feature.
 *
 * Formally, choose weeks w1 < w2 < ... < wn from the set {1, 2, ..., n} such that
 * feature i is assigned to week wi.
 *
 * The total cost is:
 * 1. sum of cost[i][wi] for all features i
 * 2. plus sum of delayPenalty[wi - w(i-1)] for all i from 2 to n
 *
 * Return the minimum possible total cost.
 *
 * Important observation:
 * Since we must choose n strictly increasing weeks from the set {1, 2, ..., n},
 * there is only one possible choice:
 * w1 = 1, w2 = 2, ..., wn = n
 *
 * Therefore:
 * - every feature i must be scheduled in week i
 * - every consecutive gap is exactly 1
 *
 * So the answer is simply:
 * sum(cost[i][i]) for i = 1..n
 * + (n - 1) * delayPenalty[1]
 *
 * The problem statement mentions dynamic programming, but under the exact constraints
 * given here, the schedule is fixed. We still present the logic in a very clear,
 * step-by-step way and also include a DP-style verification method for educational purposes.
 */

public class Solution {

    /**
     * Computes the minimum total cost using the key observation that the schedule is fixed.
     *
     * <p>Because we must assign exactly n features to exactly n weeks, using strictly increasing
     * weeks chosen from the set {1, 2, ..., n}, the only possible assignment is:
     * feature 1 -> week 1, feature 2 -> week 2, ..., feature n -> week n.
     *
     * <p>So the total cost is:
     * <ul>
     *   <li>Base cost: cost[0][0] + cost[1][1] + ... + cost[n-1][n-1]</li>
     *   <li>Delay penalties: for each adjacent pair, the gap is 1, so add delayPenalty[0]
     *       exactly (n - 1) times</li>
     * </ul>
     *
     * @param n the number of features and also the number of weeks
     * @param cost the base cost matrix, where cost[i][w] means the cost of releasing feature (i+1) in week (w+1)
     * @param delayPenalty the penalty array, where delayPenalty[d-1] stores the penalty for a gap of d weeks
     * @return the minimum possible total cost
     * Time complexity: O(n)
     * Space complexity: O(1) extra space
     */
    public long minimumTotalCost(int n, int[][] cost, int[] delayPenalty) {
        validateInput(n, cost, delayPenalty);

        long total = 0L;

        // Step 1:
        // Since the schedule is forced to be:
        // feature 1 -> week 1
        // feature 2 -> week 2
        // ...
        // feature n -> week n
        //
        // we simply add the diagonal of the cost matrix.
        for (int i = 0; i < n; i++) {
            total += cost[i][i];
        }

        // Step 2:
        // Every consecutive pair of scheduled features has a week gap of exactly 1.
        // There are (n - 1) such adjacent pairs:
        // (feature 1, feature 2), (feature 2, feature 3), ..., (feature n-1, feature n)
        //
        // The problem defines delayPenalty[d] conceptually for 1 <= d <= n-1.
        // In 0-based Java indexing, delayPenalty[0] corresponds to d = 1.
        if (n >= 2) {
            total += (long) (n - 1) * delayPenalty[0];
        }

        return total;
    }

    /**
     * Educational dynamic-programming-style method.
     *
     * <p>This method intentionally models the problem in a DP flavor, but because the schedule
     * is actually fixed under the given constraints, the DP collapses to a single path.
     *
     * <p>Let dp[i] represent the minimum cost after scheduling the first i features.
     * Since feature i must end up in week i in the only valid schedule:
     * <pre>
     * dp[1] = cost[1][1]
     * dp[i] = dp[i-1] + cost[i][i] + delayPenalty[1]   for i >= 2
     * </pre>
     *
     * <p>In 0-based Java indexing:
     * <pre>
     * dp[0] = cost[0][0]
     * dp[i] = dp[i-1] + cost[i][i] + delayPenalty[0]
     * </pre>
     *
     * @param n the number of features and weeks
     * @param cost the base cost matrix
     * @param delayPenalty the delay penalty array
     * @return the minimum possible total cost
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long minimumTotalCostDPStyle(int n, int[][] cost, int[] delayPenalty) {
        validateInput(n, cost, delayPenalty);

        long[] dp = new long[n];

        // Base case:
        // The first feature must be released in week 1.
        dp[0] = cost[0][0];

        // Transition:
        // For each next feature, the only valid next week is the matching week index.
        // The gap from the previous feature is always exactly 1.
        for (int i = 1; i < n; i++) {
            dp[i] = dp[i - 1] + cost[i][i] + delayPenalty[0];
        }

        return dp[n - 1];
    }

    /**
     * Validates the input dimensions and basic assumptions.
     *
     * @param n the number of features/weeks
     * @param cost the cost matrix
     * @param delayPenalty the delay penalty array
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public void validateInput(int n, int[][] cost, int[] delayPenalty) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be at least 1.");
        }
        if (cost == null || cost.length != n) {
            throw new IllegalArgumentException("cost must be a non-null n x n matrix.");
        }
        for (int i = 0; i < n; i++) {
            if (cost[i] == null || cost[i].length != n) {
                throw new IllegalArgumentException("cost must be a non-null n x n matrix.");
            }
        }
        if (n == 1) {
            // For n = 1, there are no gaps, so delayPenalty may be empty or null by interpretation.
            if (delayPenalty == null) {
                return;
            }
            return;
        }
        if (delayPenalty == null || delayPenalty.length < 1) {
            throw new IllegalArgumentException("delayPenalty must define at least the penalty for gap 1 when n >= 2.");
        }
    }

    /**
     * Runs a sample test case and prints both the optimized and DP-style results.
     *
     * @param n the number of features/weeks
     * @param cost the cost matrix
     * @param delayPenalty the delay penalty array
     * @param label a human-readable label for the test case
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(n) due to the DP-style method
     */
    public void runAndPrintExample(int n, int[][] cost, int[] delayPenalty, String label) {
        long answer1 = minimumTotalCost(n, cost, delayPenalty);
        long answer2 = minimumTotalCostDPStyle(n, cost, delayPenalty);

        System.out.println(label);
        System.out.println("Optimized result: " + answer1);
        System.out.println("DP-style result: " + answer2);
        System.out.println();
    }

    /**
     * Demonstrates the solution on sample inputs from the prompt.
     *
     * <p>Important note about Example 2:
     * The prompt's stated output is 10, but based on the exact rules written in the problem,
     * the schedule is fixed to weeks (1, 2, 3, 4), so the total is:
     * 3 + 2 + 3 + 1 + 1 + 1 + 1 = 12.
     *
     * <p>Therefore, the mathematically correct result under the provided formal definition is 12.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(n) per example
     * Space complexity: O(n) per example due to the DP-style demonstration
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int n1 = 3;
        int[][] cost1 = {
            {4, 1, 9},
            {7, 3, 2},
            {8, 6, 1}
        };
        int[] delayPenalty1 = {0, 5};

        solution.runAndPrintExample(n1, cost1, delayPenalty1, "Example 1");
        // Expected by the formal rules: 8

        int n2 = 4;
        int[][] cost2 = {
            {3, 8, 9, 20},
            {6, 2, 7, 8},
            {9, 4, 3, 6},
            {10, 8, 2, 1}
        };
        int[] delayPenalty2 = {1, 4, 10};

        solution.runAndPrintExample(n2, cost2, delayPenalty2, "Example 2");
        // Correct by the formal rules: 12

        int n3 = 1;
        int[][] cost3 = {
            {42}
        };
        int[] delayPenalty3 = {};

        solution.runAndPrintExample(n3, cost3, delayPenalty3, "Additional Example (n = 1)");
        // Expected: 42
    }
}