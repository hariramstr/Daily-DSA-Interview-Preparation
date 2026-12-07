/*
Title: Maximum Consecutive Gates After One Badge Fix
Difficulty: Medium
Topic: Arrays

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
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(m), where m = blocked.Length
    Space Complexity: O(1), ignoring the input array

    Idea:
    - The blocked gates split the hallway into open segments.
    - If we repair one blocked gate at position blocked[i], then:
        left open segment length  = number of open gates immediately before blocked[i]
        right open segment length = number of open gates immediately after blocked[i]
      Repairing that blocked gate connects:
        left segment + repaired gate itself + right segment
    - So the candidate answer for repairing blocked[i] is:
        left + 1 + right
    - We compute this for every blocked gate and take the maximum.
    - We also handle the special case where blocked is empty: all gates are already open, answer = n.

    Why this works:
    - A single repair can only affect one blocked gate.
    - Repairing that gate can only merge the open segment on its left and the open segment on its right.
    - Therefore, checking every blocked gate independently is sufficient and complete.
    */
    public int MaxConsecutiveOpenGatesAfterOneFix(int n, int[] blocked)
    {
        // If there are no blocked gates at all, then every gate from 1 to n is already open.
        // Since we are allowed to repair at most one gate (not required to use the repair),
        // the best consecutive open segment is simply the entire hallway.
        if (blocked.Length == 0)
        {
            return n;
        }

        // This variable will store the best answer found so far.
        // We will update it while examining each blocked gate as the one we choose to repair.
        int best = 0;

        // We iterate through every blocked gate.
        // For each blocked[i], we imagine repairing exactly this gate.
        for (int i = 0; i < blocked.Length; i++)
        {
            // -----------------------------
            // Step 1: Compute left boundary
            // -----------------------------
            // We want to know how many consecutive open gates exist immediately to the left
            // of blocked[i].
            //
            // The nearest blocked gate on the left is:
            // - blocked[i - 1], if i > 0
            // - otherwise there is no blocked gate on the left, so we use a virtual boundary at 0
            //
            // Example:
            // n = 10, blocked = [4, 8]
            // For blocked[0] = 4:
            //   left boundary = 0
            //   open gates before 4 are [1,2,3], length = 4 - 0 - 1 = 3
            int leftBlocked = (i == 0) ? 0 : blocked[i - 1];

            // ------------------------------
            // Step 2: Compute right boundary
            // ------------------------------
            // We want to know how many consecutive open gates exist immediately to the right
            // of blocked[i].
            //
            // The nearest blocked gate on the right is:
            // - blocked[i + 1], if i < blocked.Length - 1
            // - otherwise there is no blocked gate on the right, so we use a virtual boundary at n + 1
            //
            // Example:
            // n = 10, blocked = [4, 8]
            // For blocked[0] = 4:
            //   right boundary = 8
            //   open gates after 4 are [5,6,7], length = 8 - 4 - 1 = 3
            int rightBlocked = (i == blocked.Length - 1) ? n + 1 : blocked[i + 1];

            // --------------------------------------------
            // Step 3: Count open gates on the left side
            // --------------------------------------------
            // The open gates immediately before blocked[i] are all gates strictly between:
            //   leftBlocked and blocked[i]
            //
            // Count of integers strictly between a and b is:
            //   b - a - 1
            int leftOpenLength = blocked[i] - leftBlocked - 1;

            // ---------------------------------------------
            // Step 4: Count open gates on the right side
            // ---------------------------------------------
            // Similarly, the open gates immediately after blocked[i] are all gates strictly between:
            //   blocked[i] and rightBlocked
            int rightOpenLength = rightBlocked - blocked[i] - 1;

            // ---------------------------------------------------------
            // Step 5: Compute the segment length after repairing this gate
            // ---------------------------------------------------------
            // If we repair blocked[i], then:
            // - the left open segment remains open
            // - blocked[i] itself becomes open (+1)
            // - the right open segment remains open
            //
            // These three parts become one single consecutive segment.
            int mergedLength = leftOpenLength + 1 + rightOpenLength;

            // ---------------------------------------------------------
            // Step 6: Update the best answer
            // ---------------------------------------------------------
            // We keep the maximum over all choices of which blocked gate to repair.
            if (mergedLength > best)
            {
                best = mergedLength;
            }
        }

        // Return the largest consecutive open segment achievable after repairing at most one blocked gate.
        return best;
    }
}

// Demo code
var solution = new Solution();

// Example 1
int n1 = 10;
int[] blocked1 = { 4, 8 };
int result1 = solution.MaxConsecutiveOpenGatesAfterOneFix(n1, blocked1);
Console.WriteLine($"Example 1: n = {n1}, blocked = [{string.Join(",", blocked1)}] => {result1}");

// Example 2
int n2 = 12;
int[] blocked2 = { 2, 3, 9 };
int result2 = solution.MaxConsecutiveOpenGatesAfterOneFix(n2, blocked2);
Console.WriteLine($"Example 2: n = {n2}, blocked = [{string.Join(",", blocked2)}] => {result2}");

// Additional demo: no blocked gates
int n3 = 7;
int[] blocked3 = Array.Empty<int>();
int result3 = solution.MaxConsecutiveOpenGatesAfterOneFix(n3, blocked3);
Console.WriteLine($"Example 3: n = {n3}, blocked = [] => {result3}");

// Additional demo: all gates blocked
int n4 = 5;
int[] blocked4 = { 1, 2, 3, 4, 5 };
int result4 = solution.MaxConsecutiveOpenGatesAfterOneFix(n4, blocked4);
Console.WriteLine($"Example 4: n = {n4}, blocked = [{string.Join(",", blocked4)}] => {result4}");