/*
Title: Minimum Processor Speed for Cascading Build Pipelines

Problem Description:
A company runs a nightly build system with n software modules. Module i contains buildUnits[i] units of work.
All modules must be processed in the given order by a single processor. The processor has an integer speed s,
meaning it can complete at most s units of work per minute.

The build system is organized into at most k cascading pipeline stages. Each stage must process a contiguous
block of modules, and the time of a stage is the sum over its modules of ceil(buildUnits[i] / s).

The total nightly build time is the maximum stage time among all chosen stages, because the company provisions
identical parallel workers for the stages and wants to balance the slowest stage.

Task:
Find the minimum integer processor speed s such that it is possible to partition the modules into at most k
contiguous stages and guarantee that every stage finishes within T minutes.

Notes:
- One stage containing all modules is allowed.
- A stage may contain a single module.
- Return the smallest feasible speed.

Constraints:
- 1 <= n <= 200000
- 1 <= buildUnits[i] <= 10^12
- 1 <= k <= n
- 1 <= T <= 10^18
- The answer is guaranteed to exist
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - Let n be the number of modules.
    - The feasibility check scans the array once: O(n).
    - We binary search the speed over the range [1, max(buildUnits)], which takes O(log max(buildUnits)).
    - Total: O(n * log max(buildUnits))

    Space Complexity:
    - O(1) extra space beyond the input array.
    */
    public long MinimumProcessorSpeed(long[] buildUnits, int k, long T)
    {
        // We binary search the answer because:
        // - If a speed s is feasible, then any larger speed is also feasible.
        // - This monotonic property is exactly what binary search needs.
        //
        // Why is it monotonic?
        // Increasing speed can only decrease or keep the same each module's time:
        // ceil(buildUnits[i] / s)
        // Therefore stage times never increase, so a feasible partition remains feasible.

        long left = 1;
        long right = 0;

        // The maximum possible answer we ever need to test is max(buildUnits).
        // At speed = max(buildUnits), every module takes at most 1 minute.
        // Since k <= n and the answer is guaranteed to exist, this upper bound is safe.
        foreach (long units in buildUnits)
        {
            if (units > right)
            {
                right = units;
            }
        }

        // Standard "find first true" binary search:
        // - left..right is the current candidate range
        // - when mid is feasible, we try smaller speeds
        // - when mid is not feasible, we must try larger speeds
        while (left < right)
        {
            long mid = left + (right - left) / 2;

            if (CanFinish(buildUnits, k, T, mid))
            {
                right = mid;
            }
            else
            {
                left = mid + 1;
            }
        }

        return left;
    }

    private bool CanFinish(long[] buildUnits, int k, long T, long speed)
    {
        // This method answers:
        // "If the processor speed is exactly 'speed', can we split the modules into at most k
        // contiguous stages so that every stage time is <= T?"
        //
        // Key idea:
        // First convert each module into the number of minutes it needs at this speed:
        // time[i] = ceil(buildUnits[i] / speed)
        //
        // Then the problem becomes:
        // Can we partition this sequence into at most k contiguous groups such that
        // each group's sum is <= T?
        //
        // For this transformed problem, a greedy scan is optimal:
        // - Keep adding modules to the current stage while the sum stays <= T.
        // - If adding the next module would exceed T, start a new stage.
        //
        // Why greedy works:
        // - To minimize the number of stages, each stage should be packed as much as possible.
        // - Starting a new stage earlier than necessary can only increase the number of stages.
        //
        // Therefore, the greedy stage count is the minimum number of stages needed.
        // If that minimum is <= k, then the speed is feasible.

        int stagesUsed = 1;   // We start with the first stage.
        long currentStageTime = 0;

        foreach (long units in buildUnits)
        {
            // Compute ceil(units / speed) safely using integer arithmetic.
            // Formula: (units + speed - 1) / speed
            //
            // This avoids floating-point errors and is standard for ceiling division.
            long moduleTime = (units + speed - 1) / speed;

            // If even a single module takes more than T minutes, then no partition can help,
            // because every stage containing this module would exceed T.
            if (moduleTime > T)
            {
                return false;
            }

            // Try to place this module into the current stage.
            // If it fits, we extend the current stage.
            if (currentStageTime + moduleTime <= T)
            {
                currentStageTime += moduleTime;
            }
            else
            {
                // Otherwise, we must start a new stage at this module.
                stagesUsed++;
                currentStageTime = moduleTime;

                // Early exit:
                // If we already need more than k stages, this speed is not feasible.
                if (stagesUsed > k)
                {
                    return false;
                }
            }
        }

        // If we finished the scan using at most k stages, the speed works.
        return true;
    }
}

// Demo code

var solution = new Solution();

// Example 1
long[] buildUnits1 = { 8, 5, 10, 7 };
int k1 = 2;
long T1 = 7;
long result1 = solution.MinimumProcessorSpeed(buildUnits1, k1, T1);
Console.WriteLine(result1); // Expected: 3

// Corrected Example 2 based on the note in the prompt:
// buildUnits = [15, 1, 1, 1, 15], k = 3, T = 4
long[] buildUnits2 = { 15, 1, 1, 1, 15 };
int k2 = 3;
long T2 = 4;
long result2 = solution.MinimumProcessorSpeed(buildUnits2, k2, T2);
Console.WriteLine(result2); // Expected: 4

// Additional quick sanity check:
// If k = n, each module can be its own stage.
// Then we only need every individual module time <= T.
long[] buildUnits3 = { 100, 200, 300 };
int k3 = 3;
long T3 = 2;
long result3 = solution.MinimumProcessorSpeed(buildUnits3, k3, T3);
Console.WriteLine(result3); // Expected: 150 because ceil(300 / 150) = 2