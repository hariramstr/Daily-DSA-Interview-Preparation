/*
Title: Longest Checkout Segment With At Most K Price Overrides

Problem Description:
A retail system records the price category of each scanned item in a checkout session as an integer array prices,
where prices[i] is the category code of the i-th scanned item.

A segment is considered audit-friendly if, by overriding the category code of at most k items inside that segment,
all items in the segment can be made to have the same category code.

In other words, for any chosen window, we may change the value of up to k elements to match the most frequent
category already present in that window. We must return the length of the longest contiguous segment for which this
is possible.

Constraints:
- 1 <= prices.length <= 100000
- 0 <= prices[i] <= 100000
- 0 <= k <= prices.length

Examples:
1) prices = [4,4,2,4,3,4,4], k = 1
   Output: 4

2) prices = [1,2,2,2,1,1,2], k = 2
   Output: 5
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the sliding window once when the right pointer moves forward.
    - Each element is removed from the sliding window at most once when the left pointer moves forward.
    - Therefore, the total work is linear in the size of the array.

    Space Complexity: O(m)
    - We store frequencies of values currently seen in the window.
    - m is the number of distinct category codes encountered.
    - In the worst case, this can be O(n).
    */
    public int LongestAuditFriendlySegment(int[] prices, int k)
    {
        // This dictionary stores how many times each category code appears
        // inside the current sliding window [left, right].
        //
        // Why do we need this?
        // Because for any window, the best target value to convert everything into
        // is the value that already appears the most often.
        // If we know the frequency of each value, we can determine how many items
        // would need to be overridden.
        var frequency = new Dictionary<int, int>();

        // left marks the beginning of the current window.
        int left = 0;

        // maxFrequencyInWindow stores the highest frequency of any single category
        // that we have seen while expanding the current window.
        //
        // Important idea:
        // If the current window length is windowSize, and the most frequent value
        // appears maxFrequencyInWindow times, then the number of overrides needed is:
        //
        //     windowSize - maxFrequencyInWindow
        //
        // because all other values would need to be changed to match the most frequent one.
        //
        // We keep this value as we expand the window.
        int maxFrequencyInWindow = 0;

        // bestLength stores the answer found so far.
        int bestLength = 0;

        // Move the right pointer from left to right across the array,
        // growing the window one element at a time.
        for (int right = 0; right < prices.Length; right++)
        {
            int currentValue = prices[right];

            // Step 1: Add the new right-side element into the frequency map.
            //
            // This updates the state of the current window [left, right].
            if (!frequency.ContainsKey(currentValue))
            {
                frequency[currentValue] = 0;
            }

            frequency[currentValue]++;

            // Step 2: Update the maximum frequency seen in the current window.
            //
            // Why is this necessary?
            // Because the number of required overrides depends on the count of the
            // most frequent value in the window.
            //
            // Example:
            // Window = [4,4,2,4]
            // Frequencies: 4 -> 3, 2 -> 1
            // maxFrequencyInWindow = 3
            // windowSize = 4
            // overrides needed = 4 - 3 = 1
            maxFrequencyInWindow = Math.Max(maxFrequencyInWindow, frequency[currentValue]);

            // Step 3: Check whether the current window is invalid.
            //
            // Current window size:
            int windowSize = right - left + 1;

            // Number of overrides needed to make the whole window uniform:
            int overridesNeeded = windowSize - maxFrequencyInWindow;

            // If overridesNeeded > k, then this window is too expensive to fix,
            // so we must shrink it from the left until it becomes valid again.
            //
            // Why shrinking works:
            // This is a classic sliding window pattern.
            // Once a window becomes invalid, making it even larger will not help.
            // So we move left forward to reduce the window size.
            while (overridesNeeded > k)
            {
                int leftValue = prices[left];

                // Remove the leftmost element from the frequency map,
                // because it is no longer inside the window after left moves.
                frequency[leftValue]--;

                // Move the left boundary to the right, shrinking the window.
                left++;

                // Recompute the current window size after shrinking.
                windowSize = right - left + 1;

                // We intentionally do NOT recompute maxFrequencyInWindow downward here.
                //
                // Why is that okay?
                // This is a well-known optimization for this problem.
                // maxFrequencyInWindow may become "stale" (too large) after shrinking,
                // but that does not break correctness of the final answer.
                //
                // It only means we might temporarily allow a window to look more valid
                // than it truly is. However, because right only moves forward and left
                // only moves forward, the algorithm still correctly finds the maximum length.
                //
                // This keeps the solution O(n), because recomputing the exact maximum
                // frequency on every shrink would be more expensive.
                overridesNeeded = windowSize - maxFrequencyInWindow;
            }

            // Step 4: At this point, the window is valid:
            // windowSize - maxFrequencyInWindow <= k
            //
            // So we can safely update the best answer.
            bestLength = Math.Max(bestLength, right - left + 1);
        }

        return bestLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] prices1 = { 4, 4, 2, 4, 3, 4, 4 };
int k1 = 1;
int result1 = solution.LongestAuditFriendlySegment(prices1, k1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 4

// Example 2
int[] prices2 = { 1, 2, 2, 2, 1, 1, 2 };
int k2 = 2;
int result2 = solution.LongestAuditFriendlySegment(prices2, k2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 5

// Additional quick checks
int[] prices3 = { 7 };
int k3 = 0;
int result3 = solution.LongestAuditFriendlySegment(prices3, k3);
Console.WriteLine($"Additional Check 1 Result: {result3}"); // Expected: 1

int[] prices4 = { 5, 5, 5, 5 };
int k4 = 2;
int result4 = solution.LongestAuditFriendlySegment(prices4, k4);
Console.WriteLine($"Additional Check 2 Result: {result4}"); // Expected: 4

int[] prices5 = { 1, 2, 3, 4 };
int k5 = 1;
int result5 = solution.LongestAuditFriendlySegment(prices5, k5);
Console.WriteLine($"Additional Check 3 Result: {result5}"); // Expected: 2