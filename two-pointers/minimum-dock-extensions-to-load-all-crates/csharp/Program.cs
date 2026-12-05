/*
Title: Minimum Dock Extensions to Load All Crates

Problem Description:
A shipping company has crates lined up in a fixed order, represented by an integer array weights,
where weights[i] is the weight of the i-th crate. A loading dock can load crates only from the left
end or the right end of the line. In one loading operation, the team chooses exactly one crate from
either end. The dock must maintain a nondecreasing sequence of loaded weights over time: if the
previously loaded crate had weight x, then the next loaded crate must have weight at least x.

Before loading begins, the company may perform dock extensions. One dock extension allows the team
to permanently skip exactly one crate from either end when that crate becomes exposed. A skipped
crate is removed from the line and is not loaded. The goal is to remove as few crates as possible
so that all remaining crates can be loaded, one by one from either end, while keeping the loaded
sequence nondecreasing.

This is not the same as deleting arbitrary elements from the middle at any time: at every step,
you may only interact with the current leftmost or rightmost remaining crate. An optimal strategy
may alternate between loading from the left and right, and may also choose to skip some exposed crates.

Return the minimum number of dock extensions required.

Constraints:
- 1 <= weights.length <= 200000
- 1 <= weights[i] <= 1000000000
- You must design an algorithm efficient enough for large inputs.

Key Insight:
Keeping as many crates as possible is equivalent to finding the longest sequence of crates that can
be loaded from the two ends while preserving their original relative order and also being nondecreasing.

A crucial structural fact is:
Any sequence obtainable by repeatedly taking from the left or right end corresponds exactly to:
- taking some prefix part in left-to-right order, and
- taking some suffix part in right-to-left order,
with no overlap.

So the kept sequence has the form:
weights[0], weights[1], ..., weights[i]   followed by   weights[n-1], weights[n-2], ..., weights[j]
for some i < j,
and this whole concatenated sequence must be nondecreasing.

Therefore:
1. The kept prefix itself must be nondecreasing.
2. The kept suffix, when read from right to left, must be nondecreasing.
   Equivalently, in the original array direction, that suffix must be nonincreasing.
3. Every value in the chosen suffix part must be >= the last value of the chosen prefix part,
   because the suffix part is loaded after the prefix part.

We maximize kept length = prefixLength + suffixLength, then answer = n - keptLength.

This can be solved in O(n) using:
- pref[i]: whether weights[0..i] is nondecreasing
- suf[i]: whether weights[i..n-1] is nonincreasing
- a two-pointer scan to combine the best prefix with the largest possible suffix
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    Explanation of the approach in beginner-friendly terms:

    We want to remove as few crates as possible.

    Instead of directly thinking about "which crates do we skip?",
    it is easier to think about "which crates do we keep and load?"

    Because we can only interact with the current leftmost or rightmost crate,
    every loaded sequence must come from:
    - some number of crates taken from the left side first/throughout, in normal order
    - and some number of crates taken from the right side, in reverse order
    These two chosen parts cannot overlap.

    So the final loaded sequence always looks like:
        left part (from index 0 upward)
        then
        right part (from index n-1 downward)

    For this whole loaded sequence to be nondecreasing:
    - the left part must already be nondecreasing
    - the right part, when loaded from right to left, must be nondecreasing
      which means in the original array direction it must be nonincreasing
    - and the first crate loaded from the right part must be at least as large as
      the last crate loaded from the left part

    We precompute:
    - prefGood[i] = true if weights[0..i] is nondecreasing
    - sufGood[i] = true if weights[i..n-1] is nonincreasing

    Then we try every valid prefix ending position i, and find the earliest suffix start j > i
    such that:
    - weights[i] <= weights[n-1], weights[n-2], ... loaded order condition is satisfied
      which reduces to weights[i] <= weights[n-1? no]
      More precisely, since the suffix loaded order is weights[n-1], weights[n-2], ..., weights[j],
      the first loaded suffix element is weights[n-1], and because that suffix sequence is nondecreasing,
      its minimum loaded value is actually the first one, weights[n-1].
      Therefore we need weights[i] <= weights[n-1] for the boundary if suffix is non-empty.
      But to combine efficiently with suffix starts, we can characterize valid suffixes by start j
      and note that sufGood[j] guarantees:
          weights[n-1] <= weights[n-2] <= ... <= weights[j]
      So the first loaded suffix element is weights[n-1], and the boundary condition is:
          weights[i] <= weights[n-1]
      This is independent of j among valid suffixes.
      
    However, there is an even simpler and fully correct way:
    We scan from the right to find all valid suffix starts. Since any valid suffix start j means
    weights[j..n-1] is nonincreasing, the loaded order from that suffix is nondecreasing.
    The suffix length is n - j.
    To concatenate after a prefix ending at i, we need the first loaded suffix crate, which is
    weights[n-1], to be >= last prefix crate weights[i].
    If that holds, then the whole concatenation is valid because the suffix loaded sequence is
    already nondecreasing.

    Therefore:
    - If we choose a non-empty suffix, it must satisfy sufGood[j] and weights[n-1] >= lastPrefixValue.
    - To maximize kept crates, once the boundary condition holds, we want the earliest such j
      with sufGood[j] and j > i.

    Since the boundary depends only on weights[n-1], there are only two cases:
    - If weights[i] <= weights[n-1], we can append the longest valid suffix that starts after i.
    - Otherwise, we cannot append any non-empty suffix after that prefix.

    We also consider:
    - keeping only a prefix
    - keeping only a suffix
    - keeping nothing is never useful because at least one crate can always be loaded

    This gives a linear-time solution.
    */
    public int MinimumDockExtensions(int[] weights)
    {
        int n = weights.Length;

        // If there is only one crate, we can always load it directly.
        // No skip is needed.
        if (n == 1)
            return 0;

        // ------------------------------------------------------------
        // STEP 1: Build prefGood
        // ------------------------------------------------------------
        // prefGood[i] tells us whether the prefix weights[0..i] is nondecreasing.
        //
        // Why do we need this?
        // If we decide to keep crates from the left side up to index i,
        // then those crates will be loaded in the order:
        // weights[0], weights[1], ..., weights[i]
        //
        // That order must itself be nondecreasing, otherwise that prefix
        // cannot be loaded without violating the rule.
        bool[] prefGood = new bool[n];
        prefGood[0] = true;

        for (int i = 1; i < n; i++)
        {
            // The prefix up to i is good if:
            // 1. the prefix up to i-1 was already good
            // 2. the new element does not decrease the sequence
            prefGood[i] = prefGood[i - 1] && weights[i - 1] <= weights[i];
        }

        // ------------------------------------------------------------
        // STEP 2: Build sufGood
        // ------------------------------------------------------------
        // sufGood[i] tells us whether the suffix weights[i..n-1] is nonincreasing
        // in the original array direction.
        //
        // Why nonincreasing?
        // Because if we load that suffix from the RIGHT end, the loading order becomes:
        // weights[n-1], weights[n-2], ..., weights[i]
        //
        // For that loaded order to be nondecreasing, the original suffix must satisfy:
        // weights[i] >= weights[i+1] >= ... >= weights[n-1]
        //
        // That is exactly "nonincreasing" from left to right.
        bool[] sufGood = new bool[n];
        sufGood[n - 1] = true;

        for (int i = n - 2; i >= 0; i--)
        {
            // The suffix starting at i is good if:
            // 1. the suffix starting at i+1 was already good
            // 2. weights[i] >= weights[i+1], so the original direction is nonincreasing
            sufGood[i] = sufGood[i + 1] && weights[i] >= weights[i + 1];
        }

        // ------------------------------------------------------------
        // STEP 3: Precompute nextGoodSuffixStart
        // ------------------------------------------------------------
        // nextGoodSuffixStart[pos] = the smallest index j >= pos such that sufGood[j] is true,
        // or n if no such index exists.
        //
        // Why do we need this?
        // When we choose a prefix ending at i, any suffix we append must start at some j > i
        // so that prefix and suffix do not overlap.
        //
        // Among all valid suffix starts after i, we want the earliest one,
        // because that gives the longest suffix length (n - j).
        int[] nextGoodSuffixStart = new int[n + 1];
        nextGoodSuffixStart[n] = n;

        for (int i = n - 1; i >= 0; i--)
        {
            if (sufGood[i])
                nextGoodSuffixStart[i] = i;
            else
                nextGoodSuffixStart[i] = nextGoodSuffixStart[i + 1];
        }

        // ------------------------------------------------------------
        // STEP 4: Try all possibilities and maximize kept crates
        // ------------------------------------------------------------
        int bestKept = 0;

        // Case A: Keep only a suffix.
        //
        // If suffix starts at j and sufGood[j] is true, then we can load:
        // weights[n-1], weights[n-2], ..., weights[j]
        // which is valid.
        //
        // To maximize kept crates, we want the earliest valid suffix start.
        int onlySuffixStart = nextGoodSuffixStart[0];
        if (onlySuffixStart < n)
        {
            bestKept = Math.Max(bestKept, n - onlySuffixStart);
        }

        // Case B: Keep only a prefix.
        //
        // Any prefix ending at i with prefGood[i] true is valid by itself.
        for (int i = 0; i < n; i++)
        {
            if (prefGood[i])
            {
                bestKept = Math.Max(bestKept, i + 1);
            }
            else
            {
                // Once a prefix stops being nondecreasing, any longer prefix also fails.
                break;
            }
        }

        // Case C: Keep a prefix and then a suffix.
        //
        // Prefix: weights[0..i]
        // Suffix: weights[j..n-1], loaded from the right
        //
        // Conditions:
        // 1. prefGood[i] must be true
        // 2. j > i (no overlap)
        // 3. sufGood[j] must be true
        // 4. Boundary condition:
        //    the next loaded crate after the prefix is the rightmost crate weights[n-1]
        //    so we need weights[i] <= weights[n-1]
        //
        // If that boundary condition holds, then any valid suffix start j > i works,
        // and we choose the earliest such j to maximize kept length.
        for (int i = 0; i < n; i++)
        {
            // If this prefix is not nondecreasing, we cannot use it.
            if (!prefGood[i])
                break;

            // The first crate loaded from any non-empty suffix is always the current rightmost
            // crate of the original remaining suffix, which is weights[n-1].
            //
            // Therefore, to append any non-empty suffix after this prefix,
            // the last prefix value must be <= weights[n-1].
            if (weights[i] <= weights[n - 1])
            {
                int j = nextGoodSuffixStart[i + 1];

                // j == n means there is no valid non-empty suffix starting after i.
                if (j < n)
                {
                    int kept = (i + 1) + (n - j);
                    bestKept = Math.Max(bestKept, kept);
                }
            }
        }

        // The minimum number of skips is:
        // total crates - maximum crates we can keep and load
        return n - bestKept;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

int[] weights1 = { 4, 1, 2, 3 };
int result1 = solution.MinimumDockExtensions(weights1);
Console.WriteLine(result1); // Expected: 1

int[] weights2 = { 2, 5, 3, 6, 7 };
int result2 = solution.MinimumDockExtensions(weights2);
Console.WriteLine(result2); // Expected: 1

// Additional quick checks
int[] weights3 = { 1, 2, 3, 4 };
Console.WriteLine(solution.MinimumDockExtensions(weights3)); // Expected: 0

int[] weights4 = { 4, 3, 2, 1 };
Console.WriteLine(solution.MinimumDockExtensions(weights4)); // Expected: 0 (load all from right)

int[] weights5 = { 3, 1, 2 };
Console.WriteLine(solution.MinimumDockExtensions(weights5)); // Expected: 1