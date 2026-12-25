/*
Title: Longest Snack Cart Run Within Caffeine Limit
Difficulty: Medium
Topic: Sliding Window

Problem Description:
A campus snack cart records the caffeine content of each drink sold during a day in the order the drinks were purchased.
You are given an integer array drinks where drinks[i] is the caffeine amount in milligrams of the i-th drink,
and an integer limit representing the maximum total caffeine allowed for a promotional bundle.

Your task is to find the length of the longest contiguous sequence of purchases that can be grouped into one bundle
such that the sum of caffeine values in that sequence is less than or equal to limit.

In other words, return the maximum size of a contiguous subarray whose sum does not exceed limit.

This problem models a common interview pattern: maintaining a valid moving range while expanding and shrinking it efficiently.
A brute-force solution that checks all subarrays will be too slow for large inputs.

Constraints:
- 1 <= drinks.length <= 100000
- 0 <= drinks[i] <= 10000
- 0 <= limit <= 1000000000
- All caffeine values are non-negative

Example 1:
Input: drinks = [40, 30, 20, 50, 10], limit = 80
Output: 3
Explanation:
- [40, 30, 20] has sum 90, so it is NOT valid.
- [30, 20] has sum 50, valid.
- [20, 50, 10] has sum 80, valid and length 3.
So the answer is 3.

Example 2:
Input: drinks = [15, 15, 15, 15], limit = 30
Output: 2
Explanation:
- Any two consecutive drinks sum to 30, which is allowed.
- Any three consecutive drinks sum to 45, which exceeds the limit.
So the maximum length is 2.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the window once by the right pointer.
    - Each element is removed from the window at most once by the left pointer.
    - Therefore, the total work is linear in the size of the array.

    Space Complexity: O(1)
    - We only use a few variables: left pointer, running sum, and best length.
    - No extra data structures proportional to input size are needed.
    */
    public int LongestBundleWithinLimit(int[] drinks, int limit)
    {
        // This pointer marks the beginning of our current sliding window.
        // The window will always represent a contiguous subarray from left to right.
        int left = 0;

        // This variable stores the sum of all values currently inside the window.
        // We use long instead of int for extra safety, even though the given constraints
        // fit in int, because running sums are often safer in a wider numeric type.
        long currentSum = 0;

        // This variable stores the best (maximum) valid window length found so far.
        int maxLength = 0;

        // We move the right pointer from the start of the array to the end.
        // At each step, we "expand" the window by including drinks[right].
        for (int right = 0; right < drinks.Length; right++)
        {
            // Step 1: Add the new rightmost element into the current window sum.
            // Why?
            // Because the window is now expanding to include this drink.
            currentSum += drinks[right];

            // Step 2: If the window sum is too large, we must shrink the window
            // from the left side until the sum becomes valid again.
            //
            // Why is this correct?
            // Because all drink values are NON-NEGATIVE.
            // That means adding more elements can only keep the sum the same or increase it.
            // So if the sum is too large, the only way to make it smaller is to remove
            // elements from the left side.
            while (currentSum > limit && left <= right)
            {
                // Remove the leftmost element from the running sum,
                // because we are shrinking the window.
                currentSum -= drinks[left];

                // Move the left boundary one step to the right.
                left++;
            }

            // Step 3: At this point, the window [left..right] is guaranteed to be valid
            // because the while loop stopped only when currentSum <= limit.
            //
            // So we can compute its length and compare it with the best answer so far.
            int currentLength = right - left + 1;

            // If this valid window is longer than any previous valid window,
            // update the answer.
            if (currentLength > maxLength)
            {
                maxLength = currentLength;
            }
        }

        // After scanning the whole array, maxLength contains the length
        // of the longest contiguous subarray whose sum is <= limit.
        return maxLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] drinks1 = { 40, 30, 20, 50, 10 };
int limit1 = 80;
int result1 = solution.LongestBundleWithinLimit(drinks1, limit1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 3

// Example 2
int[] drinks2 = { 15, 15, 15, 15 };
int limit2 = 30;
int result2 = solution.LongestBundleWithinLimit(drinks2, limit2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 2

// Additional demo cases for learning and verification

// Single element within limit
int[] drinks3 = { 25 };
int limit3 = 30;
int result3 = solution.LongestBundleWithinLimit(drinks3, limit3);
Console.WriteLine("Demo 3 Result: " + result3); // Expected: 1

// Single element above limit
int[] drinks4 = { 25 };
int limit4 = 10;
int result4 = solution.LongestBundleWithinLimit(drinks4, limit4);
Console.WriteLine("Demo 4 Result: " + result4); // Expected: 0

// Includes zeros, which are useful to test because they do not increase the sum
int[] drinks5 = { 0, 0, 10, 0, 5 };
int limit5 = 10;
int result5 = solution.LongestBundleWithinLimit(drinks5, limit5);
Console.WriteLine("Demo 5 Result: " + result5); // Expected: 4

// Entire array fits
int[] drinks6 = { 5, 10, 15 };
int limit6 = 30;
int result6 = solution.LongestBundleWithinLimit(drinks6, limit6);
Console.WriteLine("Demo 6 Result: " + result6); // Expected: 3