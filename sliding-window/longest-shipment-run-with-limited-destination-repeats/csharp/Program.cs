/*
Title: Longest Shipment Run With Limited Destination Repeats

Problem Description:
A logistics company records the destination city code for each package in the exact order packages arrive on a conveyor belt.
To avoid overloading any one route planner, the company wants to process the longest contiguous run of packages such that
no destination city appears more than k times within that run.

Given an array destinations where destinations[i] is the city code of the i-th package, and an integer k, return the length
of the longest contiguous subarray in which every distinct city code appears at most k times.

A contiguous run means you must choose packages that appear next to each other in the original order. If a city appears more
than k times inside the chosen run, that run is invalid. Your task is to find the maximum valid length.

This problem is designed for an efficient sliding window solution. A brute-force approach that checks all subarrays will be
too slow for large inputs.

Constraints:
- 1 <= destinations.length <= 200000
- 1 <= destinations[i] <= 1000000000
- 1 <= k <= destinations.length

Example 1:
Input: destinations = [4, 1, 4, 2, 4, 1, 2, 2], k = 2
Output: 5
Explanation: One longest valid run is [1, 4, 2, 4, 1]. In this run, city 1 appears 2 times, city 4 appears 2 times,
and city 2 appears 1 time. Any longer window would cause some city to appear more than 2 times.

Example 2:
Input: destinations = [7, 7, 3, 7, 3, 3, 8], k = 1
Output: 3
Explanation: A valid longest run is [7, 3, 8]. Since k = 1, all city codes in the chosen run must be distinct.
No contiguous run of length 4 satisfies this condition.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the sliding window once by moving the right pointer.
    - Each element is removed from the sliding window at most once by moving the left pointer.
    - Therefore, the total amount of work is linear in the size of the array.

    Space Complexity: O(m)
    - We store frequencies of the distinct destination codes currently seen.
    - In the worst case, m can be the number of distinct values in the array, up to O(n).
    */
    public int LongestShipmentRun(int[] destinations, int k)
    {
        // This dictionary stores how many times each destination city code appears
        // inside the CURRENT sliding window.
        //
        // Why a dictionary?
        // - Destination values can be as large as 1,000,000,000.
        // - That means we cannot efficiently use a simple array indexed by city code.
        // - A Dictionary<int, int> lets us track counts only for values that actually appear.
        var frequency = new Dictionary<int, int>();

        // "left" marks the beginning of the current window.
        // The current window is always destinations[left..right].
        int left = 0;

        // This will store the best (maximum) valid window length found so far.
        int maxLength = 0;

        // We expand the window one element at a time by moving "right".
        for (int right = 0; right < destinations.Length; right++)
        {
            // Step 1: Include the new element at index "right" into the window.
            int currentCity = destinations[right];

            // If this city has not been seen in the current window before, initialize its count to 0.
            if (!frequency.ContainsKey(currentCity))
            {
                frequency[currentCity] = 0;
            }

            // Increase the count because currentCity is now part of the window.
            frequency[currentCity]++;

            // Step 2: If adding this city made its count exceed k,
            // the window is now invalid and must be shrunk from the left.
            //
            // Important observation:
            // Before adding destinations[right], the window was valid.
            // After adding it, only the count of currentCity could have become invalid.
            // So we only need to fix the window until frequency[currentCity] <= k again.
            while (frequency[currentCity] > k)
            {
                // Identify the city at the left edge of the window.
                int leftCity = destinations[left];

                // Remove that city from the window by decreasing its frequency.
                frequency[leftCity]--;

                // Move the left boundary to the right, effectively shrinking the window.
                left++;

                // We do not need to remove zero-count keys from the dictionary for correctness.
                // Keeping them is fine because future updates still work correctly.
                // Removing them could save a little space, but it is optional.
            }

            // Step 3: At this point, the window is valid again:
            // every city appears at most k times.
            //
            // So we can compute the current valid window length.
            int currentWindowLength = right - left + 1;

            // Step 4: Update the best answer if this valid window is larger than any seen before.
            if (currentWindowLength > maxLength)
            {
                maxLength = currentWindowLength;
            }
        }

        // After processing all possible right endpoints, maxLength is the answer.
        return maxLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] destinations1 = { 4, 1, 4, 2, 4, 1, 2, 2 };
int k1 = 2;
int result1 = solution.LongestShipmentRun(destinations1, k1);
Console.WriteLine(result1); // Expected: 5

// Example 2
int[] destinations2 = { 7, 7, 3, 7, 3, 3, 8 };
int k2 = 1;
int result2 = solution.LongestShipmentRun(destinations2, k2);
Console.WriteLine(result2); // Expected: 3

// Additional quick checks
int[] destinations3 = { 1, 2, 3, 4 };
int k3 = 1;
Console.WriteLine(solution.LongestShipmentRun(destinations3, k3)); // Expected: 4

int[] destinations4 = { 5, 5, 5, 5 };
int k4 = 2;
Console.WriteLine(solution.LongestShipmentRun(destinations4, k4)); // Expected: 2