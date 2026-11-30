import java.util.*;

/*
Problem Title: Minimum Cost to Schedule Study Topics with Adjacent Overlap Penalty

Problem Description:
You are preparing a study plan for the next n days. On day i, you must choose exactly one topic from a list of available topics for that day. Choosing topic j on day i gives a base effort cost costs[i][j]. However, switching between topics across consecutive days may create extra review overhead. This overhead is described by a matrix penalty where penalty[a][b] is the additional cost incurred if you study topic a on one day and topic b on the next day. The same topic can be chosen on consecutive days, and penalty[a][a] may be zero or nonzero.

Your task is to compute the minimum total cost to build a valid n-day study plan. The total cost is the sum of all chosen base effort costs plus the overlap penalties between every pair of consecutive days.

More formally, if plan[i] is the chosen topic index for day i, then minimize:

sum(costs[i][plan[i]]) for all days i
+ sum(penalty[plan[i-1]][plan[i]]) for all i from 1 to n - 1.

Return the minimum possible total cost.

Constraints:
- 1 <= n <= 200
- 1 <= m <= 100, where m is the number of topics available each day
- costs.length == n
- costs[i].length == m for all i
- penalty.length == m
- penalty[a].length == m for all a
- 0 <= costs[i][j] <= 10^6
- 0 <= penalty[a][b] <= 10^6

Notes:
- The examples in the prompt contain inconsistent explanations and outputs.
- The algorithm implemented below follows the formal mathematical definition of the problem,
  which is the source of truth.
- For the provided sample arrays:
  Example 1 actually evaluates to 6.
  Example 2 actually evaluates to 15.
*/

public class Solution {

    /**
     * Computes the minimum total study plan cost using dynamic programming.
     *
     * The core idea:
     * dp[i][j] = minimum total cost to finish scheduling days 0..i,
     *            with topic j chosen on day i.
     *
     * Transition:
     * dp[i][j] = costs[i][j] + min over all previous topics p:
     *            dp[i - 1][p] + penalty[p][j]
     *
     * Base case:
     * dp[0][j] = costs[0][j]
     *
     * Final answer:
     * min over all topics j of dp[n - 1][j]
     *
     * @param costs base effort cost matrix where costs[i][j] is the cost of choosing topic j on day i
     * @param penalty transition penalty matrix where penalty[a][b] is the extra cost from topic a to topic b
     * @return the minimum possible total cost across all valid n-day study plans
     * Time complexity: O(n * m^2)
     * Space complexity: O(m)
     */
    public long minTotalCost(int[][] costs, int[][] penalty) {
        validateInput(costs, penalty);

        int n = costs.length;
        int m = costs[0].length;

        // prev[j] will store the minimum total cost after processing the previous day,
        // with topic j chosen on that previous day.
        long[] prev = new long[m];

        // Base case for day 0:
        // If we choose topic j on the first day, there is no previous day,
        // so the total cost is simply the base cost of that choice.
        for (int j = 0; j < m; j++) {
            prev[j] = costs[0][j];
        }

        // Process each next day one by one.
        for (int day = 1; day < n; day++) {
            // curr[j] will represent the minimum total cost after scheduling up to "day",
            // ending with topic j on this day.
            long[] curr = new long[m];
            Arrays.fill(curr, Long.MAX_VALUE);

            // Try every possible topic for the current day.
            for (int currentTopic = 0; currentTopic < m; currentTopic++) {
                // We want:
                // curr[currentTopic] = costs[day][currentTopic] +
                //                      min over previousTopic:
                //                      prev[previousTopic] + penalty[previousTopic][currentTopic]

                long bestPreviousTransition = Long.MAX_VALUE;

                // Check all topics that could have been chosen on the previous day.
                for (int previousTopic = 0; previousTopic < m; previousTopic++) {
                    long candidate = prev[previousTopic] + penalty[previousTopic][currentTopic];
                    if (candidate < bestPreviousTransition) {
                        bestPreviousTransition = candidate;
                    }
                }

                // Add today's base cost after finding the cheapest valid transition into currentTopic.
                curr[currentTopic] = bestPreviousTransition + costs[day][currentTopic];
            }

            // Move the current day results into prev so they become the "previous day"
            // for the next iteration.
            prev = curr;
        }

        // After all days are processed, the answer is the minimum value among all topics
        // that could be chosen on the last day.
        long answer = Long.MAX_VALUE;
        for (long value : prev) {
            answer = Math.min(answer, value);
        }

        return answer;
    }

    /**
     * Computes the minimum total study plan cost and also reconstructs one optimal topic sequence.
     * This method is useful for demonstration and debugging because it shows not only the minimum
     * cost but also one actual plan that achieves that cost.
     *
     * @param costs base effort cost matrix where costs[i][j] is the cost of choosing topic j on day i
     * @param penalty transition penalty matrix where penalty[a][b] is the extra cost from topic a to topic b
     * @return a Result object containing the minimum cost and one optimal topic plan
     * Time complexity: O(n * m^2)
     * Space complexity: O(n * m)
     */
    public Result minTotalCostWithPlan(int[][] costs, int[][] penalty) {
        validateInput(costs, penalty);

        int n = costs.length;
        int m = costs[0].length;

        // dp[day][topic] = minimum total cost up to this day if we end with "topic" on this day.
        long[][] dp = new long[n][m];

        // parent[day][topic] = which topic was chosen on the previous day to achieve dp[day][topic].
        // This allows us to reconstruct one optimal path at the end.
        int[][] parent = new int[n][m];

        // Initialize parent for day 0 with -1 because there is no previous day.
        for (int topic = 0; topic < m; topic++) {
            parent[0][topic] = -1;
        }

        // Base case for day 0.
        for (int topic = 0; topic < m; topic++) {
            dp[0][topic] = costs[0][topic];
        }

        // Fill the DP table day by day.
        for (int day = 1; day < n; day++) {
            for (int currentTopic = 0; currentTopic < m; currentTopic++) {
                long best = Long.MAX_VALUE;
                int bestPreviousTopic = -1;

                // Try every possible topic from the previous day.
                for (int previousTopic = 0; previousTopic < m; previousTopic++) {
                    long candidate = dp[day - 1][previousTopic] + penalty[previousTopic][currentTopic];

                    if (candidate < best) {
                        best = candidate;
                        bestPreviousTopic = previousTopic;
                    }
                }

                dp[day][currentTopic] = best + costs[day][currentTopic];
                parent[day][currentTopic] = bestPreviousTopic;
            }
        }

        // Find the best ending topic on the last day.
        long minCost = Long.MAX_VALUE;
        int lastTopic = -1;
        for (int topic = 0; topic < m; topic++) {
            if (dp[n - 1][topic] < minCost) {
                minCost = dp[n - 1][topic];
                lastTopic = topic;
            }
        }

        // Reconstruct the chosen topics by walking backward using the parent table.
        int[] plan = new int[n];
        int current = lastTopic;
        for (int day = n - 1; day >= 0; day--) {
            plan[day] = current;
            current = parent[day][current];
        }

        return new Result(minCost, plan);
    }

    /**
     * Validates the input matrices to ensure they satisfy the structural requirements
     * of the problem.
     *
     * @param costs base effort cost matrix
     * @param penalty transition penalty matrix
     * @return nothing; throws an exception if the input is invalid
     * Time complexity: O(n + m)
     * Space complexity: O(1)
     */
    public void validateInput(int[][] costs, int[][] penalty) {
        if (costs == null || costs.length == 0) {
            throw new IllegalArgumentException("costs must be non-null and contain at least one day.");
        }
        if (costs[0] == null || costs[0].length == 0) {
            throw new IllegalArgumentException("Each day must contain at least one topic.");
        }

        int n = costs.length;
        int m = costs[0].length;

        for (int i = 0; i < n; i++) {
            if (costs[i] == null || costs[i].length != m) {
                throw new IllegalArgumentException("All rows in costs must be non-null and have the same length.");
            }
        }

        if (penalty == null || penalty.length != m) {
            throw new IllegalArgumentException("penalty must be a non-null square matrix of size m x m.");
        }

        for (int i = 0; i < m; i++) {
            if (penalty[i] == null || penalty[i].length != m) {
                throw new IllegalArgumentException("penalty must be a non-null square matrix of size m x m.");
            }
        }
    }

    /**
     * Helper method to print a matrix in a beginner-friendly format.
     *
     * @param matrix the matrix to print
     * @return nothing
     * Time complexity: O(rows * cols)
     * Space complexity: O(1), ignoring output buffering
     */
    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            System.out.println(Arrays.toString(row));
        }
    }

    /**
     * Demonstrates the solution on sample inputs.
     *
     * Important note:
     * The prompt's sample outputs are inconsistent with the formal problem definition.
     * This main method prints the mathematically correct results produced by the dynamic
     * programming algorithm.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demo inputs, excluding the algorithm calls
     * Space complexity: O(1), excluding the algorithm's internal memory usage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[][] costs1 = {
            {4, 1, 7},
            {2, 3, 6},
            {5, 2, 4}
        };
        int[][] penalty1 = {
            {0, 5, 1},
            {2, 0, 3},
            {4, 1, 0}
        };

        System.out.println("Example 1:");
        System.out.println("Costs:");
        printMatrix(costs1);
        System.out.println("Penalty:");
        printMatrix(penalty1);

        long answer1 = solution.minTotalCost(costs1, penalty1);
        Result result1 = solution.minTotalCostWithPlan(costs1, penalty1);

        System.out.println("Minimum total cost = " + answer1);
        System.out.println("One optimal plan    = " + Arrays.toString(result1.plan));
        System.out.println("Verified cost       = " + result1.minCost);
        System.out.println();

        int[][] costs2 = {
            {3, 8},
            {6, 1},
            {4, 7},
            {2, 5}
        };
        int[][] penalty2 = {
            {0, 4},
            {3, 0}
        };

        System.out.println("Example 2:");
        System.out.println("Costs:");
        printMatrix(costs2);
        System.out.println("Penalty:");
        printMatrix(penalty2);

        long answer2 = solution.minTotalCost(costs2, penalty2);
        Result result2 = solution.minTotalCostWithPlan(costs2, penalty2);

        System.out.println("Minimum total cost = " + answer2);
        System.out.println("One optimal plan    = " + Arrays.toString(result2.plan));
        System.out.println("Verified cost       = " + result2.minCost);
        System.out.println();

        int[][] costs3 = {
            {5, 2, 9},
            {1, 4, 3}
        };
        int[][] penalty3 = {
            {0, 2, 1},
            {2, 0, 5},
            {3, 1, 0}
        };

        System.out.println("Additional Example:");
        System.out.println("Costs:");
        printMatrix(costs3);
        System.out.println("Penalty:");
        printMatrix(penalty3);

        long answer3 = solution.minTotalCost(costs3, penalty3);
        Result result3 = solution.minTotalCostWithPlan(costs3, penalty3);

        System.out.println("Minimum total cost = " + answer3);
        System.out.println("One optimal plan    = " + Arrays.toString(result3.plan));
        System.out.println("Verified cost       = " + result3.minCost);
    }

    /**
     * Simple container class used to return both the minimum cost and one optimal plan.
     */
    public static class Result {
        long minCost;
        int[] plan;

        /**
         * Creates a result object.
         *
         * @param minCost the minimum total cost
         * @param plan one optimal topic sequence
         */
        public Result(long minCost, int[] plan) {
            this.minCost = minCost;
            this.plan = plan;
        }
    }
}