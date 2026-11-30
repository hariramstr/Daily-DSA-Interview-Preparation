/*
Title: Minimum Cost to Schedule Study Topics with Adjacent Overlap Penalty

Problem Description:
You are preparing a study plan for the next n days. On day i, you must choose exactly one topic
from a list of available topics for that day. Choosing topic j on day i gives a base effort cost
costs[i][j]. However, switching between topics across consecutive days may create extra review
overhead. This overhead is described by a matrix penalty where penalty[a][b] is the additional
cost incurred if you study topic a on one day and topic b on the next day. The same topic can be
chosen on consecutive days, and penalty[a][a] may be zero or nonzero.

Your task is to compute the minimum total cost to build a valid n-day study plan. The total cost is:
1. The sum of all chosen base effort costs
2. Plus the overlap penalties between every pair of consecutive days

More formally, if plan[i] is the chosen topic index for day i, then minimize:

sum(costs[i][plan[i]]) for all days i
+ sum(penalty[plan[i-1]][plan[i]]) for all i from 1 to n - 1.

Constraints:
- 1 <= n <= 200
- 1 <= m <= 100
- costs.length == n
- costs[i].length == m for all i
- penalty.length == m
- penalty[a].length == m for all a
- 0 <= costs[i][j] <= 10^6
- 0 <= penalty[a][b] <= 10^6

Dynamic Programming Idea:
Let dp[i][j] represent the minimum total cost to finish day i while choosing topic j on that day.
Then:

dp[0][j] = costs[0][j]

For each later day i:
dp[i][j] = costs[i][j] + min over all previous topics p of (dp[i - 1][p] + penalty[p][j])

The answer is the minimum value in the last day's DP row.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    O(n * m * m)
    - There are n days.
    - For each day, we compute values for m possible current topics.
    - For each current topic, we try all m possible previous topics.

    Space Complexity:
    O(m)
    - We only keep the previous day's DP values and the current day's DP values.
    - This is enough because each day depends only on the immediately previous day.
    */
    public long MinTotalCost(int[][] costs, int[][] penalty)
    {
        // Step 1:
        // Read the basic dimensions of the problem.
        // n = number of days
        // m = number of topics available each day
        //
        // We assume the input is valid according to the problem constraints.
        int n = costs.Length;
        int m = costs[0].Length;

        // Step 2:
        // Create the DP array for the first day.
        //
        // Meaning of prev[j]:
        // "The minimum total cost after processing the current previous day,
        //  if we end that day by choosing topic j."
        //
        // On day 0, there is no previous day, so there is no transition penalty yet.
        // Therefore:
        // prev[j] = costs[0][j]
        long[] prev = new long[m];
        for (int j = 0; j < m; j++)
        {
            prev[j] = costs[0][j];
        }

        // Step 3:
        // Process each day from day 1 to day n - 1.
        //
        // For each day, we compute a new DP row called curr.
        // curr[j] will store the minimum total cost to finish this day
        // while choosing topic j today.
        for (int day = 1; day < n; day++)
        {
            long[] curr = new long[m];

            // Step 3a:
            // Try every possible topic j for the current day.
            for (int currentTopic = 0; currentTopic < m; currentTopic++)
            {
                // We want:
                // curr[currentTopic] = costs[day][currentTopic] +
                //                      min over previousTopic of
                //                      (prev[previousTopic] + penalty[previousTopic][currentTopic])
                //
                // Start with a very large number so any real candidate will be smaller.
                long best = long.MaxValue;

                // Step 3b:
                // Try every possible topic from the previous day.
                //
                // Why do we need this loop?
                // Because the transition penalty depends on BOTH:
                // - the topic chosen yesterday
                // - the topic chosen today
                //
                // So to know the best way to end today with currentTopic,
                // we must check all possible previous topics.
                for (int previousTopic = 0; previousTopic < m; previousTopic++)
                {
                    long candidate = prev[previousTopic] + penalty[previousTopic][currentTopic];

                    if (candidate < best)
                    {
                        best = candidate;
                    }
                }

                // Step 3c:
                // After finding the cheapest way to arrive at currentTopic from yesterday,
                // add today's base cost for choosing currentTopic.
                curr[currentTopic] = best + costs[day][currentTopic];
            }

            // Step 3d:
            // Move the current row into prev so it becomes the "previous day"
            // for the next iteration.
            //
            // This is the key space optimization:
            // we do NOT need the full n x m table because each row depends only
            // on the row immediately before it.
            prev = curr;
        }

        // Step 4:
        // After processing all days, the answer is the minimum value in prev,
        // because prev now represents the last day.
        //
        // Each prev[j] means:
        // "minimum total cost for all days, ending with topic j on the final day"
        //
        // Since the final topic can be anything, we take the minimum over all j.
        long answer = long.MaxValue;
        for (int j = 0; j < m; j++)
        {
            if (prev[j] < answer)
            {
                answer = prev[j];
            }
        }

        return answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1 from the prompt
int[][] costs1 =
{
    new[] { 4, 1, 7 },
    new[] { 2, 3, 6 },
    new[] { 5, 2, 4 }
};

int[][] penalty1 =
{
    new[] { 0, 5, 1 },
    new[] { 2, 0, 3 },
    new[] { 4, 1, 0 }
};

long result1 = solution.MinTotalCost(costs1, penalty1);
Console.WriteLine(result1);

// Example 2 from the prompt
int[][] costs2 =
{
    new[] { 3, 8 },
    new[] { 6, 1 },
    new[] { 4, 7 },
    new[] { 2, 5 }
};

int[][] penalty2 =
{
    new[] { 0, 4 },
    new[] { 3, 0 }
};

long result2 = solution.MinTotalCost(costs2, penalty2);
Console.WriteLine(result2);