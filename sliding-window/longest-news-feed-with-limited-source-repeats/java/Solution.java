import java.util.*;

/*
Problem Title: Longest News Feed With Limited Source Repeats

Problem Description:
A mobile app stores a user's news feed as an array of source IDs, where each element represents the publisher of one consecutive article in the order shown on screen. Product designers want to highlight the longest contiguous portion of the feed such that no single publisher appears too many times, otherwise that publisher dominates the reading experience.

Given an integer array sources and an integer limit, return the length of the longest contiguous subarray in which every distinct source ID appears at most limit times.

In other words, you must find the maximum window [l, r] such that for every source ID x inside that window, the frequency of x is less than or equal to limit.

A valid solution should run efficiently for large inputs, so approaches that check every subarray individually will be too slow.

Constraints:
- 1 <= sources.length <= 200000
- 1 <= sources[i] <= 1000000000
- 1 <= limit <= sources.length

Example 1:
Input: sources = [5, 1, 5, 2, 5, 1, 1], limit = 2
Output: 5
Explanation: The subarray [5, 1, 5, 2, 5] is invalid because source 5 appears 3 times.
One longest valid subarray is [1, 5, 2, 5, 1], where source 1 appears 2 times and source 5 appears 2 times.
Its length is 5.

Example 2:
Input: sources = [4, 4, 4, 3, 3, 2, 4], limit = 1
Output: 3
Explanation: Since each source may appear at most once, every valid window must contain unique source IDs only.
One longest valid subarray is [4, 3, 2], which has length 3.

Task:
Implement a function that returns only the maximum length, not the subarray itself.
*/

public class Solution {

    /**
     * Returns the length of the longest contiguous subarray such that
     * every distinct source ID appears at most {@code limit} times.
     *
     * This method uses the classic sliding window technique:
     * - Expand the right boundary one element at a time.
     * - Track frequencies of elements currently inside the window.
     * - If adding a new element causes its frequency to exceed {@code limit},
     *   move the left boundary rightward until the window becomes valid again.
     * - After each valid state, update the best window length found so far.
     *
     * Why this works:
     * - At any moment, the window [left, right] is maintained so that all counts
     *   are <= limit.
     * - Because left only moves forward and right only moves forward, each element
     *   is added and removed at most once, making the algorithm efficient.
     *
     * @param sources the array of source IDs representing the news feed
     * @param limit the maximum allowed frequency for any single source ID inside a valid window
     * @return the maximum length of a contiguous subarray where each distinct source ID appears at most {@code limit} times
     * Time complexity: O(n), where n is the length of {@code sources}, because each index is processed at most twice.
     * Space complexity: O(k), where k is the number of distinct source IDs currently tracked in the frequency map, up to O(n) in the worst case.
     */
    public int longestNewsFeed(int[] sources, int limit) {
        // Frequency map:
        // key   -> source ID
        // value -> how many times that source ID appears in the current window
        Map<Integer, Integer> frequency = new HashMap<>();

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int maxLength = 0;

        // Move the right boundary from left to right across the array.
        for (int right = 0; right < sources.length; right++) {
            int currentSource = sources[right];

            // Step 1: Include the new rightmost element into the window.
            // Increase its frequency in the map.
            frequency.put(currentSource, frequency.getOrDefault(currentSource, 0) + 1);

            // Step 2: If the newly added source now appears too many times,
            // the window is invalid.
            //
            // Important observation:
            // Before adding sources[right], the window was valid.
            // Therefore, only the count of currentSource could have become invalid.
            //
            // So we shrink the window from the left until currentSource's count
            // is back within the allowed limit.
            while (frequency.get(currentSource) > limit) {
                int leftSource = sources[left];

                // Remove one occurrence of the leftmost element from the window.
                frequency.put(leftSource, frequency.get(leftSource) - 1);

                // Optional cleanup:
                // If a source count becomes zero, remove it from the map.
                // This is not required for correctness, but keeps the map cleaner.
                if (frequency.get(leftSource) == 0) {
                    frequency.remove(leftSource);
                }

                // Move the left boundary rightward, effectively shrinking the window.
                left++;
            }

            // Step 3: At this point, the window [left, right] is valid.
            // Compute its length and update the best answer if needed.
            int currentWindowLength = right - left + 1;
            maxLength = Math.max(maxLength, currentWindowLength);
        }

        return maxLength;
    }

    /**
     * A second public method with the same logic, provided as a convenience wrapper
     * using the exact problem wording in the method name.
     *
     * @param sources the array of source IDs representing the news feed
     * @param limit the maximum number of times any source ID may appear in a valid contiguous subarray
     * @return the length of the longest valid contiguous subarray
     * Time complexity: O(n), where n is the length of {@code sources}
     * Space complexity: O(k), where k is the number of distinct values tracked in the current window
     */
    public int maxSubarrayLength(int[] sources, int limit) {
        return longestNewsFeed(sources, limit);
    }

    /**
     * Utility method to print an integer array in a beginner-friendly format.
     *
     * @param array the array to print
     * @return a string representation of the array
     * Time complexity: O(n), where n is the length of {@code array}
     * Space complexity: O(n), due to the generated string
     */
    public String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and prints the results.
     *
     * Verified sample outputs:
     * - sources = [5, 1, 5, 2, 5, 1, 1], limit = 2 -> 5
     * - sources = [4, 4, 4, 3, 3, 2, 4], limit = 1 -> 3
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) across the demonstrated test cases
     * Space complexity: O(k) for the frequency map used by the algorithm
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] sources1 = {5, 1, 5, 2, 5, 1, 1};
        int limit1 = 2;
        int result1 = solution.longestNewsFeed(sources1, limit1);

        System.out.println("Example 1");
        System.out.println("sources = " + solution.arrayToString(sources1));
        System.out.println("limit = " + limit1);
        System.out.println("Output = " + result1);
        System.out.println("Expected = 5");
        System.out.println();

        int[] sources2 = {4, 4, 4, 3, 3, 2, 4};
        int limit2 = 1;
        int result2 = solution.longestNewsFeed(sources2, limit2);

        System.out.println("Example 2");
        System.out.println("sources = " + solution.arrayToString(sources2));
        System.out.println("limit = " + limit2);
        System.out.println("Output = " + result2);
        System.out.println("Expected = 3");
        System.out.println();

        // Additional quick sanity check.
        int[] sources3 = {1, 2, 3, 4};
        int limit3 = 1;
        int result3 = solution.maxSubarrayLength(sources3, limit3);

        System.out.println("Additional Test");
        System.out.println("sources = " + solution.arrayToString(sources3));
        System.out.println("limit = " + limit3);
        System.out.println("Output = " + result3);
        System.out.println("Expected = 4");
    }
}