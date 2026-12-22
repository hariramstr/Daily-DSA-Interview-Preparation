/*
Title: Minimize Unused Space in a Shared Storage Row
Difficulty: Medium
Topic: Two Pointers

Problem Description:
A company is loading equipment cases into a long storage row. Each case has a positive integer width, and the row has a fixed capacity limit. You are given an array widths where widths[i] is the width of the i-th case in the current order, and an integer capacity representing the maximum total width that can fit in the row at one time.

You may choose exactly one contiguous group of cases to place into the row. The total width of the chosen group must be less than or equal to capacity. Your goal is to maximize the used width, which is equivalent to minimizing the unused space left in the row.

Return the minimum unused space after choosing the best contiguous group. If no single case can fit, return capacity.

This problem is intended to be solved efficiently using the two pointers / sliding window technique. Since all widths are positive, once a window exceeds capacity, moving the left pointer forward is enough to restore validity.

Constraints:
- 1 <= widths.length <= 200000
- 1 <= widths[i] <= 1000000000
- 1 <= capacity <= 1000000000
- All values are integers

Example 1:
Input: widths = [4, 2, 7, 1, 3], capacity = 8
Output: 0
Explanation: The contiguous group [7, 1] uses exactly 8 units, so no space is wasted.

Example 2:
Input: widths = [5, 6, 2], capacity = 4
Output: 2
Explanation: The only fitting group is [2], which uses 2 units, leaving 2 unused units.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the sliding window once by moving the right pointer.
    - Each element is removed from the sliding window at most once by moving the left pointer.
    - Therefore, the total amount of pointer movement is linear.

    Space Complexity: O(1)
    - We only use a few variables: pointers, running sum, and best sum.
    - No extra data structures proportional to input size are needed.
    */
    public int MinUnusedSpace(int[] widths, int capacity)
    {
        // The left pointer marks the beginning of the current contiguous window.
        // We will expand the window with the right pointer and shrink it from the left
        // whenever the total width becomes too large.
        int left = 0;

        // We store the sum of the current window.
        // long is used instead of int for extra safety, because while the final answer
        // fits in int, intermediate sums can be large when many values are added.
        long currentSum = 0;

        // This keeps track of the largest valid window sum we have seen so far.
        // "Valid" means the sum is <= capacity.
        // Maximizing used width directly minimizes unused space.
        long bestUsedWidth = 0;

        // Move the right pointer from left to right across the array.
        // At each step, we try to include widths[right] in the current window.
        for (int right = 0; right < widths.Length; right++)
        {
            // Step 1: Expand the window by including the current rightmost case.
            // Why this is necessary:
            // We want to consider every possible contiguous group, and the sliding window
            // technique does this efficiently by growing the window one element at a time.
            currentSum += widths[right];

            // Step 2: If the window is too large, shrink it from the left until it becomes valid.
            // Why shrinking from the left works:
            // All widths are positive integers. That means adding more elements can only increase
            // the sum, and removing elements from the left can only decrease it.
            // Because of this positivity property, once the sum exceeds capacity, the only way
            // to restore validity while keeping the window contiguous is to move left forward.
            while (currentSum > capacity && left <= right)
            {
                // Remove the leftmost element from the current window.
                currentSum -= widths[left];

                // Move the left boundary one step to the right.
                left++;
            }

            // Step 3: At this point, the window [left..right] is guaranteed to be valid
            // (or empty in edge-like transitions, though with positive numbers and this loop,
            // it will represent the current valid contiguous segment).
            //
            // We now compare its total used width against the best valid width found so far.
            // Why this is necessary:
            // The problem asks us to minimize unused space, which is:
            //     capacity - usedWidth
            // So minimizing unused space is exactly the same as maximizing usedWidth.
            if (currentSum > bestUsedWidth)
            {
                bestUsedWidth = currentSum;
            }
        }

        // Final step: Convert the best used width into unused space.
        // If no case fits, bestUsedWidth remains 0, and the result becomes capacity,
        // which matches the problem statement.
        return (int)(capacity - bestUsedWidth);
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] widths1 = { 4, 2, 7, 1, 3 };
int capacity1 = 8;
int result1 = solution.MinUnusedSpace(widths1, capacity1);
Console.WriteLine(result1); // Expected: 0

// Example 2
int[] widths2 = { 5, 6, 2 };
int capacity2 = 4;
int result2 = solution.MinUnusedSpace(widths2, capacity2);
Console.WriteLine(result2); // Expected: 2

// Additional quick checks
int[] widths3 = { 1, 2, 3 };
int capacity3 = 3;
int result3 = solution.MinUnusedSpace(widths3, capacity3);
Console.WriteLine(result3); // Expected: 0 because [1,2] or [3] fits exactly

int[] widths4 = { 10, 11, 12 };
int capacity4 = 5;
int result4 = solution.MinUnusedSpace(widths4, capacity4);
Console.WriteLine(result4); // Expected: 5 because nothing fits