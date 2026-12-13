import java.util.*;

/*
Problem Title: Minimum Cost to Decode a Layered Access Badge

Problem Description:
A security team stores an access badge as a string s of length n, where each character is an uppercase letter.
The badge was generated in multiple encoding layers. To recover the original badge, you must remove the entire
string using a sequence of decoding operations.

In one operation, you may choose any contiguous substring s[l..r] that is a palindrome and remove it.
The cost of removing that substring is equal to the number of distinct characters inside that palindrome.
After removal, the remaining parts of the string are concatenated, and you may continue decoding the shorter string.

Return the minimum total cost required to remove the entire string.

This is not the same as minimizing the number of removals: a longer palindrome may be cheaper or more expensive
depending on how many distinct letters it contains. Because removing one block changes future adjacency, the optimal
strategy may require removing inner segments first so that distant equal letters become adjacent and form a lower-cost
palindrome later.

Constraints:
- 1 <= n <= 300
- s[i] is an uppercase English letter ('A' to 'Z')
- Time complexity near O(n^3) or O(n^3 * alphabet) is expected to pass
- Memory complexity should be polynomial in n

Example 1:
Input: s = "ABCA"
Output: 3
Explanation:
- Remove "B" with cost 1, string becomes "ACA"
- Remove "ACA" with cost 2
Total cost = 3

Example 2:
Input: s = "AABBA"
Output: 2
Explanation:
- Remove "BB" with cost 1, string becomes "AAA"
- Remove "AAA" with cost 1
Total cost = 2
*/

public class Solution {

    /**
     * Computes the minimum total cost to remove the entire string.
     *
     * Core idea:
     * We use interval dynamic programming with an extra state that tracks whether the leftmost character
     * of the current interval is already "attached" to an equal character on its left.
     *
     * Why this state is useful:
     * If the current first character is already connected to the same letter outside the interval,
     * then when we finally remove a palindrome containing this character, that letter does not need to
     * increase the distinct-character cost again. In other words, this character's letter is already
     * counted in the outer palindrome.
     *
     * DP definition:
     * Let dp[l][r][k] be the minimum cost to remove substring s[l..r], where:
     * - k = 0 means s[l] starts a new palindrome group, so its letter contributes +1 when that group is removed.
     * - k = 1 means s[l] is already merged with an equal letter outside on the left, so its letter contributes +0.
     *
     * Transitions:
     * 1) Remove s[l] immediately as part of its own current palindrome group:
     *    cost = (k == 0 ? 1 : 0) + dp[l+1][r][0]
     *
     * 2) Try to merge s[l] with some later equal character s[m] where s[m] == s[l].
     *    To make them adjacent in the remaining string, we must first completely remove s[l+1..m-1].
     *    Then s[l] and s[m] become neighbors and can belong to the same palindrome group.
     *
     *    cost = dp[l+1][m-1][0] + dp[m][r][1]
     *
     *    Explanation of dp[m][r][1]:
     *    After removing the middle part, s[m] now has an equal character s[l] attached on its left,
     *    so we mark state 1 for position m.
     *
     * Final answer:
     * dp[0][n-1][0]
     *
     * @param s the uppercase input string representing the badge
     * @return the minimum total cost to remove the entire string
     * Time complexity: O(n^3)
     * Space complexity: O(n^2)
     */
    public int minimumCost(String s) {
        int n = s.length();
        char[] arr = s.toCharArray();

        // We use a large number as "infinity" for minimization.
        int INF = 1_000_000_000;

        // dp[l][r][0 or 1]
        // Only intervals with l <= r are meaningful.
        int[][][] dp = new int[n][n][2];

        // Initialize all states to INF.
        for (int l = 0; l < n; l++) {
            for (int r = 0; r < n; r++) {
                dp[l][r][0] = INF;
                dp[l][r][1] = INF;
            }
        }

        // Base case: interval length = 1
        // A single character can always be removed as a palindrome.
        // If it starts a new group, cost is 1 distinct character.
        // If it is already attached to an equal character outside, extra cost is 0.
        for (int i = 0; i < n; i++) {
            dp[i][i][0] = 1;
            dp[i][i][1] = 0;
        }

        // Build answers for longer intervals.
        // We process by increasing interval length so that all smaller subproblems
        // are already solved before we need them.
        for (int len = 2; len <= n; len++) {
            for (int l = 0; l + len - 1 < n; l++) {
                int r = l + len - 1;

                // Compute both states k = 0 and k = 1.
                for (int k = 0; k <= 1; k++) {

                    // Option 1:
                    // Remove s[l] now as part of the current palindrome group.
                    // If k == 0, this letter contributes one new distinct character.
                    // If k == 1, it was already counted outside, so contributes zero.
                    int best = (k == 0 ? 1 : 0) + dp[l + 1][r][0];

                    // Option 2:
                    // Try to merge s[l] with a later equal character s[m].
                    // We must first delete everything between them.
                    for (int m = l + 1; m <= r; m++) {
                        if (arr[m] == arr[l]) {
                            int middleCost = (m == l + 1) ? 0 : dp[l + 1][m - 1][0];
                            int mergedCost = middleCost + dp[m][r][1];
                            if (mergedCost < best) {
                                best = mergedCost;
                            }
                        }
                    }

                    dp[l][r][k] = best;
                }
            }
        }

        return dp[0][n - 1][0];
    }

    /**
     * Convenience helper to run and print one test case.
     *
     * @param s the input string
     * @return the computed minimum cost
     * Time complexity: O(n^3) due to calling minimumCost
     * Space complexity: O(n^2) due to the DP table inside minimumCost
     */
    public int demoCase(String s) {
        int result = minimumCost(s);
        System.out.println("Input: " + s);
        System.out.println("Minimum cost: " + result);
        System.out.println();
        return result;
    }

    /**
     * Main method demonstrating the algorithm on the sample inputs and a few extra cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: Depends on the demonstrated test cases; each call is O(n^3)
     * Space complexity: O(n^2) per call to minimumCost
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the problem statement.
        // Expected output: 3
        solution.demoCase("ABCA");

        // Sample 2 from the problem statement.
        // Expected output: 2
        solution.demoCase("AABBA");

        // Extra sanity checks.
        solution.demoCase("A");       // Expected: 1
        solution.demoCase("AAAA");    // Expected: 1
        solution.demoCase("ABC");     // Expected: 3
        solution.demoCase("ABBA");    // Expected: 2 ("ABBA" itself is palindrome with distinct {A,B})
    }
}