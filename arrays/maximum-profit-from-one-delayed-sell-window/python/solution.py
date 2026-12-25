"""
Title: Maximum Profit From One Delayed Sell Window

Problem Description:
You are given an integer array prices where prices[i] is the market price of a commodity on day i.
You may perform exactly one buy operation and exactly one sell operation, with the sell day strictly
after the buy day. However, there is an operational rule: after buying on day i, you are not allowed
to sell until at least delay days later. In other words, if you buy on day i, then you may only sell
on a day j such that j - i >= delay.

Your task is to return the maximum possible profit from one valid transaction. If no valid transaction
can produce a positive profit, return 0.

This is not the classic single-transaction stock problem because the minimum buy price available for
a sell day depends on a shifting prefix that ends at j - delay, not at j - 1. An efficient solution
must exploit this structure rather than checking all pairs.

Constraints:
- 1 <= prices.length <= 200000
- 0 <= prices[i] <= 1000000000
- 1 <= delay < prices.length

Example 1:
Input: prices = [8, 3, 6, 1, 9, 4, 12], delay = 2
Output: 11
Explanation: Buy on day 3 at price 1 and sell on day 6 at price 12. The gap is 3 days, which
satisfies the delay. Profit = 12 - 1 = 11.

Example 2:
Input: prices = [10, 9, 8, 7, 6], delay = 1
Output: 0
Explanation: Every later price is smaller than the earlier valid buy price, so no profitable
transaction exists.
"""

from typing import List


class Solution:
    def max_profit_with_delay(self, prices: List[int], delay: int) -> int:
        """
        Compute the maximum profit from exactly one buy and one sell, where the sell
        must happen at least `delay` days after the buy.

        Args:
            prices: List of daily prices.
            delay: Minimum required number of days between buy and sell.

        Returns:
            The maximum achievable profit. Returns 0 if no positive profit is possible.

        Time complexity:
            O(n), where n is the number of days.

        Space complexity:
            O(1), because only a few variables are used regardless of input size.
        """
        # The key idea:
        #
        # For each possible sell day j, we are only allowed to buy on days
        # 0 through (j - delay). That means the best buy for day j is simply the
        # minimum price seen in that allowed prefix.
        #
        # So instead of checking every buy/sell pair (which would be O(n^2)),
        # we scan from left to right and maintain:
        #
        # 1. min_buy_price:
        #    The minimum price among all days that are currently valid buy days
        #    for the current sell day.
        #
        # 2. max_profit:
        #    The best profit found so far.
        #
        # Why this works:
        # - When we are considering sell day j, the newly eligible buy day is
        #   exactly day (j - delay).
        # - So we update min_buy_price using prices[j - delay].
        # - Then we compute the profit if we sell on day j using that best valid buy.
        #
        # This gives us the best answer in one pass.

        n: int = len(prices)

        # Initialize the minimum valid buy price.
        #
        # The earliest sell day we can consider is day `delay`.
        # For that sell day, the only valid buy day is day 0.
        # So we start min_buy_price with prices[0].
        min_buy_price: int = prices[0]

        # Track the best profit found so far.
        # We return 0 if every valid transaction loses money or breaks even.
        max_profit: int = 0

        # Start scanning sell days from `delay` onward.
        #
        # Why start at `delay`?
        # Because any sell day earlier than that would not have any valid buy day
        # satisfying j - i >= delay.
        for sell_day in range(delay, n):
            # The day that just became eligible as a buy day for this sell_day.
            #
            # For current sell_day = j, valid buy days are 0..(j - delay).
            # Compared to the previous sell day, the only newly added day is
            # (j - delay), so we only need to compare that one against the current
            # minimum.
            newly_valid_buy_day: int = sell_day - delay

            # Update the minimum buy price among all valid buy days seen so far.
            #
            # This is the most important optimization:
            # instead of rescanning the whole prefix every time, we maintain the
            # running minimum incrementally.
            if prices[newly_valid_buy_day] < min_buy_price:
                min_buy_price = prices[newly_valid_buy_day]

            # Compute profit if we sell on the current day using the cheapest valid
            # buy price available up to day (sell_day - delay).
            current_profit: int = prices[sell_day] - min_buy_price

            # Update the global best answer if this sell day gives a better profit.
            if current_profit > max_profit:
                max_profit = current_profit

        return max_profit

    def maxProfitWithDelay(self, prices: List[int], delay: int) -> int:
        """
        Wrapper method using a camelCase name for compatibility with common
        interview/platform naming styles.

        Args:
            prices: List of daily prices.
            delay: Minimum required number of days between buy and sell.

        Returns:
            The maximum achievable profit. Returns 0 if no positive profit is possible.

        Time complexity:
            O(n), where n is the number of days.

        Space complexity:
            O(1).
        """
        return self.max_profit_with_delay(prices, delay)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    prices1: List[int] = [8, 3, 6, 1, 9, 4, 12]
    delay1: int = 2
    result1: int = solution.max_profit_with_delay(prices1, delay1)
    print("Example 1:")
    print("prices =", prices1)
    print("delay =", delay1)
    print("Maximum profit =", result1)
    print()

    # Manual verification for Example 1:
    # sell_day = 2, valid buys: [0] -> min = 8, profit = 6 - 8 = -2
    # sell_day = 3, valid buys: [0,1] -> min = 3, profit = 1 - 3 = -2
    # sell_day = 4, valid buys: [0,1,2] -> min = 3, profit = 9 - 3 = 6
    # sell_day = 5, valid buys: [0,1,2,3] -> min = 1, profit = 4 - 1 = 3
    # sell_day = 6, valid buys: [0,1,2,3,4] -> min = 1, profit = 12 - 1 = 11
    # Best = 11, which matches the expected output.

    # Example 2
    prices2: List[int] = [10, 9, 8, 7, 6]
    delay2: int = 1
    result2: int = solution.max_profit_with_delay(prices2, delay2)
    print("Example 2:")
    print("prices =", prices2)
    print("delay =", delay2)
    print("Maximum profit =", result2)
    print()

    # Manual verification for Example 2:
    # sell_day = 1, valid buys: [0] -> min = 10, profit = 9 - 10 = -1
    # sell_day = 2, valid buys: [0,1] -> min = 9, profit = 8 - 9 = -1
    # sell_day = 3, valid buys: [0,1,2] -> min = 8, profit = 7 - 8 = -1
    # sell_day = 4, valid buys: [0,1,2,3] -> min = 7, profit = 6 - 7 = -1
    # Best positive profit does not exist, so answer = 0, which matches expected.

    # Additional sample
    prices3: List[int] = [5, 1, 10]
    delay3: int = 2
    result3: int = solution.max_profit_with_delay(prices3, delay3)
    print("Additional Example:")
    print("prices =", prices3)
    print("delay =", delay3)
    print("Maximum profit =", result3)