import java.util.*;

/*
Problem Title: Maximum Score From Choosing a Buffered Quadruple

Problem Description:
You are given an integer array nums of length n. A trading system wants to choose four indices
a, b, c, and d such that a < b < c < d, and there is at least one unused element between every
consecutive chosen index. In other words:

    b - a >= 2
    c - b >= 2
    d - c >= 2

Such a selection is called a buffered quadruple.

The score of a buffered quadruple is defined as:

    nums[a] - nums[b] + nums[c] - nums[d]

Return the maximum possible score among all valid buffered quadruples.

If no buffered quadruple exists, return -1.

Constraints:
- 1 <= n <= 200000
- -10^9 <= nums[i] <= 10^9

Examples:
Example 1:
Input: nums = [8, 1, 7, 2, 9, 3, 4]
Output: 11

Example 2:
Input: nums = [5, -2, 4, -1, 6, -3, 2, -5]
Output: 18

Approach Overview:
We must maximize:

    nums[a] - nums[b] + nums[c] - nums[d]

with spacing constraints:
    a <= b - 2
    b <= c - 2
    c <= d - 2

A direct O(n^4) search is impossible for n up to 200000.

We build the answer in stages using dynamic programming / prefix best values:

1. bestA[i]
   = maximum value of nums[a] for any a in [0..i]

2. bestAB[i]
   = maximum value of nums[a] - nums[b] for valid a, b with b <= i
   To choose b = i, a must be <= i - 2, so candidate is bestA[i - 2] - nums[i].

3. bestABC[i]
   = maximum value of nums[a] - nums[b] + nums[c] for valid a, b, c with c <= i
   To choose c = i, b must be <= i - 2, so candidate is bestAB[i - 2] + nums[i].

4. answer
   For each d, c must be <= d - 2, so candidate is bestABC[d - 2] - nums[d].

Each stage is computed in O(n), so the full solution is O(n) time and O(n) space.
*/
public class Solution {

    /**
     * Computes the maximum score of a buffered quadruple.
     *
     * A buffered quadruple consists of indices (a, b, c, d) such that:
     * - a < b < c < d
     * - b - a >= 2
     * - c - b >= 2
     * - d - c >= 2
     *
     * The score is:
     * nums[a] - nums[b] + nums[c] - nums[d]
     *
     * If no valid buffered quadruple exists, this method returns -1.
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     *
     * @param nums the input integer array
     * @return the maximum possible score among all valid buffered quadruples, or -1 if none exists
     */
    public long maximumScore(int[] nums) {
        int n = nums.length;

        // The smallest valid quadruple with gaps of at least 2 is:
        // a, a+2, a+4, a+6
        // So we need at least 7 elements.
        if (n < 7) {
            return -1;
        }

        // We use a very small sentinel value to represent "impossible / not yet formed".
        long NEG_INF = Long.MIN_VALUE / 4;

        // ------------------------------------------------------------
        // Step 1: bestA[i]
        // ------------------------------------------------------------
        // bestA[i] = maximum value of nums[a] where a is chosen from [0..i]
        //
        // This is simply a prefix maximum over nums.
        // Later, when choosing b at position i, we need a <= i - 2.
        // Then the best possible nums[a] is bestA[i - 2].
        long[] bestA = new long[n];
        bestA[0] = nums[0];
        for (int i = 1; i < n; i++) {
            bestA[i] = Math.max(bestA[i - 1], nums[i]);
        }

        // ------------------------------------------------------------
        // Step 2: bestAB[i]
        // ------------------------------------------------------------
        // bestAB[i] = maximum value of nums[a] - nums[b]
        // for all valid pairs (a, b) with b <= i and b - a >= 2.
        //
        // Transition:
        // - Either we do not use index i as b, so bestAB[i] = bestAB[i - 1]
        // - Or we use b = i, then a must be <= i - 2
        //   best candidate = bestA[i - 2] - nums[i]
        long[] bestAB = new long[n];
        Arrays.fill(bestAB, NEG_INF);

        for (int i = 0; i < n; i++) {
            if (i > 0) {
                bestAB[i] = bestAB[i - 1];
            }

            if (i >= 2) {
                long candidate = bestA[i - 2] - nums[i];
                bestAB[i] = Math.max(bestAB[i], candidate);
            }
        }

        // ------------------------------------------------------------
        // Step 3: bestABC[i]
        // ------------------------------------------------------------
        // bestABC[i] = maximum value of nums[a] - nums[b] + nums[c]
        // for all valid triples (a, b, c) with c <= i and the required gaps.
        //
        // Transition:
        // - Either we do not use index i as c, so bestABC[i] = bestABC[i - 1]
        // - Or we use c = i, then b must be <= i - 2
        //   Therefore the best previous pair value is bestAB[i - 2]
        //   candidate = bestAB[i - 2] + nums[i]
        long[] bestABC = new long[n];
        Arrays.fill(bestABC, NEG_INF);

        for (int i = 0; i < n; i++) {
            if (i > 0) {
                bestABC[i] = bestABC[i - 1];
            }

            if (i >= 2 && bestAB[i - 2] != NEG_INF) {
                long candidate = bestAB[i - 2] + nums[i];
                bestABC[i] = Math.max(bestABC[i], candidate);
            }
        }

        // ------------------------------------------------------------
        // Step 4: choose d and finalize the answer
        // ------------------------------------------------------------
        // For each possible d, c must be <= d - 2.
        // So the best valid triple before d is bestABC[d - 2].
        //
        // candidate score = bestABC[d - 2] - nums[d]
        long answer = NEG_INF;

        for (int d = 0; d < n; d++) {
            if (d >= 2 && bestABC[d - 2] != NEG_INF) {
                long candidate = bestABC[d - 2] - nums[d];
                answer = Math.max(answer, candidate);
            }
        }

        return answer == NEG_INF ? -1 : answer;
    }

    /**
     * Convenience wrapper that accepts a list of integers and computes the same answer.
     *
     * Time complexity: O(n)
     * Space complexity: O(n)
     *
     * @param numsList the input numbers as a list
     * @return the maximum possible score among all valid buffered quadruples, or -1 if none exists
     */
    public long maximumScore(List<Integer> numsList) {
        int[] nums = new int[numsList.size()];
        for (int i = 0; i < numsList.size(); i++) {
            nums[i] = numsList.get(i);
        }
        return maximumScore(nums);
    }

    /**
     * Demonstrates the solution on sample inputs and a few extra checks.
     *
     * Time complexity: O(total input size across demonstrations)
     * Space complexity: O(n) per demonstration call
     *
     * @param args command-line arguments (not used)
     * @return nothing
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] nums1 = {8, 1, 7, 2, 9, 3, 4};
        int[] nums2 = {5, -2, 4, -1, 6, -3, 2, -5};
        int[] nums3 = {1, 2, 3, 4, 5, 6}; // too short for a valid buffered quadruple
        int[] nums4 = {10, 0, -5, 0, 7, 0, -2};

        System.out.println(solution.maximumScore(nums1));
        System.out.println(solution.maximumScore(nums2));
        System.out.println(solution.maximumScore(nums3));
        System.out.println(solution.maximumScore(nums4));
    }
}