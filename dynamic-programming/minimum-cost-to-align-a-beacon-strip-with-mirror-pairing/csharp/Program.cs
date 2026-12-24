/*
Title: Minimum Cost to Align a Beacon Strip With Mirror Pairing

Problem Description:
A security team maintains a linear strip of beacons represented by a binary string s of length n,
where s[i] = '1' means beacon i is ON and s[i] = '0' means it is OFF.

The strip must be reconfigured so that every beacon is paired with its mirrored position:
for every index i, the final state at position i must equal the final state at position n - 1 - i.
In other words, the final string must be a palindrome.

Allowed operations:
1. Flip beacon i (change 0 to 1 or 1 to 0) with cost flipCost[i].
2. Delete beacon i from the strip with cost deleteCost[i].
   After deletion, the remaining beacons close the gap and form a shorter strip.
3. Keep beacon i unchanged with cost 0.

Goal:
Compute the minimum total cost required to transform s into any palindrome,
including a palindrome of smaller length after deletions.
The relative order of undeleted beacons must remain unchanged.

Constraints:
- 1 <= n <= 300
- s.length == n
- s[i] is either '0' or '1'
- 0 <= flipCost[i], deleteCost[i] <= 10^9
- The answer fits in a 64-bit signed integer
*/

using System;

class Solution
{
    /*
    Time Complexity: O(n^2)
    Space Complexity: O(n^2)

    Core idea:
    Let dp[l, r] be the minimum cost to transform the substring s[l..r] into a palindrome.

    For a substring s[l..r], we have three categories of choices:
    1. Delete the left character:
       cost = deleteCost[l] + dp[l + 1, r]

    2. Delete the right character:
       cost = deleteCost[r] + dp[l, r - 1]

    3. Keep both ends and make them equal, then solve the inside:
       cost = pairCost(l, r) + dp[l + 1, r - 1]

       Here pairCost(l, r) is the minimum cost to make s[l] and s[r] equal
       without deleting them. Since each character is binary and can be flipped independently:
       - If they are already equal, pairCost = 0
       - If they differ, we can flip left OR flip right, whichever is cheaper
         So pairCost = min(flipCost[l], flipCost[r])

    Why this is correct:
    In any final palindrome formed from s[l..r], the two outermost surviving characters
    of this substring must either:
    - delete l,
    - delete r,
    - or keep both l and r and make them equal.
    These cases cover all possibilities, and each reduces to a smaller subproblem.
    */
    public long MinimumCostToPalindrome(string s, long[] flipCost, long[] deleteCost)
    {
        int n = s.Length;

        // dp[l, r] = minimum cost to convert substring s[l..r] into a palindrome.
        // We use long because costs can be large and the final answer must fit in 64-bit signed integer.
        long[,] dp = new long[n, n];

        // Base cases:
        // A substring of length 1 is already a palindrome, so cost = 0.
        // In C#, arrays of numeric types are initialized to 0 automatically,
        // so dp[i, i] is already correct and needs no extra assignment.

        // We now fill the DP table by increasing substring length.
        // This order is important because dp[l, r] depends on:
        // - dp[l + 1, r]
        // - dp[l, r - 1]
        // - dp[l + 1, r - 1]
        // All of those are strictly smaller substrings, so they must be computed first.
        for (int length = 2; length <= n; length++)
        {
            for (int l = 0; l + length - 1 < n; l++)
            {
                int r = l + length - 1;

                // Option 1:
                // Delete the left endpoint.
                // After deleting s[l], the remaining problem is the substring s[l+1..r].
                long deleteLeft = deleteCost[l] + dp[l + 1, r];

                // Option 2:
                // Delete the right endpoint.
                // After deleting s[r], the remaining problem is the substring s[l..r-1].
                long deleteRight = deleteCost[r] + dp[l, r - 1];

                // Option 3:
                // Keep both endpoints and make them equal.
                //
                // If s[l] == s[r], they already match, so no flip is needed for this pair.
                // If they differ, because the alphabet is binary, flipping either one is enough
                // to make them equal. We choose the cheaper flip.
                long pairCost;
                if (s[l] == s[r])
                {
                    pairCost = 0;
                }
                else
                {
                    pairCost = Math.Min(flipCost[l], flipCost[r]);
                }

                // If the current substring length is exactly 2,
                // then after pairing l and r, the inside substring is empty,
                // whose cost is 0.
                long insideCost = (length == 2) ? 0 : dp[l + 1, r - 1];
                long keepBoth = pairCost + insideCost;

                // The optimal answer for dp[l, r] is the minimum among all valid choices.
                long best = Math.Min(deleteLeft, deleteRight);
                best = Math.Min(best, keepBoth);

                dp[l, r] = best;
            }
        }

        // The answer for the whole string is the minimum cost for s[0..n-1].
        return dp[0, n - 1];
    }
}

// Demo code

var solution = new Solution();

// Example 1
string s1 = "10010";
long[] flipCost1 = { 4, 1, 7, 3, 2 };
long[] deleteCost1 = { 5, 6, 2, 8, 4 };
long result1 = solution.MinimumCostToPalindrome(s1, flipCost1, deleteCost1);
Console.WriteLine(result1); // Expected: 0

// Example 2
string s2 = "101001";
long[] flipCost2 = { 3, 8, 2, 5, 1, 4 };
long[] deleteCost2 = { 6, 3, 7, 2, 9, 5 };
long result2 = solution.MinimumCostToPalindrome(s2, flipCost2, deleteCost2);
Console.WriteLine(result2); // Computed minimum cost

// Additional small sanity checks for learning purposes

// Already palindrome, no cost
string s3 = "0110";
long[] flipCost3 = { 10, 10, 10, 10 };
long[] deleteCost3 = { 10, 10, 10, 10 };
Console.WriteLine(solution.MinimumCostToPalindrome(s3, flipCost3, deleteCost3)); // Expected: 0

// Single mismatch, cheaper to flip one side than delete
string s4 = "01";
long[] flipCost4 = { 5, 2 };
long[] deleteCost4 = { 10, 10 };
Console.WriteLine(solution.MinimumCostToPalindrome(s4, flipCost4, deleteCost4)); // Expected: 2

// Single mismatch, cheaper to delete one side
string s5 = "01";
long[] flipCost5 = { 100, 100 };
long[] deleteCost5 = { 3, 4 };
Console.WriteLine(solution.MinimumCostToPalindrome(s5, flipCost5, deleteCost5)); // Expected: 3