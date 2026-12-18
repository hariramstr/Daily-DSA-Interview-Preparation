import java.util.*;

/*
 * Title: Minimum Router Radius for Riverside Cafes
 * Difficulty: Medium
 * Topic: Binary Search
 *
 * Problem Description:
 * A city has opened a line of cafes along a riverside walkway. The walkway is modeled as a
 * 1-dimensional number line. You are given an integer array cafes, where cafes[i] is the
 * position of the i-th cafe, and an integer array routers, where routers[j] is the position
 * of a Wi-Fi router already installed somewhere on the same line. A router with signal radius
 * r covers every cafe whose distance from that router is at most r.
 *
 * Your task is to return the minimum integer radius r such that every cafe is covered by at
 * least one router.
 *
 * The arrays are not guaranteed to be sorted. Positions may be negative, and multiple cafes
 * or routers may share the same position. You should design an algorithm that is efficient
 * for large inputs. A brute-force comparison of every cafe with every router will be too slow.
 *
 * A common approach is to sort the router positions and, for each cafe, use binary search to
 * find the closest router on the left or right. The answer is the maximum of these nearest-router
 * distances across all cafes.
 *
 * Constraints:
 * - 1 <= cafes.length, routers.length <= 2 * 10^5
 * - -10^9 <= cafes[i], routers[j] <= 10^9
 * - The answer fits in a 32-bit signed integer
 *
 * Example 1:
 * Input: cafes = [1, 5, 9], routers = [2, 8]
 * Output: 3
 * Explanation: Cafe 1 is 1 unit from router 2, cafe 5 is 3 units from the nearest router
 * (2 or 8), and cafe 9 is 1 unit from router 8. The smallest radius that covers all cafes is 3.
 *
 * Example 2:
 * Input: cafes = [-4, 0, 7, 15], routers = [-2, 10]
 * Output: 5
 * Explanation: Distances to the nearest router are 2, 2, 3, and 5 respectively. Therefore,
 * the minimum required radius is 5.
 */

public class Solution {

    /**
     * Computes the minimum integer router radius needed so that every cafe is covered by at least
     * one router.
     *
     * Strategy:
     * 1. Sort the router positions.
     * 2. For each cafe, use binary search to find the insertion point of that cafe in the sorted
     *    router array.
     * 3. The nearest router must be either:
     *    - the router immediately to the left of the insertion point, or
     *    - the router at the insertion point itself (the first router >= cafe position).
     * 4. Compute the distance to the nearest of those candidates.
     * 5. The answer is the maximum such nearest distance across all cafes.
     *
     * @param cafes the positions of all cafes on the number line
     * @param routers the positions of all routers on the number line
     * @return the minimum integer radius required to cover every cafe
     * Time complexity: O(m log m + n log m), where n = cafes.length and m = routers.length
     * Space complexity: O(1) extra space beyond the sorting implementation details
     */
    public int minimumRouterRadius(int[] cafes, int[] routers) {
        // Sort router positions first.
        // This is the key preprocessing step that allows us to use binary search efficiently.
        Arrays.sort(routers);

        // This variable will store the final answer.
        // Specifically, it tracks the largest "nearest router distance" seen among all cafes.
        int requiredRadius = 0;

        // Process each cafe independently.
        for (int cafe : cafes) {
            // For the current cafe, find the distance to the nearest router.
            int nearestDistance = distanceToNearestRouter(cafe, routers);

            // The overall radius must be large enough to cover this cafe too.
            // Therefore, we take the maximum over all cafes.
            requiredRadius = Math.max(requiredRadius, nearestDistance);
        }

        return requiredRadius;
    }

    /**
     * Finds the distance from a single cafe to its nearest router using binary search on the
     * sorted router array.
     *
     * Detailed idea:
     * - We search for the first router position that is >= cafePosition.
     * - That gives us the "right candidate".
     * - The router just before that index, if it exists, is the "left candidate".
     * - The nearest router must be one of these two.
     *
     * @param cafePosition the position of the cafe whose nearest router distance we want
     * @param sortedRouters the router positions sorted in non-decreasing order
     * @return the minimum distance from the cafe to any router
     * Time complexity: O(log m), where m = sortedRouters.length
     * Space complexity: O(1)
     */
    public int distanceToNearestRouter(int cafePosition, int[] sortedRouters) {
        // Find the first index i such that sortedRouters[i] >= cafePosition.
        int rightIndex = lowerBound(sortedRouters, cafePosition);

        // We use long during distance calculations for complete safety,
        // even though the final answer is guaranteed to fit in int.
        long bestDistance = Long.MAX_VALUE;

        // Candidate 1: router on the right side (or exactly at the cafe position).
        if (rightIndex < sortedRouters.length) {
            long distanceToRight = Math.abs((long) sortedRouters[rightIndex] - cafePosition);
            bestDistance = Math.min(bestDistance, distanceToRight);
        }

        // Candidate 2: router immediately on the left side.
        if (rightIndex - 1 >= 0) {
            long distanceToLeft = Math.abs((long) sortedRouters[rightIndex - 1] - cafePosition);
            bestDistance = Math.min(bestDistance, distanceToLeft);
        }

        return (int) bestDistance;
    }

    /**
     * Returns the first index at which target could be inserted in the sorted array without
     * violating sorted order. In other words, it returns the first index i such that
     * array[i] >= target. If no such index exists, it returns array.length.
     *
     * This is the classic "lower bound" binary search.
     *
     * @param array a sorted integer array
     * @param target the value to search for
     * @return the first index with value >= target, or array.length if none exists
     * Time complexity: O(log n), where n = array.length
     * Space complexity: O(1)
     */
    public int lowerBound(int[] array, int target) {
        int left = 0;
        int right = array.length; // exclusive upper bound

        // Standard binary search over the half-open interval [left, right).
        while (left < right) {
            // Safe midpoint calculation.
            int mid = left + (right - left) / 2;

            // If array[mid] is smaller than target, then lower bound must be to the right of mid.
            if (array[mid] < target) {
                left = mid + 1;
            } else {
                // Otherwise, mid could be the answer, so keep it in the search range.
                right = mid;
            }
        }

        // At loop end, left == right and points to the first index with value >= target.
        return left;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement and prints
     * the results.
     *
     * Verified examples:
     * Example 1:
     * cafes = [1, 5, 9], routers = [2, 8]
     * nearest distances = [1, 3, 1]
     * answer = 3
     *
     * Example 2:
     * cafes = [-4, 0, 7, 15], routers = [-2, 10]
     * nearest distances = [2, 2, 3, 5]
     * answer = 5
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(m log m + n log m) per demonstration call
     * Space complexity: O(1) extra space beyond sorting implementation details
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] cafes1 = {1, 5, 9};
        int[] routers1 = {2, 8};
        int result1 = solution.minimumRouterRadius(cafes1, routers1);
        System.out.println("Example 1 Result: " + result1); // Expected: 3

        int[] cafes2 = {-4, 0, 7, 15};
        int[] routers2 = {-2, 10};
        int result2 = solution.minimumRouterRadius(cafes2, routers2);
        System.out.println("Example 2 Result: " + result2); // Expected: 5

        // Additional small demonstration with duplicates and negative positions.
        int[] cafes3 = {-5, -5, 0, 4, 10};
        int[] routers3 = {-6, 4, 4, 11};
        int result3 = solution.minimumRouterRadius(cafes3, routers3);
        System.out.println("Additional Example Result: " + result3);
    }
}