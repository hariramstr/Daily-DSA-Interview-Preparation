/*
Title: Minimum Warmup Speed for Sequential 3D Print Jobs

Problem Description:
A manufacturing lab runs a single 3D printer that must complete n print jobs in the given order.
Job i contains layers[i] layers and has a deadline deadline[i] measured in minutes from time 0.

The printer works at a constant integer speed s, meaning it can print s layers per minute.
However, each job also requires a warmup period before printing starts.
If a job has w layers, its warmup time is ceil(w / s) minutes, because larger jobs need more
calibration at slower speeds. After warmup, the actual printing time is also ceil(w / s) minutes.

The next job cannot begin warmup until the previous job has fully finished.

We must find the minimum integer speed s such that all jobs can be completed on or before
their respective deadlines when processed sequentially.

Formally:
For each job i, if the cumulative elapsed time after finishing job i is T[i], then T[i] must be <= deadline[i].
Each job contributes 2 * ceil(layers[i] / s) minutes to the cumulative time.

Constraints:
- 1 <= n <= 200000
- 1 <= layers[i] <= 10^12
- 1 <= deadline[i] <= 10^18
- Jobs must be processed in the given order
- Return the minimum integer s >= 1, or -1 if impossible

Key observation:
- For a fixed speed s, every job duration is determined.
- As speed increases, ceil(layers[i] / s) never increases, so total completion times never increase.
- Therefore, feasibility is monotonic:
  if a speed works, then any larger speed also works.
- This monotonic property allows binary search on the answer.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Feasibility check for one speed: O(n)
    - Binary search over speed range [1, max(layers)]: O(log max(layers))
    - Total: O(n log max(layers))

    Space Complexity:
    - O(1) extra space, ignoring the input arrays

    Beginner-friendly summary:
    1. First, check whether the problem is impossible even with "infinite" speed.
       At infinite speed, ceil(w / s) becomes 1 for every job, so each job still needs 2 minutes.
       Therefore, the cumulative minimum possible time after job i is 2 * (i + 1).
       If any deadline[i] is smaller than that, the answer must be -1.
    2. Otherwise, binary search the smallest speed that works.
    3. To test a speed, simulate jobs in order and stop early if any deadline is missed.
    */
    public long MinWarmupSpeed(long[] layers, long[] deadline)
    {
        int n = layers.Length;

        // ------------------------------------------------------------
        // Step 1: Quick impossibility check using the absolute best-case schedule.
        //
        // Why this works:
        // Even if speed were extremely large, ceil(layers[i] / s) can never go below 1
        // because each job has at least:
        // - 1 minute warmup
        // - 1 minute printing
        //
        // So every job needs at least 2 total minutes.
        //
        // Therefore, after finishing:
        // - job 0, minimum possible cumulative time is 2
        // - job 1, minimum possible cumulative time is 4
        // - job 2, minimum possible cumulative time is 6
        // and so on...
        //
        // If any deadline is smaller than this unavoidable lower bound,
        // then no finite speed can ever satisfy the schedule.
        // ------------------------------------------------------------
        for (int i = 0; i < n; i++)
        {
            long minimumPossibleCumulativeTime = 2L * (i + 1);
            if (minimumPossibleCumulativeTime > deadline[i])
            {
                return -1;
            }
        }

        // ------------------------------------------------------------
        // Step 2: Establish binary search boundaries.
        //
        // Lower bound:
        // The speed must be at least 1.
        //
        // Upper bound:
        // max(layers) is always enough once the schedule is not impossible by the check above.
        //
        // Why?
        // If s >= layers[i], then ceil(layers[i] / s) = 1 for every job.
        // So each job takes exactly 2 minutes, which is the best possible.
        // Since we already verified all deadlines can accommodate this best-case timing,
        // speed = max(layers) must be feasible.
        //
        // This gives us a guaranteed valid upper bound for binary search.
        // ------------------------------------------------------------
        long left = 1;
        long right = 1;

        for (int i = 0; i < n; i++)
        {
            if (layers[i] > right)
            {
                right = layers[i];
            }
        }

        long answer = right;

        // ------------------------------------------------------------
        // Step 3: Standard binary search for the minimum feasible speed.
        //
        // Invariant:
        // - We search within [left, right].
        // - If mid works, we try smaller speeds to minimize the answer.
        // - If mid fails, we must try larger speeds.
        //
        // Because feasibility is monotonic, binary search is correct.
        // ------------------------------------------------------------
        while (left <= right)
        {
            long mid = left + (right - left) / 2;

            if (CanFinishAllJobs(layers, deadline, mid))
            {
                // mid is feasible, so remember it as a candidate answer
                // and continue searching to the left for a smaller feasible speed.
                answer = mid;
                right = mid - 1;
            }
            else
            {
                // mid is too slow, so all smaller speeds are also too slow.
                // We must search larger speeds.
                left = mid + 1;
            }
        }

        return answer;
    }

    private bool CanFinishAllJobs(long[] layers, long[] deadline, long speed)
    {
        // ------------------------------------------------------------
        // This method checks whether a specific speed is sufficient.
        //
        // We simulate the jobs in the required order.
        // For each job:
        //   timeForThisJob = 2 * ceil(layers[i] / speed)
        //   cumulative += timeForThisJob
        //   if cumulative > deadline[i], the speed fails immediately
        //
        // Important implementation detail:
        // We use long everywhere because values can be very large:
        // - layers[i] up to 1e12
        // - deadline[i] up to 1e18
        // - cumulative time can also become very large
        //
        // We also stop early as soon as a deadline is missed.
        // This is both correct and efficient.
        // ------------------------------------------------------------
        long cumulativeTime = 0;

        for (int i = 0; i < layers.Length; i++)
        {
            // --------------------------------------------------------
            // Compute ceil(layers[i] / speed) using integer arithmetic.
            //
            // Formula:
            // ceil(a / b) = (a + b - 1) / b
            //
            // This avoids floating-point operations and is exact.
            // --------------------------------------------------------
            long units = (layers[i] + speed - 1) / speed;

            // Each job needs:
            // - units minutes warmup
            // - units minutes printing
            // So total = 2 * units
            long jobTime = units * 2;

            cumulativeTime += jobTime;

            // --------------------------------------------------------
            // If the cumulative completion time after this job exceeds
            // its deadline, then this speed is not feasible.
            //
            // Since jobs are sequential and deadlines are checked after
            // each job, missing even one deadline means failure.
            // --------------------------------------------------------
            if (cumulativeTime > deadline[i])
            {
                return false;
            }
        }

        // If we finish the loop without missing any deadline,
        // then this speed works.
        return true;
    }
}

// ------------------------------------------------------------
// Demo code
// ------------------------------------------------------------

var solution = new Solution();

// Example 1
long[] layers1 = { 8, 5, 10 };
long[] deadline1 = { 6, 10, 18 };
long result1 = solution.MinWarmupSpeed(layers1, deadline1);
Console.WriteLine(result1); // Expected: 3

// Example 2
long[] layers2 = { 4, 4, 4 };
long[] deadline2 = { 1, 100, 100 };
long result2 = solution.MinWarmupSpeed(layers2, deadline2);
Console.WriteLine(result2); // Expected: -1

// Additional quick sanity check
long[] layers3 = { 1, 1, 1 };
long[] deadline3 = { 2, 4, 6 };
long result3 = solution.MinWarmupSpeed(layers3, deadline3);
Console.WriteLine(result3); // Expected: 1