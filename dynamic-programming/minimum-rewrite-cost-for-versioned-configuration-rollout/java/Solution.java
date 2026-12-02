import java.util.*;

/*
 * Title: Minimum Rewrite Cost for Versioned Configuration Rollout
 * Difficulty: Hard
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A deployment platform stores a target configuration string target of length n,
 * where each character represents a required setting for one service in rollout order.
 * You must construct target from left to right using a catalog of reusable configuration
 * templates. Each template is a lowercase string templates[i] with an associated
 * non-negative cost cost[i].
 *
 * You may apply a template starting at any position p if it covers a contiguous block
 * of target beginning at p. However, the platform allows controlled rewrites: for each
 * use of a template, you may change up to k characters inside that template so that it
 * matches the corresponding substring of target. If a template of length L is applied
 * at position p, then it consumes target[p ... p+L-1], and the rewrite cost for this use is:
 *
 * cost[i] + penalty * (number of changed characters).
 *
 * Your task is to compute the minimum total cost needed to build the entire target.
 * If it is impossible, return -1.
 *
 * Two applications may not overlap, and every character of target must be covered by
 * exactly one applied template. A template may be reused any number of times.
 *
 * Constraints:
 * - 1 <= n <= 10^4
 * - 1 <= templates.length <= 500
 * - 1 <= templates[i].length <= 100
 * - target and every template consist only of lowercase English letters
 * - 0 <= cost[i] <= 10^6
 * - 0 <= k <= 100
 * - 0 <= penalty <= 10^6
 * - Sum of all template lengths does not exceed 2 * 10^4
 *
 * Example 1:
 * Input:
 *  target = "abcaab"
 *  templates = ["abc", "aab", "aca", "bb"]
 *  cost = [4, 3, 2, 10]
 *  k = 1
 *  penalty = 5
 * Output:
 *  7
 *
 * Example 2:
 * Input:
 *  target = "aaaa"
 *  templates = ["ab", "ba", "bbb"]
 *  cost = [1, 1, 4]
 *  k = 1
 *  penalty = 2
 * Output:
 *  6
 *
 * Core idea of this solution:
 * We use prefix dynamic programming:
 *
 * dp[i] = minimum cost to build target[0..i-1]
 *
 * Transition:
 * For every reachable position i, try every template t of length L.
 * If i + L <= n, compute how many mismatches exist between:
 *   template t
 *   target substring target[i..i+L-1]
 *
 * If mismatches <= k, then:
 *   dp[i + L] = min(dp[i + L], dp[i] + baseCost(t) + penalty * mismatches)
 *
 * To make mismatch counting fast, we preprocess for each template and each possible
 * starting position in target the mismatch count in O(length of template).
 * Since every template length is at most 100 and the sum of template lengths is at most
 * 2 * 10^4, the total preprocessing cost is efficient:
 *
 *   O(sum over templates of n * templateLength)
 *
 * which is at most about 2 * 10^8 primitive character comparisons in the absolute
 * worst case, but in practice is acceptable in Java for these constraints, especially
 * because template lengths are small and the implementation is straightforward and cache-friendly.
 *
 * The DP itself is O(n * numberOfTemplates).
 */
public class Solution {

    /**
     * Large value used as "infinity" for DP.
     */
    private static final long INF = Long.MAX_VALUE / 4;

    /**
     * Computes the minimum total cost to construct the target string exactly by placing
     * templates left-to-right, allowing up to k rewrites per template use.
     *
     * Algorithm:
     * 1. Precompute mismatch counts:
     *    mismatch[i][p] = number of differing characters between templates[i]
     *    and target substring starting at position p.
     * 2. Run prefix DP:
     *    dp[pos] = minimum cost to build target prefix of length pos.
     * 3. For each reachable position, try placing every template.
     *
     * @param target the target configuration string to build
     * @param templates array of reusable template strings
     * @param cost base application cost for each template
     * @param k maximum number of allowed rewritten characters per template application
     * @param penalty additional cost per rewritten character
     * @return the minimum total cost, or -1 if it is impossible to cover the target exactly
     * @implNote Time complexity:
     * O(n * sum(template lengths) + n * number of templates)
     * because mismatch preprocessing for each template scans all valid target starts and
     * compares up to template length characters.
     * @implNote Space complexity:
     * O(n * number of templates) for stored mismatch counts in the worst case,
     * plus O(n) for DP.
     */
    public long minimumRewriteCost(String target, String[] templates, int[] cost, int k, int penalty) {
        int n = target.length();
        int m = templates.length;

        char[] targetChars = target.toCharArray();

        // mismatchCounts[i][p] stores the number of mismatches if template i is placed at target position p.
        // If template i does not fit at p, that entry is not used.
        int[][] mismatchCounts = new int[m][];

        // ---------------------------------------------------------------------
        // STEP 1: Precompute mismatch counts for every template at every valid start.
        // ---------------------------------------------------------------------
        // Why do this?
        // During DP, we will repeatedly ask:
        // "If I place template i at position p, how many characters must be rewritten?"
        //
        // Instead of recomputing that every time, we compute it once up front.
        // Since template lengths are small (<= 100), this is efficient enough.
        // ---------------------------------------------------------------------
        for (int i = 0; i < m; i++) {
            char[] templateChars = templates[i].toCharArray();
            int len = templateChars.length;

            int validStarts = n - len + 1;
            if (validStarts <= 0) {
                mismatchCounts[i] = new int[0];
                continue;
            }

            mismatchCounts[i] = new int[validStarts];

            // For each possible start position p where the template fully fits:
            for (int p = 0; p < validStarts; p++) {
                int mismatches = 0;

                // Compare template character-by-character with target substring.
                for (int j = 0; j < len; j++) {
                    if (templateChars[j] != targetChars[p + j]) {
                        mismatches++;

                        // Small optimization:
                        // If mismatches already exceed k, we do not care about the exact value anymore
                        // for feasibility checking. We can stop early.
                        if (mismatches > k) {
                            break;
                        }
                    }
                }

                mismatchCounts[i][p] = mismatches;
            }
        }

        // ---------------------------------------------------------------------
        // STEP 2: Prefix DP.
        // ---------------------------------------------------------------------
        // dp[pos] = minimum cost to build target[0..pos-1]
        //
        // Base:
        // dp[0] = 0 because building an empty prefix costs nothing.
        //
        // Transition:
        // From position pos, try every template i:
        //   len = templates[i].length()
        //   next = pos + len
        // If next <= n and mismatches <= k:
        //   dp[next] = min(dp[next], dp[pos] + cost[i] + penalty * mismatches)
        // ---------------------------------------------------------------------
        long[] dp = new long[n + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0L;

        for (int pos = 0; pos < n; pos++) {
            // If this prefix cannot be built, skip it.
            if (dp[pos] == INF) {
                continue;
            }

            // Try placing each template starting exactly at this position.
            for (int i = 0; i < m; i++) {
                int len = templates[i].length();
                int next = pos + len;

                // Template must fit entirely inside target.
                if (next > n) {
                    continue;
                }

                int mismatches = mismatchCounts[i][pos];

                // This template application is valid only if rewrites do not exceed k.
                if (mismatches <= k) {
                    long applicationCost = (long) cost[i] + (long) penalty * mismatches;
                    long candidate = dp[pos] + applicationCost;

                    if (candidate < dp[next]) {
                        dp[next] = candidate;
                    }
                }
            }
        }

        return dp[n] == INF ? -1L : dp[n];
    }

    /**
     * Convenience wrapper returning int when the result fits typical interview-style expectations.
     * Internally the algorithm uses long to avoid overflow because costs can be large.
     *
     * @param target the target configuration string to build
     * @param templates array of reusable template strings
     * @param cost base application cost for each template
     * @param k maximum number of allowed rewritten characters per template application
     * @param penalty additional cost per rewritten character
     * @return the minimum total cost as an int if possible, otherwise -1
     * @implNote Time complexity:
     * Same as minimumRewriteCost: O(n * sum(template lengths) + n * number of templates)
     * @implNote Space complexity:
     * Same as minimumRewriteCost: O(n * number of templates + n)
     */
    public int minimumRewriteCostInt(String target, String[] templates, int[] cost, int k, int penalty) {
        long ans = minimumRewriteCost(target, templates, cost, k, penalty);
        if (ans < 0) {
            return -1;
        }
        if (ans > Integer.MAX_VALUE) {
            throw new ArithmeticException("Result exceeds int range: " + ans);
        }
        return (int) ans;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * Example 1 -> 7
     * Example 2 -> 6
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * @implNote Time complexity:
     * O(1) for the fixed demonstrations, excluding the called algorithm.
     * @implNote Space complexity:
     * O(1), excluding the called algorithm.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        String target1 = "abcaab";
        String[] templates1 = {"abc", "aab", "aca", "bb"};
        int[] cost1 = {4, 3, 2, 10};
        int k1 = 1;
        int penalty1 = 5;

        long result1 = solution.minimumRewriteCost(target1, templates1, cost1, k1, penalty1);
        System.out.println(result1); // Expected: 7

        // Example 2
        String target2 = "aaaa";
        String[] templates2 = {"ab", "ba", "bbb"};
        int[] cost2 = {1, 1, 4};
        int k2 = 1;
        int penalty2 = 2;

        long result2 = solution.minimumRewriteCost(target2, templates2, cost2, k2, penalty2);
        System.out.println(result2); // Expected: 6
    }
}