/*
Title: Minimum Tokens to Unlock a Level Sequence

Problem Description:
A game platform stores a sequence of locked levels. You must unlock the levels from left to right,
starting at level 0 and finishing at level n - 1.

For each level i, you may use one of two unlock methods:
1. Pay its direct unlock cost direct[i] tokens.
2. Use a booster pack that starts at level i. If you activate the booster at level i,
   it costs boostCost[i] tokens and immediately unlocks level i and the next boostLen[i] - 1
   consecutive levels, as long as they exist.

You may choose any combination of direct unlocks and booster packs, but every level must be
unlocked in order. If a booster unlocks several levels, you skip paying for those covered levels
individually. Your goal is to minimize the total number of tokens spent to unlock the entire sequence.

Return the minimum total cost.

This is a dynamic programming problem because the cheapest way to finish from a given level depends
on the best cost of the remaining suffix after either paying directly or consuming a booster that
jumps forward.

Constraints:
- 1 <= n <= 100000
- direct.length == boostCost.length == boostLen.length == n
- 1 <= direct[i], boostCost[i] <= 1000000000
- 1 <= boostLen[i] <= n
- A booster that extends beyond the end of the array simply unlocks through the last level.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Explanation of the complexity:
    - We compute one DP value for each level index from right to left.
    - Each DP state does only O(1) work:
      * one option for direct unlock
      * one option for booster unlock
    - Therefore total time is linear in the number of levels.
    - We store a DP array of size n + 1, so space is also linear.
    */
    public long MinimumTokens(int[] direct, int[] boostCost, int[] boostLen)
    {
        // The number of levels in the sequence.
        int n = direct.Length;

        // dp[i] will store the minimum cost needed to unlock every level
        // starting from level i up to level n - 1.
        //
        // In other words:
        // - If we are currently standing at level i and all earlier levels are already handled,
        //   then dp[i] is the cheapest possible remaining cost.
        //
        // We use long instead of int because:
        // - Each individual cost can be as large as 1,000,000,000
        // - There can be up to 100,000 levels
        // - The total can therefore exceed the 32-bit integer range
        long[] dp = new long[n + 1];

        // Base case:
        // dp[n] means "there are no levels left to unlock".
        // If we are already past the last level, the remaining cost is 0.
        dp[n] = 0;

        // We fill the DP table from right to left.
        //
        // Why right to left?
        // Because the answer for dp[i] depends on future positions:
        // - dp[i + 1] if we unlock level i directly
        // - dp[nextIndex] if we use a booster starting at i
        //
        // Those future states must already be known before we compute dp[i].
        for (int i = n - 1; i >= 0; i--)
        {
            // ------------------------------------------------------------
            // Option 1: Unlock the current level directly
            // ------------------------------------------------------------
            //
            // If we pay direct[i], then:
            // - level i becomes unlocked
            // - the next level we still need to handle is i + 1
            //
            // So the total cost for this choice is:
            // direct[i] + best cost from i + 1 onward
            long directOption = (long)direct[i] + dp[i + 1];

            // ------------------------------------------------------------
            // Option 2: Use the booster starting at the current level
            // ------------------------------------------------------------
            //
            // The booster unlocks:
            // - level i
            // - and the next boostLen[i] - 1 levels
            //
            // So it covers exactly boostLen[i] consecutive levels starting at i,
            // unless it runs past the end of the array.
            //
            // The first level not covered by this booster is:
            // i + boostLen[i]
            //
            // But if that goes beyond n, we clamp it to n because there are
            // no levels after n - 1.
            int nextIndexAfterBooster = i + boostLen[i];
            if (nextIndexAfterBooster > n)
            {
                nextIndexAfterBooster = n;
            }

            // If we use the booster:
            // - we pay boostCost[i]
            // - then we continue optimally from the first uncovered level
            long boosterOption = (long)boostCost[i] + dp[nextIndexAfterBooster];

            // ------------------------------------------------------------
            // Choose the cheaper of the two valid actions
            // ------------------------------------------------------------
            //
            // This is the heart of the dynamic programming recurrence:
            //
            // dp[i] = min(
            //     direct[i] + dp[i + 1],
            //     boostCost[i] + dp[min(n, i + boostLen[i])]
            // )
            //
            // Why is this correct?
            // Because at level i, every valid strategy must begin with exactly one
            // of these two actions:
            // 1. unlock level i directly
            // 2. use the booster that starts at level i
            //
            // After making that first choice, the remaining suffix is an identical
            // smaller subproblem, which is exactly what dp stores.
            dp[i] = Math.Min(directOption, boosterOption);
        }

        // dp[0] is the minimum cost to unlock the entire sequence from the beginning.
        return dp[0];
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
int[] direct1 = { 4, 2, 7, 3 };
int[] boostCost1 = { 5, 6, 4, 10 };
int[] boostLen1 = { 2, 1, 2, 1 };

long result1 = solution.MinimumTokens(direct1, boostCost1, boostLen1);
Console.WriteLine("Example 1 Result: " + result1);

// Example 2
//
// Important note for learners:
// The long narrative in the prompt contains several candidate plans,
// some of which are explicitly shown to be invalid or suboptimal.
// The stated final expected output is 10, so we test against that input.
//
// Our DP computes the true minimum according to the rules.
int[] direct2 = { 3, 8, 2, 6, 1 };
int[] boostCost2 = { 10, 5, 9, 4, 7 };
int[] boostLen2 = { 3, 2, 2, 2, 1 };

long result2 = solution.MinimumTokens(direct2, boostCost2, boostLen2);
Console.WriteLine("Example 2 Result: " + result2);