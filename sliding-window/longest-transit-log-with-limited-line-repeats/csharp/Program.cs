/*
Title: Longest Transit Log With Limited Line Repeats
Difficulty: Hard
Topic: Sliding Window

Problem Description:
A city transit team stores a passenger's travel history as an array lines, where lines[i]
is the transit line ID used for the i-th ride in chronological order.

We need to find the length of the longest contiguous block of rides such that no single
line ID appears more than limit times inside that block.

In other words, for a chosen subarray, every distinct value inside it must have frequency
<= limit.

Return 0 if lines is empty.

Constraints:
- 0 <= lines.length <= 2 * 10^5
- 1 <= lines[i] <= 10^9
- 1 <= limit <= lines.length + 1

Examples:
1) lines = [5,1,5,2,5,1,2,2], limit = 2
   Output: 5
   One valid longest window is [1,5,2,5,1]

2) lines = [7,7,7,8,8,9,7,8], limit = 1
   Output: 3
   One valid longest window is [7,8,9] or [9,7,8]
*/

using System;
using System.Collections.Generic;

public class Solution
{
    public int LongestValidTransitLog(int[] lines, int limit)
    {
        /*
        Time Complexity:
        - O(n), where n is the length of the array.
          Each element is added to the sliding window once, and removed from the
          sliding window at most once.

        Space Complexity:
        - O(k), where k is the number of distinct line IDs currently tracked in the
          frequency dictionary. In the worst case, this can be O(n).
        */

        // If the input array is empty, there is no subarray at all,
        // so the longest valid length must be 0.
        if (lines == null || lines.Length == 0)
        {
            return 0;
        }

        // This dictionary stores:
        // key   -> a transit line ID
        // value -> how many times that line ID appears in the current window
        //
        // Why a dictionary?
        // Because line IDs can be as large as 10^9, so we cannot use a simple array
        // indexed by line ID. A Dictionary<int, int> lets us store counts only for
        // values that actually appear.
        var frequency = new Dictionary<int, int>();

        // left marks the beginning of the current sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // We expand the window by moving right from 0 to lines.Length - 1.
        for (int right = 0; right < lines.Length; right++)
        {
            int currentLine = lines[right];

            // Step 1: Include lines[right] into the current window.
            //
            // We are growing the window to the right by one element.
            // So we must update the frequency count for that line ID.
            if (!frequency.ContainsKey(currentLine))
            {
                frequency[currentLine] = 0;
            }
            frequency[currentLine]++;

            // Step 2: If adding this element caused its count to exceed the allowed limit,
            // the current window is no longer valid.
            //
            // Important observation:
            // Before adding lines[right], the window was valid.
            // After adding one new value, only that one value's frequency could have become invalid.
            // No other value's count increased.
            //
            // Therefore, we only need to repair the window while frequency[currentLine] > limit.
            while (frequency[currentLine] > limit)
            {
                int leftLine = lines[left];

                // Remove the element at the left side of the window,
                // because we are shrinking the window from the left until it becomes valid again.
                frequency[leftLine]--;

                // Move left forward to reflect the smaller window.
                left++;
            }

            // Step 3: At this point, the window [left..right] is valid again.
            //
            // Why is it valid?
            // Because we kept shrinking until the only possible violating value
            // (currentLine) no longer exceeds limit.
            // Since all other counts were already valid before adding currentLine,
            // the whole window is now valid.
            int currentLength = right - left + 1;

            // Step 4: Update the best answer if this valid window is the largest so far.
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        // After processing every possible right endpoint, best contains the answer.
        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] lines1 = { 5, 1, 5, 2, 5, 1, 2, 2 };
int limit1 = 2;
int result1 = solution.LongestValidTransitLog(lines1, limit1);
Console.WriteLine(result1); // Expected: 5

// Example 2
int[] lines2 = { 7, 7, 7, 8, 8, 9, 7, 8 };
int limit2 = 1;
int result2 = solution.LongestValidTransitLog(lines2, limit2);
Console.WriteLine(result2); // Expected: 3

// Additional demo: empty input
int[] lines3 = Array.Empty<int>();
int limit3 = 1;
int result3 = solution.LongestValidTransitLog(lines3, limit3);
Console.WriteLine(result3); // Expected: 0