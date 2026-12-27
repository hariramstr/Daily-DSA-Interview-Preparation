/*
Title: Minimum Cost to Reserve Compute Slots With Idle Penalties

Problem Description:
A cloud platform offers compute capacity in numbered time slots from 0 to n - 1.
You are given an array demand of length n, where demand[i] is the amount of work
that must be processed during slot i.

To cover the workload, you may buy reservation blocks. A reservation block of length L
starting at slot i covers slots i, i+1, ..., i+L-1 and costs blockCost[L].
You may buy any number of blocks, and blocks may touch but must not overlap.
Every slot must be covered by exactly one chosen block.

For any chosen block covering slots i...j, you also pay an idle penalty equal to:
max(demand[i...j]) * (j - i + 1) - sum(demand[i...j])

Return the minimum total cost to cover all slots.

Constraints:
- 1 <= n <= 2000
- 1 <= demand[i] <= 10^6
- 1 <= blockCost.length <= n
- 1 <= blockCost[L] <= 10^6 for valid lengths L from 1 to blockCost.length
- You may only use block lengths that exist in blockCost
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n * m)
    - n = number of slots
    - m = number of available block lengths = blockCost.Length
    In the worst case m can equal n, so worst-case time is O(n^2).

    Space Complexity: O(n)
    - prefix sums use O(n)
    - dp uses O(n)
    - no O(n^2) table is stored
    */
    public long MinTotalCost(int[] demand, int[] blockCost)
    {
        int n = demand.Length;
        int maxAllowedLength = blockCost.Length;

        // prefixSum[k] will store the sum of demand[0..k-1].
        // This is a standard trick that lets us compute the sum of any subarray
        // demand[i..j] in O(1) time:
        // sum(i..j) = prefixSum[j + 1] - prefixSum[i]
        //
        // Why do we need this?
        // Because every candidate block needs:
        //   penalty = maxInBlock * length - sumInBlock
        // If we can get sumInBlock quickly, then each transition becomes efficient.
        long[] prefixSum = new long[n + 1];
        for (int i = 0; i < n; i++)
        {
            prefixSum[i + 1] = prefixSum[i] + demand[i];
        }

        // dp[i] = minimum total cost to cover slots starting from index i to the end.
        //
        // This is a classic dynamic programming definition for partitioning an array:
        // from position i, try every valid block length L that starts at i,
        // pay the cost of that block, then add the best answer for the remaining suffix.
        //
        // Base case:
        // dp[n] = 0
        // If we are already past the last slot, there is nothing left to cover.
        long[] dp = new long[n + 1];

        // Initialize with a very large number because we are taking minimums.
        const long INF = long.MaxValue / 4;
        for (int i = 0; i <= n; i++)
        {
            dp[i] = INF;
        }
        dp[n] = 0;

        // We fill dp from right to left.
        //
        // Why right to left?
        // Because dp[i] depends on dp[i + L], which refers to positions further right.
        // Those values must already be computed before we can compute dp[i].
        for (int i = n - 1; i >= 0; i--)
        {
            // As we extend the block from i to the right, we maintain the running maximum.
            //
            // This is important because the penalty depends on the maximum demand inside
            // the chosen block. Instead of recomputing the maximum from scratch for every
            // length, we update it incrementally:
            //   currentMax = max(currentMax, demand[end])
            //
            // This makes each starting position i process all lengths in O(m) time.
            int currentMax = 0;

            // Try every valid block length L that exists in blockCost.
            // blockCost is 0-based in C#, but the problem defines costs by 1-based length:
            // blockCost[0] is the cost for length 1
            // blockCost[1] is the cost for length 2
            // ...
            for (int length = 1; length <= maxAllowedLength && i + length <= n; length++)
            {
                int end = i + length - 1;

                // Update the maximum demand inside demand[i..end].
                if (demand[end] > currentMax)
                {
                    currentMax = demand[end];
                }

                // Compute the sum of demand[i..end] using prefix sums.
                long blockSum = prefixSum[end + 1] - prefixSum[i];

                // Compute the idle penalty for this block.
                //
                // If the block reserves capacity equal to the busiest slot for every slot
                // in the block, then total reserved capacity is:
                //   currentMax * length
                //
                // Actual used capacity is:
                //   blockSum
                //
                // So wasted capacity (idle penalty) is:
                //   currentMax * length - blockSum
                long penalty = (long)currentMax * length - blockSum;

                // Reservation cost for this block length.
                long reservationCost = blockCost[length - 1];

                // Total cost if we choose this block first:
                //   cost of this block + best cost for the remaining suffix
                long candidate = reservationCost + penalty + dp[i + length];

                // Keep the minimum over all valid first block choices.
                if (candidate < dp[i])
                {
                    dp[i] = candidate;
                }
            }
        }

        // dp[0] is the minimum cost to cover the entire array from slot 0 to slot n-1.
        return dp[0];
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] demand1 = { 3, 1, 2, 4 };
int[] blockCost1 = { 2, 5, 6, 9 };
long result1 = solution.MinTotalCost(demand1, blockCost1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 8

// Example 2
int[] demand2 = { 5, 5, 5, 5 };
int[] blockCost2 = { 4, 7, 9, 20 };
long result2 = solution.MinTotalCost(demand2, blockCost2);
Console.WriteLine("Example 2 Result: " + result2); // Correct minimum: 14

// Additional small demo
int[] demand3 = { 2, 7, 3 };
int[] blockCost3 = { 3, 5, 10 };
long result3 = solution.MinTotalCost(demand3, blockCost3);
Console.WriteLine("Additional Demo Result: " + result3);