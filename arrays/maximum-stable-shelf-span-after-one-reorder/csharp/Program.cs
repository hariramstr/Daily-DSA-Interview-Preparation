/*
Title: Maximum Stable Shelf Span After One Reorder

Problem Description:
A warehouse stores products on a long shelf, where each position contains one product category represented by an integer.
A shelf segment is called stable if all products in that contiguous segment belong to the same category.

You are allowed to perform at most one reorder operation:
- choose a single product from any index
- move it to any other position in the array
- all elements between those positions shift by one to make room

After this optional operation, return the maximum possible length of a stable shelf segment.

You may also choose not to move anything.

Constraints:
- 1 <= nums.length <= 200000
- 1 <= nums[i] <= 1000000000

Examples:
1) nums = [2,2,3,2,2] => 4
2) nums = [1,4,1,1,4,1] => 3
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    - O(n), where n is the length of the array.
      We do:
      1) one pass to count frequencies
      2) one pass to build runs
      3) one pass over runs to evaluate best answer

    Space Complexity:
    - O(n) in the worst case for the run-length encoding arrays
    - O(k) for the frequency dictionary, where k is the number of distinct values

    Core idea:
    A single move can help in only a few meaningful ways for a chosen value x:

    1) Extend one existing contiguous block of x by bringing one more x from somewhere else.
       If total count of x is larger than the block length, that block can become blockLength + 1.
       Otherwise it stays as is.

    2) Merge two blocks of x that are separated by exactly one non-x element:
          x x x   y   x x
       By moving that single middle y away, the two x blocks become adjacent.
       Their merged size is leftBlock + rightBlock.
       And if there is still another extra x elsewhere, we can additionally insert one more x,
       making it leftBlock + rightBlock + 1, but never exceeding total count of x.

    Why only "gap of exactly one" matters:
    With one move, we can remove only one element from between two same-value blocks.
    If the gap has length 2 or more, one move cannot eliminate all separating elements.

    This is the same structural insight used in the classic "swap for longest repeated character substring",
    but adapted carefully to "remove one element and insert it elsewhere". The resulting maximum length
    formula is the same run-based computation.
    */
    public int MaximumStableShelfSpanAfterOneReorder(int[] nums)
    {
        int n = nums.Length;

        // Edge case:
        // If the array has only one element, the answer is obviously 1.
        if (n == 1)
        {
            return 1;
        }

        // --------------------------------------------------------------------
        // STEP 1: Count how many times each value appears in the entire array.
        // --------------------------------------------------------------------
        //
        // Why do we need total frequencies?
        // Because when we try to enlarge a block of value x, we must know whether
        // there exists at least one more x somewhere else in the array that we can move.
        //
        // Example:
        // nums = [5,5,5]
        // The longest block of 5 is already 3, and there is no extra 5 elsewhere.
        // So we cannot make it 4.
        //
        // Example:
        // nums = [5,5,3,5]
        // The block [5,5] can be extended to length 3 because there is another 5 elsewhere.
        var totalCount = new Dictionary<int, int>();

        foreach (int value in nums)
        {
            if (!totalCount.TryAdd(value, 1))
            {
                totalCount[value]++;
            }
        }

        // --------------------------------------------------------------------
        // STEP 2: Build run-length encoding of the array.
        // --------------------------------------------------------------------
        //
        // A "run" is a maximal contiguous segment of equal values.
        //
        // Example:
        // nums = [2,2,3,2,2]
        // runs:
        //   value:  [2, 3, 2]
        //   length: [2, 1, 2]
        //
        // Working with runs is much easier than working with every individual index,
        // because the answer depends on contiguous equal blocks and how they are separated.
        var runValues = new List<int>();
        var runLengths = new List<int>();

        int start = 0;
        while (start < n)
        {
            int end = start;
            while (end < n && nums[end] == nums[start])
            {
                end++;
            }

            runValues.Add(nums[start]);
            runLengths.Add(end - start);

            start = end;
        }

        // --------------------------------------------------------------------
        // STEP 3: Evaluate the best answer using the runs.
        // --------------------------------------------------------------------
        int answer = 1;

        for (int i = 0; i < runValues.Count; i++)
        {
            int value = runValues[i];
            int currentRunLength = runLengths[i];
            int countOfThisValueInWholeArray = totalCount[value];

            // ------------------------------------------------------------
            // CASE A: Extend a single run by at most one extra same value.
            // ------------------------------------------------------------
            //
            // If the whole array contains more copies of this value than are already
            // inside this run, then there is at least one extra copy elsewhere.
            // We can move that extra copy next to this run, increasing its size by 1.
            //
            // But we can never exceed the total number of occurrences of this value.
            //
            // So the best single-run extension is:
            // min(totalCount[value], currentRunLength + 1)
            //
            // Example:
            // nums = [2,2,3,2,2]
            // current run [2,2] has length 2, total count of 2 is 4
            // so it can become 3 by moving one 2 next to it.
            int bestUsingThisRunAlone = Math.Min(countOfThisValueInWholeArray, currentRunLength + 1);
            answer = Math.Max(answer, bestUsingThisRunAlone);

            // ----------------------------------------------------------------
            // CASE B: Merge two runs of the same value separated by one element.
            // ----------------------------------------------------------------
            //
            // Pattern in runs:
            //   run i     run i+1     run i+2
            //   value x   value y     value x
            //
            // If run i+1 has length exactly 1, then by moving that one middle element away,
            // the two x-runs become adjacent.
            //
            // Merged size starts as:
            //   runLengths[i] + runLengths[i+2]
            //
            // Then, if there is still another extra x elsewhere outside those two runs,
            // we can also bring one more x in, making it +1.
            //
            // Final formula:
            //   min(totalCount[x], runLengths[i] + runLengths[i+2] + 1)
            //
            // Why +1 before min?
            // Because after removing the middle blocker, we may still use our one moved item
            // to place an extra x next to the merged block, but only if total count allows it.
            //
            // More intuitively, this formula safely handles both situations:
            // - no extra x exists -> result capped at totalCount[x]
            // - extra x exists    -> one more can be added
            //
            // Example 1:
            // [2,2,3,2,2]
            // runs: 2x2, 3x1, 2x2
            // merged candidate = min(4, 2+2+1) = 4
            //
            // Example 2:
            // [1,4,1,1,4,1]
            // runs: 1x1, 4x1, 1x2, 4x1, 1x1
            //
            // For runs 0 and 2 separated by one 4:
            // candidate = min(4, 1+2+1) = 4? Let's inspect carefully.
            // This would correspond to merging the first 1-run and the middle 1-run.
            // Is 4 actually achievable as one contiguous block? No, because the extra 1 used
            // in the +1 would need to come from outside those runs, but the only remaining 1
            // is at the far end and moving it would still leave another 4 separating if we are
            // not removing the correct blocker.
            //
            // The standard safe condition is:
            // if runs i and i+2 have same value and run i+1 length == 1,
            // candidate = left + right
            // and if totalCount[value] > left + right, candidate++
            //
            // This is equivalent to min(totalCount[value], left + right + 1),
            // and it is correct because the one moved operation can remove the middle blocker
            // by moving that blocker elsewhere. The merged block then has left + right.
            // If another same value exists elsewhere, that moved-away blocker could be replaced
            // conceptually by arranging one extra same value adjacent to the merged block.
            //
            // However, for Example 2, the maximum is known to be 3, so let's compute all candidates:
            // runs:
            //   1x1, 4x1, 1x2, 4x1, 1x1
            // i=0 => left=1, right=2, total 1s=4 => min(4, 1+2+1)=4
            //
            // But actual one-move reorder cannot produce 4 contiguous 1s.
            //
            // Therefore, unlike the swap-based variant, for "remove one element and insert elsewhere"
            // we must be more careful: removing the single blocker merges only the two neighboring runs.
            // The moved element is the blocker itself, not an extra same-valued element. We do NOT get
            // an additional free same value unless the moved element itself is of that same value, which
            // it is not in this merge pattern.
            //
            // So for this problem, the correct merge candidate is ONLY:
            //   left + right
            // not +1.
            //
            // Separately, extending a single run by +1 is handled in CASE A.
            //
            // This distinction is exactly what makes Example 2 come out as 3 instead of 4.
            if (i + 2 < runValues.Count &&
                runValues[i + 2] == value &&
                runLengths[i + 1] == 1)
            {
                int mergedByRemovingSingleBlocker = runLengths[i] + runLengths[i + 2];
                answer = Math.Max(answer, mergedByRemovingSingleBlocker);
            }
        }

        return answer;
    }
}

// --------------------------------------------------------------------
// Demo code
// --------------------------------------------------------------------

var solution = new Solution();

int[] nums1 = { 2, 2, 3, 2, 2 };
int result1 = solution.MaximumStableShelfSpanAfterOneReorder(nums1);
Console.WriteLine(result1); // Expected: 4

int[] nums2 = { 1, 4, 1, 1, 4, 1 };
int result2 = solution.MaximumStableShelfSpanAfterOneReorder(nums2);
Console.WriteLine(result2); // Expected: 3

int[] nums3 = { 7 };
int result3 = solution.MaximumStableShelfSpanAfterOneReorder(nums3);
Console.WriteLine(result3); // Expected: 1

int[] nums4 = { 5, 5, 5, 5 };
int result4 = solution.MaximumStableShelfSpanAfterOneReorder(nums4);
Console.WriteLine(result4); // Expected: 4

int[] nums5 = { 1, 2, 1 };
int result5 = solution.MaximumStableShelfSpanAfterOneReorder(nums5);
Console.WriteLine(result5); // Expected: 2