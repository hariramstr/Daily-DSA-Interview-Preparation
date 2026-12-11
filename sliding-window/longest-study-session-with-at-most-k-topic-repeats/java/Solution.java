import java.util.*;

/*
 * Title: Longest Study Session With At Most K Topic Repeats
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * You are given an array topics where topics[i] is the topic ID of the i-th problem
 * a student solved during a single study day. The student wants to extract one
 * contiguous study session that feels focused, meaning no single topic appears too
 * many times within that chosen block.
 *
 * Given the array topics and an integer k, return the length of the longest contiguous
 * subarray such that every distinct topic appears at most k times inside that subarray.
 *
 * A contiguous subarray represents one uninterrupted study session. If a topic appears
 * more than k times in the current session, that session is considered unfocused and is
 * not valid. Your task is to find the maximum possible length of a valid session.
 *
 * This problem is designed for an efficient sliding window solution. A brute-force
 * approach that checks all subarrays will be too slow for the largest inputs.
 *
 * Constraints:
 * - 1 <= topics.length <= 200000
 * - 1 <= topics[i] <= 1000000000
 * - 1 <= k <= topics.length
 *
 * Example 1:
 * Input: topics = [4,1,4,2,4,1,2,2], k = 2
 * Output: 5
 * Explanation: One longest valid session is [1,4,2,4,1]. In this subarray, topic 1
 * appears 2 times, topic 4 appears 2 times, and topic 2 appears 1 time. No topic
 * appears more than k = 2 times, so the length is 5.
 *
 * Example 2:
 * Input: topics = [7,7,7,3,3,2,2,2,2], k = 2
 * Output: 5
 * Explanation: One longest valid session is [7,3,3,2,2]. Topic 7 appears 1 time,
 * topic 3 appears 2 times, and topic 2 appears 2 times. Any longer window would force
 * some topic to appear more than 2 times.
 *
 * Notes:
 * - The subarray must be contiguous.
 * - Different valid windows may have the same maximum length; you only need to return
 *   the length.
 * - Large topic IDs should be handled correctly, so using a hash map or dictionary for
 *   frequencies is appropriate.
 */

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray such that every distinct
     * topic appears at most k times.
     *
     * The method uses the classic sliding window technique:
     * 1. Expand the right side of the window one element at a time.
     * 2. Track frequencies of topics inside the current window.
     * 3. If adding the new topic causes its frequency to exceed k, shrink the window
     *    from the left until the window becomes valid again.
     * 4. After each valid state, update the best answer.
     *
     * Why this works:
     * - At any moment, the window [left, right] is maintained so that all topic
     *   frequencies are <= k.
     * - Because left only moves forward and right only moves forward, each element is
     *   processed at most twice, giving linear time complexity.
     *
     * @param topics the array of topic IDs solved during the day
     * @param k the maximum allowed frequency for any single topic inside the chosen subarray
     * @return the maximum length of a contiguous valid study session
     * Time complexity: O(n), where n is topics.length
     * Space complexity: O(m), where m is the number of distinct topics in the current/overall array
     */
    public int longestStudySession(int[] topics, int k) {
        // Frequency map:
        // key   -> topic ID
        // value -> how many times that topic currently appears inside the window
        Map<Integer, Integer> frequency = new HashMap<>();

        // left marks the start of the current sliding window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // Move right from left to right across the array.
        for (int right = 0; right < topics.length; right++) {
            int currentTopic = topics[right];

            // Include topics[right] into the window by increasing its frequency.
            frequency.put(currentTopic, frequency.getOrDefault(currentTopic, 0) + 1);

            // If the newly added topic now appears more than k times,
            // the window is invalid.
            //
            // Important observation:
            // Before adding currentTopic, the window was valid.
            // Therefore, the only possible violation after the addition is that
            // currentTopic itself now has frequency > k.
            //
            // So we shrink from the left until currentTopic's frequency becomes <= k again.
            while (frequency.get(currentTopic) > k) {
                int leftTopic = topics[left];

                // Remove one occurrence of the leftmost topic because we are moving
                // the left boundary one step to the right.
                frequency.put(leftTopic, frequency.get(leftTopic) - 1);

                // Optional cleanup:
                // If a topic's frequency becomes 0, remove it from the map.
                // This is not required for correctness, but keeps the map cleaner.
                if (frequency.get(leftTopic) == 0) {
                    frequency.remove(leftTopic);
                }

                // Actually shrink the window.
                left++;
            }

            // At this point, the window [left, right] is valid:
            // every topic appears at most k times.
            int currentLength = right - left + 1;

            // Update the best answer if this valid window is larger.
            if (currentLength > best) {
                best = currentLength;
            }
        }

        return best;
    }

    /**
     * Helper method to print an integer array in a beginner-friendly format.
     *
     * @param arr the array to print
     * @return a string representation of the array
     * Time complexity: O(n), where n is arr.length
     * Space complexity: O(n), due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Runs a single demonstration test case and prints the result.
     *
     * @param topics the input topics array
     * @param k the maximum allowed repeats per topic
     * @param expected the expected answer for demonstration/verification
     * @return the computed answer
     * Time complexity: O(n), where n is topics.length
     * Space complexity: O(m), where m is the number of distinct topics
     */
    public int runDemo(int[] topics, int k, int expected) {
        int result = longestStudySession(topics, k);

        System.out.println("Topics   : " + arrayToString(topics));
        System.out.println("k        : " + k);
        System.out.println("Result   : " + result);
        System.out.println("Expected : " + expected);
        System.out.println("Match    : " + (result == expected));
        System.out.println();

        return result;
    }

    /**
     * Main method demonstrating the solution on the sample inputs from the problem
     * statement, plus a couple of extra sanity checks.
     *
     * Verified sample outputs:
     * - [4,1,4,2,4,1,2,2], k = 2 -> 5
     * - [7,7,7,3,3,2,2,2,2], k = 2 -> 5
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: Depends on the demo inputs; each call is O(n)
     * Space complexity: Depends on the demo inputs; each call is O(m)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the problem statement.
        int[] topics1 = {4, 1, 4, 2, 4, 1, 2, 2};
        solution.runDemo(topics1, 2, 5);

        // Sample 2 from the problem statement.
        int[] topics2 = {7, 7, 7, 3, 3, 2, 2, 2, 2};
        solution.runDemo(topics2, 2, 5);

        // Extra sanity check:
        // All distinct topics, so the whole array is valid when k >= 1.
        int[] topics3 = {10, 20, 30, 40};
        solution.runDemo(topics3, 1, 4);

        // Extra sanity check:
        // Same topic repeated, with k = 3, so the longest valid window is length 3.
        int[] topics4 = {5, 5, 5, 5, 5};
        solution.runDemo(topics4, 3, 3);
    }
}