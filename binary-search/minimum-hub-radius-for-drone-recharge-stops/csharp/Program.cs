/*
Title: Minimum Hub Radius for Drone Recharge Stops
Difficulty: Hard
Topic: Binary Search

Problem Description:
A logistics company operates drones along a straight desert corridor. There are n delivery checkpoints positioned on the x-axis, given in strictly increasing order by the array checkpoints. The company may build at most k recharge hubs, and every hub can be placed at any real-valued position on the same line. A drone checkpoint is considered covered if its distance to at least one hub is at most R, where R is the hub service radius.

Your task is to compute the minimum possible value of R such that all checkpoints can be covered using at most k hubs.

This is an optimization problem: you are not asked to output hub locations, only the smallest feasible radius. The answer should be returned as an integer if all checkpoint positions are integers and the optimal radius is an integer; otherwise, assume the judge accepts a floating-point answer within 1e-6 absolute error.

A common approach is to binary search on the answer R and, for each candidate radius, greedily determine how many hubs are required. If a hub is placed to cover the leftmost uncovered checkpoint as far to the right as possible, it covers a continuous interval of length 2 * R.

Constraints:
- 1 <= n <= 2 * 10^5
- 1 <= k <= n
- 0 <= checkpoints[i] <= 10^9
- checkpoints is strictly increasing

Example 1:
Input: checkpoints = [1, 2, 8, 12, 17], k = 2
Output: 4
Explanation: Place one hub near 5 to cover checkpoints 1, 2, and 8, and another near 13 to cover 12 and 17. Radius 4 is sufficient. No smaller integer radius can cover all checkpoints with only 2 hubs.

Example 2:
Input: checkpoints = [0, 4, 7, 11, 20], k = 3
Output: 2
Explanation: One optimal placement is hubs centered at 2, 9, and 20. Their radius-2 coverage intervals are [0,4], [7,11], and [18,22], which cover all checkpoints. Radius 1.999... would fail because checkpoint gaps force at least 4 hubs.
*/

using System;
using System.Globalization;

public class Solution
{
    /*
    Time Complexity:
    - Feasibility check for one radius R: O(n)
      We scan the checkpoints once from left to right.
    - Binary search iterations: O(log(range / precision))
      Here range is at most 1e9, and precision is around 1e-7 to safely print 1e-6 accurate answers.
    - Total: O(n * log(range / precision))

    Space Complexity:
    - O(1) extra space beyond the input array
      We only use a few variables while scanning.
    */
    public double MinHubRadius(int[] checkpoints, int k)
    {
        int n = checkpoints.Length;

        // If we are allowed to build at least one hub per checkpoint,
        // then every checkpoint can have its own hub placed exactly on it.
        // In that case, the minimum radius is 0.
        if (k >= n)
        {
            return 0.0;
        }

        // We binary search the answer R.
        //
        // Why binary search works:
        // - If a radius R is sufficient to cover all checkpoints with at most k hubs,
        //   then any larger radius is also sufficient.
        // - This creates a monotonic true/false pattern:
        //     false false false ... true true true
        // - Binary search is the standard tool for finding the smallest value
        //   where such a monotonic condition becomes true.
        //
        // Lower bound:
        // - Radius can never be negative, so 0 is a valid lower bound.
        double left = 0.0;

        // Upper bound:
        // - In the worst case, one hub could cover everything if placed in the middle
        //   of the first and last checkpoint.
        // - A safe upper bound is the full span from first to last checkpoint.
        //   This is larger than necessary, but perfectly safe for binary search.
        double right = checkpoints[n - 1] - checkpoints[0];

        // We perform a fixed number of iterations instead of using while(right-left > eps).
        //
        // Why fixed iterations?
        // - It avoids subtle floating-point loop termination issues.
        // - 80 iterations is far more than enough to shrink an interval of size 1e9
        //   down to much smaller than 1e-6.
        for (int iteration = 0; iteration < 80; iteration++)
        {
            double mid = (left + right) / 2.0;

            // Check whether this candidate radius is enough.
            if (CanCoverAll(checkpoints, k, mid))
            {
                // If mid works, we try to do even better (smaller radius),
                // so we move the right boundary down.
                right = mid;
            }
            else
            {
                // If mid does not work, we need a larger radius,
                // so we move the left boundary up.
                left = mid;
            }
        }

        // After binary search, right is our best approximation of the minimum feasible radius.
        return right;
    }

    private bool CanCoverAll(int[] checkpoints, int k, double radius)
    {
        int n = checkpoints.Length;

        // This variable counts how many hubs we have used so far.
        int hubsUsed = 0;

        // This index points to the leftmost checkpoint that is not yet covered.
        int i = 0;

        // We greedily place hubs until all checkpoints are covered.
        while (i < n)
        {
            // We are about to place one new hub.
            hubsUsed++;

            // If we already exceeded the allowed number of hubs,
            // then this radius is not feasible.
            if (hubsUsed > k)
            {
                return false;
            }

            // Greedy strategy:
            // - Look at the leftmost uncovered checkpoint, checkpoints[i].
            // - To maximize coverage, place the hub as far right as possible
            //   while still covering checkpoints[i].
            // - If the hub center is at checkpoints[i] + radius,
            //   then its coverage interval becomes:
            //       [checkpoints[i], checkpoints[i] + 2 * radius]
            //
            // Why is this greedy choice optimal?
            // - The leftmost uncovered checkpoint must be covered by the current hub.
            // - Any hub covering it cannot have its center farther right than checkpoints[i] + radius.
            // - Therefore, placing it exactly there gives the farthest possible right endpoint,
            //   which can only help cover more future checkpoints.
            double coverRight = checkpoints[i] + 2.0 * radius;

            // Now skip every checkpoint that lies inside this hub's coverage interval.
            //
            // We use a small epsilon in the comparison to reduce the chance that
            // a checkpoint exactly on the boundary is missed because of floating-point rounding.
            while (i < n && checkpoints[i] <= coverRight + 1e-12)
            {
                i++;
            }
        }

        // If we covered all checkpoints without using more than k hubs,
        // then this radius is feasible.
        return true;
    }
}

// Demo code
var solution = new Solution();

// Example 1
int[] checkpoints1 = { 1, 2, 8, 12, 17 };
int k1 = 2;
double result1 = solution.MinHubRadius(checkpoints1, k1);

// The expected answer is 4.
// Our algorithm finds the minimum real radius; for this example it should be exactly 4.
Console.WriteLine(result1.ToString("0.######", CultureInfo.InvariantCulture));

// Example 2
int[] checkpoints2 = { 0, 4, 7, 11, 20 };
int k2 = 3;
double result2 = solution.MinHubRadius(checkpoints2, k2);

// The expected answer is 2.
Console.WriteLine(result2.ToString("0.######", CultureInfo.InvariantCulture));