/*
Title: Find the First Defective Battery Batch
Difficulty: Easy
Topic: Binary Search

Problem Description:
A battery factory runs quality checks on production batches in chronological order from batch 1 to batch n.
Once a defective batch appears, every batch produced after it is also considered defective because the same
machine calibration issue remains unfixed.

You are given an integer n and access to an API function isDefective(batchNumber) that returns true if the
given batch is defective and false otherwise.

Your task is to find the smallest batch number that is defective. If no batch is defective, return -1.

The batches are numbered from 1 to n, and the defect status is monotonic: there exists some position p such
that all batches before p are not defective, and all batches from p onward are defective. This makes the
problem a natural fit for binary search.

Constraints:
- 1 <= n <= 10^9
- isDefective(batchNumber) is monotonic over the range [1, n]
- Time complexity target: O(log n)
- Extra space: O(1)

Example 1:
Input: n = 8, firstDefective = 5
Output: 5
Explanation: Batches 1 through 4 are good. Batches 5 through 8 are defective, so the first defective batch is 5.

Example 2:
Input: n = 6, firstDefective = none
Output: -1
Explanation: Every batch passes inspection, so there is no defective batch in the range.
*/

using System;

public class DefectiveBatchApi
{
    private readonly int? _firstDefective;

    public DefectiveBatchApi(int? firstDefective)
    {
        _firstDefective = firstDefective;
    }

    public bool IsDefective(int batchNumber)
    {
        return _firstDefective.HasValue && batchNumber >= _firstDefective.Value;
    }
}

public class Solution
{
    private readonly DefectiveBatchApi _api;

    public Solution(DefectiveBatchApi api)
    {
        _api = api;
    }

    /*
    Time Complexity: O(log n)
    Space Complexity: O(1)

    We use binary search because the defect status is monotonic:
    - Before the first defective batch: false
    - From the first defective batch onward: true

    That pattern allows us to repeatedly cut the search space in half until we find
    the smallest batch index that is defective.
    */
    public int FindFirstDefectiveBatch(int n)
    {
        // Step 1:
        // Before doing binary search, we first check the last batch.
        //
        // Why is this necessary?
        // If even the last batch is NOT defective, then none of the batches are defective,
        // because the defective status can only switch from false to true and then stay true.
        // So if batch n is still false, there was never any switch to true at all.
        //
        // This lets us correctly return -1 for cases like:
        // n = 6, no defective batch exists.
        if (!_api.IsDefective(n))
        {
            return -1;
        }

        // Step 2:
        // Set up the binary search boundaries.
        //
        // We search in the full valid batch range [1, n].
        // - left  = smallest possible batch number
        // - right = largest possible batch number
        //
        // Data structure choice:
        // We only use a few integer variables. No arrays, lists, or extra collections are needed.
        // This is why the extra space usage is O(1).
        int left = 1;
        int right = n;

        // Step 3:
        // Continue searching while there is still a range to inspect.
        //
        // The goal is not just to find any defective batch.
        // The goal is to find the FIRST defective batch.
        //
        // So whenever we find a defective batch, we do not stop immediately.
        // Instead, we continue searching on the left side to see if there is an earlier defective batch.
        while (left < right)
        {
            // Step 4:
            // Compute the middle batch safely.
            //
            // We use:
            // left + (right - left) / 2
            // instead of:
            // (left + right) / 2
            //
            // Why?
            // Because this avoids integer overflow in languages where left + right
            // could exceed the maximum integer value.
            //
            // Even though C# int is large enough for this problem's constraints,
            // this is still the standard safe binary search pattern and a good habit to learn.
            int mid = left + (right - left) / 2;

            // Step 5:
            // Ask the API whether the middle batch is defective.
            //
            // This is the key decision point in binary search.
            if (_api.IsDefective(mid))
            {
                // Step 6A:
                // If mid is defective, then the first defective batch is either:
                // - exactly mid, or
                // - somewhere before mid
                //
                // It cannot be after mid, because mid is already defective.
                //
                // So we keep mid in the search space by setting:
                // right = mid
                //
                // Why not right = mid - 1?
                // Because mid itself might be the very first defective batch,
                // and we must not accidentally discard it.
                right = mid;
            }
            else
            {
                // Step 6B:
                // If mid is NOT defective, then the first defective batch must be after mid.
                //
                // Why?
                // Because the defect status is monotonic:
                // once batches become defective, all later batches are defective too.
                // So if mid is still good, the first defective batch cannot be at mid or before mid.
                //
                // Therefore, we safely discard the left half including mid:
                // left = mid + 1
                left = mid + 1;
            }
        }

        // Step 7:
        // When the loop ends, left == right.
        //
        // At this point, the search space has been narrowed down to exactly one batch number,
        // and because we already verified that at least one defective batch exists,
        // this remaining position must be the first defective batch.
        return left;
    }
}

// Demo 1:
// Example 1 from the problem statement:
// n = 8, firstDefective = 5
// Expected output: 5
var api1 = new DefectiveBatchApi(5);
var solution1 = new Solution(api1);
int result1 = solution1.FindFirstDefectiveBatch(8);
Console.WriteLine($"Example 1 Result: {result1}");

// Demo 2:
// Example 2 from the problem statement:
// n = 6, firstDefective = none
// Expected output: -1
var api2 = new DefectiveBatchApi(null);
var solution2 = new Solution(api2);
int result2 = solution2.FindFirstDefectiveBatch(6);
Console.WriteLine($"Example 2 Result: {result2}");

// Additional demo:
// First batch is already defective.
// n = 7, firstDefective = 1
// Expected output: 1
var api3 = new DefectiveBatchApi(1);
var solution3 = new Solution(api3);
int result3 = solution3.FindFirstDefectiveBatch(7);
Console.WriteLine($"Additional Demo Result: {result3}");