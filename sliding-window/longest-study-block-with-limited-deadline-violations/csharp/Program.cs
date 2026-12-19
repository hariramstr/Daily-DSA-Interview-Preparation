/*
Title: Longest Study Block With Limited Deadline Violations
Difficulty: Medium
Topic: Sliding Window

Problem Description:
You are given an array tasks where tasks[i] represents the time, in minutes, needed to finish the i-th study task in order.
You are also given an integer limit and an integer k.

A contiguous block of tasks is considered feasible if the total time of the block is at most limit, except that you are
allowed to ignore the time of at most k tasks inside that block.

In other words, for any chosen subarray, you may mark up to k elements as "deadline violations" and exclude their values
from the total sum. The remaining unmarked task times must add up to at most limit.

Return the maximum length of a feasible contiguous block.

A task still counts toward the block length even if it is marked as a violation. The chosen tasks must remain contiguous,
and you may ignore fewer than k tasks if that gives a valid window.

Constraints:
- 1 <= tasks.length <= 200000
- 1 <= tasks[i] <= 1000000000
- 0 <= k <= tasks.length
- 1 <= limit <= 100000000000000

Example 1:
Input: tasks = [4, 2, 8, 1, 3], limit = 7, k = 1
Output: 4
Explanation: The block [4, 2, 8, 1] has length 4. Ignore the task with time 8, so the remaining sum is 4 + 2 + 1 = 7.

Example 2:
Input: tasks = [6, 5, 4, 3, 2], limit = 9, k = 2
Output: 5
Explanation: Consider the full block [6, 5, 4, 3, 2]. Ignore the two largest tasks, 6 and 5. The remaining sum is 4 + 3 + 2 = 9.
*/

using System;
using System.Collections.Generic;

public class Solution
{
    // Time Complexity:
    // O(n log n)
    // Explanation:
    // - Each task enters the sliding window once and leaves once.
    // - Every insertion/removal into our ordered multiset costs O(log n).
    // - Rebalancing between the two multisets also costs O(log n).
    //
    // Space Complexity:
    // O(n)
    // Explanation:
    // - In the worst case, the current window may contain all elements.
    // - We store those elements across two ordered multisets.

    public int LongestStudyBlock(int[] tasks, long limit, int k)
    {
        // We use a sliding window [left..right].
        // For every window, we want to know:
        //   total sum of all elements in the window
        //   minus
        //   sum of the largest k elements in the window
        //
        // Why the largest k?
        // Because if we are allowed to ignore up to k tasks, the best choice is always
        // to ignore the most expensive tasks. That minimizes the remaining sum.
        //
        // So the condition for a valid window is:
        //   totalWindowSum - sumOfLargestKElements <= limit
        //
        // The main challenge is maintaining "sum of largest k elements" dynamically
        // while the window grows and shrinks.

        // We split the current window into two groups:
        //
        // 1) "ignored" group:
        //    contains up to k largest elements of the current window
        //    these are the tasks we choose to ignore
        //
        // 2) "kept" group:
        //    contains all remaining elements
        //    these are the tasks that still count toward the sum limit
        //
        // Then:
        //   keptSum = totalWindowSum - ignoredSum
        //
        // We maintain the invariant:
        //   - ignored group contains exactly min(k, windowSize) largest elements
        //   - every element in kept <= every element in ignored
        //
        // To support duplicates correctly, we store pairs:
        //   (value, uniqueIndex)
        // This guarantees every element is distinct in the ordered set.

        var kept = new SortedSet<(long value, int index)>();
        var ignored = new SortedSet<(long value, int index)>();

        long keptSum = 0;
        long ignoredSum = 0;

        int left = 0;
        int best = 0;

        for (int right = 0; right < tasks.Length; right++)
        {
            var current = ((long)tasks[right], right);

            // Step 1: Add the new element to the current window.
            //
            // We first place it into the "ignored" set.
            // Why?
            // Because ignored is supposed to contain the largest elements.
            // A newly added element might belong there, especially if it is large.
            //
            // After insertion, we will rebalance to restore the exact invariant.
            ignored.Add(current);
            ignoredSum += current.Item1;

            // Step 2: Rebalance the two sets.
            //
            // This ensures:
            // - ignored has at most k elements
            // - ignored contains the largest elements
            Rebalance(kept, ignored, ref keptSum, ref ignoredSum, k);

            // Step 3: If the window is invalid, shrink it from the left until valid.
            //
            // The window is valid when the sum of the non-ignored tasks is <= limit.
            // Since kept contains exactly the non-ignored tasks, we simply check keptSum.
            while (keptSum > limit)
            {
                var toRemove = ((long)tasks[left], left);

                // We need to remove the leftmost element from whichever set currently contains it.
                //
                // Because elements can move between kept and ignored during rebalancing,
                // we cannot assume where it is. So we try both sets.
                if (ignored.Remove(toRemove))
                {
                    ignoredSum -= toRemove.Item1;
                }
                else
                {
                    kept.Remove(toRemove);
                    keptSum -= toRemove.Item1;
                }

                left++;

                // After removing an element, the partition may no longer satisfy the invariant.
                // For example:
                // - ignored may now have too few elements
                // - some element in kept may be larger than some element in ignored
                //
                // So we rebalance again.
                Rebalance(kept, ignored, ref keptSum, ref ignoredSum, k);
            }

            // Step 4: The current window is valid.
            // Update the best answer with its length.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        return best;
    }

    private static void Rebalance(
        SortedSet<(long value, int index)> kept,
        SortedSet<(long value, int index)> ignored,
        ref long keptSum,
        ref long ignoredSum,
        int k)
    {
        // This method restores the key invariant:
        //
        // ignored must contain exactly the largest min(k, windowSize) elements.
        //
        // We do this in several careful steps.

        // Step A: If ignored has more than k elements, move its smallest elements into kept.
        //
        // Why the smallest ignored elements?
        // Because ignored should keep only the largest k elements.
        // So if it has too many, the smallest among them does not belong there.
        while (ignored.Count > k)
        {
            var smallestIgnored = ignored.Min;
            ignored.Remove(smallestIgnored);
            ignoredSum -= smallestIgnored.value;

            kept.Add(smallestIgnored);
            keptSum += smallestIgnored.value;
        }

        // Step B: If ignored has fewer than k elements, move the largest elements from kept into ignored.
        //
        // Why the largest kept elements?
        // Because ignored should contain the largest elements overall.
        // If ignored is missing elements, the best candidates come from the top of kept.
        while (ignored.Count < k && kept.Count > 0)
        {
            var largestKept = kept.Max;
            kept.Remove(largestKept);
            keptSum -= largestKept.value;

            ignored.Add(largestKept);
            ignoredSum += largestKept.value;
        }

        // Step C: Fix ordering violations between the two sets.
        //
        // Desired ordering:
        //   every kept element <= every ignored element
        //
        // If the largest kept element is bigger than the smallest ignored element,
        // then the partition is wrong:
        // - that large kept element should be ignored
        // - that small ignored element should be kept
        //
        // We swap them until the ordering becomes correct.
        while (kept.Count > 0 && ignored.Count > 0 && kept.Max.value > ignored.Min.value)
        {
            var largestKept = kept.Max;
            var smallestIgnored = ignored.Min;

            kept.Remove(largestKept);
            keptSum -= largestKept.value;

            ignored.Remove(smallestIgnored);
            ignoredSum -= smallestIgnored.value;

            kept.Add(smallestIgnored);
            keptSum += smallestIgnored.value;

            ignored.Add(largestKept);
            ignoredSum += largestKept.value;
        }

        // Step D: One more size correction.
        //
        // In practice, after swaps the sizes should still be fine, but doing this final pass
        // makes the method robust and easier to reason about.
        while (ignored.Count > k)
        {
            var smallestIgnored = ignored.Min;
            ignored.Remove(smallestIgnored);
            ignoredSum -= smallestIgnored.value;

            kept.Add(smallestIgnored);
            keptSum += smallestIgnored.value;
        }

        while (ignored.Count < k && kept.Count > 0)
        {
            var largestKept = kept.Max;
            kept.Remove(largestKept);
            keptSum -= largestKept.value;

            ignored.Add(largestKept);
            ignoredSum += largestKept.value;
        }
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] tasks1 = { 4, 2, 8, 1, 3 };
long limit1 = 7;
int k1 = 1;
int result1 = solution.LongestStudyBlock(tasks1, limit1, k1);
Console.WriteLine(result1); // Expected: 4

// Example 2
int[] tasks2 = { 6, 5, 4, 3, 2 };
long limit2 = 9;
int k2 = 2;
int result2 = solution.LongestStudyBlock(tasks2, limit2, k2);
Console.WriteLine(result2); // Expected: 5

// Additional quick checks
int[] tasks3 = { 10 };
long limit3 = 5;
int k3 = 1;
int result3 = solution.LongestStudyBlock(tasks3, limit3, k3);
Console.WriteLine(result3); // Expected: 1

int[] tasks4 = { 10 };
long limit4 = 5;
int k4 = 0;
int result4 = solution.LongestStudyBlock(tasks4, limit4, k4);
Console.WriteLine(result4); // Expected: 0

int[] tasks5 = { 1, 2, 3, 4, 5 };
long limit5 = 6;
int k5 = 1;
int result5 = solution.LongestStudyBlock(tasks5, limit5, k5);
Console.WriteLine(result5); // One valid best window is [1,2,3,4] ignoring 4 => 6, so expected: 4