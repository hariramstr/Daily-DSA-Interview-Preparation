/*
Title: Longest Snack Cart Run Within Allergy Limit
Difficulty: Easy
Topic: Sliding Window

Problem Description:
A food delivery app records the allergy risk score of each snack added to a cart in the order the snacks were chosen.
You are given an integer array risk where risk[i] is the allergy risk score of the i-th snack, and an integer limit.

A cart segment is considered safe if the sum of risk scores in that contiguous segment is less than or equal to limit.

Return the length of the longest safe contiguous segment of snacks.

Key observation:
- All risk scores are non-negative.
- That means when we expand a window by moving the right pointer, the sum can only stay the same or increase.
- If the sum becomes too large, we can safely shrink from the left until the window becomes valid again.
- This is exactly the sliding window pattern.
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
    - We only use a few variables for pointers, running sum, and answer.
    - No extra data structures proportional to input size are needed.
    */
    public int LongestSafeSegment(int[] risk, int limit)
    {
        // "left" marks the start of the current sliding window.
        // The current window is always the contiguous segment from left to right.
        int left = 0;

        // "currentSum" stores the total allergy risk score of the current window.
        // We use long instead of int for extra safety, even though the given constraints
        // would still fit in int. This is a good habit when summing many integers.
        long currentSum = 0;

        // "maxLength" stores the best (largest) valid window length found so far.
        int maxLength = 0;

        // Move "right" from the beginning of the array to the end.
        // At each step, we expand the window by including risk[right].
        for (int right = 0; right < risk.Length; right++)
        {
            // STEP 1: Expand the window to include the new element at index "right".
            // Why?
            // - We want to explore longer contiguous segments.
            // - Adding the new value grows the current candidate segment.
            currentSum += risk[right];

            // STEP 2: If the window is no longer safe, shrink it from the left.
            // Why?
            // - A safe segment must have sum <= limit.
            // - Because all numbers are non-negative, once the sum is too large,
            //   the only way to reduce it is to remove elements from the left side.
            // - We keep shrinking until the window becomes valid again.
            while (currentSum > limit && left <= right)
            {
                // Remove the leftmost element from the running sum,
                // because that element is leaving the window.
                currentSum -= risk[left];

                // Move the left boundary one step to the right.
                left++;
            }

            // STEP 3: At this point, the window from left to right is guaranteed valid
            // (its sum is <= limit), so we can measure its length.
            int currentLength = right - left + 1;

            // STEP 4: Update the best answer if this valid window is longer than
            // any valid window we have seen before.
            if (currentLength > maxLength)
            {
                maxLength = currentLength;
            }
        }

        // After checking all possible right endpoints, maxLength is the answer.
        return maxLength;
    }
}

// Demo code:
// Creates sample inputs, calls the solution, and prints the results.

var solution = new Solution();

// Example 1
int[] risk1 = { 2, 1, 3, 2, 1 };
int limit1 = 5;
int result1 = solution.LongestSafeSegment(risk1, limit1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 2

// Example 2
int[] risk2 = { 0, 1, 1, 0, 2 };
int limit2 = 2;
int result2 = solution.LongestSafeSegment(risk2, limit2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 4

// Additional quick checks
int[] risk3 = { 5 };
int limit3 = 5;
Console.WriteLine("Single element valid: " + solution.LongestSafeSegment(risk3, limit3)); // Expected: 1

int[] risk4 = { 6 };
int limit4 = 5;
Console.WriteLine("Single element invalid: " + solution.LongestSafeSegment(risk4, limit4)); // Expected: 0

int[] risk5 = { 0, 0, 0, 0 };
int limit5 = 0;
Console.WriteLine("All zeros: " + solution.LongestSafeSegment(risk5, limit5)); // Expected: 4