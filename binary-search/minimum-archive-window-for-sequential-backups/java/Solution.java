import java.util.*;

/*
Problem Title: Minimum Archive Window for Sequential Backups

Problem Description:
A storage system must archive n backup jobs in the given order. The i-th job has size sizes[i] gigabytes.
You have at most m archive windows available during the night. In one archive window, you may process
a contiguous block of jobs, and the total size of all jobs assigned to that window cannot exceed a chosen
capacity C. Jobs cannot be reordered, split, or skipped, and every job must be archived in exactly one window.

Your task is to find the minimum possible capacity C such that all jobs can be archived using at most m windows.

This is not asking for the partition itself, only the smallest feasible capacity. A solution that linearly scans
possible capacities will be too slow for the largest inputs.

Return the minimum integer C.

Constraints:
- 1 <= n <= 200000
- 1 <= m <= n
- 1 <= sizes[i] <= 10^9
- The answer fits in a 64-bit signed integer

Example 1:
Input: sizes = [8, 2, 7, 4, 5, 6], m = 3
Output: 13

Example 2:
Input: sizes = [10, 1, 1, 1, 10], m = 2
Output: 13

Key observations:
- If m = n, the answer is max(sizes), since each job can use its own window.
- If m = 1, the answer is sum(sizes), since all jobs must fit into one window.
- Feasibility is monotonic:
  if capacity C works, then every capacity larger than C also works.
- This monotonicity allows binary search on the answer.
*/

public class Solution {

    /**
     * Computes the minimum archive window capacity needed to process all jobs in order
     * using at most m contiguous windows.
     *
     * The algorithm uses binary search on the answer:
     * - Lower bound = largest single job size, because every job must fit somewhere.
     * - Upper bound = sum of all job sizes, because one window could hold everything.
     *
     * For each candidate capacity, we greedily simulate how many windows are needed:
     * - Keep adding jobs to the current window while the sum stays within capacity.
     * - Otherwise, start a new window.
     * This greedy strategy minimizes the number of windows for that capacity.
     *
     * @param sizes the sizes of backup jobs, processed in the given order
     * @param m the maximum number of archive windows allowed
     * @return the minimum feasible capacity as a long
     * Time complexity: O(n log S), where n is sizes.length and S is the search range of capacities
     * Space complexity: O(1)
     */
    public long minimumArchiveCapacity(int[] sizes, int m) {
        long left = 0L;
        long right = 0L;

        // Build the binary search bounds.
        // left  = minimum possible feasible capacity
        // right = definitely feasible capacity
        for (int size : sizes) {
            left = Math.max(left, size);
            right += size;
        }

        // Standard binary search on the answer.
        // We search for the smallest capacity that is feasible.
        while (left < right) {
            long mid = left + (right - left) / 2;

            // If mid is enough, try to find an even smaller feasible capacity.
            if (canArchiveWithinWindows(sizes, m, mid)) {
                right = mid;
            } else {
                // If mid is not enough, we must increase capacity.
                left = mid + 1;
            }
        }

        // At loop end, left == right and is the smallest feasible capacity.
        return left;
    }

    /**
     * Checks whether all jobs can be archived using at most m windows
     * when each window has capacity limit "capacity".
     *
     * Greedy rule:
     * - Put each job into the current window if it fits.
     * - Otherwise, open a new window and place it there.
     *
     * Why greedy is correct here:
     * - For a fixed capacity, delaying a split as long as possible minimizes
     *   the number of windows used.
     * - Therefore, if this greedy process needs more than m windows, then no
     *   valid partition can do it in m or fewer windows for this capacity.
     *
     * @param sizes the sizes of backup jobs in fixed order
     * @param m the maximum allowed number of windows
     * @param capacity the candidate capacity to test
     * @return true if capacity is sufficient, false otherwise
     * Time complexity: O(n)
     * Space complexity: O(1)
     */
    public boolean canArchiveWithinWindows(int[] sizes, int m, long capacity) {
        int windowsUsed = 1;
        long currentWindowSum = 0L;

        for (int size : sizes) {
            // Safety check:
            // If a single job is larger than capacity, this capacity is impossible.
            if (size > capacity) {
                return false;
            }

            // If adding this job would exceed the current window capacity,
            // we must start a new window.
            if (currentWindowSum + size > capacity) {
                windowsUsed++;
                currentWindowSum = size;

                // Early exit:
                // As soon as we exceed m windows, capacity is not feasible.
                if (windowsUsed > m) {
                    return false;
                }
            } else {
                // Otherwise, keep extending the current contiguous window.
                currentWindowSum += size;
            }
        }

        return true;
    }

    /**
     * Utility method to print an array in a beginner-friendly format.
     *
     * @param arr the integer array to print
     * @return a string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n) due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and prints the results.
     *
     * Also includes a few extra sanity checks for edge cases:
     * - m = n
     * - m = 1
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size across demonstrations * log S)
     * Space complexity: O(1) excluding output
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        int[] sizes1 = {8, 2, 7, 4, 5, 6};
        int m1 = 3;
        long result1 = solution.minimumArchiveCapacity(sizes1, m1);
        System.out.println("Sample 1:");
        System.out.println("sizes = " + solution.arrayToString(sizes1) + ", m = " + m1);
        System.out.println("Minimum archive capacity = " + result1);
        System.out.println("Expected = 13");
        System.out.println();

        // Sample 2
        int[] sizes2 = {10, 1, 1, 1, 10};
        int m2 = 2;
        long result2 = solution.minimumArchiveCapacity(sizes2, m2);
        System.out.println("Sample 2:");
        System.out.println("sizes = " + solution.arrayToString(sizes2) + ", m = " + m2);
        System.out.println("Minimum archive capacity = " + result2);
        System.out.println("Expected = 13");
        System.out.println();

        // Edge case: m = n, answer should be max element
        int[] sizes3 = {3, 9, 2, 8};
        int m3 = 4;
        long result3 = solution.minimumArchiveCapacity(sizes3, m3);
        System.out.println("Edge Case 1 (m = n):");
        System.out.println("sizes = " + solution.arrayToString(sizes3) + ", m = " + m3);
        System.out.println("Minimum archive capacity = " + result3);
        System.out.println("Expected = 9");
        System.out.println();

        // Edge case: m = 1, answer should be total sum
        int[] sizes4 = {3, 9, 2, 8};
        int m4 = 1;
        long result4 = solution.minimumArchiveCapacity(sizes4, m4);
        System.out.println("Edge Case 2 (m = 1):");
        System.out.println("sizes = " + solution.arrayToString(sizes4) + ", m = " + m4);
        System.out.println("Minimum archive capacity = " + result4);
        System.out.println("Expected = 22");
        System.out.println();

        // Additional large-value sanity check
        int[] sizes5 = {1_000_000_000, 1_000_000_000, 1_000_000_000};
        int m5 = 2;
        long result5 = solution.minimumArchiveCapacity(sizes5, m5);
        System.out.println("Large Value Check:");
        System.out.println("sizes = " + solution.arrayToString(sizes5) + ", m = " + m5);
        System.out.println("Minimum archive capacity = " + result5);
        System.out.println("Expected = 2000000000");
    }
}