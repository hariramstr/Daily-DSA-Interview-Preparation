/*
Title: Minimum Downtime to Patch Service Clusters
Difficulty: Medium
Topic: Dynamic Programming

Problem Description:
A company runs n service clusters in a fixed left-to-right order. You must patch every cluster exactly once.
Patching cluster i alone causes downtime cost downtime[i].

To reduce repeated setup work, you are allowed to patch consecutive clusters as a batch.
If you patch clusters j through i together in one batch, the total downtime for that batch is:

    max(downtime[j], downtime[j+1], ..., downtime[i]) + setupCost

In other words, a batch pays one shared setup cost plus the largest downtime among clusters inside that batch.

Your task is to compute the minimum total downtime needed to patch all clusters.

You may split the array into any number of non-empty contiguous batches.
Every cluster must belong to exactly one batch, and batches cannot overlap or reorder clusters.

Return the minimum possible total downtime.

Constraints:
- 1 <= n <= 1000
- 1 <= downtime[i] <= 10^6
- 0 <= setupCost <= 10^6
- The answer fits in a 64-bit signed integer.

Examples:
1)
Input: downtime = [4, 2, 7, 3], setupCost = 2
Correct minimum:
- All four together => max(4,2,7,3) + 2 = 7 + 2 = 9
Output: 9

2)
Input: downtime = [1, 10, 1, 10], setupCost = 3
Correct minimum:
- All four together => max(1,10,1,10) + 3 = 10 + 3 = 13
Output: 13
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n^2)
    Space Complexity: O(n)

    Explanation of complexity:
    - We compute dp[i], the minimum total downtime needed to patch the first i clusters.
    - For each ending position i, we try every possible starting position j of the last batch.
    - While moving j backward, we maintain the maximum downtime inside the current batch [j..i-1].
    - Because there are n choices for i and up to n choices for j, the total work is O(n^2).
    - The dp array stores n + 1 values, so space usage is O(n).
    */
    public long MinimumDowntime(int[] downtime, int setupCost)
    {
        int n = downtime.Length;

        // dp[i] will mean:
        // "the minimum total downtime needed to patch the first i clusters"
        //
        // Important indexing note:
        // - The input array uses 0-based indexing: downtime[0] ... downtime[n-1]
        // - dp uses a length of n + 1 so that dp[0] can represent "no clusters patched yet"
        //
        // This is a very common dynamic programming pattern because it makes transitions cleaner.
        long[] dp = new long[n + 1];

        // We want to minimize values, so initialize everything except dp[0]
        // to a very large number.
        //
        // Why not use long.MaxValue directly?
        // Because later we will add costs to previous dp values, and adding to long.MaxValue
        // could overflow. Using a safely smaller "infinity" avoids that problem.
        long INF = long.MaxValue / 4;

        for (int i = 1; i <= n; i++)
        {
            dp[i] = INF;
        }

        // Base case:
        // If there are zero clusters, the total downtime is zero because there is nothing to patch.
        dp[0] = 0;

        // We now build answers from left to right.
        //
        // For each i, we compute the best way to patch the first i clusters.
        // That means the last batch must end at cluster i - 1.
        for (int i = 1; i <= n; i++)
        {
            // This variable will track the maximum downtime in the current candidate batch.
            //
            // As we move j backward, the batch becomes [j..i-1].
            // Instead of recomputing max(downtime[j..i-1]) from scratch every time,
            // we update it incrementally:
            //
            // currentMax = max(currentMax, downtime[j])
            //
            // This makes each inner-loop step O(1), which is essential for O(n^2) total time.
            int currentMax = 0;

            // Try every possible starting point j for the last batch.
            //
            // If the last batch is [j..i-1], then:
            // - The cost before that batch is dp[j]
            // - The cost of that batch is max(downtime[j..i-1]) + setupCost
            //
            // So the candidate total is:
            //     dp[j] + currentMax + setupCost
            //
            // We take the minimum over all possible j.
            for (int j = i - 1; j >= 0; j--)
            {
                // Expand the batch one cluster to the left by including downtime[j].
                //
                // Why do this here?
                // Because the current candidate batch is [j..i-1].
                // As j decreases, we keep updating the maximum downtime inside that batch.
                currentMax = Math.Max(currentMax, downtime[j]);

                // Compute the total cost if we choose [j..i-1] as the final batch.
                //
                // dp[j] = best cost to patch clusters [0..j-1]
                // currentMax + setupCost = cost of patching clusters [j..i-1] together
                long candidate = dp[j] + currentMax + (long)setupCost;

                // Keep the best (smallest) total cost for the first i clusters.
                if (candidate < dp[i])
                {
                    dp[i] = candidate;
                }
            }
        }

        // The answer for all n clusters is stored in dp[n].
        return dp[n];
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] downtime1 = { 4, 2, 7, 3 };
int setupCost1 = 2;
long result1 = solution.MinimumDowntime(downtime1, setupCost1);
Console.WriteLine(result1); // Expected: 9

// Example 2
int[] downtime2 = { 1, 10, 1, 10 };
int setupCost2 = 3;
long result2 = solution.MinimumDowntime(downtime2, setupCost2);
Console.WriteLine(result2); // Expected: 13

// Additional small sanity checks

// Single cluster: must patch it as one batch
int[] downtime3 = { 5 };
int setupCost3 = 4;
long result3 = solution.MinimumDowntime(downtime3, setupCost3);
Console.WriteLine(result3); // Expected: 9

// Zero setup cost: all together costs just the maximum
int[] downtime4 = { 3, 1, 6, 2 };
int setupCost4 = 0;
long result4 = solution.MinimumDowntime(downtime4, setupCost4);
Console.WriteLine(result4); // Expected: 6