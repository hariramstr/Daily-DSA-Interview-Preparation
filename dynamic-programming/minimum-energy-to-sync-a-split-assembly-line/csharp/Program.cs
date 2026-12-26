/*
Title: Minimum Energy to Sync a Split Assembly Line

Problem Description:
A factory has two parallel assembly lanes, lane A and lane B, each processing exactly n stations from left to right. At station i, the product must be processed on exactly one of the two lanes. If you choose lane A at station i, you pay energy cost a[i]; if you choose lane B, you pay b[i].

However, the line has synchronization rules. The product state after station i depends on whether the previous station used the same lane or switched lanes. Switching lanes between consecutive stations causes a reconfiguration penalty switchCost[i] (for switching between station i-1 and i, where 1 <= i < n). In addition, some stations are marked as coupled checkpoints: if station i is a checkpoint, then the lane chosen at station i must be different from the lane chosen at station i-1 and also different from the lane chosen at station i+1 whenever those neighbors exist. In other words, a checkpoint forces a local zigzag through that station.

Your task is to compute the minimum total energy needed to process all n stations while satisfying all checkpoint constraints. If it is impossible, return -1.

Constraints:
- 1 <= n <= 200000
- 0 <= a[i], b[i] <= 10^9
- 0 <= switchCost[i] <= 10^9 for 1 <= i < n
- checkpoint is a binary array of length n, where checkpoint[i] is 1 if station i is a coupled checkpoint, else 0
- The answer may exceed 32-bit integer range
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    Idea:
    We process stations from left to right with dynamic programming.

    Let lane 0 = A, lane 1 = B.

    dpA = minimum total cost for stations processed up to current index i, with station i placed on lane A
    dpB = minimum total cost for stations processed up to current index i, with station i placed on lane B

    Transition from station i-1 to i:
    - We may stay on the same lane, or switch lanes.
    - If we switch, add switchCost[i-1].

    Constraint handling:
    A checkpoint at station k requires:
    - lane[k] != lane[k-1] if k-1 exists
    - lane[k] != lane[k+1] if k+1 exists

    Observe that for any adjacent pair (i-1, i), the lanes must be different if:
    - station i is a checkpoint (it must differ from left neighbor), OR
    - station i-1 is a checkpoint (it must differ from right neighbor)

    Therefore, for each edge between consecutive stations (i-1, i), define:
    mustDifferent = checkpoint[i] == 1 || checkpoint[i - 1] == 1

    Then:
    - If mustDifferent is true, only transitions with different lanes are allowed.
    - Otherwise, both same-lane and switched-lane transitions are allowed.

    This fully captures all checkpoint rules in a local O(1) transition.
    */
    public long MinimumEnergy(long[] a, long[] b, long[] switchCost, int[] checkpoint)
    {
        int n = a.Length;

        // A very large value used to represent "impossible".
        // We keep it safely below long.MaxValue so additions do not overflow.
        const long INF = long.MaxValue / 4;

        // Base case:
        // At station 0, there is no previous station.
        // So we can simply choose lane A or lane B and pay that station's direct cost.
        long dpA = a[0];
        long dpB = b[0];

        // Process stations 1..n-1 one by one.
        for (int i = 1; i < n; i++)
        {
            // nextA / nextB will store the best cost after deciding lane for station i.
            long nextA = INF;
            long nextB = INF;

            // This edge is between station i-1 and station i.
            // The pair must be different if either endpoint is a checkpoint.
            bool mustDifferent = checkpoint[i] == 1 || checkpoint[i - 1] == 1;

            if (mustDifferent)
            {
                // Because the pair must be different:
                // - To end at A now, previous must have been B.
                // - To end at B now, previous must have been A.
                //
                // Since previous and current lanes differ, this is a switch,
                // so we must add the switching penalty switchCost[i - 1].

                if (dpB < INF)
                {
                    nextA = Math.Min(nextA, dpB + switchCost[i - 1] + a[i]);
                }

                if (dpA < INF)
                {
                    nextB = Math.Min(nextB, dpA + switchCost[i - 1] + b[i]);
                }
            }
            else
            {
                // No forced difference on this edge.
                // So all four natural transitions are allowed:
                //
                // 1) A -> A : no switch penalty
                // 2) B -> A : switch penalty
                // 3) B -> B : no switch penalty
                // 4) A -> B : switch penalty

                // End at A
                if (dpA < INF)
                {
                    nextA = Math.Min(nextA, dpA + a[i]);
                }
                if (dpB < INF)
                {
                    nextA = Math.Min(nextA, dpB + switchCost[i - 1] + a[i]);
                }

                // End at B
                if (dpB < INF)
                {
                    nextB = Math.Min(nextB, dpB + b[i]);
                }
                if (dpA < INF)
                {
                    nextB = Math.Min(nextB, dpA + switchCost[i - 1] + b[i]);
                }
            }

            // Move DP window forward.
            dpA = nextA;
            dpB = nextB;
        }

        long answer = Math.Min(dpA, dpB);
        return answer >= INF ? -1 : answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1
long[] a1 = { 3, 8, 4, 6 };
long[] b1 = { 5, 2, 7, 3 };
long[] switch1 = { 4, 1, 5 };
int[] checkpoint1 = { 0, 1, 0, 0 };
Console.WriteLine(solution.MinimumEnergy(a1, b1, switch1, checkpoint1));

// Example 2
long[] a2 = { 1, 1, 1 };
long[] b2 = { 1, 1, 1 };
long[] switch2 = { 2, 2 };
int[] checkpoint2 = { 1, 1, 1 };
Console.WriteLine(solution.MinimumEnergy(a2, b2, switch2, checkpoint2));