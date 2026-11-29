import java.util.*;

/*
Problem Title: Longest Sensor Window With Required Alert Diversity

Problem Description:
You are given an array alerts of length n, where alerts[i] is the alert type produced by a monitoring system at time i.
You are also given an integer array need of length m, where each need[j] = [type, minCount] means that any valid
window must contain alert type type at least minCount times. In addition, you are given an integer maxDistinct,
meaning the window may contain at most maxDistinct distinct alert types in total, including both required and
non-required types.

Your task is to return the length of the longest contiguous subarray of alerts that satisfies both conditions:
1. For every pair [type, minCount] in need, the window contains that type at least minCount times.
2. The number of distinct alert types inside the window is at most maxDistinct.

If no valid window exists, return 0.

This problem is designed for large log streams, so an efficient solution is required. A brute-force check of all
subarrays will time out. Be careful: a window can contain extra occurrences of required types, and it may also
contain unrelated types as long as the distinct-type limit is not exceeded. The challenge is to expand and shrink
the window while simultaneously tracking requirement satisfaction and distinct-count feasibility.

Constraints:
- 1 <= n <= 200000
- 1 <= alerts[i] <= 10^9
- 1 <= need.length <= 100000
- 1 <= type <= 10^9
- 1 <= minCount <= n
- All type values in need are unique
- 1 <= maxDistinct <= 100000

Example 1:
Input: alerts = [4,1,2,1,3,2,1,4,3,2], need = [[1,2],[2,2],[3,1]], maxDistinct = 4
Output: 8
Explanation: The window [1,2,1,3,2,1,4,3] has counts {1:3, 2:2, 3:2, 4:1}. It satisfies all minimum required counts
and uses 4 distinct types, so it is valid. No longer valid window exists.

Example 2:
Input: alerts = [7,5,7,8,5,9,7,5], need = [[7,2],[5,2],[8,1]], maxDistinct = 3
Output: 5
Explanation: The window [7,5,7,8,5] is valid because it contains two 7s, two 5s, and one 8, with exactly 3 distinct
types. Extending it to include 9 would violate the maxDistinct limit, so the answer is 5.
*/

public class Solution {

    /**
     * Computes the length of the longest contiguous subarray that:
     * 1) contains every required alert type at least its minimum required count, and
     * 2) contains at most maxDistinct distinct alert types in total.
     *
     * Core idea:
     * We use a sliding window [left, right].
     * - Expand right one step at a time.
     * - Track counts of alert types inside the current window.
     * - If distinct types exceed maxDistinct, move left forward until the window becomes feasible again.
     * - Among feasible windows, once all requirements are satisfied, we can safely move left forward across
     *   "removable" elements to make the left boundary as small-loss as possible while preserving validity.
     *   This gives the shortest valid left boundary for the current right, which in turn maximizes the window length
     *   for that right endpoint.
     *
     * Why this works:
     * - The distinct-type constraint is monotonic with shrinking: removing elements never increases distinct count.
     * - Requirement satisfaction can be tracked incrementally:
     *   when a required type reaches its needed count, one requirement becomes satisfied;
     *   when it drops below needed count, one requirement becomes unsatisfied.
     * - For each right endpoint, after restoring distinct feasibility, we greedily remove unnecessary elements from
     *   the left:
     *   * any non-required type with count > 1 can be removed,
     *   * any required type with count strictly above its minimum can be removed.
     *   After this trimming, the current window is the longest valid window ending at right.
     *
     * @param alerts the stream of alert types
     * @param need pairs [type, minCount] describing required alert frequencies
     * @param maxDistinct maximum number of distinct alert types allowed in a valid window
     * @return the maximum valid window length, or 0 if no valid window exists
     *
     * Time complexity: O(n + m), where n = alerts.length and m = need.length.
     * Each array index enters and leaves the sliding window at most once.
     *
     * Space complexity: O(u + m), where u is the number of distinct alert types that appear in the current processing
     * maps. In the worst case this is O(n + m).
     */
    public int longestSensorWindow(int[] alerts, int[][] need, int maxDistinct) {
        int n = alerts.length;
        int requiredTypes = need.length;

        // Map each required alert type -> minimum count needed.
        Map<Integer, Integer> requiredMin = new HashMap<>(requiredTypes * 2);
        for (int[] pair : need) {
            requiredMin.put(pair[0], pair[1]);
        }

        // Early impossibility check:
        // If the number of required distinct types itself is greater than maxDistinct,
        // then no window can ever be valid because every valid window must contain all required types.
        if (requiredTypes > maxDistinct) {
            return 0;
        }

        // Current counts of alert types inside the sliding window.
        Map<Integer, Integer> windowCount = new HashMap<>();

        // Number of distinct alert types currently inside the window.
        int distinctInWindow = 0;

        // Number of required types whose current count has already reached the needed minimum.
        int satisfiedRequired = 0;

        int left = 0;
        int best = 0;

        // Expand the window by moving 'right' from left to right across the array.
        for (int right = 0; right < n; right++) {
            int value = alerts[right];

            // Add alerts[right] into the window.
            int newCount = windowCount.getOrDefault(value, 0) + 1;
            windowCount.put(value, newCount);

            // If this type was absent before, the number of distinct types increases by 1.
            if (newCount == 1) {
                distinctInWindow++;
            }

            // If this is a required type and we have just reached exactly its minimum needed count,
            // then one more requirement becomes satisfied.
            Integer needed = requiredMin.get(value);
            if (needed != null && newCount == needed) {
                satisfiedRequired++;
            }

            // Step 1:
            // If we violate the "at most maxDistinct distinct types" rule,
            // shrink from the left until the window becomes feasible again.
            while (distinctInWindow > maxDistinct) {
                int leftValue = alerts[left];
                int countBeforeRemoval = windowCount.get(leftValue);

                // If leftValue is required and currently exactly at its minimum,
                // removing it will make that requirement unsatisfied.
                Integer leftNeeded = requiredMin.get(leftValue);
                if (leftNeeded != null && countBeforeRemoval == leftNeeded) {
                    satisfiedRequired--;
                }

                int countAfterRemoval = countBeforeRemoval - 1;
                if (countAfterRemoval == 0) {
                    windowCount.remove(leftValue);
                    distinctInWindow--;
                } else {
                    windowCount.put(leftValue, countAfterRemoval);
                }

                left++;
            }

            // Step 2:
            // If all required types are currently satisfied, we try to trim unnecessary elements from the left.
            //
            // The goal here is subtle but important:
            // For a fixed 'right', we want the smallest possible 'left' that still keeps the window valid?
            // Actually, to maximize length, we want the earliest possible left.
            // However, after distinct feasibility is restored, the current left may still include elements that
            // are "forced" to stay. We can only remove elements that do not break validity.
            //
            // So we greedily remove:
            // - non-required types that appear more than once
            // - required types whose count is strictly greater than their minimum
            //
            // We stop exactly when removing alerts[left] would break validity.
            // At that point, [left, right] is the longest valid window ending at 'right'.
            if (satisfiedRequired == requiredTypes) {
                while (left <= right) {
                    int leftValue = alerts[left];
                    int count = windowCount.get(leftValue);
                    Integer leftNeeded = requiredMin.get(leftValue);

                    boolean canRemove;
                    if (leftNeeded == null) {
                        // Non-required type:
                        // It can be removed only if another copy still remains in the window.
                        canRemove = count > 1;
                    } else {
                        // Required type:
                        // It can be removed only if we still remain at or above the minimum after removal.
                        canRemove = count > leftNeeded;
                    }

                    if (!canRemove) {
                        break;
                    }

                    int after = count - 1;
                    if (after == 0) {
                        windowCount.remove(leftValue);
                        distinctInWindow--;
                    } else {
                        windowCount.put(leftValue, after);
                    }
                    left++;
                }

                // Now the window is valid and left-trimmed as much as possible without losing validity.
                best = Math.max(best, right - left + 1);
            }
        }

        return best;
    }

    /**
     * Helper method to print an integer array in a readable form.
     *
     * @param arr the array to print
     * @return string representation of the array
     *
     * Time complexity: O(n), where n is arr.length.
     * Space complexity: O(n) for the produced string.
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Helper method to print a 2D integer array in a readable form.
     *
     * @param arr the 2D array to print
     * @return string representation of the 2D array
     *
     * Time complexity: O(k), where k is the total number of integers printed.
     * Space complexity: O(k) for the produced string.
     */
    public String array2DToString(int[][] arr) {
        return Arrays.deepToString(arr);
    }

    /**
     * Demonstrates the solution on the sample test cases from the problem statement.
     *
     * @param args command-line arguments, not used
     * @return nothing
     *
     * Time complexity: O(total input size of demonstrated examples).
     * Space complexity: O(total distinct values used in the examples).
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] alerts1 = {4, 1, 2, 1, 3, 2, 1, 4, 3, 2};
        int[][] need1 = {{1, 2}, {2, 2}, {3, 1}};
        int maxDistinct1 = 4;
        int result1 = solution.longestSensorWindow(alerts1, need1, maxDistinct1);

        System.out.println("Example 1");
        System.out.println("alerts = " + solution.arrayToString(alerts1));
        System.out.println("need = " + solution.array2DToString(need1));
        System.out.println("maxDistinct = " + maxDistinct1);
        System.out.println("Output = " + result1);
        System.out.println("Expected = 8");
        System.out.println();

        int[] alerts2 = {7, 5, 7, 8, 5, 9, 7, 5};
        int[][] need2 = {{7, 2}, {5, 2}, {8, 1}};
        int maxDistinct2 = 3;
        int result2 = solution.longestSensorWindow(alerts2, need2, maxDistinct2);

        System.out.println("Example 2");
        System.out.println("alerts = " + solution.arrayToString(alerts2));
        System.out.println("need = " + solution.array2DToString(need2));
        System.out.println("maxDistinct = " + maxDistinct2);
        System.out.println("Output = " + result2);
        System.out.println("Expected = 5");
        System.out.println();

        // Additional quick sanity checks.
        int[] alerts3 = {1, 2, 3, 4};
        int[][] need3 = {{1, 1}, {4, 1}};
        int maxDistinct3 = 2;
        int result3 = solution.longestSensorWindow(alerts3, need3, maxDistinct3);

        System.out.println("Additional Test 1");
        System.out.println("alerts = " + solution.arrayToString(alerts3));
        System.out.println("need = " + solution.array2DToString(need3));
        System.out.println("maxDistinct = " + maxDistinct3);
        System.out.println("Output = " + result3);
        System.out.println("Expected = 0");
        System.out.println();

        int[] alerts4 = {1, 1, 2, 2, 3, 3, 2, 1};
        int[][] need4 = {{1, 2}, {2, 2}};
        int maxDistinct4 = 3;
        int result4 = solution.longestSensorWindow(alerts4, need4, maxDistinct4);

        System.out.println("Additional Test 2");
        System.out.println("alerts = " + solution.arrayToString(alerts4));
        System.out.println("need = " + solution.array2DToString(need4));
        System.out.println("maxDistinct = " + maxDistinct4);
        System.out.println("Output = " + result4);
    }
}