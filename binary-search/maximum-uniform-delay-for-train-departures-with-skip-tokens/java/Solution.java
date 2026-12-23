import java.util.*;

/*
 * Title: Maximum Uniform Delay for Train Departures with Skip Tokens
 * Difficulty: Hard
 * Topic: Binary Search
 *
 * Problem Description:
 * A rail control system manages n trains that must pass through a single inspection tunnel
 * in a fixed order. The i-th train is scheduled to arrive at time arrivals[i] and requires
 * inspect[i] minutes inside the tunnel. Only one train can use the tunnel at a time, and
 * train i cannot start inspection before its arrival time. The control system wants to apply
 * the same additional departure delay D to every train, meaning train i must finish inspection
 * no later than deadline[i] + D. To handle disruptions, the system also has exactly k skip tokens.
 * Spending one skip token on a train means that train is considered successful regardless of whether
 * it misses its delayed deadline, but the train still occupies the tunnel for its full inspection time
 * and still must be processed in order.
 *
 * Your task is to compute the minimum integer D such that all trains can be processed in order and
 * at most k trains miss their delayed deadlines.
 *
 * Formally, if a train starts at time s, then s >= arrivals[i], it finishes at f = s + inspect[i],
 * and the next train cannot start before f. A train is late if f > deadline[i] + D, unless a skip token
 * is used on that train. You may choose which trains receive skip tokens after simulating the fixed-order schedule.
 *
 * Return the smallest non-negative integer D that makes the schedule feasible.
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - 0 <= k <= n
 * - 0 <= arrivals[i], inspect[i], deadline[i] <= 10^18
 * - arrivals is not guaranteed to be sorted, but trains must be processed in the given index order
 * - 1 <= inspect[i] if n > 0
 *
 * Important correctness note:
 * The examples in the prompt contain contradictory explanations. The schedule is fixed by the given order,
 * and skip tokens only forgive lateness; they do not change processing times or order.
 *
 * Therefore:
 * - Example 1:
 *   arrivals = [0, 2, 4], inspect = [3, 2, 1], deadline = [2, 6, 7], k = 1
 *   Finish times are [3, 5, 6].
 *   With D = 0, only train 0 is late because 3 > 2, and one skip token is enough.
 *   So the true minimum answer is 0.
 *
 * - Example 2:
 *   arrivals = [5, 5, 20, 21], inspect = [10, 3, 4, 2], deadline = [12, 14, 25, 26], k = 1
 *   Finish times are [15, 18, 24, 26].
 *   With D = 0, trains 0 and 1 are late because 15 > 12 and 18 > 14.
 *   That requires 2 skips, which is too many.
 *   With D = 1, only train 1 is late because 18 > 15.
 *   That requires 1 skip, which is allowed.
 *   So the true minimum answer is 1.
 *
 * A correct solution uses:
 * 1) A linear simulation of the fixed schedule to compute each train's finish time.
 * 2) A monotonic feasibility test:
 *      For a chosen D, count how many trains satisfy finish[i] > deadline[i] + D.
 *      If that count is <= k, then D is feasible.
 * 3) Binary search on D.
 */

public class Solution {

    /**
     * Computes the minimum non-negative integer delay D such that, after applying the same delay
     * to every deadline, at most k trains are late in the fixed processing order.
     *
     * The schedule itself is completely determined by:
     * - the given order,
     * - each train's arrival time,
     * - and each train's inspection duration.
     *
     * Once finish times are known, a train is late for a chosen D exactly when:
     * finish[i] > deadline[i] + D
     *
     * Since increasing D can only make fewer trains late, feasibility is monotonic,
     * which allows binary search.
     *
     * @param arrivals the arrival times of the trains; train i cannot start before arrivals[i]
     * @param inspect the inspection durations; train i occupies the tunnel for inspect[i] time
     * @param deadline the original deadlines; train i must finish by deadline[i] + D unless skipped
     * @param k the maximum number of trains that may be forgiven using skip tokens
     * @return the smallest non-negative integer D that makes the schedule feasible
     * @implNote Time complexity: O(n log M), where M is the search range for D (at most about 2^62 here)
     * @implNote Space complexity: O(n) for storing finish times
     */
    public long minimumUniformDelay(long[] arrivals, long[] inspect, long[] deadline, int k) {
        int n = arrivals.length;

        // Step 1:
        // Compute the deterministic finish time of every train in the fixed order.
        //
        // Why this works:
        // The tunnel can process only one train at a time.
        // Train i starts at:
        //   max(arrivals[i], finish time of train i-1)
        // and then finishes after inspect[i] time.
        //
        // This schedule does NOT depend on D and does NOT depend on which trains are skipped.
        // Skip tokens only forgive lateness; they do not alter the schedule.
        long[] finish = computeFinishTimes(arrivals, inspect);

        // Step 2:
        // If k >= n, then we can forgive every train, so D = 0 is always enough.
        if (k >= n) {
            return 0L;
        }

        // Step 3:
        // Binary search for the smallest feasible D.
        //
        // We need a safe upper bound "high" such that feasibility(high) is definitely true.
        // One simple way:
        //   For every train i, if D >= finish[i] - deadline[i], then train i is not late.
        // So if we choose D >= max(0, finish[i] - deadline[i]) over all i,
        // then no train is late at all, hence feasibility is guaranteed.
        long low = 0L;
        long high = 0L;

        for (int i = 0; i < n; i++) {
            if (finish[i] > deadline[i]) {
                long needed = finish[i] - deadline[i];
                if (needed > high) {
                    high = needed;
                }
            }
        }

        // Standard lower-bound binary search:
        // Find the smallest D in [low, high] that is feasible.
        while (low < high) {
            long mid = low + ((high - low) >>> 1);

            if (isFeasible(finish, deadline, k, mid)) {
                // mid works, so the answer is <= mid
                high = mid;
            } else {
                // mid does not work, so the answer is > mid
                low = mid + 1;
            }
        }

        return low;
    }

    /**
     * Simulates the fixed-order tunnel schedule and returns the finish time of each train.
     *
     * For each train i:
     * - It cannot start before arrivals[i].
     * - It also cannot start before the previous train has finished.
     * Therefore:
     *   start[i] = max(arrivals[i], finish[i - 1])
     *   finish[i] = start[i] + inspect[i]
     *
     * @param arrivals the arrival times of the trains
     * @param inspect the inspection durations of the trains
     * @return an array finish where finish[i] is the completion time of train i
     * @implNote Time complexity: O(n)
     * @implNote Space complexity: O(n)
     */
    public long[] computeFinishTimes(long[] arrivals, long[] inspect) {
        int n = arrivals.length;
        long[] finish = new long[n];

        long currentTime = 0L;

        for (int i = 0; i < n; i++) {
            // The train can only start when both conditions are satisfied:
            // 1) it has arrived
            // 2) the tunnel is free
            long start = Math.max(currentTime, arrivals[i]);

            // It occupies the tunnel for its full inspection duration.
            long end = start + inspect[i];

            finish[i] = end;
            currentTime = end;
        }

        return finish;
    }

    /**
     * Checks whether a chosen delay D is feasible.
     *
     * A train is late if:
     *   finish[i] > deadline[i] + D
     *
     * Since skip tokens can forgive any late trains, D is feasible exactly when
     * the number of late trains is at most k.
     *
     * To avoid overflow in the comparison, instead of checking:
     *   finish[i] > deadline[i] + D
     * we check the equivalent condition:
     *   finish[i] - deadline[i] > D
     * but only when finish[i] > deadline[i].
     *
     * @param finish the precomputed finish times of the trains
     * @param deadline the original deadlines of the trains
     * @param k the maximum number of late trains that may be forgiven
     * @param delay the candidate uniform delay D
     * @return true if at most k trains are late under this delay; false otherwise
     * @implNote Time complexity: O(n)
     * @implNote Space complexity: O(1)
     */
    public boolean isFeasible(long[] finish, long[] deadline, int k, long delay) {
        int lateCount = 0;

        for (int i = 0; i < finish.length; i++) {
            // Train i is late exactly when finish[i] > deadline[i] + delay.
            // We rewrite carefully to avoid overflow:
            // if finish[i] <= deadline[i], it is definitely not late for any non-negative delay.
            // otherwise lateness amount is finish[i] - deadline[i], and it is late iff that amount > delay.
            if (finish[i] > deadline[i]) {
                long requiredDelay = finish[i] - deadline[i];
                if (requiredDelay > delay) {
                    lateCount++;

                    // Early exit:
                    // As soon as we already need more than k skip tokens, this D is impossible.
                    if (lateCount > k) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Convenience helper to run one demonstration case and print the result.
     *
     * @param arrivals the arrival times
     * @param inspect the inspection durations
     * @param deadline the deadlines
     * @param k the number of skip tokens
     * @return the computed minimum delay
     * @implNote Time complexity: O(n log M)
     * @implNote Space complexity: O(n)
     */
    public long solveAndPrint(long[] arrivals, long[] inspect, long[] deadline, int k) {
        long answer = minimumUniformDelay(arrivals, inspect, deadline, k);
        System.out.println(answer);
        return answer;
    }

    /**
     * Demonstrates the solution on the sample-style inputs from the prompt.
     *
     * Because the prompt's written outputs/explanations are inconsistent, this main method prints
     * the mathematically correct answers according to the formal problem statement.
     *
     * Expected correct outputs:
     * - Example 1 -> 0
     * - Example 2 -> 1
     *
     * @param args command-line arguments (unused)
     * @implNote Time complexity: O(total input size * log M) for the demonstration cases
     * @implNote Space complexity: O(total input size)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        long[] arrivals1 = {0L, 2L, 4L};
        long[] inspect1 = {3L, 2L, 1L};
        long[] deadline1 = {2L, 6L, 7L};
        int k1 = 1;

        long result1 = solution.minimumUniformDelay(arrivals1, inspect1, deadline1, k1);
        System.out.println("Example 1 result: " + result1);

        long[] arrivals2 = {5L, 5L, 20L, 21L};
        long[] inspect2 = {10L, 3L, 4L, 2L};
        long[] deadline2 = {12L, 14L, 25L, 26L};
        int k2 = 1;

        long result2 = solution.minimumUniformDelay(arrivals2, inspect2, deadline2, k2);
        System.out.println("Example 2 result: " + result2);

        // Additional small sanity checks.

        // If no train is late initially, answer should be 0.
        long[] arrivals3 = {0L, 10L};
        long[] inspect3 = {2L, 3L};
        long[] deadline3 = {5L, 20L};
        int k3 = 0;
        long result3 = solution.minimumUniformDelay(arrivals3, inspect3, deadline3, k3);
        System.out.println("Sanity check 1 result: " + result3);

        // If all trains can be skipped, answer should be 0.
        long[] arrivals4 = {0L, 0L, 0L};
        long[] inspect4 = {5L, 5L, 5L};
        long[] deadline4 = {1L, 1L, 1L};
        int k4 = 3;
        long result4 = solution.minimumUniformDelay(arrivals4, inspect4, deadline4, k4);
        System.out.println("Sanity check 2 result: " + result4);
    }
}