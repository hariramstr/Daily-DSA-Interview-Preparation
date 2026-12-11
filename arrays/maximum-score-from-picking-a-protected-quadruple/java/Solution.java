import java.util.*;

/*
 * Title: Maximum Score From Picking a Protected Quadruple
 * Difficulty: Hard
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an integer array nums of length n. You want to choose four indices
 * a, b, c, d such that 0 <= a < b < c < d < n.
 *
 * The choice is called protected if there is at least one unused element between
 * every consecutive chosen index, meaning:
 *   b - a >= 2
 *   c - b >= 2
 *   d - c >= 2
 *
 * The score of a protected quadruple is defined as:
 *   nums[a] - nums[b] + nums[c] - nums[d]
 *
 * Return the maximum possible score among all protected quadruples.
 * If no protected quadruple exists, return -1.
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - -10^9 <= nums[i] <= 10^9
 *
 * Notes:
 * - A valid protected quadruple needs at least 7 positions:
 *   a, _, b, _, c, _, d
 *   so if n < 7, the answer is immediately -1.
 * - The key idea is dynamic programming over the expression:
 *     nums[a]
 *     nums[a] - nums[b]
 *     nums[a] - nums[b] + nums[c]
 *     nums[a] - nums[b] + nums[c] - nums[d]
 *   while enforcing the spacing rule by only transitioning from positions at least
 *   two indices earlier.
 */

public class Solution {

    /**
     * Computes the maximum score of a protected quadruple.
     *
     * We build the answer in four stages:
     *
     * 1) bestA[i]
     *    = best value of nums[a] where a can be chosen with a <= i
     *
     * 2) bestAB[i]
     *    = best value of nums[a] - nums[b] where b can be chosen with b <= i
     *      and b - a >= 2
     *
     * 3) bestABC[i]
     *    = best value of nums[a] - nums[b] + nums[c] where c can be chosen with c <= i
     *      and spacing constraints hold
     *
     * 4) bestABCD[i]
     *    = best value of nums[a] - nums[b] + nums[c] - nums[d] where d can be chosen
     *      with d <= i and all spacing constraints hold
     *
     * The spacing rule is enforced by only allowing transitions from state arrays
     * at index i - 2 when choosing the next position at i.
     *
     * For example, when choosing b = i:
     *   we must have a <= i - 2
     * so the best previous "a" value is bestA[i - 2].
     *
     * Similarly:
     * - choosing c = i uses bestAB[i - 2]
     * - choosing d = i uses bestABC[i - 2]
     *
     * This gives a linear-time solution.
     *
     * @param nums the input integer array
     * @return the maximum protected quadruple score, or -1 if no valid quadruple exists
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long maximumScore(int[] nums) {
        int n = nums.length;

        // A protected quadruple needs at least 7 positions:
        // a, _, b, _, c, _, d
        if (n < 7) {
            return -1;
        }

        // We use a very small sentinel to represent "impossible state".
        // We avoid Long.MIN_VALUE directly so that adding/subtracting values
        // cannot overflow when combined with nums[i].
        final long NEG_INF = Long.MIN_VALUE / 4;

        // bestA[i]   = best nums[a] using indices in [0..i]
        // bestAB[i]  = best nums[a] - nums[b] with valid spacing and b <= i
        // bestABC[i] = best nums[a] - nums[b] + nums[c] with valid spacing and c <= i
        // bestABCD[i]= best nums[a] - nums[b] + nums[c] - nums[d] with valid spacing and d <= i
        long[] bestA = new long[n];
        long[] bestAB = new long[n];
        long[] bestABC = new long[n];
        long[] bestABCD = new long[n];

        // ---------------------------
        // Stage 1: best single "a"
        // ---------------------------
        // bestA[i] is simply the prefix maximum of nums.
        bestA[0] = nums[0];
        for (int i = 1; i < n; i++) {
            bestA[i] = Math.max(bestA[i - 1], nums[i]);
        }

        // Initialize the remaining DP arrays as impossible.
        Arrays.fill(bestAB, NEG_INF);
        Arrays.fill(bestABC, NEG_INF);
        Arrays.fill(bestABCD, NEG_INF);

        // -----------------------------------------
        // Stage 2: best value for nums[a] - nums[b]
        // -----------------------------------------
        // To choose b = i, we need a <= i - 2.
        // So the best candidate is bestA[i - 2] - nums[i].
        for (int i = 0; i < n; i++) {
            long carry = (i > 0) ? bestAB[i - 1] : NEG_INF;
            long take = NEG_INF;

            if (i >= 2) {
                take = bestA[i - 2] - nums[i];
            }

            bestAB[i] = Math.max(carry, take);
        }

        // ---------------------------------------------------
        // Stage 3: best value for nums[a] - nums[b] + nums[c]
        // ---------------------------------------------------
        // To choose c = i, we need b <= i - 2.
        // So the best candidate is bestAB[i - 2] + nums[i].
        for (int i = 0; i < n; i++) {
            long carry = (i > 0) ? bestABC[i - 1] : NEG_INF;
            long take = NEG_INF;

            if (i >= 2 && bestAB[i - 2] != NEG_INF) {
                take = bestAB[i - 2] + nums[i];
            }

            bestABC[i] = Math.max(carry, take);
        }

        // --------------------------------------------------------
        // Stage 4: best value for nums[a] - nums[b] + nums[c] - nums[d]
        // --------------------------------------------------------
        // To choose d = i, we need c <= i - 2.
        // So the best candidate is bestABC[i - 2] - nums[i].
        for (int i = 0; i < n; i++) {
            long carry = (i > 0) ? bestABCD[i - 1] : NEG_INF;
            long take = NEG_INF;

            if (i >= 2 && bestABC[i - 2] != NEG_INF) {
                take = bestABC[i - 2] - nums[i];
            }

            bestABCD[i] = Math.max(carry, take);
        }

        // If still impossible, return -1.
        return bestABCD[n - 1] == NEG_INF ? -1 : bestABCD[n - 1];
    }

    /**
     * Convenience wrapper that returns the answer as an int when it is safe to do so.
     *
     * This method is included for beginner-friendly usage, but the main algorithm
     * returns long because the expression can exceed int range:
     * each term may be as large as 1e9 in magnitude, and the total can reach 4e9.
     *
     * @param nums the input integer array
     * @return the maximum protected quadruple score as a long-compatible int cast result
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int maximumScoreAsInt(int[] nums) {
        long ans = maximumScore(nums);
        if (ans < Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }
        if (ans > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int) ans;
    }

    /**
     * Helper method to print an array in a readable format.
     *
     * @param nums the array to print
     * @return string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n) due to string construction
     */
    public String arrayToString(int[] nums) {
        return Arrays.toString(nums);
    }

    /**
     * Demonstrates the solution on sample-style inputs and a corrected version
     * of the inconsistent example narrative.
     *
     * Important note:
     * The first example text in the prompt is internally inconsistent:
     * for nums = [8, 1, 7, 2, 9, 0, 6], the quadruple (0, 2, 4, 6) has score 4,
     * not 24. Also, the text later references a different array
     * [8, -5, 7, -4, 9, -3, -2], for which the same indices produce 12, not 24.
     *
     * Therefore, this main method prints the actual algorithm outputs for the
     * provided arrays so the behavior is transparent and correct.
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(total input size of demonstrated arrays)
     * Space complexity: O(total input size of demonstrated arrays)
     */
    public static void main(String[] args) {
        Solution sol = new Solution();

        int[] example1 = {8, 1, 7, 2, 9, 0, 6};
        int[] example2 = {5, 4, 3, 2, 1};

        // This array appears to be what the prompt intended when discussing negatives,
        // though its stated score in the prompt is still inconsistent.
        int[] promptNegativeVariant = {8, -5, 7, -4, 9, -3, -2};

        // A custom example where the maximum is large because subtracting negatives helps.
        int[] custom = {8, -5, 7, -4, 9, -3, 6, -2};

        System.out.println("Input: " + sol.arrayToString(example1));
        System.out.println("Maximum protected quadruple score: " + sol.maximumScore(example1));
        System.out.println();

        System.out.println("Input: " + sol.arrayToString(example2));
        System.out.println("Maximum protected quadruple score: " + sol.maximumScore(example2));
        System.out.println();

        System.out.println("Input: " + sol.arrayToString(promptNegativeVariant));
        System.out.println("Maximum protected quadruple score: " + sol.maximumScore(promptNegativeVariant));
        System.out.println();

        System.out.println("Input: " + sol.arrayToString(custom));
        System.out.println("Maximum protected quadruple score: " + sol.maximumScore(custom));
    }
}