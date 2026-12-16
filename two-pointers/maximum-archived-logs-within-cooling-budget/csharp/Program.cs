/*
Title: Maximum Archived Logs Within Cooling Budget

Problem Description:
A data center archives logs in chronological order. The i-th log produces heat heat[i] when compressed.
To avoid overheating, the archive system may only process a contiguous block of logs if the total cooling
cost of that block does not exceed a given budget B.

For any chosen contiguous block heat[l..r], define its cooling cost as:

    (r - l + 1) * max(heat[l..r]) + sum(heat[l..r])

In other words, the system pays a baseline cooling charge equal to the block length multiplied by the
maximum heat inside the block, plus the sum of all heat values in the block.

Task:
Return the maximum number of consecutive logs that can be archived without exceeding the cooling budget B.

Constraints:
- 1 <= heat.length <= 200000
- 1 <= heat[i] <= 10^9
- 1 <= B <= 10^18

Key idea:
We need the maximum length of a contiguous subarray whose cost is at most B.
The cost depends on:
1. the sum of the current window
2. the maximum value inside the current window

A sliding window (two pointers) is natural because:
- We expand the right side one element at a time.
- If the window becomes too expensive, we shrink from the left.

The challenge is maintaining the maximum efficiently.
We solve that with a monotonic deque:
- It stores indices of elements in decreasing heat order.
- The front always gives the index of the maximum element in the current window.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Why O(n)?
    - Each element is added to the sliding window once.
    - Each element is removed from the sliding window at most once.
    - Each index enters and leaves the deque at most once.
    Therefore, all deque operations across the whole algorithm are linear.

    Beginner-friendly summary:
    We use two pointers to represent a current window [left..right].
    We keep:
    - runningSum = sum of values in the current window
    - a deque that lets us get the maximum value in the current window in O(1)

    For every right:
    1. Add heat[right] into the window.
    2. Update the deque so it still stores candidates for maximum in decreasing order.
    3. Compute the current cooling cost.
    4. While the cost is too large, move left forward and remove outdated indices from the deque.
    5. Record the largest valid window length seen so far.
    */
    public int MaximumArchivedLogs(int[] heat, long budget)
    {
        int n = heat.Length;

        // This will track the sum of all values currently inside the window [left..right].
        // We use long because:
        // - heat[i] can be up to 1e9
        // - n can be up to 2e5
        // So the sum can be much larger than int.
        long runningSum = 0;

        // left is the start index of the current sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // We use a LinkedList<int> as a deque of indices.
        //
        // Important invariant:
        // The heat values at these indices are in decreasing order from front to back.
        //
        // Why do we store indices instead of values?
        // Because when the left pointer moves, we need to know whether the maximum element
        // has left the window. Indices let us detect and remove expired elements.
        var deque = new LinkedList<int>();

        // Expand the window by moving right from 0 to n - 1.
        for (int right = 0; right < n; right++)
        {
            // Step 1: Add the new element to the running sum because it is now inside the window.
            runningSum += heat[right];

            // Step 2: Maintain the deque in decreasing order of heat values.
            //
            // If the new value heat[right] is greater than or equal to values at the back,
            // those smaller/equal values can never become the maximum for any future window
            // that includes heat[right], because:
            // - heat[right] is newer (farther right, so it stays in the window longer)
            // - heat[right] is at least as large
            //
            // Therefore, such indices are useless and can be removed.
            while (deque.Count > 0 && heat[deque.Last!.Value] <= heat[right])
            {
                deque.RemoveLast();
            }

            // Add the current index to the back.
            // After the removals above, the deque remains decreasing by heat value.
            deque.AddLast(right);

            // Step 3: If the current window is too expensive, shrink it from the left
            // until it becomes valid again.
            //
            // Current window length = right - left + 1
            // Current maximum = heat[deque.First.Value]
            // Current cost = length * maximum + runningSum
            //
            // We use a while loop, not an if, because the window may still be invalid
            // even after removing one element.
            while (left <= right)
            {
                int currentLength = right - left + 1;
                long currentMax = heat[deque.First!.Value];
                long cost = (long)currentLength * currentMax + runningSum;

                // If the cost is within budget, we stop shrinking.
                if (cost <= budget)
                {
                    break;
                }

                // Otherwise, the window is invalid and must be shrunk from the left.

                // Before moving left, subtract heat[left] from the running sum
                // because that element is leaving the window.
                runningSum -= heat[left];

                // If the index at the front of the deque is exactly left,
                // that means the current maximum element is leaving the window too.
                // So we must remove it from the deque.
                if (deque.Count > 0 && deque.First!.Value == left)
                {
                    deque.RemoveFirst();
                }

                // Finally, move the left boundary one step right.
                left++;
            }

            // Step 4: At this point, the window [left..right] is guaranteed valid.
            // Update the best answer with its length.
            int validLength = right - left + 1;
            if (validLength > best)
            {
                best = validLength;
            }
        }

        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] heat1 = { 3, 1, 4, 2 };
long budget1 = 16;
int result1 = solution.MaximumArchivedLogs(heat1, budget1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 2

// Example 2
int[] heat2 = { 5, 5, 5 };
long budget2 = 20;
int result2 = solution.MaximumArchivedLogs(heat2, budget2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 2

// Additional quick checks
int[] heat3 = { 1 };
long budget3 = 2; // cost = 1*1 + 1 = 2
int result3 = solution.MaximumArchivedLogs(heat3, budget3);
Console.WriteLine($"Additional Check 1 Result: {result3}"); // Expected: 1

int[] heat4 = { 10, 1, 1 };
long budget4 = 5;
int result4 = solution.MaximumArchivedLogs(heat4, budget4);
Console.WriteLine($"Additional Check 2 Result: {result4}"); // Expected: 0