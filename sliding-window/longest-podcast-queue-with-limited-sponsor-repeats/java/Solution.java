import java.util.*;

/*
Problem Title: Longest Podcast Queue With Limited Sponsor Repeats

Problem Description:
A podcast app is building an autoplay queue from a list of consecutive episodes. Each episode belongs to exactly one sponsor category, represented by an integer in the array sponsors, where sponsors[i] is the sponsor category of the i-th episode. To avoid listener fatigue, the app wants the longest contiguous block of episodes such that no sponsor category appears more than k times within that block.

Your task is to return the length of the longest valid contiguous subarray of sponsors that satisfies this rule.

A subarray is contiguous, meaning it consists of episodes with indices l, l+1, ..., r for some 0 <= l <= r < n.

This problem should be solved efficiently for large inputs. A brute-force solution that checks all subarrays will be too slow.

Constraints:
- 1 <= sponsors.length <= 200000
- 1 <= sponsors[i] <= 1000000000
- 1 <= k <= sponsors.length

Example 1:
Input: sponsors = [4, 1, 4, 2, 4, 1, 3], k = 2
Output: 5
Explanation: One longest valid queue is [1, 4, 2, 4, 1]. In this subarray, sponsor 4 appears 2 times and sponsor 1 appears 2 times, which is allowed. Any longer valid subarray would cause sponsor 4 to appear 3 times.

Example 2:
Input: sponsors = [7, 7, 8, 8, 7, 9, 8], k = 1
Output: 3
Explanation: A valid longest queue is [7, 9, 8]. In any valid subarray, each sponsor category may appear at most once. Longer windows such as [7, 8, 8] or [7, 7, 8] are invalid because some sponsor repeats more than k times.

Return only the maximum length of such a contiguous block.
*/
public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray such that
     * no sponsor category appears more than k times inside that subarray.
     *
     * This method uses the classic sliding window / two-pointer technique:
     * - Expand the right boundary one element at a time.
     * - Track frequencies of sponsor categories inside the current window.
     * - If adding the new element makes the window invalid, move the left boundary
     *   forward until the window becomes valid again.
     * - Record the largest valid window length seen.
     *
     * @param sponsors the array where sponsors[i] is the sponsor category of the i-th episode
     * @param k the maximum allowed frequency for any sponsor category inside the chosen subarray
     * @return the length of the longest valid contiguous subarray
     *
     * Time complexity: O(n), where n is sponsors.length, because each index is moved at most once by each pointer.
     * Space complexity: O(m), where m is the number of distinct sponsor categories currently tracked in the map.
     */
    public int longestPodcastQueue(int[] sponsors, int k) {
        // Frequency map:
        // key   -> sponsor category
        // value -> how many times that sponsor appears in the current window
        Map<Integer, Integer> frequency = new HashMap<>();

        // left marks the start of the current sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // We expand the window by moving right from 0 to sponsors.length - 1.
        for (int right = 0; right < sponsors.length; right++) {
            int currentSponsor = sponsors[right];

            // Include sponsors[right] into the window.
            frequency.put(currentSponsor, frequency.getOrDefault(currentSponsor, 0) + 1);

            // If the count of the newly added sponsor exceeds k,
            // then the window is invalid.
            //
            // Important observation:
            // Before adding sponsors[right], the window was valid.
            // After adding one element, only that sponsor's count can become invalid.
            // Therefore, we only need to shrink while frequency.get(currentSponsor) > k.
            while (frequency.get(currentSponsor) > k) {
                int leftSponsor = sponsors[left];

                // Remove the leftmost element from the window
                // because we are about to move left forward.
                frequency.put(leftSponsor, frequency.get(leftSponsor) - 1);

                // Optional cleanup:
                // If a sponsor count becomes zero, remove it from the map.
                // This is not required for correctness, but it keeps the map cleaner.
                if (frequency.get(leftSponsor) == 0) {
                    frequency.remove(leftSponsor);
                }

                // Shrink the window from the left.
                left++;
            }

            // At this point, the window [left..right] is valid.
            // Compute its length.
            int currentLength = right - left + 1;

            // Update the best answer if this valid window is larger.
            if (currentLength > best) {
                best = currentLength;
            }
        }

        return best;
    }

    /**
     * A second public method with the same logic, provided as a beginner-friendly alias.
     *
     * @param sponsors the sponsor category array
     * @param k the maximum allowed number of occurrences for any sponsor in the window
     * @return the maximum valid contiguous subarray length
     *
     * Time complexity: O(n), where n is sponsors.length.
     * Space complexity: O(m), where m is the number of distinct sponsor categories stored in the map.
     */
    public int maxValidQueueLength(int[] sponsors, int k) {
        return longestPodcastQueue(sponsors, k);
    }

    /**
     * Demonstrates the solution on the sample test cases from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(n) per demonstration call.
     * Space complexity: O(m) per demonstration call.
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] sponsors1 = {4, 1, 4, 2, 4, 1, 3};
        int k1 = 2;
        int result1 = solution.longestPodcastQueue(sponsors1, k1);
        System.out.println("Example 1 Result: " + result1);
        // Expected: 5

        int[] sponsors2 = {7, 7, 8, 8, 7, 9, 8};
        int k2 = 1;
        int result2 = solution.longestPodcastQueue(sponsors2, k2);
        System.out.println("Example 2 Result: " + result2);
        // Expected: 3

        // Additional quick checks
        int[] sponsors3 = {1};
        int k3 = 1;
        System.out.println("Single element test: " + solution.longestPodcastQueue(sponsors3, k3));
        // Expected: 1

        int[] sponsors4 = {5, 5, 5, 5};
        int k4 = 2;
        System.out.println("Repeated sponsor test: " + solution.longestPodcastQueue(sponsors4, k4));
        // Expected: 2

        int[] sponsors5 = {1, 2, 3, 4, 5};
        int k5 = 1;
        System.out.println("All unique test: " + solution.longestPodcastQueue(sponsors5, k5));
        // Expected: 5
    }
}