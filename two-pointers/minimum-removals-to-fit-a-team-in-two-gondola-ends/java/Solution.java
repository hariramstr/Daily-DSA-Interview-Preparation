import java.util.*;

/*
Problem Title: Minimum Removals to Fit a Team in Two Gondola Ends

Problem Description:
A mountain resort uses a long gondola cabin with seats only at the two ends. For safety,
the difference between the heaviest and lightest rider remaining in the cabin cannot exceed
a given limit.

You are given an array weights where weights[i] is the weight of the ith employee in a team outing.
Before boarding, the resort may ask some employees to skip the ride. After removing any number of
employees, the remaining employees can be arranged in any order, but all of them must ride together
in one cabin.

Your task is to return the minimum number of employees that must be removed so that among the
remaining group, the difference between the maximum and minimum weight is at most limit.

In other words, find the largest subset of employees whose weights all lie within a range of size
limit, and return how many employees are outside that best range.

Efficient approach:
1. Sort the weights.
2. Use two pointers to find the longest contiguous sorted window where
   weights[right] - weights[left] <= limit.
3. If the largest valid window has size maxWindow, then the answer is:
   weights.length - maxWindow

Constraints:
- 1 <= weights.length <= 200000
- 1 <= weights[i] <= 10^9
- 0 <= limit <= 10^9
*/

public class Solution {

    /**
     * Computes the minimum number of employees that must be removed so that the
     * remaining employees all have weights within a range of size {@code limit}.
     *
     * The key observation is:
     * after sorting, any valid subset that lies within a weight range of size
     * {@code limit} corresponds to a contiguous segment in the sorted array.
     * Therefore, we only need to find the longest such segment.
     *
     * @param weights the array of employee weights
     * @param limit the maximum allowed difference between the heaviest and lightest remaining employee
     * @return the minimum number of employees to remove
     *
     * Time complexity: O(n log n), due to sorting; the two-pointer scan is O(n)
     * Space complexity: O(1) extra space beyond the sort's internal usage
     */
    public int minimumRemovals(int[] weights, int limit) {
        // Defensive handling is not strictly necessary under the given constraints,
        // because weights.length >= 1. Still, this makes the method robust.
        if (weights == null || weights.length == 0) {
            return 0;
        }

        // Step 1:
        // Sort the array so that employees with similar weights become adjacent.
        //
        // Why sorting helps:
        // If we want all remaining employees to have:
        //     maxWeight - minWeight <= limit
        // then in sorted order, every employee between minWeight and maxWeight
        // also belongs to that valid range.
        //
        // So the problem becomes:
        // "Find the longest contiguous subarray in sorted order such that
        //  sorted[right] - sorted[left] <= limit"
        Arrays.sort(weights);

        // This variable will store the size of the largest valid group found so far.
        int maxValidGroupSize = 0;

        // We use a sliding window [left, right].
        // Both pointers move only forward, which makes the scan linear after sorting.
        int left = 0;

        // Step 2:
        // Expand the right pointer one position at a time.
        for (int right = 0; right < weights.length; right++) {

            // Step 3:
            // If the current window is invalid, move left forward until it becomes valid.
            //
            // The window is invalid when:
            //     weights[right] - weights[left] > limit
            //
            // Since the array is sorted:
            // - weights[left] is the minimum in the window
            // - weights[right] is the maximum in the window
            //
            // Therefore this single difference fully determines validity.
            while (weights[right] - weights[left] > limit) {
                left++;
            }

            // Step 4:
            // Now the window [left, right] is valid.
            // Its size is:
            int currentWindowSize = right - left + 1;

            // Update the best answer if this window is the largest valid one seen so far.
            if (currentWindowSize > maxValidGroupSize) {
                maxValidGroupSize = currentWindowSize;
            }
        }

        // Step 5:
        // If we can keep maxValidGroupSize employees,
        // then everyone else must be removed.
        return weights.length - maxValidGroupSize;
    }

    /**
     * Helper method that prints a test case and the computed answer.
     *
     * @param weights the input weights array
     * @param limit the allowed maximum difference
     * @return the computed minimum removals
     *
     * Time complexity: O(n log n), because it delegates to minimumRemovals
     * Space complexity: O(1) extra space beyond the sort's internal usage
     */
    public int runAndPrint(int[] weights, int limit) {
        int[] copy = Arrays.copyOf(weights, weights.length);
        int result = minimumRemovals(copy, limit);
        System.out.println("weights = " + Arrays.toString(weights) + ", limit = " + limit);
        System.out.println("Minimum removals = " + result);
        System.out.println();
        return result;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement
     * and a few additional checks.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: Depends on the demonstrated test cases
     * Space complexity: Depends on the demonstrated test cases
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1:
        // weights = [72, 81, 75, 90, 77], limit = 8
        //
        // Sorted: [72, 75, 77, 81, 90]
        // Longest valid window with max-min <= 8:
        // [72, 75, 77] has difference 77 - 72 = 5, size = 3
        // [75, 77, 81] has difference 81 - 75 = 6, size = 3
        // No valid window of size 4 exists.
        //
        // Therefore keep 3, remove 5 - 3 = 2
        solution.runAndPrint(new int[]{72, 81, 75, 90, 77}, 8);

        // Sample 2:
        // weights = [60, 62, 63, 64, 68, 69], limit = 4
        //
        // Sorted: [60, 62, 63, 64, 68, 69]
        // Best valid group is [60, 62, 63, 64]
        // Difference = 64 - 60 = 4, size = 4
        //
        // Therefore keep 4, remove 6 - 4 = 2
        solution.runAndPrint(new int[]{60, 62, 63, 64, 68, 69}, 4);

        // Additional example:
        // All employees already fit.
        solution.runAndPrint(new int[]{50, 51, 52}, 2);

        // Additional example:
        // limit = 0 means all remaining employees must have exactly the same weight.
        solution.runAndPrint(new int[]{70, 70, 71, 72, 70}, 0);
    }
}