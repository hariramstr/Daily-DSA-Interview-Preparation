import java.util.*;

/*
 * Title: Longest Delivery Streak With At Most K Wrong Zones
 * Difficulty: Medium
 * Topic: Sliding Window
 *
 * Problem Description:
 * A courier company records the zone label for each package delivered during a day.
 * The array zones represents the delivery zones in chronological order, and each value
 * is a capital letter such as 'A', 'B', or 'C'. The operations team wants to measure
 * how long a courier can appear to be consistently serving one zone if they are allowed
 * to excuse up to k mistakes inside a contiguous time span. A mistake is any delivery
 * in the chosen span whose zone label does not match the dominant zone you decide to
 * treat as the intended zone for that span.
 *
 * Your task is to return the length of the longest contiguous subarray that can be
 * turned into a segment of identical zone labels by changing at most k elements.
 *
 * In other words, choose a contiguous window and a single target zone label for that
 * window. If the number of elements in the window that are different from the target
 * label is at most k, then the window is valid. Find the maximum possible window length.
 *
 * Constraints:
 * - 1 <= zones.length <= 100000
 * - 0 <= k <= zones.length
 * - zones[i] is an uppercase English letter
 *
 * Example 1:
 * Input: zones = ["A","B","A","A","C","A","A"], k = 1
 * Output: 5
 *
 * Example 2:
 * Input: zones = ["D","D","E","D","F","D","D","D"], k = 2
 * Output: 8
 *
 * Efficient solution required: O(n) or O(n log n) is acceptable; O(n^2) is not.
 */

public class Solution {

    /**
     * Finds the length of the longest contiguous subarray that can be converted into
     * a segment of identical zone labels by changing at most k elements.
     *
     * This method uses the classic sliding window technique:
     * - Expand the right side of the window one element at a time.
     * - Track the frequency of each uppercase letter inside the current window.
     * - Track the highest frequency of any single letter seen in the current window.
     * - If the number of letters that would need to be changed exceeds k, shrink
     *   the window from the left.
     *
     * Key idea:
     * For any current window:
     *     changes needed = window length - count of most frequent letter
     * If that value is <= k, then the window is valid.
     *
     * @param zones the array of zone labels in chronological order; each value must be a single uppercase English letter
     * @param k the maximum number of allowed changes inside a chosen contiguous window
     * @return the maximum valid window length
     *
     * Time complexity: O(n), where n is zones.length
     * Space complexity: O(1), because the frequency array size is fixed at 26
     */
    public int longestDeliveryStreak(String[] zones, int k) {
        // Frequency array for uppercase English letters 'A' to 'Z'.
        // freq[0] corresponds to 'A', freq[1] to 'B', and so on.
        int[] freq = new int[26];

        // left marks the start of the current sliding window.
        int left = 0;

        // maxCount stores the highest frequency of any single letter encountered
        // inside the current window during expansion.
        //
        // Important subtle point:
        // We do NOT decrease maxCount when shrinking the window.
        // This is a standard optimization for this problem and still leads to a correct O(n) solution.
        int maxCount = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // Move right boundary from left to right across the array.
        for (int right = 0; right < zones.length; right++) {
            // Convert the current zone label into an index 0..25.
            int rightIndex = toIndex(zones[right]);

            // Include zones[right] in the current window by increasing its frequency.
            freq[rightIndex]++;

            // Update maxCount if this character now has the highest frequency seen
            // in the current window expansion process.
            maxCount = Math.max(maxCount, freq[rightIndex]);

            // Current window length is from left to right inclusive.
            int windowLength = right - left + 1;

            // If the number of characters that are NOT the most frequent one
            // is greater than k, then this window cannot be made uniform with at most k changes.
            //
            // changes needed = window length - maxCount
            //
            // While invalid, shrink from the left until it becomes valid again.
            while (windowLength - maxCount > k) {
                // Remove the leftmost character from the window frequency count.
                int leftIndex = toIndex(zones[left]);
                freq[leftIndex]--;

                // Move the left boundary one step to the right.
                left++;

                // Recompute current window length after shrinking.
                windowLength = right - left + 1;
            }

            // At this point, the window is valid under the sliding window logic.
            // Update the best answer if this valid window is larger than any seen before.
            best = Math.max(best, windowLength);
        }

        return best;
    }

    /**
     * Convenience overload that accepts a character array instead of a string array.
     *
     * @param zones the array of uppercase zone labels
     * @param k the maximum number of allowed changes
     * @return the maximum valid window length
     *
     * Time complexity: O(n), where n is zones.length
     * Space complexity: O(1)
     */
    public int longestDeliveryStreak(char[] zones, int k) {
        String[] converted = new String[zones.length];
        for (int i = 0; i < zones.length; i++) {
            converted[i] = String.valueOf(zones[i]);
        }
        return longestDeliveryStreak(converted, k);
    }

    /**
     * Converts a single uppercase zone label stored as a string into an array index.
     *
     * Example:
     * - "A" -> 0
     * - "B" -> 1
     * - "Z" -> 25
     *
     * @param zone the zone label as a string; expected to contain exactly one uppercase English letter
     * @return the zero-based alphabet index of the zone label
     *
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public int toIndex(String zone) {
        return zone.charAt(0) - 'A';
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * Also includes a few extra quick checks for beginner-friendly verification.
     *
     * @param args command-line arguments; not used
     * @return nothing
     *
     * Time complexity: O(1) for the fixed demo cases shown here
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        // zones = ["A","B","A","A","C","A","A"], k = 1
        // Best window is ["A","A","C","A","A"], which can become all 'A'
        // by changing only 'C' -> 'A'. Length = 5.
        String[] zones1 = {"A", "B", "A", "A", "C", "A", "A"};
        int k1 = 1;
        int result1 = solution.longestDeliveryStreak(zones1, k1);
        System.out.println("Sample 1 Result: " + result1); // Expected: 5

        // Sample 2
        // zones = ["D","D","E","D","F","D","D","D"], k = 2
        // Change 'E' and 'F' to 'D', making the whole array uniform. Length = 8.
        String[] zones2 = {"D", "D", "E", "D", "F", "D", "D", "D"};
        int k2 = 2;
        int result2 = solution.longestDeliveryStreak(zones2, k2);
        System.out.println("Sample 2 Result: " + result2); // Expected: 8

        // Extra test 1: no changes allowed
        String[] zones3 = {"A", "A", "B", "B", "B", "A"};
        int k3 = 0;
        int result3 = solution.longestDeliveryStreak(zones3, k3);
        System.out.println("Extra Test 1 Result: " + result3); // Expected: 3

        // Extra test 2: all can be converted
        String[] zones4 = {"A", "B", "C", "D"};
        int k4 = 3;
        int result4 = solution.longestDeliveryStreak(zones4, k4);
        System.out.println("Extra Test 2 Result: " + result4); // Expected: 4

        // Extra test 3: single element
        String[] zones5 = {"Z"};
        int k5 = 0;
        int result5 = solution.longestDeliveryStreak(zones5, k5);
        System.out.println("Extra Test 3 Result: " + result5); // Expected: 1
    }
}