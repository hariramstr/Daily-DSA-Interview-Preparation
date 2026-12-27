"""
Title: Minimum Cost to Reserve Compute Slots With Idle Penalties
Difficulty: Medium
Topic: Dynamic Programming

Problem Description:
A cloud platform offers compute capacity in numbered time slots from 0 to n - 1.
You are given an array `demand` of length `n`, where `demand[i]` is the amount
of work that must be processed during slot `i`.

To cover the workload, you may buy reservation blocks. A reservation block of
length `L` starting at slot `i` covers slots `i, i+1, ..., i+L-1` and costs
`blockCost[L]`. You may buy any number of blocks, and blocks may touch but must
not overlap. Every slot must be covered by exactly one chosen block.

For any chosen block covering slots `i...j`, you also pay an idle penalty equal to:
    max(demand[i...j]) * (j - i + 1) - sum(demand[i...j])

Intuitively, the platform reserves enough capacity for the busiest slot in that
block, and unused capacity in other slots becomes penalty.

Return the minimum total cost to cover all slots.

Constraints:
- 1 <= n <= 2000
- 1 <= demand[i] <= 10^6
- 1 <= blockCost.length <= n
- 1 <= blockCost[L] <= 10^6 for valid lengths L from 1 to blockCost.length
- You may only use block lengths that exist in blockCost
"""

from typing import List


class Solution:
    def min_total_cost(self, demand: List[int], blockCost: List[int]) -> int:
        """
        Compute the minimum total cost to cover all time slots with non-overlapping
        reservation blocks, including both reservation cost and idle penalty.

        Args:
            demand: List of workload values for each time slot.
            blockCost: blockCost[L - 1] is the reservation cost of a block of length L.

        Returns:
            The minimum possible total cost.

        Time complexity:
            O(n * m), where:
            - n = len(demand)
            - m = len(blockCost)
            Since m <= n, this is O(n^2) in the worst case.

        Space complexity:
            O(n) for the dynamic programming array and prefix sums.
        """
        n: int = len(demand)
        max_len: int = len(blockCost)

        # ---------------------------------------------------------------------
        # Prefix sums let us compute the sum of any subarray demand[i..j] in O(1).
        #
        # prefix[k] = demand[0] + demand[1] + ... + demand[k - 1]
        #
        # Then:
        # sum(demand[i..j]) = prefix[j + 1] - prefix[i]
        #
        # This is important because the idle penalty for a block needs the sum
        # of the values inside that block. Without prefix sums, repeatedly
        # summing ranges would be too slow.
        # ---------------------------------------------------------------------
        prefix: List[int] = [0] * (n + 1)
        for i in range(n):
            prefix[i + 1] = prefix[i] + demand[i]

        # ---------------------------------------------------------------------
        # dp[i] = minimum total cost to cover slots starting from index i
        #         through the end of the array.
        #
        # So:
        # - dp[n] = 0 because there are no slots left to cover.
        # - We compute dp from right to left so that when we are deciding dp[i],
        #   all future states dp[i + L] are already known.
        #
        # Transition:
        # Try every valid block length L such that i + L <= n.
        # Let the block cover demand[i .. i + L - 1].
        #
        # Cost of choosing this block =
        #   reservation cost for length L
        #   + idle penalty of this block
        #   + best cost to cover the remaining suffix starting at i + L
        #
        # We take the minimum over all valid L.
        # ---------------------------------------------------------------------
        inf: int = 10**30
        dp: List[int] = [inf] * (n + 1)
        dp[n] = 0

        # ---------------------------------------------------------------------
        # We process starting positions from the end toward the beginning.
        #
        # For each start index i, we extend the block one slot at a time:
        #   length = 1, 2, 3, ..., up to max_len and while staying inside array.
        #
        # While extending, we maintain:
        # - current_max: maximum demand in the current block
        #
        # This lets us compute the idle penalty efficiently:
        #   penalty = current_max * length - block_sum
        #
        # where:
        #   block_sum = prefix[i + length] - prefix[i]
        #
        # Since we extend one step at a time, updating current_max is O(1),
        # so each candidate block is handled efficiently.
        # ---------------------------------------------------------------------
        for i in range(n - 1, -1, -1):
            current_max: int = 0

            # We can only use lengths that exist in blockCost, i.e. 1..max_len.
            # Also, the block must fit inside the array, so i + length <= n.
            limit: int = min(max_len, n - i)

            for length in range(1, limit + 1):
                # -------------------------------------------------------------
                # Extend the current block to include demand[i + length - 1].
                # We update the maximum demand seen in this block.
                # -------------------------------------------------------------
                current_value: int = demand[i + length - 1]
                if current_value > current_max:
                    current_max = current_value

                # -------------------------------------------------------------
                # Compute the sum of the current block using prefix sums.
                # Block is demand[i .. i + length - 1].
                # -------------------------------------------------------------
                block_sum: int = prefix[i + length] - prefix[i]

                # -------------------------------------------------------------
                # Idle penalty:
                # Reserve capacity equal to the busiest slot in the block
                # for every slot in the block.
                #
                # Reserved total capacity = current_max * length
                # Actual used capacity    = block_sum
                # Idle penalty            = difference
                # -------------------------------------------------------------
                penalty: int = current_max * length - block_sum

                # -------------------------------------------------------------
                # Reservation cost for a block of this length.
                # blockCost is 0-indexed, but lengths start at 1.
                # So cost for length L is blockCost[L - 1].
                # -------------------------------------------------------------
                reservation_cost: int = blockCost[length - 1]

                # -------------------------------------------------------------
                # Total if we choose this block first:
                # current block cost + optimal cost for the remaining suffix
                # -------------------------------------------------------------
                total_cost: int = reservation_cost + penalty + dp[i + length]

                # -------------------------------------------------------------
                # Keep the best (minimum) answer for dp[i].
                # -------------------------------------------------------------
                if total_cost < dp[i]:
                    dp[i] = total_cost

        return dp[0]

    def minimumCost(self, demand: List[int], blockCost: List[int]) -> int:
        """
        Compatibility wrapper using an alternative method name.

        Args:
            demand: List of workload values for each time slot.
            blockCost: blockCost[L - 1] is the reservation cost of a block of length L.

        Returns:
            The minimum possible total cost.

        Time complexity:
            O(n * m), where n = len(demand), m = len(blockCost)

        Space complexity:
            O(n)
        """
        return self.min_total_cost(demand, blockCost)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    demand1: List[int] = [3, 1, 2, 4]
    block_cost1: List[int] = [2, 5, 6, 9]
    result1: int = solution.min_total_cost(demand1, block_cost1)
    print("Example 1 result:", result1)
    print("Expected: 8")

    # Example 2
    demand2: List[int] = [5, 5, 5, 5]
    block_cost2: List[int] = [4, 7, 9, 20]
    result2: int = solution.min_total_cost(demand2, block_cost2)
    print("Example 2 result:", result2)
    print("Expected based on correct calculation: 14")

    # Additional small sanity checks
    demand3: List[int] = [10]
    block_cost3: List[int] = [7]
    result3: int = solution.min_total_cost(demand3, block_cost3)
    print("Single slot result:", result3)
    print("Expected: 7")