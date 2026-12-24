import java.util.*;

/*
 * Title: Longest Whiteboard Session With At Most One Marker Color Change
 * Difficulty: Easy
 * Topic: Sliding Window
 *
 * Problem Description:
 * A classroom app records the marker color used during each minute of a teacher’s whiteboard session.
 * The log is represented by a string colors, where each character is either 'B' for black marker
 * or 'R' for red marker.
 *
 * The teacher wants to find the longest continuous time interval that can be made entirely one color
 * if they are allowed to change the marker color in at most one recorded minute.
 *
 * Your task is to return the length of the longest contiguous substring that can become all 'B'
 * or all 'R' after changing at most one character.
 *
 * A substring must be contiguous. If the string is empty, the answer is 0.
 *
 * Constraints:
 * - 0 <= colors.length <= 100000
 * - colors[i] is either 'B' or 'R'
 *
 * Example 1:
 * Input: colors = "BBRBBB"
 * Output: 6
 * Explanation: By changing the single 'R' to 'B', the entire string becomes all black,
 * so the longest valid interval has length 6.
 *
 * Example 2:
 * Input: colors = "RBRRBR"
 * Output: 4
 * Explanation: One valid choice is the substring "RBRR". Changing the second character
 * from 'B' to 'R' makes it uniform, so the answer is 4.
 */

public class Solution {

    /**
     * Computes the length of the longest contiguous substring that can be turned into
     * all 'B' or all 'R' by changing at most one character.
     *
     * Strategy:
     * 1. Find the longest window that can become all 'B':
     *    this means the window may contain at most one 'R'.
     * 2. Find the longest window that can become all 'R':
     *    this means the window may contain at most one 'B'.
     * 3. Return the larger of the two results.
     *
     * @param colors the input string containing only 'B' and 'R'
     * @return the maximum length of a contiguous substring that can be made uniform
     *         with at most one character change
     * Time complexity: O(n), where n is the length of colors
     * Space complexity: O(1)
     */
    public int longestWhiteboardSession(String colors) {
        if (colors == null || colors.isEmpty()) {
            return 0;
        }

        int makeAllBlack = longestWindowWithAtMostOneMismatch(colors, 'R');
        int makeAllRed = longestWindowWithAtMostOneMismatch(colors, 'B');

        return Math.max(makeAllBlack, makeAllRed);
    }

    /**
     * Finds the longest contiguous window that contains at most one occurrence of
     * the given mismatch character.
     *
     * Interpretation:
     * - If mismatchChar is 'R', then we are trying to make the whole window all 'B',
     *   so at most one 'R' is allowed inside the window.
     * - If mismatchChar is 'B', then we are trying to make the whole window all 'R',
     *   so at most one 'B' is allowed inside the window.
     *
     * Sliding window idea:
     * - Expand the right boundary one character at a time.
     * - Count how many mismatch characters are currently inside the window.
     * - If the count becomes greater than 1, move the left boundary rightward until
     *   the window becomes valid again.
     * - Track the maximum valid window length seen so far.
     *
     * @param colors the input string
     * @param mismatchChar the character that is allowed to appear at most once in the window
     * @return the maximum valid window length for the chosen target color
     * Time complexity: O(n), where n is the length of colors
     * Space complexity: O(1)
     */
    public int longestWindowWithAtMostOneMismatch(String colors, char mismatchChar) {
        int left = 0;
        int mismatchCount = 0;
        int maxLength = 0;

        for (int right = 0; right < colors.length(); right++) {
            // Step 1:
            // Include the character at index "right" into the current window.
            // If this character is the mismatch character, it means this is one position
            // we would need to change to make the whole window uniform.
            if (colors.charAt(right) == mismatchChar) {
                mismatchCount++;
            }

            // Step 2:
            // If we now have more than one mismatch in the window, the window is invalid.
            // We are only allowed to change at most one character, so we must shrink
            // the window from the left until mismatchCount becomes <= 1 again.
            while (mismatchCount > 1) {
                // Before moving left forward, check whether the character leaving the window
                // is a mismatch character. If yes, reduce mismatchCount because that mismatch
                // is no longer inside the window.
                if (colors.charAt(left) == mismatchChar) {
                    mismatchCount--;
                }

                // Move the left boundary rightward to shrink the window.
                left++;
            }

            // Step 3:
            // At this point, the window [left, right] is valid:
            // it contains at most one mismatch character.
            // Therefore, it can be turned into a uniform-color substring by changing
            // at most one character.
            int currentLength = right - left + 1;

            // Step 4:
            // Update the best answer found so far.
            if (currentLength > maxLength) {
                maxLength = currentLength;
            }
        }

        return maxLength;
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and a few additional simple cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstrated test case
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        String colors1 = "BBRBBB";
        int result1 = solution.longestWhiteboardSession(colors1);
        System.out.println("Input: " + colors1);
        System.out.println("Output: " + result1);
        System.out.println("Expected: 6");
        System.out.println();

        String colors2 = "RBRRBR";
        int result2 = solution.longestWhiteboardSession(colors2);
        System.out.println("Input: " + colors2);
        System.out.println("Output: " + result2);
        System.out.println("Expected: 4");
        System.out.println();

        String colors3 = "";
        int result3 = solution.longestWhiteboardSession(colors3);
        System.out.println("Input: \"" + colors3 + "\"");
        System.out.println("Output: " + result3);
        System.out.println("Expected: 0");
        System.out.println();

        String colors4 = "B";
        int result4 = solution.longestWhiteboardSession(colors4);
        System.out.println("Input: " + colors4);
        System.out.println("Output: " + result4);
        System.out.println("Expected: 1");
        System.out.println();

        String colors5 = "BR";
        int result5 = solution.longestWhiteboardSession(colors5);
        System.out.println("Input: " + colors5);
        System.out.println("Output: " + result5);
        System.out.println("Expected: 2");
        System.out.println();

        String colors6 = "BRBRB";
        int result6 = solution.longestWhiteboardSession(colors6);
        System.out.println("Input: " + colors6);
        System.out.println("Output: " + result6);
        System.out.println("Expected: 3");
    }
}