import java.util.*;

/*
 * Title: Longest Moderation Window With Per-Keyword Strike Limits
 * Difficulty: Hard
 * Topic: Sliding Window
 *
 * Problem Description:
 * A content moderation system processes a stream of flagged posts in chronological order.
 * Each post is represented by a lowercase keyword string in the array flags, where flags[i]
 * is the primary violation keyword attached to the i-th flagged post. The system also
 * provides an integer limit, meaning that within any review batch, no single keyword is
 * allowed to appear more than limit times. Your task is to find the length of the longest
 * contiguous batch of posts that can be reviewed together without violating this rule.
 *
 * Formally, return the maximum length of a contiguous subarray flags[l..r] such that for
 * every distinct keyword in that subarray, its frequency is at most limit.
 *
 * This is a hard sliding window problem because the input can be very large, and a valid
 * solution must efficiently maintain counts while expanding and shrinking a window. Naive
 * recomputation for each subarray will time out.
 *
 * Constraints:
 * - 1 <= flags.length <= 2 * 10^5
 * - 1 <= flags[i].length <= 20
 * - flags[i] contains only lowercase English letters
 * - 1 <= limit <= flags.length
 *
 * Example 1:
 * Input: flags = ["spam","abuse","spam","scam","abuse","spam"], limit = 2
 * Output: 5
 * Explanation: The longest valid batch is ["spam","abuse","spam","scam","abuse"].
 * In this window, "spam" appears 2 times, "abuse" appears 2 times, and "scam" appears
 * 1 time. Extending the window to include the last "spam" would make "spam" appear 3
 * times, which is not allowed.
 *
 * Example 2:
 * Input: flags = ["phish","phish","phish","bot","bot","malware"], limit = 1
 * Output: 3
 * Explanation: Any valid batch may contain each keyword at most once. One longest valid
 * batch is ["phish","bot","malware"] with length 3.
 */

public class Solution {

    /**
     * Finds the maximum length of a contiguous subarray such that no keyword appears
     * more than {@code limit} times inside that subarray.
     *
     * The method uses the classic sliding window technique:
     * 1. Expand the right boundary one element at a time.
     * 2. Track frequencies of keywords inside the current window.
     * 3. If adding the new keyword makes its count exceed {@code limit}, shrink the
     *    left boundary until the window becomes valid again.
     * 4. Record the largest valid window length seen so far.
     *
     * Why this works:
     * - At every step, the window [left, right] is maintained as valid.
     * - Each element enters the window once and leaves the window once.
     * - Therefore, the total work is linear in the number of posts.
     *
     * @param flags the chronological stream of flagged post keywords
     * @param limit the maximum allowed frequency for any single keyword in a valid window
     * @return the length of the longest contiguous valid batch
     *
     * Time complexity: O(n), where n is flags.length
     * Space complexity: O(k), where k is the number of distinct keywords in the current map
     */
    public int longestModerationWindow(String[] flags, int limit) {
        // Frequency map for keywords currently inside the sliding window.
        Map<String, Integer> frequency = new HashMap<>();

        // Left boundary of the current window.
        int left = 0;

        // Best answer found so far.
        int maxLength = 0;

        // Move the right boundary from left to right across the array.
        for (int right = 0; right < flags.length; right++) {
            String currentKeyword = flags[right];

            // Include the new keyword at position 'right' into the window.
            frequency.put(currentKeyword, frequency.getOrDefault(currentKeyword, 0) + 1);

            /*
             * IMPORTANT OBSERVATION:
             * Before adding flags[right], the window was valid.
             * After adding it, the only keyword that can possibly violate the rule
             * is the newly added keyword itself.
             *
             * So we only need to check whether currentKeyword now appears more than limit times.
             * If yes, we shrink the window from the left until its count becomes valid again.
             */
            while (frequency.get(currentKeyword) > limit) {
                String leftKeyword = flags[left];

                // Remove one occurrence of the leftmost keyword because we are moving left forward.
                frequency.put(leftKeyword, frequency.get(leftKeyword) - 1);

                // Optional cleanup: remove keys whose count becomes zero.
                // This is not required for correctness, but keeps the map tidy.
                if (frequency.get(leftKeyword) == 0) {
                    frequency.remove(leftKeyword);
                }

                // Shrink the window.
                left++;
            }

            // At this point, the window [left, right] is valid.
            int currentLength = right - left + 1;
            maxLength = Math.max(maxLength, currentLength);
        }

        return maxLength;
    }

    /**
     * A helper method that prints a test case and its computed answer.
     *
     * @param flags the input keyword array
     * @param limit the maximum allowed frequency per keyword
     * @return the computed longest valid window length
     *
     * Time complexity: O(n), where n is flags.length
     * Space complexity: O(k), where k is the number of distinct keywords tracked
     */
    public int demonstrateCase(String[] flags, int limit) {
        int result = longestModerationWindow(flags, limit);
        System.out.println("Flags: " + Arrays.toString(flags));
        System.out.println("Limit: " + limit);
        System.out.println("Longest valid moderation window length: " + result);
        System.out.println();
        return result;
    }

    /**
     * Program entry point.
     *
     * Demonstrates the algorithm on the sample inputs from the problem statement
     * and prints the results.
     *
     * Verified sample outputs:
     * - Example 1 returns 5
     * - Example 2 returns 3
     *
     * @param args command-line arguments (not used)
     *
     * Time complexity: O(total number of elements across demonstrated test cases)
     * Space complexity: O(k) per test case for the frequency map
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        String[] flags1 = {"spam", "abuse", "spam", "scam", "abuse", "spam"};
        int limit1 = 2;
        int result1 = solution.demonstrateCase(flags1, limit1);
        System.out.println("Expected: 5");
        System.out.println("Actual:   " + result1);
        System.out.println();

        // Example 2
        String[] flags2 = {"phish", "phish", "phish", "bot", "bot", "malware"};
        int limit2 = 1;
        int result2 = solution.demonstrateCase(flags2, limit2);
        System.out.println("Expected: 3");
        System.out.println("Actual:   " + result2);
        System.out.println();

        // Additional quick sanity check
        String[] flags3 = {"a", "b", "a", "a", "c", "b", "b"};
        int limit3 = 2;
        int result3 = solution.demonstrateCase(flags3, limit3);
        System.out.println("Additional test result: " + result3);
    }
}