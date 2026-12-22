import java.util.*;

/*
 * Title: Find the First Defective Battery Batch
 * Difficulty: Easy
 * Topic: Binary Search
 *
 * Problem Description:
 * A battery factory runs quality checks on production batches in chronological order from batch 1 to batch n.
 * Once a defective batch appears, every batch produced after it is also considered defective because the same
 * machine calibration issue remains unfixed. You are given an integer n and access to an API function
 * isDefective(batchNumber) that returns true if the given batch is defective and false otherwise.
 *
 * Your task is to find the smallest batch number that is defective. If no batch is defective, return -1.
 *
 * The batches are numbered from 1 to n, and the defect status is monotonic: there exists some position p
 * such that all batches before p are not defective, and all batches from p onward are defective.
 * This makes the problem a natural fit for binary search.
 *
 * You should design an algorithm that minimizes the number of calls to isDefective.
 *
 * Constraints:
 * - 1 <= n <= 10^9
 * - isDefective(batchNumber) is monotonic over the range [1, n]
 * - Time complexity target: O(log n)
 * - Extra space: O(1)
 *
 * Example 1:
 * Input: n = 8, firstDefective = 5
 * Output: 5
 * Explanation: Batches 1 through 4 are good. Batches 5 through 8 are defective, so the first defective batch is 5.
 *
 * Example 2:
 * Input: n = 6, firstDefective = none
 * Output: -1
 * Explanation: Every batch passes inspection, so there is no defective batch in the range.
 */

public class Solution {

    /**
     * This field is used only for demonstration in main().
     *
     * It simulates the hidden API behavior:
     * - If simulatedFirstDefective is -1, then no batch is defective.
     * - Otherwise, every batch number greater than or equal to this value is defective.
     */
    private int simulatedFirstDefective = -1;

    /**
     * Simulated API method.
     *
     * In a real interview/platform problem, this method would usually be provided by the system,
     * and you would only call it. Here we implement it so the program is complete and runnable.
     *
     * @param batchNumber the batch number to inspect
     * @return true if the batch is defective; false otherwise
     *
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public boolean isDefective(int batchNumber) {
        return simulatedFirstDefective != -1 && batchNumber >= simulatedFirstDefective;
    }

    /**
     * Finds the first defective batch using binary search.
     *
     * The key observation is that the defect status is monotonic:
     * - false, false, false, ..., false, true, true, true, ...
     *
     * That means once we find a defective batch, the first defective batch must be at that position
     * or somewhere to its left. If we find a non-defective batch, then the first defective batch
     * must be to its right.
     *
     * If no defective batch exists in the range [1, n], this method returns -1.
     *
     * @param n the total number of batches, numbered from 1 to n
     * @return the smallest defective batch number, or -1 if no batch is defective
     *
     * Time complexity: O(log n), because the search range is halved each step
     * Space complexity: O(1), because only a constant amount of extra memory is used
     */
    public int findFirstDefectiveBatch(int n) {
        // Defensive handling for invalid input.
        // The problem guarantees n >= 1, but this makes the method safer and beginner-friendly.
        if (n <= 0) {
            return -1;
        }

        // Before doing binary search, we can quickly check whether there is any defective batch at all.
        // Because defectiveness is monotonic, if batch n is NOT defective, then none of the earlier batches
        // can be defective either.
        //
        // Why?
        // If some earlier batch were defective, then by the monotonic rule all later batches would also
        // be defective, including batch n. So if batch n is good, every batch must be good.
        if (!isDefective(n)) {
            return -1;
        }

        // We now know that at least one defective batch exists.
        // Therefore, the answer must lie somewhere in the inclusive range [1, n].
        int left = 1;
        int right = n;

        // This variable will store the best candidate answer found so far.
        // Since we already know at least one defective batch exists, this will definitely be updated.
        int answer = -1;

        // Standard binary search loop:
        // Continue while the search interval is valid.
        while (left <= right) {
            // Compute the middle safely.
            //
            // We use:
            //     left + (right - left) / 2
            // instead of:
            //     (left + right) / 2
            //
            // This avoids integer overflow for very large values of n.
            int mid = left + (right - left) / 2;

            // Ask the API whether the middle batch is defective.
            if (isDefective(mid)) {
                // If mid is defective, then mid could be the first defective batch.
                // So we store it as a candidate answer.
                answer = mid;

                // But there might be an even earlier defective batch on the left side.
                // Therefore, we continue searching in the left half:
                // [left, mid - 1]
                right = mid - 1;
            } else {
                // If mid is NOT defective, then the first defective batch must be after mid.
                // So we discard the left half including mid and search:
                // [mid + 1, right]
                left = mid + 1;
            }
        }

        // At the end of the loop, answer holds the smallest defective batch found.
        return answer;
    }

    /**
     * Helper method used by main() to run a demonstration test case.
     *
     * @param n the total number of batches
     * @param firstDefective the first defective batch number, or -1 if none are defective
     * @return the result produced by findFirstDefectiveBatch(n)
     *
     * Time complexity: O(log n), due to the binary search call
     * Space complexity: O(1)
     */
    public int runDemo(int n, int firstDefective) {
        this.simulatedFirstDefective = firstDefective;
        return findFirstDefectiveBatch(n);
    }

    /**
     * Demonstrates the solution using the sample inputs from the problem statement
     * and a few additional beginner-friendly test cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(log n) per demonstration call
     * Space complexity: O(1), excluding standard output buffering
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1:
        // n = 8, firstDefective = 5
        // Expected output: 5
        int result1 = solution.runDemo(8, 5);
        System.out.println("Example 1:");
        System.out.println("Input: n = 8, firstDefective = 5");
        System.out.println("Output: " + result1);
        System.out.println("Expected: 5");
        System.out.println();

        // Example 2:
        // n = 6, firstDefective = none
        // We represent "none" with -1 in this runnable demo.
        // Expected output: -1
        int result2 = solution.runDemo(6, -1);
        System.out.println("Example 2:");
        System.out.println("Input: n = 6, firstDefective = none");
        System.out.println("Output: " + result2);
        System.out.println("Expected: -1");
        System.out.println();

        // Additional test case:
        // First batch is already defective.
        int result3 = solution.runDemo(10, 1);
        System.out.println("Additional Test 1:");
        System.out.println("Input: n = 10, firstDefective = 1");
        System.out.println("Output: " + result3);
        System.out.println("Expected: 1");
        System.out.println();

        // Additional test case:
        // Last batch is the first defective one.
        int result4 = solution.runDemo(10, 10);
        System.out.println("Additional Test 2:");
        System.out.println("Input: n = 10, firstDefective = 10");
        System.out.println("Output: " + result4);
        System.out.println("Expected: 10");
        System.out.println();

        // Additional test case:
        // Single batch, and it is not defective.
        int result5 = solution.runDemo(1, -1);
        System.out.println("Additional Test 3:");
        System.out.println("Input: n = 1, firstDefective = none");
        System.out.println("Output: " + result5);
        System.out.println("Expected: -1");
        System.out.println();

        // Additional test case:
        // Single batch, and it is defective.
        int result6 = solution.runDemo(1, 1);
        System.out.println("Additional Test 4:");
        System.out.println("Input: n = 1, firstDefective = 1");
        System.out.println("Output: " + result6);
        System.out.println("Expected: 1");
    }
}