import java.util.*;

/*
 * Title: Minimum Hub Radius for Drone Recharge Stops
 * Difficulty: Hard
 * Topic: Binary Search
 *
 * Problem Description:
 * A logistics company operates drones along a straight desert corridor. There are n delivery
 * checkpoints positioned on the x-axis, given in strictly increasing order by the array checkpoints.
 * The company may build at most k recharge hubs, and every hub can be placed at any real-valued
 * position on the same line. A drone checkpoint is considered covered if its distance to at least
 * one hub is at most R, where R is the hub service radius.
 *
 * Your task is to compute the minimum possible value of R such that all checkpoints can be covered
 * using at most k hubs.
 *
 * This is an optimization problem: you are not asked to output hub locations, only the smallest
 * feasible radius. The answer should be returned as an integer if all checkpoint positions are
 * integers and the optimal radius is an integer; otherwise, assume the judge accepts a floating-point
 * answer within 1e-6 absolute error.
 *
 * A common approach is to binary search on the answer R and, for each candidate radius, greedily
 * determine how many hubs are required. If a hub is placed to cover the leftmost uncovered checkpoint
 * as far to the right as possible, it covers a continuous interval of length 2 * R.
 *
 * Constraints:
 * - 1 <= n <= 2 * 10^5
 * - 1 <= k <= n
 * - 0 <= checkpoints[i] <= 10^9
 * - checkpoints is strictly increasing
 *
 * Example 1:
 * Input: checkpoints = [1, 2, 8, 12, 17], k = 2
 * Output: 4
 * Explanation: Place one hub near 5 to cover checkpoints 1, 2, and 8, and another near 13 to cover
 * 12 and 17. Radius 4 is sufficient. No smaller integer radius can cover all checkpoints with only 2 hubs.
 *
 * Example 2:
 * Input: checkpoints = [0, 4, 7, 11, 20], k = 3
 * Output: 2
 * Explanation: One optimal placement is hubs centered at 2, 9, and 20. Their radius-2 coverage
 * intervals are [0,4], [7,11], and [18,22], which cover all checkpoints. Radius 1.999... would fail
 * because checkpoint gaps force at least 4 hubs.
 */

public class Solution {

    /**
     * Computes the minimum possible hub radius needed to cover all checkpoints using at most k hubs.
     *
     * The method uses binary search on the answer:
     * 1. If a radius R is feasible, then any larger radius is also feasible.
     * 2. If a radius R is not feasible, then any smaller radius is also not feasible.
     *
     * This monotonic behavior makes binary search valid.
     *
     * @param checkpoints strictly increasing checkpoint positions on the x-axis
     * @param k maximum number of hubs allowed
     * @return the minimum feasible radius as a double; if the true answer is an integer,
     *         the returned value will be extremely close to that integer
     * Time complexity: O(n * log M), where M is the search range / precision factor
     * Space complexity: O(1)
     */
    public double minHubRadius(int[] checkpoints, int k) {
        int n = checkpoints.length;

        // Edge case:
        // If we are allowed at least one hub per checkpoint, radius 0 is enough,
        // because each hub can be placed exactly at a checkpoint.
        if (k >= n) {
            return 0.0;
        }

        // Lower bound for radius:
        // Radius can never be negative, so start from 0.
        double left = 0.0;

        // Upper bound for radius:
        // In the worst case, one hub covers everything.
        // If we place one hub at the midpoint of the first and last checkpoint,
        // the needed radius is half of the total span.
        double right = (checkpoints[n - 1] - checkpoints[0]) / 2.0;

        // We perform enough iterations to guarantee precision better than 1e-6.
        // 60 iterations is more than enough for double precision in this range.
        for (int iteration = 0; iteration < 60; iteration++) {
            double mid = left + (right - left) / 2.0;

            // If radius "mid" is enough to cover all checkpoints with at most k hubs,
            // then try to shrink the answer by moving the right boundary down.
            if (canCover(checkpoints, k, mid)) {
                right = mid;
            } else {
                // Otherwise, radius "mid" is too small, so we must increase it.
                left = mid;
            }
        }

        // "right" is the smallest feasible value found by binary search.
        return right;
    }

    /**
     * Checks whether all checkpoints can be covered using at most k hubs,
     * assuming every hub has service radius r.
     *
     * Greedy idea:
     * - Start from the leftmost uncovered checkpoint.
     * - To maximize coverage, place a hub as far right as possible while still covering that checkpoint.
     *   If the checkpoint is at position x, the best hub center is x + r.
     * - That hub then covers up to x + 2r.
     * - Skip all checkpoints within that covered range.
     * - Repeat until all checkpoints are covered.
     *
     * This greedy strategy is optimal for a fixed radius because each hub should cover as much
     * as possible to the right once the leftmost uncovered checkpoint is chosen.
     *
     * @param checkpoints strictly increasing checkpoint positions
     * @param k maximum number of hubs allowed
     * @param r candidate radius to test
     * @return true if all checkpoints can be covered with at most k hubs, otherwise false
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public boolean canCover(int[] checkpoints, int k, double r) {
        int n = checkpoints.length;

        // Count how many hubs we actually use under the greedy strategy.
        int hubsUsed = 0;

        // Pointer to the first checkpoint not yet covered.
        int i = 0;

        // Small epsilon to avoid floating-point boundary issues when a checkpoint
        // lies extremely close to the coverage limit.
        double eps = 1e-12;

        // Continue until every checkpoint is covered.
        while (i < n) {
            hubsUsed++;

            // If we already exceeded the allowed number of hubs,
            // we can stop early and report failure.
            if (hubsUsed > k) {
                return false;
            }

            // Let x be the leftmost uncovered checkpoint.
            double x = checkpoints[i];

            // Best greedy placement:
            // Put the hub center at x + r.
            // Then the hub covers from (x + r - r) = x
            // up to (x + r + r) = x + 2r.
            double coverRight = x + 2.0 * r;

            // Skip every checkpoint that lies within this hub's coverage interval.
            // Because checkpoints are sorted, once one checkpoint is outside coverRight,
            // all later checkpoints are also outside.
            while (i < n && checkpoints[i] <= coverRight + eps) {
                i++;
            }
        }

        // If we finished scanning all checkpoints without exceeding k hubs,
        // then radius r is feasible.
        return true;
    }

    /**
     * Convenience method that returns the answer as a nicely formatted string.
     *
     * If the computed answer is extremely close to an integer, this method returns
     * that integer without decimal places. Otherwise, it returns a decimal string.
     *
     * @param checkpoints strictly increasing checkpoint positions
     * @param k maximum number of hubs allowed
     * @return formatted answer string
     * Time complexity: O(n * log M), dominated by the binary search solver
     * Space complexity: O(1)
     */
    public String minHubRadiusFormatted(int[] checkpoints, int k) {
        double answer = minHubRadius(checkpoints, k);

        long rounded = Math.round(answer);
        if (Math.abs(answer - rounded) <= 1e-6) {
            return String.valueOf(rounded);
        }

        return String.format(Locale.US, "%.6f", answer);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * The printed outputs are verified against the examples:
     * - Example 1 should print 4
     * - Example 2 should print 2
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n * log M) per demonstration call
     * Space complexity: O(1)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] checkpoints1 = {1, 2, 8, 12, 17};
        int k1 = 2;
        String result1 = solution.minHubRadiusFormatted(checkpoints1, k1);
        System.out.println("Example 1 Result: " + result1);

        int[] checkpoints2 = {0, 4, 7, 11, 20};
        int k2 = 3;
        String result2 = solution.minHubRadiusFormatted(checkpoints2, k2);
        System.out.println("Example 2 Result: " + result2);

        // Additional quick sanity checks for beginners:
        // 1) One checkpoint always needs radius 0 with one hub.
        int[] checkpoints3 = {5};
        int k3 = 1;
        System.out.println("Single checkpoint: " + solution.minHubRadiusFormatted(checkpoints3, k3));

        // 2) If k equals number of checkpoints, radius 0 is enough.
        int[] checkpoints4 = {1, 10, 20, 30};
        int k4 = 4;
        System.out.println("One hub per checkpoint: " + solution.minHubRadiusFormatted(checkpoints4, k4));
    }
}