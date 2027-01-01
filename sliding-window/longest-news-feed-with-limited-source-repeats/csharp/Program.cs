/*
Title: Longest News Feed With Limited Source Repeats
Difficulty: Medium
Topic: Sliding Window

Problem Description:
A mobile app stores a user's news feed as an array of source IDs, where each element represents the publisher of one consecutive article in the order shown on screen. Product designers want to highlight the longest contiguous portion of the feed such that no single publisher appears too many times, otherwise that publisher dominates the reading experience.

Given an integer array sources and an integer limit, return the length of the longest contiguous subarray in which every distinct source ID appears at most limit times.

In other words, you must find the maximum window [l, r] such that for every source ID x inside that window, the frequency of x is less than or equal to limit.

A valid solution should run efficiently for large inputs, so approaches that check every subarray individually will be too slow.

Constraints:
- 1 <= sources.length <= 200000
- 1 <= sources[i] <= 1000000000
- 1 <= limit <= sources.length

Example 1:
Input: sources = [5, 1, 5, 2, 5, 1, 1], limit = 2
Output: 5
Explanation: The subarray [5, 1, 5, 2, 5] is invalid because source 5 appears 3 times. One longest valid subarray is [1, 5, 2, 5, 1], where source 1 appears 2 times and source 5 appears 2 times. Its length is 5.

Example 2:
Input: sources = [4, 4, 4, 3, 3, 2, 4], limit = 1
Output: 3
Explanation: Since each source may appear at most once, every valid window must contain unique source IDs only. One longest valid subarray is [4, 3, 2], which has length 3.

Your task is to implement a function that returns only the maximum length, not the subarray itself.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - O(n), where n is the length of the sources array.
    - Each element is added to the sliding window once by the right pointer,
      and removed from the sliding window at most once by the left pointer.

    Space Complexity:
    - O(k), where k is the number of distinct source IDs currently tracked
      in the frequency dictionary.
    - In the worst case, this can be O(n) if all values are different.
    */
    public int MaxLengthWithLimitedRepeats(int[] sources, int limit)
    {
        // This dictionary stores how many times each source ID appears
        // inside the CURRENT sliding window.
        //
        // Why do we need it?
        // Because the rule says every distinct source must appear at most "limit" times.
        // To quickly check whether adding a new element breaks that rule,
        // we need fast access to the current count of each source.
        //
        // Dictionary<int, int> is a good choice because:
        // - source IDs can be large (up to 1,000,000,000)
        // - they are not guaranteed to be small or continuous
        // - dictionary gives average O(1) insert/update/lookup
        var frequency = new Dictionary<int, int>();

        // "left" is the start index of our current window.
        // The window will always be [left, right].
        int left = 0;

        // This will store the best (maximum) valid window length found so far.
        int best = 0;

        // We expand the window by moving "right" from left to right across the array.
        for (int right = 0; right < sources.Length; right++)
        {
            // Step 1:
            // Include the new element sources[right] into the window.
            int currentSource = sources[right];

            // If this source has not been seen in the current window before,
            // initialize its count to 0 first.
            if (!frequency.ContainsKey(currentSource))
            {
                frequency[currentSource] = 0;
            }

            // Now increase the count because sources[right] is entering the window.
            frequency[currentSource]++;

            // Step 2:
            // If adding this element caused its count to exceed the allowed limit,
            // then the current window is invalid.
            //
            // Important observation:
            // Before adding sources[right], the window was valid.
            // Therefore, the ONLY source that can now violate the rule is currentSource.
            //
            // So we only need to shrink the window until frequency[currentSource] <= limit again.
            while (frequency[currentSource] > limit)
            {
                // The element at the left side is about to leave the window.
                int leftSource = sources[left];

                // Decrease its frequency because we are removing it from the window.
                frequency[leftSource]--;

                // Move the left boundary one step to the right,
                // making the window smaller.
                left++;

                // We keep shrinking until the violating source count is fixed.
            }

            // Step 3:
            // At this point, the window [left, right] is valid again.
            // Every source inside it appears at most "limit" times.
            int currentLength = right - left + 1;

            // Update the best answer if this valid window is longer than any previous one.
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        // After scanning the entire array, "best" holds the maximum valid window length.
        return best;
    }
}

// Demo code
var solution = new Solution();

// Example 1
int[] sources1 = { 5, 1, 5, 2, 5, 1, 1 };
int limit1 = 2;
int result1 = solution.MaxLengthWithLimitedRepeats(sources1, limit1);
Console.WriteLine(result1); // Expected: 5

// Example 2
int[] sources2 = { 4, 4, 4, 3, 3, 2, 4 };
int limit2 = 1;
int result2 = solution.MaxLengthWithLimitedRepeats(sources2, limit2);
Console.WriteLine(result2); // Expected: 3

// Additional quick check
int[] sources3 = { 1, 2, 3, 4, 5 };
int limit3 = 1;
int result3 = solution.MaxLengthWithLimitedRepeats(sources3, limit3);
Console.WriteLine(result3); // Expected: 5