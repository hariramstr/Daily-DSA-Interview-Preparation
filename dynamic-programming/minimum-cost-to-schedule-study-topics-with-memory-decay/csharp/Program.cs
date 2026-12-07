/*
Title: Minimum Cost to Schedule Study Topics with Memory Decay

Problem Description:
You are preparing a study plan for an exam over n days. On day i, you must study exactly one topic from a catalog of m topics. Studying topic j on day i has a base effort cost baseCost[i][j]. However, if you studied the same topic recently, your notes are still fresh and the effective cost becomes smaller. Specifically, if the previous day on which you studied topic j was day p, then the actual cost on day i is max(0, baseCost[i][j] - decay[i - p]), where decay[d] is a given nondecreasing array for 1 <= d <= n. If topic j has never been studied before, no discount applies.

You are also given a required array need of length m, where need[j] is the minimum number of times topic j must appear in the full n-day plan. Your task is to compute the minimum possible total cost to build a valid schedule of exactly n days that satisfies all topic frequency requirements. If no valid schedule exists, return -1.

Constraints:
- 1 <= n <= 60
- 1 <= m <= 8
- 0 <= need[j] <= n
- sum(need) <= n
- 0 <= baseCost[i][j] <= 10^6
- 0 <= decay[d] <= 10^6
- decay is nondecreasing

Important note about indexing:
- In the implementation below, days are handled as 0-based indices internally.
- The decay array from the statement is conceptually 1-based by distance:
  decay[1], decay[2], ..., decay[n].
- To keep code simple in C#, we store it as a normal 0-based array where:
  decay[0] corresponds to distance 1,
  decay[1] corresponds to distance 2,
  ...
  decay[d - 1] corresponds to distance d.
*/

using System;
using System.Collections.Generic;
using System.Linq;

public class Solution
{
    // We use a very large number as "infinity" for minimization DP.
    private const long INF = (long)4e18;

    /*
    Time Complexity:
    Let S be the number of reachable "last-occurrence" states.
    In the worst case, S can be large, but with m <= 8 and n <= 60 this memoized DP
    is practical for interview/demo-sized inputs and correctly models the problem.
    The DP explores states of the form:
      (day index, compressed counts-so-far, last day used for each topic)
    and each state tries all m topic choices.
    So the complexity is roughly O(number_of_reachable_states * m).

    Space Complexity:
    O(number_of_reachable_states) for memoization, plus recursion depth O(n).

    Beginner-friendly high-level idea:
    ----------------------------------
    This problem has two interacting constraints:
    1) The cost of choosing a topic today depends on when that same topic was last chosen.
    2) By the end, each topic must appear at least need[j] times.

    That means we cannot greedily choose the cheapest topic each day.
    We must remember enough history to compute future discounts, and enough count information
    to know whether we can still satisfy the required frequencies.

    The key observation for the frequency requirement is:
    - For each topic j, once we have already chosen it need[j] times, any additional choices
      beyond need[j] are all equivalent with respect to the requirement.
    - So for DP purposes, we only need to track count[j] capped at need[j].

    The key observation for the decay cost is:
    - To compute the cost of choosing topic j on the current day, we only need the most recent
      previous day when topic j was chosen.
    - Therefore, the DP state stores the last chosen day for every topic.

    This gives us a correct memoized search.
    */
    public long MinimumCost(int n, int m, int[][] baseCost, int[] decay, int[] need)
    {
        // ------------------------------------------------------------
        // Step 1: Quick impossibility check.
        // ------------------------------------------------------------
        // If the total minimum required appearances is larger than the number of days,
        // then it is impossible to build any valid schedule.
        int totalNeed = need.Sum();
        if (totalNeed > n)
        {
            return -1;
        }

        // ------------------------------------------------------------
        // Step 2: Precompute mixed-radix multipliers for count compression.
        // ------------------------------------------------------------
        // We need to store "how many times each topic has been used so far",
        // but only up to need[j]. Any count larger than need[j] is equivalent
        // to exactly need[j] for the purpose of satisfying lower bounds.
        //
        // Example:
        //   need = [2, 1, 3]
        // Then count[0] can be 0..2, count[1] can be 0..1, count[2] can be 0..3.
        // We can encode this vector into one integer using mixed radix.
        //
        // radix size for topic j = need[j] + 1
        long[] countMul = new long[m];
        countMul[0] = 1;
        for (int j = 1; j < m; j++)
        {
            countMul[j] = countMul[j - 1] * (need[j - 1] + 1L);
        }

        // ------------------------------------------------------------
        // Step 3: Precompute a suffix sum of remaining required appearances.
        // ------------------------------------------------------------
        // This is used for pruning:
        // At any state, if the total number of still-missing required appearances
        // is greater than the number of days left, then this state can never lead
        // to a valid complete schedule.
        //
        // We do not store this directly as a suffix over days, because the missing
        // amount depends on current counts. Instead, we will decode counts and compute
        // missing when needed. Since m <= 8, that is cheap.
        //
        // No array needed here; just a helper method below.
        // ------------------------------------------------------------

        // ------------------------------------------------------------
        // Step 4: Memoization dictionary.
        // ------------------------------------------------------------
        // We memoize by a custom string key:
        //   day | encodedCounts | last0,last1,...,last(m-1)
        //
        // Why this is okay:
        // - n <= 60 and m <= 8, so the state description is small.
        // - This keeps the code very clear and beginner-friendly.
        //
        // A more optimized implementation could use a custom struct key, but clarity
        // is more important here.
        var memo = new Dictionary<string, long>();

        // Initial last occurrence for every topic is -1, meaning "never used before".
        int[] initialLast = new int[m];
        Array.Fill(initialLast, -1);

        long answer = Dfs(
            day: 0,
            encodedCounts: 0L,
            last: initialLast,
            n: n,
            m: m,
            baseCost: baseCost,
            decay: decay,
            need: need,
            countMul: countMul,
            memo: memo
        );

        return answer >= INF / 2 ? -1 : answer;
    }

    private long Dfs(
        int day,
        long encodedCounts,
        int[] last,
        int n,
        int m,
        int[][] baseCost,
        int[] decay,
        int[] need,
        long[] countMul,
        Dictionary<string, long> memo)
    {
        // ------------------------------------------------------------
        // Step A: If we have assigned all n days, check whether all requirements
        // are satisfied.
        // ------------------------------------------------------------
        if (day == n)
        {
            // Decode the capped counts and verify each topic reached need[j].
            for (int j = 0; j < m; j++)
            {
                int countJ = GetCount(encodedCounts, j, need, countMul);
                if (countJ < need[j])
                {
                    return INF;
                }
            }

            // All requirements satisfied, and no more days remain.
            return 0;
        }

        // ------------------------------------------------------------
        // Step B: Prune impossible states early.
        // ------------------------------------------------------------
        // Compute how many required appearances are still missing.
        // If we need more appearances than the number of remaining days,
        // then this branch can never finish successfully.
        int missing = 0;
        for (int j = 0; j < m; j++)
        {
            int countJ = GetCount(encodedCounts, j, need, countMul);
            missing += need[j] - countJ;
        }

        int daysLeft = n - day;
        if (missing > daysLeft)
        {
            return INF;
        }

        // ------------------------------------------------------------
        // Step C: Build memoization key and return cached answer if present.
        // ------------------------------------------------------------
        string key = BuildKey(day, encodedCounts, last);
        if (memo.TryGetValue(key, out long cached))
        {
            return cached;
        }

        // ------------------------------------------------------------
        // Step D: Try choosing each possible topic for the current day.
        // ------------------------------------------------------------
        // We will compute:
        //   current cost of choosing topic j today
        //   + optimal future cost from the next day onward
        //
        // Then take the minimum over all topics.
        long best = INF;

        for (int topic = 0; topic < m; topic++)
        {
            // --------------------------------------------------------
            // D1: Compute today's actual cost for choosing this topic.
            // --------------------------------------------------------
            // If this topic was never studied before, no discount applies.
            // Otherwise, let distance = currentDay - previousDay.
            // The statement says actual cost is:
            //   max(0, baseCost[day][topic] - decay[distance])
            //
            // Since our decay array is stored 0-based where decay[d - 1] means distance d,
            // we use decay[distance - 1].
            long todayCost = baseCost[day][topic];

            if (last[topic] != -1)
            {
                int distance = day - last[topic];
                long discount = decay[distance - 1];
                todayCost = Math.Max(0L, todayCost - discount);
            }

            // --------------------------------------------------------
            // D2: Update the capped count for this topic.
            // --------------------------------------------------------
            // If we still have not reached need[topic], increment the capped count.
            // Otherwise, the capped count stays at need[topic].
            long nextEncodedCounts = encodedCounts;
            int currentCount = GetCount(encodedCounts, topic, need, countMul);
            if (currentCount < need[topic])
            {
                nextEncodedCounts += countMul[topic];
            }

            // --------------------------------------------------------
            // D3: Update the "last occurrence" array.
            // --------------------------------------------------------
            // We need a copy because each branch chooses a different topic today.
            int[] nextLast = (int[])last.Clone();
            nextLast[topic] = day;

            // --------------------------------------------------------
            // D4: Recurse to the next day.
            // --------------------------------------------------------
            long future = Dfs(
                day + 1,
                nextEncodedCounts,
                nextLast,
                n,
                m,
                baseCost,
                decay,
                need,
                countMul,
                memo
            );

            // If the future is feasible, combine costs.
            if (future < INF / 2)
            {
                long total = todayCost + future;
                if (total < best)
                {
                    best = total;
                }
            }
        }

        // ------------------------------------------------------------
        // Step E: Save and return the best answer for this state.
        // ------------------------------------------------------------
        memo[key] = best;
        return best;
    }

    private int GetCount(long encodedCounts, int topic, int[] need, long[] countMul)
    {
        // Extract the digit for "topic" from the mixed-radix encoded integer.
        // The radix for this digit is need[topic] + 1.
        return (int)((encodedCounts / countMul[topic]) % (need[topic] + 1L));
    }

    private string BuildKey(int day, long encodedCounts, int[] last)
    {
        // A simple readable key for memoization.
        // Format example:
        //   5|12|-1,3,0,4
        return day + "|" + encodedCounts + "|" + string.Join(",", last);
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

// Example 1
int n1 = 4;
int m1 = 2;
int[][] baseCost1 =
{
    new[] { 5, 8 },
    new[] { 6, 4 },
    new[] { 3, 7 },
    new[] { 8, 2 }
};
int[] decay1 = { 0, 2, 5, 6 };
int[] need1 = { 2, 1 };

var solver = new Solution();
long result1 = solver.MinimumCost(n1, m1, baseCost1, decay1, need1);
Console.WriteLine(result1); // Expected: 10

// Example 2
int n2 = 3;
int m2 = 3;
int[][] baseCost2 =
{
    new[] { 2, 9, 4 },
    new[] { 7, 3, 8 },
    new[] { 6, 5, 1 }
};
int[] decay2 = { 0, 1, 3 };
int[] need2 = { 2, 2, 0 };

long result2 = solver.MinimumCost(n2, m2, baseCost2, decay2, need2);
Console.WriteLine(result2); // Expected: -1