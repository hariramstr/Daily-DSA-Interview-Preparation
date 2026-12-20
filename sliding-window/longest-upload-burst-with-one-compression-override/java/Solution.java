import java.util.*;

/*
Problem Title: Longest Upload Burst With One Compression Override

Problem Description:
A media platform records the size of each video chunk uploaded during a session in an integer array chunks,
where chunks[i] is the size of the i-th chunk in MB. The network team wants to find the longest contiguous
burst of uploads that can be transmitted under a bandwidth budget B.

Normally, the cost of a burst is the sum of all chunk sizes in that subarray. However, for operational reasons,
the platform is allowed to apply a special compression override to at most one chunk inside the chosen burst.
If the override is used on a chunk of size x, that chunk contributes ceil(x / 2) MB instead of x.

Return the maximum length of a contiguous subarray whose effective total cost is at most B after applying the
override to at most one element in that subarray. You may also choose not to use the override at all.

This is a hard sliding window problem because the best window is not determined only by the plain sum; each
window also depends on the largest possible reduction achievable by compressing one element in that window.
For a chunk x, the reduction is floor(x / 2), so the effective window cost is:

    sum(window) - max_reduction_in_window

Constraints:
- 1 <= chunks.length <= 200000
- 1 <= chunks[i] <= 1000000000
- 1 <= B <= 100000000000000
- The answer must be computed in O(n log n) time or better.

Example 1:
Input: chunks = [8, 3, 6, 2, 7], B = 16
Output: 4

Explanation:
Consider subarray [8, 3, 6, 2]. Its sum is 19.
Using the override on 8 reduces its contribution to 4, so the effective cost becomes 15, which is within budget.
No length-5 subarray works because the full sum is 26 and the maximum possible reduction is only 4, giving 22.

Example 2:
Input: chunks = [5, 5, 5, 5], B = 12
Output: 2

Explanation:
Any length-3 window has sum 15.
Compressing one 5 reduces the cost by floor(5/2) = 2, so the effective cost is 13, still above budget.
Any length-2 window has sum 10, which already fits, so the answer is 2.
*/

public class Solution {

    /**
     * Computes the maximum length of a contiguous subarray whose effective cost is at most the given budget.
     *
     * The effective cost of a window is:
     *     sum(window) - max(floor(chunks[i] / 2)) over all elements in the window
     *
     * Why this formula works:
     * - If we do not use the override, cost is simply sum(window).
     * - If we use the override on one element x, we save floor(x / 2).
     * - Therefore, the best possible effective cost for the window is achieved by applying the override
     *   to the element with the largest reduction.
     *
     * Core idea:
     * - Use a sliding window with two pointers.
     * - Maintain:
     *   1) the sum of the current window
     *   2) the maximum reduction available in the current window
     * - To maintain the maximum reduction efficiently while the window moves, use a monotonic deque.
     *
     * @param chunks the array of chunk sizes in MB
     * @param budget the maximum allowed effective total cost
     * @return the maximum valid contiguous subarray length
     * Time complexity: O(n), because each index is added to and removed from the deque at most once.
     * Space complexity: O(n) in the worst case for the deque.
     */
    public int longestUploadBurst(int[] chunks, long budget) {
        int n = chunks.length;

        // Left boundary of the sliding window.
        int left = 0;

        // Running sum of the current window [left..right].
        long windowSum = 0L;

        // Best answer found so far.
        int best = 0;

        // Monotonic deque storing indices.
        // We want reductions in decreasing order from front to back.
        // For chunk value x, reduction = floor(x / 2).
        Deque<Integer> deque = new ArrayDeque<>();

        // Expand the window one element at a time using 'right'.
        for (int right = 0; right < n; right++) {
            // Add the new element into the running sum.
            windowSum += chunks[right];

            // Compute the reduction offered by the new element if we choose to compress it.
            long currentReduction = reduction(chunks[right]);

            // Maintain deque in decreasing order of reduction.
            // Any index at the back with reduction <= currentReduction can never become the maximum
            // while 'right' remains in the window, so we remove it.
            while (!deque.isEmpty() && reduction(chunks[deque.peekLast()]) <= currentReduction) {
                deque.pollLast();
            }

            // Add the current index to the deque.
            deque.offerLast(right);

            // Now shrink the window from the left while it is invalid.
            // A window is valid if:
            //     windowSum - maxReductionInWindow <= budget
            //
            // The maximum reduction in the current window is always at the front of the deque.
            while (left <= right && windowSum - reduction(chunks[deque.peekFirst()]) > budget) {
                // Before moving 'left', remove its value from the sum.
                windowSum -= chunks[left];

                // If the leftmost index is also the front of the deque, it is leaving the window,
                // so we must remove it from the deque as well.
                if (deque.peekFirst() == left) {
                    deque.pollFirst();
                }

                // Move the left boundary rightward to shrink the window.
                left++;
            }

            // At this point, the window [left..right] is valid.
            // Update the best length.
            best = Math.max(best, right - left + 1);
        }

        return best;
    }

    /**
     * Returns the reduction obtained by applying the compression override to a chunk of size x.
     *
     * Since compressed contribution becomes ceil(x / 2), the reduction is:
     *     x - ceil(x / 2) = floor(x / 2)
     *
     * @param x the chunk size
     * @return the reduction floor(x / 2)
     * Time complexity: O(1)
     * Space complexity: O(1)
     */
    public long reduction(int x) {
        return x / 2L;
    }

    /**
     * Helper method to print an example run in a beginner-friendly way.
     *
     * @param chunks the input chunk array
     * @param budget the bandwidth budget
     * @return the computed maximum valid burst length
     * Time complexity: O(n)
     * Space complexity: O(n) in the worst case
     */
    public int demonstrate(int[] chunks, long budget) {
        System.out.println("chunks = " + Arrays.toString(chunks));
        System.out.println("B = " + budget);
        int answer = longestUploadBurst(chunks, budget);
        System.out.println("Longest valid burst length = " + answer);
        System.out.println();
        return answer;
    }

    /**
     * Main method demonstrating the solution on the sample inputs from the problem statement.
     *
     * It also prints the expected values so it is easy to visually verify correctness.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size of demonstrated examples)
     * Space complexity: O(total deque size during each demonstration)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Example 1
        // chunks = [8, 3, 6, 2, 7], B = 16
        // Expected output: 4
        int[] chunks1 = {8, 3, 6, 2, 7};
        long budget1 = 16L;
        int result1 = solution.demonstrate(chunks1, budget1);
        System.out.println("Expected: 4");
        System.out.println("Actual:   " + result1);
        System.out.println();

        // Example 2
        // chunks = [5, 5, 5, 5], B = 12
        // Expected output: 2
        int[] chunks2 = {5, 5, 5, 5};
        long budget2 = 12L;
        int result2 = solution.demonstrate(chunks2, budget2);
        System.out.println("Expected: 2");
        System.out.println("Actual:   " + result2);
        System.out.println();

        // A few extra sanity checks for beginners:
        // 1) Single element always works if either plain cost or compressed cost fits.
        int[] chunks3 = {9};
        long budget3 = 5L; // 9 compressed becomes ceil(9/2)=5, so valid
        int result3 = solution.demonstrate(chunks3, budget3);
        System.out.println("Expected: 1");
        System.out.println("Actual:   " + result3);
        System.out.println();

        // 2) No need to use override if plain sum already fits.
        int[] chunks4 = {1, 2, 3, 4};
        long budget4 = 10L;
        int result4 = solution.demonstrate(chunks4, budget4);
        System.out.println("Expected: 4");
        System.out.println("Actual:   " + result4);
    }
}