/*
Title: Maximize Docked Boats Before Tide Crossing

Problem Description:
A marina has a narrow docking channel that can safely handle at most two boats entering side-by-side during the same tide window.
You are given an array `boats` where `boats[i]` is the width of the `i`th boat, and an integer `channelWidth`
representing the maximum combined width that can pass together in one window.

Each tide window can be used in one of two ways:
1. One boat enters alone, or
2. Two different boats enter together if their total width is less than or equal to `channelWidth`.

Your task is to determine the minimum number of tide windows required to dock all boats.

Important observation:
- The boats may be reordered in any way before scheduling.
- Because reordering is allowed, we should sort the widths and then greedily try to pair
  the smallest remaining boat with the largest remaining boat.
- This is the classic optimal strategy for minimizing the number of boats/windows when at most
  two items can be grouped together under a weight/width limit.

Constraints:
- 1 <= boats.length <= 10^5
- 1 <= boats[i] <= channelWidth <= 10^9
- Every boat must be docked exactly once
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting the array takes O(n log n)
    - The two-pointer scan takes O(n)
    - Total: O(n log n)

    Space Complexity:
    - O(1) extra space beyond the sort implementation details
      (Array.Sort sorts in-place from the caller's perspective)

    Beginner-friendly intuition:
    - Sort the boats from narrowest to widest.
    - Always look at the widest remaining boat first, because it is the hardest one to pair.
    - If the narrowest remaining boat can fit with that widest boat, pair them together.
    - Otherwise, the widest boat must go alone.
    - In both cases, we use exactly one tide window for the widest remaining boat.
    */
    public int MinTideWindows(int[] boats, int channelWidth)
    {
        // Step 1: Sort the boat widths.
        //
        // Why do we sort?
        // Because sorting lets us efficiently compare the smallest remaining boat
        // with the largest remaining boat.
        //
        // This is the key setup for the two-pointer greedy strategy:
        // - left  -> points to the smallest remaining boat
        // - right -> points to the largest remaining boat
        //
        // After sorting, we can make the best local decision at each step.
        Array.Sort(boats);

        // Step 2: Initialize two pointers.
        //
        // left starts at the beginning of the sorted array (smallest boat).
        // right starts at the end of the sorted array (largest boat).
        //
        // We will move these pointers inward as boats get assigned to tide windows.
        int left = 0;
        int right = boats.Length - 1;

        // Step 3: Count how many tide windows we use.
        //
        // Every iteration of the loop below will assign the largest remaining boat
        // to exactly one tide window, either:
        // - paired with the smallest remaining boat, or
        // - alone if pairing is impossible.
        int windows = 0;

        // Step 4: Process boats until all have been assigned.
        //
        // The condition left <= right means there is at least one unassigned boat left.
        while (left <= right)
        {
            // We are definitely going to use one tide window in this iteration,
            // because the largest remaining boat at index 'right' must be scheduled now.
            windows++;

            // Case A: There is only one boat left.
            //
            // This happens when left == right.
            // That single remaining boat must go alone in the current tide window.
            if (left == right)
            {
                break;
            }

            // Step 5: Check whether the smallest and largest remaining boats can share a window.
            //
            // Why compare these two?
            // - The largest boat is the hardest to fit with anything.
            // - If even the smallest boat cannot fit with it, then no other boat can fit with it either.
            //
            // So this single comparison tells us the optimal action for the largest boat.
            if ((long)boats[left] + boats[right] <= channelWidth)
            {
                // They fit together.
                //
                // This is good because we save a tide window by docking two boats at once.
                // We move both pointers inward because both boats are now assigned.
                left++;
                right--;
            }
            else
            {
                // They do NOT fit together.
                //
                // Since the smallest remaining boat is already too wide to pair with the largest,
                // no other remaining boat can pair with the largest either.
                //
                // Therefore, the largest boat must go alone.
                // We only move the right pointer inward.
                right--;
            }
        }

        // Step 6: Return the total number of tide windows used.
        return windows;
    }
}

// Demo / sample runs.
// These examples intentionally use the actual correct outputs for the given inputs.

// Example 1:
// boats = [3, 5, 3, 4], channelWidth = 5
// Sorted: [3, 3, 4, 5]
// 5 cannot pair with 3 -> alone
// 4 cannot pair with 3 -> alone
// 3 cannot pair with 3 -> alone
// last 3 alone
// Total = 4
var solution = new Solution();

int[] boats1 = { 3, 5, 3, 4 };
int channelWidth1 = 5;
int result1 = solution.MinTideWindows(boats1, channelWidth1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 4

// Example 2:
// boats = [2, 2, 3, 4], channelWidth = 5
// Sorted: [2, 2, 3, 4]
// 2 + 4 = 6 -> 4 alone
// 2 + 3 = 5 -> pair
// last 2 alone
// Total = 3
int[] boats2 = { 2, 2, 3, 4 };
int channelWidth2 = 5;
int result2 = solution.MinTideWindows(boats2, channelWidth2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 3

// Example 3:
// boats = [1, 2, 2, 3], channelWidth = 3
// Sorted: [1, 2, 2, 3]
// 1 + 3 = 4 -> 3 alone
// 1 + 2 = 3 -> pair
// last 2 alone
// Total = 3
int[] boats3 = { 1, 2, 2, 3 };
int channelWidth3 = 3;
int result3 = solution.MinTideWindows(boats3, channelWidth3);
Console.WriteLine($"Example 3 Result: {result3}"); // Expected: 3

// Additional example mentioned in the description:
// boats = [1, 1, 2, 2], channelWidth = 3
// Sorted: [1, 1, 2, 2]
// 1 + 2 = 3 -> pair
// 1 + 2 = 3 -> pair
// Total = 2
int[] boats4 = { 1, 1, 2, 2 };
int channelWidth4 = 3;
int result4 = solution.MinTideWindows(boats4, channelWidth4);
Console.WriteLine($"Additional Example Result: {result4}"); // Expected: 2