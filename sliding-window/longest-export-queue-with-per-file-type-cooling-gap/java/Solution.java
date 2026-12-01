import java.util.*;

/*
 * Title: Longest Export Queue With Per-File-Type Cooling Gap
 * Difficulty: Hard
 * Topic: Sliding Window
 *
 * Problem Description:
 * A cloud backup service emits a stream of file export jobs in the order they were requested.
 * Each job has a file type represented by an integer in the array jobs, where jobs[i] is the
 * type of the i-th job. To avoid overheating specialized hardware, the service enforces a
 * cooling rule inside any contiguous processing batch: for every file type t, any two
 * occurrences of t kept in the same batch must be at least cool[t] positions apart within
 * that batch. The distance is measured by index difference inside the original array, so if
 * the same type appears at positions i and j in the chosen subarray, then j - i must be
 * greater than or equal to cool[t].
 *
 * Your task is to return the length of the longest contiguous subarray that can be processed
 * as one batch without violating any file type's cooling requirement.
 *
 * You are given:
 * - an integer array jobs of length n
 * - an integer array cool of length m, where cool[t] is the required minimum spacing for file type t
 *
 * You may assume every value in jobs is in the range [0, m - 1].
 *
 * Constraints:
 * - 1 <= n <= 200000
 * - 1 <= m <= 200000
 * - 0 <= jobs[i] < m
 * - 1 <= cool[t] <= n
 * - The answer must be computed in O(n) or O(n log m) time.
 *
 * Example 1:
 * Input: jobs = [1,2,1,3,2,1,2], cool = [1,3,2,1]
 * Output: 4
 * Explanation:
 * Type 1 has cool[1] = 3, so two 1s in the same batch must be at least 3 indices apart.
 * Type 2 has cool[2] = 2, and type 3 has cool[3] = 1.
 * The longest valid batch is [1,3,2,1] from indices 2 to 5, whose length is 4.
 *
 * Example 2:
 * Input: jobs = [0,1,0,1,0,1,2], cool = [3,2,1]
 * Output: 3
 * Explanation:
 * Type 0 requires distance at least 3 between equal values.
 * Type 1 requires distance at least 2 between equal values.
 * Type 2 requires distance at least 1, which never restricts duplicates because equal indices
 * are not possible.
 * A longest valid batch is [0,1,2] with length 3.
 */

public class Solution {

    /**
     * Computes the length of the longest contiguous subarray such that for every file type t,
     * any two occurrences of t inside the chosen subarray are at least cool[t] indices apart.
     *
     * Core sliding-window idea:
     * - We scan the array from left to right using index "right".
     * - For each file type, we remember the most recent index where it appeared.
     * - When we see jobs[right] again, we check whether the previous occurrence is too close.
     * - If it is too close, then any valid window ending at "right" must start strictly after
     *   that previous occurrence's forbidden boundary. Therefore we move the left boundary.
     *
     * Why remembering only the most recent occurrence is enough:
     * - Suppose the current type is t and its latest previous occurrence is at index p.
     * - If right - p < cool[t], then p conflicts with right.
     * - Any even earlier occurrence of t is farther away than p, so if p is already far enough,
     *   all earlier ones are also far enough.
     * - Therefore only the last occurrence matters for detecting a new violation.
     *
     * @param jobs the stream of file export job types
     * @param cool cool[t] is the minimum allowed index distance between two occurrences of type t
     * @return the maximum length of a contiguous valid batch
     * Time complexity: O(n), where n is jobs.length
     * Space complexity: O(m), where m is cool.length
     */
    public int longestExportQueue(int[] jobs, int[] cool) {
        // Defensive handling for completeness. Under the stated constraints, jobs is non-empty.
        if (jobs == null || cool == null || jobs.length == 0) {
            return 0;
        }

        // lastSeen[type] stores the most recent index where this type appeared.
        // We initialize all entries to -1 to mean "this type has not appeared yet".
        int[] lastSeen = new int[cool.length];
        Arrays.fill(lastSeen, -1);

        // "left" is the start index of the current valid sliding window.
        int left = 0;

        // "best" stores the maximum valid window length found so far.
        int best = 0;

        // Expand the window one element at a time.
        for (int right = 0; right < jobs.length; right++) {
            // Current file type at the right boundary.
            int type = jobs[right];

            // The most recent previous position of this same type.
            int previousIndex = lastSeen[type];

            // If this type has appeared before, we must verify the cooling rule.
            if (previousIndex != -1) {
                // The rule says:
                // for equal types at positions previousIndex and right,
                // we need right - previousIndex >= cool[type].
                //
                // If instead right - previousIndex < cool[type], then the two equal jobs are
                // too close to coexist in the same valid window.
                if (right - previousIndex < cool[type]) {
                    // To remove the conflict, the left boundary must move to at least
                    // previousIndex + 1, so that the earlier conflicting occurrence is excluded.
                    //
                    // We use Math.max because "left" only moves forward in a sliding window.
                    left = Math.max(left, previousIndex + 1);
                }
            }

            // Update the most recent occurrence of this type to the current index.
            lastSeen[type] = right;

            // The current window [left, right] is now valid.
            int currentLength = right - left + 1;

            // Update the best answer if this valid window is the largest so far.
            if (currentLength > best) {
                best = currentLength;
            }
        }

        return best;
    }

    /**
     * A helper method that prints a test case and the computed answer.
     *
     * @param jobs the job type array
     * @param cool the cooling requirement array
     * @return the computed longest valid batch length
     * Time complexity: O(n)
     * Space complexity: O(m)
     */
    public int demonstrateCase(int[] jobs, int[] cool) {
        int answer = longestExportQueue(jobs, cool);
        System.out.println("jobs = " + Arrays.toString(jobs));
        System.out.println("cool = " + Arrays.toString(cool));
        System.out.println("Longest valid batch length = " + answer);
        System.out.println();
        return answer;
    }

    /**
     * Demonstrates the solution on sample inputs from the problem statement.
     *
     * Verified outputs:
     * - Example 1 returns 4
     * - Example 2 returns 3
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size of demonstrated cases)
     * Space complexity: O(max m among demonstrated cases)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        int[] jobs1 = {1, 2, 1, 3, 2, 1, 2};
        int[] cool1 = {1, 3, 2, 1};
        solution.demonstrateCase(jobs1, cool1); // Expected: 4

        // Example 2
        int[] jobs2 = {0, 1, 0, 1, 0, 1, 2};
        int[] cool2 = {3, 2, 1};
        solution.demonstrateCase(jobs2, cool2); // Expected: 3

        // Additional quick sanity checks
        int[] jobs3 = {5};
        int[] cool3 = {1, 1, 1, 1, 1, 1};
        solution.demonstrateCase(jobs3, cool3); // Expected: 1

        int[] jobs4 = {2, 2, 2, 2};
        int[] cool4 = {1, 1, 3};
        solution.demonstrateCase(jobs4, cool4); // Expected: 1

        int[] jobs5 = {0, 1, 2, 3, 4};
        int[] cool5 = {5, 5, 5, 5, 5};
        solution.demonstrateCase(jobs5, cool5); // Expected: 5
    }
}