import java.util.*;

/*
Problem Title: Maximum Profit From One Delayed Sell Window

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

public class Solution {

    /**
     * Computes the maximum profit obtainable from exactly one buy and one sell,
     * where the sell day must be at least {@code delay} days after the buy day.
     *
     * Core idea:
     * For each possible sell day j, the buy day i must satisfy i <= j - delay.
     * So while scanning sell days from left to right, we maintain the minimum price
     * seen in the valid buy range [0, j - delay]. That lets us compute the best
     * profit for each sell day in O(1), producing an overall O(n) solution.
     *
     * Example:
     * prices = [8, 3, 6, 1, 9, 4, 12], delay = 2
     * - sell day 2 can buy from day 0
     * - sell day 3 can buy from days 0..1
     * - sell day 4 can buy from days 0..2
     * - ...
     *
     * @param prices the array of daily prices, where prices[i] is the price on day i
     * @param delay the minimum required number of days between buy and sell
     * @return the maximum positive profit from one valid transaction; returns 0 if no profitable transaction exists
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public int maxProfitWithDelay(int[] prices, int delay) {
        // Defensive handling for invalid input.
        // The problem guarantees valid constraints, but beginner-friendly code often
        // includes simple guards to avoid unexpected runtime errors.
        if (prices == null || prices.length == 0) {
            return 0;
        }

        int n = prices.length;

        // If delay is invalid, there is no valid transaction.
        // Under the official constraints this should not happen, because 1 <= delay < n.
        if (delay <= 0 || delay >= n) {
            return 0;
        }

        // minBuyPrice will store the minimum price among all days that are currently
        // valid as buy days for the current sell day.
        //
        // When we are evaluating sell day j, valid buy days are:
        // 0, 1, 2, ..., j - delay
        //
        // We will update minBuyPrice incrementally as j moves forward.
        int minBuyPrice = Integer.MAX_VALUE;

        // bestProfit stores the maximum profit found so far.
        int bestProfit = 0;

        // Start scanning from the first sell day that can possibly have a valid buy day.
        // The earliest valid sell day is "delay", because then j - delay = 0,
        // meaning day 0 is the first valid buy day.
        for (int sellDay = delay; sellDay < n; sellDay++) {
            // The newly eligible buy day for this sellDay is:
            // buyCandidateDay = sellDay - delay
            //
            // Why "newly eligible"?
            // Because when we move from sellDay - 1 to sellDay, the valid buy range expands
            // by exactly one position on the right:
            //
            // For sellDay - 1: valid buys are [0 .. sellDay - 1 - delay]
            // For sellDay:     valid buys are [0 .. sellDay - delay]
            //
            // So we only need to incorporate prices[sellDay - delay] into the running minimum.
            int buyCandidateDay = sellDay - delay;
            minBuyPrice = Math.min(minBuyPrice, prices[buyCandidateDay]);

            // Now minBuyPrice is the cheapest valid buy price for this sell day.
            // Profit if we sell today = today's price - cheapest valid earlier buy price.
            int currentProfit = prices[sellDay] - minBuyPrice;

            // Keep the best profit seen so far.
            if (currentProfit > bestProfit) {
                bestProfit = currentProfit;
            }
        }

        // If every valid transaction loses money or breaks even, bestProfit remains 0.
        return bestProfit;
    }

    /**
     * A second version of the same algorithm that also prints a detailed trace.
     * This is useful for demonstration and learning purposes in main().
     *
     * @param prices the array of daily prices
     * @param delay the minimum required delay between buy and sell
     * @return the maximum positive profit from one valid transaction; returns 0 if none exists
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public int maxProfitWithDelayVerbose(int[] prices, int delay) {
        if (prices == null || prices.length == 0) {
            System.out.println("Input prices array is empty or null. Result = 0");
            return 0;
        }

        int n = prices.length;
        if (delay <= 0 || delay >= n) {
            System.out.println("Delay is invalid for the given array length. Result = 0");
            return 0;
        }

        System.out.println("Prices: " + Arrays.toString(prices));
        System.out.println("Delay: " + delay);
        System.out.println("Tracing each possible sell day:");
        System.out.println();

        int minBuyPrice = Integer.MAX_VALUE;
        int bestProfit = 0;

        for (int sellDay = delay; sellDay < n; sellDay++) {
            int buyCandidateDay = sellDay - delay;

            System.out.println("Sell day = " + sellDay + ", sell price = " + prices[sellDay]);
            System.out.println("Newly eligible buy day = " + buyCandidateDay + ", price = " + prices[buyCandidateDay]);

            minBuyPrice = Math.min(minBuyPrice, prices[buyCandidateDay]);
            System.out.println("Minimum valid buy price up to day " + buyCandidateDay + " = " + minBuyPrice);

            int currentProfit = prices[sellDay] - minBuyPrice;
            System.out.println("Profit if selling today = " + prices[sellDay] + " - " + minBuyPrice + " = " + currentProfit);

            if (currentProfit > bestProfit) {
                bestProfit = currentProfit;
                System.out.println("Updated best profit = " + bestProfit);
            } else {
                System.out.println("Best profit remains = " + bestProfit);
            }

            System.out.println();
        }

        System.out.println("Final answer = " + bestProfit);
        return bestProfit;
    }

    /**
     * Utility method to print a clean summary for one test case.
     *
     * @param prices the array of prices
     * @param delay the minimum required delay
     * @param expected the expected answer for verification
     * @return nothing
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public void runTest(int[] prices, int delay, int expected) {
        int actual = maxProfitWithDelay(prices, delay);
        System.out.println("prices = " + Arrays.toString(prices));
        System.out.println("delay = " + delay);
        System.out.println("result = " + actual);
        System.out.println("expected = " + expected);
        System.out.println("match = " + (actual == expected));
        System.out.println();
    }

    /**
     * Demonstrates the solution on the sample inputs and a few extra cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per test case
     * Space complexity: O(1) extra space per test case
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the problem statement:
        // prices = [8, 3, 6, 1, 9, 4, 12], delay = 2
        // Best transaction:
        // buy on day 3 at price 1
        // sell on day 6 at price 12
        // profit = 11
        solution.runTest(new int[]{8, 3, 6, 1, 9, 4, 12}, 2, 11);

        // Sample 2 from the problem statement:
        // prices = [10, 9, 8, 7, 6], delay = 1
        // Prices always go down, so no positive profit is possible.
        solution.runTest(new int[]{10, 9, 8, 7, 6}, 1, 0);

        // Optional detailed trace for the first sample to show exactly how the algorithm works.
        solution.maxProfitWithDelayVerbose(new int[]{8, 3, 6, 1, 9, 4, 12}, 2);
        System.out.println();

        // Additional beginner-friendly checks.
        solution.runTest(new int[]{5, 1, 10}, 2, 5);   // buy day 0 or 1? only day 0 valid for sell day 2? Actually sell day 2 allows buy day 0 only, profit = 10 - 5 = 5
        solution.runTest(new int[]{2, 100, 1, 200}, 2, 198); // buy day 0 sell day 1 invalid due to delay; best is buy day 0 sell day 3 = 198
        solution.runTest(new int[]{7, 7, 7, 7}, 1, 0); // no gain
    }
}