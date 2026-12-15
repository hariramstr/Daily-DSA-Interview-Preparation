/*
Title: Minimum Cooldown Gap for Factory Machine Repairs

Problem Description:
A factory has n machines placed along a straight production line. The position of the i-th machine is given by positions[i], where positions is sorted in strictly increasing order. Some machines must be taken offline for emergency repair. You need to choose exactly k machines to repair.

For safety reasons, any two repaired machines must be at least d units apart, where d is the same for every chosen pair. Your task is to compute the largest possible integer value of d such that it is still possible to choose exactly k machines satisfying this spacing rule.

In other words, among all subsets of size k, maximize the minimum distance between any two selected machine positions.

This is a decision-and-optimization problem: for a candidate distance d, determine whether selecting k machines is feasible, then use that monotonicity to find the best answer.

Return the maximum feasible integer d.

Constraints:
- 2 <= n <= 200000
- 2 <= k <= n
- 0 <= positions[i] <= 10^18
- positions is sorted in strictly increasing order
- The answer fits in a 64-bit signed integer

Example 1:
Input: positions = [1, 2, 8, 12, 17], k = 3
Output: 7
Explanation: Choose machines at positions 1, 8, and 17. The pairwise gaps are 7 and 9, so the minimum gap is 7. No selection of 3 machines can achieve a minimum gap larger than 7.

Example 2:
Input: positions = [0, 4, 7, 10, 14, 20], k = 4
Output: 4
Explanation: One optimal choice is 0, 4, 10, and 14, whose consecutive gaps are 4, 6, and 4. A gap of 5 is impossible because after choosing 0 and 7, there are not enough remaining machines spaced at least 5 apart to reach 4 total selections.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Feasibility check for one candidate distance d: O(n)
      We scan the positions array once and greedily count how many machines can be selected.
    - Binary search over the answer range: O(log R), where
      R = positions[n - 1] - positions[0]
    - Total: O(n log R)

    Space Complexity:
    - O(1) extra space
      We only use a few variables and do not allocate additional data structures
      proportional to the input size.
    */
    public long MaximumMinimumGap(long[] positions, int k)
    {
        // The smallest possible answer is 0.
        // Why?
        // Because positions are distinct and sorted, but using 0 as the lower bound
        // makes the binary search simple and always valid.
        long left = 0;

        // The largest possible minimum gap can never exceed the distance between
        // the first and last selected machine. Since all selected machines come from
        // the array, the absolute maximum candidate is:
        // positions[last] - positions[first].
        long right = positions[^1] - positions[0];

        // This variable stores the best feasible answer found so far.
        // We update it whenever a candidate distance is possible.
        long answer = 0;

        // Standard binary search on the answer space.
        // The key idea is monotonicity:
        // - If a distance d is feasible, then every smaller distance is also feasible.
        // - If a distance d is not feasible, then every larger distance is also not feasible.
        while (left <= right)
        {
            // Compute the middle carefully.
            // This avoids overflow that could happen with (left + right) / 2
            // when numbers are very large.
            long mid = left + (right - left) / 2;

            // Check whether it is possible to choose at least k machines such that
            // every chosen machine is at least 'mid' units away from the previous chosen one.
            if (CanChooseKMachines(positions, k, mid))
            {
                // If 'mid' works, it is a valid answer candidate.
                // We try to do even better by searching to the right (larger distances).
                answer = mid;
                left = mid + 1;
            }
            else
            {
                // If 'mid' does not work, then any larger distance also cannot work.
                // So we shrink the search to the left half.
                right = mid - 1;
            }
        }

        // After binary search finishes, 'answer' holds the largest feasible distance.
        return answer;
    }

    private bool CanChooseKMachines(long[] positions, int k, long requiredGap)
    {
        // Greedy strategy:
        // Always pick the earliest possible machine, then keep picking the next machine
        // whose position is at least 'requiredGap' away from the last chosen machine.
        //
        // Why is greedy correct here?
        // Because choosing an earlier valid machine leaves as much room as possible
        // for future selections. This is the classic greedy argument used in
        // "maximize minimum distance" problems.
        //
        // We start by selecting the first machine.
        int chosenCount = 1;
        long lastChosenPosition = positions[0];

        // Scan through the remaining machines from left to right.
        for (int i = 1; i < positions.Length; i++)
        {
            // Current step:
            // Check whether the current machine is far enough from the last chosen machine.
            //
            // Why this is necessary:
            // The problem requires every pair of consecutive chosen machines in sorted order
            // to be at least 'requiredGap' apart. If consecutive chosen machines satisfy
            // the gap condition, then all non-consecutive chosen pairs automatically satisfy it too,
            // because their distance is even larger.
            if (positions[i] - lastChosenPosition >= requiredGap)
            {
                // This machine can be safely chosen.
                chosenCount++;
                lastChosenPosition = positions[i];

                // Early exit optimization:
                // As soon as we have selected k machines, we know this candidate gap is feasible.
                if (chosenCount >= k)
                {
                    return true;
                }
            }
        }

        // If we finish scanning and still have fewer than k chosen machines,
        // then this required gap is too large.
        return false;
    }
}

// Demo code

var solution = new Solution();

// Example 1:
// positions = [1, 2, 8, 12, 17], k = 3
// Best choice: 1, 8, 17
// Minimum gap = min(7, 9) = 7
long[] positions1 = { 1, 2, 8, 12, 17 };
int k1 = 3;
long result1 = solution.MaximumMinimumGap(positions1, k1);
Console.WriteLine(result1); // Expected: 7

// Example 2:
// positions = [0, 4, 7, 10, 14, 20], k = 4
// One optimal choice: 0, 4, 10, 14
// Consecutive gaps: 4, 6, 4
// Minimum gap = 4
long[] positions2 = { 0, 4, 7, 10, 14, 20 };
int k2 = 4;
long result2 = solution.MaximumMinimumGap(positions2, k2);
Console.WriteLine(result2); // Expected: 4

// Additional small demo
long[] positions3 = { 0, 5 };
int k3 = 2;
long result3 = solution.MaximumMinimumGap(positions3, k3);
Console.WriteLine(result3); // Expected: 5