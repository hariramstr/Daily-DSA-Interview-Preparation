import java.util.*;

/*
 * Title: Minimum Cost to Align a Beacon Strip With Mirror Pairing
 * Difficulty: Hard
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A security team maintains a linear strip of beacons represented by a binary string s of length n,
 * where s[i] = '1' means beacon i is ON and s[i] = '0' means it is OFF.
 * The strip must be reconfigured so that every beacon is paired with its mirrored position:
 * for every index i, the final state at position i must equal the final state at position n - 1 - i.
 * In other words, the final string must be a palindrome.
 *
 * You are allowed to perform three types of operations:
 * 1. Flip beacon i (change 0 to 1 or 1 to 0) with cost flipCost[i].
 * 2. Delete beacon i from the strip with cost deleteCost[i]. After deletion, the remaining beacons
 *    close the gap and form a shorter strip.
 * 3. Keep beacon i unchanged with cost 0.
 *
 * Your task is to compute the minimum total cost required to transform s into any palindrome,
 * including a palindrome of smaller length after deletions. The relative order of undeleted beacons
 * must remain unchanged.
 *
 * Constraints:
 * - 1 <= n <= 300
 * - s.length == n
 * - s[i] is either '0' or '1'
 * - 0 <= flipCost[i], deleteCost[i] <= 10^9
 * - The answer fits in a 64-bit signed integer
 *
 * Examples:
 * Example 1:
 * Input:
 * s = "10010"
 * flipCost = [4, 1, 7, 3, 2]
 * deleteCost = [5, 6, 2, 8, 4]
 * Output:
 * 0
 *
 * Example 2:
 * Input:
 * s = "101001"
 * flipCost = [3, 8, 2, 5, 1, 4]
 * deleteCost = [6, 3, 7, 2, 9, 5]
 * Output:
 * 4
 */

public class Solution {

    /**
     * Computes the minimum total cost to transform the given binary string into any palindrome.
     *
     * Core dynamic programming idea:
     * Let dp[l][r] be the minimum cost to transform the substring s[l..r] into a palindrome.
     *
     * For the two ends l and r, we have three categories of choices:
     * 1. Delete the left character, then solve dp[l+1][r]
     * 2. Delete the right character, then solve dp[l][r-1]
     * 3. Keep both ends and make them equal, then solve dp[l+1][r-1]
     *
     * If we keep both ends, the minimum cost to make s[l] and s[r] equal is:
     * - 0 if they are already equal
     * - otherwise min(flipCost[l], flipCost[r]) because flipping either side is enough
     *   to make the pair equal in a binary alphabet
     *
     * Why this is correct:
     * - In any final palindrome formed from s[l..r], the leftmost surviving character must come
     *   from either l being deleted or kept; similarly for r.
     * - If both survive as mirrored endpoints, they must be made equal.
     * - Since deletions preserve order, every valid transformation decomposes into one of the
     *   transitions above.
     *
     * @param s the original binary string
     * @param flipCost cost to flip each character
     * @param deleteCost cost to delete each character
     * @return the minimum total cost to transform s into any palindrome
     * @implNote Time complexity: O(n^2)
     * @implNote Space complexity: O(n^2)
     */
    public long minimumCostToPalindrome(String s, long[] flipCost, long[] deleteCost) {
        int n = s.length();

        // dp[l][r] = minimum cost to make substring s[l..r] a palindrome.
        long[][] dp = new long[n][n];

        // Base case:
        // Any single character is already a palindrome, so dp[i][i] = 0.
        // Java initializes long arrays to 0, so we do not need to fill these explicitly.

        // We process substrings by increasing length.
        // This guarantees that when computing dp[l][r], the smaller subproblems
        // dp[l+1][r], dp[l][r-1], and dp[l+1][r-1] are already known.
        for (int len = 2; len <= n; len++) {
            for (int l = 0; l + len - 1 < n; l++) {
                int r = l + len - 1;

                long best = Long.MAX_VALUE;

                // Option 1:
                // Delete the left endpoint.
                // After deleting s[l], we only need to solve the remaining substring s[l+1..r].
                best = Math.min(best, deleteCost[l] + dp[l + 1][r]);

                // Option 2:
                // Delete the right endpoint.
                // After deleting s[r], we solve s[l..r-1].
                best = Math.min(best, deleteCost[r] + dp[l][r - 1]);

                // Option 3:
                // Keep both endpoints and make them equal so they can serve as mirrored characters.
                //
                // If s[l] == s[r], no flip is needed for this pair.
                // If s[l] != s[r], because the alphabet is binary, flipping either one endpoint
                // is sufficient to make them equal. We choose the cheaper flip.
                long pairCost;
                if (s.charAt(l) == s.charAt(r)) {
                    pairCost = 0L;
                } else {
                    pairCost = Math.min(flipCost[l], flipCost[r]);
                }

                // If the inside substring is empty (which happens when len == 2),
                // then the inner cost is 0.
                long innerCost = (l + 1 <= r - 1) ? dp[l + 1][r - 1] : 0L;
                best = Math.min(best, pairCost + innerCost);

                dp[l][r] = best;
            }
        }

        return dp[0][n - 1];
    }

    /**
     * Convenience overload that accepts int arrays and internally converts them to long arrays.
     *
     * @param s the original binary string
     * @param flipCost cost to flip each character
     * @param deleteCost cost to delete each character
     * @return the minimum total cost to transform s into any palindrome
     * @implNote Time complexity: O(n^2)
     * @implNote Space complexity: O(n^2)
     */
    public long minimumCostToPalindrome(String s, int[] flipCost, int[] deleteCost) {
        long[] flip = new long[flipCost.length];
        long[] del = new long[deleteCost.length];

        for (int i = 0; i < flipCost.length; i++) {
            flip[i] = flipCost[i];
        }
        for (int i = 0; i < deleteCost.length; i++) {
            del[i] = deleteCost[i];
        }

        return minimumCostToPalindrome(s, flip, del);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * @param args command-line arguments, not used
     * @return nothing
     * @implNote Time complexity: O(n^2) per demonstration call
     * @implNote Space complexity: O(n^2) per demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        String s1 = "10010";
        int[] flip1 = {4, 1, 7, 3, 2};
        int[] del1 = {5, 6, 2, 8, 4};
        long ans1 = solution.minimumCostToPalindrome(s1, flip1, del1);
        System.out.println(ans1); // Expected: 0

        // Example 2
        String s2 = "101001";
        int[] flip2 = {3, 8, 2, 5, 1, 4};
        int[] del2 = {6, 3, 7, 2, 9, 5};
        long ans2 = solution.minimumCostToPalindrome(s2, flip2, del2);
        System.out.println(ans2); // Expected: 4
    }
}