/*
Title: Minimum Cost to Restore a Painted Fence with Color Streak Bonuses

Problem Description:
A city is restoring a decorative fence made of n panels arranged in a straight line. Each panel must end up painted with exactly one of m colors, numbered from 1 to m. Some panels are already painted and cannot be changed, while others are unpainted and may be painted at a given cost depending on the chosen color.

The city also wants the final fence to contain exactly target color streaks. A color streak is a maximal contiguous group of panels painted the same color. For example, the color sequence [2, 2, 3, 1, 1] has 3 streaks: [2,2], [3], and [1,1].

You are given an array panels of length n where panels[i] = 0 means panel i is unpainted, and panels[i] = c means panel i is already painted with color c. You are also given a 2D array cost where cost[i][j] is the cost to paint panel i with color j + 1 if panels[i] is unpainted. If panels[i] is already painted, its painting cost is ignored and its color is fixed.

Return the minimum total cost required to finish the fence so that the final arrangement has exactly target streaks. If it is impossible, return -1.

A typical solution uses dynamic programming where the state tracks the current panel index, the previous color, and how many streaks have been formed so far.
*/

using System;

public class Solution
{
    // Time Complexity:
    // O(n * target * m * m)
    // Explanation:
    // - We process each of the n panels.
    // - For each panel, we consider up to target possible streak counts.
    // - For each state, we consider the current color (up to m choices).
    // - To transition, we compare against every previous color (up to m choices).
    //
    // Space Complexity:
    // O(target * m)
    // Explanation:
    // - We only keep DP for the previous panel and the current panel.
    // - Each DP layer stores target * m states.
    public int MinCost(int[] panels, int[][] cost, int m, int target)
    {
        int n = panels.Length;

        // We use a very large number to represent an impossible state.
        // We do not use int.MaxValue directly because later we may add a painting cost,
        // and adding to int.MaxValue could overflow.
        const int INF = 1_000_000_000;

        // prev[k, c] means:
        // Minimum cost after processing some prefix of panels,
        // ending with exactly k streaks,
        // where the last panel has color c.
        //
        // Important note:
        // - k ranges from 1 to target
        // - c ranges from 1 to m
        //
        // We allocate target + 1 and m + 1 so we can use 1-based indexing directly.
        int[,] prev = new int[target + 1, m + 1];
        int[,] curr = new int[target + 1, m + 1];

        // Initialize all states as impossible before processing any panel.
        for (int k = 0; k <= target; k++)
        {
            for (int c = 0; c <= m; c++)
            {
                prev[k, c] = INF;
                curr[k, c] = INF;
            }
        }

        // We process panels from left to right.
        for (int i = 0; i < n; i++)
        {
            // Before computing DP for the current panel,
            // reset the current layer to INF.
            //
            // This is necessary because curr will be reused for every panel.
            // If we do not clear it, old values from the previous iteration
            // would incorrectly affect the new computation.
            for (int k = 0; k <= target; k++)
            {
                for (int c = 0; c <= m; c++)
                {
                    curr[k, c] = INF;
                }
            }

            // Determine which colors are allowed for this panel.
            //
            // Case 1: panels[i] == 0
            //   The panel is unpainted, so we may choose any color from 1..m.
            //
            // Case 2: panels[i] != 0
            //   The panel is already painted, so its color is fixed and cannot change.
            int startColor = panels[i] == 0 ? 1 : panels[i];
            int endColor = panels[i] == 0 ? m : panels[i];

            // Try every valid color for the current panel.
            for (int color = startColor; color <= endColor; color++)
            {
                // Painting cost for this panel with the chosen color.
                //
                // If the panel is already painted, cost is 0 because we cannot repaint it
                // and there is no extra cost to keep it as-is.
                //
                // If the panel is unpainted, we pay cost[i][color - 1].
                int paintCost = panels[i] == 0 ? cost[i][color - 1] : 0;

                // Special handling for the very first panel.
                //
                // Why?
                // There is no previous panel, so choosing any color for the first panel
                // always creates exactly 1 streak.
                if (i == 0)
                {
                    curr[1, color] = Math.Min(curr[1, color], paintCost);
                    continue;
                }

                // For all later panels, we transition from previous states.
                //
                // We try every possible number of streaks that could exist after painting
                // the current panel.
                for (int neighborhoods = 1; neighborhoods <= target; neighborhoods++)
                {
                    // We need to know what color the previous panel had,
                    // because that determines whether the current panel:
                    // - continues the same streak, or
                    // - starts a new streak.
                    for (int prevColor = 1; prevColor <= m; prevColor++)
                    {
                        // If the previous state is impossible, skip it.
                        if (prev[neighborhoods, prevColor] == INF &&
                            !(prevColor != color && neighborhoods > 1 && prev[neighborhoods - 1, prevColor] != INF))
                        {
                            // This small optimization avoids some unnecessary work,
                            // but we still handle the two transition cases below clearly.
                        }

                        if (prevColor == color)
                        {
                            // Case A: same color as previous panel
                            //
                            // Then the current panel extends the existing streak.
                            // So the number of streaks does NOT increase.
                            //
                            // Transition:
                            // prev[neighborhoods, prevColor] -> curr[neighborhoods, color]
                            if (prev[neighborhoods, prevColor] != INF)
                            {
                                curr[neighborhoods, color] = Math.Min(
                                    curr[neighborhoods, color],
                                    prev[neighborhoods, prevColor] + paintCost
                                );
                            }
                        }
                        else
                        {
                            // Case B: different color from previous panel
                            //
                            // Then the current panel starts a NEW streak.
                            // So the number of streaks increases by 1.
                            //
                            // To end with "neighborhoods" streaks now,
                            // we must have had "neighborhoods - 1" streaks before.
                            if (neighborhoods > 1 && prev[neighborhoods - 1, prevColor] != INF)
                            {
                                curr[neighborhoods, color] = Math.Min(
                                    curr[neighborhoods, color],
                                    prev[neighborhoods - 1, prevColor] + paintCost
                                );
                            }
                        }
                    }
                }
            }

            // Move current layer into previous layer for the next iteration.
            //
            // Instead of copying every element one by one, we swap references.
            // This is a common DP optimization to save both time and code complexity.
            var temp = prev;
            prev = curr;
            curr = temp;
        }

        // After processing all panels, we need exactly "target" streaks.
        //
        // The last panel may be any color from 1..m, so we take the minimum
        // over all ending colors.
        int answer = INF;
        for (int color = 1; color <= m; color++)
        {
            answer = Math.Min(answer, prev[target, color]);
        }

        // If answer is still INF, no valid painting plan exists.
        return answer == INF ? -1 : answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] panels1 = { 0, 2, 0, 0 };
int[][] cost1 =
{
    new[] { 1, 10, 4 },
    new[] { 9, 9, 9 },
    new[] { 2, 3, 1 },
    new[] { 8, 1, 5 }
};
int m1 = 3;
int target1 = 3;
int result1 = solution.MinCost(panels1, cost1, m1, target1);
Console.WriteLine(result1); // Expected: 3

// Example 2
int[] panels2 = { 1, 0, 0, 2, 0 };
int[][] cost2 =
{
    new[] { 5, 5, 5 },
    new[] { 4, 1, 7 },
    new[] { 3, 6, 2 },
    new[] { 5, 5, 5 },
    new[] { 8, 2, 4 }
};
int m2 = 3;
int target2 = 2;
int result2 = solution.MinCost(panels2, cost2, m2, target2);
Console.WriteLine(result2); // Expected: 5