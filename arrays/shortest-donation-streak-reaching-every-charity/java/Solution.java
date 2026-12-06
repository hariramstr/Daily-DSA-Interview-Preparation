import java.util.*;

/*
 * Title: Shortest Donation Streak Reaching Every Charity
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an array donations where donations[i] is the charity ID that received
 * the i-th donation in chronological order. A fundraising analyst wants to find the
 * shortest contiguous streak of donations that includes at least one donation to every
 * distinct charity that appears anywhere in the full array.
 *
 * Return the length of the shortest contiguous subarray that contains all distinct
 * charity IDs present in donations. If the array is empty, return 0.
 *
 * This problem models a common analytics task: finding the smallest time window that
 * still preserves complete category coverage. The answer depends on the set of unique
 * IDs in the entire array, not on a separately provided target list.
 *
 * For example, if the full donation history contains charity IDs {2, 5, 7}, then a
 * valid streak must contain at least one 2, one 5, and one 7. The streak may contain
 * extra donations as well. Your goal is to minimize the streak length.
 *
 * Constraints:
 * - 0 <= donations.length <= 200000
 * - 1 <= donations[i] <= 1000000000
 * - Charity IDs are integers and are not guaranteed to be sorted
 * - An O(n) or O(n log n) solution is expected
 *
 * Example 1:
 * Input: donations = [5, 2, 5, 7, 2, 7]
 * Output: 3
 * Explanation: The distinct charity IDs in the full array are {2, 5, 7}. The shortest
 * valid streak is [5, 7, 2] from indices 2 to 4, which has length 3.
 *
 * Example 2:
 * Input: donations = [4, 4, 4, 4]
 * Output: 1
 * Explanation: There is only one distinct charity ID in the full array, so any single
 * donation already covers all charities.
 */

public class Solution {

    /**
     * Computes the length of the shortest contiguous subarray that contains every
     * distinct charity ID present anywhere in the full donations array.
     *
     * The algorithm works in two major phases:
     * 1. Determine how many distinct charity IDs exist in the entire array.
     * 2. Use a sliding window to find the smallest window that contains all of them.
     *
     * @param donations the chronological list of charity IDs receiving donations
     * @return the minimum length of a contiguous subarray containing all distinct
     *         charity IDs from the full array; returns 0 if the array is empty
     *
     * Time complexity: O(n), where n is donations.length, because each element is
     * processed a constant number of times by the sliding window.
     * Space complexity: O(k), where k is the number of distinct charity IDs, due to
     * the hash-based sets/maps used to track unique IDs and window frequencies.
     */
    public int shortestDonationStreak(int[] donations) {
        // If the input array is empty, there is no subarray at all.
        // By the problem statement, we must return 0 in this case.
        if (donations == null || donations.length == 0) {
            return 0;
        }

        // Step 1: Find all distinct charity IDs that appear anywhere in the full array.
        // This tells us exactly what our target coverage is.
        Set<Integer> distinctCharities = new HashSet<>();
        for (int charityId : donations) {
            distinctCharities.add(charityId);
        }

        // This is the number of different charity IDs that every valid window must contain.
        int requiredDistinctCount = distinctCharities.size();

        // Step 2: Sliding window setup.
        // We will expand the right pointer to include more donations,
        // and shrink the left pointer whenever the window is already valid.
        Map<Integer, Integer> windowFrequency = new HashMap<>();

        // left = start index of current window
        int left = 0;

        // formedDistinctCount = how many distinct charity IDs are currently present
        // in the window with frequency at least 1.
        int formedDistinctCount = 0;

        // Start with the largest possible answer, then minimize it.
        int minLength = Integer.MAX_VALUE;

        // Step 3: Expand the window by moving right from 0 to n - 1.
        for (int right = 0; right < donations.length; right++) {
            int currentCharity = donations[right];

            // Add the current charity to the window frequency map.
            int newCount = windowFrequency.getOrDefault(currentCharity, 0) + 1;
            windowFrequency.put(currentCharity, newCount);

            // If this charity just appeared in the window for the first time,
            // then the number of covered distinct charities increases by 1.
            if (newCount == 1) {
                formedDistinctCount++;
            }

            // Step 4: If the current window already contains all required charity IDs,
            // try to shrink it from the left to make it as short as possible.
            while (formedDistinctCount == requiredDistinctCount) {
                // The current window [left, right] is valid.
                // Compute its length and update the best answer if smaller.
                int currentWindowLength = right - left + 1;
                if (currentWindowLength < minLength) {
                    minLength = currentWindowLength;
                }

                // Now remove the leftmost element and move left forward,
                // to see whether we can keep the window valid while making it shorter.
                int leftCharity = donations[left];
                int updatedCount = windowFrequency.get(leftCharity) - 1;

                if (updatedCount == 0) {
                    // If frequency becomes zero, this charity is no longer present
                    // in the window, so the window stops covering all distinct charities.
                    windowFrequency.remove(leftCharity);
                    formedDistinctCount--;
                } else {
                    // Otherwise, just update the reduced frequency.
                    windowFrequency.put(leftCharity, updatedCount);
                }

                // Shrink the window from the left.
                left++;
            }
        }

        // Since the array is non-empty, there is always at least one valid window:
        // the entire array itself. So minLength will definitely be updated.
        return minLength;
    }

    /**
     * Helper method to print an integer array in a beginner-friendly format.
     *
     * @param donations the array to print
     * @return a string representation of the array
     *
     * Time complexity: O(n), where n is the array length.
     * Space complexity: O(n), due to the string created for output.
     */
    public String arrayToString(int[] donations) {
        return Arrays.toString(donations);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and a few additional examples.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(m), where m is the total number of elements across all
     * demonstration arrays.
     * Space complexity: O(k), depending on the largest test case's distinct values.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample Example 1
        int[] donations1 = {5, 2, 5, 7, 2, 7};
        int result1 = solution.shortestDonationStreak(donations1);
        System.out.println("Input: donations = " + solution.arrayToString(donations1));
        System.out.println("Output: " + result1);
        System.out.println("Expected: 3");
        System.out.println();

        // Sample Example 2
        int[] donations2 = {4, 4, 4, 4};
        int result2 = solution.shortestDonationStreak(donations2);
        System.out.println("Input: donations = " + solution.arrayToString(donations2));
        System.out.println("Output: " + result2);
        System.out.println("Expected: 1");
        System.out.println();

        // Additional Example: empty array
        int[] donations3 = {};
        int result3 = solution.shortestDonationStreak(donations3);
        System.out.println("Input: donations = " + solution.arrayToString(donations3));
        System.out.println("Output: " + result3);
        System.out.println("Expected: 0");
        System.out.println();

        // Additional Example: already minimal full coverage in the whole array
        int[] donations4 = {1, 2, 3};
        int result4 = solution.shortestDonationStreak(donations4);
        System.out.println("Input: donations = " + solution.arrayToString(donations4));
        System.out.println("Output: " + result4);
        System.out.println("Expected: 3");
        System.out.println();

        // Additional Example: repeated values with a shorter valid middle window
        int[] donations5 = {1, 2, 1, 3, 2, 3};
        int result5 = solution.shortestDonationStreak(donations5);
        System.out.println("Input: donations = " + solution.arrayToString(donations5));
        System.out.println("Output: " + result5);
        System.out.println("Expected: 3");
    }
}