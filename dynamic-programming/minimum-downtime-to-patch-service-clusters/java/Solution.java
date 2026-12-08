/*
Minimum Downtime to Patch Service Clusters

Problem Description:
A company runs n service clusters in a fixed left-to-right order. You must patch every cluster exactly once.
Patching cluster i alone causes downtime cost downtime[i]. To reduce repeated setup work, you are allowed to
patch consecutive clusters as a batch. If you patch clusters j through i together in one batch, the total
downtime for that batch is max(downtime[j], downtime[j+1], ..., downtime[i]) + setupCost.

In other words, a batch pays one shared setup cost plus the largest downtime among clusters inside that batch.

Your task is to compute the minimum total downtime needed to patch all clusters.

You may split the array into any number of non-empty contiguous batches. Every cluster must belong to exactly
one batch, and batches cannot overlap or reorder clusters.

Return the minimum possible total downtime.

Constraints:
- 1 <= n <= 1000
- 1 <= downtime[i] <= 10^6
- 0 <= setupCost <= 10^6
- The answer fits in a 64-bit signed integer.

Examples:
1) downtime = [4, 2, 7, 3], setupCost = 2
   Optimal answer: 9
   Explanation:
   - Patching all four together costs max(4,2,7,3) + 2 = 7 + 2 = 9
   - Any split into multiple batches is not better

2) downtime = [1, 10, 1, 10], setupCost = 3
   Correct optimal answer: 13
   Explanation:
   - Patching all four together costs max(1,10,1,10) + 3 = 10 + 3 = 13
   - Any split into multiple batches costs at least as much or more

Dynamic Programming Idea:
Let dp[i] be the minimum total downtime needed to patch the first i clusters.
Then for every ending position i, we try every possible starting position j of the last batch.
If the last batch is clusters j..i-1 (0-based in the array), then:

dp[i] = min over j in [0..i-1] of:
        dp[j] + max(downtime[j..i-1]) + setupCost

Base case:
dp[0] = 0, because patching zero clusters costs nothing.

This leads to an O(n^2) dynamic programming solution, which is acceptable for n <= 1000.
*/

import java.util.*;

public class Solution {

    /**
     * Computes the minimum total downtime needed to patch all service clusters.
     *
     * Dynamic programming definition:
     * dp[i] = minimum cost to patch the first i clusters.
     *
     * For each i, we consider every possible last batch ending at cluster i - 1.
     * If that last batch starts at cluster j, then:
     * - the first j clusters cost dp[j]
     * - the last batch costs max(downtime[j..i-1]) + setupCost
     *
     * So:
     * dp[i] = min(dp[j] + max(downtime[j..i-1]) + setupCost) for all 0 <= j < i
     *
     * @param downtime the downtime cost of patching each cluster individually
     * @param setupCost the shared setup cost paid once per contiguous batch
     * @return the minimum possible total downtime to patch all clusters
     * Time complexity: O(n^2)
     * Space complexity: O(n)
     */
    public long minimumDowntime(int[] downtime, int setupCost) {
        int n = downtime.length;

        // dp[i] means:
        // "the minimum total downtime required to patch the first i clusters"
        //
        // Important indexing note:
        // - clusters are stored in downtime[0] to downtime[n - 1]
        // - dp has size n + 1 so that dp[0] can represent "no clusters patched yet"
        long[] dp = new long[n + 1];

        // We will initialize all states to a very large number,
        // because we are looking for minimum values.
        Arrays.fill(dp, Long.MAX_VALUE / 4);

        // Base case:
        // Patching zero clusters costs zero.
        dp[0] = 0L;

        // We now compute dp[1], dp[2], ..., dp[n] in order.
        // Each dp[i] depends only on earlier states dp[j] where j < i.
        for (int i = 1; i <= n; i++) {

            // maxInBatch will track the maximum downtime value in the candidate last batch.
            //
            // We will move j backward:
            // - when j = i - 1, the last batch is just [i - 1]
            // - when j = i - 2, the last batch is [i - 2 .. i - 1]
            // - ...
            // - when j = 0, the last batch is [0 .. i - 1]
            //
            // As we expand the batch leftward, we can update the maximum incrementally.
            int maxInBatch = 0;

            // Try every possible starting point j for the last batch.
            for (int j = i - 1; j >= 0; j--) {

                // Include downtime[j] into the current batch [j .. i - 1].
                // Since we are extending the batch one element to the left,
                // the new maximum is the max of the old maximum and downtime[j].
                maxInBatch = Math.max(maxInBatch, downtime[j]);

                // Cost of choosing clusters j..i-1 as the final batch:
                // 1) dp[j] = optimal cost for the first j clusters
                // 2) maxInBatch + setupCost = cost of the final batch
                long candidate = dp[j] + (long) maxInBatch + setupCost;

                // Keep the best (minimum) answer for dp[i].
                if (candidate < dp[i]) {
                    dp[i] = candidate;
                }
            }
        }

        // dp[n] is the answer for all n clusters.
        return dp[n];
    }

    /**
     * A helper method that prints the dynamic programming table construction
     * step by step for educational purposes.
     *
     * This is not required for solving the problem, but it is useful for beginners
     * to understand exactly how the algorithm arrives at the final answer.
     *
     * @param downtime the downtime cost of each cluster
     * @param setupCost the setup cost per batch
     * @return the final minimum total downtime after printing the full trace
     * Time complexity: O(n^2)
     * Space complexity: O(n)
     */
    public long minimumDowntimeWithTrace(int[] downtime, int setupCost) {
        int n = downtime.length;
        long[] dp = new long[n + 1];
        Arrays.fill(dp, Long.MAX_VALUE / 4);
        dp[0] = 0L;

        System.out.println("Tracing DP for downtime = " + Arrays.toString(downtime) + ", setupCost = " + setupCost);
        System.out.println("dp[0] = 0");

        for (int i = 1; i <= n; i++) {
            int maxInBatch = 0;
            System.out.println();
            System.out.println("Computing dp[" + i + "] -> minimum cost to patch first " + i + " clusters");

            for (int j = i - 1; j >= 0; j--) {
                maxInBatch = Math.max(maxInBatch, downtime[j]);
                long candidate = dp[j] + (long) maxInBatch + setupCost;

                System.out.println(
                    "  Last batch = clusters [" + j + ".." + (i - 1) + "]"
                    + ", batchMax = " + maxInBatch
                    + ", dp[" + j + "] = " + dp[j]
                    + ", candidate = " + dp[j] + " + " + maxInBatch + " + " + setupCost
                    + " = " + candidate
                );

                if (candidate < dp[i]) {
                    dp[i] = candidate;
                    System.out.println("    -> dp[" + i + "] updated to " + dp[i]);
                }
            }
        }

        System.out.println();
        System.out.println("Final dp array: " + Arrays.toString(dp));
        System.out.println("Answer = " + dp[n]);
        return dp[n];
    }

    /**
     * Runs sample demonstrations from the problem statement and prints the results.
     *
     * Note:
     * The second example's stated output in the prompt says 16, but the explanation
     * itself shows that patching all clusters together costs 13, which is smaller.
     * Therefore, the correct answer for that example is 13.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demonstrations shown here
     * Space complexity: O(1) excluding the arrays used for examples
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] downtime1 = {4, 2, 7, 3};
        int setupCost1 = 2;
        long result1 = solution.minimumDowntime(downtime1, setupCost1);
        System.out.println("Example 1:");
        System.out.println("downtime = " + Arrays.toString(downtime1));
        System.out.println("setupCost = " + setupCost1);
        System.out.println("Minimum total downtime = " + result1);
        System.out.println("Expected = 9");
        System.out.println();

        int[] downtime2 = {1, 10, 1, 10};
        int setupCost2 = 3;
        long result2 = solution.minimumDowntime(downtime2, setupCost2);
        System.out.println("Example 2:");
        System.out.println("downtime = " + Arrays.toString(downtime2));
        System.out.println("setupCost = " + setupCost2);
        System.out.println("Minimum total downtime = " + result2);
        System.out.println("Correct expected value based on the formula = 13");
        System.out.println();

        // Optional detailed trace for beginners on the first example.
        System.out.println("Detailed trace for Example 1:");
        solution.minimumDowntimeWithTrace(downtime1, setupCost1);
    }
}