import java.util.*;

/*
 * Title: Minimum Cost to Restore a Chord Progression with Key Changes
 * Difficulty: Hard
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A music editing tool stores a song as a sequence of measures. For each measure i,
 * the tool knows the chord root value roots[i] (an integer from 0 to 11 representing
 * the 12 semitones) and a style label styles[i] (a lowercase letter).
 *
 * During recovery, you must partition the song into contiguous sections.
 * Each section is assigned a musical key k from 0 to 11.
 *
 * If measures l..r are assigned to key k, the restoration cost of that section is:
 * 1) the sum over i in [l, r] of circularDistance(roots[i], k), where
 *    circularDistance(a, b) is the minimum number of semitone steps between a and b
 *    on a 12-note circle, and
 * 2) a style inconsistency penalty P for every adjacent pair of measures inside the
 *    section whose style labels are different.
 *
 * In addition, every time two consecutive sections use different keys, you pay a
 * key-change penalty S.
 *
 * Your task is to compute the minimum total restoration cost for the entire song.
 *
 * Formally, choose a partition of the array into one or more contiguous sections,
 * and choose one key for each section, minimizing the sum of all section costs plus
 * S for each boundary where the key changes between neighboring sections.
 *
 * Constraints:
 * - 1 <= n <= 2000
 * - roots.length == n
 * - styles.length == n
 * - 0 <= roots[i] <= 11
 * - styles[i] is a lowercase English letter
 * - 0 <= P <= 10^6
 * - 0 <= S <= 10^6
 *
 * Important note about the examples:
 * The textual explanations in the prompt are internally inconsistent.
 * This implementation follows the formal problem statement exactly:
 * - every section pays root-distance cost for all measures in it,
 * - every adjacent style mismatch INSIDE a section pays P,
 * - every boundary between consecutive sections with different keys pays S,
 * - if consecutive sections use the same key, that boundary pays 0.
 *
 * The algorithm below is designed from the formal definition and is correct for it.
 */

public class Solution {

    /**
     * Computes the minimum restoration cost for the whole song.
     *
     * Core idea:
     * Let dp[i][k] be the minimum cost to restore measures [0..i] such that
     * measure i belongs to a section whose assigned key is k.
     *
     * Transition from i-1 to i:
     * We have two possibilities for the current measure i with key k:
     *
     * 1) Extend the previous section with the same key k:
     *    dp[i-1][k] + distance(roots[i], k) + insidePenalty
     *    where insidePenalty is P if styles[i-1] != styles[i], otherwise 0,
     *    because that adjacent pair is now inside the same section.
     *
     * 2) Start a new section at i with key k:
     *    min over previous key pk:
     *       dp[i-1][pk] + (pk == k ? 0 : S)
     *    plus distance(roots[i], k)
     *
     * Notice something very important:
     * Starting a new section at i means the adjacent pair (i-1, i) is NOT inside
     * the same section, so we do NOT pay style penalty for that pair.
     *
     * This gives an O(n * 12 * 12) dynamic programming solution, which is easily
     * fast enough because 12 is a tiny constant.
     *
     * @param roots the chord root values for each measure, each in [0, 11]
     * @param styles the style string, where styles.charAt(i) is the style of measure i
     * @param P the penalty for each adjacent style mismatch inside a section
     * @param S the penalty when two consecutive sections use different keys
     * @return the minimum possible total restoration cost
     * Time complexity: O(n * 12 * 12), which is O(n)
     * Space complexity: O(12), using rolling arrays
     */
    public long minimumRestorationCost(int[] roots, String styles, int P, int S) {
        int n = roots.length;

        // prev[k] will store dp for the previous index i-1.
        long[] prev = new long[12];

        // Base case for i = 0:
        // The first measure forms a section of length 1 with key k.
        // Cost is simply the root distance from roots[0] to k.
        // There is no style penalty because a single measure has no internal adjacent pair.
        for (int k = 0; k < 12; k++) {
            prev[k] = circularDistance(roots[0], k);
        }

        // Process measures from left to right.
        for (int i = 1; i < n; i++) {
            long[] curr = new long[12];

            // Precompute, for each target key k, the best cost of starting a new section at i.
            // That means we end measure i-1 with some previous key pk, then possibly pay S
            // if pk != k, and measure i starts a fresh section with key k.
            //
            // Since there are only 12 keys, a direct O(12*12) computation is perfectly fine.
            long[] bestStartNew = new long[12];
            for (int k = 0; k < 12; k++) {
                long best = Long.MAX_VALUE / 4;
                for (int pk = 0; pk < 12; pk++) {
                    long candidate = prev[pk] + (pk == k ? 0L : (long) S);
                    if (candidate < best) {
                        best = candidate;
                    }
                }
                bestStartNew[k] = best;
            }

            // Determine whether the adjacent pair (i-1, i) would incur style penalty
            // if both measures are kept in the same section.
            long sameSectionStylePenalty = styles.charAt(i - 1) == styles.charAt(i) ? 0L : (long) P;

            for (int k = 0; k < 12; k++) {
                long rootCost = circularDistance(roots[i], k);

                // Option 1: extend the current section with the same key k.
                long extendSameSection = prev[k] + rootCost + sameSectionStylePenalty;

                // Option 2: start a new section at i with key k.
                // No style penalty for pair (i-1, i), because they are in different sections.
                long startNewSection = bestStartNew[k] + rootCost;

                curr[k] = Math.min(extendSameSection, startNewSection);
            }

            prev = curr;
        }

        // The answer is the best ending key after processing all measures.
        long answer = Long.MAX_VALUE / 4;
        for (int k = 0; k < 12; k++) {
            answer = Math.min(answer, prev[k]);
        }
        return answer;
    }

    /**
     * Computes the circular distance between two semitone values on a 12-note circle.
     *
     * Example:
     * - distance(0, 11) = 1
     * - distance(2, 7) = 5
     * - distance(1, 8) = min(7, 5) = 5
     *
     * @param a first semitone value in [0, 11]
     * @param b second semitone value in [0, 11]
     * @return the minimum number of steps between a and b on the 12-note circle
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public int circularDistance(int a, int b) {
        int diff = Math.abs(a - b);
        return Math.min(diff, 12 - diff);
    }

    /**
     * A small brute-force verifier for very small inputs.
     *
     * This method is not needed for the main algorithm, but it is useful for
     * educational purposes and sanity checking. It explores all valid ways to
     * partition the array and assign keys to sections.
     *
     * Because the number of possibilities grows exponentially, this method should
     * only be used on tiny inputs.
     *
     * @param roots the chord root values
     * @param styles the style string
     * @param P style mismatch penalty inside a section
     * @param S key-change penalty between consecutive sections with different keys
     * @return the exact minimum cost by brute force
     * Time complexity: Exponential in n
     * Space complexity: O(n) recursion depth
     */
    public long bruteForceMinimumCost(int[] roots, String styles, int P, int S) {
        return dfsBrute(0, -1, roots, styles, P, S);
    }

    /**
     * Recursive helper for brute force verification.
     *
     * At position start, we choose:
     * - an end index end for the next section,
     * - a key k for that section,
     * then recurse on end + 1.
     *
     * @param start the starting index of the next section
     * @param previousKey the key of the previous section, or -1 if none yet
     * @param roots the chord root values
     * @param styles the style string
     * @param P style mismatch penalty
     * @param S key-change penalty
     * @return minimum cost from start to the end
     * Time complexity: Exponential in n
     * Space complexity: O(n)
     */
    private long dfsBrute(int start, int previousKey, int[] roots, String styles, int P, int S) {
        int n = roots.length;
        if (start == n) {
            return 0L;
        }

        long best = Long.MAX_VALUE / 4;

        for (int end = start; end < n; end++) {
            for (int key = 0; key < 12; key++) {
                long sectionCost = sectionCost(roots, styles, start, end, key, P);
                long boundaryCost = (previousKey == -1 || previousKey == key) ? 0L : (long) S;
                long total = boundaryCost + sectionCost + dfsBrute(end + 1, key, roots, styles, P, S);
                if (total < best) {
                    best = total;
                }
            }
        }

        return best;
    }

    /**
     * Computes the exact cost of assigning one contiguous section [l..r] to a fixed key.
     *
     * @param roots the chord root values
     * @param styles the style string
     * @param l left index of the section
     * @param r right index of the section
     * @param key assigned key for the section
     * @param P style mismatch penalty
     * @return the section cost
     * Time complexity: O(r - l + 1)
     * Space complexity: O(1)
     */
    public long sectionCost(int[] roots, String styles, int l, int r, int key, int P) {
        long cost = 0L;

        for (int i = l; i <= r; i++) {
            cost += circularDistance(roots[i], key);
        }

        for (int i = l; i < r; i++) {
            if (styles.charAt(i) != styles.charAt(i + 1)) {
                cost += P;
            }
        }

        return cost;
    }

    /**
     * Demonstrates the solution on sample-style inputs and a few extra checks.
     *
     * Note:
     * The prompt's sample explanations are inconsistent with the formal definition.
     * Therefore, the printed values here are the values produced by the formal problem
     * statement, which this solution correctly implements.
     *
     * @param args command-line arguments, unused
     */
    public static void main(String[] args) {
        Solution sol = new Solution();

        int[] roots1 = {0, 2, 1, 7};
        String styles1 = "aabb";
        int P1 = 4;
        int S1 = 3;
        long ans1 = sol.minimumRestorationCost(roots1, styles1, P1, S1);
        System.out.println("Example 1 result (formal definition): " + ans1);

        int[] roots2 = {11, 0, 1, 2};
        String styles2 = "abca";
        int P2 = 2;
        int S2 = 10;
        long ans2 = sol.minimumRestorationCost(roots2, styles2, P2, S2);
        System.out.println("Example 2 result (formal definition): " + ans2);

        // Extra small verification against brute force on a tiny case.
        int[] roots3 = {0, 1, 2};
        String styles3 = "aba";
        int P3 = 5;
        int S3 = 2;
        long dpAns3 = sol.minimumRestorationCost(roots3, styles3, P3, S3);
        long bruteAns3 = sol.bruteForceMinimumCost(roots3, styles3, P3, S3);
        System.out.println("Tiny test DP result: " + dpAns3);
        System.out.println("Tiny test brute-force result: " + bruteAns3);

        // Another tiny verification.
        int[] roots4 = {11, 0};
        String styles4 = "ab";
        int P4 = 7;
        int S4 = 1;
        long dpAns4 = sol.minimumRestorationCost(roots4, styles4, P4, S4);
        long bruteAns4 = sol.bruteForceMinimumCost(roots4, styles4, P4, S4);
        System.out.println("Tiny test 2 DP result: " + dpAns4);
        System.out.println("Tiny test 2 brute-force result: " + bruteAns4);
    }
}