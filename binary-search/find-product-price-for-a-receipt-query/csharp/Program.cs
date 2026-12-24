/*
Title: Find Product Price for a Receipt Query
Difficulty: Easy
Topic: Binary Search

Problem Description:
You are given a sorted list of product prices from a store catalog and several customer receipt queries.
For each query amount, return the index of the product whose price is exactly equal to that amount.
If no product has that exact price, return -1.

The prices array is sorted in non-decreasing order, and duplicate prices may exist.
If the queried price appears multiple times, you may return any valid index where that price occurs.

Your task is to implement an efficient solution using binary search rather than scanning the array linearly.
This is a common interview scenario where the input is already sorted, so the expected time for each lookup is O(log n).

Write a function that takes the sorted array of prices and a list of query amounts, and returns an array of answers
where each answer is the index of the matching price or -1 if it does not exist.

Constraints:
- 1 <= prices.length <= 100000
- 1 <= queries.length <= 100000
- 0 <= prices[i], queries[i] <= 1000000000
- prices is sorted in non-decreasing order

Example 1:
Input: prices = [5, 12, 18, 21, 30], queries = [18, 7, 30]
Output: [2, -1, 4]
Explanation: 18 is found at index 2, 7 does not exist in the array, and 30 is found at index 4.

Example 2:
Input: prices = [3, 3, 8, 10, 14], queries = [3, 14, 9]
Output: [0, 4, -1]
Explanation: Price 3 appears more than once, so any valid index such as 0 or 1 is acceptable.
Price 14 is at index 4, and 9 is not present.
*/

using System;
using System.Linq;

public class Solution
{
    /*
    Time Complexity:
    - For each query, we perform a binary search on the sorted prices array.
    - A single binary search takes O(log n), where n is the number of prices.
    - If there are m queries, the total time is O(m log n).

    Space Complexity:
    - We create an output array of size m to store the answers.
    - Aside from that, binary search uses only a few variables.
    - Total extra space is O(m) for the result array.
    */
    public int[] FindProductPriceIndices(int[] prices, int[] queries)
    {
        // We create an answer array with the same length as the number of queries.
        // Why?
        // Because for every query amount, we must return exactly one answer:
        // either the index where that price exists, or -1 if it does not.
        int[] result = new int[queries.Length];

        // We process each query one by one.
        // This is necessary because each query asks an independent question:
        // "Where is this exact price in the sorted prices array?"
        for (int i = 0; i < queries.Length; i++)
        {
            // For the current query value, we use binary search on the sorted prices array.
            // Binary search is the correct tool here because:
            // 1. The array is already sorted.
            // 2. We want faster lookup than linear scanning.
            // 3. Binary search reduces the search space by half each step.
            result[i] = BinarySearch(prices, queries[i]);
        }

        // After all queries are processed, we return the completed answers array.
        return result;
    }

    private int BinarySearch(int[] prices, int target)
    {
        // "left" points to the beginning of the current search range.
        int left = 0;

        // "right" points to the end of the current search range.
        int right = prices.Length - 1;

        // We continue searching while the current range is valid.
        // A valid range means left has not crossed right.
        while (left <= right)
        {
            // We compute the middle index of the current range.
            // We use this formula instead of (left + right) / 2 to avoid integer overflow
            // in general binary search implementations.
            int mid = left + (right - left) / 2;

            // If the middle value is exactly the target, we found a valid answer.
            // Since duplicates are allowed and the problem says any valid index is acceptable,
            // we can return immediately without searching for the first or last occurrence.
            if (prices[mid] == target)
            {
                return mid;
            }

            // If the middle value is smaller than the target,
            // then the target can only be on the right side.
            // Why?
            // Because the array is sorted in non-decreasing order.
            // Everything to the left of mid is <= prices[mid], so it is too small as well.
            if (prices[mid] < target)
            {
                left = mid + 1;
            }
            else
            {
                // Otherwise, the middle value is greater than the target.
                // That means the target, if it exists, must be on the left side.
                // We move the right boundary to just before mid.
                right = mid - 1;
            }
        }

        // If the loop ends, the search range became empty.
        // That means the target does not exist in the array.
        return -1;
    }
}

// -------------------------
// Demo code
// -------------------------

var solution = new Solution();

// Example 1:
// prices = [5, 12, 18, 21, 30], queries = [18, 7, 30]
// Expected output: [2, -1, 4]
int[] prices1 = { 5, 12, 18, 21, 30 };
int[] queries1 = { 18, 7, 30 };
int[] result1 = solution.FindProductPriceIndices(prices1, queries1);
Console.WriteLine("Example 1 Result: [" + string.Join(", ", result1) + "]");

// Example 2:
// prices = [3, 3, 8, 10, 14], queries = [3, 14, 9]
// Expected output: [0, 4, -1] or [1, 4, -1] for the first query because duplicates are allowed.
int[] prices2 = { 3, 3, 8, 10, 14 };
int[] queries2 = { 3, 14, 9 };
int[] result2 = solution.FindProductPriceIndices(prices2, queries2);
Console.WriteLine("Example 2 Result: [" + string.Join(", ", result2) + "]");

// Additional small demo to help beginners see another case.
int[] prices3 = { 1, 4, 4, 6, 9, 15 };
int[] queries3 = { 1, 4, 15, 2 };
int[] result3 = solution.FindProductPriceIndices(prices3, queries3);
Console.WriteLine("Additional Demo Result: [" + string.Join(", ", result3) + "]");