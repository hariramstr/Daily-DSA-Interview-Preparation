/*
Title: Minimum Watering Rate for Potted Plant Deliveries

Problem Description:
A nursery prepares potted plants for delivery in a fixed order. The i-th plant needs water[i] milliliters of water before it can be loaded onto the truck. A single watering machine works at a constant rate of x milliliters per hour, and plants are watered one at a time in the given order. Watering a plant can be split across hours, but the machine cannot work on two plants at the same time. For logistics reasons, all plants must be fully watered within h hours.

Your task is to find the minimum integer watering rate x such that the entire list of plants can be completed within h hours.

If the machine waters at rate x, then the time needed for a plant requiring water[i] milliliters is ceil(water[i] / x) hours. The total time is the sum of these values over all plants.

Return the smallest possible integer x.

Constraints:
- 1 <= water.length <= 100000
- 1 <= water[i] <= 1000000000
- water.length <= h <= 1000000000
- x must be a positive integer

Key Insight:
This is a classic "binary search on the answer" problem.

Why binary search works:
- If a watering rate x is fast enough to finish within h hours,
  then any larger rate will also be fast enough.
- If a watering rate x is too slow,
  then any smaller rate will also be too slow.

That means the search space is monotonic:
slow ... slow ... slow ... fast ... fast ... fast

So instead of checking every possible rate from 1 up to max(water),
we can use binary search to find the smallest rate that works efficiently.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(n * log m)
      where:
      n = number of plants
      m = maximum water requirement among all plants

      Explanation:
      - Each binary search step checks whether a candidate rate works.
      - That check scans the entire array once, which costs O(n).
      - Binary search over the range [1, max(water)] takes O(log m) steps.

    Space Complexity:
    - O(1) extra space
      We only use a few variables and do not allocate extra data structures
      proportional to the input size.
    */
    public int MinWateringRate(int[] water, int h)
    {
        // Step 1:
        // We need to define the binary search range.
        //
        // The minimum possible watering rate is 1:
        // - Because x must be a positive integer.
        //
        // The maximum possible watering rate is the largest single plant requirement:
        // - If we water at this rate, even the largest plant finishes in 1 hour.
        // - Since h is guaranteed to be at least water.Length, this upper bound is always enough.
        int left = 1;
        int right = 0;

        // Step 2:
        // Find the maximum value in the water array.
        //
        // Why do we do this?
        // - It gives us a safe upper bound for binary search.
        // - There is no need to search above the largest plant requirement,
        //   because increasing beyond that does not reduce any single plant below 1 hour.
        foreach (int amount in water)
        {
            if (amount > right)
            {
                right = amount;
            }
        }

        // Step 3:
        // Perform binary search on the answer space.
        //
        // Invariant we maintain:
        // - The true minimum valid rate is somewhere in [left, right].
        //
        // Goal:
        // - Find the smallest rate that allows completion within h hours.
        while (left < right)
        {
            // Step 3a:
            // Compute the middle candidate rate.
            //
            // We use this form to avoid overflow:
            // left + (right - left) / 2
            //
            // Even though int is likely safe here, this is the standard best practice.
            int mid = left + (right - left) / 2;

            // Step 3b:
            // Check whether watering at rate = mid is fast enough.
            //
            // If it is fast enough:
            // - mid could be the answer
            // - but maybe there is an even smaller valid rate
            // - so we keep searching the left half, including mid
            //
            // If it is not fast enough:
            // - mid is too small
            // - every smaller rate is also too small
            // - so we search the right half, excluding mid
            if (CanFinishWithinHours(water, h, mid))
            {
                right = mid;
            }
            else
            {
                left = mid + 1;
            }
        }

        // Step 4:
        // When left == right, binary search has converged.
        //
        // This value is the smallest valid watering rate.
        return left;
    }

    private bool CanFinishWithinHours(int[] water, int h, int rate)
    {
        // We use long for totalHours because:
        // - water.Length can be as large as 100000
        // - each ceil(water[i] / rate) can also be large
        // - summing into int could overflow
        long totalHours = 0;

        // Step 1:
        // Compute the total hours needed if the machine waters at the given rate.
        //
        // For each plant:
        // required hours = ceil(water[i] / rate)
        //
        // Integer math trick for ceiling division:
        // ceil(a / b) = (a + b - 1) / b
        //
        // Why this works:
        // - Normal integer division truncates downward.
        // - Adding b - 1 before dividing effectively rounds up when needed.
        foreach (int amount in water)
        {
            totalHours += (amount + rate - 1L) / rate;

            // Important optimization:
            // If we already exceeded h, we can stop early.
            //
            // Why?
            // - We only care whether totalHours <= h.
            // - Once totalHours > h, this rate is definitely too slow.
            // - No need to process the remaining plants.
            if (totalHours > h)
            {
                return false;
            }
        }

        // If we finished the loop without exceeding h,
        // then this rate is sufficient.
        return totalHours <= h;
    }
}

// ------------------------------------------------------------
// Demo Code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1:
// water = [30, 11, 23, 4, 20], h = 6
// Expected output: 23
int[] water1 = { 30, 11, 23, 4, 20 };
int h1 = 6;
int result1 = solution.MinWateringRate(water1, h1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2:
// water = [5, 8, 10], h = 7
// Expected output: 4
int[] water2 = { 5, 8, 10 };
int h2 = 7;
int result2 = solution.MinWateringRate(water2, h2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional quick demo:
int[] water3 = { 1, 1, 1, 1 };
int h3 = 4;
int result3 = solution.MinWateringRate(water3, h3);
Console.WriteLine($"Additional Demo Result: {result3}");