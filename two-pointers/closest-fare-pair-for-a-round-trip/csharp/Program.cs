/*
Title: Closest Fare Pair for a Round Trip

Problem Description:
You are planning a round trip using two separate lists of ticket prices. The first list, `outbound`,
contains prices for flights leaving your city, and the second list, `returnFare`, contains prices
for flights coming back. Both lists are sorted in non-decreasing order. You are also given an integer
`budget` representing the maximum total amount you want to spend.

Choose exactly one price from `outbound` and exactly one price from `returnFare` such that their sum
is as close as possible to `budget` without exceeding it. Return the total price of the best pair.
If no valid pair exists, return `-1`.

If multiple pairs produce the same best total price, you only need to return that total, not the actual pair.

The solution should be efficient for large inputs, so a brute-force O(n * m) approach is too slow.
This problem is a classic use case for the two-pointer technique on sorted arrays.

Constraints:
- 1 <= outbound.length, returnFare.length <= 200000
- 1 <= outbound[i], returnFare[i] <= 1000000000
- 1 <= budget <= 2000000000
- outbound is sorted in non-decreasing order
- returnFare is sorted in non-decreasing order

Example 1:
Input: outbound = [90, 120, 140, 200], returnFare = [80, 110, 130], budget = 250
Output: 250
Explanation: The pair 120 + 130 = 250 exactly matches the budget, so it is the best possible answer.

Example 2:
Input: outbound = [150, 180, 220], returnFare = [90, 100, 140], budget = 200
Output: -1
Explanation: Every possible pair exceeds the budget, so there is no valid round-trip combination.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n + m)
    - We use one pointer for the outbound array and one pointer for the returnFare array.
    - Each pointer moves in only one direction across its array.
    - Therefore, each element is processed at most once.

    Space Complexity: O(1)
    - We only use a few extra variables.
    - No additional data structures proportional to input size are needed.
    */
    public int ClosestFarePair(int[] outbound, int[] returnFare, int budget)
    {
        // This variable stores the best valid total found so far.
        // We initialize it to -1 to represent "no valid pair has been found yet".
        int bestTotal = -1;

        // We start the first pointer at the beginning of the outbound array.
        // Why?
        // - outbound is sorted in non-decreasing order.
        // - Starting from the smallest outbound fare allows us to gradually try larger outbound values.
        int i = 0;

        // We start the second pointer at the end of the returnFare array.
        // Why?
        // - returnFare is also sorted in non-decreasing order.
        // - Starting from the largest return fare gives us the biggest possible sum for the current outbound fare.
        // - If that sum is too large, we can reduce it by moving this pointer left.
        int j = returnFare.Length - 1;

        // Continue while both pointers are still inside their arrays.
        // If either pointer goes out of range, there are no more pairs to examine.
        while (i < outbound.Length && j >= 0)
        {
            // Compute the current pair's total cost.
            // We cast to long before adding to be extra safe during arithmetic,
            // even though the final valid sum fits within int under the given constraints.
            long currentTotal = (long)outbound[i] + returnFare[j];

            // Case 1: The current total is greater than the budget.
            if (currentTotal > budget)
            {
                // This pair is invalid because it exceeds the allowed budget.
                //
                // Why do we move j left?
                // - returnFare[j] is currently too large when combined with outbound[i].
                // - Since returnFare is sorted, moving left gives us a smaller or equal return fare.
                // - That is the only move that can reduce the sum while keeping the current outbound fare.
                //
                // Why not move i right here?
                // - Moving i right would increase or keep the outbound fare the same,
                //   which would make the sum even larger or unchanged.
                // - That cannot help when we already exceed the budget.
                j--;
            }
            else
            {
                // Case 2: The current total is within budget.
                // This means it is a valid candidate answer.

                // If this valid total is better than anything we have seen before,
                // update bestTotal.
                //
                // "Better" means larger, because we want the sum as close as possible
                // to the budget without going over it.
                if (currentTotal > bestTotal)
                {
                    bestTotal = (int)currentTotal;
                }

                // If we hit the budget exactly, this is the best possible answer.
                // No valid sum can be larger than budget without exceeding it.
                // So we can return immediately.
                if (currentTotal == budget)
                {
                    return budget;
                }

                // Since the current total is valid but still below budget,
                // we try to make it larger to get closer to the budget.
                //
                // Why do we move i right?
                // - outbound is sorted.
                // - Moving i right gives us a larger or equal outbound fare.
                // - That may increase the total and produce a better valid answer.
                //
                // Why not move j left here?
                // - Moving j left would reduce the return fare,
                //   making the total smaller, which moves us farther from the budget.
                i++;
            }
        }

        // If no valid pair was ever found, bestTotal is still -1.
        // Otherwise, it contains the largest sum <= budget.
        return bestTotal;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] outbound1 = { 90, 120, 140, 200 };
int[] returnFare1 = { 80, 110, 130 };
int budget1 = 250;
int result1 = solution.ClosestFarePair(outbound1, returnFare1, budget1);
Console.WriteLine(result1); // Expected: 250

// Example 2
int[] outbound2 = { 150, 180, 220 };
int[] returnFare2 = { 90, 100, 140 };
int budget2 = 200;
int result2 = solution.ClosestFarePair(outbound2, returnFare2, budget2);
Console.WriteLine(result2); // Expected: -1

// Additional demo
int[] outbound3 = { 50, 60, 75, 100 };
int[] returnFare3 = { 40, 55, 65, 90 };
int budget3 = 130;
int result3 = solution.ClosestFarePair(outbound3, returnFare3, budget3);
Console.WriteLine(result3); // One best total is 130 (40 + 90 or 65 + 65 if available; here 40 + 90 = 130)