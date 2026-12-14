/*
Title: Longest Restock Span Within Shelf Capacity

Problem Description:
A grocery warehouse receives a sequence of incoming restock pallets throughout the day.
The i-th pallet contains boxes[i] boxes, and pallets must be processed in the same order they arrive.

The warehouse wants to choose one contiguous block of pallets to unload onto a temporary shelf
before moving them deeper into storage. However, the temporary shelf can hold at most capacity
boxes in total.

Your task is to return the length of the longest contiguous subarray of boxes whose sum is less
than or equal to capacity.

If no pallet can fit on the shelf by itself, return 0.

This problem models finding the largest consecutive processing window that stays within a fixed
resource limit. An efficient solution is expected because the number of pallets can be large.

Constraints:
- 1 <= boxes.length <= 100000
- 1 <= boxes[i] <= 10000
- 1 <= capacity <= 10^9
- All values are positive integers.

Example 1:
Input: boxes = [4, 2, 1, 7, 3, 2], capacity = 8
Output: 3
Explanation: The longest valid span is [4, 2, 1] with total 7. Any longer contiguous span exceeds the shelf capacity.

Example 2:
Input: boxes = [9, 1, 2, 3, 1], capacity = 6
Output: 3
Explanation: Pallet 9 cannot fit, but the subarray [2, 3, 1] has sum 6, so the maximum length is 3.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each element is added to the window once by the right pointer.
    - Each element is removed from the window at most once by the left pointer.
    - Because both pointers only move forward, the total work is linear.

    Space Complexity: O(1)
    - We only use a few extra variables.
    - No additional arrays or collections are needed.
    */
    public int LongestRestockSpan(int[] boxes, int capacity)
    {
        // We use the "sliding window" technique because:
        // 1. We need a contiguous subarray.
        // 2. All numbers are positive.
        //
        // The positivity is extremely important:
        // - If we expand the window by moving the right pointer, the sum can only stay the same or increase.
        // - If the sum becomes too large, moving the left pointer to shrink the window will reduce the sum.
        //
        // This predictable behavior is exactly what makes sliding window correct and efficient here.

        // left:
        // The starting index of the current window.
        int left = 0;

        // currentSum:
        // The total number of boxes inside the current window [left..right].
        //
        // We use long instead of int for extra safety.
        // Even though the given constraints fit in int, using long avoids accidental overflow
        // if constraints are changed or if sums get close to the integer limit.
        long currentSum = 0;

        // maxLength:
        // The best answer found so far.
        int maxLength = 0;

        // Move the right pointer from left to right across the array.
        // At each step, we try to include boxes[right] in the current window.
        for (int right = 0; right < boxes.Length; right++)
        {
            // Step 1: Expand the window to include the new rightmost pallet.
            //
            // Why?
            // We are exploring all possible contiguous windows that end at index "right".
            // By adding boxes[right], we form a larger candidate window.
            currentSum += boxes[right];

            // Step 2: If the window is invalid (sum > capacity), shrink it from the left.
            //
            // Why is this necessary?
            // The problem requires the total sum to be <= capacity.
            // If currentSum is too large, this window cannot be used as-is.
            //
            // Why shrink from the left?
            // Because the subarray must remain contiguous.
            // The only way to keep the right endpoint fixed and reduce the sum is to move left forward.
            while (currentSum > capacity && left <= right)
            {
                // Remove the leftmost pallet from the current window.
                currentSum -= boxes[left];

                // Move the left boundary one step to the right.
                left++;
            }

            // Step 3: After shrinking, the current window [left..right] is valid.
            //
            // Why can we now measure its length?
            // Because the while-loop guarantees currentSum <= capacity.
            //
            // The length of a window from index left to index right is:
            // right - left + 1
            int currentLength = right - left + 1;

            // Step 4: Update the best answer if this valid window is longer.
            //
            // Why do we keep the maximum?
            // The problem asks for the longest valid contiguous subarray.
            if (currentLength > maxLength)
            {
                maxLength = currentLength;
            }
        }

        // If no single pallet fits, maxLength will remain 0.
        // That matches the problem requirement.
        return maxLength;
    }
}

// Demo code:
// Creates sample inputs, calls the solution, and prints results.

var solution = new Solution();

// Example 1:
// boxes = [4, 2, 1, 7, 3, 2], capacity = 8
// Valid longest span is [4, 2, 1] with sum 7 and length 3.
int[] boxes1 = { 4, 2, 1, 7, 3, 2 };
int capacity1 = 8;
int result1 = solution.LongestRestockSpan(boxes1, capacity1);
Console.WriteLine(result1); // Expected: 3

// Example 2:
// boxes = [9, 1, 2, 3, 1], capacity = 6
// 9 alone does not fit.
// Longest valid span is [2, 3, 1] with sum 6 and length 3.
int[] boxes2 = { 9, 1, 2, 3, 1 };
int capacity2 = 6;
int result2 = solution.LongestRestockSpan(boxes2, capacity2);
Console.WriteLine(result2); // Expected: 3

// Additional quick check:
// No pallet fits individually.
int[] boxes3 = { 10, 11, 12 };
int capacity3 = 5;
int result3 = solution.LongestRestockSpan(boxes3, capacity3);
Console.WriteLine(result3); // Expected: 0

// Additional quick check:
// Entire array fits.
int[] boxes4 = { 1, 2, 3 };
int capacity4 = 10;
int result4 = solution.LongestRestockSpan(boxes4, capacity4);
Console.WriteLine(result4); // Expected: 3