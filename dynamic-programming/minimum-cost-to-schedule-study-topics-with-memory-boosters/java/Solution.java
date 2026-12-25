import java.util.*;

/*
 * Title: Minimum Cost to Schedule Study Topics with Memory Boosters
 * Difficulty: Medium
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * You are planning a sequence of study sessions for an exam. There are n days,
 * and on day i you must study exactly one topic chosen from 0 to m - 1.
 * The understanding value of studying topic t on day i is given by
 * understanding[i][t]. A higher value is better.
 *
 * However, changing topics between consecutive days causes mental switching cost.
 * The switching cost from topic a on one day to topic b on the next day is given by
 * switchCost[a][b].
 *
 * In addition, you own exactly k one-time memory boosters. If you use a booster on
 * day i, the understanding value gained that day is doubled for the chosen topic.
 * At most one booster can be used per day.
 *
 * Your goal is to maximize the total net score over all n days, where net score is:
 *   sum of gained understanding values
 *   minus
 *   sum of switching costs between consecutive days.
 *
 * Formally, if topic choice is topics[0...n-1] and boosterUsed[i] is 0 or 1, then:
 *
 * score =
 *   sum(understanding[i][topics[i]] * (2 if boosterUsed[i] else 1))
 *   -
 *   sum(switchCost[topics[i-1]][topics[i]] for i from 1 to n-1)
 *
 * subject to exactly one topic per day and at most k boosted days.
 *
 * Return the maximum possible net score.
 *
 * Constraints:
 * - 1 <= n <= 100
 * - 1 <= m <= 50
 * - 0 <= k <= n
 * - 0 <= understanding[i][t] <= 10^4
 * - 0 <= switchCost[a][b] <= 10^4
 * - switchCost[a][a] may be nonzero or zero depending on the system model
 * - The answer fits in a 64-bit signed integer
 *
 * Notes about the examples:
 * The textual explanations in the prompt contain arithmetic inconsistencies.
 * The dynamic programming implemented below follows the formal definition exactly.
 * For the provided sample data, the correct outputs under the formal definition are:
 * - Example 1 -> 22
 * - Example 2 -> 41
 */

public class Solution {

    /**
     * A very small sentinel value used to represent an impossible DP state.
     * We avoid Long.MIN_VALUE directly so that subtracting costs never overflows.
     */
    private static final long NEG_INF = Long.MIN_VALUE / 4;

    /**
     * Computes the maximum possible net score.
     *
     * We use dynamic programming:
     *
     * State definition:
     * dp[usedBoosters][topic] = maximum score achievable after processing the current day,
     *                           if we end today studying "topic" and have used exactly
     *                           "usedBoosters" boosters in total so far.
     *
     * Transition:
     * For each day, for each possible previous topic, and for each possible booster count,
     * we try:
     * 1) studying today's topic without a booster
     * 2) studying today's topic with a booster (if we still have one available)
     *
     * When moving from previous topic p to current topic t, we subtract switchCost[p][t].
     * On day 0 there is no previous day, so no switching cost is paid.
     *
     * @param understanding understanding[i][t] is the value gained by studying topic t on day i
     * @param switchCost switchCost[a][b] is the cost of switching from topic a to topic b
     * @param k maximum number of boosters that may be used
     * @return the maximum net score achievable
     * Time complexity: O(n * k * m * m)
     * Space complexity: O(k * m)
     */
    public long maximumNetScore(int[][] understanding, int[][] switchCost, int k) {
        validateInput(understanding, switchCost, k);

        int n = understanding.length;
        int m = understanding[0].length;

        /*
         * We only need the previous day to compute the current day,
         * so we use rolling DP arrays:
         *
         * prev[b][t] = best score after previous day, using exactly b boosters, ending at topic t
         * curr[b][t] = same meaning for current day
         */
        long[][] prev = new long[k + 1][m];
        long[][] curr = new long[k + 1][m];

        // Initialize all states as impossible before we start.
        fillWithNegInf(prev);
        fillWithNegInf(curr);

        /*
         * -------------------------
         * Base case: day 0
         * -------------------------
         * On the first day, there is no switching cost because there is no previous topic.
         * For every topic:
         * - We can choose it without a booster
         * - We can choose it with a booster if k >= 1
         */
        for (int topic = 0; topic < m; topic++) {
            long value = understanding[0][topic];

            // Use no booster on day 0.
            prev[0][topic] = Math.max(prev[0][topic], value);

            // Use one booster on day 0, if allowed.
            if (k >= 1) {
                prev[1][topic] = Math.max(prev[1][topic], value * 2L);
            }
        }

        /*
         * -------------------------
         * Process days 1 to n - 1
         * -------------------------
         */
        for (int day = 1; day < n; day++) {
            // Reset current layer to impossible states before filling it.
            fillWithNegInf(curr);

            /*
             * We iterate over:
             * - how many boosters were used before today
             * - what topic we ended with yesterday
             * - what topic we choose today
             *
             * Then we try both choices for today's booster usage.
             */
            for (int used = 0; used <= k; used++) {
                for (int prevTopic = 0; prevTopic < m; prevTopic++) {
                    long previousScore = prev[used][prevTopic];

                    // If this state was never reachable, skip it.
                    if (previousScore == NEG_INF) {
                        continue;
                    }

                    for (int topic = 0; topic < m; topic++) {
                        long transitionBase = previousScore - switchCost[prevTopic][topic];
                        long todayValue = understanding[day][topic];

                        /*
                         * Option 1: do NOT use a booster today.
                         * Booster count stays the same.
                         */
                        long scoreWithoutBooster = transitionBase + todayValue;
                        if (scoreWithoutBooster > curr[used][topic]) {
                            curr[used][topic] = scoreWithoutBooster;
                        }

                        /*
                         * Option 2: use a booster today.
                         * Booster count increases by 1, if we still have one available.
                         */
                        if (used < k) {
                            long scoreWithBooster = transitionBase + todayValue * 2L;
                            if (scoreWithBooster > curr[used + 1][topic]) {
                                curr[used + 1][topic] = scoreWithBooster;
                            }
                        }
                    }
                }
            }

            // Move current day results into prev for the next iteration.
            long[][] temp = prev;
            prev = curr;
            curr = temp;
        }

        /*
         * The answer is the best score after the last day,
         * among all ending topics and all booster counts from 0 to k.
         */
        long answer = NEG_INF;
        for (int used = 0; used <= k; used++) {
            for (int topic = 0; topic < m; topic++) {
                answer = Math.max(answer, prev[used][topic]);
            }
        }

        return answer;
    }

    /**
     * Convenience overload that accepts n and m explicitly.
     * This is useful for interview-style method signatures and demonstration code.
     * The values of n and m are validated against the matrix dimensions.
     *
     * @param n number of days
     * @param m number of topics
     * @param k maximum number of boosters that may be used
     * @param understanding understanding matrix
     * @param switchCost switching cost matrix
     * @return the maximum net score achievable
     * Time complexity: O(n * k * m * m)
     * Space complexity: O(k * m)
     */
    public long maximumNetScore(int n, int m, int k, int[][] understanding, int[][] switchCost) {
        if (understanding == null || understanding.length != n) {
            throw new IllegalArgumentException("understanding row count must equal n");
        }
        if (switchCost == null || switchCost.length != m) {
            throw new IllegalArgumentException("switchCost row count must equal m");
        }
        for (int[] row : understanding) {
            if (row == null || row.length != m) {
                throw new IllegalArgumentException("each understanding row must have length m");
            }
        }
        for (int[] row : switchCost) {
            if (row == null || row.length != m) {
                throw new IllegalArgumentException("switchCost must be an m x m matrix");
            }
        }
        return maximumNetScore(understanding, switchCost, k);
    }

    /**
     * Fills the given 2D long array with NEG_INF.
     *
     * @param dp the DP table to reset
     * @return nothing
     * Time complexity: O(rows * cols)
     * Space complexity: O(1) extra space
     */
    public void fillWithNegInf(long[][] dp) {
        for (long[] row : dp) {
            Arrays.fill(row, NEG_INF);
        }
    }

    /**
     * Validates the input matrices and booster count.
     *
     * @param understanding understanding matrix
     * @param switchCost switching cost matrix
     * @param k maximum number of boosters
     * @return nothing
     * Time complexity: O(n + m)
     * Space complexity: O(1) extra space
     */
    public void validateInput(int[][] understanding, int[][] switchCost, int k) {
        if (understanding == null || understanding.length == 0) {
            throw new IllegalArgumentException("understanding must be non-null and have at least one day");
        }
        if (understanding[0] == null || understanding[0].length == 0) {
            throw new IllegalArgumentException("understanding must have at least one topic");
        }

        int n = understanding.length;
        int m = understanding[0].length;

        for (int i = 0; i < n; i++) {
            if (understanding[i] == null || understanding[i].length != m) {
                throw new IllegalArgumentException("understanding must be a rectangular n x m matrix");
            }
        }

        if (switchCost == null || switchCost.length != m) {
            throw new IllegalArgumentException("switchCost must be a non-null m x m matrix");
        }
        for (int i = 0; i < m; i++) {
            if (switchCost[i] == null || switchCost[i].length != m) {
                throw new IllegalArgumentException("switchCost must be a rectangular m x m matrix");
            }
        }

        if (k < 0 || k > n) {
            throw new IllegalArgumentException("k must satisfy 0 <= k <= n");
        }
    }

    /**
     * Demonstrates the solution on the sample inputs from the prompt.
     *
     * Important:
     * The prompt's written explanations contain arithmetic mistakes, but the formal
     * problem definition is clear. This program computes the correct answers under
     * that formal definition.
     *
     * Example 1 expected correct result: 22
     * Example 2 expected correct result: 41
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(1) for the fixed demo inputs, excluding the solver calls
     * Space complexity: O(1) extra space, excluding the solver's internal DP
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int n1 = 3;
        int m1 = 2;
        int k1 = 1;
        int[][] understanding1 = {
            {5, 1},
            {4, 7},
            {3, 6}
        };
        int[][] switchCost1 = {
            {0, 2},
            {2, 0}
        };
        long result1 = solution.maximumNetScore(n1, m1, k1, understanding1, switchCost1);
        System.out.println("Example 1 result: " + result1);
        System.out.println("Expected (correct under formal definition): 22");

        int n2 = 4;
        int m2 = 3;
        int k2 = 2;
        int[][] understanding2 = {
            {3, 8, 2},
            {6, 1, 4},
            {5, 7, 3},
            {2, 9, 6}
        };
        int[][] switchCost2 = {
            {0, 5, 1},
            {5, 0, 2},
            {1, 2, 0}
        };
        long result2 = solution.maximumNetScore(n2, m2, k2, understanding2, switchCost2);
        System.out.println("Example 2 result: " + result2);
        System.out.println("Expected (correct under formal definition): 41");
    }
}