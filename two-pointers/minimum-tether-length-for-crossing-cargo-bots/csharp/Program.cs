/*
Title: Minimum Tether Length for Crossing Cargo Bots

Problem Description:
In an automated warehouse, two groups of cargo bots move along the same straight corridor from opposite ends.
The positions of bots in group A and group B are given as two non-decreasing integer arrays `a` and `b`,
representing their current distances from the left end of the corridor.

A bot from group A may be paired with at most one bot from group B, and each bot from group B may also be
used at most once. A pair `(a[i], b[j])` is considered safe to connect if the absolute difference between
their positions is at most `L`, where `L` is the tether length.

Your task is to find the minimum integer tether length `L` such that it is possible to create at least `k`
disjoint safe pairs.

You may choose any subset of bots from each group, but pairings must respect one-to-one matching.
The arrays can be large, so an efficient solution is required. A brute-force matching approach will not pass.

Return the minimum possible `L`. If it is impossible to form `k` pairs even with arbitrarily large `L`,
return `-1`.

Constraints:
- `1 <= a.length, b.length <= 2 * 10^5`
- `0 <= a[i], b[j] <= 10^9`
- `a` and `b` are sorted in non-decreasing order
- `1 <= k <= 2 * 10^5`
- Total input size should support an `O((n + m) log V)` style solution, where `V` is the coordinate range

Example 1:
Input: `a = [1, 4, 8, 10]`, `b = [2, 6, 9]`, `k = 3`
Output: `2`

Explanation:
With `L = 2`, we can form pairs `(1,2)`, `(4,6)`, and `(8,9)`.
It is impossible to form 3 pairs with `L = 1`.

Example 2:
Input: `a = [0, 5, 11]`, `b = [3, 4]`, `k = 3`
Output: `-1`

Explanation:
There are only 2 bots in group B, so forming 3 disjoint pairs is impossible regardless of tether length.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Feasibility check for one tether length L: O(n + m)
      We scan both sorted arrays once using two pointers.
    - Binary search over the answer range [0, 1_000_000_000]: O(log V), where V is the coordinate range.
    - Total: O((n + m) * log V)

    Space Complexity:
    - O(1) extra space, not counting the input arrays.
    */
    public int MinimumTetherLength(int[] a, int[] b, int k)
    {
        // Step 1:
        // Before doing any real work, check the absolute maximum number of disjoint pairs possible.
        //
        // Why this is necessary:
        // Even if the tether length were infinitely large, each bot can be used at most once.
        // Therefore, the total number of pairs can never exceed the size of the smaller array.
        //
        // If k is larger than min(a.Length, b.Length), then the answer is immediately impossible.
        if (k > Math.Min(a.Length, b.Length))
        {
            return -1;
        }

        // Step 2:
        // We will binary search the minimum valid tether length L.
        //
        // Why binary search works:
        // If a certain L is sufficient to create at least k pairs, then any larger L is also sufficient,
        // because increasing the allowed distance can only create more valid pairing options, never fewer.
        //
        // This "false, false, false, ..., true, true, true" pattern is exactly what binary search needs.
        int left = 0;
        int right = 1_000_000_000;

        // Step 3:
        // Standard binary search for the first valid value.
        //
        // Invariant:
        // - The answer is somewhere in [left, right].
        // - We repeatedly test the middle value.
        while (left < right)
        {
            int mid = left + (right - left) / 2;

            // Step 4:
            // Check whether this tether length is enough to form at least k disjoint safe pairs.
            if (CanFormAtLeastKPairs(a, b, k, mid))
            {
                // If mid works, then the answer could be mid or something smaller.
                // So we keep the left half, including mid.
                right = mid;
            }
            else
            {
                // If mid does not work, then every smaller value also does not work.
                // So we must search strictly to the right.
                left = mid + 1;
            }
        }

        // When binary search ends, left == right and points to the minimum valid tether length.
        return left;
    }

    private bool CanFormAtLeastKPairs(int[] a, int[] b, int k, int limit)
    {
        // This method answers:
        // "Given a fixed tether length = limit, can we form at least k disjoint pairs
        //  such that |a[i] - b[j]| <= limit?"
        //
        // Core idea:
        // Use a greedy two-pointer scan over the sorted arrays.
        //
        // Why greedy works here:
        // We always try to match the earliest still-available elements whenever possible.
        // If the current smallest unused elements can be paired, taking that pair is safe and optimal
        // for maximizing the total number of pairs.
        //
        // Intuition:
        // - If a[i] is too small compared to b[j], then a[i] cannot match this b[j] or any later b,
        //   because later b values are even larger. So we must move i forward.
        // - If b[j] is too small compared to a[i], then b[j] cannot match this a[i] or any later a,
        //   because later a values are even larger. So we must move j forward.
        // - If they can match, greedily pair them and move both pointers.
        //
        // This is a classic maximum matching strategy for two sorted arrays under a distance constraint.

        int i = 0;      // Pointer into array a
        int j = 0;      // Pointer into array b
        int pairs = 0;  // Number of disjoint valid pairs formed so far

        // Continue while both arrays still have unused elements.
        while (i < a.Length && j < b.Length)
        {
            // Compute the current positions.
            int ai = a[i];
            int bj = b[j];

            // Case 1:
            // a[i] is too far to the left of b[j].
            //
            // Condition:
            // ai < bj - limit
            //
            // Meaning:
            // Even the current b[j] is already more than 'limit' away from a[i].
            // Since b is sorted, every future b value will be >= bj and therefore even farther away.
            // So a[i] can never be matched with any remaining b.
            //
            // Therefore, the only sensible move is to discard a[i] by advancing i.
            if ((long)ai < (long)bj - limit)
            {
                i++;
            }
            // Case 2:
            // b[j] is too far to the left of a[i].
            //
            // Condition:
            // bj < ai - limit
            //
            // Meaning:
            // Even the current a[i] is already more than 'limit' away from b[j].
            // Since a is sorted, every future a value will be >= ai and therefore even farther away.
            // So b[j] can never be matched with any remaining a.
            //
            // Therefore, we discard b[j] by advancing j.
            else if ((long)bj < (long)ai - limit)
            {
                j++;
            }
            else
            {
                // Case 3:
                // The current pair is valid because neither side is too far from the other.
                // That means |ai - bj| <= limit.
                //
                // Greedy action:
                // Pair them immediately.
                //
                // Why this is correct:
                // Since these are the earliest available elements that can match, using them now
                // cannot reduce the maximum number of pairs we can form later.
                pairs++;
                i++;
                j++;

                // Small optimization:
                // As soon as we have formed at least k pairs, we can stop early.
                if (pairs >= k)
                {
                    return true;
                }
            }
        }

        // If we exit the loop, one array is exhausted.
        // We return whether we managed to form enough pairs.
        return pairs >= k;
    }
}

// Demo code:
// Creates sample inputs from the problem statement,
// calls the solution, and prints the results.

var solution = new Solution();

int[] a1 = { 1, 4, 8, 10 };
int[] b1 = { 2, 6, 9 };
int k1 = 3;
int result1 = solution.MinimumTetherLength(a1, b1, k1);
Console.WriteLine(result1); // Expected: 2

int[] a2 = { 0, 5, 11 };
int[] b2 = { 3, 4 };
int k2 = 3;
int result2 = solution.MinimumTetherLength(a2, b2, k2);
Console.WriteLine(result2); // Expected: -1