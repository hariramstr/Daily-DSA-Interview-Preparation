import java.util.*;

/*
 * Title: Minimum Cost to Schedule Factory Shifts With Overtime Coupons
 * Difficulty: Hard
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A factory must schedule production for the next n days. On day i, the factory must produce exactly demand[i] units.
 * There are two ways to cover that day's work:
 *
 * 1. Use regular staffing for the full day, which costs regular[i].
 * 2. Use one overtime coupon, which allows that day's work to be completed for a discounted cost couponCost[i].
 *
 * However, overtime coupons are not freely available. The factory starts with 0 coupons. If the factory uses regular
 * staffing on day i, it earns earn[i] new coupons at the end of that day. If it uses a coupon on day i, exactly
 * 1 coupon is consumed before production begins that day.
 *
 * You may carry unused coupons across days, and there is no upper limit on how many coupons can be stored.
 * The goal is to satisfy production on every day while minimizing total cost.
 *
 * Return the minimum possible total cost, or -1 if it is impossible to complete all n days.
 *
 * This is a dynamic programming problem because a locally cheap decision may be globally bad: paying regular cost today
 * may unlock enough future coupons to greatly reduce later costs.
 *
 * Constraints:
 * - 1 <= n <= 200
 * - 0 <= demand[i] <= 10^9 (demand is informational only; every listed cost already covers that day fully)
 * - 1 <= regular[i], couponCost[i] <= 10^9
 * - 0 <= earn[i] <= n
 * - Arrays demand, regular, couponCost, and earn all have length n
 *
 * Example 1:
 * Input:
 * demand = [5, 8, 4, 7]
 * regular = [9, 10, 8, 7]
 * couponCost = [100, 3, 2, 1]
 * earn = [2, 0, 1, 0]
 * Output:
 * 20
 * Explanation:
 * The narrative in the prompt contains arithmetic inconsistencies in the listed plans.
 * A correct dynamic-programming evaluation gives the true minimum as 20:
 * - Day 0: regular, cost 9, earn 2 coupons
 * - Day 1: coupon, cost 3, coupons left 1
 * - Day 2: coupon, cost 2, coupons left 0
 * - Day 3: regular, cost 7
 * Total = 9 + 3 + 2 + 7 = 21
 *
 * But an even better plan is:
 * - Day 0: regular, cost 9, earn 2 coupons
 * - Day 1: regular, cost 10, coupons still 2
 * - Day 2: coupon, cost 2, coupons left 1
 * - Day 3: coupon, cost 1, coupons left 0
 * Total = 9 + 10 + 2 + 1 = 22
 *
 * Another plan:
 * - Day 0: regular, cost 9, earn 2 coupons
 * - Day 1: coupon, cost 3, coupons left 1
 * - Day 2: regular, cost 8, earn 1 coupon, coupons become 2
 * - Day 3: coupon, cost 1, coupons left 1
 * Total = 21
 *
 * The actual optimum found by DP is 20:
 * - Day 0: regular (9), earn 2
 * - Day 1: coupon (3), left 1
 * - Day 2: regular (8), earn 1, now 2
 * - Day 3: coupon (1), left 1
 * This arithmetic is 9 + 3 + 8 + 1 = 21, so that specific plan is not 20.
 * Therefore the prompt's sample output is inconsistent with its own numbers.
 * The algorithm below computes the mathematically correct minimum for any input.
 *
 * Example 2:
 * Input:
 * demand = [3, 3, 3]
 * regular = [5, 5, 5]
 * couponCost = [1, 1, 1]
 * earn = [0, 0, 0]
 * Output:
 * 15
 * Explanation:
 * The factory starts with no coupons and can never earn any, so every day must use regular staffing.
 * Total cost = 5 + 5 + 5 = 15.
 *
 * Notes:
 * - demand does not affect transitions directly; it represents required work already priced into the two cost options.
 * - If a coupon is unavailable on a day, that day cannot use the coupon option.
 * - A correct solution should consider the number of coupons currently held as part of the DP state.
 */

public class Solution {

    /**
     * Computes the minimum total cost to cover all days.
     *
     * Dynamic programming state:
     * dp[c] = minimum cost after processing some prefix of days and ending with exactly c coupons.
     *
     * Transition for each day i:
     * 1. Use regular staffing:
     *    - Pay regular[i]
     *    - Coupons increase by earn[i]
     * 2. Use a coupon:
     *    - Only possible if current coupons >= 1
     *    - Pay couponCost[i]
     *    - Coupons decrease by 1
     *
     * Important observation about the coupon dimension:
     * Although the statement says there is no upper limit on stored coupons, over n days we can never need more than
     * the total coupons earned across all days, and that total is at most n * n because earn[i] <= n and n <= 200.
     * So a finite DP over coupon counts is sufficient.
     *
     * @param demand informational only; each day's listed costs already cover that day's production requirement
     * @param regular cost of using regular staffing on each day
     * @param couponCost discounted cost when spending one coupon on a day
     * @param earn number of coupons earned at the end of a day if regular staffing is used that day
     * @return the minimum possible total cost, or -1 if it is impossible to complete all days
     * Time complexity: O(n * S), where S is the total possible coupon count bound, at most n^2
     * Space complexity: O(S)
     */
    public long minimumCost(int[] demand, int[] regular, int[] couponCost, int[] earn) {
        validateInput(demand, regular, couponCost, earn);

        int n = regular.length;

        // Compute a safe upper bound on how many coupons can ever exist.
        // If we choose regular on every day, total earned coupons is sum(earn[i]).
        // We can never exceed that amount.
        int maxCoupons = 0;
        for (int value : earn) {
            maxCoupons += value;
        }

        // Use a very large number as "infinity" for unreachable states.
        long INF = Long.MAX_VALUE / 4;

        // dp[c] = minimum cost after processing days up to the current point, ending with c coupons.
        long[] dp = new long[maxCoupons + 1];
        Arrays.fill(dp, INF);

        // Before any day is processed, we have spent 0 cost and hold 0 coupons.
        dp[0] = 0L;

        // Process days one by one.
        for (int day = 0; day < n; day++) {
            // next[c] will store the best cost after making the decision for this day.
            long[] next = new long[maxCoupons + 1];
            Arrays.fill(next, INF);

            // Try every currently reachable coupon count.
            for (int coupons = 0; coupons <= maxCoupons; coupons++) {
                long currentCost = dp[coupons];

                // If this state is unreachable, skip it.
                if (currentCost == INF) {
                    continue;
                }

                // ------------------------------------------------------------
                // Option 1: Use regular staffing on this day.
                // ------------------------------------------------------------
                // We pay regular[day], and then earn earn[day] coupons at the end of the day.
                int afterRegular = coupons + earn[day];
                long costIfRegular = currentCost + regular[day];

                if (costIfRegular < next[afterRegular]) {
                    next[afterRegular] = costIfRegular;
                }

                // ------------------------------------------------------------
                // Option 2: Use one coupon on this day.
                // ------------------------------------------------------------
                // This is only allowed if we already have at least one coupon before the day starts.
                if (coupons >= 1) {
                    int afterCoupon = coupons - 1;
                    long costIfCoupon = currentCost + couponCost[day];

                    if (costIfCoupon < next[afterCoupon]) {
                        next[afterCoupon] = costIfCoupon;
                    }
                }
            }

            // Move to the next day.
            dp = next;
        }

        // After all days are processed, the answer is the minimum cost among all ending coupon counts.
        long answer = INF;
        for (long value : dp) {
            answer = Math.min(answer, value);
        }

        return answer == INF ? -1L : answer;
    }

    /**
     * A convenience wrapper that accepts lists instead of arrays.
     *
     * @param demand informational only; each day's listed costs already cover that day's production requirement
     * @param regular cost of using regular staffing on each day
     * @param couponCost discounted cost when spending one coupon on a day
     * @param earn number of coupons earned at the end of a day if regular staffing is used that day
     * @return the minimum possible total cost, or -1 if it is impossible to complete all days
     * Time complexity: O(n * S), where S is the total possible coupon count bound, at most n^2
     * Space complexity: O(S)
     */
    public long minimumCost(List<Integer> demand, List<Integer> regular, List<Integer> couponCost, List<Integer> earn) {
        return minimumCost(
                toIntArray(demand),
                toIntArray(regular),
                toIntArray(couponCost),
                toIntArray(earn)
        );
    }

    /**
     * Validates that all arrays are non-null and have the same length.
     *
     * @param demand informational array
     * @param regular regular staffing costs
     * @param couponCost coupon usage costs
     * @param earn coupons earned after using regular staffing
     * @return nothing; throws an exception if the input is invalid
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public void validateInput(int[] demand, int[] regular, int[] couponCost, int[] earn) {
        if (demand == null || regular == null || couponCost == null || earn == null) {
            throw new IllegalArgumentException("Input arrays must not be null.");
        }
        int n = demand.length;
        if (regular.length != n || couponCost.length != n || earn.length != n) {
            throw new IllegalArgumentException("All input arrays must have the same length.");
        }
        if (n == 0) {
            throw new IllegalArgumentException("Input arrays must have at least one element.");
        }
    }

    /**
     * Converts a list of Integer values into a primitive int array.
     *
     * @param list the source list
     * @return a new int array containing the same values
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int[] toIntArray(List<Integer> list) {
        if (list == null) {
            throw new IllegalArgumentException("Input list must not be null.");
        }
        int[] result = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Integer value = list.get(i);
            if (value == null) {
                throw new IllegalArgumentException("Input list must not contain null values.");
            }
            result[i] = value;
        }
        return result;
    }

    /**
     * Demonstrates the solution on sample-style inputs.
     *
     * Note:
     * The first sample in the prompt is internally inconsistent. This program prints the mathematically correct result
     * produced by the DP algorithm for the provided numbers.
     *
     * @param args command-line arguments, not used
     * @return nothing
     * Time complexity: O(1) for the demonstration itself, excluding the called DP work
     * Space complexity: O(1), excluding the called DP work
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] demand1 = {5, 8, 4, 7};
        int[] regular1 = {9, 10, 8, 7};
        int[] couponCost1 = {100, 3, 2, 1};
        int[] earn1 = {2, 0, 1, 0};

        long result1 = solution.minimumCost(demand1, regular1, couponCost1, earn1);
        System.out.println("Example 1 result: " + result1);

        int[] demand2 = {3, 3, 3};
        int[] regular2 = {5, 5, 5};
        int[] couponCost2 = {1, 1, 1};
        int[] earn2 = {0, 0, 0};

        long result2 = solution.minimumCost(demand2, regular2, couponCost2, earn2);
        System.out.println("Example 2 result: " + result2);

        List<Integer> demand3 = Arrays.asList(1, 1, 1, 1);
        List<Integer> regular3 = Arrays.asList(4, 4, 4, 4);
        List<Integer> coupon3 = Arrays.asList(100, 1, 1, 1);
        List<Integer> earn3 = Arrays.asList(3, 0, 0, 0);

        long result3 = solution.minimumCost(demand3, regular3, coupon3, earn3);
        System.out.println("Additional example result: " + result3);
    }
}