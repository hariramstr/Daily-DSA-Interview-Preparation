/*
Title: Minimum Booth Length for Festival Vendors
Difficulty: Medium
Topic: Binary Search

Problem Description:
A city is organizing a street festival and must place vendors along a straight road.
The road is represented by a sorted array `positions`, where `positions[i]` is the
coordinate of the `i`-th marked spot that can hold exactly one vendor.

The city wants to assign exactly `k` vendors to some of these spots.
To keep setup simple, all chosen vendors must fit inside one contiguous booth zone
of fixed length `L`.

In other words, there must exist a segment [x, x + L] that contains at least `k`
spots from `positions`, and the city may place vendors on any `k` of those spots.

Your task is to return the minimum possible booth length `L` that allows placing
all `k` vendors.

Important observations:
1. The array is already sorted.
2. If a certain booth length L works, then any larger length also works.
   This "works / does not work" monotonic behavior is exactly what makes
   binary search on the answer possible.
3. Duplicate positions are allowed and count as separate valid spots.

Examples:
1) positions = [1, 3, 6, 10, 15], k = 3
   Minimum answer is 5 because [1, 6] contains 1, 3, 6.

2) positions = [2, 2, 4, 7, 9, 11], k = 4
   Minimum answer is 5 because [2, 7] contains 2, 2, 4, 7.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Feasibility check for one candidate length L takes O(n),
      because we scan all windows of exactly k consecutive spots.
    - Binary search runs over the answer range from 0 to
      positions[n - 1] - positions[0], which is at most 1e9.
      That takes O(log(range)).
    - Total: O(n * log(range))

    Space Complexity:
    - O(1) extra space, ignoring the input array.

    Beginner-friendly intuition:
    We want the smallest segment length that can contain at least k spots.
    Because the positions are sorted, if any segment contains k spots,
    then there exists some group of k consecutive spots in the sorted order
    that also fits inside that segment.

    So for any fixed candidate length L, we only need to ask:
    "Is there any window of k consecutive positions where
     positions[i + k - 1] - positions[i] <= L ?"

    If yes, then L works.
    If no, then L does not work.

    Since larger L can only make things easier, we binary search for
    the minimum working L.
    */
    public int MinimumBoothLength(int[] positions, int k)
    {
        // If we only need to place 1 vendor, a segment of length 0 is enough,
        // because a single point can contain one chosen spot.
        if (k <= 1)
        {
            return 0;
        }

        // The smallest possible answer is 0.
        // This can happen when there are at least k duplicate positions
        // at the same coordinate.
        int left = 0;

        // The largest possible answer is the distance between the smallest
        // and largest available spots. A segment this large can always cover
        // every spot in the array.
        int right = positions[^1] - positions[0];

        // We will binary search for the first (smallest) booth length
        // that is feasible.
        while (left < right)
        {
            // Compute the middle candidate carefully.
            // This avoids overflow in general binary search patterns.
            int mid = left + (right - left) / 2;

            // Check whether a booth length of "mid" is enough.
            if (CanPlaceKWithinLength(positions, k, mid))
            {
                // If "mid" works, then the answer is <= mid.
                // So we keep the left half, including mid itself.
                right = mid;
            }
            else
            {
                // If "mid" does NOT work, then every smaller value also fails
                // because smaller segments are even more restrictive.
                // So the answer must be > mid.
                left = mid + 1;
            }
        }

        // At the end of binary search, left == right and points to
        // the minimum feasible booth length.
        return left;
    }

    private bool CanPlaceKWithinLength(int[] positions, int k, int length)
    {
        // Because positions is sorted, any set of k chosen spots that fits
        // inside one segment corresponds to some block of k consecutive spots
        // in sorted order.
        //
        // Why is that true?
        // Suppose a segment contains at least k spots. If we list all spots
        // inside that segment in sorted order and choose any k of them,
        // those chosen spots form a consecutive block among themselves,
        // and their first/last distance is no larger than the full segment.
        //
        // Therefore, to test feasibility, it is enough to scan every window
        // of exactly k consecutive positions and see whether the distance
        // from the first to the last spot in that window is <= length.

        // The last starting index for a window of size k is:
        // positions.Length - k
        for (int start = 0; start + k - 1 < positions.Length; start++)
        {
            // The ending index of the current window of exactly k spots.
            int end = start + k - 1;

            // The minimum booth length needed to cover these k consecutive spots
            // is simply the distance between the last and first coordinates.
            int requiredLength = positions[end] - positions[start];

            // If this required length is within our candidate "length",
            // then we found a valid segment and can place all k vendors.
            if (requiredLength <= length)
            {
                return true;
            }
        }

        // If no window of k consecutive spots fits, then this candidate
        // booth length is not enough.
        return false;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1:
// positions = [1, 3, 6, 10, 15], k = 3
// Windows of size 3:
// [1, 3, 6]  -> length = 6 - 1 = 5
// [3, 6, 10] -> length = 10 - 3 = 7
// [6, 10, 15]-> length = 15 - 6 = 9
// Minimum is 5
int[] positions1 = { 1, 3, 6, 10, 15 };
int k1 = 3;
int result1 = solution.MinimumBoothLength(positions1, k1);
Console.WriteLine(result1); // Expected: 5

// Example 2:
// positions = [2, 2, 4, 7, 9, 11], k = 4
// Windows of size 4:
// [2, 2, 4, 7]  -> length = 7 - 2 = 5
// [2, 4, 7, 9]  -> length = 9 - 2 = 7
// [4, 7, 9, 11] -> length = 11 - 4 = 7
// Minimum is 5
int[] positions2 = { 2, 2, 4, 7, 9, 11 };
int k2 = 4;
int result2 = solution.MinimumBoothLength(positions2, k2);
Console.WriteLine(result2); // Expected: 5

// Additional quick checks:

// If k = 1, answer is always 0 because one vendor fits at a single point.
int[] positions3 = { 5, 100, 200 };
int k3 = 1;
int result3 = solution.MinimumBoothLength(positions3, k3);
Console.WriteLine(result3); // Expected: 0

// Duplicate positions can make the answer 0 for larger k as well.
int[] positions4 = { 7, 7, 7, 10 };
int k4 = 3;
int result4 = solution.MinimumBoothLength(positions4, k4);
Console.WriteLine(result4); // Expected: 0