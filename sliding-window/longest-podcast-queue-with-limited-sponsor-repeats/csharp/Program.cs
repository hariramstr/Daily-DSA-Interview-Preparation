/*
Title: Longest Podcast Queue With Limited Sponsor Repeats
Difficulty: Medium
Topic: Sliding Window

Problem Description:
A podcast app is building an autoplay queue from a list of consecutive episodes.
Each episode belongs to exactly one sponsor category, represented by an integer
in the array sponsors, where sponsors[i] is the sponsor category of the i-th episode.

To avoid listener fatigue, the app wants the longest contiguous block of episodes
such that no sponsor category appears more than k times within that block.

Your task is to return the length of the longest valid contiguous subarray of sponsors
that satisfies this rule.

A subarray is contiguous, meaning it consists of episodes with indices
l, l+1, ..., r for some 0 <= l <= r < n.

This problem should be solved efficiently for large inputs. A brute-force solution
that checks all subarrays will be too slow.

Constraints:
- 1 <= sponsors.length <= 200000
- 1 <= sponsors[i] <= 1000000000
- 1 <= k <= sponsors.length

Example 1:
Input: sponsors = [4, 1, 4, 2, 4, 1, 3], k = 2
Output: 5
Explanation: One longest valid queue is [1, 4, 2, 4, 1].
In this subarray, sponsor 4 appears 2 times and sponsor 1 appears 2 times,
which is allowed. Any longer valid subarray would cause sponsor 4 to appear 3 times.

Example 2:
Input: sponsors = [7, 7, 8, 8, 7, 9, 8], k = 1
Output: 3
Explanation: A valid longest queue is [7, 9, 8].
In any valid subarray, each sponsor category may appear at most once.
Longer windows such as [7, 8, 8] or [7, 7, 8] are invalid because some sponsor
repeats more than k times.

Goal:
Return only the maximum length of such a contiguous block.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the sliding window once by moving the right pointer.
    - Each element is removed from the sliding window at most once by moving the left pointer.
    - Therefore, the total work is linear in the size of the array.

    Space Complexity: O(m)
    - We store frequencies of sponsor categories currently inside the window.
    - m is the number of distinct sponsor categories in the current window, and in the worst case
      it can be as large as n.
    */
    public int MaxSubarrayLength(int[] sponsors, int k)
    {
        // This dictionary stores:
        // key   -> sponsor category
        // value -> how many times that sponsor currently appears inside the sliding window
        //
        // Why use a Dictionary?
        // Sponsor values can be as large as 1,000,000,000, so using an array indexed by sponsor
        // would waste huge amounts of memory or be impossible.
        // A Dictionary lets us store only the sponsor categories that actually appear.
        var frequency = new Dictionary<int, int>();

        // left marks the beginning of the current window.
        // We will expand the window with the right pointer, and shrink from the left when needed.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // Move the right pointer one step at a time.
        // At each step, we include sponsors[right] into the current window.
        for (int right = 0; right < sponsors.Length; right++)
        {
            int currentSponsor = sponsors[right];

            // Step 1: Add the current sponsor to the window.
            //
            // We increase its count because the window now includes sponsors[right].
            if (!frequency.ContainsKey(currentSponsor))
            {
                frequency[currentSponsor] = 0;
            }

            frequency[currentSponsor]++;

            // Step 2: Check whether the window became invalid.
            //
            // Important observation:
            // Before adding sponsors[right], the window was valid.
            // After adding it, only the count of currentSponsor changed.
            // So the only possible reason the window is invalid now is that
            // currentSponsor appears more than k times.
            //
            // While that sponsor appears too many times, we must shrink the window
            // from the left until the rule is satisfied again.
            while (frequency[currentSponsor] > k)
            {
                int leftSponsor = sponsors[left];

                // Remove the sponsor at the left edge from the window count,
                // because we are about to move left forward.
                frequency[leftSponsor]--;

                // Move the left boundary rightward, making the window smaller.
                left++;
            }

            // Step 3: At this point, the window [left..right] is valid.
            //
            // Why is it valid?
            // Because we kept shrinking until the only sponsor that could have violated
            // the rule (currentSponsor) is back to count <= k.
            // All other sponsors were already valid before this step.
            int currentLength = right - left + 1;

            // Step 4: Update the best answer if this valid window is the largest so far.
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        // After processing all positions, best contains the maximum valid subarray length.
        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] sponsors1 = { 4, 1, 4, 2, 4, 1, 3 };
int k1 = 2;
int result1 = solution.MaxSubarrayLength(sponsors1, k1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 5

// Example 2
int[] sponsors2 = { 7, 7, 8, 8, 7, 9, 8 };
int k2 = 1;
int result2 = solution.MaxSubarrayLength(sponsors2, k2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 3

// Additional quick sanity checks
int[] sponsors3 = { 1 };
int k3 = 1;
Console.WriteLine("Single Element Result: " + solution.MaxSubarrayLength(sponsors3, k3)); // Expected: 1

int[] sponsors4 = { 5, 5, 5, 5 };
int k4 = 2;
Console.WriteLine("All Same Sponsors Result: " + solution.MaxSubarrayLength(sponsors4, k4)); // Expected: 2

int[] sponsors5 = { 1, 2, 3, 4, 5 };
int k5 = 1;
Console.WriteLine("All Unique Sponsors Result: " + solution.MaxSubarrayLength(sponsors5, k5)); // Expected: 5