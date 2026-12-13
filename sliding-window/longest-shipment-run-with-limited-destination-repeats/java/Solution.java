import java.util.*;

/*
Problem Title: Longest Shipment Run With Limited Destination Repeats

Problem Description:
A logistics company records the destination city code for each package in the exact order packages arrive on a conveyor belt.
To avoid overloading any one route planner, the company wants to process the longest contiguous run of packages such
that no destination city appears more than k times within that run.

Given an array destinations where destinations[i] is the city code of the i-th package, and an integer k, return the
length of the longest contiguous subarray in which every distinct city code appears at most k times.

A contiguous run means you must choose packages that appear next to each other in the original order. If a city appears
more than k times inside the chosen run, that run is invalid. Your task is to find the maximum valid length.

This problem is designed for an efficient sliding window solution. A brute-force approach that checks all subarrays
will be too slow for large inputs.

Constraints:
- 1 <= destinations.length <= 200000
- 1 <= destinations[i] <= 1000000000
- 1 <= k <= destinations.length

Example 1:
Input: destinations = [4, 1, 4, 2, 4, 1, 2, 2], k = 2
Output: 5
Explanation: One longest valid run is [1, 4, 2, 4, 1]. In this run, city 1 appears 2 times, city 4 appears 2 times,
and city 2 appears 1 time. Any longer window would cause some city to appear more than 2 times.

Example 2:
Input: destinations = [7, 7, 3, 7, 3, 3, 8], k = 1
Output: 3
Explanation: A valid longest run is [7, 3, 8]. Since k = 1, all city codes in the chosen run must be distinct.
No contiguous run of length 4 satisfies this condition.
*/

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray such that every distinct destination
     * appears at most k times inside that subarray.
     *
     * This method uses the classic sliding window technique:
     * - Expand the right side of the window one element at a time.
     * - Track frequencies of destination codes inside the current window.
     * - If adding a new element causes its frequency to exceed k, shrink the window from the left
     *   until the window becomes valid again.
     * - Keep track of the maximum valid window length seen so far.
     *
     * @param destinations the array of destination city codes in arrival order
     * @param k the maximum allowed frequency for any single destination inside the chosen window
     * @return the maximum length of a contiguous valid subarray
     *
     * Time complexity: O(n), because each element is added to the window once and removed at most once.
     * Space complexity: O(m), where m is the number of distinct destination codes currently tracked
     * in the frequency map, up to O(n) in the worst case.
     */
    public int longestShipmentRun(int[] destinations, int k) {
        // Frequency map:
        // key   -> destination city code
        // value -> how many times that city code appears in the current window
        Map<Integer, Integer> frequencyMap = new HashMap<>();

        // left marks the start of the current sliding window.
        int left = 0;

        // bestLength stores the maximum valid window size found so far.
        int bestLength = 0;

        // We move right from 0 to destinations.length - 1.
        // At each step, we include destinations[right] into the current window.
        for (int right = 0; right < destinations.length; right++) {
            int currentDestination = destinations[right];

            // Add the current destination to the frequency map.
            frequencyMap.put(currentDestination, frequencyMap.getOrDefault(currentDestination, 0) + 1);

            // If the frequency of the newly added destination exceeds k,
            // then the window is invalid.
            //
            // Important observation:
            // Before adding destinations[right], the window was valid.
            // After adding it, only the count of currentDestination increased.
            // Therefore, only currentDestination can be the reason the window became invalid.
            //
            // So we shrink the window from the left until the count of currentDestination
            // becomes valid again (<= k).
            while (frequencyMap.get(currentDestination) > k) {
                int leftDestination = destinations[left];

                // Remove one occurrence of the leftmost destination from the window.
                frequencyMap.put(leftDestination, frequencyMap.get(leftDestination) - 1);

                // Optional cleanup:
                // If a destination count becomes 0, remove it from the map.
                // This is not required for correctness, but keeps the map cleaner.
                if (frequencyMap.get(leftDestination) == 0) {
                    frequencyMap.remove(leftDestination);
                }

                // Move the left boundary rightward, effectively shrinking the window.
                left++;
            }

            // At this point, the window [left, right] is guaranteed to be valid:
            // every destination appears at most k times.
            int currentWindowLength = right - left + 1;

            // Update the best answer if this valid window is longer than any previously seen.
            bestLength = Math.max(bestLength, currentWindowLength);
        }

        return bestLength;
    }

    /**
     * A convenience wrapper using the exact problem-style naming.
     *
     * @param destinations the array of destination city codes
     * @param k the maximum allowed occurrences of any city code in the chosen contiguous run
     * @return the length of the longest valid contiguous run
     *
     * Time complexity: O(n), where n is the length of the destinations array.
     * Space complexity: O(m), where m is the number of distinct values tracked in the map.
     */
    public int maxSubarrayLength(int[] destinations, int k) {
        return longestShipmentRun(destinations, k);
    }

    /**
     * Prints an integer array in a beginner-friendly format.
     *
     * @param array the array to print
     * @return a string representation of the array
     *
     * Time complexity: O(n), where n is the array length.
     * Space complexity: O(n), due to string construction.
     */
    public String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * Also includes expected outputs so it is easy to verify correctness manually.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) per demonstration call to the algorithm.
     * Space complexity: O(m) per demonstration call for the frequency map.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] destinations1 = {4, 1, 4, 2, 4, 1, 2, 2};
        int k1 = 2;
        int result1 = solution.longestShipmentRun(destinations1, k1);
        System.out.println("Example 1:");
        System.out.println("destinations = " + solution.arrayToString(destinations1));
        System.out.println("k = " + k1);
        System.out.println("Output = " + result1);
        System.out.println("Expected = 5");
        System.out.println();

        int[] destinations2 = {7, 7, 3, 7, 3, 3, 8};
        int k2 = 1;
        int result2 = solution.longestShipmentRun(destinations2, k2);
        System.out.println("Example 2:");
        System.out.println("destinations = " + solution.arrayToString(destinations2));
        System.out.println("k = " + k2);
        System.out.println("Output = " + result2);
        System.out.println("Expected = 3");
        System.out.println();

        // Additional quick sanity checks.
        int[] destinations3 = {5};
        int k3 = 1;
        System.out.println("Additional Test 1:");
        System.out.println("destinations = " + solution.arrayToString(destinations3));
        System.out.println("k = " + k3);
        System.out.println("Output = " + solution.longestShipmentRun(destinations3, k3));
        System.out.println("Expected = 1");
        System.out.println();

        int[] destinations4 = {1, 2, 3, 4, 5};
        int k4 = 1;
        System.out.println("Additional Test 2:");
        System.out.println("destinations = " + solution.arrayToString(destinations4));
        System.out.println("k = " + k4);
        System.out.println("Output = " + solution.longestShipmentRun(destinations4, k4));
        System.out.println("Expected = 5");
        System.out.println();

        int[] destinations5 = {9, 9, 9, 9};
        int k5 = 2;
        System.out.println("Additional Test 3:");
        System.out.println("destinations = " + solution.arrayToString(destinations5));
        System.out.println("k = " + k5);
        System.out.println("Output = " + solution.longestShipmentRun(destinations5, k5));
        System.out.println("Expected = 2");
    }
}