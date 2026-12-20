"""
Title: Maximum Reward from Skipping Adjacent Garden Plots
Difficulty: Easy
Topic: Dynamic Programming

Problem Description:
A community garden has a row of plots, and each plot can produce a certain reward if harvested today.
However, harvesting two adjacent plots on the same day is not allowed because the irrigation system
cannot support neighboring plots being used together.

You are given an integer array plots where plots[i] is the reward earned by harvesting the i-th plot.
Return the maximum total reward you can collect without harvesting two adjacent plots.

This is a classic decision-at-each-position dynamic programming problem. For every plot, you can either:
1. Skip it, keeping the best reward from previous plots, or
2. Harvest it, which means you must skip the previous plot.

Your task is to compute the maximum possible reward.

Constraints:
- 1 <= plots.length <= 100
- 0 <= plots[i] <= 1000

Example 1:
Input: plots = [3, 2, 5, 10, 7]
Output: 15
Explanation: Harvest plots with rewards 3, 5, and 7. Their total reward is 15, and no two chosen plots are adjacent.

Example 2:
Input: plots = [4, 1, 1, 9]
Output: 13
Explanation: Harvest the 1st and 4th plots for a total of 4 + 9 = 13.

Notes:
- If there is only one plot, the answer is simply its reward.
- Some plots may have reward 0, and skipping them may be optimal.
- An O(n) dynamic programming solution is expected, and it can be optimized to O(1) extra space.
"""

from typing import List


class Solution:
    def max_reward(self, plots: List[int]) -> int:
        """
        Compute the maximum total reward that can be collected without harvesting
        two adjacent plots.

        Args:
            plots: A list of non-negative integers where each value represents
                the reward from harvesting that plot.

        Returns:
            The maximum total reward possible while never choosing two neighboring plots.

        Time Complexity:
            O(n), where n is the number of plots, because we process each plot once.

        Space Complexity:
            O(1), because we only store two rolling dynamic programming values
            instead of a full DP array.
        """
        # We use a space-optimized dynamic programming approach.
        #
        # Core idea:
        # At each plot, we have exactly two meaningful choices:
        #
        # 1. Skip the current plot:
        #    - Then our best total remains whatever best total we had up to the previous plot.
        #
        # 2. Harvest the current plot:
        #    - Then we are NOT allowed to harvest the previous plot.
        #    - So the best total becomes:
        #         best total up to plot i-2 + current plot reward
        #
        # Therefore, for each position:
        #     current_best = max(previous_best, best_two_back + current_reward)
        #
        # Instead of storing all DP states in an array, we only keep:
        # - prev_two: best answer up to i-2
        # - prev_one: best answer up to i-1
        #
        # This works because each new state depends only on the previous two states.

        # This variable represents the best reward we can achieve considering plots
        # up to index i-2. At the very beginning, before processing any plot,
        # that value is 0 because no plots have been considered.
        prev_two: int = 0

        # This variable represents the best reward we can achieve considering plots
        # up to index i-1. Initially, before processing any plot, this is also 0.
        prev_one: int = 0

        # We now iterate through each plot reward from left to right.
        # For every reward, we decide whether taking or skipping that plot gives
        # the better total.
        for reward in plots:
            # Option 1: Skip the current plot.
            # If we skip it, our total reward stays equal to the best total
            # we already had from the previous plot.
            skip_current: int = prev_one

            # Option 2: Harvest the current plot.
            # If we harvest it, we must not have harvested the previous plot.
            # So we add the current reward to the best total from two plots back.
            take_current: int = prev_two + reward

            # The best answer at this step is whichever of the two choices is larger.
            current_best: int = max(skip_current, take_current)

            # Now we slide our DP window forward:
            #
            # - The old prev_one becomes the new prev_two
            #   because in the next iteration it will represent "best up to i-1".
            #
            # - current_best becomes the new prev_one
            #   because it is now the best answer up to the current index i.
            prev_two = prev_one
            prev_one = current_best

        # After processing all plots, prev_one holds the best total reward
        # for the entire list.
        return prev_one

    def rob(self, plots: List[int]) -> int:
        """
        Alias method for the same dynamic programming solution.

        This method is included because this problem is equivalent to the classic
        "House Robber" problem, and some platforms expect a method named `rob`.

        Args:
            plots: A list of non-negative integers representing plot rewards.

        Returns:
            The maximum reward obtainable without choosing adjacent plots.

        Time Complexity:
            O(n), where n is the number of plots.

        Space Complexity:
            O(1), using only constant extra memory.
        """
        return self.max_reward(plots)


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Sample input 1 from the problem statement.
    plots1: List[int] = [3, 2, 5, 10, 7]
    result1: int = solution.max_reward(plots1)
    print(f"Input: {plots1}")
    print(f"Maximum reward: {result1}")
    print("Expected: 15")
    print()

    # Sample input 2 from the problem statement.
    plots2: List[int] = [4, 1, 1, 9]
    result2: int = solution.max_reward(plots2)
    print(f"Input: {plots2}")
    print(f"Maximum reward: {result2}")
    print("Expected: 13")
    print()

    # Additional beginner-friendly test cases.
    plots3: List[int] = [8]
    result3: int = solution.max_reward(plots3)
    print(f"Input: {plots3}")
    print(f"Maximum reward: {result3}")
    print("Expected: 8")
    print()

    plots4: List[int] = [0, 0, 0, 0]
    result4: int = solution.max_reward(plots4)
    print(f"Input: {plots4}")
    print(f"Maximum reward: {result4}")
    print("Expected: 0")
    print()

    plots5: List[int] = [2, 7, 9, 3, 1]
    result5: int = solution.max_reward(plots5)
    print(f"Input: {plots5}")
    print(f"Maximum reward: {result5}")
    print("Expected: 12")