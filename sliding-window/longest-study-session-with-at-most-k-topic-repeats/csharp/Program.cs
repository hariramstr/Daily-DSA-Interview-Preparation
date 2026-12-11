/*
Title: Longest Study Session With At Most K Topic Repeats
Difficulty: Medium
Topic: Sliding Window

Problem Description:
You are given an array topics where topics[i] is the topic ID of the i-th problem a student solved during a single study day.
The student wants to extract one contiguous study session that feels focused, meaning no single topic appears too many times
within that chosen block.

Given the array topics and an integer k, return the length of the longest contiguous subarray such that every distinct topic
appears at most k times inside that subarray.

A contiguous subarray represents one uninterrupted study session. If a topic appears more than k times in the current session,
that session is considered unfocused and is not valid. Your task is to find the maximum possible length of a valid session.

This problem is designed for an efficient sliding window solution. A brute-force approach that checks all subarrays will be too
slow for the largest inputs.

Constraints:
- 1 <= topics.length <= 200000
- 1 <= topics[i] <= 1000000000
- 1 <= k <= topics.length

Example 1:
Input: topics = [4,1,4,2,4,1,2,2], k = 2
Output: 5
Explanation: One longest valid session is [1,4,2,4,1]. In this subarray, topic 1 appears 2 times, topic 4 appears 2 times,
and topic 2 appears 1 time. No topic appears more than k = 2 times, so the length is 5.

Example 2:
Input: topics = [7,7,7,3,3,2,2,2,2], k = 2
Output: 5
Explanation: One longest valid session is [7,3,3,2,2]. Topic 7 appears 1 time, topic 3 appears 2 times, and topic 2 appears
2 times. Any longer window would force some topic to appear more than 2 times.

Notes:
- The subarray must be contiguous.
- Different valid windows may have the same maximum length; you only need to return the length.
- Large topic IDs should be handled correctly, so using a hash map or dictionary for frequencies is appropriate.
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
    - We store frequencies of the distinct topic IDs currently inside the window.
    - In the worst case, all values are different, so m can be up to n.
    */
    public int LongestFocusedSession(int[] topics, int k)
    {
        // This dictionary stores how many times each topic appears
        // inside the CURRENT sliding window.
        //
        // Why a Dictionary?
        // - Topic IDs can be very large (up to 1,000,000,000).
        // - That means we cannot safely use a simple array indexed by topic ID.
        // - A Dictionary<int, int> lets us count frequencies efficiently.
        var frequency = new Dictionary<int, int>();

        // 'left' marks the start of the current window.
        // The current window will always be topics[left..right].
        int left = 0;

        // This will store the best (maximum) valid window length found so far.
        int bestLength = 0;

        // We expand the window by moving 'right' from left to right across the array.
        for (int right = 0; right < topics.Length; right++)
        {
            // Step 1: Include topics[right] in the window.
            //
            // We are trying to grow the current contiguous session by one element.
            // So we must update the frequency of this topic.
            int currentTopic = topics[right];

            if (!frequency.ContainsKey(currentTopic))
            {
                frequency[currentTopic] = 0;
            }

            frequency[currentTopic]++;

            // Step 2: If adding this topic made its count exceed k,
            // the window is no longer valid.
            //
            // Important observation:
            // Before adding topics[right], the window was valid.
            // After adding one new element, the ONLY topic that could now violate
            // the rule is currentTopic, because all other topic counts stayed the same.
            //
            // Therefore, we only need to shrink while frequency[currentTopic] > k.
            while (frequency[currentTopic] > k)
            {
                // We remove the topic at the left edge because the window is too large
                // or invalid, and shrinking from the left is how sliding window restores validity.
                int leftTopic = topics[left];
                frequency[leftTopic]--;

                // Move the left boundary one step to the right,
                // effectively removing topics[left] from the window.
                left++;

                // We do not need to remove zero-count keys for correctness.
                // Keeping them is fine, though removing them could save a little memory.
                // Since correctness is the priority and dictionary lookups remain efficient,
                // this is acceptable.
            }

            // Step 3: At this point, the window is valid again.
            //
            // That means every topic appears at most k times in topics[left..right].
            // So we can safely measure its length and compare it to our best answer.
            int currentLength = right - left + 1;

            if (currentLength > bestLength)
            {
                bestLength = currentLength;
            }
        }

        // After scanning the whole array, bestLength is the answer.
        return bestLength;
    }
}

// Demo code:
// Creates sample inputs from the problem statement,
// calls the solution method,
// and prints the results.

var solution = new Solution();

int[] topics1 = { 4, 1, 4, 2, 4, 1, 2, 2 };
int k1 = 2;
int result1 = solution.LongestFocusedSession(topics1, k1);
Console.WriteLine(result1); // Expected: 5

int[] topics2 = { 7, 7, 7, 3, 3, 2, 2, 2, 2 };
int k2 = 2;
int result2 = solution.LongestFocusedSession(topics2, k2);
Console.WriteLine(result2); // Expected: 5