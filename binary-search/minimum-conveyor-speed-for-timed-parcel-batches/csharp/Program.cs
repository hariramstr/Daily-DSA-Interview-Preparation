/*
Title: Minimum Conveyor Speed for Timed Parcel Batches
Difficulty: Medium
Topic: Binary Search

Problem Description:
A warehouse uses a single conveyor to process parcel batches in a fixed order. The i-th batch contains parcels[i] items and must be fully processed no later than deadlines[i] minutes from the start of the shift. The conveyor runs at a constant integer speed s, meaning it can process s items per minute. A batch cannot be split across multiple conveyors, and batches must be handled one after another in the given order. If a batch has x items, it takes ceil(x / s) whole minutes to finish that batch.

Your task is to return the minimum integer conveyor speed s such that every batch finishes by its own deadline. If no speed can satisfy all deadlines, return -1.

This is a decision-search problem: for a candidate speed, you can simulate the total elapsed time and check whether each batch completes on time. The feasibility of a speed is monotonic: if a speed works, any larger speed also works.

Constraints:
- 1 <= parcels.length == deadlines.length <= 100000
- 1 <= parcels[i] <= 1000000000
- 1 <= deadlines[i] <= 1000000000
- deadlines are not guaranteed to be sorted, but they apply to the batches in the given order
- Use 64-bit arithmetic for accumulated time

Example 1:
Input: parcels = [8, 5, 10], deadlines = [3, 5, 8]
Output: 4
Explanation: At speed 4, times are ceil(8/4)=2, ceil(5/4)=2, ceil(10/4)=3, so completion times are 2, 4, and 7. All are within deadlines. Speed 3 fails because completion times become 3, 5, and 9, and the last batch misses its deadline.

Example 2:
Input: parcels = [7, 7, 7], deadlines = [1, 2, 2]
Output: -1
Explanation: The first batch must finish in 1 minute, so speed must be at least 7. Even then, the second batch finishes at time 2, but the third batch finishes at time 3, which exceeds its deadline of 2. Therefore no valid speed exists.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Feasibility check for one speed takes O(n), because we simulate all batches once.
    - Binary search tries O(log M) speeds, where M is the search range of possible speeds.
    - Overall: O(n log M)

    Space Complexity:
    - O(1) extra space, ignoring the input arrays.
    */
    public int MinimumConveyorSpeed(int[] parcels, int[] deadlines)
    {
        // Step 1:
        // Validate basic input assumptions.
        // This is not strictly necessary for competitive programming style problems,
        // but it makes the method safer and easier to understand in real-world code.
        if (parcels == null || deadlines == null || parcels.Length != deadlines.Length || parcels.Length == 0)
        {
            return -1;
        }

        int n = parcels.Length;

        // Step 2:
        // Before doing binary search, we can detect one impossible situation immediately:
        // each batch takes at least 1 whole minute, no matter how fast the conveyor is,
        // because processing time is ceil(x / s), and x >= 1.
        //
        // Therefore, after processing the first i+1 batches, the earliest possible completion
        // time is at least i+1 minutes.
        //
        // If any deadline[i] is smaller than i+1, then even an infinitely fast conveyor
        // could not finish that many batches by that time.
        //
        // Example:
        // deadlines = [1, 2, 2]
        // The third batch is index 2, so at least 3 minutes are needed to finish 3 batches.
        // But deadline[2] = 2, so it is impossible.
        for (int i = 0; i < n; i++)
        {
            long minimumPossibleCompletionTime = i + 1L;
            if (deadlines[i] < minimumPossibleCompletionTime)
            {
                return -1;
            }
        }

        // Step 3:
        // We now prepare the binary search range.
        //
        // Lower bound:
        // The speed must be at least 1, because speed is a positive integer.
        long left = 1;

        // Upper bound:
        // A safe and very useful upper bound is the maximum parcel count.
        //
        // Why is this enough?
        // If speed >= max(parcels), then every batch finishes in exactly 1 minute,
        // because ceil(parcels[i] / speed) = 1 for every batch.
        //
        // So if any speed can work at all, then this upper bound will also work,
        // because it gives the fastest possible "1 minute per batch" schedule.
        //
        // If even this upper bound does not work, then no speed can work and we return -1.
        long right = 0;
        for (int i = 0; i < n; i++)
        {
            if (parcels[i] > right)
            {
                right = parcels[i];
            }
        }

        // Step 4:
        // Check whether the best-case practical upper bound is feasible.
        // This is important because binary search assumes there is at least one valid answer
        // inside the search range. If there is none, we should return -1 immediately.
        if (!CanFinishAllBatches(parcels, deadlines, right))
        {
            return -1;
        }

        // Step 5:
        // Standard binary search on the answer.
        //
        // We are searching for the minimum speed that works.
        // Because feasibility is monotonic:
        // - if speed s works, then any speed > s also works
        // - if speed s fails, then any speed < s also fails
        //
        // This monotonic property is exactly what makes binary search valid here.
        while (left < right)
        {
            // Compute the middle speed carefully using 64-bit arithmetic.
            // This avoids overflow that could happen with (left + right) / 2.
            long mid = left + (right - left) / 2;

            // Step 5a:
            // Test whether this candidate speed is sufficient.
            if (CanFinishAllBatches(parcels, deadlines, mid))
            {
                // If mid works, then the answer could be mid or something smaller.
                // So we keep the left half, including mid.
                right = mid;
            }
            else
            {
                // If mid does not work, then every speed <= mid also does not work.
                // So we must search strictly above mid.
                left = mid + 1;
            }
        }

        // Step 6:
        // At the end of binary search, left == right, and that value is the minimum
        // feasible speed.
        return (int)left;
    }

    private bool CanFinishAllBatches(int[] parcels, int[] deadlines, long speed)
    {
        // This variable stores the total elapsed time after processing batches in order.
        // We use long because the accumulated time can exceed the 32-bit integer range.
        long elapsedMinutes = 0;

        // We simulate the batches one by one in the given order.
        // Order matters because the problem states the conveyor processes them sequentially.
        for (int i = 0; i < parcels.Length; i++)
        {
            // Compute how many whole minutes this batch needs at the current speed.
            //
            // We need ceil(parcels[i] / speed).
            // For positive integers, a common integer-only formula is:
            // ceil(a / b) = (a + b - 1) / b
            //
            // We cast to long implicitly by using the long variable 'speed',
            // which keeps the arithmetic safe.
            long minutesForThisBatch = (parcels[i] + speed - 1) / speed;

            // Add this batch's processing time to the running total.
            // This gives the completion time of the current batch.
            elapsedMinutes += minutesForThisBatch;

            // Immediately check whether the current batch misses its own deadline.
            //
            // This early check is important for two reasons:
            // 1. Correctness: every batch has its own deadline, not just the final one.
            // 2. Efficiency: as soon as one batch fails, we can stop and return false.
            if (elapsedMinutes > deadlines[i])
            {
                return false;
            }
        }

        // If we processed every batch and none missed its deadline,
        // then this speed is feasible.
        return true;
    }
}

// Demo code:
// Create the sample inputs from the problem statement,
// call the solution method, and print the results.

var solution = new Solution();

// Example 1
int[] parcels1 = { 8, 5, 10 };
int[] deadlines1 = { 3, 5, 8 };
int result1 = solution.MinimumConveyorSpeed(parcels1, deadlines1);
Console.WriteLine(result1); // Expected: 4

// Example 2
int[] parcels2 = { 7, 7, 7 };
int[] deadlines2 = { 1, 2, 2 };
int result2 = solution.MinimumConveyorSpeed(parcels2, deadlines2);
Console.WriteLine(result2); // Expected: -1