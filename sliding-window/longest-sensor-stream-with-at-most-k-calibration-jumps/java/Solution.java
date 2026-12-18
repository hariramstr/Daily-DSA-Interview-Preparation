import java.util.*;

/*
Title: Longest Sensor Stream With At Most K Calibration Jumps
Difficulty: Hard
Topic: Sliding Window

Problem Description:
You are given an array readings where readings[i] is the numeric output of a sensor at second i, and an integer k. A contiguous time window is considered calibration-friendly if, after sorting the values inside that window, the difference between every pair of adjacent sorted values is at most k. Intuitively, the window may contain noise, but it cannot contain a large calibration jump between nearby values once the readings are viewed in order.

Return the length of the longest calibration-friendly contiguous subarray of readings.

A subarray is contiguous, meaning it consists of readings[l], readings[l+1], ..., readings[r] for some 0 <= l <= r < n.

This is a hard sliding window problem because the validity of a window depends on the sorted order of its elements, not their original positions. Efficient solutions typically maintain the current window values in sorted form and detect whether any adjacent sorted pair differs by more than k while expanding and shrinking the window.

Constraints:
- 1 <= readings.length <= 200000
- -1000000000 <= readings[i] <= 1000000000
- 0 <= k <= 1000000000

Example 1:
Input: readings = [5, 1, 3, 2, 4], k = 1
Output: 5
Explanation: The subarray [1, 3, 2, 4] can be sorted to [1, 2, 3, 4], and every adjacent difference is 1, so it is valid. The full array sorts to [1, 2, 3, 4, 5], which is also valid, so the answer is actually 5.

Example 2:
Input: readings = [1, 10, 2, 11, 3], k = 3
Output: 2
Explanation: Any window containing both a value near 1..3 and a value near 10..11 creates a sorted adjacent gap larger than 3. Valid windows include [1], [10], [2], [11], [3], [10, 11], and [1, 2] is not contiguous so it does not count. The longest valid contiguous window has length 2.
*/

/**
 * A complete runnable solution for finding the longest contiguous subarray such that,
 * after sorting the values inside that subarray, every adjacent pair differs by at most k.
 *
 * Core idea:
 * - Maintain a sliding window [left, right].
 * - Maintain all values currently inside the window in sorted order using a TreeMap
 *   that stores frequencies.
 * - Also maintain the multiset of gaps between adjacent distinct values currently present
 *   in the window. If the maximum such gap is <= k, then the window is valid.
 *
 * Why this works:
 * - After sorting a window, only adjacent sorted values matter.
 * - Duplicates create gap 0, which never hurts validity, so we only need to track
 *   gaps between adjacent distinct values.
 * - When inserting or removing one value, only local neighbor relationships change,
 *   so we can update the gap multiset in O(log n).
 */
public class Solution {

    /**
     * Stores the current window values in sorted order with multiplicity.
     * Key   = sensor reading value
     * Value = how many times it appears in the current window
     */
    private final TreeMap<Integer, Integer> counts = new TreeMap<>();

    /**
     * Stores how many times each adjacent gap currently exists between neighboring
     * distinct values in the sorted set of values present in the window.
     *
     * Example:
     * If distinct values are [1, 3, 8], then gaps are:
     * - 3 - 1 = 2
     * - 8 - 3 = 5
     * So gapCounts contains {2:1, 5:1}
     *
     * The window is valid iff gapCounts is empty OR gapCounts.lastKey() <= k.
     */
    private final TreeMap<Long, Integer> gapCounts = new TreeMap<>();

    /**
     * Finds the maximum length of a contiguous subarray such that after sorting that subarray,
     * every adjacent pair differs by at most k.
     *
     * Time complexity:
     * O(n log n), because each element is inserted into and removed from balanced trees
     * at most once, and each update/query is O(log n).
     *
     * Space complexity:
     * O(n) in the worst case for the maps storing window values and gaps.
     *
     * @param readings the sensor readings array
     * @param k the maximum allowed adjacent difference after sorting a window
     * @return the length of the longest valid contiguous subarray
     */
    public int longestCalibrationFriendlySubarray(int[] readings, int k) {
        // Clear state in case the same Solution instance is reused.
        counts.clear();
        gapCounts.clear();

        int left = 0;
        int best = 0;

        // Expand the right boundary one step at a time.
        for (int right = 0; right < readings.length; right++) {
            // Add the new value into our sorted window structure.
            addValue(readings[right]);

            // If the window becomes invalid, shrink from the left until it becomes valid again.
            while (!isWindowValid(k)) {
                removeValue(readings[left]);
                left++;
            }

            // At this point, [left, right] is valid.
            best = Math.max(best, right - left + 1);
        }

        return best;
    }

    /**
     * Adds one value into the current window and updates both:
     * 1) the frequency map of values
     * 2) the multiset of adjacent gaps between distinct values
     *
     * Detailed update logic:
     * - If the value already exists in the window, only its count increases.
     *   The set of distinct values does not change, so adjacent gaps do not change.
     * - If the value is new:
     *   - Find its predecessor and successor among distinct values.
     *   - Before insertion, predecessor and successor were adjacent to each other
     *     (if both existed), so their gap existed.
     *   - After insertion, that old gap disappears and is replaced by:
     *       value - predecessor
     *       successor - value
     *
     * Time complexity:
     * O(log n)
     *
     * Space complexity:
     * O(1) auxiliary beyond the maintained maps
     *
     * @param value the value to add into the current window
     * @return nothing
     */
    public void addValue(int value) {
        Integer currentCount = counts.get(value);

        // If this value is already present, we only increase multiplicity.
        // Distinct sorted neighbors do not change, so no gap updates are needed.
        if (currentCount != null) {
            counts.put(value, currentCount + 1);
            return;
        }

        // This is a brand-new distinct value entering the window.
        // We must update the adjacency structure among distinct values.
        Integer lower = counts.lowerKey(value);
        Integer higher = counts.higherKey(value);

        // If both lower and higher existed before insertion, they used to be adjacent.
        // That old gap is broken by inserting 'value' between them.
        if (lower != null && higher != null) {
            removeGap((long) higher - lower);
        }

        // Now 'value' becomes adjacent to lower and/or higher.
        if (lower != null) {
            addGap((long) value - lower);
        }
        if (higher != null) {
            addGap((long) higher - value);
        }

        // Finally record the new distinct value with count 1.
        counts.put(value, 1);
    }

    /**
     * Removes one occurrence of a value from the current window and updates both:
     * 1) the frequency map of values
     * 2) the multiset of adjacent gaps between distinct values
     *
     * Detailed update logic:
     * - If the value appears more than once, only its count decreases.
     *   The set of distinct values does not change, so adjacent gaps do not change.
     * - If this removal deletes the value entirely from the window:
     *   - Find its predecessor and successor among distinct values.
     *   - Before removal, gaps involving this value existed:
     *       value - predecessor
     *       successor - value
     *   - After removal, predecessor and successor become adjacent again,
     *     so we restore gap:
     *       successor - predecessor
     *
     * Important detail:
     * We query lower/higher before removing the key from the TreeMap, because we need
     * the current neighborhood around this distinct value.
     *
     * Time complexity:
     * O(log n)
     *
     * Space complexity:
     * O(1) auxiliary beyond the maintained maps
     *
     * @param value the value to remove from the current window
     * @return nothing
     */
    public void removeValue(int value) {
        int currentCount = counts.get(value);

        // If multiple copies exist, only reduce multiplicity.
        // Distinct-value adjacency remains unchanged.
        if (currentCount > 1) {
            counts.put(value, currentCount - 1);
            return;
        }

        // This value will disappear completely from the set of distinct values.
        Integer lower = counts.lowerKey(value);
        Integer higher = counts.higherKey(value);

        // Remove the gaps that currently involve 'value'.
        if (lower != null) {
            removeGap((long) value - lower);
        }
        if (higher != null) {
            removeGap((long) higher - value);
        }

        // After removing 'value', lower and higher become adjacent again.
        if (lower != null && higher != null) {
            addGap((long) higher - lower);
        }

        counts.remove(value);
    }

    /**
     * Checks whether the current window is valid:
     * after sorting all values in the window, every adjacent pair must differ by at most k.
     *
     * Because we maintain all adjacent gaps between distinct sorted values:
     * - If there are no gaps, the window has size 0/1 distinct value and is trivially valid.
     * - Otherwise, the largest adjacent gap must be <= k.
     *
     * Time complexity:
     * O(log n) in the worst case because TreeMap.lastKey() is logarithmic
     *
     * Space complexity:
     * O(1)
     *
     * @param k the allowed maximum adjacent difference
     * @return true if the current window is valid, false otherwise
     */
    public boolean isWindowValid(int k) {
        if (gapCounts.isEmpty()) {
            return true;
        }
        return gapCounts.lastKey() <= (long) k;
    }

    /**
     * Adds one occurrence of a gap into the gap multiset.
     *
     * Time complexity:
     * O(log n)
     *
     * Space complexity:
     * O(1)
     *
     * @param gap the gap value to add
     * @return nothing
     */
    public void addGap(long gap) {
        gapCounts.put(gap, gapCounts.getOrDefault(gap, 0) + 1);
    }

    /**
     * Removes one occurrence of a gap from the gap multiset.
     *
     * Time complexity:
     * O(log n)
     *
     * Space complexity:
     * O(1)
     *
     * @param gap the gap value to remove
     * @return nothing
     */
    public void removeGap(long gap) {
        int count = gapCounts.get(gap);
        if (count == 1) {
            gapCounts.remove(gap);
        } else {
            gapCounts.put(gap, count - 1);
        }
    }

    /**
     * A convenience wrapper often expected by online judges.
     *
     * Time complexity:
     * O(n log n)
     *
     * Space complexity:
     * O(n)
     *
     * @param readings the sensor readings array
     * @param k the maximum allowed adjacent difference after sorting
     * @return the longest valid contiguous subarray length
     */
    public int solve(int[] readings, int k) {
        return longestCalibrationFriendlySubarray(readings, k);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Verified examples:
     * 1) [5, 1, 3, 2, 4], k = 1
     *    Sorted full array is [1, 2, 3, 4, 5], all adjacent gaps are 1, so answer = 5.
     *
     * 2) [1, 10, 2, 11, 3], k = 3
     *    Any window mixing the low cluster {1,2,3} with the high cluster {10,11}
     *    creates a large sorted adjacent gap > 3, so the best contiguous valid length = 2.
     *
     * Time complexity:
     * O(n log n) for each demonstration call
     *
     * Space complexity:
     * O(n)
     *
     * @param args command-line arguments, not used
     * @return nothing
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] readings1 = {5, 1, 3, 2, 4};
        int k1 = 1;
        int result1 = solution.solve(readings1, k1);
        System.out.println("Example 1 result: " + result1); // Expected: 5

        int[] readings2 = {1, 10, 2, 11, 3};
        int k2 = 3;
        int result2 = solution.solve(readings2, k2);
        System.out.println("Example 2 result: " + result2); // Expected: 2

        // A few extra quick sanity checks for beginners:
        int[] readings3 = {7};
        int k3 = 0;
        System.out.println("Single element result: " + solution.solve(readings3, k3)); // Expected: 1

        int[] readings4 = {4, 4, 4, 4};
        int k4 = 0;
        System.out.println("All equal result: " + solution.solve(readings4, k4)); // Expected: 4

        int[] readings5 = {1, 100, 200};
        int k5 = 50;
        System.out.println("Separated values result: " + solution.solve(readings5, k5)); // Expected: 1
    }
}