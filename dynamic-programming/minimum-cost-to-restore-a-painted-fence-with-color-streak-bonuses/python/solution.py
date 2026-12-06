"""
Title: Minimum Cost to Restore a Painted Fence with Color Streak Bonuses

Problem Description:
A city is restoring a decorative fence made of n panels arranged in a straight line.
Each panel must end up painted with exactly one of m colors, numbered from 1 to m.

Some panels are already painted and cannot be changed, while others are unpainted and
may be painted at a given cost depending on the chosen color.

The city also wants the final fence to contain exactly target color streaks.
A color streak is a maximal contiguous group of panels painted the same color.

You are given:
- panels: panels[i] = 0 means unpainted, otherwise panels[i] is the fixed color
- cost: cost[i][j] is the cost to paint panel i with color j + 1 if unpainted
- m: number of colors
- target: required number of streaks

Return the minimum total cost required to finish the fence so that the final arrangement
has exactly target streaks. If impossible, return -1.
"""

from typing import List


class Solution:
    def minCost(self, panels: List[int], cost: List[List[int]], m: int, target: int) -> int:
        """
        Compute the minimum painting cost to form exactly target color streaks.

        Args:
            panels: List of panel colors, where 0 means unpainted and 1..m are fixed colors.
            cost: Painting cost matrix where cost[i][j] is the cost to paint panel i with color j + 1.
            m: Number of available colors.
            target: Required number of color streaks.

        Returns:
            The minimum total cost to achieve exactly target streaks, or -1 if impossible.

        Time complexity:
            O(n * target * m * m)
            For each panel, for each possible streak count, for each current color,
            we may examine all previous colors.

        Space complexity:
            O(target * m)
            We keep only the previous and current DP layers.

        """
        n: int = len(panels)

        # We use a very large number to represent an impossible state.
        # This is a common dynamic programming technique:
        # - If a state cannot be reached, store INF
        # - When taking minimums, valid states naturally win over INF
        INF: int = 10**18

        # Dynamic Programming State Definition:
        #
        # prev[k][c] = minimum cost after processing some prefix of panels,
        #              ending with exactly k streaks,
        #              where the last panel has color c.
        #
        # Important details:
        # - k ranges from 1 to target
        # - c ranges from 1 to m
        #
        # We allocate m + 1 columns so that color numbers can be used directly
        # as indices (1-based color indexing), which makes the code easier to read.
        prev: List[List[int]] = [[INF] * (m + 1) for _ in range(target + 1)]

        # We process panels from left to right.
        # For the first panel, there is no previous color.
        # So if we paint/fix it as color c, that always creates exactly 1 streak.
        if panels[0] == 0:
            # The first panel is unpainted.
            # We may choose any color c from 1 to m.
            for color in range(1, m + 1):
                prev[1][color] = cost[0][color - 1]
        else:
            # The first panel is already painted with a fixed color.
            fixed_color: int = panels[0]
            prev[1][fixed_color] = 0

        # Now process the remaining panels one by one.
        for i in range(1, n):
            # curr will store DP values after processing panel i.
            curr: List[List[int]] = [[INF] * (m + 1) for _ in range(target + 1)]

            # Determine which colors are allowed for the current panel.
            #
            # If the panel is already painted, only one color is allowed.
            # If it is unpainted, all colors are allowed.
            if panels[i] == 0:
                allowed_colors = range(1, m + 1)
            else:
                allowed_colors = [panels[i]]

            # Try every possible number of streaks formed so far.
            for neighborhoods in range(1, target + 1):
                # Try every possible color for the current panel.
                for current_color in allowed_colors:
                    # Determine the extra painting cost for using current_color here.
                    #
                    # - If the panel is fixed, cost is 0 because we do not repaint it.
                    # - If the panel is unpainted, we must pay the corresponding painting cost.
                    paint_cost: int = 0 if panels[i] != 0 else cost[i][current_color - 1]

                    # We now transition from all possible previous ending colors.
                    #
                    # There are two cases:
                    # 1) previous_color == current_color
                    #    Then the current panel continues the existing streak,
                    #    so the streak count does NOT increase.
                    #
                    # 2) previous_color != current_color
                    #    Then the current panel starts a NEW streak,
                    #    so the streak count increases by 1.
                    for previous_color in range(1, m + 1):
                        previous_cost: int = prev[neighborhoods][previous_color]

                        # Case 1: same color as previous panel, so streak count stays the same.
                        if previous_color == current_color:
                            if previous_cost != INF:
                                curr[neighborhoods][current_color] = min(
                                    curr[neighborhoods][current_color],
                                    previous_cost + paint_cost,
                                )
                        else:
                            # Case 2: different color, so we need one fewer streak before this panel.
                            if neighborhoods > 1:
                                previous_cost = prev[neighborhoods - 1][previous_color]
                                if previous_cost != INF:
                                    curr[neighborhoods][current_color] = min(
                                        curr[neighborhoods][current_color],
                                        previous_cost + paint_cost,
                                    )

            # Move to the next panel.
            prev = curr

        # After processing all panels, we need exactly target streaks.
        # The last panel may have any color, so take the minimum over all ending colors.
        answer: int = min(prev[target][1:])

        return -1 if answer == INF else answer


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    panels1 = [0, 2, 0, 0]
    cost1 = [
        [1, 10, 4],
        [9, 9, 9],
        [2, 3, 1],
        [8, 1, 5],
    ]
    m1 = 3
    target1 = 3
    result1 = solution.minCost(panels1, cost1, m1, target1)
    print(result1)  # Expected: 3

    # Example 2
    panels2 = [1, 0, 0, 2, 0]
    cost2 = [
        [5, 5, 5],
        [4, 1, 7],
        [3, 6, 2],
        [5, 5, 5],
        [8, 2, 4],
    ]
    m2 = 3
    target2 = 2
    result2 = solution.minCost(panels2, cost2, m2, target2)
    print(result2)  # Expected: 5