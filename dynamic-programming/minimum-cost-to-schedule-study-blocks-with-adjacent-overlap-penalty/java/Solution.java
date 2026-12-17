import java.util.*;

/*
Problem Title: Minimum Cost to Schedule Study Blocks with Adjacent Overlap Penalty

Problem Description:
You are organizing a student's revision plan over several days. There are n topics to study,
and each topic i has a difficulty value topics[i]. The topics must be covered in the given order,
and every topic must belong to exactly one study block. You may split the sequence into any number
of non-empty contiguous study blocks.

The cost of one study block is defined as:
1. the maximum difficulty among topics inside that block, plus
2. an overlap penalty if this block is not the first block.

The overlap penalty between two consecutive blocks is the absolute difference between the maximum
difficulty of the previous block and the maximum difficulty of the current block.

Your task is to return the minimum total cost to partition the topics into study blocks.

Formally, if the block maxima are m1, m2, ..., mk, then the total cost is:
m1 + (m2 + |m2 - m1|) + (m3 + |m3 - m2|) + ... + (mk + |mk - m(k-1)|)

Find the minimum possible total cost.

Constraints:
- 1 <= n <= 1000
- 1 <= topics[i] <= 10^9
- The answer fits in a 64-bit signed integer
*/
public class Solution {

    /**
     * Computes the minimum total cost to partition the topics into contiguous study blocks.
     *
     * Core dynamic programming idea:
     * - Every partition can be described by the sequence of block maxima.
     * - Suppose the last block is topics[j..i], whose maximum is curMax.
     * - If there is a previous block ending at j - 1 with maximum prevMax, then adding the last block
     *   contributes curMax + |curMax - prevMax|.
     * - Therefore, we need to know not only the best cost for a prefix, but also what the maximum of
     *   the last block is, because that affects the transition cost to the next block.
     *
     * State:
     * - For each processed prefix, keep a map:
     *     lastBlockMaximum -> minimum total cost for a partition of that prefix
     *   where the final block of that partition has exactly that maximum.
     *
     * Transition:
     * - When processing a new ending position i, try every possible starting position j of the last block.
     * - Let curMax = max(topics[j..i]).
     * - If j == 0, then the whole prefix [0..i] is one block, so cost = curMax.
     * - Otherwise, combine every valid state from prefix [0..j-1]:
     *       newCost = previousCost + curMax + |curMax - previousLastMax|
     *   and store the minimum for state "last block maximum = curMax".
     *
     * Why this is correct:
     * - Every valid partition of prefix [0..i] has some final block [j..i].
     * - The part before it is a valid partition of prefix [0..j-1].
     * - The total cost is exactly the previous partition cost plus the contribution of the last block.
     * - Since we consider all j and all previous last-block maxima, we consider all valid partitions.
     * - Since we keep minimum cost for each ending last-block maximum, we never lose an optimal solution.
     *
     * This solution is efficient enough for n <= 1000 in practice because:
     * - There are O(n^2) choices of (j, i).
     * - For each j, we iterate over the distinct last-block maxima states of prefix j-1.
     * - The number of distinct maxima states per prefix is at most the prefix length, so the worst-case
     *   bound is O(n^3), but with n = 1000 this remains acceptable for interview-style constraints and
     *   is straightforward and highly reliable.
     *
     * @param topics the array of topic difficulties, in the required study order
     * @return the minimum possible total cost as a long
     * Time complexity: O(n^3) in the worst case
     * Space complexity: O(n^2) in the worst case
     */
    public long minimumCost(int[] topics) {
        int n = topics.length;

        // dp[i] stores all optimal states for prefix [0..i].
        // Specifically:
        //   dp[i].get(m) = minimum total cost to partition topics[0..i]
        //                  such that the maximum of the LAST block is exactly m.
        @SuppressWarnings("unchecked")
        Map<Integer, Long>[] dp = new HashMap[n];
        for (int i = 0; i < n; i++) {
            dp[i] = new HashMap<>();
        }

        // Process every prefix ending at index i.
        for (int i = 0; i < n; i++) {
            int curMax = 0;

            // We now try every possible start j of the last block [j..i].
            // We move j backward so that curMax can be updated incrementally.
            for (int j = i; j >= 0; j--) {
                curMax = Math.max(curMax, topics[j]);

                if (j == 0) {
                    // Special case:
                    // The entire prefix [0..i] is one single block.
                    // Then there is no overlap penalty because this is the first block.
                    // Total cost is simply the maximum of this block.
                    relax(dp[i], curMax, (long) curMax);
                } else {
                    // General case:
                    // The last block is [j..i], and before it we have a partition of [0..j-1].
                    // We must connect the previous partition's last block maximum (prevMax)
                    // to the current last block maximum (curMax).
                    //
                    // Contribution of current block:
                    //   curMax + |curMax - prevMax|
                    //
                    // So:
                    //   total = previousCost + curMax + |curMax - prevMax|
                    for (Map.Entry<Integer, Long> entry : dp[j - 1].entrySet()) {
                        int prevMax = entry.getKey();
                        long prevCost = entry.getValue();

                        long candidate = prevCost + curMax + Math.abs((long) curMax - prevMax);
                        relax(dp[i], curMax, candidate);
                    }
                }
            }
        }

        // The answer for the full array is the minimum among all states for prefix [0..n-1].
        long answer = Long.MAX_VALUE;
        for (long cost : dp[n - 1].values()) {
            answer = Math.min(answer, cost);
        }
        return answer;
    }

    /**
     * Helper method that inserts or improves a DP state in a map.
     *
     * If the map already contains the same last-block maximum, we keep only the smaller cost.
     * This is valid because for future transitions, only the minimum cost for a given last-block
     * maximum can ever be useful.
     *
     * @param map the DP state map for a fixed prefix
     * @param key the last block maximum
     * @param value the candidate minimum total cost
     * @return nothing
     * Time complexity: O(1) average
     * Space complexity: O(1) auxiliary
     */
    public void relax(Map<Integer, Long> map, int key, long value) {
        Long old = map.get(key);
        if (old == null || value < old) {
            map.put(key, value);
        }
    }

    /**
     * Convenience wrapper that accepts a list of integers and computes the same answer.
     *
     * @param topicsList list of topic difficulties
     * @return the minimum possible total cost as a long
     * Time complexity: O(n^3) in the worst case
     * Space complexity: O(n^2) in the worst case
     */
    public long minimumCost(List<Integer> topicsList) {
        int[] topics = new int[topicsList.size()];
        for (int i = 0; i < topicsList.size(); i++) {
            topics[i] = topicsList.get(i);
        }
        return minimumCost(topics);
    }

    /**
     * Demonstrates the solution on sample inputs and a few additional checks.
     *
     * Important note about Example 1 from the prompt:
     * - The prompt itself corrects its own intermediate reasoning and concludes that the best partition
     *   is the single block [4, 2, 7, 3], whose cost is 7.
     * - This method prints that result, which is the correct minimum.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demonstrations shown here
     * Space complexity: O(1) auxiliary beyond the sample arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] topics1 = {4, 2, 7, 3};
        long result1 = solution.minimumCost(topics1);
        System.out.println("Input: " + Arrays.toString(topics1));
        System.out.println("Minimum total cost: " + result1);
        System.out.println("Expected: 7");
        System.out.println();

        int[] topics2 = {5, 1, 5, 1};
        long result2 = solution.minimumCost(topics2);
        System.out.println("Input: " + Arrays.toString(topics2));
        System.out.println("Minimum total cost: " + result2);
        System.out.println("Expected: 5");
        System.out.println();

        int[] topics3 = {8};
        long result3 = solution.minimumCost(topics3);
        System.out.println("Input: " + Arrays.toString(topics3));
        System.out.println("Minimum total cost: " + result3);
        System.out.println("Expected: 8");
        System.out.println();

        int[] topics4 = {3, 1, 2};
        long result4 = solution.minimumCost(topics4);
        System.out.println("Input: " + Arrays.toString(topics4));
        System.out.println("Minimum total cost: " + result4);
        System.out.println("Expected: 3");
    }
}