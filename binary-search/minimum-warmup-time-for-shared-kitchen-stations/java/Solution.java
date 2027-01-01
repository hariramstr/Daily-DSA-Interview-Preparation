import java.util.*;

/*
 * Title: Minimum Warmup Time for Shared Kitchen Stations
 * Difficulty: Medium
 * Topic: Binary Search
 *
 * Problem Description:
 * A food delivery company operates several kitchen stations along a straight hallway.
 * The positions of the stations are given in a sorted integer array `stations`, where
 * `stations[i]` is the location of the i-th station. Before the lunch rush begins,
 * portable heaters can be placed only at the given integer positions in array `heaters`,
 * which is also sorted. Every station must be within the warmup range of at least one heater.
 * If a heater is configured with warmup time `t`, it can warm every station whose distance
 * from that heater is at most `t`.
 *
 * Your task is to return the minimum integer warmup time `t` such that all kitchen stations
 * are covered by the available heaters.
 *
 * This is a decision-search problem: for a candidate warmup time `t`, determine whether every
 * station can be covered, then use binary search over the answer space to find the smallest feasible `t`.
 *
 * Constraints:
 * - 1 <= stations.length, heaters.length <= 2 * 10^5
 * - -10^9 <= stations[i], heaters[i] <= 10^9
 * - stations is sorted in non-decreasing order
 * - heaters is sorted in non-decreasing order
 * - Duplicate positions may appear in either array
 * - Your solution should run in O((n + m) log R) time or better, where R is the search range
 *
 * Example 1:
 * Input: stations = [1, 5, 9], heaters = [2, 8]
 * Output: 3
 * Explanation: With warmup time 3, heater 2 covers station 1 and 5, and heater 8 covers station 9.
 * A warmup time of 2 is not enough because station 5 would be uncovered.
 *
 * Example 2:
 * Input: stations = [-4, 0, 6, 14], heaters = [-1, 10]
 * Output: 4
 * Explanation: Heater -1 covers stations -4 and 0 with warmup time 4. Heater 10 covers stations 6 and 14
 * with warmup time 4. No smaller integer warmup time can cover both ends.
 */

public class Solution {

    /**
     * Computes the minimum integer warmup time needed so that every station is covered
     * by at least one heater.
     *
     * Core idea:
     * 1. If we can answer the question "Is warmup time t sufficient?" efficiently,
     *    then we can binary search for the smallest such t.
     * 2. Because the arrays are sorted, the feasibility check can be done with two pointers
     *    in linear time.
     *
     * @param stations sorted array of station positions
     * @param heaters sorted array of heater positions
     * @return the minimum integer warmup time that covers all stations
     * Time complexity: O((n + m) log R), where n = stations.length, m = heaters.length,
     * and R is the numeric search range of the answer
     * Space complexity: O(1) extra space
     */
    public int minimumWarmupTime(int[] stations, int[] heaters) {
        /*
         * We binary search on the answer.
         *
         * Lower bound:
         * - 0 is always the smallest possible warmup time.
         *
         * Upper bound:
         * - A safe upper bound is the maximum possible distance between any station and any heater.
         * - Since coordinates are within [-1e9, 1e9], the answer can never exceed 2e9.
         * - We compute a tighter bound from the extreme values in the arrays.
         *
         * We use long during arithmetic to avoid overflow when subtracting values near +/-1e9.
         */
        long left = 0;
        long right = computeSafeUpperBound(stations, heaters);

        /*
         * Standard "find first true" binary search:
         * - check(mid) tells us whether warmup time mid is enough
         * - if enough, try smaller values
         * - otherwise, need larger values
         */
        while (left < right) {
            long mid = left + (right - left) / 2;

            if (canCoverAllStations(stations, heaters, mid)) {
                right = mid;
            } else {
                left = mid + 1;
            }
        }

        return (int) left;
    }

    /**
     * Checks whether a given warmup time is sufficient to cover every station.
     *
     * Because both arrays are sorted, we can scan them from left to right:
     * - For each heater, determine the interval [heater - t, heater + t] it covers.
     * - Advance the station pointer while stations fall inside that interval.
     * - At the end, if all stations were consumed, then coverage is complete.
     *
     * This works because:
     * - Coverage intervals are processed in sorted order of heater positions.
     * - Stations are also sorted.
     * - Once a station is covered, we never need to revisit it.
     *
     * @param stations sorted array of station positions
     * @param heaters sorted array of heater positions
     * @param warmupTime candidate warmup time to test
     * @return true if every station is covered by at least one heater, otherwise false
     * Time complexity: O(n + m)
     * Space complexity: O(1)
     */
    public boolean canCoverAllStations(int[] stations, int[] heaters, long warmupTime) {
        /*
         * stationIndex points to the first station not yet confirmed as covered.
         */
        int stationIndex = 0;
        int stationCount = stations.length;

        /*
         * Process heaters from left to right.
         * For each heater, compute the inclusive coverage interval:
         *   [heaterPosition - warmupTime, heaterPosition + warmupTime]
         *
         * Then consume all stations that lie inside this interval.
         */
        for (int heaterPosition : heaters) {
            long leftReach = (long) heaterPosition - warmupTime;
            long rightReach = (long) heaterPosition + warmupTime;

            /*
             * If the current uncovered station lies before leftReach,
             * then this heater cannot cover it.
             *
             * However, we do not immediately fail here, because a previous heater
             * might have already covered all earlier stations and stationIndex always
             * points to the first uncovered one.
             *
             * So we only need to advance stationIndex while stations are within
             * the current heater's coverage interval.
             */
            while (stationIndex < stationCount) {
                long stationPosition = stations[stationIndex];

                /*
                 * If this station is left of the current heater's coverage interval,
                 * then this station cannot be covered by the current heater.
                 * Since heaters are processed in increasing order, all future heaters
                 * are even farther to the right, so they also cannot cover this station
                 * if it is still left of leftReach.
                 *
                 * Therefore, we can immediately conclude failure.
                 */
                if (stationPosition < leftReach) {
                    return false;
                }

                /*
                 * If the station lies inside the current heater's interval,
                 * mark it covered by advancing stationIndex.
                 */
                if (stationPosition <= rightReach) {
                    stationIndex++;
                } else {
                    /*
                     * This station is to the right of the current heater's coverage.
                     * Move to the next heater and try again.
                     */
                    break;
                }
            }

            /*
             * Early exit:
             * If all stations are covered, no need to inspect remaining heaters.
             */
            if (stationIndex == stationCount) {
                return true;
            }
        }

        /*
         * If after using all heaters there are still uncovered stations,
         * then warmupTime is not sufficient.
         */
        return stationIndex == stationCount;
    }

    /**
     * Computes a safe upper bound for the binary search.
     *
     * We only need an upper bound that is guaranteed to be feasible.
     * A simple and safe choice is the maximum distance between the extreme station
     * positions and the extreme heater positions.
     *
     * Specifically, the answer is at most:
     * max(
     *   |leftmost station - leftmost heater|,
     *   |leftmost station - rightmost heater|,
     *   |rightmost station - leftmost heater|,
     *   |rightmost station - rightmost heater|
     * )
     *
     * This guarantees that at least one heater can reach any station with that radius.
     *
     * @param stations sorted array of station positions
     * @param heaters sorted array of heater positions
     * @return a safe upper bound for the minimum warmup time
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public long computeSafeUpperBound(int[] stations, int[] heaters) {
        long stationMin = stations[0];
        long stationMax = stations[stations.length - 1];
        long heaterMin = heaters[0];
        long heaterMax = heaters[heaters.length - 1];

        long d1 = Math.abs(stationMin - heaterMin);
        long d2 = Math.abs(stationMin - heaterMax);
        long d3 = Math.abs(stationMax - heaterMin);
        long d4 = Math.abs(stationMax - heaterMax);

        return Math.max(Math.max(d1, d2), Math.max(d3, d4));
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Expected outputs:
     * - Example 1: 3
     * - Example 2: 4
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O((n + m) log R) for each demonstration call
     * Space complexity: O(1) extra space
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] stations1 = {1, 5, 9};
        int[] heaters1 = {2, 8};
        int result1 = solution.minimumWarmupTime(stations1, heaters1);
        System.out.println("Example 1 result: " + result1); // Expected: 3

        int[] stations2 = {-4, 0, 6, 14};
        int[] heaters2 = {-1, 10};
        int result2 = solution.minimumWarmupTime(stations2, heaters2);
        System.out.println("Example 2 result: " + result2); // Expected: 4

        /*
         * Additional quick sanity checks:
         *
         * 1) Exact overlap:
         *    stations = [2, 2, 2], heaters = [2]
         *    answer = 0
         */
        int[] stations3 = {2, 2, 2};
        int[] heaters3 = {2};
        System.out.println("Sanity check 1 result: " + solution.minimumWarmupTime(stations3, heaters3)); // Expected: 0

        /*
         * 2) One heater covering both sides:
         *    stations = [-5, 5], heaters = [0]
         *    answer = 5
         */
        int[] stations4 = {-5, 5};
        int[] heaters4 = {0};
        System.out.println("Sanity check 2 result: " + solution.minimumWarmupTime(stations4, heaters4)); // Expected: 5
    }
}