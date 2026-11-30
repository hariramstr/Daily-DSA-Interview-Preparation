import java.util.*;

/*
 * Title: Minimum Lamp Radius for Riverside Benches
 * Difficulty: Medium
 * Topic: Binary Search
 *
 * Problem Description:
 * A city is installing identical street lamps along a straight riverside walkway.
 * The positions of the benches that must be illuminated are given in a sorted or
 * unsorted integer array benches, and the positions of the installed lamp poles
 * are given in another integer array lamps.
 *
 * A lamp with radius r illuminates every bench whose position is within distance r
 * from that lamp. Your task is to compute the minimum integer radius r such that
 * every bench is illuminated by at least one lamp.
 *
 * You may assume all benches and lamps lie on the same 1D number line, and positions
 * may be negative or positive. The answer must be the smallest possible radius that
 * covers all benches.
 *
 * A common efficient approach is to sort the lamp positions and, for each bench,
 * use binary search to find the nearest lamp on the left or right. The required
 * radius is the maximum among these nearest-lamp distances.
 *
 * Return that minimum radius.
 *
 * Constraints:
 * - 1 <= benches.length <= 100000
 * - 1 <= lamps.length <= 100000
 * - -10^9 <= benches[i], lamps[i] <= 10^9
 * - The arrays may be unsorted
 * - The result fits in a 32-bit signed integer
 *
 * Example 1:
 * Input: benches = [2, 8, 14], lamps = [5, 11]
 * Output: 3
 * Explanation:
 * Bench 2 is covered by lamp 5 with radius 3.
 * Bench 8 is 3 away from lamp 5 and 3 away from lamp 11.
 * Bench 14 is 3 away from lamp 11.
 * So radius 3 is sufficient, and no smaller radius can cover bench 2 and bench 14.
 *
 * Example 2:
 * Input: benches = [-7, -2, 4, 13], lamps = [-5, 10]
 * Output: 6
 * Explanation:
 * Distances to the nearest lamp are 2, 3, 6, and 3 respectively.
 * The largest of these is 6, so the minimum radius required is 6.
 */

public class Solution {

    /**
     * Computes the minimum integer lamp radius required so that every bench is illuminated.
     *
     * The core idea is:
     * 1. Sort the lamp positions.
     * 2. For each bench, find the nearest lamp using binary search.
     * 3. The minimum radius needed for that bench is the distance to its nearest lamp.
     * 4. Since every bench must be covered, the final answer is the maximum of those distances.
     *
     * @param benches the positions of benches that must be illuminated; may be unsorted
     * @param lamps the positions of installed lamp poles; may be unsorted
     * @return the smallest integer radius that allows all benches to be illuminated
     * Time complexity: O(m log m + n log m), where n = benches.length and m = lamps.length
     * Space complexity: O(1) extra space beyond the sorting implementation details
     */
    public int minimumLampRadius(int[] benches, int[] lamps) {
        // Defensive handling:
        // According to the constraints, both arrays have at least one element.
        // Still, validating inputs makes the method safer and easier to understand.
        if (benches == null || benches.length == 0) {
            return 0;
        }
        if (lamps == null || lamps.length == 0) {
            throw new IllegalArgumentException("At least one lamp is required to illuminate benches.");
        }

        // We sort the lamp positions because binary search only works correctly on sorted data.
        Arrays.sort(lamps);

        // This variable will store the final answer:
        // the largest "nearest lamp distance" among all benches.
        int requiredRadius = 0;

        // Process each bench independently.
        for (int bench : benches) {
            // Find the distance from this bench to its nearest lamp.
            int nearestDistance = distanceToNearestLamp(bench, lamps);

            // Since every bench must be illuminated, the radius must be at least
            // as large as the worst-case bench requirement seen so far.
            requiredRadius = Math.max(requiredRadius, nearestDistance);
        }

        return requiredRadius;
    }

    /**
     * Finds the distance from a given bench to the nearest lamp using binary search.
     *
     * We search for the insertion position of the bench in the sorted lamps array.
     * That gives us up to two candidate lamps:
     * - the lamp immediately to the left
     * - the lamp immediately to the right
     *
     * The nearest lamp must be one of these two candidates.
     *
     * @param bench the position of the bench
     * @param sortedLamps the lamp positions in sorted order
     * @return the minimum distance from the bench to any lamp
     * Time complexity: O(log m), where m = sortedLamps.length
     * Space complexity: O(1)
     */
    public int distanceToNearestLamp(int bench, int[] sortedLamps) {
        // Find the first index i such that sortedLamps[i] >= bench.
        // This is often called the "lower bound" position.
        int rightIndex = lowerBound(sortedLamps, bench);

        // We will compare the nearest lamp on the right and the nearest lamp on the left.
        // Start with very large values so that missing candidates do not affect the minimum.
        long distanceToRight = Long.MAX_VALUE;
        long distanceToLeft = Long.MAX_VALUE;

        // If rightIndex is within bounds, then sortedLamps[rightIndex] is the first lamp
        // that is at or to the right of the bench.
        if (rightIndex < sortedLamps.length) {
            distanceToRight = Math.abs((long) sortedLamps[rightIndex] - bench);
        }

        // The lamp immediately to the left would be at index rightIndex - 1, if that exists.
        if (rightIndex - 1 >= 0) {
            distanceToLeft = Math.abs((long) sortedLamps[rightIndex - 1] - bench);
        }

        // The nearest lamp is whichever side gives the smaller distance.
        long best = Math.min(distanceToLeft, distanceToRight);

        // The problem guarantees the result fits in a 32-bit signed integer.
        return (int) best;
    }

    /**
     * Returns the first index at which the array value is greater than or equal to target.
     *
     * This is the classic lower-bound binary search.
     *
     * Example:
     * array = [5, 11], target = 8
     * lowerBound returns 1 because array[1] = 11 is the first value >= 8.
     *
     * Example:
     * array = [5, 11], target = 2
     * lowerBound returns 0 because array[0] = 5 is the first value >= 2.
     *
     * Example:
     * array = [5, 11], target = 14
     * lowerBound returns 2 because no value is >= 14, so insertion point is at the end.
     *
     * @param array a sorted integer array
     * @param target the value to search for
     * @return the first index i such that array[i] >= target; returns array.length if no such index exists
     * Time complexity: O(log n)
     * Space complexity: O(1)
     */
    public int lowerBound(int[] array, int target) {
        int left = 0;
        int right = array.length; // exclusive upper bound

        // Standard binary search on the half-open interval [left, right).
        while (left < right) {
            // Use this form to avoid overflow:
            int mid = left + (right - left) / 2;

            // If array[mid] is smaller than target, then lower bound must be to the right of mid.
            if (array[mid] < target) {
                left = mid + 1;
            } else {
                // Otherwise, mid could be the answer, so keep it in the search range.
                right = mid;
            }
        }

        // At loop end, left == right and points to the lower bound position.
        return left;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * It also prints the expected outputs so the results can be visually verified.
     *
     * @param args command-line arguments; not used
     * @return nothing
     * Time complexity: O(m log m + n log m) per demonstration call
     * Space complexity: O(1) extra space beyond sorting implementation details
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] benches1 = {2, 8, 14};
        int[] lamps1 = {5, 11};
        int result1 = solution.minimumLampRadius(benches1, lamps1);
        System.out.println("Example 1 Result: " + result1);
        System.out.println("Expected: 3");

        // Manual trace for correctness:
        // Bench 2  -> nearest lamp is 5, distance 3
        // Bench 8  -> nearest lamps are 5 and 11, both distance 3
        // Bench 14 -> nearest lamp is 11, distance 3
        // Maximum of [3, 3, 3] = 3

        // Example 2
        int[] benches2 = {-7, -2, 4, 13};
        int[] lamps2 = {-5, 10};
        int result2 = solution.minimumLampRadius(benches2, lamps2);
        System.out.println("Example 2 Result: " + result2);
        System.out.println("Expected: 6");

        // Manual trace for correctness:
        // Bench -7 -> nearest lamp is -5, distance 2
        // Bench -2 -> nearest lamp is -5, distance 3
        // Bench 4  -> nearest lamp is 10, distance 6
        // Bench 13 -> nearest lamp is 10, distance 3
        // Maximum of [2, 3, 6, 3] = 6

        // Additional demonstration with unsorted input to show that the method
        // correctly handles arrays that are not already sorted.
        int[] benches3 = {13, -7, 4, -2};
        int[] lamps3 = {10, -5};
        int result3 = solution.minimumLampRadius(benches3, lamps3);
        System.out.println("Unsorted Input Demo Result: " + result3);
        System.out.println("Expected: 6");
    }
}