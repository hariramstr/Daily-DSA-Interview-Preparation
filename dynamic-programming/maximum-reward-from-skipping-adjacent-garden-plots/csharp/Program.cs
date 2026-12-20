/*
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
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    Idea:
    We process the plots from left to right and keep track of only two values:

    1. prevTwo:
       The best reward we could collect up to the plot two positions before the current one.
       In other words, this represents the answer for "everything before the previous plot".

    2. prevOne:
       The best reward we could collect up to the previous plot.
       This represents the best answer we have built so far.

    For each current plot, we have exactly two choices:
    - Skip the current plot:
      Then our total reward stays equal to prevOne.
    - Harvest the current plot:
      Then we are not allowed to harvest the previous plot, so we add the current plot's reward
      to prevTwo.

    The best answer at the current position is:
        max(prevOne, prevTwo + plots[i])

    This is a classic dynamic programming transition, but optimized to constant extra space.
    */
    public int MaxReward(int[] plots)
    {
        // This variable stores the best reward up to index i - 2.
        // At the beginning, before we process any plot, that value is 0
        // because collecting from "no plots" gives reward 0.
        int prevTwo = 0;

        // This variable stores the best reward up to index i - 1.
        // Before processing any plot, this is also 0 for the same reason.
        int prevOne = 0;

        // We now iterate through every plot exactly once.
        // This left-to-right pass is enough because each decision only depends
        // on previously computed best answers.
        foreach (int reward in plots)
        {
            // Option 1: Skip the current plot.
            // If we skip it, the best total reward does not change from the previous best.
            int skipCurrent = prevOne;

            // Option 2: Harvest the current plot.
            // If we harvest it, we must not harvest the immediately previous plot.
            // Therefore, we add the current reward to prevTwo, which is the best answer
            // from two positions back.
            int takeCurrent = prevTwo + reward;

            // The best answer for the current position is whichever choice gives more reward:
            // skipping or harvesting.
            int currentBest = Math.Max(skipCurrent, takeCurrent);

            // Now we slide our DP window forward:
            // - The old prevOne becomes the new prevTwo
            // - The newly computed currentBest becomes the new prevOne
            //
            // This works because on the next iteration:
            // - "two plots back" should refer to the old "previous plot"
            // - "previous plot" should refer to the current best we just computed
            prevTwo = prevOne;
            prevOne = currentBest;
        }

        // After processing all plots, prevOne holds the best possible reward
        // for the entire array.
        return prevOne;
    }
}

// Demo code

var solution = new Solution();

// Example 1:
// plots = [3, 2, 5, 10, 7]
// Best choice is 3 + 5 + 7 = 15
int[] plots1 = { 3, 2, 5, 10, 7 };
int result1 = solution.MaxReward(plots1);
Console.WriteLine($"Input: [{string.Join(", ", plots1)}]");
Console.WriteLine($"Maximum reward: {result1}");
Console.WriteLine("Expected: 15");
Console.WriteLine();

// Example 2:
// plots = [4, 1, 1, 9]
// Best choice is 4 + 9 = 13
int[] plots2 = { 4, 1, 1, 9 };
int result2 = solution.MaxReward(plots2);
Console.WriteLine($"Input: [{string.Join(", ", plots2)}]");
Console.WriteLine($"Maximum reward: {result2}");
Console.WriteLine("Expected: 13");
Console.WriteLine();

// Additional beginner-friendly checks

// Single plot: answer is that plot's reward
int[] plots3 = { 8 };
int result3 = solution.MaxReward(plots3);
Console.WriteLine($"Input: [{string.Join(", ", plots3)}]");
Console.WriteLine($"Maximum reward: {result3}");
Console.WriteLine("Expected: 8");
Console.WriteLine();

// Includes zero values
int[] plots4 = { 0, 0, 10, 0, 5 };
int result4 = solution.MaxReward(plots4);
Console.WriteLine($"Input: [{string.Join(", ", plots4)}]");
Console.WriteLine($"Maximum reward: {result4}");
Console.WriteLine("Expected: 15");