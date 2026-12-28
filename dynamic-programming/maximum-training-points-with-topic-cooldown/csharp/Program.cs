/*
Title: Maximum Training Points with Topic Cooldown
Difficulty: Medium
Topic: Dynamic Programming

Problem Description:
A learning platform offers n days of optional training. On day i, you may study exactly one topic from a catalog of m topics, or skip the day entirely. If you study topic j on day i, you earn points[i][j]. However, the platform applies a cooldown rule: once you study a topic, you cannot study that same topic again for the next k days. In other words, if you choose topic j on day i, then topic j cannot be chosen on days i+1 through i+k. Skipping a day earns 0 points and does not create any cooldown.

Your task is to compute the maximum total points you can earn over all n days while respecting the cooldown rule.

This is a realistic scheduling optimization problem where local greedy choices may fail because picking a high-value topic today can block better future combinations. You should return only the maximum possible score.

Constraints:
- 1 <= n <= 200
- 1 <= m <= 8
- 0 <= k <= 7
- 0 <= points[i][j] <= 10^4
- points is an n x m integer matrix

Example 1:
Input: points = [[8,5,6],[7,9,4],[6,3,10],[5,8,7]], k = 1
Output: 35
Explanation: One optimal plan is topic 0 on day 0 (8), topic 1 on day 1 (9), topic 2 on day 2 (10), and topic 1 on day 3 (8). Repeating the same topic on consecutive days is forbidden because k = 1, so this schedule is valid and totals 35.

Example 2:
Input: points = [[10,1],[9,8],[7,6],[12,2]], k = 2
Output: 30
Explanation: If you take topic 0 on day 0, you cannot take topic 0 again on days 1 and 2. An optimal strategy is topic 0 on day 0 (10), topic 1 on day 1 (8), skip day 2 (0), and topic 0 on day 3 (12), for a total of 30.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(n * S * (m + 1))
    where:
    - n = number of days
    - m = number of topics
    - S = number of possible cooldown states

    Since each topic's cooldown can only be from 0 to k, the number of states is:
    S = (k + 1)^m

    With the given constraints m <= 8 and k <= 7, this state-compression DP is practical
    for the intended interview-style problem sizes, especially because m is very small.

    Space Complexity:
    O(S)

    We only keep the DP for the current day and the next day, instead of storing all n days.
    */
    public long MaxTrainingPoints(int[][] points, int k)
    {
        // Step 1:
        // Read the basic dimensions of the input.
        // n = number of days
        // m = number of topics available each day
        //
        // We need these values throughout the algorithm, so we compute them once.
        int n = points.Length;
        int m = points[0].Length;

        // Step 2:
        // Special case when k == 0.
        //
        // If cooldown length is 0, then choosing a topic today only forbids it for the next 0 days,
        // which effectively means there is no restriction at all.
        //
        // In that case, each day becomes independent:
        // - either skip (0 points)
        // - or choose the best topic for that day
        //
        // So the answer is simply the sum of the maximum value in each row.
        if (k == 0)
        {
            long simpleAnswer = 0;
            for (int day = 0; day < n; day++)
            {
                int bestToday = 0;
                for (int topic = 0; topic < m; topic++)
                {
                    bestToday = Math.Max(bestToday, points[day][topic]);
                }
                simpleAnswer += bestToday;
            }
            return simpleAnswer;
        }

        // Step 3:
        // We will represent the cooldown status of all topics as a single encoded integer state.
        //
        // For each topic, we store one number:
        // cooldownRemaining in [0..k]
        //
        // Meaning:
        // - 0 => this topic is currently available today
        // - x > 0 => this topic is blocked for x more days
        //
        // Because each topic has (k + 1) possible values, we can encode the whole vector
        // as a number in base (k + 1).
        //
        // Example:
        // m = 3, k = 2, base = 3
        // state digits [2,0,1] means:
        // topic 0 blocked for 2 more days
        // topic 1 available
        // topic 2 blocked for 1 more day
        int baseValue = k + 1;

        // Step 4:
        // Precompute powers of the base so we can encode/decode states efficiently.
        //
        // powers[i] = baseValue^i
        //
        // This lets us extract or update the digit for topic i.
        int[] powers = new int[m];
        powers[0] = 1;
        for (int i = 1; i < m; i++)
        {
            powers[i] = powers[i - 1] * baseValue;
        }

        // Step 5:
        // Total number of possible encoded states.
        //
        // Since each of m topics has (k + 1) possibilities:
        // totalStates = (k + 1)^m
        int totalStates = 1;
        for (int i = 0; i < m; i++)
        {
            totalStates *= baseValue;
        }

        // Step 6:
        // Precompute the decoded cooldown digits for every state.
        //
        // Why do this?
        // During DP, we will inspect many states repeatedly.
        // If we decode the digits every time from scratch, that adds repeated work.
        //
        // So for each state, we store an array of length m:
        // digitsByState[state][topic] = cooldown remaining for that topic
        int[][] digitsByState = new int[totalStates][];
        for (int state = 0; state < totalStates; state++)
        {
            digitsByState[state] = new int[m];
            int temp = state;
            for (int topic = 0; topic < m; topic++)
            {
                digitsByState[state][topic] = temp % baseValue;
                temp /= baseValue;
            }
        }

        // Step 7:
        // Precompute the "natural next day" state after one day passes with no new study choice.
        //
        // If a topic has cooldown x > 0 today, then tomorrow it becomes x - 1.
        // If it is already 0, it stays 0.
        //
        // This transition is needed in two situations:
        // 1. when we skip the day
        // 2. as the base for choosing a topic today, because all existing cooldowns
        //    should move one day forward when we advance to tomorrow
        int[] decrementedState = new int[totalStates];
        for (int state = 0; state < totalStates; state++)
        {
            int nextState = 0;
            for (int topic = 0; topic < m; topic++)
            {
                int currentCooldown = digitsByState[state][topic];
                int nextCooldown = currentCooldown > 0 ? currentCooldown - 1 : 0;
                nextState += nextCooldown * powers[topic];
            }
            decrementedState[state] = nextState;
        }

        // Step 8:
        // DP arrays:
        // dp[state] = best score achievable up to the current day with this cooldown state
        //
        // We process days one by one.
        // After handling one day, we write results into nextDp.
        //
        // We use long because total score can be as large as:
        // n * max(points) = 200 * 10000 = 2,000,000
        // int would still fit, but long is a safe and common habit for DP totals.
        long negativeInfinity = long.MinValue / 4;
        long[] dp = new long[totalStates];
        long[] nextDp = new long[totalStates];

        // Step 9:
        // Initialize all states as impossible.
        for (int state = 0; state < totalStates; state++)
        {
            dp[state] = negativeInfinity;
        }

        // Step 10:
        // Before day 0 starts, no topic is on cooldown.
        // That means every topic has cooldown 0.
        // Encoded all-zero state is simply 0.
        dp[0] = 0;

        // Step 11:
        // Process each day from left to right.
        //
        // This is the heart of the dynamic programming solution.
        // For every reachable cooldown state today, we consider:
        // - skipping the day
        // - studying any topic that is currently available
        for (int day = 0; day < n; day++)
        {
            // Reset nextDp to impossible before computing transitions for this day.
            for (int state = 0; state < totalStates; state++)
            {
                nextDp[state] = negativeInfinity;
            }

            // Try every possible current cooldown state.
            for (int state = 0; state < totalStates; state++)
            {
                // If this state is unreachable, there is nothing to transition from.
                if (dp[state] == negativeInfinity)
                {
                    continue;
                }

                long currentScore = dp[state];

                // Step 11A: Skip the day.
                //
                // Skipping gives 0 points and does not create any new cooldown.
                // However, time still passes, so all existing cooldowns decrease by 1.
                int skipNextState = decrementedState[state];
                if (currentScore > nextDp[skipNextState])
                {
                    nextDp[skipNextState] = currentScore;
                }

                // Step 11B: Try studying each topic.
                //
                // A topic can be chosen today only if its cooldown is 0 in the current state.
                int[] digits = digitsByState[state];

                for (int topic = 0; topic < m; topic++)
                {
                    // If cooldown is not zero, this topic is still blocked today.
                    if (digits[topic] != 0)
                    {
                        continue;
                    }

                    // First, let one day pass for all existing cooldowns.
                    // This gives us the baseline state for tomorrow.
                    int studyNextState = decrementedState[state];

                    // Then, because we studied this topic today, it becomes blocked for the next k days.
                    //
                    // Important detail:
                    // We set the topic's cooldown in TOMORROW's state to k.
                    //
                    // Why k and not k+1?
                    // Because the state always describes cooldowns at the start of a day.
                    // If we study topic j on day i, then topic j cannot be used on days i+1..i+k.
                    // So at the start of day i+1, it should have exactly k blocked days remaining.
                    studyNextState += k * powers[topic];

                    long candidateScore = currentScore + points[day][topic];

                    // Keep the best score for this resulting state.
                    if (candidateScore > nextDp[studyNextState])
                    {
                        nextDp[studyNextState] = candidateScore;
                    }
                }
            }

            // Move nextDp into dp for the next iteration/day.
            var tempArray = dp;
            dp = nextDp;
            nextDp = tempArray;
        }

        // Step 12:
        // After processing all days, the answer is the maximum score among all ending states.
        //
        // We do not care what cooldowns remain after the final day.
        // Any ending state is acceptable, so we simply take the best score.
        long answer = 0;
        for (int state = 0; state < totalStates; state++)
        {
            if (dp[state] > answer)
            {
                answer = dp[state];
            }
        }

        return answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[][] points1 =
{
    new[] { 8, 5, 6 },
    new[] { 7, 9, 4 },
    new[] { 6, 3, 10 },
    new[] { 5, 8, 7 }
};
int k1 = 1;
long result1 = solution.MaxTrainingPoints(points1, k1);
Console.WriteLine(result1); // Expected: 35

// Example 2
int[][] points2 =
{
    new[] { 10, 1 },
    new[] { 9, 8 },
    new[] { 7, 6 },
    new[] { 12, 2 }
};
int k2 = 2;
long result2 = solution.MaxTrainingPoints(points2, k2);
Console.WriteLine(result2); // Expected: 30

// Additional small demo
int[][] points3 =
{
    new[] { 4, 2, 7 },
    new[] { 3, 8, 1 },
    new[] { 9, 5, 6 }
};
int k3 = 1;
long result3 = solution.MaxTrainingPoints(points3, k3);
Console.WriteLine(result3);