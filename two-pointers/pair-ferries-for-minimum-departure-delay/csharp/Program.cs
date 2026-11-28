/*
Title: Pair Ferries for Minimum Departure Delay

Problem Description:
A port authority runs a shuttle system where each ferry can carry at most two cargo trucks.
You are given an array arrivalTimes where arrivalTimes[i] is the minute when the i-th truck
reaches the dock, and an integer maxWait.

A ferry may depart with either one truck or two trucks, but if two trucks share the same ferry,
the difference between their arrival times must be at most maxWait. Each truck can be assigned
to at most one ferry.

Your task is to compute the minimum number of ferries needed to transport all trucks.

A truck may leave alone even if it could have been paired, but the goal is to minimize the total
number of ferries. The trucks do not need to be processed in the given order; you may reorder them
when planning departures.

This problem is intended to be solved efficiently using sorting and a two-pointer strategy.
After sorting the arrival times, a good solution should decide whether the earliest remaining truck
can share a ferry with the latest remaining truck that still satisfies the waiting constraint.

Constraints:
- 1 <= arrivalTimes.length <= 100000
- 0 <= arrivalTimes[i] <= 10^9
- 0 <= maxWait <= 10^9

Example 1:
Input: arrivalTimes = [4, 1, 7, 3, 6], maxWait = 2
Output: 3
Explanation:
Sort the times to get [1, 3, 4, 6, 7].
Pair (1, 3) because the difference is 2,
pair (4, 6) because the difference is 2,
and truck 7 leaves alone.
So 3 ferries are enough.

Example 2:
Input: arrivalTimes = [2, 10, 11, 20], maxWait = 1
Output: 3
Explanation:
After sorting, only trucks arriving at 10 and 11 can share a ferry.
Trucks 2 and 20 must each leave alone.
Therefore the minimum number of ferries is 3.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n log n)
    - We sort the array once, which costs O(n log n).
    - Then we scan it with two pointers, which costs O(n).

    Space Complexity: O(1) extra space (ignoring the sorting implementation details)
    - We sort the input array in place.
    - We only use a few integer variables after that.

    Beginner-friendly idea:
    1. Sort the arrival times.
    2. Try to pair trucks whenever possible.
    3. To minimize the number of ferries, we want to maximize the number of valid pairs.
    4. A greedy strategy works:
       - Look at the earliest remaining truck and the latest remaining truck.
       - If they can share a ferry, pair them.
       - If they cannot, then the latest truck is too far away from the earliest truck.
         Since the earliest truck is the smallest time, it also cannot pair with that latest truck
         if we keep the latest truck for later with someone even earlier (which does not exist).
         So the latest truck must go alone.
    */
    public int MinFerries(int[] arrivalTimes, int maxWait)
    {
        // Step 1:
        // Sort the arrival times so that trucks are arranged from earliest arrival to latest arrival.
        //
        // Why this is necessary:
        // The waiting constraint for a pair depends only on the difference between two arrival times.
        // Once the array is sorted, we can reason about the smallest and largest remaining trucks easily.
        // Sorting is the foundation that makes the two-pointer greedy strategy possible.
        Array.Sort(arrivalTimes);

        // Step 2:
        // Create two pointers:
        // - left points to the earliest remaining truck
        // - right points to the latest remaining truck
        //
        // Why two pointers:
        // We want to repeatedly decide what to do with the trucks at the extremes of the remaining range.
        // This lets us make a greedy decision in O(1) time per step.
        int left = 0;
        int right = arrivalTimes.Length - 1;

        // Step 3:
        // Count how many ferries we use.
        // Every iteration of the loop will assign either:
        // - one truck to a ferry, or
        // - two trucks to a ferry.
        int ferries = 0;

        // Step 4:
        // Process trucks until all have been assigned.
        //
        // The condition left <= right means:
        // - if left < right, there are at least two trucks remaining
        // - if left == right, exactly one truck remains
        while (left <= right)
        {
            // Every loop iteration uses exactly one ferry.
            // We will decide whether that ferry carries:
            // - one truck (the truck at 'right'), or
            // - two trucks (the trucks at 'left' and 'right').
            ferries++;

            // If both pointers are on the same truck, only one truck remains.
            // That truck must take a ferry alone.
            //
            // Why this check matters:
            // We must avoid pairing a truck with itself.
            if (left == right)
            {
                break;
            }

            // Compute the difference between the latest remaining truck and the earliest remaining truck.
            //
            // Because the array is sorted:
            // arrivalTimes[right] >= arrivalTimes[left]
            //
            // If this difference is within maxWait, then these two trucks can share a ferry.
            int difference = arrivalTimes[right] - arrivalTimes[left];

            if (difference <= maxWait)
            {
                // Case 1: The earliest and latest remaining trucks CAN share a ferry.
                //
                // What we do:
                // Pair them together and move both pointers inward.
                //
                // Why this greedy choice is good:
                // Pairing the earliest truck with the latest possible truck is safe and efficient.
                // It uses one ferry for two trucks, which is always beneficial when valid.
                // Also, using the latest truck now prevents wasting a pairing opportunity.
                left++;
                right--;
            }
            else
            {
                // Case 2: The earliest and latest remaining trucks CANNOT share a ferry.
                //
                // Important reasoning:
                // Since arrivalTimes[left] is the smallest remaining time,
                // the truck at 'right' is too far from the earliest truck.
                //
                // The problem statement specifically points toward the strategy of checking
                // the earliest remaining truck against the latest remaining truck.
                //
                // If the latest truck cannot be paired with the earliest truck under the constraint,
                // then in this greedy framework we send the latest truck alone and keep trying
                // to form valid pairs among the smaller times.
                //
                // So:
                // - the truck at 'right' takes a ferry alone
                // - move only the right pointer inward
                right--;
            }
        }

        return ferries;
    }
}

// Demo code:
// Create sample inputs, call the solution, and print the results.

var solution = new Solution();

// Example 1
int[] arrivalTimes1 = { 4, 1, 7, 3, 6 };
int maxWait1 = 2;
int result1 = solution.MinFerries((int[])arrivalTimes1.Clone(), maxWait1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2
int[] arrivalTimes2 = { 2, 10, 11, 20 };
int maxWait2 = 1;
int result2 = solution.MinFerries((int[])arrivalTimes2.Clone(), maxWait2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional demo cases for learning and verification

// Single truck: must use one ferry
int[] arrivalTimes3 = { 5 };
int maxWait3 = 10;
int result3 = solution.MinFerries((int[])arrivalTimes3.Clone(), maxWait3);
Console.WriteLine($"Single Truck Result: {result3}");

// All trucks can be paired perfectly
int[] arrivalTimes4 = { 1, 2, 3, 4 };
int maxWait4 = 3;
int result4 = solution.MinFerries((int[])arrivalTimes4.Clone(), maxWait4);
Console.WriteLine($"All Pairable Result: {result4}");

// No trucks can be paired
int[] arrivalTimes5 = { 1, 10, 20, 30 };
int maxWait5 = 0;
int result5 = solution.MinFerries((int[])arrivalTimes5.Clone(), maxWait5);
Console.WriteLine($"No Pairing Result: {result5}");