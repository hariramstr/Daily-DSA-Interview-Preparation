/*
Minimum Cost to Restore a Corrupted Command Ribbon

Problem Description:
A robotics lab stores movement instructions on a long command ribbon. Each cell of the ribbon should contain one of the characters 'L', 'R', or 'S', representing turn left, turn right, or stay straight. Due to transmission damage, some cells are corrupted and appear as '?'. You are given a string ribbon of length n consisting of 'L', 'R', 'S', and '?'. You are also given a 3 x 3 integer matrix cost, where cost[a][b] is the transition penalty for placing command b immediately after command a. The commands are indexed in the order L=0, R=1, S=2.

Your task is to replace every '?' with one of the three commands so that the total transition penalty of the final ribbon is minimized. The total penalty is the sum of penalties for every adjacent pair in the final string. Fixed characters cannot be changed. Return the minimum possible total penalty.

For example, if the final ribbon is LRSL, the total cost is:
cost[L][R] + cost[R][S] + cost[S][L]

This is a global optimization problem: choosing the cheapest character for one position may force expensive transitions later, so greedy methods do not work in general.

Constraints:
- 1 <= n <= 200000
- ribbon[i] is one of 'L', 'R', 'S', '?'
- cost.length == 3
- cost[i].length == 3
- 0 <= cost[i][j] <= 10^9
- The answer fits in a 64-bit signed integer
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n * 3 * 3), which simplifies to O(n)
    Space Complexity: O(3), because we only keep DP values for the previous position and the current position

    Idea:
    We use dynamic programming.

    Let dp[c] mean:
    "the minimum total penalty for processing the ribbon up to the current position,
    if the current position is assigned command c"

    Since there are only 3 possible commands (L, R, S), each position only needs 3 states.

    Transition:
    If previous position used command p and current position uses command c,
    then the new cost is:
        previousBest[p] + cost[p][c]

    We take the minimum over all valid previous commands p.

    We must also respect fixed characters:
    - If ribbon[i] is 'L', only state L is allowed at position i
    - If ribbon[i] is 'R', only state R is allowed
    - If ribbon[i] is 'S', only state S is allowed
    - If ribbon[i] is '?', all three states are allowed
    */
    public long MinimumCost(string ribbon, int[][] cost)
    {
        int n = ribbon.Length;

        // A very large number used as "infinity".
        // We choose a value safely below long.MaxValue so that adding a cost
        // will not overflow.
        long inf = long.MaxValue / 4;

        // prev[x] = minimum cost after processing the previous position,
        //           with previous position assigned command x.
        long[] prev = new long[3];

        // curr[x] = minimum cost after processing the current position,
        //           with current position assigned command x.
        long[] curr = new long[3];

        // Initialize all previous states to infinity first.
        for (int i = 0; i < 3; i++)
        {
            prev[i] = inf;
        }

        // Base case: position 0 has no left neighbor, so it contributes no transition cost.
        // We only need to mark which commands are allowed at the first position.
        for (int c = 0; c < 3; c++)
        {
            if (IsAllowed(ribbon[0], c))
            {
                prev[c] = 0;
            }
        }

        // Process positions from left to right.
        for (int i = 1; i < n; i++)
        {
            // Reset current row to infinity before computing new values.
            for (int c = 0; c < 3; c++)
            {
                curr[c] = inf;
            }

            // Try every possible command c for the current position.
            for (int c = 0; c < 3; c++)
            {
                // If the ribbon has a fixed character here and c does not match it,
                // then this state is invalid and must be skipped.
                if (!IsAllowed(ribbon[i], c))
                {
                    continue;
                }

                // To place command c at position i, we must come from some valid
                // command p at position i - 1.
                for (int p = 0; p < 3; p++)
                {
                    // If previous state was impossible, skip it.
                    if (prev[p] == inf)
                    {
                        continue;
                    }

                    // Transition:
                    // total cost = best cost ending with p before + penalty of p -> c
                    long candidate = prev[p] + cost[p][c];

                    // Keep the best possible way to end current position with c.
                    if (candidate < curr[c])
                    {
                        curr[c] = candidate;
                    }
                }
            }

            // Move current row into previous row for the next iteration.
            // We swap references instead of copying values to keep the code efficient.
            var temp = prev;
            prev = curr;
            curr = temp;
        }

        // After processing the full ribbon, the answer is the minimum among
        // all valid ending commands.
        long answer = Math.Min(prev[0], Math.Min(prev[1], prev[2]));
        return answer;
    }

    // Converts command index to meaning:
    // 0 -> L
    // 1 -> R
    // 2 -> S
    //
    // This helper checks whether a given ribbon character can be assigned
    // the command represented by index.
    private bool IsAllowed(char ch, int index)
    {
        if (ch == '?')
        {
            return true;
        }

        return (ch == 'L' && index == 0)
            || (ch == 'R' && index == 1)
            || (ch == 'S' && index == 2);
    }
}

// Demo code

var solution = new Solution();

// Example 1
string ribbon1 = "L?S?";
int[][] cost1 =
{
    new[] { 5, 1, 4 },
    new[] { 2, 3, 6 },
    new[] { 7, 2, 1 }
};
long result1 = solution.MinimumCost(ribbon1, cost1);
Console.WriteLine(result1); // Expected: 7

// Example 2
string ribbon2 = "??";
int[][] cost2 =
{
    new[] { 8, 2, 5 },
    new[] { 1, 7, 4 },
    new[] { 3, 6, 9 }
};
long result2 = solution.MinimumCost(ribbon2, cost2);
Console.WriteLine(result2); // Expected: 1

// Additional small sanity check:
// Single character ribbon has no adjacent pairs, so cost is always 0
string ribbon3 = "?";
int[][] cost3 =
{
    new[] { 1, 2, 3 },
    new[] { 4, 5, 6 },
    new[] { 7, 8, 9 }
};
long result3 = solution.MinimumCost(ribbon3, cost3);
Console.WriteLine(result3); // Expected: 0