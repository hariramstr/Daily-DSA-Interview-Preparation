import java.util.*;

/*
 * Title: Minimum Warmup Speed for Sequential 3D Print Jobs
 * Difficulty: Hard
 * Topic: Binary Search
 *
 * Problem Description:
 * A manufacturing lab runs a single 3D printer that must complete n print jobs in the given order.
 * Job i contains layers[i] layers and has a deadline deadline[i] measured in minutes from time 0.
 * The printer works at a constant integer speed s, meaning it can print s layers per minute.
 * However, each job also requires a warmup period before printing starts. If a job has w layers,
 * its warmup time is ceil(w / s) minutes, because larger jobs need more calibration at slower speeds.
 * After warmup, the actual printing time is also ceil(w / s) minutes. The next job cannot begin warmup
 * until the previous job has fully finished.
 *
 * Your task is to find the minimum integer speed s such that all jobs can be completed on or before
 * their respective deadlines when processed sequentially. If no speed can satisfy the deadlines even
 * for very large values, return -1.
 *
 * Formally, for each job i, if the cumulative elapsed time after finishing job i is T[i], then
 * T[i] must be <= deadline[i]. Each job contributes 2 * ceil(layers[i] / s) minutes to the cumulative time.
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - 1 <= layers[i] <= 10^12
 * - 1 <= deadline[i] <= 10^18
 * - deadline is not guaranteed to be sorted, but jobs must still be processed in the given order
 * - Return the minimum integer s >= 1, or -1 if impossible
 *
 * Example 1:
 * Input: layers = [8, 5, 10], deadline = [6, 10, 18]
 * Output: 3
 * Explanation:
 * At speed 3, each job takes 2 * ceil(layers / 3):
 * - Job 0: 2 * ceil(8/3) = 6, cumulative = 6
 * - Job 1: 2 * ceil(5/3) = 4, cumulative = 10
 * - Job 2: 2 * ceil(10/3) = 8, cumulative = 18
 * All deadlines are met. Speed 2 fails because cumulative times become 8, 14, 24.
 *
 * Example 2:
 * Input: layers = [4, 4, 4], deadline = [1, 100, 100]
 * Output: -1
 * Explanation:
 * Even with arbitrarily large speed, each job still needs at least 2 minutes total:
 * 1 minute warmup and 1 minute printing. So the first job cannot finish by time 1,
 * making the schedule impossible.
 */

public class Solution {

    /**
     * Finds the minimum integer printer speed that allows all jobs to finish by their deadlines.
     *
     * Core idea:
     * 1. If speed increases, every job's required time 2 * ceil(layers[i] / speed) stays the same or decreases.
     * 2. Therefore, feasibility is monotonic:
     *    - if some speed works, then any larger speed also works.
     * 3. That monotonic property allows binary search on the answer.
     *
     * Important impossibility observation:
     * Even at an extremely large speed, each job still needs:
     * - 1 minute warmup
     * - 1 minute printing
     * So every job needs at least 2 total minutes.
     * Therefore, if cumulative minimum time 2, 4, 6, ... already violates some deadline,
     * then no speed can ever work.
     *
     * @param layers the number of layers in each job, processed strictly in this order
     * @param deadline the deadline for each job's completion time
     * @return the minimum feasible integer speed, or -1 if impossible
     * Time complexity: O(n log M), where M = max(layers[i])
     * Space complexity: O(1) extra space
     */
    public long minimumWarmupSpeed(long[] layers, long[] deadline) {
        if (layers == null || deadline == null || layers.length != deadline.length || layers.length == 0) {
            return -1;
        }

        int n = layers.length;

        // First, perform a very important impossibility check.
        // No matter how large the speed is, ceil(layers[i] / s) is at least 1 for every positive layers[i].
        // So each job always takes at least 2 minutes total:
        //   1 minute warmup + 1 minute printing
        //
        // Therefore, after finishing:
        //   job 0 -> at least 2 minutes elapsed
        //   job 1 -> at least 4 minutes elapsed
        //   job 2 -> at least 6 minutes elapsed
        // and so on.
        //
        // If any deadline is smaller than this unavoidable minimum cumulative time,
        // then the schedule is impossible for every possible speed.
        long minPossibleCumulative = 0L;
        long maxLayer = 0L;

        for (int i = 0; i < n; i++) {
            minPossibleCumulative += 2L;
            if (minPossibleCumulative > deadline[i]) {
                return -1;
            }
            maxLayer = Math.max(maxLayer, layers[i]);
        }

        // Binary search range:
        // - Lowest possible speed is 1.
        // - Highest necessary speed can be maxLayer.
        //
        // Why is maxLayer enough?
        // If speed >= maxLayer, then for every job:
        //   ceil(layers[i] / speed) = 1
        // so each job takes the minimum possible 2 minutes.
        // If the schedule is feasible at all, then speed maxLayer is definitely feasible
        // because we already passed the impossibility check above.
        long left = 1L;
        long right = maxLayer;
        long answer = -1L;

        while (left <= right) {
            long mid = left + (right - left) / 2L;

            // Check whether this candidate speed is sufficient.
            if (canFinishAllJobs(layers, deadline, mid)) {
                // mid works, so record it and try to find an even smaller valid speed.
                answer = mid;
                right = mid - 1L;
            } else {
                // mid is too slow, so we must search larger speeds.
                left = mid + 1L;
            }
        }

        return answer;
    }

    /**
     * Checks whether all jobs can be completed by their deadlines at a given speed.
     *
     * Simulation details:
     * - Jobs must be processed in order.
     * - For each job:
     *   requiredUnits = ceil(layers[i] / speed)
     *   totalJobTime = 2 * requiredUnits
     * - Add that to cumulative elapsed time.
     * - If cumulative time exceeds deadline[i], this speed fails immediately.
     *
     * We stop early on the first missed deadline to keep the check efficient.
     *
     * @param layers the number of layers in each job
     * @param deadline the deadline for each job
     * @param speed the candidate printer speed to test
     * @return true if all jobs meet deadlines at this speed, otherwise false
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public boolean canFinishAllJobs(long[] layers, long[] deadline, long speed) {
        long elapsed = 0L;

        for (int i = 0; i < layers.length; i++) {
            // Compute ceil(layers[i] / speed) using integer arithmetic:
            // ceil(a / b) = (a + b - 1) / b
            long units = ceilDiv(layers[i], speed);

            // Each job needs:
            // - units minutes warmup
            // - units minutes printing
            // So total = 2 * units
            //
            // We use safe overflow-aware reasoning:
            // constraints make values fit in long for valid scenarios,
            // but we still guard by checking against deadline as soon as possible.
            long jobTime = units * 2L;
            elapsed += jobTime;

            // If the cumulative completion time for this job exceeds its deadline,
            // then this speed is not sufficient.
            if (elapsed > deadline[i]) {
                return false;
            }
        }

        return true;
    }

    /**
     * Computes ceil(a / b) for positive long integers using integer arithmetic.
     *
     * @param a the numerator, expected to be positive
     * @param b the denominator, expected to be positive
     * @return the mathematical ceiling of a / b
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public long ceilDiv(long a, long b) {
        return (a + b - 1L) / b;
    }

    /**
     * Demonstrates the solution on the sample test cases from the problem statement.
     *
     * Expected outputs:
     * - Example 1 -> 3
     * - Example 2 -> -1
     *
     * @param args command-line arguments, not used
     * @return nothing
     * Time complexity: O(1) for the demonstration itself, excluding called algorithm work
     * Space complexity: O(1) extra space
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        long[] layers1 = {8L, 5L, 10L};
        long[] deadline1 = {6L, 10L, 18L};
        System.out.println(solution.minimumWarmupSpeed(layers1, deadline1)); // Expected: 3

        long[] layers2 = {4L, 4L, 4L};
        long[] deadline2 = {1L, 100L, 100L};
        System.out.println(solution.minimumWarmupSpeed(layers2, deadline2)); // Expected: -1
    }
}