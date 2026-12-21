/*
Title: Longest Snack Cart Run Within Vegan Limit
Difficulty: Easy
Topic: Sliding Window

Problem Description:
A stadium has a row of snack carts, and each cart is labeled with either 0 or 1.
A value of 1 means the cart offers at least one vegan option, while 0 means it does not.

You are given an integer array carts and an integer k.
Your task is to find the length of the longest contiguous segment of carts that contains at most k carts without vegan options.

In other words, you want the largest window of consecutive carts where the number of 0s is no more than k.

Return the maximum possible length of such a segment.

A contiguous segment means the carts must appear next to each other in the original array.

Constraints:
- 1 <= carts.length <= 100000
- carts[i] is either 0 or 1
- 0 <= k <= carts.length

Example 1:
Input: carts = [1,1,0,1,0,1,1], k = 1
Output: 4
Explanation: The longest valid segment is [1,1,0,1] or [1,0,1,1]. Each contains only one cart without vegan options.

Example 2:
Input: carts = [0,1,1,0,0,1,1,1], k = 2
Output: 6
Explanation: One longest valid segment is [1,1,0,0,1,1]. It contains exactly two carts without vegan options, which is allowed.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is visited by the right pointer once.
    - Each element is removed from the window by the left pointer at most once.
    - So the total work is linear in the size of the array.

    Space Complexity: O(1)
    - We only use a few integer variables.
    - No extra data structures proportional to input size are needed.
    */
    public int LongestSnackCartRunWithinVeganLimit(int[] carts, int k)
    {
        // This pointer marks the beginning of our current sliding window.
        // The window will always represent a contiguous segment of the array.
        int left = 0;

        // This variable stores how many carts without vegan options (0s)
        // currently exist inside the window [left..right].
        // We track this because the problem allows at most k zeros.
        int zeroCount = 0;

        // This variable stores the best (maximum) valid window length found so far.
        int maxLength = 0;

        // We expand the window one element at a time using the right pointer.
        // The right pointer moves from the start of the array to the end.
        for (int right = 0; right < carts.Length; right++)
        {
            // Step 1:
            // Include carts[right] in the current window.
            // If this new cart is a 0, then the number of non-vegan carts in the window increases.
            // We must track that because the window is only valid when zeroCount <= k.
            if (carts[right] == 0)
            {
                zeroCount++;
            }

            // Step 2:
            // If the window now contains too many zeros, it is invalid.
            // We must shrink it from the left until it becomes valid again.
            //
            // Why a while loop instead of an if?
            // Because adding one new element could make the window exceed the limit,
            // and we may need to remove multiple elements from the left before the
            // number of zeros is back within the allowed limit.
            while (zeroCount > k)
            {
                // Before moving left forward, check whether the element leaving the window is 0.
                // If it is, then removing it decreases the zero count.
                if (carts[left] == 0)
                {
                    zeroCount--;
                }

                // Move the left boundary one step to the right.
                // This shrinks the window and helps restore validity.
                left++;
            }

            // Step 3:
            // At this point, the window [left..right] is guaranteed to be valid,
            // meaning it contains at most k zeros.
            //
            // So we compute its length and compare it with the best answer seen so far.
            int currentLength = right - left + 1;

            if (currentLength > maxLength)
            {
                maxLength = currentLength;
            }
        }

        // After processing all possible right endpoints,
        // maxLength contains the length of the longest valid contiguous segment.
        return maxLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1:
// carts = [1,1,0,1,0,1,1], k = 1
// Valid longest length should be 4.
int[] carts1 = { 1, 1, 0, 1, 0, 1, 1 };
int k1 = 1;
int result1 = solution.LongestSnackCartRunWithinVeganLimit(carts1, k1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2:
// carts = [0,1,1,0,0,1,1,1], k = 2
// Valid longest length should be 6.
int[] carts2 = { 0, 1, 1, 0, 0, 1, 1, 1 };
int k2 = 2;
int result2 = solution.LongestSnackCartRunWithinVeganLimit(carts2, k2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional demo cases for learning:

// All vegan-friendly carts, so the whole array is valid even with k = 0.
int[] carts3 = { 1, 1, 1, 1 };
int k3 = 0;
int result3 = solution.LongestSnackCartRunWithinVeganLimit(carts3, k3);
Console.WriteLine($"Additional Example 3 Result: {result3}");

// No zeros allowed, so we look for the longest run of 1s only.
int[] carts4 = { 1, 0, 1, 1, 0, 1 };
int k4 = 0;
int result4 = solution.LongestSnackCartRunWithinVeganLimit(carts4, k4);
Console.WriteLine($"Additional Example 4 Result: {result4}");

// Large valid window in the middle.
int[] carts5 = { 0, 0, 1, 1, 1, 0, 1, 1 };
int k5 = 2;
int result5 = solution.LongestSnackCartRunWithinVeganLimit(carts5, k5);
Console.WriteLine($"Additional Example 5 Result: {result5}");