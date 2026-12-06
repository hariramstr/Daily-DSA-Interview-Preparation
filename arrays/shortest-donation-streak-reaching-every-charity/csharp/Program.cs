/*
Title: Shortest Donation Streak Reaching Every Charity
Difficulty: Medium
Topic: Arrays

Problem Description:
You are given an array donations where donations[i] is the charity ID that received the i-th donation in chronological order.
A fundraising analyst wants to find the shortest contiguous streak of donations that includes at least one donation to every
distinct charity that appears anywhere in the full array.

Return the length of the shortest contiguous subarray that contains all distinct charity IDs present in donations.
If the array is empty, return 0.

This problem models a common analytics task: finding the smallest time window that still preserves complete category coverage.
The answer depends on the set of unique IDs in the entire array, not on a separately provided target list.

For example, if the full donation history contains charity IDs {2, 5, 7}, then a valid streak must contain at least one 2,
one 5, and one 7. The streak may contain extra donations as well. Your goal is to minimize the streak length.

Constraints:
- 0 <= donations.length <= 200000
- 1 <= donations[i] <= 1000000000
- Charity IDs are integers and are not guaranteed to be sorted
- An O(n) or O(n log n) solution is expected

Example 1:
Input: donations = [5, 2, 5, 7, 2, 7]
Output: 3
Explanation: The distinct charity IDs in the full array are {2, 5, 7}. The shortest valid streak is [5, 7, 2] from indices 2 to 4,
which has length 3.

Example 2:
Input: donations = [4, 4, 4, 4]
Output: 1
Explanation: There is only one distinct charity ID in the full array, so any single donation already covers all charities.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
        Time Complexity: O(n)
        - We make one pass to count how many distinct charity IDs exist in the full array.
        - Then we use a sliding window where each element is added once by the right pointer
          and removed at most once by the left pointer.
        - Because each pointer only moves forward, the total work is linear.

        Space Complexity: O(k)
        - k is the number of distinct charity IDs.
        - We store frequency counts for the current window in a dictionary,
          and we also use a hash set to determine the total number of distinct IDs in the full array.
    */
    public int ShortestDonationStreak(int[] donations)
    {
        // Step 1:
        // Handle the edge case where the input array is empty.
        // If there are no donations at all, then there is no subarray to consider,
        // and the problem statement explicitly says to return 0.
        if (donations == null || donations.Length == 0)
        {
            return 0;
        }

        // Step 2:
        // We need to know how many distinct charity IDs exist in the ENTIRE array.
        // This is important because a valid window must contain at least one occurrence
        // of every distinct charity that appears anywhere in the full donation history.
        //
        // We use a HashSet<int> because:
        // - It automatically keeps only unique values.
        // - Insert and lookup are average O(1).
        var distinctCharities = new HashSet<int>();

        foreach (int charityId in donations)
        {
            distinctCharities.Add(charityId);
        }

        // This is the total number of unique charity IDs we must cover in a valid window.
        int requiredDistinctCount = distinctCharities.Count;

        // Step 3:
        // We now use the classic "sliding window" technique.
        //
        // The idea:
        // - Expand the window to the right until it contains all required charity IDs.
        // - Then shrink it from the left as much as possible while still keeping all required IDs.
        // - Track the smallest valid window length seen so far.
        //
        // We need a dictionary to count how many times each charity ID appears
        // inside the CURRENT window [left..right].
        var windowCounts = new Dictionary<int, int>();

        // "formedDistinctCount" tells us how many distinct charity IDs are currently present
        // in the window with frequency at least 1.
        int formedDistinctCount = 0;

        // Left boundary of the sliding window.
        int left = 0;

        // Initialize answer with the largest possible window size.
        // We will minimize this value whenever we find a valid window.
        int minLength = int.MaxValue;

        // Step 4:
        // Move the right boundary from left to right across the array.
        for (int right = 0; right < donations.Length; right++)
        {
            int currentCharity = donations[right];

            // Step 4a:
            // Add the current right-side donation into the window frequency map.
            //
            // If this charity ID is not yet in the dictionary, initialize its count to 0 first.
            if (!windowCounts.ContainsKey(currentCharity))
            {
                windowCounts[currentCharity] = 0;
            }

            windowCounts[currentCharity]++;

            // Step 4b:
            // If the count just became 1, that means this charity ID was previously absent
            // from the current window and is now newly covered.
            //
            // So we increase formedDistinctCount because the window now contains one more
            // distinct charity ID.
            if (windowCounts[currentCharity] == 1)
            {
                formedDistinctCount++;
            }

            // Step 5:
            // If formedDistinctCount == requiredDistinctCount, then the current window
            // contains at least one of every distinct charity ID from the full array.
            //
            // That means the window is valid.
            // Now we try to shrink it from the left to make it as short as possible
            // while still remaining valid.
            while (formedDistinctCount == requiredDistinctCount)
            {
                // Current window length is from index left to index right inclusive.
                int currentWindowLength = right - left + 1;

                // Update the best answer if this valid window is smaller than any previously found.
                if (currentWindowLength < minLength)
                {
                    minLength = currentWindowLength;
                }

                // Step 5a:
                // We will attempt to remove the leftmost element from the window.
                // This is how we shrink the window and search for a shorter valid one.
                int leftCharity = donations[left];

                windowCounts[leftCharity]--;

                // Step 5b:
                // If the count becomes 0 after decrementing, that means this charity ID
                // is no longer present in the window at all.
                //
                // Therefore, the window loses coverage for one required charity,
                // so it is no longer valid after this removal.
                if (windowCounts[leftCharity] == 0)
                {
                    formedDistinctCount--;
                }

                // Move the left boundary one step to the right.
                left++;
            }
        }

        // Step 6:
        // Because the array is non-empty, there is always at least one valid window:
        // the entire array itself contains all distinct charity IDs by definition.
        //
        // So minLength will definitely be updated from int.MaxValue.
        return minLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1:
// donations = [5, 2, 5, 7, 2, 7]
// Distinct IDs are {5, 2, 7}
// Shortest valid streak length should be 3
int[] donations1 = { 5, 2, 5, 7, 2, 7 };
int result1 = solution.ShortestDonationStreak(donations1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2:
// donations = [4, 4, 4, 4]
// Only one distinct ID exists, so answer should be 1
int[] donations2 = { 4, 4, 4, 4 };
int result2 = solution.ShortestDonationStreak(donations2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional demo: empty array
// Expected answer: 0
int[] donations3 = Array.Empty<int>();
int result3 = solution.ShortestDonationStreak(donations3);
Console.WriteLine($"Empty Array Result: {result3}");

// Additional demo: entire array needed
// donations = [1, 2, 3]
// Distinct IDs are {1, 2, 3}, shortest valid streak is the full array, length 3
int[] donations4 = { 1, 2, 3 };
int result4 = solution.ShortestDonationStreak(donations4);
Console.WriteLine($"Additional Example Result: {result4}");