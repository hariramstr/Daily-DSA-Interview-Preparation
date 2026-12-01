import java.util.*;

/*
 * Title: Minimum Energy to Read Consecutive Chapters
 * Difficulty: Easy
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * You are given an array energy where energy[i] represents the energy cost to read chapter i
 * of a digital textbook. You want to finish reading the book by reaching the last chapter.
 * From any chapter, you may move forward by reading either the next chapter or skipping ahead
 * exactly one extra chapter. In other words, if you are currently before chapter i, you can
 * arrive at chapter i from chapter i - 1 or chapter i - 2.
 *
 * Your task is to compute the minimum total energy needed to reach the last chapter.
 * You must pay the energy cost of every chapter you land on, including the last chapter.
 * You may start by reading chapter 0 or chapter 1, whichever gives a lower total cost path.
 *
 * This is a classic one-dimensional dynamic programming problem: the cheapest way to reach
 * a chapter depends only on the cheapest ways to reach the previous one or two chapters.
 * An efficient solution should run in linear time.
 *
 * Constraints:
 * - 2 <= energy.length <= 1000
 * - 0 <= energy[i] <= 1000
 * - Return the minimum total energy required to land on the last chapter
 *
 * Example 1:
 * Input: energy = [3, 2, 4, 1, 5]
 * Output: 8
 * Explanation: One optimal path is chapter 1 -> chapter 3 -> chapter 4, with cost 2 + 1 + 5 = 8.
 *
 * Example 2:
 * Input: energy = [1, 100, 1, 1, 100, 1]
 * Output: 4
 * Explanation: One optimal path is chapter 0 -> chapter 2 -> chapter 3 -> chapter 5,
 * with cost 1 + 1 + 1 + 1 = 4.
 */

public class Solution {

    /**
     * Computes the minimum total energy required to land on the last chapter
     * using a dynamic programming array.
     *
     * The idea:
     * - dp[i] stores the minimum energy needed to land on chapter i.
     * - To reach chapter i, we can come from:
     *   1) chapter i - 1
     *   2) chapter i - 2
     * - Therefore:
     *   dp[i] = energy[i] + min(dp[i - 1], dp[i - 2])
     *
     * Base cases:
     * - dp[0] = energy[0], because if we start at chapter 0, we pay its cost.
     * - dp[1] = energy[1], because we are allowed to start directly at chapter 1 as well.
     *
     * @param energy an array where energy[i] is the energy cost of landing on chapter i
     * @return the minimum total energy required to reach the last chapter
     * Time complexity: O(n), where n is the number of chapters
     * Space complexity: O(n), due to the DP array
     */
    public int minEnergy(int[] energy) {
        validateInput(energy);

        int n = energy.length;

        // Create a DP array where dp[i] means:
        // "the minimum total energy needed to land exactly on chapter i"
        int[] dp = new int[n];

        // Base case 1:
        // If we choose to start at chapter 0, the total cost is simply energy[0].
        dp[0] = energy[0];

        // Base case 2:
        // We are also allowed to start at chapter 1 directly.
        // So the minimum cost to land on chapter 1 is just energy[1].
        dp[1] = energy[1];

        // Fill the DP array from chapter 2 up to the last chapter.
        for (int i = 2; i < n; i++) {
            // To land on chapter i, there are only two valid previous chapters:
            // - chapter i - 1
            // - chapter i - 2
            //
            // If we come from chapter i - 1, total cost would be:
            // dp[i - 1] + energy[i]
            //
            // If we come from chapter i - 2, total cost would be:
            // dp[i - 2] + energy[i]
            //
            // We choose the cheaper of those two possibilities.
            dp[i] = energy[i] + Math.min(dp[i - 1], dp[i - 2]);
        }

        // The answer is the minimum cost to land on the final chapter.
        return dp[n - 1];
    }

    /**
     * Computes the minimum total energy required to land on the last chapter
     * using an optimized dynamic programming approach with constant extra space.
     *
     * Instead of storing the entire DP array, we only keep track of the previous
     * two DP values, because each state depends only on the two states before it.
     *
     * @param energy an array where energy[i] is the energy cost of landing on chapter i
     * @return the minimum total energy required to reach the last chapter
     * Time complexity: O(n), where n is the number of chapters
     * Space complexity: O(1), ignoring the input array
     */
    public int minEnergyOptimized(int[] energy) {
        validateInput(energy);

        int n = energy.length;

        // previousTwo represents dp[i - 2]
        int previousTwo = energy[0];

        // previousOne represents dp[i - 1]
        int previousOne = energy[1];

        // If there are only two chapters, the last chapter is chapter 1,
        // and since we may start at chapter 1 directly, the answer is energy[1].
        if (n == 2) {
            return previousOne;
        }

        // Iterate from chapter 2 to the last chapter.
        for (int i = 2; i < n; i++) {
            // Current minimum cost to reach chapter i:
            // energy[i] + min(cost to reach i-1, cost to reach i-2)
            int current = energy[i] + Math.min(previousOne, previousTwo);

            // Shift the window forward:
            // old previousOne becomes new previousTwo
            // current becomes new previousOne
            previousTwo = previousOne;
            previousOne = current;
        }

        // previousOne now stores the minimum cost to reach the last chapter.
        return previousOne;
    }

    /**
     * Validates the input according to the problem constraints.
     *
     * @param energy the input energy array
     * @return nothing; this method throws an exception if the input is invalid
     * Time complexity: O(n), because it checks each element once
     * Space complexity: O(1)
     */
    public void validateInput(int[] energy) {
        if (energy == null) {
            throw new IllegalArgumentException("Input array 'energy' must not be null.");
        }

        if (energy.length < 2 || energy.length > 1000) {
            throw new IllegalArgumentException("Array length must be between 2 and 1000.");
        }

        for (int value : energy) {
            if (value < 0 || value > 1000) {
                throw new IllegalArgumentException("Each energy value must be between 0 and 1000.");
            }
        }
    }

    /**
     * Converts an integer array to a readable string representation.
     *
     * @param array the integer array to convert
     * @return a string representation of the array
     * Time complexity: O(n), where n is the array length
     * Space complexity: O(n), for the created string content
     */
    public String arrayToString(int[] array) {
        return Arrays.toString(array);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * It also verifies that both implementations produce the same correct answer.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstrated test case
     * Space complexity: O(n) for the DP version, O(1) for the optimized version
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] energy1 = {3, 2, 4, 1, 5};
        int[] energy2 = {1, 100, 1, 1, 100, 1};

        int result1 = solution.minEnergy(energy1);
        int result1Optimized = solution.minEnergyOptimized(energy1);

        int result2 = solution.minEnergy(energy2);
        int result2Optimized = solution.minEnergyOptimized(energy2);

        System.out.println("Example 1:");
        System.out.println("Input: energy = " + solution.arrayToString(energy1));
        System.out.println("Minimum energy (DP array): " + result1);
        System.out.println("Minimum energy (Optimized): " + result1Optimized);
        System.out.println("Expected: 8");
        System.out.println();

        System.out.println("Example 2:");
        System.out.println("Input: energy = " + solution.arrayToString(energy2));
        System.out.println("Minimum energy (DP array): " + result2);
        System.out.println("Minimum energy (Optimized): " + result2Optimized);
        System.out.println("Expected: 4");
        System.out.println();

        // Additional beginner-friendly verification output.
        System.out.println("Verification:");
        System.out.println("Example 1 correct? " + (result1 == 8 && result1Optimized == 8));
        System.out.println("Example 2 correct? " + (result2 == 4 && result2Optimized == 4));
    }
}