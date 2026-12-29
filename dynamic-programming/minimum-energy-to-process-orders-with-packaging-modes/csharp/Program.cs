/*
Title: Minimum Energy to Process Orders with Packaging Modes
Difficulty: Medium
Topic: Dynamic Programming

Problem Description:
A fulfillment center must process a sequence of customer orders in the given order. For each order, the machine can use exactly one of two packaging modes: Standard or Reinforced. If order i is packed in Standard mode, it consumes standard[i] units of energy. If it is packed in Reinforced mode, it consumes reinforced[i] units of energy.

However, switching the machine's packaging mode between two consecutive orders is expensive. If order i - 1 and order i are packed using different modes, an additional switchCost units of energy are consumed for that transition. There is no switching cost before the first order.

Your task is to compute the minimum total energy required to process all orders.

This is not a reordering problem: the orders must remain in their original sequence. You only choose which mode is used for each order. A correct solution should be efficient enough for large input sizes.

Constraints:
- 1 <= n <= 100000
- standard.length == reinforced.length == n
- 1 <= standard[i], reinforced[i] <= 1000000000
- 0 <= switchCost <= 1000000000
- The answer fits in a 64-bit signed integer.

Example 1:
Input: standard = [4, 2, 7], reinforced = [3, 8, 2], switchCost = 5
Output: 13

Example 2:
Input: standard = [6, 1, 6, 1], reinforced = [2, 9, 2, 9], switchCost = 3
Output: 14
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    We process the orders from left to right exactly once.
    For each order, we keep only two running values:
    - the minimum total energy if the current order is packed in Standard mode
    - the minimum total energy if the current order is packed in Reinforced mode

    Because each state depends only on the previous order's two states,
    we do not need a full DP array. Two variables are enough.
    */
    public long MinEnergy(int[] standard, int[] reinforced, long switchCost)
    {
        // Basic validation to make the method safer and easier to understand.
        // The problem guarantees valid input, but these checks help beginners
        // see what assumptions the algorithm relies on.
        if (standard == null || reinforced == null)
        {
            throw new ArgumentNullException("Input arrays cannot be null.");
        }

        if (standard.Length != reinforced.Length || standard.Length == 0)
        {
            throw new ArgumentException("Input arrays must have the same non-zero length.");
        }

        int n = standard.Length;

        // dpStandard means:
        // "Minimum total energy needed to process orders up to the current index,
        //  with the CURRENT order packed in Standard mode."
        //
        // dpReinforced means:
        // "Minimum total energy needed to process orders up to the current index,
        //  with the CURRENT order packed in Reinforced mode."
        //
        // For the very first order:
        // - If we choose Standard, the cost is simply standard[0]
        // - If we choose Reinforced, the cost is simply reinforced[0]
        //
        // There is NO switching cost before the first order, because there is no
        // previous order to switch from.
        long dpStandard = standard[0];
        long dpReinforced = reinforced[0];

        // Now process each remaining order one by one.
        for (int i = 1; i < n; i++)
        {
            // To compute the best cost for making order i Standard,
            // there are exactly two possibilities:
            //
            // 1) Previous order was also Standard:
            //    total = previous dpStandard + standard[i]
            //    No switching cost is added because the mode stays the same.
            //
            // 2) Previous order was Reinforced:
            //    total = previous dpReinforced + switchCost + standard[i]
            //    We add switchCost because the mode changes from Reinforced to Standard.
            //
            // We choose the smaller of these two possibilities.
            long nextStandard = Math.Min(
                dpStandard + standard[i],
                dpReinforced + switchCost + standard[i]
            );

            // Similarly, to compute the best cost for making order i Reinforced,
            // there are again two possibilities:
            //
            // 1) Previous order was also Reinforced:
            //    total = previous dpReinforced + reinforced[i]
            //    No switching cost.
            //
            // 2) Previous order was Standard:
            //    total = previous dpStandard + switchCost + reinforced[i]
            //    Add switchCost because we switched modes.
            //
            // Again, we keep the minimum.
            long nextReinforced = Math.Min(
                dpReinforced + reinforced[i],
                dpStandard + switchCost + reinforced[i]
            );

            // Move the DP window forward.
            // After this assignment:
            // - dpStandard represents the best cost up to order i ending in Standard
            // - dpReinforced represents the best cost up to order i ending in Reinforced
            dpStandard = nextStandard;
            dpReinforced = nextReinforced;
        }

        // After processing all orders, the final order can end in either mode.
        // The answer is the smaller of:
        // - best total energy ending in Standard
        // - best total energy ending in Reinforced
        return Math.Min(dpStandard, dpReinforced);
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] standard1 = { 4, 2, 7 };
int[] reinforced1 = { 3, 8, 2 };
long switchCost1 = 5;

long result1 = solution.MinEnergy(standard1, reinforced1, switchCost1);
Console.WriteLine(result1); // Expected: 13

// Example 2
int[] standard2 = { 6, 1, 6, 1 };
int[] reinforced2 = { 2, 9, 2, 9 };
long switchCost2 = 3;

long result2 = solution.MinEnergy(standard2, reinforced2, switchCost2);
Console.WriteLine(result2); // Expected: 14

// Additional small sanity check
int[] standard3 = { 5 };
int[] reinforced3 = { 2 };
long switchCost3 = 100;

long result3 = solution.MinEnergy(standard3, reinforced3, switchCost3);
Console.WriteLine(result3); // Expected: 2