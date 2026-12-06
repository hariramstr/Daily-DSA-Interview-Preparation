import java.util.*;

/*
 * Title: Minimum Cost to Restore a Painted Fence with Color Streak Bonuses
 * Difficulty: Medium
 * Topic: Dynamic Programming
 *
 * Problem Description:
 * A city is restoring a decorative fence made of n panels arranged in a straight line.
 * Each panel must end up painted with exactly one of m colors, numbered from 1 to m.
 * Some panels are already painted and cannot be changed, while others are unpainted and
 * may be painted at a given cost depending on the chosen color.
 *
 * The city also wants the final fence to contain exactly target color streaks.
 * A color streak is a maximal contiguous group of panels painted the same color.
 * For example, the color sequence [2, 2, 3, 1, 1] has 3 streaks: [2,2], [3], and [1,1].
 *
 * You are given an array panels of length n where panels[i] = 0 means panel i is unpainted,
 * and panels[i] = c means panel i is already painted with color c. You are also given a 2D
 * array cost where cost[i][j] is the cost to paint panel i with color j + 1 if panels[i] is
 * unpainted. If panels[i] is already painted, its painting cost is ignored and its color is fixed.
 *
 * Return the minimum total cost required to finish the fence so that the final arrangement has
 * exactly target streaks. If it is impossible, return -1.
 *
 * Constraints:
 * - 1 <= n <= 100
 * - 1 <= m <= 20
 * - 1 <= target <= n
 * - panels.length == n
 * - cost.length == n
 * - cost[i].length == m
 * - 0 <= panels[i] <= m
 * - 1 <= cost[i][j] <= 10^4
 *
 * Example 1:
 * Input: panels = [0,2,0,0], cost = [[1,10,4],[9,9,9],[2,3,1],[8,1,5]], m = 3, target = 3
 * Output: 3
 * Explanation:
 * Paint panel 0 with color 1, panel 2 with color 3, and panel 3 with color 3.
 * The final fence becomes [1,2,3,3], which has exactly 3 streaks: [1], [2], [3,3].
 * Total cost = 1 + 1 + 1 = 3.
 *
 * Example 2:
 * Input: panels = [1,0,0,2,0], cost = [[5,5,5],[4,1,7],[3,6,2],[5,5,5],[8,2,4]], m = 3, target = 2
 * Output: 5
 * Explanation:
 * Keep panel 0 as color 1 and panel 3 as color 2.
 * Paint panel 1 with color 1, panel 2 with color 1, and panel 4 with color 2.
 * The final fence is [1,1,1,2,2], which has exactly 2 streaks.
 * Total cost = 1 + 2 + 2 = 5.
 */

public class Solution {

    /**
     * A large value used to represent an impossible or not-yet-reached DP state.
     * We keep it safely below Integer.MAX_VALUE to avoid overflow when adding costs.
     */
    private static final int INF = 1_000_000_000;

    /**
     * Computes the minimum total cost to paint the fence so that the final arrangement
     * contains exactly {@code target} color streaks.
     *
     * Dynamic Programming Idea:
     * We process panels from left to right.
     *
     * State definition:
     * dp[i][k][c] = minimum cost after processing the first i panels,
     *               forming exactly k streaks,
     *               and with the i-th panel painted color c.
     *
     * To save memory, we only keep the previous layer and current layer:
     * prev[k][c] and curr[k][c].
     *
     * Transition:
     * For panel i and chosen current color currColor:
     * - If prevColor == currColor, streak count does not increase.
     * - Otherwise, streak count increases by 1.
     *
     * If a panel is already painted, only its fixed color is allowed.
     * If a panel is unpainted, we may choose any color and pay the corresponding cost.
     *
     * @param panels the array describing current panel colors; 0 means unpainted, otherwise fixed color in [1..m]
     * @param cost the painting cost matrix where cost[i][j] is the cost to paint panel i with color j + 1
     * @param m the total number of available colors
     * @param target the exact number of color streaks required in the final fence
     * @return the minimum total painting cost, or -1 if it is impossible
     *
     * Time complexity: O(n * target * m * m)
     * Space complexity: O(target * m)
     */
    public int minCost(int[] panels, int[][] cost, int m, int target) {
        int n = panels.length;

        // prev[k][c]:
        // minimum cost after processing some prefix of panels,
        // ending with exactly k streaks and last color c.
        // Color index c is 1-based here for clarity.
        int[][] prev = new int[target + 1][m + 1];
        int[][] curr = new int[target + 1][m + 1];

        // Initialize all states as unreachable.
        for (int k = 0; k <= target; k++) {
            Arrays.fill(prev[k], INF);
            Arrays.fill(curr[k], INF);
        }

        // Process each panel one by one.
        for (int i = 0; i < n; i++) {
            // Before filling current layer, reset it to INF.
            for (int k = 0; k <= target; k++) {
                Arrays.fill(curr[k], INF);
            }

            // Determine which colors are allowed for this panel.
            // If already painted, only one color is possible.
            // If unpainted, all colors 1..m are possible.
            if (panels[i] != 0) {
                int fixedColor = panels[i];

                // Special handling for the very first panel:
                // choosing its color always creates exactly 1 streak.
                if (i == 0) {
                    curr[1][fixedColor] = 0;
                } else {
                    // For every possible previous state, transition to this fixed color.
                    for (int k = 1; k <= target; k++) {
                        for (int prevColor = 1; prevColor <= m; prevColor++) {
                            if (prev[k][prevColor] == INF) {
                                continue;
                            }

                            // If the color stays the same, streak count remains k.
                            if (prevColor == fixedColor) {
                                curr[k][fixedColor] = Math.min(curr[k][fixedColor], prev[k][prevColor]);
                            } else {
                                // If the color changes, we create one new streak.
                                if (k + 1 <= target) {
                                    curr[k + 1][fixedColor] = Math.min(curr[k + 1][fixedColor], prev[k][prevColor]);
                                }
                            }
                        }
                    }
                }
            } else {
                // The panel is unpainted, so we may try every possible color.
                for (int color = 1; color <= m; color++) {
                    int paintCost = cost[i][color - 1];

                    // Again, special handling for the first panel.
                    if (i == 0) {
                        curr[1][color] = Math.min(curr[1][color], paintCost);
                    } else {
                        // Try transitioning from every previous color.
                        for (int k = 1; k <= target; k++) {
                            for (int prevColor = 1; prevColor <= m; prevColor++) {
                                if (prev[k][prevColor] == INF) {
                                    continue;
                                }

                                // Case 1:
                                // Same color as previous panel -> no new streak.
                                if (prevColor == color) {
                                    curr[k][color] = Math.min(curr[k][color], prev[k][prevColor] + paintCost);
                                } else {
                                    // Case 2:
                                    // Different color -> one additional streak.
                                    if (k + 1 <= target) {
                                        curr[k + 1][color] = Math.min(curr[k + 1][color], prev[k][prevColor] + paintCost);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Move current layer into previous layer for the next iteration.
            int[][] temp = prev;
            prev = curr;
            curr = temp;
        }

        // After processing all panels, we need exactly target streaks.
        // The last panel may have any color, so take the minimum over all ending colors.
        int answer = INF;
        for (int color = 1; color <= m; color++) {
            answer = Math.min(answer, prev[target][color]);
        }

        return answer == INF ? -1 : answer;
    }

    /**
     * Helper method to print a one-dimensional integer array in a readable format.
     *
     * @param arr the array to print
     * @return a string representation of the array
     *
     * Time complexity: O(arr.length)
     * Space complexity: O(arr.length) due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Helper method to print a two-dimensional integer array in a readable format.
     *
     * @param matrix the matrix to print
     * @return a string representation of the matrix
     *
     * Time complexity: O(rows * cols)
     * Space complexity: O(rows * cols) due to string construction
     */
    public String matrixToString(int[][] matrix) {
        return Arrays.deepToString(matrix);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(1) for the demonstration itself, excluding the called algorithm
     * Space complexity: O(1) for the demonstration itself, excluding the called algorithm
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] panels1 = {0, 2, 0, 0};
        int[][] cost1 = {
            {1, 10, 4},
            {9, 9, 9},
            {2, 3, 1},
            {8, 1, 5}
        };
        int m1 = 3;
        int target1 = 3;

        int result1 = solution.minCost(panels1, cost1, m1, target1);
        System.out.println("Example 1:");
        System.out.println("panels = " + solution.arrayToString(panels1));
        System.out.println("cost = " + solution.matrixToString(cost1));
        System.out.println("m = " + m1 + ", target = " + target1);
        System.out.println("Minimum cost = " + result1);
        System.out.println("Expected = 3");
        System.out.println();

        int[] panels2 = {1, 0, 0, 2, 0};
        int[][] cost2 = {
            {5, 5, 5},
            {4, 1, 7},
            {3, 6, 2},
            {5, 5, 5},
            {8, 2, 4}
        };
        int m2 = 3;
        int target2 = 2;

        int result2 = solution.minCost(panels2, cost2, m2, target2);
        System.out.println("Example 2:");
        System.out.println("panels = " + solution.arrayToString(panels2));
        System.out.println("cost = " + solution.matrixToString(cost2));
        System.out.println("m = " + m2 + ", target = " + target2);
        System.out.println("Minimum cost = " + result2);
        System.out.println("Expected = 5");
    }
}