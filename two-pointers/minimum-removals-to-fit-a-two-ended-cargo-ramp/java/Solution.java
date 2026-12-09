import java.util.*;

/*
Title: Minimum Removals to Fit a Two-Ended Cargo Ramp

Problem Description:
A shipping company loads containers onto a temporary ramp from either the left end or the right end of a line of containers.
The containers are arranged in an array weights, where weights[i] is the weight of the i-th container.

Before loading begins, the company may discard some containers, but only by repeatedly removing a container from the far left end
or the far right end of the current line.

After all removals, the remaining contiguous block of containers must satisfy a safety rule:
the difference between the heaviest and lightest remaining container must be at most limit.

Return the minimum number of containers that must be removed so that the remaining contiguous subarray satisfies:
max(remaining) - min(remaining) <= limit.

Key observation:
Because removals are allowed only from the two ends, the final remaining containers must form one contiguous subarray
of the original array. Therefore, minimizing removals is equivalent to maximizing the length of a contiguous subarray
whose maximum minus minimum is at most limit.

Constraints:
- 1 <= weights.length <= 2 * 10^5
- 0 <= weights[i] <= 10^9
- 0 <= limit <= 10^9

Examples:
1) weights = [8, 2, 4, 7], limit = 4
   Longest valid subarray is [2, 4], length = 2
   Minimum removals = 4 - 2 = 2

2) weights = [10, 1, 2, 4, 7, 2], limit = 5
   Longest valid subarray is [2, 4, 7, 2], length = 4
   Minimum removals = 6 - 4 = 2
*/

public class Solution {

    /**
     * Computes the minimum number of containers that must be removed from the two ends
     * so that the remaining contiguous subarray satisfies:
     * max(remaining) - min(remaining) <= limit.
     *
     * Core idea:
     * - Since only end removals are allowed, the final kept containers must be a contiguous subarray.
     * - Therefore, we want to keep the longest contiguous subarray whose max-min <= limit.
     * - If the longest valid subarray has length L, then the answer is n - L.
     *
     * Efficient technique:
     * - Use a sliding window [left, right].
     * - Maintain:
     *   1) a monotonic decreasing deque for the maximum values in the current window
     *   2) a monotonic increasing deque for the minimum values in the current window
     * - This lets us query the current window's max and min in O(1).
     * - Each index is added and removed from each deque at most once, so total work is linear.
     *
     * @param weights the array of container weights
     * @param limit the maximum allowed difference between the heaviest and lightest container
     * @return the minimum number of end removals needed
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int minimumRemovals(int[] weights, int limit) {
        int longestValidLength = longestSubarrayWithinLimit(weights, limit);
        return weights.length - longestValidLength;
    }

    /**
     * Finds the length of the longest contiguous subarray such that:
     * max(subarray) - min(subarray) <= limit.
     *
     * Detailed sliding-window process:
     * 1) Expand the right boundary one element at a time.
     * 2) Insert the new element into:
     *    - maxDeque: keeps indices of values in decreasing order
     *    - minDeque: keeps indices of values in increasing order
     * 3) If the window becomes invalid (current max - current min > limit),
     *    move the left boundary rightward until the window becomes valid again.
     * 4) Track the maximum valid window length seen so far.
     *
     * Why store indices instead of values?
     * - When the left boundary moves, we need to know whether the outgoing element
     *   is currently at the front of one of the deques.
     *
     * @param weights the array of container weights
     * @param limit the maximum allowed difference between max and min in a valid subarray
     * @return the length of the longest valid contiguous subarray
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int longestSubarrayWithinLimit(int[] weights, int limit) {
        int n = weights.length;

        // Deque for indices of elements in decreasing order of values.
        // Front always holds the index of the maximum element in the current window.
        Deque<Integer> maxDeque = new ArrayDeque<>();

        // Deque for indices of elements in increasing order of values.
        // Front always holds the index of the minimum element in the current window.
        Deque<Integer> minDeque = new ArrayDeque<>();

        int left = 0;
        int bestLength = 0;

        // Expand the window by moving 'right' from 0 to n-1.
        for (int right = 0; right < n; right++) {
            int currentValue = weights[right];

            // -----------------------------
            // Step 1: Insert current index into maxDeque
            // -----------------------------
            // We want maxDeque values to be in decreasing order.
            // So while the new value is greater than values at the back,
            // those smaller values can never become the maximum for any future window
            // that includes the new value, so we remove them.
            while (!maxDeque.isEmpty() && weights[maxDeque.peekLast()] < currentValue) {
                maxDeque.pollLast();
            }
            maxDeque.offerLast(right);

            // -----------------------------
            // Step 2: Insert current index into minDeque
            // -----------------------------
            // We want minDeque values to be in increasing order.
            // So while the new value is smaller than values at the back,
            // those larger values can never become the minimum for any future window
            // that includes the new value, so we remove them.
            while (!minDeque.isEmpty() && weights[minDeque.peekLast()] > currentValue) {
                minDeque.pollLast();
            }
            minDeque.offerLast(right);

            // -----------------------------
            // Step 3: Shrink the window from the left while invalid
            // -----------------------------
            // The current maximum is at weights[maxDeque.peekFirst()]
            // The current minimum is at weights[minDeque.peekFirst()]
            //
            // If max - min > limit, the window is invalid and must be shrunk.
            while ((long) weights[maxDeque.peekFirst()] - (long) weights[minDeque.peekFirst()] > limit) {
                // If the leftmost index is exactly the one at the front of maxDeque,
                // it is leaving the window, so remove it from maxDeque.
                if (maxDeque.peekFirst() == left) {
                    maxDeque.pollFirst();
                }

                // Similarly for minDeque.
                if (minDeque.peekFirst() == left) {
                    minDeque.pollFirst();
                }

                // Move the left boundary right by one.
                left++;
            }

            // -----------------------------
            // Step 4: Update the best valid length
            // -----------------------------
            // At this point, window [left, right] is valid.
            int currentLength = right - left + 1;
            if (currentLength > bestLength) {
                bestLength = currentLength;
            }
        }

        return bestLength;
    }

    /**
     * Helper method to print a test case and its computed answer.
     *
     * @param weights the input array of weights
     * @param limit the allowed max-min difference
     * @return the computed minimum removals for the given test case
     * Time complexity: O(n)
     * Space complexity: O(n)
     */
    public int demonstrateCase(int[] weights, int limit) {
        int answer = minimumRemovals(weights, limit);
        System.out.println("weights = " + Arrays.toString(weights));
        System.out.println("limit = " + limit);
        System.out.println("minimum removals = " + answer);
        System.out.println();
        return answer;
    }

    /**
     * Demonstrates the solution on the sample inputs from the problem statement.
     *
     * Verified examples:
     * 1) [8, 2, 4, 7], limit = 4
     *    Longest valid subarray length = 2
     *    Answer = 4 - 2 = 2
     *
     * 2) [10, 1, 2, 4, 7, 2], limit = 5
     *    Longest valid subarray length = 4
     *    Answer = 6 - 4 = 2
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size of demonstrated cases)
     * Space complexity: O(max input size of demonstrated cases)
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] weights1 = {8, 2, 4, 7};
        int limit1 = 4;
        solution.demonstrateCase(weights1, limit1); // Expected: 2

        int[] weights2 = {10, 1, 2, 4, 7, 2};
        int limit2 = 5;
        solution.demonstrateCase(weights2, limit2); // Expected: 2

        // Additional quick sanity checks
        int[] weights3 = {5};
        int limit3 = 0;
        solution.demonstrateCase(weights3, limit3); // Expected: 0

        int[] weights4 = {1, 1, 1, 1};
        int limit4 = 0;
        solution.demonstrateCase(weights4, limit4); // Expected: 0

        int[] weights5 = {1, 10, 20, 30};
        int limit5 = 0;
        solution.demonstrateCase(weights5, limit5); // Expected: 3
    }
}