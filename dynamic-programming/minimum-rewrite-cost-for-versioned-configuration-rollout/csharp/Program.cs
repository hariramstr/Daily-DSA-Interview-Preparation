/*
Minimum Rewrite Cost for Versioned Configuration Rollout

Problem Description:
A deployment platform stores a target configuration string `target` of length `n`, where each character represents a required setting for one service in rollout order. You must construct `target` from left to right using a catalog of reusable configuration templates. Each template is a lowercase string `templates[i]` with an associated non-negative cost `cost[i]`.

You may apply a template starting at any position `p` if it covers a contiguous block of `target` beginning at `p`. However, the platform allows controlled rewrites: for each use of a template, you may change up to `k` characters inside that template so that it matches the corresponding substring of `target`. If a template of length `L` is applied at position `p`, then it consumes `target[p ... p+L-1]`, and the rewrite cost for this use is:

cost[i] + penalty * (number of changed characters).

Your task is to compute the minimum total cost needed to build the entire `target`. If it is impossible, return -1.

Two applications may not overlap, and every character of `target` must be covered by exactly one applied template. A template may be reused any number of times.

Constraints:
- 1 <= n <= 10^4
- 1 <= templates.length <= 500
- 1 <= templates[i].length <= 100
- target and every template consist only of lowercase English letters
- 0 <= cost[i] <= 10^6
- 0 <= k <= 100
- 0 <= penalty <= 10^6
- Sum of all template lengths does not exceed 2 * 10^4

Example 1:
Input:
 target = "abcaab"
 templates = ["abc", "aab", "aca", "bb"]
 cost = [4, 3, 2, 10]
 k = 1
 penalty = 5
Output:
 7

Example 2:
Input:
 target = "aaaa"
 templates = ["ab", "ba", "bbb"]
 cost = [1, 1, 4]
 k = 1
 penalty = 2
Output:
 6
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    Let:
    - n = target.Length
    - m = number of templates
    - totalLen = sum of all template lengths

    We process each template independently.
    For a template of length L, we slide it over every valid start position in target,
    and for each position we compare L characters to count mismatches.

    So the total work is:
        sum over templates of O((n - L + 1) * L)
    which is bounded by:
        O(n * totalLen)

    Since totalLen <= 2 * 10^4 and n <= 10^4, this is efficient enough in practice.

    The DP itself is O(number of valid transitions), which is already included in the scan above.

    Space Complexity:
    - O(n) for the DP array
    - O(1) extra per template scan
    Total: O(n)
    */
    public long MinimumRewriteCost(string target, string[] templates, int[] cost, int k, int penalty)
    {
        int n = target.Length;

        // We use a very large number to represent "unreachable".
        // long is required because costs can accumulate and exceed int range.
        long inf = long.MaxValue / 4;

        // dp[i] = minimum cost to build the prefix target[0..i-1]
        // In other words:
        // - dp[0] means "we have built nothing yet", so cost is 0.
        // - dp[n] will be the answer if reachable.
        long[] dp = new long[n + 1];
        Array.Fill(dp, inf);
        dp[0] = 0;

        // We iterate over every possible starting position from left to right.
        // This is the natural order for prefix dynamic programming:
        // if we know the best cost to build the first 'start' characters,
        // then we can try placing any template beginning exactly at 'start'.
        for (int start = 0; start < n; start++)
        {
            // If this prefix cannot be formed, there is nothing to extend from here.
            if (dp[start] == inf)
                continue;

            // Try every template at this start position.
            for (int t = 0; t < templates.Length; t++)
            {
                string template = templates[t];
                int len = template.Length;

                // A template can only be applied if it fully fits inside target.
                if (start + len > n)
                    continue;

                // Count how many characters differ between:
                // template[0..len-1]
                // and
                // target[start..start+len-1]
                //
                // This mismatch count tells us how many rewrites are needed.
                // If mismatches > k, this application is not allowed.
                int mismatches = 0;

                // Character-by-character comparison.
                // Because each template length is at most 100, this direct scan is simple,
                // easy to understand, and fast enough under the given constraints.
                for (int j = 0; j < len; j++)
                {
                    if (template[j] != target[start + j])
                    {
                        mismatches++;

                        // Important optimization:
                        // As soon as mismatches exceed k, this template cannot be used here.
                        // We can stop early instead of checking the remaining characters.
                        if (mismatches > k)
                            break;
                    }
                }

                // If too many rewrites are needed, skip this transition.
                if (mismatches > k)
                    continue;

                // Compute the cost of using this template here:
                // base template cost + penalty per rewritten character.
                long useCost = (long)cost[t] + (long)penalty * mismatches;

                // This template covers exactly 'len' characters,
                // so it moves us from prefix length 'start' to 'start + len'.
                int next = start + len;

                // Standard DP relaxation:
                // If using this template gives a cheaper way to build the first 'next' characters,
                // update dp[next].
                long candidate = dp[start] + useCost;
                if (candidate < dp[next])
                    dp[next] = candidate;
            }
        }

        return dp[n] == inf ? -1 : dp[n];
    }
}

// Demo code

var solution = new Solution();

// Example 1
string target1 = "abcaab";
string[] templates1 = { "abc", "aab", "aca", "bb" };
int[] cost1 = { 4, 3, 2, 10 };
int k1 = 1;
int penalty1 = 5;
Console.WriteLine(solution.MinimumRewriteCost(target1, templates1, cost1, k1, penalty1)); // Expected: 7

// Example 2
string target2 = "aaaa";
string[] templates2 = { "ab", "ba", "bbb" };
int[] cost2 = { 1, 1, 4 };
int k2 = 1;
int penalty2 = 2;
Console.WriteLine(solution.MinimumRewriteCost(target2, templates2, cost2, k2, penalty2)); // Expected: 6

// Additional quick sanity check: impossible case
string target3 = "abc";
string[] templates3 = { "aa", "bb" };
int[] cost3 = { 1, 1 };
int k3 = 0;
int penalty3 = 10;
Console.WriteLine(solution.MinimumRewriteCost(target3, templates3, cost3, k3, penalty3)); // Expected: -1