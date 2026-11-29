/*
Title: Minimum Archive Window for Sequential Backups

Problem Description:
A storage system must archive n backup jobs in the given order. The i-th job has size sizes[i] gigabytes.
You have at most m archive windows available during the night. In one archive window, you may process
a contiguous block of jobs, and the total size of all jobs assigned to that window cannot exceed a chosen
capacity C. Jobs cannot be reordered, split, or skipped, and every job must be archived in exactly one window.

Your task is to find the minimum possible capacity C such that all jobs can be archived using at most m windows.

This is not asking for the partition itself, only the smallest feasible capacity. A solution that linearly scans
possible capacities will be too slow for the largest inputs.

Return the minimum integer C.

Constraints:
- 1 <= n <= 200000
- 1 <= m <= n
- 1 <= sizes[i] <= 10^9
- The answer fits in a 64-bit signed integer

Example 1:
Input: sizes = [8, 2, 7, 4, 5, 6], m = 3
Output: 13

Example 2:
Input: sizes = [10, 1, 1, 1, 10], m = 2
Output: 13

Key Observation:
Feasibility is monotonic:
- If a capacity C is enough to archive all jobs within at most m windows,
  then any larger capacity will also be enough.
- That monotonic behavior makes binary search the correct optimization tool.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(n * log(S)), where:
      n = number of jobs
      S = sum(sizes) - max(sizes) + 1, which is the size of the binary search range
    Why:
    - Each binary search step checks feasibility by scanning the array once: O(n)
    - The number of binary search steps is O(log(S))

    Space Complexity:
    - O(1) extra space
    Why:
    - We only use a few variables and do not allocate extra arrays proportional to input size
    */
    public long MinimumArchiveCapacity(int[] sizes, int m)
    {
        // We will binary search the answer.
        //
        // To do that, we need:
        // 1. A lower bound: the answer can never be smaller than the largest single job,
        //    because no job may be split across windows.
        // 2. An upper bound: the answer can always be the sum of all jobs,
        //    because then everything fits into one single window.
        //
        // Since the answer is guaranteed to lie in this range, binary search is valid.

        long left = 0;   // lower bound candidate
        long right = 0;  // upper bound candidate

        // Compute:
        // - left = max(sizes)
        // - right = sum(sizes)
        //
        // We use long because:
        // - sizes[i] can be up to 1e9
        // - n can be up to 2e5
        // - total sum can be as large as 2e14, which does not fit in int
        foreach (int size in sizes)
        {
            if (size > left)
            {
                left = size;
            }

            right += size;
        }

        // Standard binary search on the answer space.
        //
        // Invariant:
        // - Any capacity < left is known impossible or not yet considered.
        // - Any capacity > right is unnecessary.
        // - We shrink until left == right, which will be the minimum feasible capacity.
        while (left < right)
        {
            // Midpoint of current search range.
            // We write it this way to avoid overflow:
            // left + (right - left) / 2
            long mid = left + (right - left) / 2;

            // Check whether capacity = mid is enough.
            if (CanArchiveWithinWindows(sizes, m, mid))
            {
                // If mid works, then it is a valid answer candidate.
                // But we want the minimum possible capacity,
                // so we continue searching on the left half, including mid.
                right = mid;
            }
            else
            {
                // If mid does NOT work, then every capacity <= mid also cannot work
                // because smaller capacity only makes packing harder.
                // So we must search strictly above mid.
                left = mid + 1;
            }
        }

        // At the end, left == right and points to the smallest feasible capacity.
        return left;
    }

    private bool CanArchiveWithinWindows(int[] sizes, int m, long capacity)
    {
        // This method answers:
        // "If each archive window can hold at most 'capacity',
        //  can we process all jobs in order using at most m windows?"
        //
        // Greedy strategy:
        // - Fill the current window with as many consecutive jobs as possible.
        // - When the next job would exceed capacity, start a new window.
        //
        // Why greedy is correct here:
        // - Jobs must stay in order.
        // - Splitting is not allowed.
        // - Deliberately leaving unused space in the current window can never reduce
        //   the number of windows needed later, because all future jobs must still appear after it.
        // Therefore, packing each window as much as possible minimizes the number of windows used
        // for this fixed capacity.

        int windowsUsed = 1;   // We start by opening the first window
        long currentSum = 0;   // Current total size inside the active window

        foreach (int size in sizes)
        {
            // Safety check:
            // If a single job is larger than the capacity, then this capacity is impossible.
            // In practice, our binary search lower bound already prevents this,
            // but keeping this check makes the helper method robust and self-contained.
            if (size > capacity)
            {
                return false;
            }

            // Try to place the current job into the active window.
            if (currentSum + size <= capacity)
            {
                // It fits, so we extend the current contiguous block.
                currentSum += size;
            }
            else
            {
                // It does not fit.
                // Therefore, we must start a new archive window beginning with this job.
                windowsUsed++;
                currentSum = size;

                // Early exit optimization:
                // If we already used more than m windows, capacity is not feasible.
                if (windowsUsed > m)
                {
                    return false;
                }
            }
        }

        // If we finished scanning all jobs and used at most m windows,
        // then this capacity is feasible.
        return true;
    }
}

// -------------------------
// Demo code
// -------------------------

var solution = new Solution();

// Example 1
int[] sizes1 = { 8, 2, 7, 4, 5, 6 };
int m1 = 3;
long result1 = solution.MinimumArchiveCapacity(sizes1, m1);
Console.WriteLine(result1); // Expected: 13

// Example 2
int[] sizes2 = { 10, 1, 1, 1, 10 };
int m2 = 2;
long result2 = solution.MinimumArchiveCapacity(sizes2, m2);
Console.WriteLine(result2); // Expected: 13

// Additional quick checks based on notes

// If m = n, answer should be max(sizes)
int[] sizes3 = { 3, 9, 2, 7 };
int m3 = 4;
long result3 = solution.MinimumArchiveCapacity(sizes3, m3);
Console.WriteLine(result3); // Expected: 9

// If m = 1, answer should be sum(sizes)
int[] sizes4 = { 3, 9, 2, 7 };
int m4 = 1;
long result4 = solution.MinimumArchiveCapacity(sizes4, m4);
Console.WriteLine(result4); // Expected: 21