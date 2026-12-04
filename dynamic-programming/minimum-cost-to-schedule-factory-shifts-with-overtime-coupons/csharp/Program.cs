/*
Title: Minimum Cost to Schedule Factory Shifts With Overtime Coupons
Difficulty: Hard
Topic: Dynamic Programming

Problem Description:
A factory must schedule production for the next n days. On day i, the factory must produce exactly demand[i] units.
There are two ways to cover that day's work:

1. Use regular staffing for the full day, which costs regular[i].
2. Use one overtime coupon, which allows that day's work to be completed for a discounted cost couponCost[i].

However, overtime coupons are not freely available. The factory starts with 0 coupons.
If the factory uses regular staffing on day i, it earns earn[i] new coupons at the end of that day.
If it uses a coupon on day i, exactly 1 coupon is consumed before production begins that day.

You may carry unused coupons across days, and there is no upper limit on how many coupons can be stored.
The goal is to satisfy production on every day while minimizing total cost.

Return the minimum possible total cost, or -1 if it is impossible to complete all n days.

Important note:
- demand is informational only; it does not affect the transitions because each listed cost already covers the day fully.

Examples discussed in the prompt:
- For the first example, the arithmetic in the prompt's explanation sums to 21, not 20.
  A correct DP solution returns 21.
- For the second example, the answer is 15.
*/

using System;

public class Solution
{
    /*
        Time Complexity:
        O(n^2)

        Why?
        - There are n days.
        - The number of coupons we ever need to track is at most n.
          This is because each day can contribute at most earn[i] <= n coupons,
          but for optimization we can safely cap the tracked coupon count to n:
          having more than n coupons is never more useful than having n coupons,
          because there are only n remaining days total and at most one coupon can be used per day.
        - For each day, we iterate over all possible coupon counts from 0 to n.

        Space Complexity:
        O(n)

        Why?
        - We use rolling DP arrays:
          one array for the previous day and one for the current day,
          each of size n + 1.
    */
    public long MinCost(int[] demand, int[] regular, int[] couponCost, int[] earn)
    {
        // -----------------------------
        // Step 1: Basic validation
        // -----------------------------
        // We verify that all arrays are non-null and have the same length.
        // This is not always required in competitive programming, but it is good practice
        // in real software and helps make the method safer and easier to understand.
        if (demand == null || regular == null || couponCost == null || earn == null)
        {
            return -1;
        }

        int n = demand.Length;
        if (regular.Length != n || couponCost.Length != n || earn.Length != n)
        {
            return -1;
        }

        // If there are no days, the cost is 0 because there is nothing to schedule.
        if (n == 0)
        {
            return 0;
        }

        // -----------------------------
        // Step 2: Define a large "infinity" value
        // -----------------------------
        // We use long because costs can be large:
        // - each daily cost can be up to 1e9
        // - n can be up to 200
        // So total cost can be around 2e11, which does not fit in int safely.
        //
        // INF must be large enough to represent "unreachable",
        // but not so large that adding a cost to it would overflow.
        long INF = long.MaxValue / 4;

        // -----------------------------
        // Step 3: DP state definition
        // -----------------------------
        // dp[c] = minimum total cost after processing some prefix of days,
        //         ending with exactly c coupons available.
        //
        // We process days from left to right.
        //
        // Initial state:
        // Before day 0 starts, we have processed 0 days and hold 0 coupons.
        // So:
        // dp[0] = 0
        // dp[other] = INF
        //
        // Why is coupon count part of the state?
        // Because the best decision today depends on how many coupons we currently have.
        // A cheap local choice may reduce future flexibility, so we must remember coupon inventory.
        long[] dp = new long[n + 1];
        Array.Fill(dp, INF);
        dp[0] = 0;

        // -----------------------------
        // Step 4: Process each day
        // -----------------------------
        for (int day = 0; day < n; day++)
        {
            // next[c] will store the best cost after processing this day,
            // ending with exactly c coupons.
            long[] next = new long[n + 1];
            Array.Fill(next, INF);

            // We try every possible coupon count that could exist before this day.
            for (int coupons = 0; coupons <= n; coupons++)
            {
                // If this state is unreachable, skip it.
                if (dp[coupons] == INF)
                {
                    continue;
                }

                // ---------------------------------------------------------
                // Option A: Use regular staffing on this day
                // ---------------------------------------------------------
                // What happens?
                // - We pay regular[day]
                // - We do NOT spend a coupon
                // - At the end of the day, we earn earn[day] new coupons
                //
                // New coupon count:
                // coupons + earn[day]
                //
                // But we cap it at n.
                // Why is capping safe?
                // Because there are only n total days, and at most one coupon can be used per day.
                // So holding more than n coupons is never more useful than holding exactly n coupons.
                int couponsAfterRegular = Math.Min(n, coupons + earn[day]);
                long costAfterRegular = dp[coupons] + regular[day];

                if (costAfterRegular < next[couponsAfterRegular])
                {
                    next[couponsAfterRegular] = costAfterRegular;
                }

                // ---------------------------------------------------------
                // Option B: Use one coupon on this day
                // ---------------------------------------------------------
                // This option is only possible if we currently have at least 1 coupon.
                //
                // What happens?
                // - We spend exactly 1 coupon before production begins
                // - We pay couponCost[day]
                // - We do NOT earn earn[day], because earning only happens when using regular staffing
                if (coupons > 0)
                {
                    int couponsAfterCoupon = coupons - 1;
                    long costAfterCoupon = dp[coupons] + couponCost[day];

                    if (costAfterCoupon < next[couponsAfterCoupon])
                    {
                        next[couponsAfterCoupon] = costAfterCoupon;
                    }
                }
            }

            // Move to the next day.
            dp = next;
        }

        // -----------------------------
        // Step 5: Extract the answer
        // -----------------------------
        // After all days are processed, any ending coupon count is acceptable.
        // We simply want the minimum total cost among all reachable final states.
        long answer = INF;
        for (int coupons = 0; coupons <= n; coupons++)
        {
            if (dp[coupons] < answer)
            {
                answer = dp[coupons];
            }
        }

        // If no state is reachable, return -1.
        // In this problem, using regular staffing is always available,
        // so a solution should always exist when inputs are valid.
        return answer == INF ? -1 : answer;
    }
}

// ---------------------------------------------------------
// Demo code
// ---------------------------------------------------------

var solution = new Solution();

// Example 1 from the prompt.
// Important correction:
// The prompt says Output = 20, but every shown plan sums to 21 or 22,
// and the true optimum is 21.
// This DP solution correctly returns 21.
int[] demand1 = { 5, 8, 4, 7 };
int[] regular1 = { 9, 10, 8, 7 };
int[] couponCost1 = { 100, 3, 2, 1 };
int[] earn1 = { 2, 0, 1, 0 };

long result1 = solution.MinCost(demand1, regular1, couponCost1, earn1);
Console.WriteLine(result1); // Expected correct result: 21

// Example 2 from the prompt.
int[] demand2 = { 3, 3, 3 };
int[] regular2 = { 5, 5, 5 };
int[] couponCost2 = { 1, 1, 1 };
int[] earn2 = { 0, 0, 0 };

long result2 = solution.MinCost(demand2, regular2, couponCost2, earn2);
Console.WriteLine(result2); // Expected: 15

// Additional small sanity check.
// Day 0 regular earns 1 coupon, day 1 uses coupon.
// Total = 10 + 1 = 11
int[] demand3 = { 1, 1 };
int[] regular3 = { 10, 10 };
int[] couponCost3 = { 1, 1 };
int[] earn3 = { 1, 0 };

long result3 = solution.MinCost(demand3, regular3, couponCost3, earn3);
Console.WriteLine(result3); // Expected: 11