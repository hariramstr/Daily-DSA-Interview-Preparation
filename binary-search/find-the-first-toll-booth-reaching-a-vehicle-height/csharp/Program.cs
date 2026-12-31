/*
Title: Find the First Toll Booth Reaching a Vehicle Height
Difficulty: Easy
Topic: Binary Search

Problem Description:
A highway operator stores the maximum clearance height of toll booths along a route in a sorted array clearances,
where clearances[i] is the clearance of the i-th booth in non-decreasing order.

For an incoming vehicle with height h, return the index of the first toll booth whose clearance is greater than
or equal to h. If no booth can fit the vehicle, return -1.

We must return the smallest index i such that clearances[i] >= h.
If every value in clearances is smaller than h, return -1.

Example 1:
Input: clearances = [8, 9, 11, 11, 15], h = 10
Output: 2
Explanation: Booths at indices 0 and 1 are too short. The first booth with clearance at least 10 is 11 at index 2.

Example 2:
Input: clearances = [4, 6, 6, 7], h = 8
Output: -1
Explanation: Every booth has clearance smaller than 8, so no valid booth exists.

Key idea:
Because the array is already sorted, we can use binary search to find the leftmost position
whose value is at least h in O(log n) time.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(log n)
    Space Complexity: O(1)

    This method performs a binary search on the sorted clearances array to find
    the first index where clearances[index] >= h.
    */
    public int FirstBoothAtLeastHeight(int[] clearances, int h)
    {
        // We search within the full valid index range of the array.
        // left points to the beginning of the current search space.
        // right points to the end of the current search space.
        int left = 0;
        int right = clearances.Length - 1;

        // This variable stores the best answer found so far.
        // We initialize it to -1 because if we never find a valid booth,
        // the correct result must be -1.
        int answer = -1;

        // Continue searching while there is still a valid range to inspect.
        // The condition left <= right means there is at least one candidate index left.
        while (left <= right)
        {
            // Compute the middle index safely.
            // We use left + (right - left) / 2 instead of (left + right) / 2
            // to avoid overflow in some languages and situations.
            int mid = left + (right - left) / 2;

            // Now we inspect the booth at index mid.
            // There are two important cases:
            //
            // 1) clearances[mid] >= h
            //    This booth is tall enough for the vehicle.
            //    That means mid is a valid candidate answer.
            //    But we are not done yet, because there might be an even earlier
            //    booth on the left side that is also tall enough.
            //
            // 2) clearances[mid] < h
            //    This booth is too short.
            //    Since the array is sorted in non-decreasing order, every booth
            //    to the left of mid is also <= clearances[mid], so those booths
            //    are also too short.
            //    Therefore, we must search only on the right side.
            if (clearances[mid] >= h)
            {
                // Record mid as a currently valid answer.
                // We do this because it satisfies the requirement clearances[mid] >= h.
                answer = mid;

                // Move the right boundary to mid - 1.
                // Why?
                // Because we want the FIRST such booth, not just any valid booth.
                // So after finding a valid booth, we continue searching the left half
                // to see if there is an earlier valid index.
                right = mid - 1;
            }
            else
            {
                // clearances[mid] < h, so mid cannot be the answer.
                // Also, every index to the left of mid cannot be the answer either,
                // because the array is sorted and those values are no larger than clearances[mid].
                //
                // Therefore, the first possible valid booth, if it exists,
                // must be somewhere to the right of mid.
                left = mid + 1;
            }
        }

        // When the loop ends, answer is either:
        // - the leftmost index with clearances[index] >= h, or
        // - -1 if no such index exists.
        return answer;
    }
}

// Demo code:
// We create sample inputs from the problem statement,
// call the solution method, and print the results.

var solution = new Solution();

// Example 1:
// clearances = [8, 9, 11, 11, 15], h = 10
// Expected output: 2
int[] clearances1 = { 8, 9, 11, 11, 15 };
int h1 = 10;
int result1 = solution.FirstBoothAtLeastHeight(clearances1, h1);
Console.WriteLine(result1);

// Example 2:
// clearances = [4, 6, 6, 7], h = 8
// Expected output: -1
int[] clearances2 = { 4, 6, 6, 7 };
int h2 = 8;
int result2 = solution.FirstBoothAtLeastHeight(clearances2, h2);
Console.WriteLine(result2);