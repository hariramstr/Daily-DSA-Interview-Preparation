/*
Title: Longest Moderation Window With Per-Keyword Strike Limits

Problem Description:
A content moderation system processes a stream of flagged posts in chronological order.
Each post is represented by a lowercase keyword string in the array `flags`, where
`flags[i]` is the primary violation keyword attached to the i-th flagged post.

The system also provides an integer `limit`, meaning that within any review batch,
no single keyword is allowed to appear more than `limit` times.

Your task is to find the length of the longest contiguous batch of posts that can be
reviewed together without violating this rule.

Formally, return the maximum length of a contiguous subarray `flags[l..r]` such that
for every distinct keyword in that subarray, its frequency is at most `limit`.

Why sliding window:
- We need the longest contiguous subarray.
- Recomputing frequencies for every possible subarray would be far too slow.
- A sliding window lets us expand to the right and shrink from the left while
  maintaining keyword counts efficiently.

Constraints:
- 1 <= flags.length <= 2 * 10^5
- 1 <= flags[i].length <= 20
- flags[i] contains only lowercase English letters
- 1 <= limit <= flags.length

Examples:
1) flags = ["spam","abuse","spam","scam","abuse","spam"], limit = 2
   Output: 5

2) flags = ["phish","phish","phish","bot","bot","malware"], limit = 1
   Output: 3
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - O(n), where n is the number of posts in `flags`.
    - Each element is added to the window once by moving the right pointer,
      and removed from the window at most once by moving the left pointer.

    Space Complexity:
    - O(k), where k is the number of distinct keywords currently tracked in the dictionary.
    - In the worst case, this can be O(n) if all keywords are different.

    Beginner-friendly intuition:
    - We keep a "window" [left..right].
    - We expand the window by moving `right`.
    - If adding the new keyword causes its count to exceed `limit`,
      we shrink the window from the left until the window becomes valid again.
    - At every valid step, we record the largest window size seen so far.
    */
    public int LongestModerationWindow(string[] flags, int limit)
    {
        // This dictionary stores the frequency of each keyword inside the current window.
        // Key   -> the keyword string
        // Value -> how many times that keyword appears between indices left and right
        var counts = new Dictionary<string, int>();

        // `left` marks the start of the current sliding window.
        int left = 0;

        // `best` stores the maximum valid window length found so far.
        int best = 0;

        // We move `right` from left to right across the array,
        // treating each position as the new end of the window.
        for (int right = 0; right < flags.Length; right++)
        {
            // Step 1: Include flags[right] in the current window.
            // We are expanding the window by one element.
            string currentKeyword = flags[right];

            // If the keyword is not yet in the dictionary, initialize its count to 0.
            if (!counts.ContainsKey(currentKeyword))
            {
                counts[currentKeyword] = 0;
            }

            // Increase the count because this keyword is now part of the window.
            counts[currentKeyword]++;

            // Step 2: Check whether the window became invalid.
            // Important observation:
            // Before adding flags[right], the window was valid.
            // After adding one keyword, the ONLY possible violation is that
            // this specific keyword (`currentKeyword`) now appears too many times.
            //
            // Therefore, we only need to shrink while counts[currentKeyword] > limit.
            while (counts[currentKeyword] > limit)
            {
                // The window is invalid, so we must remove elements from the left side
                // until the count of `currentKeyword` is back within the allowed limit.

                string leftKeyword = flags[left];

                // Decrease the count of the keyword that is leaving the window.
                counts[leftKeyword]--;

                // Move the left boundary to the right, effectively shrinking the window.
                left++;
            }

            // Step 3: At this point, the window [left..right] is valid.
            // Every keyword frequency is <= limit.
            int currentWindowLength = right - left + 1;

            // Update the best answer if this valid window is the largest seen so far.
            if (currentWindowLength > best)
            {
                best = currentWindowLength;
            }
        }

        // After processing all positions, `best` is the length of the longest valid window.
        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
string[] flags1 = { "spam", "abuse", "spam", "scam", "abuse", "spam" };
int limit1 = 2;
int result1 = solution.LongestModerationWindow(flags1, limit1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 5

// Example 2
string[] flags2 = { "phish", "phish", "phish", "bot", "bot", "malware" };
int limit2 = 1;
int result2 = solution.LongestModerationWindow(flags2, limit2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 3

// Additional quick sanity check
string[] flags3 = { "a", "b", "c", "a", "b", "c" };
int limit3 = 2;
int result3 = solution.LongestModerationWindow(flags3, limit3);
Console.WriteLine("Example 3 Result: " + result3); // Expected: 6