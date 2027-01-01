import java.util.*;

/*
 * Title: Pair Campers for a Shared Tent
 * Difficulty: Easy
 * Topic: Two Pointers
 *
 * Problem Description:
 * A campsite organizer has a list of camper gear weights. Each tent can hold at most two campers,
 * and the combined gear weight of the two campers assigned to the same tent cannot exceed a given limit.
 * Every camper must be assigned to exactly one tent, either alone or paired with one other camper.
 *
 * Given an integer array weights where weights[i] is the gear weight of the i-th camper, and an integer
 * limit representing the maximum total gear weight allowed in one tent, return the minimum number of tents
 * needed to accommodate all campers.
 *
 * You should design an efficient solution. A common interview-friendly approach is to sort the weights
 * and use two pointers: one pointer for the lightest remaining camper and one for the heaviest remaining camper.
 * If the lightest and heaviest campers can share a tent without exceeding the limit, place them together.
 * Otherwise, the heaviest camper must take a tent alone.
 *
 * Constraints:
 * - 1 <= weights.length <= 50000
 * - 1 <= weights[i] <= limit <= 100000
 * - At most two campers can be placed in one tent
 *
 * Example 1:
 * Input: weights = [3, 2, 2, 1], limit = 3
 * Output: 3
 * Explanation: One optimal arrangement is [1,2], [2], [3]. So 3 tents are enough.
 *
 * Example 2:
 * Input: weights = [1, 2, 4, 3], limit = 4
 * Output: 3
 * Explanation: One optimal arrangement is [1,3], [2], [4]. Using only 2 tents is impossible because
 * the camper with weight 4 cannot share with anyone.
 */
public class Solution {

    /**
     * Computes the minimum number of tents needed so that:
     * - each tent holds at most two campers
     * - the total weight in a tent does not exceed the given limit
     *
     * Approach:
     * 1. Sort the weights in non-decreasing order.
     * 2. Use two pointers:
     *    - left points to the lightest remaining camper
     *    - right points to the heaviest remaining camper
     * 3. Always try to place the heaviest camper first:
     *    - If the lightest + heaviest fit together, pair them and move both pointers.
     *    - Otherwise, the heaviest must go alone, so move only the right pointer.
     * 4. Each iteration uses exactly one tent.
     *
     * Why this greedy strategy works:
     * - The heaviest camper is the hardest one to place.
     * - If the heaviest camper cannot share with the lightest camper, then the heaviest camper
     *   cannot share with anyone else either, because everyone else is heavier than the lightest.
     * - So in that case, giving the heaviest camper a tent alone is forced and optimal.
     *
     * @param weights the array of camper gear weights
     * @param limit the maximum total weight allowed in one tent
     * @return the minimum number of tents required to accommodate all campers
     * Time complexity: O(n log n) because of sorting, where n is weights.length
     * Space complexity: O(1) extra space beyond the sort's internal usage; Arrays.sort on primitives is in-place
     */
    public int minTents(int[] weights, int limit) {
        // Sort the array so we can efficiently match the lightest and heaviest remaining campers.
        Arrays.sort(weights);

        // left starts at the lightest camper not yet assigned to a tent.
        int left = 0;

        // right starts at the heaviest camper not yet assigned to a tent.
        int right = weights.length - 1;

        // This will count how many tents we use.
        int tents = 0;

        // Continue until all campers have been assigned.
        // When left passes right, there are no campers left.
        while (left <= right) {
            // We are definitely going to use one tent for the heaviest remaining camper.
            // The only question is whether we can also place the lightest remaining camper
            // into the same tent.
            if (weights[left] + weights[right] <= limit) {
                // The lightest and heaviest campers can share a tent.
                //
                // This is a very good pairing because:
                // - we successfully place the heaviest camper
                // - we also use up the lightest camper
                // - this leaves the middle weights for future pairings
                left++;
                right--;
            } else {
                // The lightest and heaviest campers cannot share.
                //
                // Since the array is sorted, any camper heavier than weights[left]
                // also cannot share with weights[right].
                //
                // Therefore, the heaviest camper must go alone in a tent.
                right--;
            }

            // In both cases above, exactly one tent has been used.
            tents++;
        }

        return tents;
    }

    /**
     * A helper method that prints a detailed demonstration for one test case.
     * This is useful for beginners to see the input and output clearly.
     *
     * @param weights the camper weights for the test case
     * @param limit the maximum total weight allowed in one tent
     * @return the computed minimum number of tents for the given input
     * Time complexity: O(n log n) because it delegates to minTents
     * Space complexity: O(n) due to copying the input array for safe demonstration
     */
    public int demonstrateCase(int[] weights, int limit) {
        // Copy the array so that printing the original input remains intuitive
        // and we do not unexpectedly mutate the caller's data.
        int[] copy = Arrays.copyOf(weights, weights.length);

        int result = minTents(copy, limit);

        System.out.println("weights = " + Arrays.toString(weights) + ", limit = " + limit);
        System.out.println("Minimum tents needed = " + result);
        System.out.println();

        return result;
    }

    /**
     * Main method to demonstrate the solution using the sample inputs from the problem statement.
     *
     * It also verifies that the outputs match the expected answers:
     * - Example 1 should produce 3
     * - Example 2 should produce 3
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n log n) per demonstrated test case
     * Space complexity: O(n) per demonstrated test case due to array copying for display
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // Input: [3, 2, 2, 1], limit = 3
        // Sorted: [1, 2, 2, 3]
        //
        // Step-by-step reasoning:
        // - Try 1 + 3 = 4, which is too heavy, so 3 goes alone. tents = 1
        // - Try 1 + 2 = 3, which fits, so pair them. tents = 2
        // - Remaining camper 2 goes alone. tents = 3
        //
        // Final answer: 3
        int result1 = solution.demonstrateCase(new int[]{3, 2, 2, 1}, 3);
        System.out.println("Expected: 3, Actual: " + result1);
        System.out.println();

        // Example 2:
        // Input: [1, 2, 4, 3], limit = 4
        // Sorted: [1, 2, 3, 4]
        //
        // Step-by-step reasoning:
        // - Try 1 + 4 = 5, too heavy, so 4 goes alone. tents = 1
        // - Try 1 + 3 = 4, fits, so pair them. tents = 2
        // - Remaining camper 2 goes alone. tents = 3
        //
        // Final answer: 3
        int result2 = solution.demonstrateCase(new int[]{1, 2, 4, 3}, 4);
        System.out.println("Expected: 3, Actual: " + result2);
        System.out.println();

        // Additional beginner-friendly test cases:

        // Single camper: always needs exactly one tent.
        int result3 = solution.demonstrateCase(new int[]{5}, 5);
        System.out.println("Expected: 1, Actual: " + result3);
        System.out.println();

        // All campers can pair perfectly.
        int result4 = solution.demonstrateCase(new int[]{1, 1, 2, 2}, 3);
        System.out.println("Expected: 2, Actual: " + result4);
        System.out.println();

        // No pairings possible because each heavy camper exceeds pairing options.
        int result5 = solution.demonstrateCase(new int[]{4, 4, 4}, 4);
        System.out.println("Expected: 3, Actual: " + result5);
    }
}