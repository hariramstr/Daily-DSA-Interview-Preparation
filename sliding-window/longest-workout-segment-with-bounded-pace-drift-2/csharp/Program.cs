/*
Title: Longest Workout Segment With Bounded Pace Drift

Problem Description:
You are given an array pace where pace[i] is the number of seconds per kilometer recorded
for the i-th minute of a runner's workout.

A contiguous segment pace[l..r] is considered consistent if:
    max(pace[l..r]) - min(pace[l..r]) <= limit

Your task is to return the length of the longest contiguous segment that satisfies this rule.

Why a sliding window?
- We need the longest contiguous subarray.
- For each moving window, we must know the current minimum and maximum quickly.
- Recomputing min and max from scratch for every window would be too slow.
- So we maintain them efficiently with two monotonic deques:
  1) One deque for candidates of the minimum
  2) One deque for candidates of the maximum

Important note about the examples:
- Example 1 truly gives answer 3.
- Example 2's first stated segment of length 4 is invalid because 420 - 416 = 4 > 2.
  The true answer is 3, and the algorithm below correctly computes that.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each index is added to and removed from each deque at most once.
    - The left and right pointers each move only forward.

    Space Complexity: O(n)
    - In the worst case, the deques can together store up to O(n) indices.

    Beginner-friendly idea:
    We expand the window to the right one element at a time.
    While the window becomes invalid (max - min > limit), we shrink it from the left.
    We always keep track of the longest valid window seen so far.
    */
    public int LongestConsistentSegment(int[] pace, int limit)
    {
        // Edge case:
        // The constraints say the array length is at least 1, but handling empty input
        // makes the method more robust and easier to understand in isolation.
        if (pace == null || pace.Length == 0)
        {
            return 0;
        }

        // minDeque will store indices of elements in increasing order of their values.
        // That means:
        // - The front of the deque always points to the smallest value in the current window.
        //
        // Example:
        // If current values are [305, 299, 304], minDeque will be arranged so that
        // the smallest candidate is at the front.
        LinkedList<int> minDeque = new LinkedList<int>();

        // maxDeque will store indices of elements in decreasing order of their values.
        // That means:
        // - The front of the deque always points to the largest value in the current window.
        LinkedList<int> maxDeque = new LinkedList<int>();

        // left is the start of our sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // Move right from 0 to the end of the array, expanding the window one step at a time.
        for (int right = 0; right < pace.Length; right++)
        {
            // ------------------------------------------------------------
            // STEP 1: Insert pace[right] into the min deque.
            // ------------------------------------------------------------
            // Goal:
            // Keep minDeque values increasing from front to back.
            //
            // Why remove from the back?
            // If the new value pace[right] is smaller than or equal to the value at the back,
            // then that back index can never become the minimum for any future window that
            // includes pace[right]. The new value is better because:
            // - it is smaller or equal
            // - it is more recent, so it stays useful longer as the window moves
            while (minDeque.Count > 0 && pace[minDeque.Last!.Value] >= pace[right])
            {
                minDeque.RemoveLast();
            }

            // Add the current index to the back after removing worse candidates.
            minDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 2: Insert pace[right] into the max deque.
            // ------------------------------------------------------------
            // Goal:
            // Keep maxDeque values decreasing from front to back.
            //
            // Why remove from the back?
            // If the new value pace[right] is larger than or equal to the value at the back,
            // then that back index can never become the maximum for any future window that
            // includes pace[right]. The new value dominates it.
            while (maxDeque.Count > 0 && pace[maxDeque.Last!.Value] <= pace[right])
            {
                maxDeque.RemoveLast();
            }

            // Add the current index to the back after removing worse candidates.
            maxDeque.AddLast(right);

            // ------------------------------------------------------------
            // STEP 3: Shrink the window from the left while it is invalid.
            // ------------------------------------------------------------
            // The current minimum is pace[minDeque.First.Value]
            // The current maximum is pace[maxDeque.First.Value]
            //
            // If max - min > limit, the window violates the rule and must be shrunk.
            while (pace[maxDeque.First!.Value] - pace[minDeque.First!.Value] > limit)
            {
                // If the leftmost index is exactly the one at the front of minDeque,
                // it is leaving the window, so we must remove it from the deque too.
                if (minDeque.First!.Value == left)
                {
                    minDeque.RemoveFirst();
                }

                // Similarly, if the leftmost index is the current maximum candidate,
                // remove it because it is no longer inside the window after left moves.
                if (maxDeque.First!.Value == left)
                {
                    maxDeque.RemoveFirst();
                }

                // Actually shrink the window by moving left forward by one.
                left++;
            }

            // ------------------------------------------------------------
            // STEP 4: At this point, the window [left..right] is valid.
            // ------------------------------------------------------------
            // So we can safely compute its length and update the answer.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        return best;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
int[] pace1 = { 300, 305, 299, 310, 306, 304 };
int limit1 = 6;
int result1 = solution.LongestConsistentSegment(pace1, limit1);
Console.WriteLine($"Example 1 Result: {result1}"); // Expected: 3

// Example 2
int[] pace2 = { 420, 418, 417, 416, 430, 431, 432 };
int limit2 = 2;
int result2 = solution.LongestConsistentSegment(pace2, limit2);
Console.WriteLine($"Example 2 Result: {result2}"); // Expected: 3

// Additional quick checks
int[] pace3 = { 500 };
int limit3 = 0;
int result3 = solution.LongestConsistentSegment(pace3, limit3);
Console.WriteLine($"Single Element Result: {result3}"); // Expected: 1

int[] pace4 = { 100, 100, 100, 100 };
int limit4 = 0;
int result4 = solution.LongestConsistentSegment(pace4, limit4);
Console.WriteLine($"All Equal Result: {result4}"); // Expected: 4

int[] pace5 = { 1, 10, 20, 30 };
int limit5 = 5;
int result5 = solution.LongestConsistentSegment(pace5, limit5);
Console.WriteLine($"Strict Limit Result: {result5}"); // Expected: 1