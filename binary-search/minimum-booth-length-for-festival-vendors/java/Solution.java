import java.util.*;

/*
 * Title: Minimum Booth Length for Festival Vendors
 * Difficulty: Medium
 * Topic: Binary Search
 *
 * Problem Description:
 * A city is organizing a street festival and must place vendors along a straight road.
 * The road is represented by a sorted array positions, where positions[i] is the coordinate
 * of the i-th marked spot that can hold exactly one vendor. The city wants to assign exactly
 * k vendors to some of these spots. To keep setup simple, all chosen vendors must fit inside
 * one contiguous booth zone of fixed length L.
 *
 * In other words, there must exist a segment [x, x + L] that contains at least k spots from
 * positions, and the city may place vendors on any k of those spots.
 *
 * Your task is to return the minimum possible booth length L that allows placing all k vendors.
 *
 * This is a search problem on the answer: if a certain length L works, then any larger length
 * also works. You should design an algorithm efficient enough for large inputs.
 *
 * Constraints:
 * - 1 <= positions.length <= 2 * 10^5
 * - positions is sorted in non-decreasing order
 * - 0 <= positions[i] <= 10^9
 * - 1 <= k <= positions.length
 *
 * Example 1:
 * Input: positions = [1, 3, 6, 10, 15], k = 3
 * Output: 5
 * Explanation: Using the segment [1, 6], the city can place vendors at spots 1, 3, and 6.
 * No shorter booth length can cover 3 spots.
 *
 * Example 2:
 * Input: positions = [2, 2, 4, 7, 9, 11], k = 4
 * Output: 5
 * Explanation: The segment [2, 7] contains spots at 2, 2, 4, and 7, so length 5 is enough.
 * Length 4 cannot contain 4 spots.
 */

public class Solution {

    /**
     * Returns the minimum booth length L such that there exists some segment [x, x + L]
     * containing at least k positions.
     *
     * Core idea:
     * - If we choose any k spots that are consecutive in the sorted array, then the smallest
     *   segment covering them has length positions[i + k - 1] - positions[i].
     * - Therefore, the answer is the minimum value of positions[i + k - 1] - positions[i]
     *   over all valid starting indices i.
     *
     * Even though the problem hints at binary search on the answer, this direct sliding-window
     * observation is even simpler and more efficient. Still, a binary-search-based helper is
     * also included below for educational purposes.
     *
     * @param positions sorted array of spot coordinates; duplicates are allowed
     * @param k exact number of vendors that must fit inside one segment
     * @return the minimum booth length required
     * Time complexity: O(n), where n = positions.length
     * Space complexity: O(1)
     */
    public int minimumBoothLength(int[] positions, int k) {
        int n = positions.length;

        // If we only need to place 1 vendor, then a segment of length 0 is enough,
        // because any single point [x, x] can contain one chosen spot.
        if (k <= 1) {
            return 0;
        }

        // We will examine every window of exactly k consecutive spots.
        // Why consecutive?
        // Because if a segment contains at least k spots, then among those contained spots,
        // we can pick any k of them. In sorted order, those chosen k spots form a consecutive
        // block in the array of contained spots, and the segment must span from the first chosen
        // spot to the last chosen spot.
        //
        // So for each i:
        //   window = positions[i ... i + k - 1]
        //   required length = positions[i + k - 1] - positions[i]
        //
        // The minimum such span is the answer.
        int answer = Integer.MAX_VALUE;

        for (int i = 0; i + k - 1 < n; i++) {
            int j = i + k - 1;

            // Length needed to cover these k spots exactly.
            int currentLength = positions[j] - positions[i];

            // Keep the smallest possible length seen so far.
            if (currentLength < answer) {
                answer = currentLength;
            }
        }

        return answer;
    }

    /**
     * Alternative solution using binary search on the answer.
     *
     * This method is included because the problem explicitly mentions the monotonic property:
     * if a length L works, then any larger length also works.
     *
     * Binary search range:
     * - Minimum possible L = 0
     * - Maximum possible L = positions[n - 1] - positions[0]
     *
     * For each candidate length mid, we check whether some segment of length mid can contain
     * at least k spots.
     *
     * @param positions sorted array of spot coordinates; duplicates are allowed
     * @param k exact number of vendors that must fit inside one segment
     * @return the minimum booth length required
     * Time complexity: O(n log R), where R = positions[n - 1] - positions[0]
     * Space complexity: O(1)
     */
    public int minimumBoothLengthBinarySearch(int[] positions, int k) {
        int n = positions.length;

        if (k <= 1) {
            return 0;
        }

        int left = 0;
        int right = positions[n - 1] - positions[0];

        // Standard binary search for the smallest feasible length.
        while (left < right) {
            int mid = left + (right - left) / 2;

            // If length mid is enough, try to find an even smaller valid length.
            if (canFitKSpots(positions, k, mid)) {
                right = mid;
            } else {
                // Otherwise, mid is too small, so we must search larger lengths.
                left = mid + 1;
            }
        }

        return left;
    }

    /**
     * Checks whether there exists at least one segment of length L that contains at least k spots.
     *
     * We use a two-pointer / sliding-window technique:
     * - Let left be the start index of the current window.
     * - Move right from 0 to n - 1.
     * - While the span positions[right] - positions[left] is greater than L,
     *   move left forward to shrink the window.
     * - After adjustment, the window [left, right] is the largest valid window ending at right
     *   whose span is at most L.
     * - If its size is at least k, then L works.
     *
     * Important detail:
     * - Because positions is sorted, positions[right] - positions[left] is exactly the minimum
     *   segment length needed to cover all spots from left to right.
     *
     * @param positions sorted array of spot coordinates
     * @param k number of spots that must fit
     * @param length candidate booth length L
     * @return true if some segment of length L can contain at least k spots; false otherwise
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public boolean canFitKSpots(int[] positions, int k, int length) {
        int left = 0;

        for (int right = 0; right < positions.length; right++) {
            // If the current window is too wide, keep moving left forward
            // until the span becomes valid again.
            while (positions[right] - positions[left] > length) {
                left++;
            }

            // Number of spots currently inside the valid window [left, right].
            int count = right - left + 1;

            // If we can fit at least k spots, then this length is sufficient.
            if (count >= k) {
                return true;
            }
        }

        return false;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Also prints results from both the direct O(n) method and the binary-search method
     * to show they agree.
     *
     * Expected outputs:
     * - Example 1: 5
     * - Example 2: 5
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) for each direct call, O(n log R) for each binary-search call
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] positions1 = {1, 3, 6, 10, 15};
        int k1 = 3;

        int result1 = solution.minimumBoothLength(positions1, k1);
        int result1Binary = solution.minimumBoothLengthBinarySearch(positions1, k1);

        System.out.println("Example 1:");
        System.out.println("Positions: " + Arrays.toString(positions1));
        System.out.println("k = " + k1);
        System.out.println("Minimum booth length (O(n) method): " + result1);
        System.out.println("Minimum booth length (binary search method): " + result1Binary);
        System.out.println();

        int[] positions2 = {2, 2, 4, 7, 9, 11};
        int k2 = 4;

        int result2 = solution.minimumBoothLength(positions2, k2);
        int result2Binary = solution.minimumBoothLengthBinarySearch(positions2, k2);

        System.out.println("Example 2:");
        System.out.println("Positions: " + Arrays.toString(positions2));
        System.out.println("k = " + k2);
        System.out.println("Minimum booth length (O(n) method): " + result2);
        System.out.println("Minimum booth length (binary search method): " + result2Binary);
        System.out.println();

        // Additional quick sanity checks.
        int[] positions3 = {5};
        int k3 = 1;
        System.out.println("Additional Test 1:");
        System.out.println("Positions: " + Arrays.toString(positions3));
        System.out.println("k = " + k3);
        System.out.println("Minimum booth length: " + solution.minimumBoothLength(positions3, k3));
        System.out.println();

        int[] positions4 = {1, 1, 1, 1};
        int k4 = 3;
        System.out.println("Additional Test 2:");
        System.out.println("Positions: " + Arrays.toString(positions4));
        System.out.println("k = " + k4);
        System.out.println("Minimum booth length: " + solution.minimumBoothLength(positions4, k4));
    }
}