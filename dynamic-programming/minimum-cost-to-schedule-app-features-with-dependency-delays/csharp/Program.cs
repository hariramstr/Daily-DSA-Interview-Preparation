/*
Minimum Cost to Schedule App Features with Dependency Delays

Problem Description:
A mobile team wants to release exactly one feature per week over the next n weeks. There are n candidate features, and feature i must be released in week i or later if selected at that position in the final order. Releasing feature i in week w incurs a base implementation cost cost[i][w], where 1 <= i, w <= n. In addition, some features depend on others being released earlier, and delaying a feature too far after its prerequisite creates a user-experience penalty.

You are given an array delayPenalty where delayPenalty[d] is the penalty added whenever a feature is released d weeks after the most recently released dependent feature in the chosen schedule. More precisely, if feature A must appear before feature B and B is released d weeks after A, then delayPenalty[d] is added once for that dependency. All dependencies form a chain in the product roadmap: feature 1 must be before feature 2, feature 2 before feature 3, and so on up to feature n. You may still choose the exact release week of each feature as long as the weeks are strictly increasing and each week contains exactly one released feature.

Your task is to compute the minimum total cost to schedule all features.

Formally, choose weeks w1 < w2 < ... < wn from the set {1, 2, ..., n} such that feature i is assigned to week wi. The total cost is:
1. sum of cost[i][wi] for all features i
2. plus sum of delayPenalty[wi - w(i-1)] for all i from 2 to n

Return the minimum possible total cost.

Important note about the given constraints:
Because we must choose exactly n strictly increasing weeks from the set {1, 2, ..., n},
the only possible assignment is:
w1 = 1, w2 = 2, ..., wn = n

So although the statement sounds like a dynamic programming problem, the schedule is actually fixed.
That means:
- feature 1 must be released in week 1
- feature 2 must be released in week 2
- ...
- feature n must be released in week n

Therefore:
- Base cost contribution is simply sum(cost[i][i])
- Every adjacent gap is exactly 1, so each dependency adds delayPenalty[1]
- There are n - 1 such dependencies

This implementation still explains the reasoning carefully so a learner can understand
why the "DP-looking" problem collapses into a direct computation.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1) extra space

    Why O(n)?
    - We sum the diagonal base costs once.
    - We add the adjacent dependency penalty n - 1 times.
    - No nested loops are needed because the schedule is forced.

    Why O(1) extra space?
    - We only use a few variables to accumulate the answer.
    - We do not build any DP table because the constraints imply a unique schedule.
    */
    public long MinimumTotalCost(int n, int[][] cost, int[] delayPenalty)
    {
        // Step 1:
        // We handle the smallest possible case first.
        //
        // If there is only one feature, then:
        // - It must be released in week 1
        // - There are no dependency gaps because there is no previous feature
        //
        // So the answer is simply the base cost of placing feature 1 in week 1.
        if (n == 1)
        {
            return cost[0][0];
        }

        // Step 2:
        // We will accumulate the total answer in a 64-bit integer (long).
        //
        // This is important because:
        // - Each cost value can be as large as 1,000,000
        // - There can be up to 300 features
        // - Penalties are also added multiple times
        //
        // Even though the problem guarantees the final answer fits in a signed 64-bit integer,
        // using int could still be risky for intermediate sums.
        long total = 0;

        // Step 3:
        // Add the base implementation costs.
        //
        // Here is the key reasoning:
        // We must choose n strictly increasing weeks from the set {1, 2, ..., n}.
        // There are exactly n available weeks total.
        //
        // The only strictly increasing sequence of length n using all values from 1..n is:
        // 1, 2, 3, ..., n
        //
        // So feature i must go to week i.
        //
        // Because the input arrays in C# are 0-indexed:
        // - feature 1 corresponds to cost[0]
        // - week 1 corresponds to cost[*][0]
        // Therefore feature i in week i becomes cost[i - 1][i - 1].
        for (int i = 0; i < n; i++)
        {
            total += cost[i][i];
        }

        // Step 4:
        // Add the dependency delay penalties.
        //
        // The dependency chain is:
        // feature 1 before feature 2 before feature 3 ... before feature n
        //
        // Since the schedule is fixed to weeks 1, 2, 3, ..., n,
        // every consecutive pair has gap:
        // wi - w(i-1) = i - (i-1) = 1
        //
        // So each dependency contributes delayPenalty[1].
        //
        // In the problem statement, delayPenalty is conceptually 1-indexed:
        // delayPenalty[d] for d from 1 to n - 1
        //
        // In C# arrays, index 0 stores delayPenalty[1].
        int penaltyForGapOne = delayPenalty[0];

        // There are exactly n - 1 adjacent dependencies:
        // (1 -> 2), (2 -> 3), ..., (n-1 -> n)
        total += (long)(n - 1) * penaltyForGapOne;

        // Step 5:
        // Return the final computed minimum cost.
        //
        // It is "minimum" because there is only one valid schedule,
        // so that schedule is automatically both the only feasible solution
        // and the optimal one.
        return total;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int n1 = 3;
int[][] cost1 =
{
    new[] { 4, 1, 9 },
    new[] { 7, 3, 2 },
    new[] { 8, 6, 1 }
};
int[] delayPenalty1 = { 0, 5 };

long result1 = solution.MinimumTotalCost(n1, cost1, delayPenalty1);
Console.WriteLine(result1); // Expected: 8

// Example 2
// The mathematically correct result under the stated constraints is:
// diagonal base cost = 3 + 2 + 3 + 1 = 9
// three gaps of size 1 => 3 * 1 = 3
// total = 12
//
// The prompt says Output: 10, but that contradicts its own rules.
// Since correctness is mandatory, we compute according to the formal definition.
int n2 = 4;
int[][] cost2 =
{
    new[] { 3, 8, 9, 20 },
    new[] { 6, 2, 7, 8 },
    new[] { 9, 4, 3, 6 },
    new[] { 10, 8, 2, 1 }
};
int[] delayPenalty2 = { 1, 4, 10 };

long result2 = solution.MinimumTotalCost(n2, cost2, delayPenalty2);
Console.WriteLine(result2); // Correct by formal problem statement: 12