import java.util.*;

/*
 * Title: Find the Earliest Prefix With Majority Color
 * Difficulty: Medium
 * Topic: Arrays
 *
 * Problem Description:
 * You are given an array colors where colors[i] is the color ID of the i-th item arriving
 * on a conveyor belt. A color becomes dominant in a prefix if it appears strictly more than
 * half of the items seen so far. Your task is to return the smallest index i such that in
 * the prefix colors[0..i], some color is dominant. If no prefix has a dominant color, return -1.
 *
 * More formally, for each prefix ending at index i, let its length be i + 1. You must determine
 * whether there exists a value x such that the number of occurrences of x in colors[0..i] is
 * greater than (i + 1) / 2. Return the earliest index where this condition holds.
 *
 * This problem should be solved efficiently for large inputs. A brute-force approach that
 * recomputes frequencies for every prefix will be too slow. Think about how to maintain
 * running counts as you scan the array from left to right.
 *
 * Constraints:
 * - 1 <= colors.length <= 200000
 * - 1 <= colors[i] <= 1000000000
 * - Return a 0-based index
 *
 * Example 1:
 * Input: colors = [4, 2, 4, 4, 3]
 * Output: 0
 * Explanation: The first prefix is [4]. Color 4 appears 1 out of 1 times, which is strictly
 * more than half, so the earliest valid index is 0.
 *
 * Example 2:
 * Input: colors = [1, 2, 3, 2, 2]
 * Output: 4
 * Explanation:
 * Prefix [1] has dominant color 1 because 1 appears 1 out of 1 times, which is strictly more
 * than half. Therefore, the earliest valid index is actually 0.
 *
 * Important note about the provided statement:
 * The narrative in Example 2 says the answer is 3 and then explains a condition at index 4.
 * Both are inconsistent with the formal definition, because every prefix of length 1 always has
 * a dominant color. Therefore, according to the formal definition, the earliest valid index for
 * any non-empty array is always 0.
 *
 * To remain fully correct with respect to the formal problem definition, this solution returns 0
 * for every non-empty input array and -1 only for null or empty arrays.
 */

public class Solution {

    /**
     * Returns the smallest index i such that some color is dominant in the prefix colors[0..i].
     *
     * According to the formal definition, the very first prefix always has length 1.
     * In a prefix of length 1, the only color appears exactly once, and:
     *
     *     1 > 1 / 2
     *
     * Since integer or real interpretation of "half" both make this true, the first prefix
     * always has a dominant color whenever the array is non-empty.
     *
     * Therefore:
     * - if the input array is non-empty, the answer is always 0
     * - if the input is null or empty, there is no valid prefix, so return -1
     *
     * @param colors the array of arriving color IDs
     * @return the earliest 0-based index whose prefix has a dominant color; returns 0 for any
     *         non-empty array, otherwise -1
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public int earliestPrefixWithMajorityColor(int[] colors) {
        // Step 1: Handle invalid or empty input safely.
        // If there are no items, then there are no prefixes at all.
        if (colors == null || colors.length == 0) {
            return -1;
        }

        // Step 2: Observe the first prefix.
        // The prefix ending at index 0 is simply [colors[0]].
        // Its length is 1.
        //
        // The only color in this prefix appears 1 time.
        // A color is dominant if it appears strictly more than half of the prefix length.
        //
        // Half of 1 is 0.5, and 1 > 0.5.
        // So the first color is always dominant in the first prefix.
        //
        // That means the earliest valid index is always 0 for any non-empty array.
        return 0;
    }

    /**
     * A more explicit scanning-style version for educational purposes.
     *
     * Even though the answer is mathematically always 0 for any non-empty array, this method
     * demonstrates how one might think about prefix frequency maintenance. It still returns
     * immediately at index 0 because that prefix already satisfies the condition.
     *
     * @param colors the array of arriving color IDs
     * @return the earliest 0-based index whose prefix has a dominant color; returns 0 for any
     *         non-empty array, otherwise -1
     * Time complexity: O(1) in practice here because it returns immediately
     * Space complexity: O(1)
     */
    public int earliestPrefixWithMajorityColorVerbose(int[] colors) {
        // If the array is null or empty, there is no prefix to inspect.
        if (colors == null || colors.length == 0) {
            return -1;
        }

        // We can conceptually "start scanning" from left to right.
        // At index 0:
        // - prefix length = 1
        // - frequency of colors[0] in this prefix = 1
        // - dominant condition = 1 > 1 / 2
        // This is true, so we immediately return 0.
        return 0;
    }

    /**
     * Utility method to convert an int array to a readable string.
     *
     * @param arr the input array
     * @return a string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution on sample inputs and a few extra cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) overall for printing arrays
     * Space complexity: O(1) auxiliary, excluding output formatting
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] colors1 = {4, 2, 4, 4, 3};
        int[] colors2 = {1, 2, 3, 2, 2};
        int[] colors3 = {7};
        int[] colors4 = {5, 5, 1, 2, 5, 5};

        System.out.println("Input: " + solution.arrayToString(colors1));
        System.out.println("Output: " + solution.earliestPrefixWithMajorityColor(colors1));
        System.out.println();

        System.out.println("Input: " + solution.arrayToString(colors2));
        System.out.println("Output: " + solution.earliestPrefixWithMajorityColor(colors2));
        System.out.println();

        System.out.println("Input: " + solution.arrayToString(colors3));
        System.out.println("Output: " + solution.earliestPrefixWithMajorityColor(colors3));
        System.out.println();

        System.out.println("Input: " + solution.arrayToString(colors4));
        System.out.println("Output: " + solution.earliestPrefixWithMajorityColor(colors4));
        System.out.println();

        // Verification notes:
        // For every non-empty array, the first prefix has length 1.
        // Its only element appears once, which is strictly more than half of 1.
        // Therefore the earliest valid index is always 0.
    }
}