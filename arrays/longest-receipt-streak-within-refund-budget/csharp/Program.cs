/*
Title: Longest Receipt Streak Within Refund Budget

Problem Description:
You are given an integer array receipts where receipts[i] represents the net dollar impact of the i-th transaction
in a chronological checkout log. A positive value means the store earned money from that transaction, while a
negative value means the store issued a refund or loss. You are also given an integer refundBudget.

Find the length of the longest contiguous streak of transactions such that the total refund amount inside the streak
does not exceed refundBudget. The refund amount of a streak is defined as the sum of the absolute values of all
negative numbers in that subarray. Positive transactions do not consume any refund budget.

For example, for the streak [5, -2, 4, -3], the refund amount is 2 + 3 = 5.

Return the maximum possible length of such a contiguous streak.

This is an arrays problem focused on identifying a valid window under a running cost constraint. An efficient
solution should avoid checking every possible subarray.

Constraints:
- 1 <= receipts.length <= 100000
- -10000 <= receipts[i] <= 10000
- 0 <= refundBudget <= 1000000000

Example 1:
Input: receipts = [4, -2, 3, -1, 2, -3, 5], refundBudget = 3
Output: 5

Example 2:
Input: receipts = [-4, 1, -2, 6, -1, 2], refundBudget = 4
Output: 4
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - Each transaction enters the sliding window once when the right pointer moves forward.
    - Each transaction leaves the sliding window at most once when the left pointer moves forward.
    - Therefore, the total work is linear in the size of the array.

    Space Complexity: O(1)
    - We only use a few variables to track the current window and answer.
    - No extra array or auxiliary data structure is required.
    */
    public int LongestReceiptStreak(int[] receipts, int refundBudget)
    {
        // This pointer marks the beginning of our current contiguous window.
        // The window will always represent a candidate streak we are currently testing.
        int left = 0;

        // This variable stores the total refund amount inside the current window.
        // Important detail:
        // - Positive values do NOT affect this total.
        // - Negative values contribute their absolute value.
        //
        // We use long instead of int for extra safety, even though the given constraints
        // fit within int. Using long avoids accidental overflow if constraints change.
        long currentRefundCost = 0;

        // This will store the best (maximum) valid window length found so far.
        int bestLength = 0;

        // We expand the window one element at a time using the right pointer.
        // At every step, we include receipts[right] into the current window.
        for (int right = 0; right < receipts.Length; right++)
        {
            // Step 1: Add the new transaction at index "right" into the window.
            //
            // Why?
            // We are trying to grow the current streak as much as possible.
            // Every iteration extends the window to the right by one transaction.
            //
            // If the transaction is negative, it consumes refund budget.
            // Its contribution is the absolute value of that negative number.
            //
            // Example:
            // If receipts[right] = -3, then refund cost increases by 3.
            if (receipts[right] < 0)
            {
                currentRefundCost += -receipts[right];
            }

            // Step 2: If the window is invalid (refund cost exceeds budget),
            // move the left pointer forward until the window becomes valid again.
            //
            // Why is this correct?
            // Because all refund contributions are non-negative costs:
            // - positive transactions add 0 cost
            // - negative transactions add a positive cost
            //
            // That means expanding the window can never reduce the refund cost.
            // So once the window becomes too expensive, the only way to fix it
            // is to shrink it from the left.
            while (currentRefundCost > refundBudget)
            {
                // Before moving left forward, we must remove the effect of receipts[left]
                // from the current window.
                //
                // If receipts[left] is negative, it had contributed to the refund cost,
                // so we subtract its absolute value.
                if (receipts[left] < 0)
                {
                    currentRefundCost -= -receipts[left];
                }

                // Now that we have removed receipts[left] from the window,
                // we advance the left boundary.
                left++;
            }

            // Step 3: At this point, the window [left..right] is guaranteed valid.
            // Its refund cost is <= refundBudget.
            //
            // So we compute its length and update the best answer if this window
            // is longer than any valid window seen before.
            int currentLength = right - left + 1;
            if (currentLength > bestLength)
            {
                bestLength = currentLength;
            }
        }

        // After scanning the entire array, bestLength contains the maximum valid streak length.
        return bestLength;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] receipts1 = { 4, -2, 3, -1, 2, -3, 5 };
int refundBudget1 = 3;
int result1 = solution.LongestReceiptStreak(receipts1, refundBudget1);
Console.WriteLine("Example 1 Result: " + result1); // Expected: 5

// Example 2
int[] receipts2 = { -4, 1, -2, 6, -1, 2 };
int refundBudget2 = 4;
int result2 = solution.LongestReceiptStreak(receipts2, refundBudget2);
Console.WriteLine("Example 2 Result: " + result2); // Expected: 5

// Additional demo: all positive transactions
int[] receipts3 = { 2, 5, 1, 4 };
int refundBudget3 = 0;
int result3 = solution.LongestReceiptStreak(receipts3, refundBudget3);
Console.WriteLine("All Positive Result: " + result3); // Expected: 4

// Additional demo: budget too small for negatives, but non-negative single elements still valid
int[] receipts4 = { -5, 0, -6, 3 };
int refundBudget4 = 2;
int result4 = solution.LongestReceiptStreak(receipts4, refundBudget4);
Console.WriteLine("Small Budget Result: " + result4); // Expected: 2

// Additional demo: single negative exactly fits budget
int[] receipts5 = { -3 };
int refundBudget5 = 3;
int result5 = solution.LongestReceiptStreak(receipts5, refundBudget5);
Console.WriteLine("Single Element Result: " + result5); // Expected: 1