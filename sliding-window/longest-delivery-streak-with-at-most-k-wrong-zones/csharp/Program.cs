/*
Title: Longest Delivery Streak With At Most K Wrong Zones

Problem Description:
A courier company records the zone label for each package delivered during a day. The array zones represents the delivery zones in chronological order, and each value is a capital letter such as 'A', 'B', or 'C'. The operations team wants to measure how long a courier can appear to be consistently serving one zone if they are allowed to excuse up to k mistakes inside a contiguous time span. A mistake is any delivery in the chosen span whose zone label does not match the dominant zone you decide to treat as the intended zone for that span.

Your task is to return the length of the longest contiguous subarray that can be turned into a segment of identical zone labels by changing at most k elements.

In other words, choose a contiguous window and a single target zone label for that window. If the number of elements in the window that are different from the target label is at most k, then the window is valid. Find the maximum possible window length.

Constraints:
- 1 <= zones.length <= 100000
- 0 <= k <= zones.length
- zones[i] is an uppercase English letter

Example 1:
Input: zones = ["A","B","A","A","C","A","A"], k = 1
Output: 5

Example 2:
Input: zones = ["D","D","E","D","F","D","D","D"], k = 2
Output: 8
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each character is added to the sliding window once by moving the right pointer.
    - Each character is removed from the sliding window at most once by moving the left pointer.
    - Because the alphabet is only uppercase English letters, all frequency updates are O(1).

    Space Complexity: O(1)
    - We use a fixed-size frequency array of length 26 for letters 'A' to 'Z'.
    */
    public int CharacterReplacement(char[] zones, int k)
    {
        // This array stores how many times each uppercase letter appears
        // inside the current sliding window.
        //
        // Why an array of size 26?
        // Because the problem guarantees uppercase English letters only.
        // That means:
        // 'A' maps to index 0
        // 'B' maps to index 1
        // ...
        // 'Z' maps to index 25
        //
        // This is faster and simpler than using a Dictionary<char, int>.
        int[] frequency = new int[26];

        // "left" is the starting index of the current window.
        int left = 0;

        // "maxFrequencyInWindow" stores the highest count of any single letter
        // we have seen in the current window while expanding.
        //
        // Why do we care about this?
        // Suppose the current window length is windowSize.
        // If the most frequent letter appears maxFrequencyInWindow times,
        // then all other letters would need to be changed to match it.
        //
        // Number of changes needed = windowSize - maxFrequencyInWindow
        //
        // If that number is <= k, then the window is valid.
        int maxFrequencyInWindow = 0;

        // This will store the best valid window length found so far.
        int bestLength = 0;

        // Move the right pointer from left to right across the array.
        // Each step expands the window by including zones[right].
        for (int right = 0; right < zones.Length; right++)
        {
            // Convert the current character into an index from 0 to 25.
            int rightIndex = zones[right] - 'A';

            // Add the current character to the frequency table,
            // because it is now part of the window [left..right].
            frequency[rightIndex]++;

            // Update the maximum frequency seen in the current window.
            //
            // Important idea:
            // We only increase this value when we see a larger count.
            // We do NOT decrease it when shrinking the window.
            //
            // That may seem strange at first, but it is a standard optimization.
            // Even if maxFrequencyInWindow becomes slightly "stale",
            // the algorithm still remains correct for finding the maximum answer.
            //
            // Why?
            // Because a stale larger value may delay shrinking a little,
            // but it never causes us to miss the true maximum valid window.
            maxFrequencyInWindow = Math.Max(maxFrequencyInWindow, frequency[rightIndex]);

            // Current window length is from left to right inclusive.
            int windowLength = right - left + 1;

            // If the number of characters we would need to replace
            // is greater than k, then this window is invalid.
            //
            // Replacements needed = windowLength - maxFrequencyInWindow
            //
            // Example:
            // Window = A B A A C
            // Counts: A=3, B=1, C=1
            // maxFrequencyInWindow = 3
            // windowLength = 5
            // replacements needed = 5 - 3 = 2
            //
            // If k = 1, this window is invalid and must be shrunk.
            while (windowLength - maxFrequencyInWindow > k)
            {
                // Remove the character at the left side of the window,
                // because we are about to move left forward.
                int leftIndex = zones[left] - 'A';
                frequency[leftIndex]--;

                // Shrink the window from the left.
                left++;

                // Recompute the current window length after shrinking.
                windowLength = right - left + 1;

                // Notice:
                // We do NOT recompute maxFrequencyInWindow by scanning all 26 letters.
                // That is intentional for efficiency.
                //
                // Since the alphabet is small, recomputing would still be okay,
                // but this version demonstrates the classic optimal sliding window pattern.
            }

            // At this point, the window is valid:
            // windowLength - maxFrequencyInWindow <= k
            //
            // So we can safely update the best answer.
            bestLength = Math.Max(bestLength, windowLength);
        }

        // After processing all windows, return the maximum valid length found.
        return bestLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
char[] zones1 = new[] { 'A', 'B', 'A', 'A', 'C', 'A', 'A' };
int k1 = 1;
int result1 = solution.CharacterReplacement(zones1, k1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 5

// Example 2
char[] zones2 = new[] { 'D', 'D', 'E', 'D', 'F', 'D', 'D', 'D' };
int k2 = 2;
int result2 = solution.CharacterReplacement(zones2, k2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 8

// Additional quick checks
char[] zones3 = new[] { 'A' };
int k3 = 0;
int result3 = solution.CharacterReplacement(zones3, k3);
Console.WriteLine("Additional Test 1 Result: " + result3); // Expected: 1

char[] zones4 = new[] { 'A', 'B', 'C', 'D' };
int k4 = 2;
int result4 = solution.CharacterReplacement(zones4, k4);
Console.WriteLine("Additional Test 2 Result: " + result4); // Expected: 3