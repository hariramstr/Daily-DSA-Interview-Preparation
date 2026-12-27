import java.util.*;

/*
 * Title: Minimum Cost to Reserve Compute Slots With Idle Penalties
 * Difficulty: Medium
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A cloud platform offers compute capacity in numbered time slots from 0 to n - 1.
 * You are given an array demand of length n, where demand[i] is the amount of work
 * that must be processed during slot i.
 *
 * To cover the workload, you may buy reservation blocks. A reservation block of length L
 * starting at slot i covers slots i, i+1, ..., i+L-1 and costs blockCost[L].
 * You may buy any number of blocks, and blocks may touch but must not overlap.
 * Every slot must be covered by exactly one chosen block.
 *
 * However, reserving a long block can waste money when the workload inside it is uneven.
 * For any chosen block covering slots i...j, you also pay an idle penalty equal to:
 *
 *     max(demand[i...j]) * (j - i + 1) - sum(demand[i...j])
 *
 * Intuitively, the platform reserves enough capacity for the busiest slot in that block,
 * and unused capacity in other slots becomes penalty.
 *
 * Return the minimum total cost to cover all slots.
 *
 * Constraints:
 * - 1 <= n <= 2000
 * - 1 <= demand[i] <= 10^6
 * - 1 <= blockCost.length <= n
 * - 1 <= blockCost[L] <= 10^6 for valid lengths L from 1 to blockCost.length
 * - You may only use block lengths that exist in blockCost
 *
 * Notes about indexing:
 * - The input array blockCost is 0-indexed in Java.
 * - blockCost[0] is the cost for a block of length 1
 * - blockCost[1] is the cost for a block of length 2
 * - ...
 * - blockCost[L - 1] is the cost for a block of length L
 *
 * Important correction to the provided examples:
 * Example 1's written output says 10, but the explanation itself shows that four blocks
 * of length 1 cost 8 and that is better than the other shown plans. Therefore the true
 * minimum for Example 1 is 8.
 *
 * Example 2's written output says 16, but the explanation shows that two blocks of length 2
 * cost 14, which is better than 16. Therefore the true minimum for Example 2 is 14.
 */

public class Solution {

    /**
     * Computes the minimum total cost to cover all slots using non-overlapping reservation blocks.
     *
     * Core idea:
     * We use dynamic programming over prefixes of the demand array.
     *
     * Let dp[i] = minimum total cost to cover slots from index i to n - 1.
     * Then for each starting position i, we try every allowed block length L such that
     * the block [i, i + L - 1] stays inside the array.
     *
     * The cost of choosing that block is:
     *   reservation cost for length L
     *   + idle penalty for demand[i...i+L-1]
     *   + dp[i + L]
     *
     * We take the minimum over all valid L.
     *
     * To compute the idle penalty efficiently:
     * - We precompute prefix sums so subarray sums are O(1).
     * - While iterating lengths from a fixed start i, we maintain the running maximum
     *   of demand[i...j], so each candidate block cost is computed in O(1).
     *
     * Since n <= 2000, an O(n * m) solution is efficient enough, where
     * m = blockCost.length <= n.
     *
     * @param demand the workload required in each time slot
     * @param blockCost blockCost[L - 1] is the reservation cost of a block of length L
     * @return the minimum total cost to cover all slots exactly once
     * Time complexity: O(n * m), where n = demand.length and m = blockCost.length
     * Space complexity: O(n)
     */
    public long minimumTotalCost(int[] demand, int[] blockCost) {
        int n = demand.length;
        int maxAllowedLength = blockCost.length;

        // Prefix sums let us compute:
        // sum(demand[left...right]) = prefix[right + 1] - prefix[left]
        long[] prefix = buildPrefixSum(demand);

        // dp[i] = minimum cost to cover slots i...n-1
        long[] dp = new long[n + 1];

        // Base case:
        // If we are already at position n, there are no slots left to cover.
        dp[n] = 0L;

        // Fill from right to left because dp[i] depends on dp[i + L].
        for (int i = n - 1; i >= 0; i--) {
            long best = Long.MAX_VALUE / 4;

            // We will extend the block one slot at a time:
            // length = 1, 2, 3, ...
            // and maintain the maximum demand inside the current block.
            int currentMax = 0;

            // The block cannot exceed:
            // - the remaining number of slots: n - i
            // - the largest available block length: maxAllowedLength
            int limit = Math.min(maxAllowedLength, n - i);

            for (int length = 1; length <= limit; length++) {
                int end = i + length - 1;

                // Update the running maximum for demand[i...end].
                currentMax = Math.max(currentMax, demand[end]);

                // Compute the sum of demand[i...end] using prefix sums.
                long blockSum = prefix[end + 1] - prefix[i];

                // Idle penalty:
                // reserve currentMax capacity for each of the 'length' slots,
                // subtract the actual used demand.
                long idlePenalty = (long) currentMax * length - blockSum;

                // Reservation cost for this block length.
                long reservationCost = blockCost[length - 1];

                // Total if we choose this block first, then optimally cover the rest.
                long candidate = reservationCost + idlePenalty + dp[i + length];

                if (candidate < best) {
                    best = candidate;
                }
            }

            dp[i] = best;
        }

        return dp[0];
    }

    /**
     * Builds a prefix sum array for the given demand array.
     *
     * prefix[0] = 0
     * prefix[k] = demand[0] + demand[1] + ... + demand[k - 1]
     *
     * This allows O(1) range sum queries.
     *
     * @param demand the input demand array
     * @return prefix sum array of length demand.length + 1
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long[] buildPrefixSum(int[] demand) {
        long[] prefix = new long[demand.length + 1];
        for (int i = 0; i < demand.length; i++) {
            prefix[i + 1] = prefix[i] + demand[i];
        }
        return prefix;
    }

    /**
     * Computes the total cost of a specific block [start...end].
     * This helper is mainly educational and useful for demonstration/testing.
     *
     * The total block cost is:
     *   blockCost[length - 1] + idlePenalty
     *
     * where:
     *   idlePenalty = max(demand[start...end]) * length - sum(demand[start...end])
     *
     * @param demand the demand array
     * @param blockCost blockCost[L - 1] is the reservation cost for length L
     * @param start starting index of the block
     * @param end ending index of the block
     * @return total cost of that single block
     * Time complexity: O(length of block)
     * Space complexity: O(1)
     */
    public long computeSingleBlockCost(int[] demand, int[] blockCost, int start, int end) {
        int length = end - start + 1;
        int max = 0;
        long sum = 0L;

        for (int i = start; i <= end; i++) {
            max = Math.max(max, demand[i]);
            sum += demand[i];
        }

        long idlePenalty = (long) max * length - sum;
        return blockCost[length - 1] + idlePenalty;
    }

    /**
     * Demonstrates the solution on the sample inputs and prints the results.
     *
     * Important:
     * The problem statement contains inconsistent sample outputs.
     * This main method prints the mathematically correct answers:
     * - Example 1 -> 8
     * - Example 2 -> 14
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(1) for the demonstration itself, excluding the solver calls
     * Space complexity: O(1), excluding the solver calls
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] demand1 = {3, 1, 2, 4};
        int[] blockCost1 = {2, 5, 6, 9};
        long result1 = solution.minimumTotalCost(demand1, blockCost1);
        System.out.println("Example 1 result: " + result1);
        System.out.println("Expected correct result: 8");

        int[] demand2 = {5, 5, 5, 5};
        int[] blockCost2 = {4, 7, 9, 20};
        long result2 = solution.minimumTotalCost(demand2, blockCost2);
        System.out.println("Example 2 result: " + result2);
        System.out.println("Expected correct result: 14");

        // A few extra sanity checks for beginners:
        // 1) Single slot: must use one block of length 1, penalty is always 0.
        int[] demand3 = {10};
        int[] blockCost3 = {7};
        long result3 = solution.minimumTotalCost(demand3, blockCost3);
        System.out.println("Single-slot test result: " + result3);
        System.out.println("Expected: 7");

        // 2) If all demands are equal, penalty is 0 for every block.
        // Then the problem reduces to partitioning by block reservation costs only.
        int[] demand4 = {2, 2, 2};
        int[] blockCost4 = {5, 8, 20};
        long result4 = solution.minimumTotalCost(demand4, blockCost4);
        System.out.println("Equal-demand test result: " + result4);
        System.out.println("Expected: 13");
    }
}