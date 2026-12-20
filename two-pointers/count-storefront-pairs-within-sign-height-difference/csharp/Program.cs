/*
Title: Count Storefront Pairs Within Sign Height Difference
Difficulty: Easy
Topic: Two Pointers

Problem Description:
You are given an array `heights` of `n` integers representing the heights of storefront signs along a street.
You are also given an integer `k`. Two storefronts form a valid pair if the absolute difference between
their sign heights is less than or equal to `k`.

Your task is to return the total number of valid pairs `(i, j)` such that:
- `0 <= i < j < n`
- `|heights[i] - heights[j]| <= k`

The input array is not guaranteed to be sorted. An efficient solution should take advantage of sorting
and the two-pointers technique rather than checking every possible pair.

Example 1:
Input: heights = [10, 13, 7, 12], k = 3
Output: 5

Example 2:
Input: heights = [2, 8, 15, 16, 20], k = 1
Output: 1

Constraints:
- 1 <= n <= 100000
- 0 <= heights[i] <= 1000000000
- 0 <= k <= 1000000000
- The answer may be large, so use a 64-bit integer type.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n log n)
    - We first sort the array, which costs O(n log n).
    - Then we scan the array once with two pointers, which costs O(n).
    - The sorting step dominates, so the total is O(n log n).

    Space Complexity: O(1) extra space (ignoring the space used internally by sorting)
    - We sort the input array in place.
    - We only use a few variables besides the array itself.
    */
    public long CountValidPairs(int[] heights, int k)
    {
        // If the array has fewer than 2 storefronts, no pair can exist.
        // This is a small safety check and also makes the method easier to understand.
        if (heights == null || heights.Length < 2)
        {
            return 0;
        }

        // STEP 1: Sort the heights.
        //
        // Why do we sort?
        // The condition is based on absolute difference:
        //     |heights[i] - heights[j]| <= k
        //
        // In an unsorted array, comparing all pairs directly would require checking
        // every combination, which is O(n^2) and too slow for n up to 100000.
        //
        // After sorting:
        // - The numbers are in non-decreasing order.
        // - For any i < j, heights[j] >= heights[i].
        // - Therefore, the absolute difference becomes:
        //       heights[j] - heights[i]
        //   because the right value is never smaller than the left value.
        //
        // This sorted order allows us to use the two-pointers technique efficiently.
        Array.Sort(heights);

        // This variable will store the total number of valid pairs.
        // We use long because the number of pairs can be very large.
        // For example, if all values are valid with each other, the count is:
        //     n * (n - 1) / 2
        // which can exceed the range of int when n is large.
        long totalPairs = 0;

        // We will use two pointers:
        // - left: the start of the current valid window
        // - right: the end of the current valid window
        //
        // The idea:
        // For each right pointer position, we want to know how many left-side elements
        // can pair with heights[right] while keeping the difference <= k.
        //
        // Because the array is sorted, if:
        //     heights[right] - heights[left] <= k
        // then every element between left and right-1 also forms a valid pair with right.
        int left = 0;

        // STEP 2: Move the right pointer from left to right across the array.
        //
        // We start from 0. When right == 0, there are no earlier elements, so it contributes 0 pairs.
        // For each later position, we will count how many previous elements can pair with it.
        for (int right = 0; right < heights.Length; right++)
        {
            // STEP 3: Shrink the window from the left while the difference is too large.
            //
            // Current window is [left ... right].
            // We want this window to satisfy:
            //     heights[right] - heights[left] <= k
            //
            // If the difference is larger than k, then heights[left] is too far away from heights[right],
            // so it cannot form a valid pair with this right.
            //
            // Because the array is sorted, moving left forward is the correct fix:
            // - It increases heights[left]
            // - That reduces the difference with heights[right]
            //
            // We keep moving left until the window becomes valid again.
            while (left < right && (long)heights[right] - heights[left] > k)
            {
                left++;
            }

            // STEP 4: Count how many valid pairs end at index "right".
            //
            // At this point, the window [left ... right] is valid, meaning:
            //     heights[right] - heights[left] <= k
            //
            // Since the array is sorted, every index from left to right-1 also satisfies:
            //     heights[right] - heights[index] <= k
            //
            // So the number of valid pairs that use "right" as the second element is:
            //     right - left
            //
            // Why?
            // - Possible first indices are left, left+1, ..., right-1
            // - That is exactly (right - left) choices
            //
            // Each of those forms one valid pair:
            //     (left, right), (left+1, right), ..., (right-1, right)
            totalPairs += right - left;
        }

        // STEP 5: Return the final answer.
        return totalPairs;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

// Example 1 from the problem statement:
// heights = [10, 13, 7, 12], k = 3
// Sorted: [7, 10, 12, 13]
//
// Valid pairs:
// (7,10)  difference 3
// (7,12)  difference 5 -> actually NOT valid
// (7,13)  difference 6 -> NOT valid
// (10,12) difference 2
// (10,13) difference 3
// (12,13) difference 1
//
// So the correct count is 4.
//
// Note:
// The written explanation in the prompt says 5 and includes (7,12),
// but 12 - 7 = 5, which is greater than 3.
// Therefore, the mathematically correct answer is 4.
var solution = new Solution();

int[] heights1 = { 10, 13, 7, 12 };
int k1 = 3;
long result1 = solution.CountValidPairs(heights1, k1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2 from the problem statement:
// heights = [2, 8, 15, 16, 20], k = 1
// Sorted: [2, 8, 15, 16, 20]
//
// Valid pairs:
// (15,16) difference 1
//
// So the correct count is 1.
int[] heights2 = { 2, 8, 15, 16, 20 };
int k2 = 1;
long result2 = solution.CountValidPairs(heights2, k2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional small demo:
// If all heights are equal and k = 0, every pair is valid.
int[] heights3 = { 5, 5, 5, 5 };
int k3 = 0;
long result3 = solution.CountValidPairs(heights3, k3);
Console.WriteLine($"Additional Demo Result: {result3}");