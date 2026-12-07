import java.util.*;

/*
Problem Title: Maximum Consecutive Gates After One Badge Fix

Problem Description:
A security hallway has gates numbered from 1 to n. You are given a sorted integer array blocked
containing the gate numbers that are currently blocked due to badge scanner failures. All other
gates are open. You are allowed to repair at most one blocked gate, which means removing at most
one value from blocked. After the repair, return the maximum number of consecutive open gates
anywhere in the hallway.

For example, if gates 4 and 8 are blocked in a hallway of 10 gates, then the open segments are
[1,2,3], [5,6,7], and [9,10]. Repairing gate 4 merges the first two segments into
[1,2,3,4,5,6,7], which has length 7.

Your task is to compute the largest possible length of a consecutive open segment after repairing
at most one blocked gate. If blocked is empty, then all gates are already open. If all gates are
blocked, repairing one gate creates a segment of length 1.

Constraints:
- 1 <= n <= 10^9
- 0 <= blocked.length <= 2 * 10^5
- 1 <= blocked[i] <= n
- blocked is strictly increasing

Example 1:
Input: n = 10, blocked = [4,8]
Output: 7
Explanation: Repair gate 4. The open gates become [1,2,3,4,5,6,7], so the maximum consecutive
open segment is 7.

Example 2:
Input: n = 12, blocked = [2,3,9]
Output: 6
Explanation: Repairing gate 3 gives open segments [1], [3,4,5,6,7,8], [10,11,12].
The longest consecutive open segment is 6. Repairing gate 2 gives [1,2] and [4,5,6,7,8],
which is not better. Therefore the answer is 6.
*/

public class Solution {

    /**
     * Computes the maximum possible length of a consecutive open-gate segment after repairing
     * at most one blocked gate.
     *
     * Core idea:
     * 1. The blocked gates split the hallway into open segments.
     * 2. If we repair one blocked gate:
     *    - If that blocked gate is isolated from other blocked gates by open spaces on both sides,
     *      it can connect the left open segment, itself, and the right open segment.
     *    - If a blocked gate is adjacent to another blocked gate, then repairing it cannot bridge
     *      across that adjacent blocked gate, so it only extends one side by 1.
     * 3. We evaluate every blocked gate as the one to repair and keep the best result.
     *
     * @param n the total number of gates, numbered from 1 to n
     * @param blocked a strictly increasing array of blocked gate numbers
     * @return the maximum length of any consecutive open segment after repairing at most one blocked gate
     * Time complexity: O(m), where m = blocked.length
     * Space complexity: O(1) extra space, excluding input storage
     */
    public long maximumConsecutiveOpenGates(long n, int[] blocked) {
        int m = blocked.length;

        // If there are no blocked gates, then every gate is already open.
        // The entire hallway [1..n] is one consecutive open segment.
        if (m == 0) {
            return n;
        }

        long answer = 0;

        // First, compute the best segment length without doing any repair.
        // This is important because the problem says "at most one" repair, not "exactly one".
        // In practice, repairing one gate never hurts, but computing this baseline makes the logic
        // complete and easy to understand.
        answer = Math.max(answer, blocked[0] - 1L);

        for (int i = 1; i < m; i++) {
            long openBetween = blocked[i] - blocked[i - 1] - 1L;
            answer = Math.max(answer, openBetween);
        }

        answer = Math.max(answer, n - blocked[m - 1]);

        // Now consider repairing each blocked gate one by one.
        // For blocked[i], we determine:
        // - how many open gates are immediately available on the left side
        // - how many open gates are immediately available on the right side
        //
        // Then:
        // repaired segment length = leftOpen + 1 + rightOpen
        //
        // Why this works:
        // - The repaired gate itself becomes open, contributing +1.
        // - It can connect to the left until the previous blocked gate.
        // - It can connect to the right until the next blocked gate.
        //
        // This formula automatically handles all cases:
        // - isolated blocked gate between open areas
        // - blocked gate adjacent to another blocked gate (one side contributes 0)
        // - blocked gate at the hallway boundary
        for (int i = 0; i < m; i++) {
            long leftOpen;
            long rightOpen;

            // Compute the number of consecutive open gates immediately to the left of blocked[i].
            //
            // If there is no previous blocked gate, then the left side starts at gate 1.
            // Example:
            // blocked[i] = 4, no previous blocked gate
            // left open gates are [1,2,3], so leftOpen = 3 = 4 - 1
            if (i == 0) {
                leftOpen = blocked[i] - 1L;
            } else {
                // Otherwise, the previous blocked gate is blocked[i - 1].
                // Open gates on the left are from blocked[i - 1] + 1 up to blocked[i] - 1.
                // Count = blocked[i] - blocked[i - 1] - 1
                leftOpen = blocked[i] - blocked[i - 1] - 1L;
            }

            // Compute the number of consecutive open gates immediately to the right of blocked[i].
            //
            // If there is no next blocked gate, then the right side ends at gate n.
            // Example:
            // blocked[i] = 8, n = 10
            // right open gates are [9,10], so rightOpen = 2 = 10 - 8
            if (i == m - 1) {
                rightOpen = n - blocked[i];
            } else {
                // Otherwise, the next blocked gate is blocked[i + 1].
                // Open gates on the right are from blocked[i] + 1 up to blocked[i + 1] - 1.
                // Count = blocked[i + 1] - blocked[i] - 1
                rightOpen = blocked[i + 1] - blocked[i] - 1L;
            }

            // After repairing blocked[i], the repaired gate itself becomes open.
            // So the merged consecutive segment length is:
            // left open segment + repaired gate + right open segment
            long repairedLength = leftOpen + 1L + rightOpen;

            // Update the global best answer.
            answer = Math.max(answer, repairedLength);
        }

        return answer;
    }

    /**
     * A convenience wrapper that accepts int n, which is enough for the given constraints,
     * and delegates to the long-based implementation.
     *
     * @param n the total number of gates
     * @param blocked a strictly increasing array of blocked gate numbers
     * @return the maximum length of any consecutive open segment after repairing at most one blocked gate
     * Time complexity: O(m), where m = blocked.length
     * Space complexity: O(1) extra space
     */
    public long maximumConsecutiveOpenGates(int n, int[] blocked) {
        return maximumConsecutiveOpenGates((long) n, blocked);
    }

    /**
     * Demonstrates the solution on sample and additional test cases.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(total input size across demonstrated examples)
     * Space complexity: O(1) extra space beyond the sample arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] blocked1 = {4, 8};
        long result1 = solution.maximumConsecutiveOpenGates(10, blocked1);
        System.out.println("Example 1:");
        System.out.println("n = 10, blocked = " + Arrays.toString(blocked1));
        System.out.println("Output = " + result1);
        System.out.println("Expected = 7");
        System.out.println();

        int[] blocked2 = {2, 3, 9};
        long result2 = solution.maximumConsecutiveOpenGates(12, blocked2);
        System.out.println("Example 2:");
        System.out.println("n = 12, blocked = " + Arrays.toString(blocked2));
        System.out.println("Output = " + result2);
        System.out.println("Expected = 6");
        System.out.println();

        int[] blocked3 = {};
        long result3 = solution.maximumConsecutiveOpenGates(7, blocked3);
        System.out.println("Additional Test 1:");
        System.out.println("n = 7, blocked = " + Arrays.toString(blocked3));
        System.out.println("Output = " + result3);
        System.out.println("Expected = 7");
        System.out.println();

        int[] blocked4 = {1, 2, 3, 4, 5};
        long result4 = solution.maximumConsecutiveOpenGates(5, blocked4);
        System.out.println("Additional Test 2:");
        System.out.println("n = 5, blocked = " + Arrays.toString(blocked4));
        System.out.println("Output = " + result4);
        System.out.println("Expected = 1");
        System.out.println();

        int[] blocked5 = {5};
        long result5 = solution.maximumConsecutiveOpenGates(10, blocked5);
        System.out.println("Additional Test 3:");
        System.out.println("n = 10, blocked = " + Arrays.toString(blocked5));
        System.out.println("Output = " + result5);
        System.out.println("Expected = 10");
    }
}