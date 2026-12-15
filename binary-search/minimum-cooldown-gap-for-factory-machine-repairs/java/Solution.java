import java.util.*;

/*
 * Title: Minimum Cooldown Gap for Factory Machine Repairs
 * Difficulty: Hard
 * Topic: Binary Search
 *
 * Problem Description:
 * A factory has n machines placed along a straight production line. The position of the i-th machine
 * is given by positions[i], where positions is sorted in strictly increasing order. Some machines
 * must be taken offline for emergency repair. You need to choose exactly k machines to repair.
 *
 * For safety reasons, any two repaired machines must be at least d units apart, where d is the same
 * for every chosen pair. Your task is to compute the largest possible integer value of d such that
 * it is still possible to choose exactly k machines satisfying this spacing rule.
 *
 * In other words, among all subsets of size k, maximize the minimum distance between any two selected
 * machine positions.
 *
 * This is a decision-and-optimization problem: for a candidate distance d, determine whether selecting
 * k machines is feasible, then use that monotonicity to find the best answer.
 *
 * Return the maximum feasible integer d.
 *
 * Constraints:
 * - 2 <= n <= 200000
 * - 2 <= k <= n
 * - 0 <= positions[i] <= 10^18
 * - positions is sorted in strictly increasing order
 * - The answer fits in a 64-bit signed integer
 *
 * Example 1:
 * Input: positions = [1, 2, 8, 12, 17], k = 3
 * Output: 7
 * Explanation: Choose machines at positions 1, 8, and 17. The pairwise gaps are 7 and 9,
 * so the minimum gap is 7. No selection of 3 machines can achieve a minimum gap larger than 7.
 *
 * Example 2:
 * Input: positions = [0, 4, 7, 10, 14, 20], k = 4
 * Output: 4
 * Explanation: One optimal choice is 0, 4, 10, and 14, whose consecutive gaps are 4, 6, and 4.
 * A gap of 5 is impossible because after choosing 0 and 7, there are not enough remaining machines
 * spaced at least 5 apart to reach 4 total selections.
 */

public class Solution {

    /**
     * Computes the maximum feasible minimum distance between any two selected machine positions.
     *
     * Core idea:
     * 1. If a distance d is feasible, then every smaller distance is also feasible.
     * 2. This monotonic property allows binary search on the answer.
     * 3. For each candidate distance d, greedily select machines from left to right:
     *    always take the earliest possible machine, then the next machine at least d away, and so on.
     *    This greedy strategy maximizes how many machines can be selected for that d.
     *
     * @param positions sorted array of machine positions in strictly increasing order
     * @param k exact number of machines that must be selected
     * @return the largest integer distance d such that it is possible to choose exactly k machines
     *         with every pair of chosen machines at least d apart
     * Time complexity: O(n log R), where n is positions.length and R is positions[n - 1] - positions[0]
     * Space complexity: O(1), excluding input storage
     */
    public long maximumMinimumGap(long[] positions, int k) {
        // The smallest possible answer is 0.
        // This is always feasible because positions are distinct and we can choose any k machines.
        long low = 0L;

        // The largest possible answer cannot exceed the total span from first to last position.
        long high = positions[positions.length - 1] - positions[0];

        // We will store the best feasible answer found so far.
        long answer = 0L;

        // Standard binary search on the answer space.
        // We search for the maximum feasible distance.
        while (low <= high) {
            // Use this form to avoid overflow:
            // mid = low + (high - low) / 2
            long mid = low + ((high - low) >>> 1);

            // Check whether we can choose at least k machines with minimum gap >= mid.
            if (canSelectKMachines(positions, k, mid)) {
                // mid is feasible, so it is a valid candidate answer.
                answer = mid;

                // Try to do even better by searching the right half.
                low = mid + 1;
            } else {
                // mid is not feasible, so any larger distance is also not feasible.
                // Search the left half.
                high = mid - 1;
            }
        }

        return answer;
    }

    /**
     * Determines whether it is possible to select at least k machines such that the distance
     * between every two consecutive selected machines is at least minGap.
     *
     * Why greedy works:
     * - We always pick the earliest possible machine.
     * - This leaves as much room as possible for future selections.
     * - Therefore, if greedy cannot reach k selections, no other strategy can.
     *
     * Step-by-step behavior:
     * 1. Select the first machine.
     * 2. Move from left to right.
     * 3. Whenever the current machine is at least minGap away from the last selected machine,
     *    select it.
     * 4. If we reach k selections, return true immediately.
     * 5. Otherwise, return false after scanning all positions.
     *
     * @param positions sorted array of machine positions
     * @param k number of machines we need to select
     * @param minGap candidate minimum required distance between selected machines
     * @return true if selecting at least k machines is possible, otherwise false
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public boolean canSelectKMachines(long[] positions, int k, long minGap) {
        // We greedily select the first machine.
        int selectedCount = 1;
        long lastSelectedPosition = positions[0];

        // Scan all remaining machines from left to right.
        for (int i = 1; i < positions.length; i++) {
            // If the current machine is far enough from the last selected one,
            // we can safely select it.
            if (positions[i] - lastSelectedPosition >= minGap) {
                selectedCount++;
                lastSelectedPosition = positions[i];

                // As soon as we have selected k machines, feasibility is confirmed.
                if (selectedCount >= k) {
                    return true;
                }
            }
        }

        // If the loop ends and we still have fewer than k selections, it is not feasible.
        return selectedCount >= k;
    }

    /**
     * Convenience overload that accepts a List of positions and converts it to a primitive long array.
     *
     * @param positions sorted list of machine positions in strictly increasing order
     * @param k exact number of machines that must be selected
     * @return the largest feasible minimum distance
     * Time complexity: O(n log R), where conversion is O(n) and binary search with checks is O(n log R)
     * Space complexity: O(n) for the converted array
     */
    public long maximumMinimumGap(List<Long> positions, int k) {
        long[] array = new long[positions.size()];
        for (int i = 0; i < positions.size(); i++) {
            array[i] = positions.get(i);
        }
        return maximumMinimumGap(array, k);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * Verified examples:
     * Example 1:
     * positions = [1, 2, 8, 12, 17], k = 3
     * Best answer = 7
     *
     * Example 2:
     * positions = [0, 4, 7, 10, 14, 20], k = 4
     * Best answer = 4
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n log R) per demonstration case
     * Space complexity: O(1) extra, excluding input arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        long[] positions1 = {1L, 2L, 8L, 12L, 17L};
        int k1 = 3;
        long result1 = solution.maximumMinimumGap(positions1, k1);
        System.out.println("Example 1 Result: " + result1); // Expected: 7

        long[] positions2 = {0L, 4L, 7L, 10L, 14L, 20L};
        int k2 = 4;
        long result2 = solution.maximumMinimumGap(positions2, k2);
        System.out.println("Example 2 Result: " + result2); // Expected: 4

        // Additional quick demonstration.
        long[] positions3 = {0L, 5L};
        int k3 = 2;
        long result3 = solution.maximumMinimumGap(positions3, k3);
        System.out.println("Additional Example Result: " + result3); // Expected: 5
    }
}