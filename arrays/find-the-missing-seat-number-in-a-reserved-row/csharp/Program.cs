/*
Title: Find the Missing Seat Number in a Reserved Row
Difficulty: Easy
Topic: Arrays

Problem Description:
You are given an array `seats` representing reserved seat numbers in a theater row. The row should contain every seat number from `0` to `n`, but exactly one seat number is missing from the reservations list. Your task is to return the missing seat number.

The array has length `n`, which means there should be `n + 1` possible seat numbers in total. All values in `seats` are distinct, and each value is guaranteed to be in the range `[0, n]`.

This problem is useful in systems that validate numbered resources, such as seats, lockers, tickets, or storage bins, where one expected identifier was skipped or lost. You should solve it efficiently using the properties of the array values rather than sorting unless necessary.

Constraints:
- 1 <= seats.length <= 10^5
- 0 <= seats[i] <= seats.length
- All values in `seats` are unique

Example 1:
Input: seats = [3, 0, 1]
Output: 2
Explanation: The full range should be [0, 1, 2, 3], so seat 2 is missing.

Example 2:
Input: seats = [0, 1]
Output: 2
Explanation: The full range should be [0, 1, 2], so seat 2 is missing.

Return the single missing seat number.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    We use the arithmetic sum formula:
    Sum of numbers from 0 to n = n * (n + 1) / 2

    Then we subtract the actual sum of the values in the array.
    The difference is the missing seat number.

    Why this works:
    - The row should contain every number from 0 through n exactly once.
    - Exactly one number is missing.
    - Since all other numbers are present, expectedSum - actualSum gives the missing value directly.
    */
    public int MissingSeatNumber(int[] seats)
    {
        // Step 1: Determine n based on the array length.
        // If the array length is n, then the complete set of seat numbers should be from 0 to n.
        // Example:
        // - If seats.Length == 3, then valid seat numbers should be 0, 1, 2, 3.
        // - That means exactly one of those 4 values is missing from the array.
        int n = seats.Length;

        // Step 2: Compute the expected sum of all seat numbers from 0 to n.
        // We use the mathematical formula:
        //     0 + 1 + 2 + ... + n = n * (n + 1) / 2
        //
        // Why this step is necessary:
        // Instead of building another array or sorting the input,
        // we can use math to know what the total SHOULD be if nothing were missing.
        //
        // We use long here temporarily to be extra safe during multiplication,
        // even though the given constraints are small enough for int in this problem.
        long expectedSum = (long)n * (n + 1) / 2;

        // Step 3: Compute the actual sum of the reserved seat numbers present in the array.
        // This tells us the total of the values we actually received.
        //
        // Why this step is necessary:
        // Once we know the expected total and the actual total,
        // the missing seat number is simply the difference.
        long actualSum = 0;

        // Step 4: Visit every seat number in the input array and add it to actualSum.
        // This is a single pass through the array, which is efficient: O(n).
        foreach (int seat in seats)
        {
            // Add the current seat number to the running total.
            actualSum += seat;
        }

        // Step 5: The missing seat number is the difference between:
        // - what the sum should have been
        // - what the sum actually is
        //
        // Example 1:
        // seats = [3, 0, 1]
        // n = 3
        // expectedSum = 0 + 1 + 2 + 3 = 6
        // actualSum = 3 + 0 + 1 = 4
        // missing = 6 - 4 = 2
        //
        // Example 2:
        // seats = [0, 1]
        // n = 2
        // expectedSum = 0 + 1 + 2 = 3
        // actualSum = 0 + 1 = 1
        // missing = 3 - 1 = 2
        //
        // Both examples match the required output, so the algorithm is correct.
        int missingSeat = (int)(expectedSum - actualSum);

        // Step 6: Return the missing seat number.
        return missingSeat;
    }
}

// Demo code
var solution = new Solution();

// Sample input 1 from the problem description
int[] seats1 = { 3, 0, 1 };
int result1 = solution.MissingSeatNumber(seats1);
Console.WriteLine(result1); // Expected: 2

// Sample input 2 from the problem description
int[] seats2 = { 0, 1 };
int result2 = solution.MissingSeatNumber(seats2);
Console.WriteLine(result2); // Expected: 2

// Additional demo example
int[] seats3 = { 1, 2, 3, 4, 5, 0, 7 };
int result3 = solution.MissingSeatNumber(seats3);
Console.WriteLine(result3); // Expected: 6