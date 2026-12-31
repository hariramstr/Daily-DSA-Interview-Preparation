/*
Title: Maximum Bonus from Splitting a Sales Timeline

Problem Description:
You are given an integer array sales of length n, where sales[i] is the revenue earned on day i.
A company wants to split the timeline into exactly three non-empty contiguous phases:
an early phase, a middle phase, and a late phase.

If the split points are chosen so that the phases are:
- sales[0..i]
- sales[i+1..j]
- sales[j+1..n-1]

then the total bonus is defined as:

bonus = minSum(early phase) + maxSum(middle phase) + minSum(late phase)

Where:
- minSum(segment) = the minimum possible sum of any non-empty contiguous subarray fully inside that segment
- maxSum(segment) = the maximum possible sum of any non-empty contiguous subarray fully inside that segment

We must return the maximum bonus over all valid choices of i and j.

Important clarification:
This is NOT the same as taking the sum of the whole three phases.
For each phase, we are free to choose any non-empty contiguous subarray inside that phase
when computing its contribution.

Constraints:
- 3 <= n <= 200000
- -10^9 <= sales[i] <= 10^9
- 64-bit signed integers are required
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    High-level idea:
    We need to maximize:

        minSum(sales[0..i]) + maxSum(sales[i+1..j]) + minSum(sales[j+1..n-1])

    for all valid splits with:
    - early non-empty
    - middle non-empty
    - late non-empty

    So the middle segment must be some subarray [l..r] where:
    - l >= 1   (because early must contain at least one element before l)
    - r <= n-2 (because late must contain at least one element after r)

    Once we choose the middle segment boundaries [l..r], the best total is:

        bestPrefixMinBefore[l] + sum(sales[l..r]) as part of best max subarray ending/starting logic + bestSuffixMinAfter[r]

    But the middle contribution is not required to be the whole middle phase.
    It is the maximum subarray sum inside the middle phase.
    That means if the phase is [i+1..j], the middle contribution is the best subarray fully inside [i+1..j].

    A very useful reformulation:
    Let the chosen middle contributing subarray itself be [l..r].
    Then:
    - the early phase only needs to end somewhere before l, so the best possible early contribution is:
          minimum subarray sum anywhere in prefix [0..l-1]
    - the late phase only needs to start somewhere after r, so the best possible late contribution is:
          minimum subarray sum anywhere in suffix [r+1..n-1]

    Therefore the answer becomes:

        max over all 1 <= l <= r <= n-2:
            prefixBestMin[l-1] + sum(sales[l..r]) + suffixBestMin[r+1]

    where:
    - prefixBestMin[x] = minimum subarray sum anywhere in sales[0..x]
    - suffixBestMin[x] = minimum subarray sum anywhere in sales[x..n-1]

    So we need to maximize:
        leftValue[l] + subarraySum(l..r) + rightValue[r]

    where:
        leftValue[l] = prefixBestMin[l-1]
        rightValue[r] = suffixBestMin[r+1]

    Rearranging with prefix sums:
        subarraySum(l..r) = pref[r+1] - pref[l]

        total = leftValue[l] - pref[l] + pref[r+1] + rightValue[r]

    For each r, we want the best l <= r:
        max (leftValue[l] - pref[l])

    So we scan from left to right over possible r and maintain the best value of:
        prefixBestMin[l-1] - pref[l]

    This gives an O(n) solution.
    */
    public long MaximumBonus(int[] sales)
    {
        int n = sales.Length;
        long[] a = new long[n];
        for (int i = 0; i < n; i++)
        {
            a[i] = sales[i];
        }

        // ------------------------------------------------------------
        // STEP 1: Compute prefixBestMin
        // ------------------------------------------------------------
        // prefixBestMin[i] will store:
        //   the minimum subarray sum found anywhere inside sales[0..i]
        //
        // Why do we need this?
        // For the early phase, once the middle chosen subarray starts at l,
        // the early phase must lie completely in sales[0..l-1].
        // The best contribution from the early phase is therefore exactly:
        //   minimum subarray sum anywhere in that prefix.
        //
        // We can compute this using a "minimum Kadane" style DP:
        // - minEndingHere = minimum subarray sum that MUST end at current index
        // - prefixBestMin[i] = best (smallest) value seen so far
        //
        // Transition:
        //   minEndingHere = min(a[i], minEndingHere + a[i])
        //
        // This is the minimum-sum version of Kadane's algorithm.
        long[] prefixBestMin = new long[n];
        long minEndingHere = a[0];
        prefixBestMin[0] = a[0];

        for (int i = 1; i < n; i++)
        {
            minEndingHere = Math.Min(a[i], minEndingHere + a[i]);
            prefixBestMin[i] = Math.Min(prefixBestMin[i - 1], minEndingHere);
        }

        // ------------------------------------------------------------
        // STEP 2: Compute suffixBestMin
        // ------------------------------------------------------------
        // suffixBestMin[i] will store:
        //   the minimum subarray sum found anywhere inside sales[i..n-1]
        //
        // Why do we need this?
        // If the chosen middle contributing subarray ends at r,
        // then the late phase must lie completely in sales[r+1..n-1].
        // The best contribution from the late phase is:
        //   minimum subarray sum anywhere in that suffix.
        //
        // We compute this from right to left.
        // Let minStartingHere mean:
        //   minimum subarray sum that MUST start at current index.
        //
        // Transition from right to left:
        //   minStartingHere = min(a[i], a[i] + minStartingHere)
        //
        // Then suffixBestMin[i] is the best minimum seen in suffix i..n-1.
        long[] suffixBestMin = new long[n];
        long minStartingHere = a[n - 1];
        suffixBestMin[n - 1] = a[n - 1];

        for (int i = n - 2; i >= 0; i--)
        {
            minStartingHere = Math.Min(a[i], a[i] + minStartingHere);
            suffixBestMin[i] = Math.Min(suffixBestMin[i + 1], minStartingHere);
        }

        // ------------------------------------------------------------
        // STEP 3: Build prefix sums
        // ------------------------------------------------------------
        // pref[k] = sum of first k elements = a[0] + ... + a[k-1]
        //
        // Then any subarray sum a[l..r] can be computed as:
        //   pref[r+1] - pref[l]
        //
        // We use long because sums can be large.
        long[] pref = new long[n + 1];
        for (int i = 0; i < n; i++)
        {
            pref[i + 1] = pref[i] + a[i];
        }

        // ------------------------------------------------------------
        // STEP 4: Scan all possible right endpoints r of the chosen
        //         middle contributing subarray, while maintaining the
        //         best possible left endpoint l <= r.
        // ------------------------------------------------------------
        //
        // Valid middle contributing subarray [l..r] must satisfy:
        // - l >= 1   so early phase is non-empty
        // - r <= n-2 so late phase is non-empty
        //
        // For a fixed [l..r], total bonus can be written as:
        //
        //   prefixBestMin[l-1] + (pref[r+1] - pref[l]) + suffixBestMin[r+1]
        //
        // Rearranged:
        //
        //   (prefixBestMin[l-1] - pref[l]) + pref[r+1] + suffixBestMin[r+1]
        //
        // For each r, the only part depending on l is:
        //
        //   prefixBestMin[l-1] - pref[l]
        //
        // So as we move r from left to right, we maintain:
        //
        //   bestLeft = max over valid l <= current r of (prefixBestMin[l-1] - pref[l])
        //
        // Then:
        //
        //   best answer for this r = bestLeft + pref[r+1] + suffixBestMin[r+1]
        //
        // Data structure choice:
        // We only need a single running maximum "bestLeft", so no fancy structure
        // is needed. This keeps the solution linear and memory-efficient.
        long answer = long.MinValue;

        // Initialize with l = 1, because that is the smallest valid start
        // for the middle contributing subarray.
        long bestLeft = prefixBestMin[0] - pref[1];

        for (int r = 1; r <= n - 2; r++)
        {
            // Before evaluating this r, ensure bestLeft includes l = r as a candidate.
            // For r = 1, bestLeft already contains l = 1.
            // For larger r, we add the new candidate l = r.
            if (r > 1)
            {
                long candidateLeft = prefixBestMin[r - 1] - pref[r];
                if (candidateLeft > bestLeft)
                {
                    bestLeft = candidateLeft;
                }
            }

            long current = bestLeft + pref[r + 1] + suffixBestMin[r + 1];
            if (current > answer)
            {
                answer = current;
            }
        }

        return answer;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

int[] sales1 = { 3, -4, 2, 5, -1, -6, 4 };
long result1 = solution.MaximumBonus(sales1);
Console.WriteLine(result1);

int[] sales2 = { -2, -1, 8, -3, 4, -5, 6 };
long result2 = solution.MaximumBonus(sales2);
Console.WriteLine(result2);

// Additional quick sanity checks
int[] sales3 = { 1, 2, 3 };
Console.WriteLine(solution.MaximumBonus(sales3));

int[] sales4 = { -1, -2, -3 };
Console.WriteLine(solution.MaximumBonus(sales4));