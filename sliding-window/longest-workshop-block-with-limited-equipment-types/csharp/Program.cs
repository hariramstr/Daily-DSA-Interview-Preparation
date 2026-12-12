/*
Title: Longest Workshop Block With Limited Equipment Types
Difficulty: Medium
Topic: Sliding Window

Problem Description:
A training center records the type of equipment used in each minute of a workshop.
You are given an array `equipment`, where `equipment[i]` is a string representing
the equipment used during minute `i` (for example, "laptop", "tablet", "camera").

The instructor wants to find the longest continuous block of time that is easy to supervise,
meaning that the block uses at most `k` distinct equipment types.

Return the length of the longest contiguous subarray of `equipment` that contains
no more than `k` distinct strings.

This is a realistic streaming-style problem: you are not allowed to reorder the minutes,
and only continuous time blocks count. If `k` is 0, then no equipment type is allowed,
so the answer is 0. If the same equipment type appears many times, it only counts once
toward the distinct-type limit.

Constraints:
- 1 <= equipment.length <= 100000
- 0 <= k <= equipment.length
- 1 <= equipment[i].length <= 20
- equipment[i] consists of lowercase English letters

Example 1:
Input: equipment = ["camera","laptop","camera","tablet","camera","laptop"], k = 2
Output: 3
Explanation: One valid longest block is ["camera","laptop","camera"].
Any longer block would contain 3 distinct types: camera, laptop, and tablet.

Example 2:
Input: equipment = ["drill","drill","saw","saw","saw","meter","drill"], k = 2
Output: 5
Explanation: The longest valid block is ["drill","drill","saw","saw","saw"],
which uses only 2 distinct equipment types.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the sliding window once by the right pointer.
    - Each element is removed from the sliding window at most once by the left pointer.
    - Therefore, the total work is linear in the size of the input array.

    Space Complexity: O(k) in the typical sliding-window sense, or more precisely O(m)
    where m is the number of distinct equipment types currently tracked in the window.
    In the worst case this can be O(n) if many distinct strings appear, but because
    we continuously shrink the window whenever distinct types exceed k, the active map
    usually stays near the allowed limit.
    */
    public int LengthOfLongestBlockWithAtMostKDistinct(string[] equipment, int k)
    {
        // If k is 0, we are not allowed to include any equipment type at all.
        // That means no non-empty subarray can be valid, so the answer must be 0.
        if (k == 0 || equipment.Length == 0)
        {
            return 0;
        }

        // This dictionary stores the frequency (count) of each equipment type
        // currently inside our sliding window.
        //
        // Why do we need counts instead of just a set?
        // Because when we move the left side of the window forward, we need to know
        // whether removing one occurrence of a type makes that type disappear entirely
        // from the current window. A frequency map gives us that information directly.
        var frequency = new Dictionary<string, int>();

        // left marks the beginning of the current window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // We expand the window by moving right from left to right across the array.
        for (int right = 0; right < equipment.Length; right++)
        {
            // Step 1: Include equipment[right] in the current window.
            //
            // The current window is conceptually equipment[left..right].
            // By adding the new right-side item, we are trying to grow the window
            // and see whether it is still valid under the "at most k distinct types" rule.
            string currentType = equipment[right];

            if (!frequency.ContainsKey(currentType))
            {
                frequency[currentType] = 0;
            }

            frequency[currentType]++;

            // Step 2: If the window now contains too many distinct equipment types,
            // we must shrink it from the left until it becomes valid again.
            //
            // Why is this necessary?
            // Because the problem requires AT MOST k distinct types.
            // As soon as we exceed that limit, the current window is invalid and
            // cannot be used to update the answer.
            //
            // Why shrink from the left?
            // Because we are looking for contiguous subarrays. Once right is fixed,
            // the only way to restore validity without reordering is to move left forward.
            while (frequency.Count > k)
            {
                // Identify the equipment type that is leaving the window.
                string leftType = equipment[left];

                // Decrease its frequency because we are removing one occurrence
                // from the left side of the current window.
                frequency[leftType]--;

                // If the count becomes zero, that means this type no longer exists
                // anywhere inside the current window.
                //
                // This is very important:
                // We must remove it from the dictionary entirely so that
                // frequency.Count correctly reflects the number of DISTINCT types.
                if (frequency[leftType] == 0)
                {
                    frequency.Remove(leftType);
                }

                // Move the left boundary one step to the right,
                // making the window smaller.
                left++;
            }

            // Step 3: At this point, the window is guaranteed to be valid:
            // it contains at most k distinct equipment types.
            //
            // So we can safely compute its length and compare it with the best answer.
            int currentWindowLength = right - left + 1;

            if (currentWindowLength > best)
            {
                best = currentWindowLength;
            }
        }

        // After scanning the entire array, best contains the length of the
        // longest valid contiguous block.
        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
string[] equipment1 = { "camera", "laptop", "camera", "tablet", "camera", "laptop" };
int k1 = 2;
int result1 = solution.LengthOfLongestBlockWithAtMostKDistinct(equipment1, k1);
Console.WriteLine(result1); // Expected: 3

// Example 2
string[] equipment2 = { "drill", "drill", "saw", "saw", "saw", "meter", "drill" };
int k2 = 2;
int result2 = solution.LengthOfLongestBlockWithAtMostKDistinct(equipment2, k2);
Console.WriteLine(result2); // Expected: 5

// Additional demo: k = 0
string[] equipment3 = { "camera", "camera", "tablet" };
int k3 = 0;
int result3 = solution.LengthOfLongestBlockWithAtMostKDistinct(equipment3, k3);
Console.WriteLine(result3); // Expected: 0

// Additional demo: all same type
string[] equipment4 = { "laptop", "laptop", "laptop", "laptop" };
int k4 = 1;
int result4 = solution.LengthOfLongestBlockWithAtMostKDistinct(equipment4, k4);
Console.WriteLine(result4); // Expected: 4