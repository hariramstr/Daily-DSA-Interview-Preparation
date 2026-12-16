/*
Title: Longest Lunch Break Within Spending Limit
Difficulty: Easy
Topic: Sliding Window

Problem Description:
You are given an array costs where costs[i] is the price of the i-th food item bought during a workday,
in the exact order the items were purchased. You are also given an integer budget.

A lunch break is defined as any contiguous segment of purchases.

Your task is to find the maximum number of consecutive purchases that can fit within the given budget,
meaning the sum of the chosen segment is less than or equal to budget.

Return the length of the longest such contiguous segment.
If no single purchase can be afforded, return 0.

This problem is a classic sliding window problem:
- Because all costs are non-negative,
- We can expand the right side of a window,
- And whenever the sum becomes too large, we shrink from the left
  until the window becomes valid again.

Constraints:
- 1 <= costs.length <= 100000
- 0 <= costs[i] <= 10000
- 0 <= budget <= 1000000000

Example 1:
Input: costs = [2, 1, 3, 2, 1], budget = 5
Output: 2

Explanation:
Possible valid contiguous segments with sum <= 5 include:
- [2, 1] => sum = 3, length = 2
- [1, 3] => sum = 4, length = 2
- [3, 2] => sum = 5, length = 2
- [2, 1] => sum = 3, length = 2
No segment of length 3 has sum <= 5, so the answer is 2.

Example 2:
Input: costs = [4, 0, 1, 2, 1], budget = 3
Output: 3

Explanation:
The valid longest segments include:
- [0, 1, 2] => sum = 3, length = 3
No valid contiguous segment of length 4 has sum <= 3, so the answer is 3.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the window once when the right pointer moves.
    - Each element is removed from the window at most once when the left pointer moves.
    - Therefore, the total work is linear in the size of the array.

    Space Complexity: O(1)
    - We only use a few variables: left pointer, running sum, and best length.
    - No extra data structures proportional to input size are needed.
    */
    public int LongestLunchBreak(int[] costs, int budget)
    {
        // This pointer marks the beginning of our current sliding window.
        // The window always represents a contiguous segment from left to right.
        int left = 0;

        // This variable stores the sum of all values currently inside the window.
        // We keep it updated as we expand or shrink the window.
        long currentSum = 0;

        // This stores the best (maximum) valid window length found so far.
        int maxLength = 0;

        // We move the right pointer from the start of the array to the end.
        // At each step, we try to include costs[right] in the current window.
        for (int right = 0; right < costs.Length; right++)
        {
            // Step 1: Expand the window to include the new item at index "right".
            // Why?
            // We want to consider all contiguous segments, and expanding the right side
            // lets us build larger candidate segments.
            currentSum += costs[right];

            // Step 2: If the window is too expensive, shrink it from the left.
            // Why?
            // The problem requires the sum to be <= budget.
            // Since all numbers are non-negative, once the sum exceeds the budget,
            // the only way to make it valid again is to remove items from the left.
            while (currentSum > budget && left <= right)
            {
                // Remove the leftmost item from the running sum,
                // because it is no longer part of the window after we move left forward.
                currentSum -= costs[left];

                // Move the left boundary one step to the right.
                left++;
            }

            // Step 3: At this point, the window is guaranteed to be valid:
            // currentSum <= budget
            //
            // So we can safely calculate its length and compare it with the best answer.
            int currentLength = right - left + 1;

            // If this valid window is longer than any previously seen valid window,
            // update the answer.
            if (currentLength > maxLength)
            {
                maxLength = currentLength;
            }
        }

        // If no valid purchase exists, maxLength will remain 0.
        // Otherwise, it will contain the length of the longest valid contiguous segment.
        return maxLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] costs1 = { 2, 1, 3, 2, 1 };
int budget1 = 5;
int result1 = solution.LongestLunchBreak(costs1, budget1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 2

// Example 2
int[] costs2 = { 4, 0, 1, 2, 1 };
int budget2 = 3;
int result2 = solution.LongestLunchBreak(costs2, budget2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 3

// Additional demo: no single purchase can be afforded
int[] costs3 = { 5, 6, 7 };
int budget3 = 4;
int result3 = solution.LongestLunchBreak(costs3, budget3);
Console.WriteLine("Example 3 Result: " + result3); // Expected: 0

// Additional demo: all zero-cost purchases fit
int[] costs4 = { 0, 0, 0, 0 };
int budget4 = 0;
int result4 = solution.LongestLunchBreak(costs4, budget4);
Console.WriteLine("Example 4 Result: " + result4); // Expected: 4