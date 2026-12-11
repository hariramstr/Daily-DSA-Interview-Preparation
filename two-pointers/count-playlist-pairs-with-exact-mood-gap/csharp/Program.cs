/*
Title: Count Playlist Pairs With Exact Mood Gap
Difficulty: Medium
Topic: Two Pointers

Problem Description:
You are given an integer array moods representing the mood score of songs in a music library.
Two songs form a valid pair if the absolute difference between their mood scores is exactly equal
to a given integer gap. Your task is to return the number of distinct index pairs (i, j) such that
i < j and |moods[i] - moods[j]| = gap.

A pair is based on indices, not just values. This means duplicates matter: if the same value appears
multiple times, each matching index combination should be counted separately. For example, if gap = 0,
then every pair of equal values is valid. Because the number of valid pairs can be large, make sure
your solution handles large inputs efficiently.

You should design an algorithm better than O(n^2). A common interview expectation is to sort the array
first and then use a two-pointer strategy to count matching groups carefully, especially when duplicates
are present.

Constraints:
- 1 <= moods.length <= 100000
- -1000000000 <= moods[i] <= 1000000000
- 0 <= gap <= 1000000000

Example 1:
Input: moods = [1, 5, 3, 3, 7], gap = 2
Output: 4
Explanation: Valid pairs are formed by values (1,3), (1,3), (3,5), and (5,7). The two 3s create
two separate index pairs with 1.

Example 2:
Input: moods = [4, 4, 4, 6, 6], gap = 0
Output: 4
Explanation: Only equal-value pairs count when gap = 0. There are C(3,2) = 3 pairs among the three 4s
and C(2,2) = 1 pair among the two 6s, for a total of 4.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting the array takes O(n log n)
    - The two-pointer scan takes O(n)
    - Total: O(n log n)

    Space Complexity:
    - If we sort the input array in place, the extra algorithmic space is O(1)
      (ignoring the internal implementation details of the sorting routine)
    */
    public long CountPairsWithExactGap(int[] moods, int gap)
    {
        // If the array has fewer than 2 elements, no pair can exist.
        // This is a quick safety check and also makes the method robust.
        if (moods == null || moods.Length < 2)
        {
            return 0;
        }

        // We sort the array first.
        //
        // Why sorting helps:
        // After sorting, values are in non-decreasing order.
        // That means if we compare moods[right] - moods[left]:
        // - moving "right" forward can only increase or keep the difference
        // - moving "left" forward can only decrease or keep the difference
        //
        // This monotonic behavior is exactly what makes the two-pointer technique efficient.
        Array.Sort(moods);

        // We will store the answer in a long instead of int.
        //
        // Why long?
        // The number of valid index pairs can be very large.
        // Example: if all 100000 values are equal and gap = 0,
        // the answer is C(100000, 2) = 4,999,950,000, which does not fit in int.
        long totalPairs = 0;

        // Special handling when gap == 0:
        //
        // In this case, we want pairs of equal values only.
        // After sorting, equal values appear in one contiguous block.
        // If a value appears k times, then the number of valid index pairs from that block is:
        // k * (k - 1) / 2
        //
        // This is the standard "choose any 2 indices from k positions" formula.
        if (gap == 0)
        {
            int i = 0;

            while (i < moods.Length)
            {
                // Start of a block of equal values.
                int j = i;

                // Move j forward while the value stays the same.
                // At the end, the block is moods[i..j-1].
                while (j < moods.Length && moods[j] == moods[i])
                {
                    j++;
                }

                // Number of equal elements in this block.
                long count = j - i;

                // Add the number of index pairs inside this equal-value block.
                // Example:
                // values [4,4,4] => count = 3 => pairs = 3 * 2 / 2 = 3
                totalPairs += count * (count - 1) / 2;

                // Move to the next distinct value block.
                i = j;
            }

            return totalPairs;
        }

        // General case: gap > 0
        //
        // We use two pointers:
        // - left points to one value/group
        // - right points to another value/group
        //
        // We compare moods[right] - moods[left].
        // Because the array is sorted and gap > 0, we only need to consider right > left.
        int left = 0;
        int right = 1;

        while (left < moods.Length && right < moods.Length)
        {
            // We must ensure right is always ahead of left.
            // If they ever become equal, move right forward.
            //
            // Why this matters:
            // We are looking for pairs of different positions where right-side value
            // is compared against left-side value. For gap > 0, comparing the same index
            // would always give difference 0, which is not useful here.
            if (left == right)
            {
                right++;
                continue;
            }

            // Use long for the difference calculation to avoid any risk of overflow,
            // even though the given constraints are safe for int subtraction.
            long difference = (long)moods[right] - moods[left];

            if (difference < gap)
            {
                // Current difference is too small.
                //
                // Since the array is sorted, increasing "right" may increase the difference.
                // So we move right forward to try to reach the target gap.
                right++;
            }
            else if (difference > gap)
            {
                // Current difference is too large.
                //
                // Since the array is sorted, increasing "left" may reduce the difference
                // between moods[right] and moods[left].
                // So we move left forward.
                left++;
            }
            else
            {
                // We found values such that:
                // moods[right] - moods[left] == gap
                //
                // But duplicates matter, and pairs are based on indices.
                // So we must count how many equal copies exist on the left side
                // and how many equal copies exist on the right side.
                //
                // Example:
                // sorted = [1, 3, 3, 5], gap = 2
                // left at value 1 (count 1), right at value 3 (count 2)
                // Then value-pairs contribute 1 * 2 = 2 index-pairs.

                int leftValue = moods[left];
                int rightValue = moods[right];

                long leftCount = 0;
                long rightCount = 0;

                // Count how many times leftValue repeats starting from "left".
                //
                // We group duplicates together so we can count all matching index pairs
                // in one step instead of one-by-one.
                while (left < moods.Length && moods[left] == leftValue)
                {
                    leftCount++;
                    left++;
                }

                // Count how many times rightValue repeats starting from "right".
                while (right < moods.Length && moods[right] == rightValue)
                {
                    rightCount++;
                    right++;
                }

                // Every occurrence of leftValue can pair with every occurrence of rightValue.
                //
                // If leftValue appears a times and rightValue appears b times,
                // then there are a * b distinct index pairs.
                totalPairs += leftCount * rightCount;
            }
        }

        return totalPairs;
    }
}

// Demo code:
// Creates sample inputs, calls the solution, and prints the results.

var solution = new Solution();

// Example 1
int[] moods1 = { 1, 5, 3, 3, 7 };
int gap1 = 2;
long result1 = solution.CountPairsWithExactGap((int[])moods1.Clone(), gap1);
Console.WriteLine($"Example 1 Result: {result1}");

// Example 2
int[] moods2 = { 4, 4, 4, 6, 6 };
int gap2 = 0;
long result2 = solution.CountPairsWithExactGap((int[])moods2.Clone(), gap2);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional quick checks

int[] moods3 = { 1, 1, 1, 3, 3 };
int gap3 = 2;
// Expected: 3 * 2 = 6
long result3 = solution.CountPairsWithExactGap((int[])moods3.Clone(), gap3);
Console.WriteLine($"Additional Check 1 Result: {result3}");

int[] moods4 = { -5, -3, -3, -1, 1 };
int gap4 = 2;
// Pairs: (-5,-3)x2, (-3,-1)x2, (-1,1)x1 => 5
long result4 = solution.CountPairsWithExactGap((int[])moods4.Clone(), gap4);
Console.WriteLine($"Additional Check 2 Result: {result4}");