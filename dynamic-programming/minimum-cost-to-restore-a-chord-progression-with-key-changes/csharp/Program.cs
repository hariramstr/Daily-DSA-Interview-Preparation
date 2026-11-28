/*
Minimum Cost to Restore a Chord Progression with Key Changes

Problem Description:
A music editing tool stores a song as a sequence of measures. For each measure i, the tool knows
the chord root value roots[i] (an integer from 0 to 11 representing the 12 semitones) and a style
label styles[i] (a lowercase letter). During recovery, you must partition the song into contiguous
sections. Each section is assigned a musical key k from 0 to 11.

If measures l..r are assigned to key k, the restoration cost of that section is:
1) the sum over i in [l, r] of circularDistance(roots[i], k), where circularDistance(a, b) is the
   minimum number of semitone steps between a and b on a 12-note circle, and
2) a style inconsistency penalty P for every adjacent pair of measures inside the section whose
   style labels are different.

In addition, every time two consecutive sections use different keys, you pay a key-change penalty S.

Your task is to compute the minimum total restoration cost for the entire song.

Formally, choose a partition of the array into one or more contiguous sections, and choose one key
for each section, minimizing the sum of all section costs plus S for each boundary where the key
changes between neighboring sections.

Constraints:
- 1 <= n <= 2000
- roots.length == n
- styles.length == n
- 0 <= roots[i] <= 11
- styles[i] is a lowercase English letter
- 0 <= P <= 10^6
- 0 <= S <= 10^6

Important note about the examples:
The numeric explanations in the prompt are inconsistent with the stated rules.
This solution implements the formal problem statement exactly:
- Every section pays root-distance cost to its chosen key.
- Every adjacent style change fully inside a section pays P.
- Between consecutive sections, pay S only if the two section keys are different.
- If two consecutive sections use the same key, that boundary costs 0.

The algorithm below is designed from the formal definition, not from the inconsistent prose examples.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Precomputing prefix root costs for all 12 keys: O(12 * n)
    - Dynamic programming:
      For each ending position i (n choices),
      for each possible previous cut j (up to n choices),
      for each current key k (12 choices),
      we do O(1) work using a maintained minimum over previous keys.
      Total: O(n^2 * 12)
    - With n <= 2000, this is practical.

    Space Complexity:
    - Prefix root cost table: O(12 * (n + 1))
    - Prefix style-change count: O(n + 1)
    - DP table: O(n * 12)
    - Total: O(n * 12), which is effectively O(n)
    */
    public long MinimumCost(int[] roots, string styles, int P, int S)
    {
        int n = roots.Length;

        // We use long everywhere for safety.
        // Even though the constraints fit in int in many cases, the total cost can be large:
        // up to roughly n * 6 + n * P + n * S, which can exceed 32-bit integer range.
        long penaltyStyle = P;
        long penaltySwitch = S;

        // ------------------------------------------------------------
        // STEP 1: Precompute root-distance prefix sums for every key.
        // ------------------------------------------------------------
        //
        // Why do this?
        // For any section [l..r] and any chosen key k, we need:
        //   sum_{i=l..r} circularDistance(roots[i], k)
        //
        // If we precompute prefix sums:
        //   rootPrefix[k][x] = total distance from positions [0..x-1] to key k
        //
        // then section root cost becomes:
        //   rootPrefix[k][r+1] - rootPrefix[k][l]
        //
        // This turns a potentially O(length of section) computation into O(1),
        // which is essential because we will evaluate many possible sections.
        long[,] rootPrefix = new long[12, n + 1];

        for (int k = 0; k < 12; k++)
        {
            for (int i = 0; i < n; i++)
            {
                int d = CircularDistance(roots[i], k);
                rootPrefix[k, i + 1] = rootPrefix[k, i] + d;
            }
        }

        // -------------------------------------------------------------------
        // STEP 2: Precompute prefix counts of adjacent style changes.
        // -------------------------------------------------------------------
        //
        // For a section [l..r], the style inconsistency penalty is:
        //   P * (number of indices t with l <= t < r and styles[t] != styles[t+1])
        //
        // So we build:
        //   styleChangePrefix[x] = number of style changes among adjacent pairs
        //                          fully inside positions [0..x-1]
        //
        // More concretely:
        //   styleChangePrefix[i+1] stores the number of changes among pairs
        //   (0,1), (1,2), ..., (i-1,i)
        //
        // Then for section [l..r], the number of internal adjacent style changes is:
        //   styleChangePrefix[r+1] - styleChangePrefix[l+1]
        //
        // Why this formula?
        // Internal pairs are:
        //   (l,l+1), (l+1,l+2), ..., (r-1,r)
        // which correspond exactly to pair-end indices from l+1 through r.
        long[] styleChangePrefix = new long[n + 1];
        styleChangePrefix[0] = 0;
        if (n >= 1)
        {
            styleChangePrefix[1] = 0;
        }

        for (int i = 1; i < n; i++)
        {
            styleChangePrefix[i + 1] = styleChangePrefix[i] + (styles[i - 1] != styles[i] ? 1 : 0);
        }

        // ------------------------------------------------------------
        // STEP 3: Dynamic programming definition.
        // ------------------------------------------------------------
        //
        // dp[i, k] = minimum total cost to cover measures [0..i]
        //            such that the LAST section ends at i
        //            and the key of the LAST section is exactly k.
        //
        // Why track the last key?
        // Because when we append a new section after some previous prefix,
        // the boundary cost depends on whether the previous last key equals
        // the new section key. So the last key is part of the state.
        //
        // Transition idea:
        // Suppose the last section is [j..i] with key k.
        //
        // Then its section cost is:
        //   rootCost(j..i, k) + stylePenalty(j..i)
        //
        // If j == 0:
        //   there is no previous section, so total is just that section cost.
        //
        // If j > 0:
        //   we need the best way to cover [0..j-1] ending with some previous key pk,
        //   then add:
        //     + sectionCost(j..i,k)
        //     + (pk == k ? 0 : S)
        //
        // So:
        //   dp[i,k] = min over j in [0..i] of
        //             sectionCost(j..i,k) + bestPrefixCostEndingAt(j-1, transitioning to k)
        //
        // A naive implementation would also loop over previous keys pk every time,
        // causing O(n^2 * 12 * 12). That is still not huge, but we can do better:
        //
        // For a fixed j and current key k:
        //   min_pk (dp[j-1,pk] + (pk == k ? 0 : S))
        // = min( dp[j-1,k], min_pk dp[j-1,pk] + S )
        //
        // If we know:
        //   bestAny[j-1] = min_pk dp[j-1,pk]
        // then transition cost becomes:
        //   min(dp[j-1,k], bestAny[j-1] + S)
        //
        // This reduces the transition to O(1) per (j,k).
        long[,] dp = new long[n, 12];
        long[] bestAny = new long[n];

        long INF = long.MaxValue / 4;

        for (int i = 0; i < n; i++)
        {
            for (int k = 0; k < 12; k++)
            {
                dp[i, k] = INF;
            }
        }

        // ------------------------------------------------------------
        // STEP 4: Fill the DP table from left to right.
        // ------------------------------------------------------------
        for (int i = 0; i < n; i++)
        {
            // We are computing all states dp[i, k]:
            // "best cost for prefix ending at i, with last key = k".
            for (int k = 0; k < 12; k++)
            {
                long answerForThisState = INF;

                // Try every possible starting point j of the last section [j..i].
                for (int j = 0; j <= i; j++)
                {
                    // Compute the cost of making [j..i] one section with key k.

                    // Root-distance contribution for this section.
                    long rootCost = rootPrefix[k, i + 1] - rootPrefix[k, j];

                    // Number of internal adjacent style changes in [j..i].
                    // If j == i, this naturally becomes 0 because there are no adjacent pairs.
                    long styleChangesInside = styleChangePrefix[i + 1] - styleChangePrefix[j + 1];
                    long styleCost = styleChangesInside * penaltyStyle;

                    long sectionCost = rootCost + styleCost;

                    long totalCost;

                    if (j == 0)
                    {
                        // This section covers the entire prefix [0..i].
                        // There is no previous section, so no boundary penalty.
                        totalCost = sectionCost;
                    }
                    else
                    {
                        // We append section [j..i] after an optimal cover of [0..j-1].
                        //
                        // Transition cost:
                        // - If previous last key is also k, boundary penalty is 0.
                        // - Otherwise boundary penalty is S.
                        //
                        // Using the precomputed bestAny[j-1], we can write:
                        //   best previous cost to transition into key k =
                        //   min(dp[j-1,k], bestAny[j-1] + S)
                        long bestPreviousTransition = Math.Min(dp[j - 1, k], bestAny[j - 1] + penaltySwitch);
                        totalCost = bestPreviousTransition + sectionCost;
                    }

                    if (totalCost < answerForThisState)
                    {
                        answerForThisState = totalCost;
                    }
                }

                dp[i, k] = answerForThisState;
            }

            // After computing all 12 keys for position i,
            // store the best cost regardless of the last key.
            long best = dp[i, 0];
            for (int k = 1; k < 12; k++)
            {
                if (dp[i, k] < best)
                {
                    best = dp[i, k];
                }
            }
            bestAny[i] = best;
        }

        // The answer is the best cost for the full array [0..n-1], regardless of final key.
        return bestAny[n - 1];
    }

    // Helper method for circular distance on a 12-note circle.
    // Example:
    // - distance(0, 11) = 1
    // - distance(2, 7) = min(5, 7) = 5
    private int CircularDistance(int a, int b)
    {
        int diff = Math.Abs(a - b);
        return Math.Min(diff, 12 - diff);
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Sample 1 from the prompt.
// Note: the prompt's explanation is inconsistent, but we still run the formal problem.
int[] roots1 = { 0, 2, 1, 7 };
string styles1 = "aabb";
int P1 = 4;
int S1 = 3;
long result1 = solution.MinimumCost(roots1, styles1, P1, S1);
Console.WriteLine(result1);

// Sample 2 from the prompt.
// Again, we trust the formal statement and compute the true minimum under those rules.
int[] roots2 = { 11, 0, 1, 2 };
string styles2 = "abca";
int P2 = 2;
int S2 = 10;
long result2 = solution.MinimumCost(roots2, styles2, P2, S2);
Console.WriteLine(result2);

// Additional small sanity checks.
int[] roots3 = { 0 };
string styles3 = "a";
int P3 = 100;
int S3 = 100;
long result3 = solution.MinimumCost(roots3, styles3, P3, S3);
Console.WriteLine(result3);

int[] roots4 = { 0, 11 };
string styles4 = "ab";
int P4 = 5;
int S4 = 1;
long result4 = solution.MinimumCost(roots4, styles4, P4, S4);
Console.WriteLine(result4);