/*
Title: Minimum Cost to Schedule Study Topics with Memory Boosters

Problem Description:
You are planning a sequence of study sessions for an exam. There are n days, and on day i you must study exactly one topic chosen from 0 to m - 1. The understanding value of studying topic t on day i is given by understanding[i][t]. A higher value is better. However, changing topics between consecutive days causes mental switching cost. The switching cost from topic a on one day to topic b on the next day is given by switchCost[a][b]. In addition, you own exactly k one-time memory boosters. If you use a booster on day i, the understanding value gained that day is doubled for the chosen topic. At most one booster can be used per day.

Your goal is to maximize the total net score over all n days, where net score is the sum of gained understanding values minus the sum of switching costs between consecutive days.

Return the maximum possible net score.

Formally, if topic choice is topics[0...n-1] and boosterUsed[i] is 0 or 1, then the score is:
sum(understanding[i][topics[i]] * (2 if boosterUsed[i] else 1)) - sum(switchCost[topics[i-1]][topics[i]] for i from 1 to n-1)
subject to exactly one topic per day and at most k boosted days.

Constraints:
- 1 <= n <= 100
- 1 <= m <= 50
- 0 <= k <= n
- 0 <= understanding[i][t] <= 10^4
- 0 <= switchCost[a][b] <= 10^4
- switchCost[a][a] may be nonzero or zero depending on the system model
- The answer fits in a 64-bit signed integer
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(n * k * m * m)
    Explanation:
    For each day, for each possible number of boosters used so far, for each current topic,
    we may try transitioning from every previous topic.

    Space Complexity:
    - O(k * m)
    Explanation:
    We only keep DP values for the previous day and the current day, instead of storing all n days.
    */

    public long MaxNetScore(int n, int m, int k, int[][] understanding, int[][] switchCost)
    {
        // We use a very small sentinel value to represent "impossible state".
        // This is safer than using long.MinValue directly because later we subtract costs
        // and add values, and we do not want overflow when doing arithmetic on impossible states.
        long negativeInfinity = long.MinValue / 4;

        // prev[usedBoosters, topic] means:
        // "the maximum score achievable after processing the previous day,
        //  if we ended that day studying 'topic' and have used exactly 'usedBoosters' boosters total."
        long[,] prev = new long[k + 1, m];

        // Initialize all states as impossible before we start.
        for (int used = 0; used <= k; used++)
        {
            for (int topic = 0; topic < m; topic++)
            {
                prev[used, topic] = negativeInfinity;
            }
        }

        // -----------------------------
        // Base case: day 0
        // -----------------------------
        // On the first day there is no previous topic, so there is no switching cost.
        // We simply choose a topic and optionally use a booster if we still can.
        for (int topic = 0; topic < m; topic++)
        {
            // Case 1: do not use a booster on day 0
            prev[0, topic] = understanding[0][topic];

            // Case 2: use one booster on day 0, if k >= 1
            if (k >= 1)
            {
                prev[1, topic] = Math.Max(prev[1, topic], 2L * understanding[0][topic]);
            }
        }

        // -----------------------------
        // Process days 1 to n - 1
        // -----------------------------
        for (int day = 1; day < n; day++)
        {
            // curr will store DP values for the current day.
            long[,] curr = new long[k + 1, m];

            // Initialize current day states as impossible.
            for (int used = 0; used <= k; used++)
            {
                for (int topic = 0; topic < m; topic++)
                {
                    curr[used, topic] = negativeInfinity;
                }
            }

            // We now compute every possible state for this day.
            // State dimensions:
            // - used: exactly how many boosters have been used up to and including this day
            // - currentTopic: the topic chosen today
            for (int used = 0; used <= k; used++)
            {
                for (int currentTopic = 0; currentTopic < m; currentTopic++)
                {
                    // --------------------------------------------
                    // Option A: do NOT use a booster on this day
                    // --------------------------------------------
                    // Then the number of used boosters stays the same.
                    // We try all possible previous topics and take the best transition.
                    long gainWithoutBooster = understanding[day][currentTopic];

                    for (int previousTopic = 0; previousTopic < m; previousTopic++)
                    {
                        long previousScore = prev[used, previousTopic];

                        // If the previous state is impossible, skip it.
                        if (previousScore == negativeInfinity)
                        {
                            continue;
                        }

                        // Transition formula:
                        // previous best score
                        // - switching cost from previousTopic to currentTopic
                        // + today's understanding gain
                        long candidate =
                            previousScore
                            - switchCost[previousTopic][currentTopic]
                            + gainWithoutBooster;

                        // Keep the best possible score for this state.
                        if (candidate > curr[used, currentTopic])
                        {
                            curr[used, currentTopic] = candidate;
                        }
                    }

                    // --------------------------------------------
                    // Option B: use a booster on this day
                    // --------------------------------------------
                    // This is only possible if used >= 1, because this state means
                    // we have used exactly 'used' boosters total up to today,
                    // so yesterday we must have used exactly 'used - 1'.
                    if (used > 0)
                    {
                        long gainWithBooster = 2L * understanding[day][currentTopic];

                        for (int previousTopic = 0; previousTopic < m; previousTopic++)
                        {
                            long previousScore = prev[used - 1, previousTopic];

                            // Again, skip impossible states.
                            if (previousScore == negativeInfinity)
                            {
                                continue;
                            }

                            long candidate =
                                previousScore
                                - switchCost[previousTopic][currentTopic]
                                + gainWithBooster;

                            if (candidate > curr[used, currentTopic])
                            {
                                curr[used, currentTopic] = candidate;
                            }
                        }
                    }
                }
            }

            // Move current day results into prev for the next iteration.
            prev = curr;
        }

        // -----------------------------
        // Final answer
        // -----------------------------
        // We are allowed to use AT MOST k boosters, not necessarily exactly k.
        // So we take the maximum over all used booster counts from 0 to k,
        // and over all possible ending topics.
        long answer = negativeInfinity;

        for (int used = 0; used <= k; used++)
        {
            for (int topic = 0; topic < m; topic++)
            {
                if (prev[used, topic] > answer)
                {
                    answer = prev[used, topic];
                }
            }
        }

        return answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int n1 = 3, m1 = 2, k1 = 1;
int[][] understanding1 =
{
    new[] { 5, 1 },
    new[] { 4, 7 },
    new[] { 3, 6 }
};
int[][] switchCost1 =
{
    new[] { 0, 2 },
    new[] { 2, 0 }
};
long result1 = solution.MaxNetScore(n1, m1, k1, understanding1, switchCost1);
Console.WriteLine(result1); // Expected: 22

// Example 2
int n2 = 4, m2 = 3, k2 = 2;
int[][] understanding2 =
{
    new[] { 3, 8, 2 },
    new[] { 6, 1, 4 },
    new[] { 5, 7, 3 },
    new[] { 2, 9, 6 }
};
int[][] switchCost2 =
{
    new[] { 0, 5, 1 },
    new[] { 5, 0, 2 },
    new[] { 1, 2, 0 }
};
long result2 = solution.MaxNetScore(n2, m2, k2, understanding2, switchCost2);
Console.WriteLine(result2); // Expected: 41