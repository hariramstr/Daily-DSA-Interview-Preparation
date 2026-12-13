/*
Title: Minimum Cost to Decode a Layered Access Badge

Problem Description:
A security team stores an access badge as a string s of length n, where each character is an uppercase letter.
The badge was generated in multiple encoding layers. To recover the original badge, you must remove the entire
string using a sequence of decoding operations.

In one operation, you may choose any contiguous substring s[l..r] that is a palindrome and remove it.
The cost of removing that substring is equal to the number of distinct characters inside that palindrome.
After removal, the remaining parts of the string are concatenated, and you may continue decoding the shorter string.

Return the minimum total cost required to remove the entire string.

Important insight:
Even if two equal letters are far apart now, we may delete the characters between them first.
After that, those equal letters can become adjacent inside a later palindrome removal.
So the dynamic programming must allow "remove the middle first, then merge matching ends later".

Constraints:
- 1 <= n <= 300
- s[i] is an uppercase English letter
- Time complexity near O(n^3) or O(n^3 * alphabet) is expected
- Memory complexity should be polynomial in n

Examples:
1) s = "ABCA"
   Output = 3
   One optimal strategy:
   - Remove "B" with cost 1 => "ACA"
   - Remove "ACA" with cost 2 (A and C)
   Total = 3

2) s = "AABBA"
   Output = 2
   One optimal strategy:
   - Remove "BB" with cost 1 => "AAA"
   - Remove "AAA" with cost 1
   Total = 2
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(26 * n^3)
      Explanation:
      We compute DP over all substring lengths.
      For each substring [l..r], we may try every split point k between l and r.
      We do this for each possible target outer character c in 'A'..'Z'.
      Since 26 is a constant, this is effectively O(n^3).

    Space Complexity:
    - O(26 * n^2)
      We store dp[c, l, r]:
      minimum cost to completely remove substring s[l..r] under the condition that
      the final removal operation for this substring is a palindrome whose first and last
      characters are the chosen character c.
    */

    public int MinimumCost(string s)
    {
        int n = s.Length;

        // Edge case: if the string is empty, cost is 0.
        // The problem guarantees n >= 1, but this makes the method more robust.
        if (n == 0)
            return 0;

        // We map letters 'A'..'Z' to indices 0..25.
        const int Alphabet = 26;

        // A large number used as "infinity" for minimization.
        // We choose a value safely larger than any possible answer.
        // Maximum answer is at most n if we remove one character at a time, each costing 1.
        int INF = 1_000_000_000;

        // dp[c, l, r] means:
        // Minimum cost to remove the entire substring s[l..r],
        // with the extra condition that the LAST operation used to remove what remains
        // is a palindrome whose outer character is letter c.
        //
        // Why do we need this state?
        // Because the cost of a palindrome depends on how many distinct letters are inside it.
        // If the final palindrome has outer character c, then:
        // - if we add another block whose final palindrome also uses c, we can merge without
        //   increasing the distinct-letter count for that final operation;
        // - if we add a block whose final palindrome uses a different character d, then the
        //   final palindrome now contains one more distinct letter.
        //
        // This is the key trick that lets us model "remove middle first, then merge ends later".
        int[,,] dp = new int[Alphabet, n, n];

        // Initialize all states to INF.
        for (int c = 0; c < Alphabet; c++)
        {
            for (int l = 0; l < n; l++)
            {
                for (int r = 0; r < n; r++)
                {
                    dp[c, l, r] = INF;
                }
            }
        }

        // Base case: substrings of length 1.
        // A single character is always a palindrome.
        // If the character is exactly c, then removing it as the final palindrome with outer char c costs 1
        // because that palindrome contains exactly one distinct character.
        //
        // For all other c values, that state is impossible and remains INF.
        for (int i = 0; i < n; i++)
        {
            int ch = s[i] - 'A';
            dp[ch, i, i] = 1;
        }

        // Process substrings in increasing length order.
        // This is necessary because transitions for a larger substring [l..r]
        // depend on smaller substrings inside it.
        for (int len = 2; len <= n; len++)
        {
            for (int l = 0; l + len - 1 < n; l++)
            {
                int r = l + len - 1;

                // We compute dp[c, l, r] for every possible outer/final character c.
                for (int c = 0; c < Alphabet; c++)
                {
                    int best = INF;

                    // First transition type:
                    // Split the substring into two consecutive parts:
                    // [l..k] and [k+1..r]
                    //
                    // Suppose the final removal of the WHOLE substring [l..r]
                    // has outer character c.
                    //
                    // Then one valid strategy is:
                    // 1) completely remove [l..k] in any way
                    // 2) remove [k+1..r] in such a way that its final palindrome has outer char c
                    // 3) conceptually, the final palindrome of the right part is the one that survives
                    //    as the final removal of the whole interval
                    //
                    // But to allow the left part to contribute letters into that final palindrome,
                    // we need a more symmetric merge:
                    //
                    // If [l..k] ends with final outer char d and [k+1..r] ends with final outer char c,
                    // then when we combine them:
                    // - if d == c, no new distinct letter is added to the final palindrome
                    // - if d != c, then the final palindrome contains one extra distinct letter d
                    //
                    // Therefore:
                    // dp[c, l, r] = min over splits k and letters d of
                    //      dp[d, l, k] + dp[c, k+1, r] - (d == c ? 1 : 0)
                    //
                    // Why subtract 1 when d == c?
                    // Because both subproblems counted a final palindrome containing character c.
                    // When these two are merged into one larger final palindrome with the same outer character,
                    // that distinct character should only be counted once in the final operation.
                    //
                    // More generally, this DP is tracking the number of distinct letters in the final merged palindrome.
                    // Matching final-character labels can be merged "for free" with respect to distinct count.
                    for (int k = l; k < r; k++)
                    {
                        for (int d = 0; d < Alphabet; d++)
                        {
                            int left = dp[d, l, k];
                            int right = dp[c, k + 1, r];

                            if (left == INF || right == INF)
                                continue;

                            int candidate = left + right - (d == c ? 1 : 0);

                            if (candidate < best)
                                best = candidate;
                        }
                    }

                    // Second transition type:
                    // If the actual characters at both ends are equal to c,
                    // then after removing the middle [l+1..r-1] first,
                    // the two end characters become adjacent and can be part of the same final palindrome
                    // with outer character c, without increasing the distinct-letter count.
                    //
                    // So if s[l] == c and s[r] == c, then:
                    // dp[c, l, r] can be at most dp[c, l+1, r-1]
                    //
                    // Why is this valid?
                    // Because whatever final palindrome removes the middle interval with outer char c
                    // can be extended by the matching c characters at both ends.
                    // Adding the same outer character c does not introduce a new distinct letter.
                    //
                    // This transition is exactly what enables strategies like:
                    // remove the middle first, then merge distant equal letters later.
                    if (s[l] - 'A' == c && s[r] - 'A' == c)
                    {
                        if (len == 2)
                        {
                            // Substring is exactly "cc".
                            // It is a palindrome with one distinct character, so cost is 1.
                            best = Math.Min(best, 1);
                        }
                        else
                        {
                            best = Math.Min(best, dp[c, l + 1, r - 1]);
                        }
                    }

                    dp[c, l, r] = best;
                }
            }
        }

        // The answer for the whole string is the minimum over all possible final outer characters.
        int answer = INF;
        for (int c = 0; c < Alphabet; c++)
        {
            answer = Math.Min(answer, dp[c, 0, n - 1]);
        }

        return answer;
    }
}

// Demo code requested by the problem statement.
// We create sample inputs, call the solution, and print the results.

var solution = new Solution();

string s1 = "ABCA";
int result1 = solution.MinimumCost(s1);
Console.WriteLine($"Input: {s1}");
Console.WriteLine($"Minimum total cost: {result1}");
Console.WriteLine("Expected: 3");
Console.WriteLine();

string s2 = "AABBA";
int result2 = solution.MinimumCost(s2);
Console.WriteLine($"Input: {s2}");
Console.WriteLine($"Minimum total cost: {result2}");
Console.WriteLine("Expected: 2");
Console.WriteLine();

string s3 = "AAAA";
int result3 = solution.MinimumCost(s3);
Console.WriteLine($"Input: {s3}");
Console.WriteLine($"Minimum total cost: {result3}");
Console.WriteLine("Expected: 1");
Console.WriteLine();

string s4 = "ABC";
int result4 = solution.MinimumCost(s4);
Console.WriteLine($"Input: {s4}");
Console.WriteLine($"Minimum total cost: {result4}");
Console.WriteLine("Expected: 3");
Console.WriteLine();

string s5 = "ABA";
int result5 = solution.MinimumCost(s5);
Console.WriteLine($"Input: {s5}");
Console.WriteLine($"Minimum total cost: {result5}");
Console.WriteLine("Expected: 2");