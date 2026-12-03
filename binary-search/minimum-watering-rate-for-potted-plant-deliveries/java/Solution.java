import java.util.*;

/*
 * Title: Minimum Watering Rate for Potted Plant Deliveries
 * Difficulty: Medium
 * Topic: Binary Search
 *
 * Problem Description:
 * A nursery prepares potted plants for delivery in a fixed order. The i-th plant needs water[i]
 * milliliters of water before it can be loaded onto the truck. A single watering machine works
 * at a constant rate of x milliliters per hour, and plants are watered one at a time in the given
 * order. Watering a plant can be split across hours, but the machine cannot work on two plants at
 * the same time. For logistics reasons, all plants must be fully watered within h hours.
 *
 * Your task is to find the minimum integer watering rate x such that the entire list of plants can
 * be completed within h hours.
 *
 * If the machine waters at rate x, then the time needed for a plant requiring water[i] milliliters
 * is ceil(water[i] / x) hours. The total time is the sum of these values over all plants.
 *
 * Return the smallest possible integer x.
 *
 * Constraints:
 * - 1 <= water.length <= 100000
 * - 1 <= water[i] <= 1000000000
 * - water.length <= h <= 1000000000
 * - x must be a positive integer
 *
 * This problem is designed to test whether you can recognize a monotonic search space:
 * if a watering rate x is fast enough, then any larger rate is also fast enough.
 * An efficient solution should avoid checking every possible rate directly and instead
 * use binary search over the answer space.
 *
 * Example 1:
 * Input: water = [30, 11, 23, 4, 20], h = 6
 * Output: 23
 * Explanation:
 * At rate 23, the required time is:
 * ceil(30/23) + ceil(11/23) + ceil(23/23) + ceil(4/23) + ceil(20/23)
 * = 2 + 1 + 1 + 1 + 1 = 6 hours.
 * Any smaller rate takes more than 6 hours.
 *
 * Example 2:
 * Input: water = [5, 8, 10], h = 7
 * Output: 4
 * Explanation:
 * At rate 4, the total time is:
 * ceil(5/4) + ceil(8/4) + ceil(10/4) = 2 + 2 + 3 = 7.
 * At rate 3, the total becomes 2 + 3 + 4 = 9, which is too slow.
 */

public class Solution {

    /**
     * Finds the minimum integer watering rate needed to finish watering all plants within h hours.
     *
     * The key idea is binary search on the answer:
     * - A smaller watering rate means more total hours.
     * - A larger watering rate means fewer total hours.
     * - Therefore, the condition "can finish within h hours" is monotonic.
     *
     * Search range:
     * - Minimum possible rate is 1 milliliter per hour.
     * - Maximum possible rate is max(water), because at that rate any single plant takes at most 1 hour.
     *
     * @param water the array where water[i] is the amount of water needed for the i-th plant
     * @param h the maximum total number of hours allowed
     * @return the smallest positive integer watering rate that allows all plants to be completed within h hours
     *
     * Time complexity: O(n log m), where n is water.length and m is the maximum value in water
     * Space complexity: O(1), ignoring input storage
     */
    public int minWateringRate(int[] water, int h) {
        // Step 1:
        // Determine the upper bound for binary search.
        // The slowest possible valid answer cannot exceed the largest single water requirement,
        // because if the machine waters at that rate, each plant finishes in at most 1 hour.
        int maxWater = 0;
        for (int amount : water) {
            maxWater = Math.max(maxWater, amount);
        }

        // Step 2:
        // Set the binary search boundaries.
        // left  = smallest possible rate
        // right = largest necessary rate
        int left = 1;
        int right = maxWater;

        // Step 3:
        // Perform standard binary search to find the minimum valid rate.
        // Invariant:
        // - Any rate < left is known to be invalid.
        // - There exists at least one valid rate in [left, right].
        while (left < right) {
            // Use this form to avoid overflow:
            // mid = left + (right - left) / 2
            int mid = left + (right - left) / 2;

            // Step 4:
            // Check whether this candidate rate is fast enough.
            if (canFinish(water, h, mid)) {
                // If mid works, it might be the answer,
                // but there could still be a smaller valid rate.
                // So keep searching on the left half, including mid.
                right = mid;
            } else {
                // If mid does not work, then every rate <= mid also does not work
                // because smaller rates are even slower.
                // So discard the left half and search strictly above mid.
                left = mid + 1;
            }
        }

        // Step 5:
        // When left == right, binary search has converged to the smallest valid rate.
        return left;
    }

    /**
     * Checks whether all plants can be watered within h hours at a given watering rate.
     *
     * For each plant, required time is:
     * ceil(water[i] / rate)
     *
     * To compute ceiling division using integers safely:
     * ceil(a / b) = (a + b - 1) / b
     *
     * We accumulate the total hours and stop early if the total already exceeds h.
     * Early stopping improves performance in practice.
     *
     * @param water the array of water requirements for each plant
     * @param h the maximum allowed total hours
     * @param rate the candidate watering rate in milliliters per hour
     * @return true if all plants can be completed within h hours at the given rate; false otherwise
     *
     * Time complexity: O(n), where n is water.length
     * Space complexity: O(1)
     */
    public boolean canFinish(int[] water, int h, int rate) {
        // Use long because the total hours can exceed the range of int
        // during intermediate computation when the input is large.
        long totalHours = 0;

        // Process plants one by one in the given order.
        for (int amount : water) {
            // Compute ceil(amount / rate) using integer arithmetic.
            totalHours += (amount + (long) rate - 1) / rate;

            // If we already exceeded h, there is no need to continue.
            if (totalHours > h) {
                return false;
            }
        }

        // If total required hours never exceeded h, the rate is sufficient.
        return totalHours <= h;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * It also prints a few verification details so a beginner can see that the outputs
     * match the expected answers.
     *
     * @param args command-line arguments (not used)
     *
     * @return nothing
     *
     * Time complexity: O(n log m) per demonstration call
     * Space complexity: O(1), ignoring input arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] water1 = {30, 11, 23, 4, 20};
        int h1 = 6;
        int result1 = solution.minWateringRate(water1, h1);
        System.out.println("Example 1:");
        System.out.println("Input: water = " + Arrays.toString(water1) + ", h = " + h1);
        System.out.println("Output: " + result1);
        System.out.println("Expected: 23");
        System.out.println();

        // Example 2
        int[] water2 = {5, 8, 10};
        int h2 = 7;
        int result2 = solution.minWateringRate(water2, h2);
        System.out.println("Example 2:");
        System.out.println("Input: water = " + Arrays.toString(water2) + ", h = " + h2);
        System.out.println("Output: " + result2);
        System.out.println("Expected: 4");
        System.out.println();

        // Optional extra demonstration
        int[] water3 = {1, 1, 1, 1};
        int h3 = 4;
        int result3 = solution.minWateringRate(water3, h3);
        System.out.println("Extra Example:");
        System.out.println("Input: water = " + Arrays.toString(water3) + ", h = " + h3);
        System.out.println("Output: " + result3);
        System.out.println("Expected: 1");
    }
}