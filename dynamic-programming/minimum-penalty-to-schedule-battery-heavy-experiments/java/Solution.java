import java.util.*;

/*
Problem Title: Minimum Penalty to Schedule Battery-Heavy Experiments

Problem Description:
A research lab must run n experiments in a fixed order over n consecutive time slots.
For each slot i, the experiment scheduled there has a battery demand demand[i].

The lab may optionally activate a cooling cycle before some slots.
If a cooling cycle is activated immediately before slot i, the battery system is considered
reset for that slot, and the penalty contributed by slot i is simply demand[i].

If no cooling cycle is used before slot i, then slot i belongs to the current uninterrupted
run since the most recent cooling cycle, and its penalty is demand[i] multiplied by the
length of that current run.

Using a cooling cycle has a fixed cost resetCost, and you may use at most k cooling cycles
in total. The first slot starts with a fresh system automatically and does not require paying
resetCost.

Your task is to compute the minimum total penalty to execute all experiments.
The total penalty is the sum of per-slot penalties plus resetCost for every optional cooling
cycle you activate.

Formally, if the experiments are partitioned into contiguous groups, each group starts either
at slot 0 or immediately after a cooling cycle. For a group containing demands a[l..r], its
contribution is:
    sum((t - l + 1) * a[t]) for t from l to r
plus resetCost if l > 0.

Return the minimum possible total penalty.

Constraints:
- 1 <= n <= 3000
- 1 <= demand[i] <= 10^6
- 0 <= k <= min(200, n - 1)
- 1 <= resetCost <= 10^12
- The answer fits in a signed 64-bit integer.
*/

public class Solution {

    /**
     * Computes the minimum total penalty using dynamic programming optimized with
     * divide-and-conquer DP optimization.
     *
     * Core DP idea:
     * Let dp[g][i] be the minimum cost to cover the first i elements (indices 0..i-1)
     * using exactly g groups.
     *
     * Since every optional reset starts a new group, using at most k resets means using
     * at most k + 1 groups.
     *
     * Transition:
     * dp[g][i] = min over p < i:
     *      dp[g-1][p] + groupCost(p, i-1) + (p > 0 ? resetCost : 0)
     *
     * Here:
     * - p is the starting index of the last group
     * - groupCost(p, i-1) is the weighted sum inside that group
     *
     * We precompute prefix sums so groupCost can be evaluated in O(1).
     *
     * Then we rewrite the transition into a form suitable for divide-and-conquer optimization,
     * because the optimal split point is monotonic for this cost structure.
     *
     * @param demand array where demand[i] is the battery demand of slot i
     * @param k maximum number of optional cooling cycles allowed
     * @param resetCost fixed cost of each optional cooling cycle
     * @return minimum possible total penalty
     * Time complexity: O((k + 1) * n * log n)
     * Space complexity: O(n)
     */
    public long minimumPenalty(int[] demand, int k, long resetCost) {
        int n = demand.length;

        // We can use at most k resets, which means at most k + 1 groups.
        int maxGroups = Math.min(k + 1, n);

        // prefixA[i]   = sum of demand[0..i-1]
        // prefixWA[i]  = sum of (index+1) * demand[index] for index in [0..i-1]
        //
        // These allow O(1) computation of:
        // groupCost(l, r) = sum_{t=l..r} (t-l+1) * demand[t]
        //
        // Derivation:
        // (t-l+1) = (t+1) - l
        // So:
        // sum ((t+1) * demand[t]) - l * sum(demand[t])
        long[] prefixA = new long[n + 1];
        long[] prefixWA = new long[n + 1];
        for (int i = 0; i < n; i++) {
            prefixA[i + 1] = prefixA[i] + demand[i];
            prefixWA[i + 1] = prefixWA[i] + (long) (i + 1) * demand[i];
        }

        // dpPrev[i] = answer for first i elements using previous number of groups
        // dpCur[i]  = answer for first i elements using current number of groups
        long INF = Long.MAX_VALUE / 4;
        long[] dpPrev = new long[n + 1];
        long[] dpCur = new long[n + 1];
        Arrays.fill(dpPrev, INF);
        dpPrev[0] = 0;

        long answer = computeSingleGroupCost(0, n - 1, prefixA, prefixWA);

        // Try all possible numbers of groups from 1 to maxGroups.
        for (int groups = 1; groups <= maxGroups; groups++) {
            Arrays.fill(dpCur, INF);

            // Compute dpCur[1..n] using divide-and-conquer optimization.
            computeLayer(
                    1,
                    n,
                    0,
                    n - 1,
                    dpPrev,
                    dpCur,
                    prefixA,
                    prefixWA,
                    resetCost
            );

            // Since "at most k resets" means "at most k+1 groups",
            // we can take the minimum over all valid group counts.
            answer = Math.min(answer, dpCur[n]);

            long[] temp = dpPrev;
            dpPrev = dpCur;
            dpCur = temp;
        }

        return answer;
    }

    /**
     * Recursively computes one DP layer using divide-and-conquer optimization.
     *
     * We compute dpCur[mid] by searching the best split point p in [optL, optR].
     * Then recurse on left and right halves with narrowed optimal ranges.
     *
     * This optimization is valid because the argmin split point is monotonic for this
     * weighted interval cost.
     *
     * @param left left boundary of i values to compute
     * @param right right boundary of i values to compute
     * @param optL left boundary of candidate split points
     * @param optR right boundary of candidate split points
     * @param dpPrev DP values for previous group count
     * @param dpCur DP values for current group count
     * @param prefixA prefix sums of demands
     * @param prefixWA prefix sums of weighted demands
     * @param resetCost fixed cost of each optional reset
     * @return void
     * Time complexity: O((right - left + 1) * average searched range over recursion), overall O(n log n) per layer
     * Space complexity: O(log n) recursion stack
     */
    public void computeLayer(
            int left,
            int right,
            int optL,
            int optR,
            long[] dpPrev,
            long[] dpCur,
            long[] prefixA,
            long[] prefixWA,
            long resetCost
    ) {
        if (left > right) {
            return;
        }

        int mid = (left + right) >>> 1;

        long bestValue = Long.MAX_VALUE / 4;
        int bestSplit = -1;

        // The last group starts at p and ends at mid-1.
        // Therefore p must satisfy 0 <= p < mid.
        int upper = Math.min(optR, mid - 1);

        // Search all candidate split points in the allowed range.
        for (int p = optL; p <= upper; p++) {
            if (dpPrev[p] >= Long.MAX_VALUE / 8) {
                continue;
            }

            long candidate = dpPrev[p]
                    + computeSingleGroupCost(p, mid - 1, prefixA, prefixWA)
                    + (p > 0 ? resetCost : 0L);

            if (candidate < bestValue) {
                bestValue = candidate;
                bestSplit = p;
            }
        }

        dpCur[mid] = bestValue;

        // Recurse on left half:
        // optimal split for indices <= mid cannot exceed bestSplit
        computeLayer(left, mid - 1, optL, bestSplit, dpPrev, dpCur, prefixA, prefixWA, resetCost);

        // Recurse on right half:
        // optimal split for indices >= mid cannot be smaller than bestSplit
        computeLayer(mid + 1, right, bestSplit, optR, dpPrev, dpCur, prefixA, prefixWA, resetCost);
    }

    /**
     * Computes the weighted cost of one contiguous group demand[l..r]:
     * demand[l] * 1 + demand[l+1] * 2 + ... + demand[r] * (r-l+1)
     *
     * Using prefix sums:
     * groupCost(l, r) = (prefixWA[r+1] - prefixWA[l]) - l * (prefixA[r+1] - prefixA[l])
     *
     * @param l left index of the group
     * @param r right index of the group
     * @param prefixA prefix sums of demands
     * @param prefixWA prefix sums of weighted demands
     * @return weighted cost of the group
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public long computeSingleGroupCost(int l, int r, long[] prefixA, long[] prefixWA) {
        long sumA = prefixA[r + 1] - prefixA[l];
        long sumWA = prefixWA[r + 1] - prefixWA[l];
        return sumWA - (long) l * sumA;
    }

    /**
     * Demonstrates the solution on sample-style inputs.
     *
     * Note:
     * The problem statement's Example 1 explanation computes 26, although the listed
     * output says 27. The correct minimum is 26.
     *
     * For Example 2, the explanation values are inconsistent as well. The algorithm
     * below computes the true optimum according to the formal problem definition.
     *
     * @param args command-line arguments (unused)
     * @return void
     * Time complexity: O(1) for the demonstration itself, excluding solver calls
     * Space complexity: O(1), excluding solver internals
     */
    public static void main(String[] args) {
        Solution sol = new Solution();

        int[] demand1 = {4, 2, 7, 3};
        int k1 = 1;
        long resetCost1 = 5;
        long ans1 = sol.minimumPenalty(demand1, k1, resetCost1);
        System.out.println(ans1); // Correct result by formal definition: 26

        int[] demand2 = {9, 1, 1, 9, 1};
        int k2 = 2;
        long resetCost2 = 4;
        long ans2 = sol.minimumPenalty(demand2, k2, resetCost2);
        System.out.println(ans2);

        int[] demand3 = {5};
        int k3 = 0;
        long resetCost3 = 10;
        long ans3 = sol.minimumPenalty(demand3, k3, resetCost3);
        System.out.println(ans3); // 5
    }
}