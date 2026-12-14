import java.util.*;

/*
 * Title: Minimum Cost to Restore a Corrupted Command Ribbon
 * Difficulty: Hard
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A robotics lab stores movement instructions on a long command ribbon. Each cell of the ribbon
 * should contain one of the characters 'L', 'R', or 'S', representing turn left, turn right,
 * or stay straight. Due to transmission damage, some cells are corrupted and appear as '?'.
 *
 * You are given:
 * 1. A string ribbon of length n consisting of 'L', 'R', 'S', and '?'
 * 2. A 3 x 3 integer matrix cost, where cost[a][b] is the transition penalty for placing
 *    command b immediately after command a
 *
 * Command indices:
 * L = 0, R = 1, S = 2
 *
 * Task:
 * Replace every '?' with one of the three commands so that the total transition penalty
 * of the final ribbon is minimized.
 *
 * The total penalty is the sum of penalties for every adjacent pair in the final string.
 * Fixed characters cannot be changed.
 *
 * Example:
 * If the final ribbon is "LRSL", total cost is:
 * cost[L][R] + cost[R][S] + cost[S][L]
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - ribbon[i] is one of 'L', 'R', 'S', '?'
 * - cost.length == 3
 * - cost[i].length == 3
 * - 0 <= cost[i][j] <= 10^9
 * - The answer fits in a 64-bit signed integer
 *
 * Efficient Approach:
 * Use dynamic programming.
 *
 * Let dp[i][c] be the minimum total penalty for positions 0..i
 * if position i is assigned command c.
 *
 * Transition:
 * dp[i][curr] = min over prev in {0,1,2} of:
 *               dp[i-1][prev] + cost[prev][curr]
 *
 * But if ribbon[i] is fixed and not equal to curr, then that state is invalid.
 *
 * Since there are only 3 possible commands, each position needs only constant work:
 * 3 current states * 3 previous states = 9 transitions.
 *
 * Therefore:
 * Time Complexity: O(n)
 * Space Complexity: O(1) extra DP space using rolling arrays
 */
public class Solution {

    /**
     * Computes the minimum possible total transition penalty after replacing every '?'
     * in the ribbon with one of the commands 'L', 'R', or 'S'.
     *
     * Dynamic Programming Idea:
     * - We process the ribbon from left to right.
     * - For each position, we track the minimum cost if that position ends with:
     *   0 -> 'L'
     *   1 -> 'R'
     *   2 -> 'S'
     * - If the current character is fixed, only one of those three states is allowed.
     * - If the current character is '?', all three states are allowed.
     *
     * @param ribbon the input ribbon containing 'L', 'R', 'S', and '?'
     * @param cost the 3x3 transition cost matrix where cost[a][b] is the penalty
     *             for placing command b immediately after command a
     * @return the minimum possible total transition penalty
     * Time complexity: O(n), because each position considers only 9 transitions
     * Space complexity: O(1), excluding input storage, because only two DP rows are kept
     */
    public long minimumCost(String ribbon, int[][] cost) {
        int n = ribbon.length();

        // If there is only one character, there are no adjacent pairs,
        // so the total transition penalty is always 0.
        if (n <= 1) {
            return 0L;
        }

        // A very large value used to represent an impossible or not-yet-reached state.
        // We keep it safely below Long.MAX_VALUE to avoid overflow when adding costs.
        final long INF = Long.MAX_VALUE / 4;

        // prev[c] = minimum cost for processed prefix ending with command c at previous position
        long[] prev = new long[3];
        long[] curr = new long[3];

        // Initialize the DP for position 0.
        // Since there is no previous character, the cost of choosing any allowed command
        // at position 0 is 0.
        Arrays.fill(prev, INF);
        char first = ribbon.charAt(0);

        if (first == '?') {
            prev[0] = 0L; // choose 'L'
            prev[1] = 0L; // choose 'R'
            prev[2] = 0L; // choose 'S'
        } else {
            prev[charToIndex(first)] = 0L;
        }

        // Process positions 1 to n-1.
        for (int i = 1; i < n; i++) {
            Arrays.fill(curr, INF);

            char ch = ribbon.charAt(i);

            // Try all possible commands for the current position.
            for (int currentCommand = 0; currentCommand < 3; currentCommand++) {

                // If the ribbon has a fixed character here, and it does not match
                // the command we are trying, then this state is invalid.
                if (!matches(ch, currentCommand)) {
                    continue;
                }

                // We now compute:
                // curr[currentCommand] = minimum over all previous commands:
                // prev[previousCommand] + cost[previousCommand][currentCommand]
                //
                // This captures the idea that the total best cost ending with currentCommand
                // depends on the best way to end the previous position with any valid command.
                long best = INF;

                for (int previousCommand = 0; previousCommand < 3; previousCommand++) {
                    if (prev[previousCommand] == INF) {
                        // This previous state was impossible, so skip it.
                        continue;
                    }

                    long candidate = prev[previousCommand] + cost[previousCommand][currentCommand];
                    if (candidate < best) {
                        best = candidate;
                    }
                }

                curr[currentCommand] = best;
            }

            // Move current row into prev for the next iteration.
            long[] temp = prev;
            prev = curr;
            curr = temp;
        }

        // The answer is the minimum cost among all valid commands at the last position.
        long answer = Math.min(prev[0], Math.min(prev[1], prev[2]));
        return answer;
    }

    /**
     * Converts a command character into its corresponding index.
     *
     * Mapping:
     * - 'L' -> 0
     * - 'R' -> 1
     * - 'S' -> 2
     *
     * @param ch the command character
     * @return the corresponding index
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public int charToIndex(char ch) {
        if (ch == 'L') {
            return 0;
        }
        if (ch == 'R') {
            return 1;
        }
        return 2; // 'S'
    }

    /**
     * Checks whether a ribbon character can represent the given command index.
     *
     * Rules:
     * - '?' can match any command
     * - 'L' matches only 0
     * - 'R' matches only 1
     * - 'S' matches only 2
     *
     * @param ch the ribbon character
     * @param commandIndex the command index (0 for L, 1 for R, 2 for S)
     * @return true if the character can represent that command, otherwise false
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public boolean matches(char ch, int commandIndex) {
        if (ch == '?') {
            return true;
        }
        return charToIndex(ch) == commandIndex;
    }

    /**
     * A small helper method to print a 3x3 matrix in a readable format.
     *
     * @param matrix the matrix to print
     * @return a string representation of the matrix
     * Time complexity: O(1), because the matrix size is fixed at 3x3
     * Space complexity: O(1)
     */
    public String matrixToString(int[][] matrix) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < matrix.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(Arrays.toString(matrix[i]));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and prints the results.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) per demonstration call
     * Space complexity: O(1) extra space per call
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        String ribbon1 = "L?S?";
        int[][] cost1 = {
            {5, 1, 4},
            {2, 3, 6},
            {7, 2, 1}
        };
        long result1 = solution.minimumCost(ribbon1, cost1);
        System.out.println("Ribbon: " + ribbon1);
        System.out.println("Cost: " + solution.matrixToString(cost1));
        System.out.println("Minimum total penalty: " + result1);
        System.out.println("Expected: 7");
        System.out.println();

        // Example 2
        String ribbon2 = "??";
        int[][] cost2 = {
            {8, 2, 5},
            {1, 7, 4},
            {3, 6, 9}
        };
        long result2 = solution.minimumCost(ribbon2, cost2);
        System.out.println("Ribbon: " + ribbon2);
        System.out.println("Cost: " + solution.matrixToString(cost2));
        System.out.println("Minimum total penalty: " + result2);
        System.out.println("Expected: 1");
        System.out.println();

        // Additional quick sanity checks

        // Single character: no adjacent transitions, so answer must be 0.
        String ribbon3 = "?";
        int[][] cost3 = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
        };
        long result3 = solution.minimumCost(ribbon3, cost3);
        System.out.println("Ribbon: " + ribbon3);
        System.out.println("Cost: " + solution.matrixToString(cost3));
        System.out.println("Minimum total penalty: " + result3);
        System.out.println("Expected: 0");
        System.out.println();

        // Fixed string sanity check
        String ribbon4 = "LRS";
        int[][] cost4 = {
            {10, 1, 5},
            {2, 10, 3},
            {4, 6, 10}
        };
        // Cost = cost[L][R] + cost[R][S] = 1 + 3 = 4
        long result4 = solution.minimumCost(ribbon4, cost4);
        System.out.println("Ribbon: " + ribbon4);
        System.out.println("Cost: " + solution.matrixToString(cost4));
        System.out.println("Minimum total penalty: " + result4);
        System.out.println("Expected: 4");
    }
}