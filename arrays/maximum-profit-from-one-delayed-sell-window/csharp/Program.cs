/*
Title: Maximum Profit From One Delayed Sell Window
Difficulty: Hard
Topic: Arrays

Problem Description:
You are given an integer array prices where prices[i] is the market price of a commodity on day i.
You may perform exactly one buy operation and exactly one sell operation, with the sell day strictly
after the buy day. However, there is an operational rule: after buying on day i, you are not allowed
to sell until at least delay days later. In other words, if you buy on day i, then you may only sell
on a day j such that j - i >= delay.

Your task is to return the maximum possible profit from one valid transaction. If no valid transaction
can produce a positive profit, return 0.

This is not the classic single-transaction stock problem because the minimum buy price available for a
sell day depends on a shifting prefix that ends at j - delay, not at j - 1. An efficient solution must
exploit this structure rather than checking all pairs.

Constraints:
- 1 <= prices.length <= 200000
- 0 <= prices[i] <= 1000000000
- 1 <= delay < prices.length

Example 1:
Input: prices = [8, 3, 6, 1, 9, 4, 12], delay = 2
Output: 11
Explanation: Buy on day 3 at price 1 and sell on day 6 at price 12. The gap is 3 days, which satisfies
the delay. Profit = 12 - 1 = 11.

Example 2:
Input: prices = [10, 9, 8, 7, 6], delay = 1
Output: 0
Explanation: Every later price is smaller than the earlier valid buy price, so no profitable transaction
exists.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    Idea:
    For each possible sell day j, the buy day i must satisfy i <= j - delay.
    That means the valid buy candidates for day j are exactly the prefix:
        prices[0..j-delay]

    So while scanning sell days from left to right, we maintain:
    - the minimum price seen so far among all indices that are now valid buy days
    - the best profit found so far

    This works because as j increases by 1, the set of valid buy days expands by exactly one new day:
    index (j - delay). We can update the running minimum in O(1) time.
    */
    public int MaxProfitWithDelay(int[] prices, int delay)
    {
        // Defensive handling:
        // The problem guarantees delay < prices.Length, but it is still good practice
        // to guard against invalid input in reusable code.
        if (prices == null || prices.Length == 0 || delay <= 0 || delay >= prices.Length)
        {
            return 0;
        }

        // We will store the best "buy price" available so far for the current sell day.
        //
        // Important meaning:
        // minBuyPrice is the minimum value among all prices[i] where i is currently allowed
        // to be a buy day for the sell day we are evaluating.
        //
        // For the first valid sell day j = delay, the only valid buy day is i = 0.
        // So we initialize minBuyPrice with prices[0].
        int minBuyPrice = prices[0];

        // bestProfit stores the maximum profit found over all valid transactions examined so far.
        // If every possible profit is negative or zero, we will return 0 at the end.
        int bestProfit = 0;

        // We start checking sell days from index = delay.
        //
        // Why?
        // Because a sell day j must satisfy j - i >= delay for some buy day i.
        // The earliest possible sell day is therefore day "delay", paired with buy day 0.
        for (int sellDay = delay; sellDay < prices.Length; sellDay++)
        {
            // Step 1: Make the newly eligible buy day available.
            //
            // For this sellDay, valid buy indices are:
            // 0, 1, 2, ..., sellDay - delay
            //
            // Compared with the previous sell day, exactly one new index becomes valid:
            // newBuyIndex = sellDay - delay
            //
            // We update minBuyPrice to include this newly valid day.
            //
            // Why this is necessary:
            // We must ensure minBuyPrice always represents the minimum over the entire valid prefix
            // for the current sell day. If we skip this update, we might miss a cheaper buy price.
            int newBuyIndex = sellDay - delay;
            if (prices[newBuyIndex] < minBuyPrice)
            {
                minBuyPrice = prices[newBuyIndex];
            }

            // Step 2: Compute the profit if we sell on the current day using the best valid buy price.
            //
            // Since minBuyPrice is the cheapest valid buy price available for this sellDay,
            // the best profit ending at this sellDay is:
            // prices[sellDay] - minBuyPrice
            //
            // This is much better than checking every earlier valid buy day one by one.
            int currentProfit = prices[sellDay] - minBuyPrice;

            // Step 3: Update the global best profit.
            //
            // Why this is necessary:
            // The answer is the maximum profit across all valid sell days.
            // So after computing the best profit for this specific sell day,
            // we compare it with the best answer seen so far.
            if (currentProfit > bestProfit)
            {
                bestProfit = currentProfit;
            }
        }

        // If no profitable transaction exists, bestProfit will still be 0,
        // which matches the problem requirement.
        return bestProfit;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] prices1 = { 8, 3, 6, 1, 9, 4, 12 };
int delay1 = 2;
int result1 = solution.MaxProfitWithDelay(prices1, delay1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 11

// Example 2
int[] prices2 = { 10, 9, 8, 7, 6 };
int delay2 = 1;
int result2 = solution.MaxProfitWithDelay(prices2, delay2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 0

// Additional quick sanity checks
int[] prices3 = { 5, 1, 10 };
int delay3 = 2;
int result3 = solution.MaxProfitWithDelay(prices3, delay3);
Console.WriteLine($"Additional Test 1 Result: {result3}"); // Buy day 0, sell day 2 => 5

int[] prices4 = { 4, 2, 7, 1, 8 };
int delay4 = 3;
int result4 = solution.MaxProfitWithDelay(prices4, delay4);
Console.WriteLine($"Additional Test 2 Result: {result4}"); // Valid pairs require gap >= 3; best is buy 0 sell 4 => 4