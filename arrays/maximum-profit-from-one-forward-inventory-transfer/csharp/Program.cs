/*
Title: Maximum Profit From One Forward Inventory Transfer
Difficulty: Hard
Topic: Arrays

Problem Description:
A retailer tracks the projected profit contribution of each warehouse for the next n days in an integer array profits, where profits[i] may be positive, zero, or negative. The company is allowed to perform at most one forward inventory transfer: choose a single day i and move its value to a later position j (where i < j). All elements between i+1 and j shift one position to the left. If no transfer is helpful, the company may leave the array unchanged.

After this optional transfer, the company evaluates the best contiguous operating window and records the maximum possible subarray sum of the resulting array. Your task is to compute that maximum achievable value.

In other words, you may take one element and reinsert it somewhere strictly to its right at most once, then choose any non-empty contiguous subarray in the modified array. Return the largest possible sum.

This is a hard array optimization problem because the moved element can either be included in the chosen window, removed from the middle of a bad segment, or pushed past the window boundary to improve contiguity elsewhere. A brute-force solution over all (i, j) pairs is too slow.

Constraints:
- 1 <= profits.length <= 200000
- -10^9 <= profits[i] <= 10^9
- The answer fits in a signed 64-bit integer.

Example 1:
Input: profits = [5, -100, 6, 7]
Output: 18
Explanation: Move -100 from index 1 to the end, producing [5, 6, 7, -100]. The best contiguous subarray is [5, 6, 7] with sum 18.

Example 2:
Input: profits = [8, -3, 4, -2, 5]
Output: 15
Explanation: Move -3 after the last element, producing [8, 4, -2, 5, -3]. The best contiguous subarray is [8, 4, -2, 5] with sum 15. Leaving the array unchanged gives only 12, so one forward transfer improves the result.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(n)

    High-level idea:
    We want the maximum subarray sum after at most one operation:
    choose one element a[i] and move it to some later position.

    A very important observation:
    For any chosen final best subarray in the modified array, there are only two useful possibilities:

    1) The moved element is NOT inside the final chosen subarray.
       Then the operation is effectively used to REMOVE one element a[i] from somewhere inside
       an original contiguous segment [L..R], by moving that element to after R.
       So the chosen subarray becomes:
           a[L] + ... + a[i-1] + a[i+1] + ... + a[R]
       This is exactly "maximum subarray sum with at most one deletion".

    2) The moved element IS inside the final chosen subarray.
       Since the element can only move to the right, the only way it helps a chosen window is:
       we take a left part ending before i, then we place a[i], then a right part that originally
       started after i. But because moving a[i] to the right shifts the middle left, this does not
       create any new sum advantage beyond simply taking an ordinary contiguous subarray in the
       original array. Intuitively, if the moved element remains included, the final chosen window
       corresponds to some original contiguous window with the same total sum.
       Therefore this case is already covered by the normal maximum subarray sum.

    So the answer is:
        max(
            ordinary maximum subarray sum,
            maximum subarray sum with one deletion
        )

    We compute both in one left-to-right dynamic programming pass.

    DP meanings:
    - keep = best sum of a non-empty subarray ending at current index with NO deletion used.
    - drop = best sum of a non-empty subarray ending at current index with EXACTLY ONE deletion used
             somewhere in the subarray considered so far.

    Transitions:
    - keep = max(a[i], previousKeep + a[i])

      This is standard Kadane:
      either start fresh at i, or extend the previous subarray.

    - drop = max(previousKeep, previousDrop + a[i])

      Why?
      There are two ways to have exactly one deletion by the time we end at i:

      A) Delete the current element a[i].
         Then the best sum ending "at i" after deletion is just previousKeep,
         because we keep the best no-deletion subarray ending at i-1 and delete a[i].

      B) We already deleted something earlier.
         Then we must include a[i], so sum becomes previousDrop + a[i].

    The final answer is the maximum value ever seen among keep and drop.
    */
    public long MaximumProfitFromOneForwardTransfer(int[] profits)
    {
        int n = profits.Length;

        // Step 1:
        // Initialize the DP for the first element.
        //
        // keep:
        //   The best non-empty subarray ending at index 0 without any deletion
        //   is simply the single element itself.
        //
        // drop:
        //   It is impossible to have a non-empty subarray ending at index 0
        //   with exactly one deletion already used, because deleting the only
        //   element would leave an empty subarray, and the problem requires
        //   the chosen subarray to be non-empty.
        //
        // Therefore we initialize drop to a very small number so it will not
        // accidentally be chosen before it becomes valid.
        long keep = profits[0];
        long drop = long.MinValue / 4;

        // Step 2:
        // The answer must consider the possibility of doing nothing at all,
        // so we start with the first element as the current best.
        long answer = profits[0];

        // Step 3:
        // Process each remaining element from left to right.
        //
        // This single pass is enough because each state only depends on the
        // previous index's states.
        for (int i = 1; i < n; i++)
        {
            long x = profits[i];

            // Save previous values before updating.
            // This is necessary because both new states depend on the old states.
            long previousKeep = keep;
            long previousDrop = drop;

            // Update "keep":
            //
            // Option 1: Start a brand new subarray at the current element.
            //           Sum = x
            //
            // Option 2: Extend the previous no-deletion subarray by including x.
            //           Sum = previousKeep + x
            //
            // We choose the better of the two.
            keep = Math.Max(x, previousKeep + x);

            // Update "drop":
            //
            // We want the best non-empty subarray ending at the current position
            // after using exactly one deletion somewhere.
            //
            // Option 1: Delete the current element itself.
            //           Then the best sum is previousKeep.
            //
            // Option 2: The deletion happened earlier, so we include x now.
            //           Sum = previousDrop + x
            //
            // We choose the better of the two.
            drop = Math.Max(previousKeep, previousDrop + x);

            // Update the global answer.
            //
            // We compare:
            // - answer so far
            // - keep: best ordinary subarray ending here
            // - drop: best subarray ending here with one deletion
            //
            // This ensures we capture the best result over all ending positions.
            answer = Math.Max(answer, Math.Max(keep, drop));
        }

        return answer;
    }
}

// Demo code
var solution = new Solution();

int[] profits1 = [5, -100, 6, 7];
long result1 = solution.MaximumProfitFromOneForwardTransfer(profits1);
Console.WriteLine(result1); // Expected: 18

int[] profits2 = [8, -3, 4, -2, 5];
long result2 = solution.MaximumProfitFromOneForwardTransfer(profits2);
Console.WriteLine(result2); // Expected: 15

// Additional quick checks
int[] profits3 = [-5];
Console.WriteLine(solution.MaximumProfitFromOneForwardTransfer(profits3)); // Expected: -5

int[] profits4 = [1, 2, 3];
Console.WriteLine(solution.MaximumProfitFromOneForwardTransfer(profits4)); // Expected: 6

int[] profits5 = [10, -1, -1, 10];
Console.WriteLine(solution.MaximumProfitFromOneForwardTransfer(profits5)); // Expected: 19