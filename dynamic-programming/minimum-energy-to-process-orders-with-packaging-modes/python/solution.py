"""
Title: Minimum Energy to Process Orders with Packaging Modes

Problem Description:
A fulfillment center must process a sequence of customer orders in the given order.
For each order, the machine can use exactly one of two packaging modes:
Standard or Reinforced.

If order i is packed in Standard mode, it consumes standard[i] units of energy.
If it is packed in Reinforced mode, it consumes reinforced[i] units of energy.

However, switching the machine's packaging mode between two consecutive orders
is expensive. If order i - 1 and order i are packed using different modes,
an additional switchCost units of energy are consumed for that transition.
There is no switching cost before the first order.

Your task is to compute the minimum total energy required to process all orders.

This is not a reordering problem: the orders must remain in their original sequence.
You only choose which mode is used for each order. A correct solution should be
efficient enough for large input sizes.

Constraints:
- 1 <= n <= 100000
- standard.length == reinforced.length == n
- 1 <= standard[i], reinforced[i] <= 1000000000
- 0 <= switchCost <= 1000000000
- The answer fits in a 64-bit signed integer.

Examples:
1)
standard = [4, 2, 7]
reinforced = [3, 8, 2]
switchCost = 5
Output: 13

2)
standard = [6, 1, 6, 1]
reinforced = [2, 9, 2, 9]
switchCost = 3
Output: 14
"""

from typing import List


class Solution:
    def minimum_energy(
        self,
        standard: List[int],
        reinforced: List[int],
        switchCost: int,
    ) -> int:
        """
        Compute the minimum total energy needed to process all orders.

        We use dynamic programming with two running states:
        - dp_standard: minimum energy after processing the current order
          if the current order is packed in Standard mode.
        - dp_reinforced: minimum energy after processing the current order
          if the current order is packed in Reinforced mode.

        For each new order, we decide whether it is cheaper to:
        - stay in the same mode as the previous order, or
        - switch from the other mode and pay switchCost.

        Args:
            standard: Energy cost of packing each order in Standard mode.
            reinforced: Energy cost of packing each order in Reinforced mode.
            switchCost: Additional energy cost when switching modes between
                consecutive orders.

        Returns:
            The minimum possible total energy.

        Time complexity:
            O(n), where n is the number of orders.

        Space complexity:
            O(1), because we only keep the previous DP state.
        """
        # The number of orders. Both arrays are guaranteed to have the same length.
        n: int = len(standard)

        # Base case:
        # For the very first order, there is no previous order, so there is no
        # switching cost at all.
        #
        # Therefore:
        # - If we pack order 0 in Standard mode, total energy is simply standard[0].
        # - If we pack order 0 in Reinforced mode, total energy is simply reinforced[0].
        dp_standard: int = standard[0]
        dp_reinforced: int = reinforced[0]

        # Process orders from left to right, because the order sequence cannot change.
        # At each step, we compute the best possible total energy for ending in each mode.
        for i in range(1, n):
            # If we want order i to be packed in Standard mode, there are exactly two ways:
            #
            # 1) Previous order was also Standard:
            #    Then we do NOT pay switchCost.
            #    Total = previous best ending in Standard + standard[i]
            #
            # 2) Previous order was Reinforced:
            #    Then we DO pay switchCost to switch modes.
            #    Total = previous best ending in Reinforced + switchCost + standard[i]
            #
            # We choose the cheaper of these two possibilities.
            next_standard: int = min(
                dp_standard + standard[i],
                dp_reinforced + switchCost + standard[i],
            )

            # Similarly, if we want order i to be packed in Reinforced mode:
            #
            # 1) Previous order was also Reinforced:
            #    No switching cost.
            #
            # 2) Previous order was Standard:
            #    Pay switchCost to switch.
            #
            # Again, we take the minimum.
            next_reinforced: int = min(
                dp_reinforced + reinforced[i],
                dp_standard + switchCost + reinforced[i],
            )

            # Move the DP window forward:
            # the "next" values become the current best values for the next iteration.
            dp_standard = next_standard
            dp_reinforced = next_reinforced

        # After processing all orders, the final order may end in either mode.
        # We only care about the minimum total energy overall.
        return min(dp_standard, dp_reinforced)

    def minEnergy(
        self,
        standard: List[int],
        reinforced: List[int],
        switchCost: int,
    ) -> int:
        """
        Wrapper method matching an alternative naming style.

        Args:
            standard: Energy cost of packing each order in Standard mode.
            reinforced: Energy cost of packing each order in Reinforced mode.
            switchCost: Additional energy cost when switching modes.

        Returns:
            The minimum possible total energy.

        Time complexity:
            O(n)

        Space complexity:
            O(1)
        """
        return self.minimum_energy(standard, reinforced, switchCost)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    standard_1: List[int] = [4, 2, 7]
    reinforced_1: List[int] = [3, 8, 2]
    switch_cost_1: int = 5
    result_1: int = solution.minimum_energy(standard_1, reinforced_1, switch_cost_1)
    print("Example 1 Result:", result_1)  # Expected: 13

    # Example 2
    standard_2: List[int] = [6, 1, 6, 1]
    reinforced_2: List[int] = [2, 9, 2, 9]
    switch_cost_2: int = 3
    result_2: int = solution.minimum_energy(standard_2, reinforced_2, switch_cost_2)
    print("Example 2 Result:", result_2)  # Expected: 14

    # Additional quick sanity check
    standard_3: List[int] = [5]
    reinforced_3: List[int] = [2]
    switch_cost_3: int = 10
    result_3: int = solution.minimum_energy(standard_3, reinforced_3, switch_cost_3)
    print("Single Order Result:", result_3)  # Expected: 2