/*
Title: Maximum Backup Window Before Battery Drain

Problem Description:
A storage appliance performs a sequence of backup tasks in a fixed order. The i-th task takes time[i] minutes
and consumes power[i] battery units per minute while it is running.

For one backup session:
- The battery starts fully charged with capacity B.
- You must choose one contiguous block of tasks.
- Every chosen task must be completed fully.
- No recharging is allowed during the session.

The energy consumed by task i is:
    time[i] * power[i]

So the total energy consumed by a contiguous block [l..r] is:
    sum(time[k] * power[k]) for l <= k <= r

Goal:
Return the maximum length L such that there exists at least one contiguous subarray of length L
whose total energy consumption is at most B.

Constraints:
- 1 <= n == time.length == power.length <= 200000
- 1 <= time[i], power[i] <= 100000
- 1 <= B <= 10^18

Key idea:
- Convert each task into its energy cost: energy[i] = time[i] * power[i]
- We need the largest window length L for which at least one contiguous window of length L
  has sum <= B.
- This can be solved efficiently using:
  1) Prefix sums for O(1) window-sum queries
  2) Binary search on the answer L
*/

using System;
using System.Linq;

public class Solution
{
    /*
    Time Complexity:
    - Building prefix sums: O(n)
    - Binary search over possible lengths: O(log n)
    - Each feasibility check scans all windows once: O(n)
    - Total: O(n log n)

    Space Complexity:
    - Prefix sum array: O(n)
    */
    public int MaximumBackupWindow(int[] time, int[] power, long B)
    {
        int n = time.Length;

        // Step 1:
        // Build a prefix sum array over per-task energy.
        //
        // Why:
        // We repeatedly need sums of contiguous windows.
        // If we compute each window sum from scratch, that would be too slow.
        // Prefix sums let us get any window sum in O(1).
        //
        // prefix[i] will store the total energy of the first i tasks.
        // So:
        //   prefix[0] = 0
        //   prefix[1] = energy of task 0
        //   prefix[2] = energy of tasks 0..1
        //   ...
        //
        // Then the sum of window [l..r] is:
        //   prefix[r + 1] - prefix[l]
        long[] prefix = new long[n + 1];

        for (int i = 0; i < n; i++)
        {
            long energy = (long)time[i] * power[i];
            prefix[i + 1] = prefix[i] + energy;
        }

        // Step 2:
        // Binary search on the answer.
        //
        // Why binary search works:
        // If some length L is feasible (there exists a window of length L with sum <= B),
        // then every smaller length is also feasible.
        //
        // Reason:
        // All energies are positive because time[i] >= 1 and power[i] >= 1.
        // If a window of length L fits within B, then any shorter subwindow inside it
        // has smaller or equal total energy, so it also fits.
        //
        // Therefore feasibility is monotonic:
        //   feasible lengths: 0, 1, 2, ..., answer
        //   infeasible lengths: answer+1, ..., n
        //
        // That monotonic pattern is exactly what binary search needs.
        int left = 0;
        int right = n;
        int answer = 0;

        while (left <= right)
        {
            // Standard binary search midpoint.
            int mid = left + (right - left) / 2;

            // Check whether there exists at least one window of length mid
            // whose total energy is <= B.
            if (CanRunWindowOfLength(mid, prefix, B))
            {
                // If length mid is feasible, record it and try to go larger.
                answer = mid;
                left = mid + 1;
            }
            else
            {
                // If length mid is not feasible, we must try smaller lengths.
                right = mid - 1;
            }
        }

        return answer;
    }

    private bool CanRunWindowOfLength(int length, long[] prefix, long B)
    {
        // A window of length 0 is always feasible:
        // choosing no tasks consumes 0 energy.
        if (length == 0)
        {
            return true;
        }

        int n = prefix.Length - 1;

        // Step 3:
        // Scan every contiguous window of the requested length.
        //
        // Why:
        // For a candidate answer "length", we only need to know whether
        // at least one valid window exists.
        //
        // Using prefix sums, each window sum is O(1):
        //   window [start .. start + length - 1]
        //   sum = prefix[start + length] - prefix[start]
        //
        // We stop early as soon as we find one valid window.
        for (int start = 0; start + length <= n; start++)
        {
            long windowSum = prefix[start + length] - prefix[start];

            if (windowSum <= B)
            {
                return true;
            }
        }

        return false;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] time1 = { 3, 2, 4, 1 };
int[] power1 = { 5, 2, 3, 4 };
long B1 = 23;

// Energies: [15, 4, 12, 4]
// Length 4: 35 -> not feasible
// Length 3: windows are 31 and 20 -> feasible because 20 <= 23
// Therefore answer should be 3
int result1 = solution.MaximumBackupWindow(time1, power1, B1);
Console.WriteLine(result1);

// Example 2
int[] time2 = { 7, 1, 2, 6, 3 };
int[] power2 = { 1, 8, 2, 1, 3 };
long B2 = 16;

// Energies: [7, 8, 4, 6, 9]
// Length 3: 19, 18, 19 -> none fit
// Length 2: 15, 12, 10, 15 -> feasible
// Therefore answer should be 2
int result2 = solution.MaximumBackupWindow(time2, power2, B2);
Console.WriteLine(result2);