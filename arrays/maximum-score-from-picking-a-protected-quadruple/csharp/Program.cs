/*
Title: Maximum Score From Picking a Protected Quadruple

Problem Description:
You are given an integer array nums of length n. You want to choose four indices a, b, c, d such that:
0 <= a < b < c < d < n

The choice is called protected if there is at least one unused element between every consecutive chosen index:
b - a >= 2
c - b >= 2
d - c >= 2

The score of a protected quadruple is:
nums[a] - nums[b] + nums[c] - nums[d]

Return the maximum possible score among all protected quadruples.
If no protected quadruple exists, return -1.

Key observation:
The expression can be built in stages:

Stage 1: choose a                    => value = nums[a]
Stage 2: choose b                    => value = nums[a] - nums[b]
Stage 3: choose c                    => value = nums[a] - nums[b] + nums[c]
Stage 4: choose d                    => value = nums[a] - nums[b] + nums[c] - nums[d]

Because every next chosen index must be at least 2 positions later, when we process index i as:
- b, we may only use a from indices <= i - 2
- c, we may only use b from indices <= i - 2
- d, we may only use c from indices <= i - 2

This naturally leads to dynamic programming with rolling prefix best values.

Important note about the examples:
The first example text is internally inconsistent:
- For nums = [8, 1, 7, 2, 9, 0, 6], the only protected quadruple is (0,2,4,6),
  whose score is 8 - 7 + 9 - 6 = 4.
- The text later mentions a different array [8, -5, 7, -4, 9, -3, -2], where
  (0,2,4,6) gives 8 - 7 + 9 - (-2) = 12, not 24.
So the stated output 24 does not match the written arrays.
This solution follows the formal problem definition exactly and computes the true maximum.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    We use four arrays:
    - bestA[i]   = best value of nums[a] using indices in range [0..i]
    - bestAB[i]  = best value of nums[a] - nums[b] with b in [0..i] and spacing respected
    - bestABC[i] = best value of nums[a] - nums[b] + nums[c] with c in [0..i] and spacing respected
    - bestABCD[i]= best value of nums[a] - nums[b] + nums[c] - nums[d] with d in [0..i] and spacing respected

    Each state is built from the previous state using index i as the newest chosen index,
    while only looking back to i - 2 to enforce the "at least one unused element" rule.
    */
    public long MaximumScore(int[] nums)
    {
        int n = nums.Length;

        // A protected quadruple needs at least 7 positions:
        // a, gap, b, gap, c, gap, d  => minimum indices 0,2,4,6
        // So if n < 7, it is impossible.
        if (n < 7)
        {
            return -1;
        }

        // We use a very small negative sentinel to represent "impossible state".
        // We avoid long.MinValue directly so arithmetic like sentinel - nums[i]
        // does not risk overflow.
        const long NEG_INF = long.MinValue / 4;

        // bestA[i]:
        // Among indices 0..i, what is the maximum possible value of nums[a]?
        // This is simply a prefix maximum.
        long[] bestA = new long[n];

        // bestAB[i]:
        // Among all valid pairs (a, b) with b <= i and b - a >= 2,
        // what is the maximum value of nums[a] - nums[b]?
        long[] bestAB = new long[n];

        // bestABC[i]:
        // Among all valid triples (a, b, c) with c <= i and spacing respected,
        // what is the maximum value of nums[a] - nums[b] + nums[c]?
        long[] bestABC = new long[n];

        // bestABCD[i]:
        // Among all valid quadruples (a, b, c, d) with d <= i and spacing respected,
        // what is the maximum value of nums[a] - nums[b] + nums[c] - nums[d]?
        long[] bestABCD = new long[n];

        // -----------------------------
        // Step 1: Build bestA
        // -----------------------------
        // For each position i, either:
        // - we keep the best "a" found before i
        // - or we choose i itself as the new best "a"
        bestA[0] = nums[0];
        for (int i = 1; i < n; i++)
        {
            bestA[i] = Math.Max(bestA[i - 1], nums[i]);
        }

        // Initialize the other DP arrays as impossible.
        for (int i = 0; i < n; i++)
        {
            bestAB[i] = NEG_INF;
            bestABC[i] = NEG_INF;
            bestABCD[i] = NEG_INF;
        }

        // -----------------------------
        // Step 2: Build bestAB
        // -----------------------------
        // We try to use each index i as b.
        // Because b - a >= 2, the best a we are allowed to combine with i
        // must come from indices <= i - 2.
        //
        // candidate = bestA[i - 2] - nums[i]
        //
        // Then bestAB[i] is the best of:
        // - previous best pair ending at or before i - 1
        // - new pair that uses i as b
        for (int i = 0; i < n; i++)
        {
            long carry = i > 0 ? bestAB[i - 1] : NEG_INF;
            long useIAsB = NEG_INF;

            if (i >= 2)
            {
                useIAsB = bestA[i - 2] - nums[i];
            }

            bestAB[i] = Math.Max(carry, useIAsB);
        }

        // -----------------------------
        // Step 3: Build bestABC
        // -----------------------------
        // We try to use each index i as c.
        // Because c - b >= 2, the best valid (a, b) pair we can extend
        // must come from indices <= i - 2.
        //
        // candidate = bestAB[i - 2] + nums[i]
        //
        // Then bestABC[i] is the best of:
        // - previous best triple ending at or before i - 1
        // - new triple that uses i as c
        for (int i = 0; i < n; i++)
        {
            long carry = i > 0 ? bestABC[i - 1] : NEG_INF;
            long useIAsC = NEG_INF;

            if (i >= 2 && bestAB[i - 2] != NEG_INF)
            {
                useIAsC = bestAB[i - 2] + nums[i];
            }

            bestABC[i] = Math.Max(carry, useIAsC);
        }

        // -----------------------------
        // Step 4: Build bestABCD
        // -----------------------------
        // We try to use each index i as d.
        // Because d - c >= 2, the best valid (a, b, c) triple we can extend
        // must come from indices <= i - 2.
        //
        // candidate = bestABC[i - 2] - nums[i]
        //
        // Then bestABCD[i] is the best of:
        // - previous best quadruple ending at or before i - 1
        // - new quadruple that uses i as d
        for (int i = 0; i < n; i++)
        {
            long carry = i > 0 ? bestABCD[i - 1] : NEG_INF;
            long useIAsD = NEG_INF;

            if (i >= 2 && bestABC[i - 2] != NEG_INF)
            {
                useIAsD = bestABC[i - 2] - nums[i];
            }

            bestABCD[i] = Math.Max(carry, useIAsD);
        }

        // If the final state is still impossible, no protected quadruple exists.
        if (bestABCD[n - 1] == NEG_INF)
        {
            return -1;
        }

        return bestABCD[n - 1];
    }
}

// Demo code

var solution = new Solution();

// Example 1 as written in the first array from the statement.
// True maximum under the formal rules is 4.
int[] nums1 = { 8, 1, 7, 2, 9, 0, 6 };
Console.WriteLine(solution.MaximumScore(nums1)); // Expected by actual rules: 4

// Example 2 from the statement.
// n = 5, so no protected quadruple exists.
int[] nums2 = { 5, 4, 3, 2, 1 };
Console.WriteLine(solution.MaximumScore(nums2)); // Expected: -1

// The alternate array mentioned later in the statement.
// For (0,2,4,6): 8 - 7 + 9 - (-2) = 12
int[] nums3 = { 8, -5, 7, -4, 9, -3, -2 };
Console.WriteLine(solution.MaximumScore(nums3)); // Expected by actual rules: 12