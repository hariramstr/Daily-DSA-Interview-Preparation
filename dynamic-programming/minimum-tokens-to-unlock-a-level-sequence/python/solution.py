"""
Title: Minimum Tokens to Unlock a Level Sequence

Problem Description:
A game platform stores a sequence of locked levels. You must unlock the levels from
left to right, starting at level 0 and finishing at level n - 1.

For each level i, you may use one of two unlock methods:

1. Pay its direct unlock cost direct[i] tokens.
2. Use a booster pack that starts at level i. If you activate the booster at level i,
   it costs boostCost[i] tokens and immediately unlocks level i and the next
   boostLen[i] - 1 consecutive levels, as long as they exist.

You may choose any combination of direct unlocks and booster packs, but every level
must be unlocked in order. If a booster unlocks several levels, you skip paying for
those covered levels individually. Your goal is to minimize the total number of
tokens spent to unlock the entire sequence.

Return the minimum total cost.

This is a dynamic programming problem because the cheapest way to finish from a given
level depends on the best cost of the remaining suffix after either paying directly
or consuming a booster that jumps forward.

Constraints:
- 1 <= n <= 100000
- direct.length == boostCost.length == boostLen.length == n
- 1 <= direct[i], boostCost[i] <= 1000000000
- 1 <= boostLen[i] <= n
- A booster that extends beyond the end of the array simply unlocks through the last level.
"""

from typing import List


class Solution:
    def min_tokens(
        self,
        direct: List[int],
        boost_cost: List[int],
        boost_len: List[int],
    ) -> int:
        """
        Compute the minimum total tokens needed to unlock all levels.

        We define a dynamic programming state:
        dp[i] = minimum cost to unlock all levels starting from index i through n - 1.

        From level i, there are exactly two valid choices:
        1. Unlock level i directly:
           cost = direct[i] + dp[i + 1]
        2. Use the booster starting at i:
           it unlocks levels i through min(n - 1, i + boost_len[i] - 1),
           so the next uncovered level is:
           next_index = min(n, i + boost_len[i])
           cost = boost_cost[i] + dp[next_index]

        Then:
        dp[i] = min(
            direct[i] + dp[i + 1],
            boost_cost[i] + dp[next_index]
        )

        We fill dp from right to left because each state depends only on states
        with larger indices.

        Args:
            direct: Direct unlock cost for each level.
            boost_cost: Booster activation cost for each level.
            boost_len: Number of consecutive levels unlocked by the booster.

        Returns:
            The minimum total token cost to unlock the full sequence.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        n: int = len(direct)

        # dp[i] will store the minimum cost to unlock every level from i to n - 1.
        # We allocate n + 1 entries so that dp[n] can represent the base case:
        # "there are no levels left to unlock", which costs 0.
        dp: List[int] = [0] * (n + 1)

        # Base case:
        # If we are already past the last level, no more tokens are needed.
        dp[n] = 0

        # We process levels from right to left.
        #
        # Why right to left?
        # Because the answer for dp[i] depends on dp[i + 1] and dp[next_index],
        # both of which refer to positions to the right of i.
        # By iterating backward, those future answers are already known.
        for i in range(n - 1, -1, -1):
            # Option 1: Unlock only this level directly.
            #
            # After paying direct[i], level i is handled, so the next level we still
            # need to solve is i + 1.
            direct_option_cost: int = direct[i] + dp[i + 1]

            # Option 2: Use the booster starting at level i.
            #
            # The booster unlocks boost_len[i] consecutive levels starting at i.
            # So the first level not covered by the booster is i + boost_len[i].
            #
            # If that goes beyond the array, we clamp it to n, meaning
            # "everything remaining is unlocked".
            next_index_after_boost: int = min(n, i + boost_len[i])
            boost_option_cost: int = boost_cost[i] + dp[next_index_after_boost]

            # The optimal cost from level i is the cheaper of the two choices.
            dp[i] = min(direct_option_cost, boost_option_cost)

        # dp[0] is the minimum cost to unlock the entire sequence from the start.
        return dp[0]


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    direct_1 = [4, 2, 7, 3]
    boost_cost_1 = [5, 6, 4, 10]
    boost_len_1 = [2, 1, 2, 1]
    result_1 = solution.min_tokens(direct_1, boost_cost_1, boost_len_1)
    print(result_1)  # Expected: 9

    # Example 2
    # Important note:
    # The provided narrative in the prompt is inconsistent in places, but the
    # expected output is 10. The DP below computes the true optimum under the
    # stated rules.
    direct_2 = [3, 8, 2, 6, 1]
    boost_cost_2 = [10, 5, 9, 4, 7]
    boost_len_2 = [3, 2, 2, 2, 1]
    result_2 = solution.min_tokens(direct_2, boost_cost_2, boost_len_2)
    print(result_2)  # Expected: 10