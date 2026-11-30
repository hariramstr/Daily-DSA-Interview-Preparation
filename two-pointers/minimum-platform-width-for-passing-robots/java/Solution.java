import java.util.*;

/*
 * Title: Minimum Platform Width for Passing Robots
 * Difficulty: Medium
 * Topic: Two Pointers
 *
 * Problem Description:
 * A warehouse has robots moving along a straight corridor. The positions of the robots
 * are given in a sorted integer array positions, where positions[i] is the location
 * of the i-th robot. You want to place a temporary maintenance platform somewhere on
 * the corridor so that at least k robots can stand on it at the same time.
 *
 * The platform is a continuous segment, and a robot can stand on it if its position
 * lies inside the segment, including the endpoints.
 *
 * Return the minimum possible width of such a platform so that there exists some
 * segment covering at least k robots. The width of a segment from x to y is y - x.
 * If k is 1, the answer is 0 because a platform of zero width can cover a single robot.
 *
 * This problem should be solved efficiently for large inputs. A common interview
 * approach is to use two pointers or a sliding window over the sorted positions.
 * For every possible right endpoint, adjust the left endpoint to maintain a window
 * containing exactly or at least k robots, then minimize the covered distance.
 *
 * Constraints:
 * - 1 <= positions.length <= 200000
 * - -10^9 <= positions[i] <= 10^9
 * - positions is sorted in nondecreasing order
 * - 1 <= k <= positions.length
 *
 * Example 1:
 * Input: positions = [1, 3, 4, 9, 10], k = 3
 * Output: 3
 * Explanation:
 * Cover robots at positions [1, 3, 4] with segment [1, 4].
 * Its width is 4 - 1 = 3.
 *
 * Example 2:
 * Input: positions = [-5, -2, 0, 7, 8, 12], k = 2
 * Output: 1
 * Explanation:
 * The best choice is to cover robots at positions [7, 8] using segment [7, 8],
 * which has width 1.
 */

public class Solution {

    /**
     * Computes the minimum possible platform width needed to cover at least k robots.
     *
     * Core idea:
     * Since the positions are already sorted, the best segment covering any chosen group
     * of robots is simply the segment from the leftmost robot in that group to the
     * rightmost robot in that group.
     *
     * If a segment covers at least k robots, then among those covered robots we can pick
     * any consecutive block of exactly k robots, and the width needed for that exact block
     * will be no larger than the original segment. Therefore, it is sufficient to check
     * all windows of exactly k consecutive robots.
     *
     * So for every index i where a window of size k fits:
     * width = positions[i + k - 1] - positions[i]
     * and we minimize this value.
     *
     * @param positions sorted array of robot positions on the corridor
     * @param k minimum number of robots the platform must cover
     * @return the minimum possible width of a continuous segment covering at least k robots
     * Time complexity: O(n), where n is positions.length
     * Space complexity: O(1), ignoring the input array
     */
    public long minimumPlatformWidth(int[] positions, int k) {
        int n = positions.length;

        // If we only need to cover one robot, a zero-width platform placed exactly
        // at that robot's position is enough.
        if (k == 1) {
            return 0L;
        }

        // We will keep track of the smallest width found so far.
        // Use long to be extra safe, even though int would also fit under given constraints.
        long answer = Long.MAX_VALUE;

        // We examine every consecutive window of exactly k robots.
        //
        // Why exactly k?
        // If a segment covers more than k robots, then inside that segment there exists
        // some consecutive group of exactly k robots. The width needed for that exact
        // group cannot be larger than the larger segment. Therefore, the optimal answer
        // must appear among windows of exactly k consecutive robots.
        //
        // Window:
        // left = i
        // right = i + k - 1
        //
        // Width needed to cover these k robots:
        // positions[right] - positions[left]
        for (int left = 0; left + k - 1 < n; left++) {
            int right = left + k - 1;

            // Because positions is sorted, positions[left] is the leftmost robot
            // in this window and positions[right] is the rightmost robot.
            long width = (long) positions[right] - positions[left];

            // Update the best answer if this window is better.
            if (width < answer) {
                answer = width;
            }
        }

        return answer;
    }

    /**
     * Alternative implementation using an explicit sliding window / two-pointer style.
     *
     * This method is educational and mirrors the interview framing of "two pointers".
     * Because the array is sorted, when the window size becomes exactly k, the width
     * of that window is the candidate answer. Then we slide forward.
     *
     * In practice, this produces the same result as the simpler method above.
     *
     * @param positions sorted array of robot positions
     * @param k minimum number of robots to cover
     * @return the minimum width of a segment covering at least k robots
     * Time complexity: O(n), where n is positions.length
     * Space complexity: O(1)
     */
    public long minimumPlatformWidthTwoPointers(int[] positions, int k) {
        int n = positions.length;

        if (k == 1) {
            return 0L;
        }

        long answer = Long.MAX_VALUE;
        int left = 0;

        // Expand the right pointer one step at a time.
        for (int right = 0; right < n; right++) {

            // Current window size is:
            // right - left + 1
            //
            // If the window becomes larger than k, move left forward until
            // the window size is at most k.
            while (right - left + 1 > k) {
                left++;
            }

            // When the window size is exactly k, compute its width.
            if (right - left + 1 == k) {
                long width = (long) positions[right] - positions[left];
                if (width < answer) {
                    answer = width;
                }
            }
        }

        return answer;
    }

    /**
     * Runs a demonstration of the solution on the sample inputs from the problem statement.
     *
     * This main method prints:
     * - the input arrays
     * - the chosen k
     * - the computed minimum platform width
     *
     * It also demonstrates both implementations to show they agree.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(n) for each demonstration call
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] positions1 = {1, 3, 4, 9, 10};
        int k1 = 3;
        long result1 = solution.minimumPlatformWidth(positions1, k1);
        long result1TwoPointers = solution.minimumPlatformWidthTwoPointers(positions1, k1);

        System.out.println("Example 1:");
        System.out.println("positions = " + Arrays.toString(positions1));
        System.out.println("k = " + k1);
        System.out.println("Minimum platform width = " + result1);
        System.out.println("Two-pointers version = " + result1TwoPointers);
        System.out.println();

        int[] positions2 = {-5, -2, 0, 7, 8, 12};
        int k2 = 2;
        long result2 = solution.minimumPlatformWidth(positions2, k2);
        long result2TwoPointers = solution.minimumPlatformWidthTwoPointers(positions2, k2);

        System.out.println("Example 2:");
        System.out.println("positions = " + Arrays.toString(positions2));
        System.out.println("k = " + k2);
        System.out.println("Minimum platform width = " + result2);
        System.out.println("Two-pointers version = " + result2TwoPointers);
        System.out.println();

        int[] positions3 = {5};
        int k3 = 1;
        long result3 = solution.minimumPlatformWidth(positions3, k3);

        System.out.println("Additional Example 3:");
        System.out.println("positions = " + Arrays.toString(positions3));
        System.out.println("k = " + k3);
        System.out.println("Minimum platform width = " + result3);
    }
}