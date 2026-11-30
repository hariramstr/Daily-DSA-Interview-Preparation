/*
Title: Minimum Lamp Radius for Riverside Benches
Difficulty: Medium
Topic: Binary Search

Problem Description:
A city is installing identical street lamps along a straight riverside walkway. The positions of the benches that must be illuminated are given in a sorted or unsorted integer array benches, and the positions of the installed lamp poles are given in another integer array lamps. A lamp with radius r illuminates every bench whose position is within distance r from that lamp. Your task is to compute the minimum integer radius r such that every bench is illuminated by at least one lamp.

You may assume all benches and lamps lie on the same 1D number line, and positions may be negative or positive. The answer must be the smallest possible radius that covers all benches. A common efficient approach is to sort the lamp positions and, for each bench, use binary search to find the nearest lamp on the left or right. The required radius is the maximum among these nearest-lamp distances.

Return that minimum radius.

Constraints:
- 1 <= benches.length <= 100000
- 1 <= lamps.length <= 100000
- -10^9 <= benches[i], lamps[i] <= 10^9
- The arrays may be unsorted
- The result fits in a 32-bit signed integer

Example 1:
Input: benches = [2, 8, 14], lamps = [5, 11]
Output: 3
Explanation: Bench 2 is covered by lamp 5 with radius 3. Bench 8 is 3 away from lamp 5 and 3 away from lamp 11. Bench 14 is 3 away from lamp 11. So radius 3 is sufficient, and no smaller radius can cover bench 2 and bench 14.

Example 2:
Input: benches = [-7, -2, 4, 13], lamps = [-5, 10]
Output: 6
Explanation: Distances to the nearest lamp are 2, 3, 6, and 3 respectively. The largest of these is 6, so the minimum radius required is 6.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting the lamp positions takes O(m log m), where m = lamps.Length
    - For each bench, we perform a binary search on the sorted lamps array, which takes O(log m)
    - Doing that for all benches takes O(n log m), where n = benches.Length
    - Total: O(m log m + n log m)

    Space Complexity:
    - O(1) extra space if we ignore the space used by the sorting implementation details
    - We sort the lamps array in place and only use a few variables
    */
    public int FindMinimumLampRadius(int[] benches, int[] lamps)
    {
        // Step 1:
        // Sort the lamp positions so we can use binary search.
        //
        // Why this is necessary:
        // Binary search only works on sorted data.
        // Once the lamp positions are sorted, for any bench position we can quickly find:
        // - the first lamp that is at or to the right of the bench
        // - the lamp just to the left of the bench
        //
        // Those two lamps are the only candidates that could be the nearest lamp.
        // We do NOT need to check every lamp, which would be too slow for large inputs.
        Array.Sort(lamps);

        // This variable will store the final answer:
        // the minimum radius required so that ALL benches are covered.
        //
        // For each bench, we compute the distance to its nearest lamp.
        // The required global radius must be at least that distance.
        // Therefore, the answer is the maximum of all nearest-lamp distances.
        int requiredRadius = 0;

        // Step 2:
        // Process each bench one by one.
        //
        // For every bench:
        // - find the nearest lamp distance
        // - update the overall required radius
        foreach (int bench in benches)
        {
            // Step 2a:
            // Use binary search to find the insertion position of the current bench
            // in the sorted lamps array.
            //
            // What this means:
            // We want the index of the first lamp whose position is >= bench.
            //
            // Example:
            // lamps = [5, 11], bench = 8
            // insertion index = 1 because lamps[1] = 11 is the first lamp >= 8
            //
            // Then:
            // - right candidate is lamps[1] = 11
            // - left candidate is lamps[0] = 5
            int insertionIndex = LowerBound(lamps, bench);

            // Step 2b:
            // Compute distance to the nearest lamp on the left, if such a lamp exists.
            //
            // If insertionIndex > 0, then there is a lamp at insertionIndex - 1
            // whose position is strictly less than the bench (or possibly equal if duplicates exist
            // and lower bound points to the first equal element).
            //
            // We use long during subtraction to be extra safe with integer arithmetic,
            // although the final answer is guaranteed to fit in int.
            long leftDistance = long.MaxValue;
            if (insertionIndex > 0)
            {
                leftDistance = Math.Abs((long)bench - lamps[insertionIndex - 1]);
            }

            // Step 2c:
            // Compute distance to the nearest lamp on the right, if such a lamp exists.
            //
            // If insertionIndex < lamps.Length, then there is a lamp at insertionIndex
            // whose position is >= bench.
            long rightDistance = long.MaxValue;
            if (insertionIndex < lamps.Length)
            {
                rightDistance = Math.Abs((long)lamps[insertionIndex] - bench);
            }

            // Step 2d:
            // The nearest lamp for this bench must be either:
            // - the closest lamp on the left
            // - or the closest lamp on the right
            //
            // Because the lamps are sorted, any lamp farther left than the immediate left lamp
            // is even farther away, and any lamp farther right than the immediate right lamp
            // is also even farther away.
            long nearestLampDistance = Math.Min(leftDistance, rightDistance);

            // Step 2e:
            // Update the global required radius.
            //
            // Why take the maximum?
            // Because the lamp radius must be large enough to cover EVERY bench.
            // If one bench needs distance 6 and another needs distance 3,
            // then radius 3 is not enough for the first bench.
            // So we must choose the largest nearest-lamp distance among all benches.
            requiredRadius = Math.Max(requiredRadius, (int)nearestLampDistance);
        }

        // Step 3:
        // After checking every bench, requiredRadius is the smallest radius
        // that guarantees all benches are illuminated.
        return requiredRadius;
    }

    private int LowerBound(int[] sortedArray, int target)
    {
        // This method returns the first index i such that sortedArray[i] >= target.
        //
        // If every element is smaller than target, it returns sortedArray.Length.
        //
        // This is a classic "lower bound" binary search.

        int left = 0;
        int right = sortedArray.Length; // right is exclusive

        // We search in the half-open interval [left, right).
        //
        // Invariant:
        // - all positions before 'left' are known to be < target
        // - all positions at or after 'right' are known to be >= target
        while (left < right)
        {
            // Compute the middle index safely.
            int mid = left + (right - left) / 2;

            // If the middle value is less than target,
            // then mid cannot be the answer, and neither can anything before it.
            // So we move left to mid + 1.
            if (sortedArray[mid] < target)
            {
                left = mid + 1;
            }
            else
            {
                // Otherwise, sortedArray[mid] >= target.
                // This means mid could be the answer,
                // but there might be an earlier valid index.
                // So we keep mid in the search range by moving right to mid.
                right = mid;
            }
        }

        // At the end, left == right, and that position is the first index
        // where sortedArray[index] >= target.
        return left;
    }
}

// Demo code:
// Create sample inputs, call the solution, and print the results.

var solution = new Solution();

// Example 1:
// benches = [2, 8, 14], lamps = [5, 11]
// Expected output: 3
int[] benches1 = { 2, 8, 14 };
int[] lamps1 = { 5, 11 };
int result1 = solution.FindMinimumLampRadius(benches1, lamps1);
Console.WriteLine(result1);

// Example 2:
// benches = [-7, -2, 4, 13], lamps = [-5, 10]
// Expected output: 6
int[] benches2 = { -7, -2, 4, 13 };
int[] lamps2 = { -5, 10 };
int result2 = solution.FindMinimumLampRadius(benches2, lamps2);
Console.WriteLine(result2);