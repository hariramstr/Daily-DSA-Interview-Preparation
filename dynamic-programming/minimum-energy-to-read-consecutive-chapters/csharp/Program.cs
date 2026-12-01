/*
Title: Minimum Energy to Read Consecutive Chapters
Difficulty: Easy
Topic: Dynamic Programming

Problem Description:
You are given an array energy where energy[i] represents the energy cost to read chapter i
of a digital textbook. You want to finish reading the book by reaching the last chapter.

From any chapter, you may move forward by reading either the next chapter or skipping ahead
exactly one extra chapter. That means chapter i can be reached from:
- chapter i - 1
- chapter i - 2

You must pay the energy cost of every chapter you land on, including the last chapter.
You may start at chapter 0 or chapter 1.

Goal:
Return the minimum total energy required to land on the last chapter.

Examples:
1) energy = [3, 2, 4, 1, 5]
   One optimal path: 1 -> 3 -> 4
   Cost = 2 + 1 + 5 = 8

2) energy = [1, 100, 1, 1, 100, 1]
   One optimal path: 0 -> 2 -> 3 -> 5
   Cost = 1 + 1 + 1 + 1 = 4
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - We process each chapter exactly once after the first two base cases.

    Space Complexity: O(n)
    - We use a DP array where dp[i] stores the minimum energy needed to land on chapter i.

    Beginner-friendly idea:
    - Let dp[i] mean: "the minimum total energy needed to reach chapter i".
    - To land on chapter i, the previous chapter must have been either i - 1 or i - 2.
    - So the best way to reach i is:
          dp[i] = energy[i] + min(dp[i - 1], dp[i - 2])
    */
    public int MinEnergy(int[] energy)
    {
        // The problem guarantees at least 2 chapters, but this guard makes the method safer
        // and easier to understand if reused elsewhere.
        if (energy == null || energy.Length == 0)
        {
            return 0;
        }

        if (energy.Length == 1)
        {
            return energy[0];
        }

        // Create a DP array where:
        // dp[i] = minimum total energy required to land on chapter i.
        //
        // Why use an array?
        // Because each answer depends on earlier answers, and storing them lets us build
        // the final result from left to right in a very clear way.
        int n = energy.Length;
        int[] dp = new int[n];

        // Base case 1:
        // If we start directly at chapter 0, the cost is simply energy[0],
        // because we pay for the chapter we land on.
        dp[0] = energy[0];

        // Base case 2:
        // We are also allowed to start directly at chapter 1.
        // So the minimum cost to land on chapter 1 is just energy[1],
        // not energy[0] + energy[1].
        //
        // This is very important:
        // the problem says we may start at chapter 0 or chapter 1.
        dp[1] = energy[1];

        // Now compute answers for all later chapters.
        for (int i = 2; i < n; i++)
        {
            // To land on chapter i, we must come from either:
            // - chapter i - 1
            // - chapter i - 2
            //
            // If we come from i - 1, total cost would be:
            // dp[i - 1] + energy[i]
            //
            // If we come from i - 2, total cost would be:
            // dp[i - 2] + energy[i]
            //
            // We choose the cheaper of those two possibilities.
            int bestPreviousCost = Math.Min(dp[i - 1], dp[i - 2]);

            // Add the cost of the current chapter because we must pay for every chapter
            // we land on, including this one.
            dp[i] = bestPreviousCost + energy[i];
        }

        // The answer is the minimum energy needed to land on the last chapter.
        return dp[n - 1];
    }
}

// Demo code
var solution = new Solution();

// Example 1
int[] energy1 = { 3, 2, 4, 1, 5 };
int result1 = solution.MinEnergy(energy1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 8

// Example 2
int[] energy2 = { 1, 100, 1, 1, 100, 1 };
int result2 = solution.MinEnergy(energy2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 4

// Additional quick checks
int[] energy3 = { 5, 1 };
int result3 = solution.MinEnergy(energy3);
Console.WriteLine("Additional Test 1 Result: " + result3); // Expected: 1

int[] energy4 = { 2, 7, 3 };
int result4 = solution.MinEnergy(energy4);
Console.WriteLine("Additional Test 2 Result: " + result4); // Expected: 5 (2 -> 3)