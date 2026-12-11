import java.util.*;

/*
 * Title: Maximum Backup Window Before Battery Drain
 * Difficulty: Hard
 * Topic: Binary Search
 *
 * Problem Description:
 * A storage appliance performs a sequence of backup tasks in a fixed order.
 * The i-th task takes time[i] minutes and consumes power[i] battery units per minute
 * while it is running. The appliance starts each backup session with a fully charged
 * battery of capacity B units.
 *
 * During one session, you must choose a contiguous block of tasks and run all of them
 * completely, one after another, without recharging in between.
 *
 * The total battery consumed by a chosen block from index l to r is:
 *     sum(time[k] * power[k]) for all l <= k <= r
 *
 * Your goal is to determine the maximum number of consecutive tasks that can be completed
 * in a single session without exceeding the battery capacity B.
 *
 * Return the largest integer L such that there exists at least one contiguous subarray
 * of length L whose total energy consumption is at most B.
 *
 * Constraints:
 * - 1 <= n == time.length == power.length <= 200000
 * - 1 <= time[i], power[i] <= 100000
 * - 1 <= B <= 10^18
 * - The answer always fits in a 32-bit signed integer
 *
 * Example 1:
 * Input: time = [3,2,4,1], power = [5,2,3,4], B = 23
 * Output: 3
 * Explanation:
 * Energy per task is [15,4,12,4].
 * Windows of length 3:
 * - [15,4,12] = 31
 * - [4,12,4] = 20
 * Since 20 <= 23, length 3 is feasible.
 * Length 4 has total 35 > 23, so the maximum is 3.
 *
 * Example 2:
 * Input: time = [7,1,2,6,3], power = [1,8,2,1,3], B = 16
 * Output: 2
 * Explanation:
 * Energy per task is [7,8,4,6,9].
 * Windows of length 3:
 * - 7+8+4 = 19
 * - 8+4+6 = 18
 * - 4+6+9 = 19
 * None fit within 16.
 * Windows of length 2:
 * - 7+8 = 15
 * - 8+4 = 12
 * - 4+6 = 10
 * - 6+9 = 15
 * So the maximum is 2.
 *
 * Expected approach:
 * - Convert each task into its energy cost: time[i] * power[i]
 * - Use binary search on the answer length L
 * - For each candidate L, check whether any contiguous window of length L
 *   has sum <= B using prefix sums or a sliding window
 *
 * This yields an O(n log n) solution.
 */
public class Solution {

    /**
     * Computes the maximum number of consecutive tasks that can be completed
     * in one session without exceeding the battery capacity.
     *
     * Core idea:
     * 1. Convert each task into a single energy value:
     *      energy[i] = time[i] * power[i]
     * 2. Build prefix sums so any window sum can be queried in O(1).
     * 3. Binary search on the answer length L:
     *      - If some window of length L has total energy <= B, then L is feasible.
     *      - Otherwise, L is not feasible.
     * 4. Return the largest feasible L.
     *
     * Why binary search works:
     * If a window length L is feasible, then every smaller length is also feasible,
     * because we can take any valid window of length L and shrink it to a smaller
     * contiguous window whose sum cannot increase when all values are positive.
     * Since all energies are positive, feasibility is monotonic.
     *
     * @param time the duration of each task in minutes
     * @param power the battery consumption rate of each task per minute
     * @param B the total battery capacity available for one session
     * @return the maximum feasible contiguous block length
     * Time complexity: O(n log n)
     * Space complexity: O(n)
     */
    public int maximumBackupWindow(int[] time, int[] power, long B) {
        int n = time.length;

        // Prefix sum array where:
        // prefix[i] = total energy of tasks in range [0, i-1]
        // So the sum of a window [l, r] is:
        // prefix[r + 1] - prefix[l]
        long[] prefix = buildPrefixEnergy(time, power);

        // Binary search over possible answer lengths.
        // Lowest possible length is 0 (always feasible: choose nothing).
        // Highest possible length is n.
        int left = 0;
        int right = n;
        int answer = 0;

        while (left <= right) {
            // Standard midpoint calculation avoiding overflow.
            int mid = left + (right - left) / 2;

            // Check whether there exists at least one window of length mid
            // whose total energy is <= B.
            if (isFeasible(mid, prefix, B)) {
                // mid works, so try to find a larger feasible length.
                answer = mid;
                left = mid + 1;
            } else {
                // mid does not work, so all larger lengths also fail.
                right = mid - 1;
            }
        }

        return answer;
    }

    /**
     * Builds a prefix sum array of task energies.
     *
     * Each task energy is:
     *     time[i] * power[i]
     *
     * We store cumulative sums in a long[] because:
     * - time[i] and power[i] can each be up to 100000
     * - their product can be up to 10^10
     * - summing many such values requires 64-bit arithmetic
     *
     * Example:
     * time  = [3,2,4,1]
     * power = [5,2,3,4]
     * energy = [15,4,12,4]
     * prefix = [0,15,19,31,35]
     *
     * Then:
     * - sum of window [0..2] = prefix[3] - prefix[0] = 31
     * - sum of window [1..3] = prefix[4] - prefix[1] = 20
     *
     * @param time the duration of each task
     * @param power the power usage rate of each task
     * @return prefix sum array of energies
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public long[] buildPrefixEnergy(int[] time, int[] power) {
        int n = time.length;
        long[] prefix = new long[n + 1];

        for (int i = 0; i < n; i++) {
            // Compute energy for the current task using long arithmetic.
            long energy = (long) time[i] * power[i];

            // Standard prefix sum transition:
            // prefix[i + 1] = sum of energies from index 0 through i
            prefix[i + 1] = prefix[i] + energy;
        }

        return prefix;
    }

    /**
     * Checks whether there exists at least one contiguous window of the given length
     * whose total energy consumption is at most B.
     *
     * Since we already have prefix sums, every window sum can be computed in O(1):
     *     windowSum = prefix[start + length] - prefix[start]
     *
     * We scan all windows of this fixed length and return true as soon as we find one
     * that fits within the battery capacity.
     *
     * Important monotonicity fact:
     * Because every task energy is positive, if a length L is feasible, then any
     * smaller length is also feasible. This is what makes binary search valid.
     *
     * @param length the candidate window length to test
     * @param prefix prefix sum array of task energies
     * @param B battery capacity
     * @return true if some window of this length has total energy <= B, otherwise false
     * Time complexity: O(n)
     * Space complexity: O(1) extra space beyond the prefix array
     */
    public boolean isFeasible(int length, long[] prefix, long B) {
        // Length 0 is always feasible: choose an empty block.
        if (length == 0) {
            return true;
        }

        int n = prefix.length - 1;

        // If the requested length is larger than the number of tasks,
        // it is impossible by definition.
        if (length > n) {
            return false;
        }

        // Slide a fixed-size window across the array.
        // start ranges from 0 to n - length.
        for (int start = 0; start + length <= n; start++) {
            int endExclusive = start + length;

            // Sum of tasks in [start, endExclusive - 1]
            long windowSum = prefix[endExclusive] - prefix[start];

            if (windowSum <= B) {
                return true;
            }
        }

        return false;
    }

    /**
     * A convenience wrapper matching the problem statement terminology.
     *
     * @param time the duration of each task
     * @param power the power usage rate of each task
     * @param B battery capacity
     * @return the largest feasible contiguous block length
     * Time complexity: O(n log n)
     * Space complexity: O(n)
     */
    public int solve(int[] time, int[] power, long B) {
        return maximumBackupWindow(time, power, B);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * It also prints the expected outputs so the result can be visually verified.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n log n) for each demonstration call
     * Space complexity: O(n) for each demonstration call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] time1 = {3, 2, 4, 1};
        int[] power1 = {5, 2, 3, 4};
        long B1 = 23L;
        int result1 = solution.solve(time1, power1, B1);
        System.out.println("Example 1 Result: " + result1);
        System.out.println("Expected: 3");

        // Example 2
        int[] time2 = {7, 1, 2, 6, 3};
        int[] power2 = {1, 8, 2, 1, 3};
        long B2 = 16L;
        int result2 = solution.solve(time2, power2, B2);
        System.out.println("Example 2 Result: " + result2);
        System.out.println("Expected: 2");

        // Additional quick sanity check:
        // Single task that fits.
        int[] time3 = {5};
        int[] power3 = {2};
        long B3 = 10L;
        int result3 = solution.solve(time3, power3, B3);
        System.out.println("Sanity Check 1 Result: " + result3);
        System.out.println("Expected: 1");

        // Single task that does not fit.
        int[] time4 = {5};
        int[] power4 = {3};
        long B4 = 10L;
        int result4 = solution.solve(time4, power4, B4);
        System.out.println("Sanity Check 2 Result: " + result4);
        System.out.println("Expected: 0");
    }
}