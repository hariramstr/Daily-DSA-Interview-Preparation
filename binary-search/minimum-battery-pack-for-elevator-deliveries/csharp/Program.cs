/*
Title: Minimum Battery Pack for Elevator Deliveries

Problem Description:
A service robot must deliver packages to apartments in a high-rise building. The robot starts on floor 0 with a fully charged battery pack of capacity B units. You are given an array floors where floors[i] is the destination floor of the i-th delivery, and the deliveries must be completed in the given order. Moving from floor x to floor y consumes |x - y| battery units. After each delivery, the robot may instantly swap in a fresh battery pack of the same capacity B before starting the next trip segment. However, a single trip segment between two consecutive recharge points must never require more than B battery units.

Your task is to find the minimum integer battery capacity B that allows the robot to complete all deliveries in order, assuming it can choose the best times to recharge. The robot begins at floor 0 before the first delivery. Recharging is allowed after any delivery, including immediately after reaching a floor, but not in the middle of traveling between two floors.

In other words, partition the route 0 -> floors[0] -> floors[1] -> ... -> floors[n-1] into contiguous segments so that the total travel distance within every segment is at most B. Return the smallest possible B.

A typical solution uses binary search on the battery capacity B and a greedy feasibility check that scans the route from left to right, starting a new segment whenever adding the next move would exceed B.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Building the route move costs: O(n)
    - Each feasibility check: O(n)
    - Binary search over the answer range: O(log S), where S is the total route distance
    - Total: O(n log S)

    Space Complexity:
    - O(n) for storing the move costs
    - The rest is O(1)
    */
    public long MinimumBatteryPack(int[] floors)
    {
        // Step 1:
        // We convert the floor sequence into a sequence of move costs.
        //
        // Why do this?
        // The robot travels:
        //   0 -> floors[0] -> floors[1] -> ... -> floors[n-1]
        //
        // Each individual move has a fixed battery cost equal to the absolute difference
        // between consecutive floors.
        //
        // Once we have these move costs, the problem becomes:
        // "Split this array of non-negative numbers into contiguous groups so that the
        // largest group sum is as small as possible."
        //
        // Since recharging is allowed only after a delivery, we are allowed to split
        // only between moves, which matches partitioning the move-cost array into
        // contiguous segments.
        int n = floors.Length;
        long[] moves = new long[n];

        long previousFloor = 0;
        long totalDistance = 0;
        long maxSingleMove = 0;

        for (int i = 0; i < n; i++)
        {
            // Compute the battery needed for the move from the previous floor
            // to the current delivery floor.
            long currentFloor = floors[i];
            long cost = Math.Abs(currentFloor - previousFloor);

            moves[i] = cost;
            totalDistance += cost;

            // This tracks the largest single move.
            //
            // Why is this important?
            // Even if we recharge as often as possible, a single move cannot be split.
            // So the battery capacity B must be at least as large as the largest
            // individual move cost.
            if (cost > maxSingleMove)
            {
                maxSingleMove = cost;
            }

            previousFloor = currentFloor;
        }

        // Step 2:
        // Establish the binary search range.
        //
        // Lower bound:
        //   At minimum, B must be able to cover the largest single move.
        //
        // Upper bound:
        //   In the worst case, we never recharge at all, so B could be the total
        //   route distance.
        //
        // The answer is guaranteed to lie in [maxSingleMove, totalDistance].
        long left = maxSingleMove;
        long right = totalDistance;

        // Step 3:
        // Binary search for the smallest feasible battery capacity.
        //
        // Why binary search works:
        // If a battery capacity B is feasible, then any larger capacity is also feasible.
        // This is a monotonic property:
        //   infeasible ... infeasible, feasible ... feasible
        //
        // That pattern is exactly what binary search needs.
        while (left < right)
        {
            // Use this form to avoid overflow:
            // mid = left + (right - left) / 2
            long mid = left + (right - left) / 2;

            // Check whether this candidate battery capacity is enough.
            if (CanCompleteWithBattery(moves, mid))
            {
                // If mid works, try to find an even smaller valid answer.
                right = mid;
            }
            else
            {
                // If mid does not work, we must increase the battery capacity.
                left = mid + 1;
            }
        }

        // When the loop ends, left == right, and that value is the minimum feasible B.
        return left;
    }

    private bool CanCompleteWithBattery(long[] moves, long batteryCapacity)
    {
        // This method performs the greedy feasibility check.
        //
        // Goal:
        // Determine whether we can partition the move-cost array into contiguous segments
        // such that every segment sum is <= batteryCapacity.
        //
        // Greedy strategy:
        // Scan from left to right and keep adding moves to the current segment
        // for as long as the total does not exceed batteryCapacity.
        // If adding the next move would exceed batteryCapacity, start a new segment
        // right before that move.
        //
        // Why this greedy strategy is correct:
        // To make a fixed battery capacity work, we should pack each segment as much
        // as possible before recharging. Starting a new segment earlier than necessary
        // never helps reduce the maximum segment sum requirement for the current B.
        //
        // Important observation:
        // The problem places no limit on how many times we may recharge.
        // Therefore, as long as every individual move is <= batteryCapacity,
        // we can always split often enough to finish the route.
        //
        // This means the greedy scan below will always succeed whenever no single move
        // exceeds batteryCapacity. Still, we implement the full left-to-right segment
        // construction because it directly matches the problem statement and teaches
        // the intended pattern.

        long currentSegmentSum = 0;

        for (int i = 0; i < moves.Length; i++)
        {
            long moveCost = moves[i];

            // First, if even one move is larger than the battery capacity,
            // then this battery capacity is impossible immediately.
            //
            // Why?
            // Because recharging is not allowed in the middle of a move.
            if (moveCost > batteryCapacity)
            {
                return false;
            }

            // Try to add this move to the current segment.
            if (currentSegmentSum + moveCost <= batteryCapacity)
            {
                // It fits, so we keep extending the current segment.
                currentSegmentSum += moveCost;
            }
            else
            {
                // It does not fit.
                //
                // Therefore, we must recharge after the previous delivery and start
                // a brand-new segment beginning with this move.
                currentSegmentSum = moveCost;
            }
        }

        // If we processed all moves without any single move exceeding the capacity,
        // then the route is feasible.
        return true;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] floors1 = { 5, 1, 7 };
long result1 = solution.MinimumBatteryPack(floors1);
Console.WriteLine($"Example 1 result: {result1}");

// Example 2
int[] floors2 = { 2, 4, 6, 3 };
long result2 = solution.MinimumBatteryPack(floors2);
Console.WriteLine($"Example 2 result: {result2}");

// Additional quick checks
int[] floors3 = { 10 };
long result3 = solution.MinimumBatteryPack(floors3);
Console.WriteLine($"Single delivery result: {result3}");

int[] floors4 = { 3, 3, 3 };
long result4 = solution.MinimumBatteryPack(floors4);
Console.WriteLine($"Repeated same floor result: {result4}");