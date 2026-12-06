import java.util.*;

/*
 * Title: Minimum Processor Speed for Cascading Build Pipelines
 * Difficulty: Hard
 * Topic: Binary Search
 *
 * Problem Description:
 * A company runs a nightly build system with n software modules. Module i contains buildUnits[i]
 * units of work. All modules must be processed in the given order by a single processor.
 * The processor has an integer speed s, meaning it can complete at most s units of work per minute.
 *
 * The twist is that the build system is organized into at most k cascading pipeline stages.
 * Each stage must process a contiguous block of modules, and the time of a stage is the sum
 * over its modules of ceil(buildUnits[i] / s). The total nightly build time is the maximum
 * stage time among all chosen stages, because the company provisions identical parallel workers
 * for the stages and wants to balance the slowest stage.
 *
 * Your task is to find the minimum integer processor speed s such that it is possible to partition
 * the modules into at most k contiguous stages and guarantee that every stage finishes within T minutes.
 *
 * If no partition is needed, one stage containing all modules is allowed. A stage may also contain
 * a single module. You should return the smallest feasible speed.
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - 1 <= buildUnits[i] <= 10^12
 * - 1 <= k <= n
 * - 1 <= T <= 10^18
 * - The answer is guaranteed to exist
 *
 * Example 1:
 * Input: buildUnits = [8, 5, 10, 7], k = 2, T = 7
 * Output: 3
 * Explanation:
 * At speed 3, per-module times are [3, 2, 4, 3]. We can split as [8,5] and [10,7],
 * giving stage times 5 and 7, so the maximum stage time is 7.
 * Speed 2 gives times [4,3,5,4], and any split into at most 2 contiguous stages has
 * a stage exceeding 7.
 *
 * Example 2:
 * The statement contains a correction note. The logically consistent version is:
 * Input: buildUnits = [15, 1, 1, 1, 15], k = 3, T = 4
 * Output: 4
 * Explanation:
 * At speed 4, per-module times are [4,1,1,1,4]. A valid partition is [15], [1,1,1], [15],
 * with stage times 4, 3, and 4.
 * At speed 3, per-module times are [5,1,1,1,5], and a single module already needs 5 minutes,
 * which exceeds T = 4, so speed 3 is not feasible.
 *
 * Core idea:
 * - For a fixed speed s, convert each module into timeNeeded[i] = ceil(buildUnits[i] / s).
 * - We need to know whether these times can be split into at most k contiguous stages such that
 *   each stage sum is <= T.
 * - The greedy strategy is optimal:
 *   scan from left to right, keep adding modules to the current stage while the stage sum stays <= T;
 *   otherwise start a new stage.
 * - This greedy process gives the minimum number of stages needed for that speed.
 * - If the minimum number of stages needed is <= k, then the speed is feasible.
 * - Feasibility is monotonic:
 *   if speed s works, then any larger speed also works.
 * - Therefore we can binary search the minimum feasible speed.
 */

public class Solution {

    /**
     * Finds the minimum integer processor speed such that the modules can be partitioned
     * into at most k contiguous stages and every stage finishes within T minutes.
     *
     * We binary search on the answer:
     * - low = 1
     * - high = max(buildUnits), which is always sufficient because then each module takes exactly 1 minute
     *   and since k <= n and the answer is guaranteed to exist, some partition will work.
     *
     * For each candidate speed, we run a greedy feasibility check.
     *
     * @param buildUnits array where buildUnits[i] is the work units of module i
     * @param k maximum number of contiguous stages allowed
     * @param T maximum allowed time for any single stage
     * @return the smallest feasible integer speed
     * Time complexity: O(n log M), where M = max(buildUnits)
     * Space complexity: O(1) extra space
     */
    public long minimumProcessorSpeed(long[] buildUnits, int k, long T) {
        long low = 1L;
        long high = getMax(buildUnits);

        // Standard binary search for the first feasible speed.
        while (low < high) {
            long mid = low + (high - low) / 2;

            if (canFinish(buildUnits, k, T, mid)) {
                // mid works, so try to find an even smaller feasible speed.
                high = mid;
            } else {
                // mid does not work, so the answer must be larger.
                low = mid + 1;
            }
        }

        return low;
    }

    /**
     * Checks whether a given speed is feasible.
     *
     * For each module:
     *   timeForModule = ceil(buildUnits[i] / speed)
     *
     * Then we greedily pack modules into the current stage:
     * - If adding the next module keeps the stage sum <= T, keep it in the current stage.
     * - Otherwise, start a new stage.
     *
     * Why greedy is correct:
     * - To minimize the number of stages, each stage should be made as large as possible
     *   without exceeding T.
     * - Any earlier split would only increase or keep the same number of stages, never reduce it.
     *
     * Important early failure:
     * - If any single module already needs more than T minutes, then no partition can work,
     *   because a stage must contain whole modules and cannot split one module across stages.
     *
     * @param buildUnits array of module work units
     * @param k maximum number of stages allowed
     * @param T maximum allowed time per stage
     * @param speed candidate processor speed
     * @return true if this speed is feasible, false otherwise
     * Time complexity: O(n)
     * Space complexity: O(1) extra space
     */
    public boolean canFinish(long[] buildUnits, int k, long T, long speed) {
        int stagesUsed = 1;
        long currentStageTime = 0L;

        for (long units : buildUnits) {
            long moduleTime = ceilDiv(units, speed);

            // If one module alone exceeds T, this speed is impossible.
            if (moduleTime > T) {
                return false;
            }

            // If the current module fits in the current stage, add it.
            if (currentStageTime + moduleTime <= T) {
                currentStageTime += moduleTime;
            } else {
                // Otherwise, we must start a new stage with this module.
                stagesUsed++;
                currentStageTime = moduleTime;

                // If we already need more than k stages, this speed is not feasible.
                if (stagesUsed > k) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Computes ceil(a / b) for positive long values without using floating point.
     *
     * Formula:
     *   ceil(a / b) = (a + b - 1) / b
     *
     * This is safe here because:
     * - a <= 10^12
     * - b >= 1
     * so a + b - 1 stays well within long range.
     *
     * @param a numerator
     * @param b denominator
     * @return ceiling of a divided by b
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public long ceilDiv(long a, long b) {
        return (a + b - 1) / b;
    }

    /**
     * Returns the maximum value in the array.
     *
     * @param arr input array
     * @return maximum element
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public long getMax(long[] arr) {
        long max = 0L;
        for (long value : arr) {
            max = Math.max(max, value);
        }
        return max;
    }

    /**
     * Utility method to build a long[] from int literals more conveniently in examples.
     *
     * @param values integer values
     * @return long array containing the same values
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public static long[] toLongArray(int... values) {
        long[] result = new long[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i];
        }
        return result;
    }

    /**
     * Utility method to print an array in a readable format.
     *
     * @param arr array to print
     * @return string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n) due to string construction
     */
    public static String arrayToString(long[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution on sample inputs from the statement.
     *
     * Note about Example 2:
     * The original statement includes a correction note and the consistent test is:
     * buildUnits = [15, 1, 1, 1, 15], k = 3, T = 4, answer = 4
     *
     * @param args command-line arguments (unused)
     * @return nothing
     * Time complexity: O(n log M) across the demonstrated test cases
     * Space complexity: O(1) extra space excluding input arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        long[] buildUnits1 = toLongArray(8, 5, 10, 7);
        int k1 = 2;
        long T1 = 7;
        long answer1 = solution.minimumProcessorSpeed(buildUnits1, k1, T1);

        System.out.println("Example 1");
        System.out.println("buildUnits = " + arrayToString(buildUnits1));
        System.out.println("k = " + k1 + ", T = " + T1);
        System.out.println("Minimum feasible speed = " + answer1);
        System.out.println("Expected = 3");
        System.out.println();

        // Corrected Example 2
        long[] buildUnits2 = toLongArray(15, 1, 1, 1, 15);
        int k2 = 3;
        long T2 = 4;
        long answer2 = solution.minimumProcessorSpeed(buildUnits2, k2, T2);

        System.out.println("Example 2 (corrected as described in the statement)");
        System.out.println("buildUnits = " + arrayToString(buildUnits2));
        System.out.println("k = " + k2 + ", T = " + T2);
        System.out.println("Minimum feasible speed = " + answer2);
        System.out.println("Expected = 4");
        System.out.println();

        // Extra quick sanity check:
        // If k = n, each module can be its own stage, so we only need every single module time <= T.
        long[] buildUnits3 = new long[] {100, 200, 300};
        int k3 = 3;
        long T3 = 2;
        long answer3 = solution.minimumProcessorSpeed(buildUnits3, k3, T3);

        System.out.println("Extra sanity check");
        System.out.println("buildUnits = " + arrayToString(buildUnits3));
        System.out.println("k = " + k3 + ", T = " + T3);
        System.out.println("Minimum feasible speed = " + answer3);
    }
}