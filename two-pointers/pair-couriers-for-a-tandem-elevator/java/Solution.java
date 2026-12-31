import java.util.*;

/*
 * Title: Pair Couriers for a Tandem Elevator
 * Difficulty: Medium
 * Topic: Two Pointers
 *
 * Problem Description:
 * A logistics company uses a small service elevator to move couriers and their hand carts
 * between floors. For safety reasons, exactly two couriers may ride together, and the
 * combined weight of the two couriers must not exceed a given elevator limit. Each courier
 * can be used in at most one pair. You are given an array weights where weights[i] is the
 * weight of the ith courier, and an integer limit representing the elevator capacity.
 *
 * Return the maximum number of valid courier pairs that can be formed.
 *
 * You may reorder the couriers in any way before pairing them. A pair is valid only if it
 * contains two different couriers and their total weight is less than or equal to limit.
 * Couriers who cannot be paired are simply left out.
 *
 * This problem asks for the largest number of disjoint valid pairs, not the list of pairs
 * themselves. An efficient solution is expected for large inputs.
 *
 * Constraints:
 * - 1 <= weights.length <= 2 * 10^5
 * - 1 <= weights[i] <= 10^9
 * - 1 <= limit <= 10^9
 *
 * Example 1:
 * Input: weights = [40, 55, 60, 65, 80], limit = 120
 * Output: 2
 * Explanation: One optimal pairing is (40, 80) and (55, 65). The courier weighing 60 remains unpaired.
 *
 * Example 2:
 * Input: weights = [30, 30, 45, 70, 75, 90], limit = 105
 * Output: 2
 * Explanation: One optimal solution is (30, 75) and (30, 70). The couriers with weights
 * 45 and 90 cannot form a valid pair together, and no additional valid pair is possible.
 */

public class Solution {

    /**
     * Computes the maximum number of disjoint valid courier pairs such that
     * each pair has total weight less than or equal to the given limit.
     *
     * Strategy:
     * 1. Sort the weights.
     * 2. Use two pointers:
     *    - left points to the lightest remaining courier
     *    - right points to the heaviest remaining courier
     * 3. If the lightest + heaviest can fit together, pair them and move both pointers.
     * 4. Otherwise, the heaviest courier cannot pair with anyone (because even the lightest
     *    is too heavy to pair with them), so move only the right pointer.
     *
     * This greedy strategy is optimal because:
     * - When the heaviest courier can pair with the lightest, using that pair preserves
     *   as much room as possible for the remaining couriers.
     * - When the heaviest courier cannot pair with the lightest, they cannot pair with
     *   any other remaining courier either, since all others are heavier than the lightest.
     *
     * @param weights the array of courier weights
     * @param limit the maximum allowed combined weight for a pair
     * @return the maximum number of valid pairs
     * Time complexity: O(n log n) due to sorting, where n is weights.length
     * Space complexity: O(1) extra space beyond the sorting implementation details
     */
    public int maxCourierPairs(int[] weights, int limit) {
        // Sort the array so we can efficiently try to match the lightest remaining
        // courier with the heaviest remaining courier.
        Arrays.sort(weights);

        // left starts at the beginning of the sorted array:
        // it always points to the lightest courier not yet considered.
        int left = 0;

        // right starts at the end of the sorted array:
        // it always points to the heaviest courier not yet considered.
        int right = weights.length - 1;

        // This will count how many valid pairs we successfully form.
        int pairs = 0;

        // We need at least two different couriers to form a pair,
        // so continue while left is strictly less than right.
        while (left < right) {
            // Compute the combined weight of the current lightest and heaviest couriers.
            // We cast to long for extra safety, although int is sufficient under constraints.
            long sum = (long) weights[left] + weights[right];

            // Case 1:
            // If the lightest and heaviest can ride together within the limit,
            // then this is a valid pair.
            if (sum <= limit) {
                // Count this pair.
                pairs++;

                // Move both pointers inward because both couriers are now used.
                left++;
                right--;
            } else {
                // Case 2:
                // The heaviest courier is too heavy even when paired with the lightest.
                //
                // Since the array is sorted, any courier between left and right is
                // at least as heavy as weights[left]. Therefore, the heaviest courier
                // cannot pair with anyone at all.
                //
                // So we must leave this heaviest courier unpaired and move right inward.
                right--;
            }
        }

        // Return the maximum number of valid pairs found.
        return pairs;
    }

    /**
     * A convenience method that creates a copy of the input array before solving.
     * This is useful when the caller wants to preserve the original order of the input.
     *
     * @param weights the array of courier weights
     * @param limit the maximum allowed combined weight for a pair
     * @return the maximum number of valid pairs
     * Time complexity: O(n log n)
     * Space complexity: O(n) because a copy of the array is created
     */
    public int maxCourierPairsWithoutModifyingInput(int[] weights, int limit) {
        int[] copy = Arrays.copyOf(weights, weights.length);
        return maxCourierPairs(copy, limit);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and a few additional beginner-friendly test cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(k * n log n) across the demonstrated test cases
     * Space complexity: O(n) for copied arrays used in demonstrations
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1:
        // weights = [40, 55, 60, 65, 80], limit = 120
        //
        // Sorted: [40, 55, 60, 65, 80]
        // Try 40 + 80 = 120 -> valid, pairs = 1
        // Remaining: [55, 60, 65]
        // Try 55 + 65 = 120 -> valid, pairs = 2
        // Remaining: [60]
        // No more pairs possible
        //
        // Expected output: 2
        int[] weights1 = {40, 55, 60, 65, 80};
        int limit1 = 120;
        int result1 = solution.maxCourierPairsWithoutModifyingInput(weights1, limit1);
        System.out.println("Example 1 Result: " + result1);

        // Sample 2:
        // weights = [30, 30, 45, 70, 75, 90], limit = 105
        //
        // Sorted: [30, 30, 45, 70, 75, 90]
        // Try 30 + 90 = 120 -> too heavy, so 90 cannot pair with anyone
        // Try 30 + 75 = 105 -> valid, pairs = 1
        // Remaining: [30, 45, 70]
        // Try 30 + 70 = 100 -> valid, pairs = 2
        // Remaining: [45]
        // No more pairs possible
        //
        // Expected output: 2
        int[] weights2 = {30, 30, 45, 70, 75, 90};
        int limit2 = 105;
        int result2 = solution.maxCourierPairsWithoutModifyingInput(weights2, limit2);
        System.out.println("Example 2 Result: " + result2);

        // Additional test 1:
        // All can pair perfectly.
        int[] weights3 = {50, 50, 50, 50};
        int limit3 = 100;
        int result3 = solution.maxCourierPairsWithoutModifyingInput(weights3, limit3);
        System.out.println("Additional Test 1 Result: " + result3);

        // Additional test 2:
        // No pair possible.
        int[] weights4 = {80, 90, 100};
        int limit4 = 50;
        int result4 = solution.maxCourierPairsWithoutModifyingInput(weights4, limit4);
        System.out.println("Additional Test 2 Result: " + result4);

        // Additional test 3:
        // Duplicate weights handled correctly.
        int[] weights5 = {20, 20, 20, 20, 20};
        int limit5 = 40;
        int result5 = solution.maxCourierPairsWithoutModifyingInput(weights5, limit5);
        System.out.println("Additional Test 3 Result: " + result5);
    }
}