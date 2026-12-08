/*
Title: Maximum Consecutive Days After Ignoring One Outlier Expense
Difficulty: Medium
Topic: Arrays

Problem Description:
You are given an integer array expenses where expenses[i] is the amount spent on day i, and an integer budget.
A finance team wants to analyze the longest consecutive period of days whose total spending stays within the
given budget. However, they are allowed to mark at most one day inside that period as an outlier and ignore
that single day's expense when computing the total.

Formally, for any contiguous subarray expenses[l..r], define its adjusted cost as the sum of all values in that
subarray minus the maximum value in that subarray, but only if you choose to ignore one day. You may also choose
not to ignore any day, in which case the adjusted cost is just the normal sum. The goal is to return the maximum
length of a contiguous subarray whose adjusted cost is less than or equal to budget.

This models a realistic reporting rule where one unusually large reimbursement or equipment purchase may be
excluded from a rolling budget check.

Constraints:
- 1 <= expenses.length <= 200000
- 0 <= expenses[i] <= 1000000000
- 0 <= budget <= 100000000000000
- The answer must be computed efficiently for large inputs.

Example 1:
Input: expenses = [4, 2, 10, 3, 1], budget = 8
Output: 4
Explanation: Consider subarray [4, 2, 10, 3]. Its total is 19. If we ignore the outlier expense 10, the adjusted
cost becomes 9, which is still too large. But subarray [2, 10, 3, 1] has total 16, and ignoring 10 gives 6,
which is within budget. So a valid answer is length 4.

Example 2:
Input: expenses = [7, 1, 2, 9, 2], budget = 5
Output: 3
Explanation: The subarray [1, 2, 9] has total 12, and ignoring 9 leaves 3, so length 3 is valid. No subarray
of length 4 can achieve adjusted cost at most 5, even after ignoring its largest value.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Why:
    - Each array element is added to the sliding window exactly once.
    - Each array element is removed from the sliding window at most once.
    - The monotonic deque stores indices and supports O(1) amortized insertion/removal.
    - Therefore the full scan is linear.

    Core idea:
    For any current window [left..right]:
        adjustedCost = sum(window) - max(window)

    Why is that enough even though the problem says "at most one day" can be ignored?
    - If we choose not to ignore any day, the cost is just sum(window).
    - If we choose to ignore one day, the best possible day to ignore is always the maximum value,
      because removing the largest value gives the smallest remaining total.
    - Therefore the minimum achievable cost for a window is exactly:
          sum(window) - max(window)
    - If that minimum cost is <= budget, then the window is valid.

    So the problem becomes:
    Find the longest contiguous subarray such that:
        sum(window) - max(window) <= budget

    To do this efficiently:
    - Use a sliding window for the current range.
    - Maintain the running sum of the window.
    - Maintain the maximum value in the window using a decreasing monotonic deque.
    */
    public int MaximumConsecutiveDays(int[] expenses, long budget)
    {
        int n = expenses.Length;

        // This will be the left boundary of our sliding window.
        int left = 0;

        // This stores the sum of all values currently inside the window [left..right].
        long windowSum = 0;

        // This stores the best (maximum) valid window length found so far.
        int bestLength = 0;

        // Monotonic deque of indices.
        // Important property:
        // - Values at these indices are in decreasing order from front to back.
        // - Therefore, the front always contains the index of the maximum element in the current window.
        //
        // Why store indices instead of values?
        // - Because when the left side of the window moves forward, we need to know whether the maximum
        //   element has fallen out of the window.
        // - Indices let us compare against 'left' directly.
        LinkedList<int> maxDeque = new LinkedList<int>();

        // Expand the window one element at a time by moving 'right' from 0 to n - 1.
        for (int right = 0; right < n; right++)
        {
            // Step 1: Add the new element to the running sum because it is now part of the window.
            windowSum += expenses[right];

            // Step 2: Insert the new index into the monotonic deque.
            //
            // We want the deque to remain decreasing by value.
            // So while the new value is greater than or equal to the value at the back,
            // those smaller/equal elements can never become the maximum for any future window
            // that also contains the new element.
            //
            // Why can they be removed?
            // - The new element is at a later index and is >= them.
            // - As long as the new element remains in the window, those removed elements are useless
            //   for answering "what is the maximum?"
            while (maxDeque.Count > 0 && expenses[maxDeque.Last!.Value] <= expenses[right])
            {
                maxDeque.RemoveLast();
            }

            // Now append the current index.
            maxDeque.AddLast(right);

            // Step 3: Shrink the window from the left while it is invalid.
            //
            // Current adjusted cost:
            //     windowSum - currentMaximum
            //
            // The current maximum is always at the front of the deque.
            while (left <= right && windowSum - expenses[maxDeque.First!.Value] > budget)
            {
                // Before moving left forward, remove expenses[left] from the running sum
                // because that element is leaving the window.
                windowSum -= expenses[left];

                // If the element leaving the window is exactly the one at the front of the deque,
                // then it was the current maximum and must also be removed from the deque.
                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // Move the left boundary to the right, making the window smaller.
                left++;
            }

            // Step 4: At this point, the window [left..right] is valid.
            // So we can safely update the best answer.
            int currentLength = right - left + 1;
            if (currentLength > bestLength)
            {
                bestLength = currentLength;
            }
        }

        return bestLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] expenses1 = { 4, 2, 10, 3, 1 };
long budget1 = 8;
int result1 = solution.MaximumConsecutiveDays(expenses1, budget1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 4

// Example 2
int[] expenses2 = { 7, 1, 2, 9, 2 };
long budget2 = 5;
int result2 = solution.MaximumConsecutiveDays(expenses2, budget2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 3

// Additional quick checks
int[] expenses3 = { 5 };
long budget3 = 0;
int result3 = solution.MaximumConsecutiveDays(expenses3, budget3);
Console.WriteLine($"Additional Check 1 Result: {result3}"); // Expected: 1, ignore the only day => adjusted cost 0

int[] expenses4 = { 1, 1, 1, 1 };
long budget4 = 2;
int result4 = solution.MaximumConsecutiveDays(expenses4, budget4);
Console.WriteLine($"Additional Check 2 Result: {result4}"); // Expected: 3 or 4? sum-max for length 4 = 4-1 = 3 > 2, so 3

int[] expenses5 = { 0, 0, 0, 0 };
long budget5 = 0;
int result5 = solution.MaximumConsecutiveDays(expenses5, budget5);
Console.WriteLine($"Additional Check 3 Result: {result5}"); // Expected: 4