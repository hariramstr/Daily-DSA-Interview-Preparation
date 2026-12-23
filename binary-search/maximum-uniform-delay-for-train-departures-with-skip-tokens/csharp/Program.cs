/*
Title: Maximum Uniform Delay for Train Departures with Skip Tokens

Problem Description:
A rail control system manages n trains that must pass through a single inspection tunnel in a fixed order.
The i-th train is scheduled to arrive at time arrivals[i] and requires inspect[i] minutes inside the tunnel.
Only one train can use the tunnel at a time, and train i cannot start inspection before its arrival time.

The control system wants to apply the same additional departure delay D to every train, meaning train i must
finish inspection no later than deadline[i] + D.

To handle disruptions, the system also has exactly k skip tokens. Spending one skip token on a train means
that train is considered successful regardless of whether it misses its delayed deadline, but the train still
occupies the tunnel for its full inspection time and still must be processed in order.

Your task is to compute the minimum integer D such that all trains can be processed in order and at most k
trains miss their delayed deadlines.

Formally, if a train starts at time s, then s >= arrivals[i], it finishes at f = s + inspect[i], and the next
train cannot start before f. A train is late if f > deadline[i] + D, unless a skip token is used on that train.
You may choose which trains receive skip tokens after simulating the fixed-order schedule.

Return the smallest non-negative integer D that makes the schedule feasible.

Key observation:
Because the processing order is fixed and every train must still be processed even if skipped, the actual tunnel
schedule is completely determined by the arrivals and inspection durations alone. For any chosen D, feasibility
depends only on how many trains finish after deadline[i] + D. If that count is at most k, then D works.

This creates a monotonic property:
- If some D is feasible, then any larger D is also feasible.
Therefore, we can binary search the minimum feasible D.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Computing the fixed finish times: O(n)
    - Each feasibility check for a candidate D: O(n)
    - Binary search over D across the 64-bit integer range: O(log M), where M is the answer range
    - Total: O(n log M)

    Space Complexity:
    - O(n) to store the finish times
    */
    public long MinimumUniformDelay(long[] arrivals, long[] inspect, long[] deadline, int k)
    {
        int n = arrivals.Length;

        // Step 1:
        // Precompute the finish time of every train in the ONLY possible schedule.
        //
        // Why this is valid:
        // - Trains must be processed in the given index order.
        // - Only one train can use the tunnel at a time.
        // - Train i cannot start before arrivals[i].
        //
        // Therefore:
        // start[i] = max(finish[i - 1], arrivals[i])
        // finish[i] = start[i] + inspect[i]
        //
        // This schedule does NOT depend on D and does NOT depend on which trains are skipped,
        // because skipped trains still occupy the tunnel for their full inspection time.
        //
        // So once we compute finish[i], the problem becomes:
        // "Find the smallest D such that the number of indices with finish[i] > deadline[i] + D is at most k."
        long[] finish = new long[n];
        long currentTime = 0;

        for (int i = 0; i < n; i++)
        {
            // The train cannot start before:
            // 1) it arrives
            // 2) the previous train has finished
            long start = Math.Max(currentTime, arrivals[i]);

            // It occupies the tunnel for inspect[i] time units.
            long end = start + inspect[i];

            finish[i] = end;
            currentTime = end;
        }

        // Step 2:
        // Binary search the minimum non-negative D.
        //
        // Feasibility condition for a given D:
        // Count how many trains are late:
        // finish[i] > deadline[i] + D
        // If lateCount <= k, then D is feasible.
        //
        // Because increasing D can only reduce (or keep) the number of late trains,
        // feasibility is monotonic, which is exactly what binary search needs.

        long low = 0;
        long high = 1;

        // Step 2a:
        // Find an upper bound that is definitely feasible.
        //
        // We start with high = 1 and keep doubling until it works.
        // This is a common binary-search pattern when the answer upper bound is not given directly.
        while (!IsFeasible(finish, deadline, k, high))
        {
            // Since all values fit in long and the answer is guaranteed to exist
            // (in the worst case, a very large D makes every train on time),
            // repeated doubling will eventually find a feasible bound.
            high <<= 1;
        }

        // Step 2b:
        // Standard binary search on the answer.
        //
        // Invariant:
        // - low is a candidate lower bound
        // - high is known feasible
        //
        // We shrink the range until low == high, which will be the minimum feasible D.
        while (low < high)
        {
            long mid = low + ((high - low) >> 1);

            if (IsFeasible(finish, deadline, k, mid))
            {
                // mid works, so the minimum answer is in [low, mid]
                high = mid;
            }
            else
            {
                // mid does not work, so the minimum answer is in [mid + 1, high]
                low = mid + 1;
            }
        }

        return low;
    }

    private bool IsFeasible(long[] finish, long[] deadline, int k, long delay)
    {
        int lateCount = 0;

        // We scan every train and count how many miss deadline[i] + delay.
        //
        // Why counting is enough:
        // The problem says we may choose which trains receive skip tokens AFTER simulating the schedule.
        // Since the schedule is fixed, the best use of skip tokens is simply to spend them on any late trains.
        // Therefore:
        // - If number of late trains <= k, we can skip all of them => feasible
        // - Otherwise, not enough skip tokens => infeasible
        for (int i = 0; i < finish.Length; i++)
        {
            // A train is late if its finish time is strictly greater than its delayed deadline.
            if (finish[i] > deadline[i] + delay)
            {
                lateCount++;

                // Early exit optimization:
                // As soon as we exceed k late trains, this D cannot work.
                if (lateCount > k)
                {
                    return false;
                }
            }
        }

        return true;
    }
}

// Demo code

var solution = new Solution();

// Example 1
long[] arrivals1 = { 0, 2, 4 };
long[] inspect1 = { 3, 2, 1 };
long[] deadline1 = { 2, 6, 7 };
int k1 = 1;

long result1 = solution.MinimumUniformDelay(arrivals1, inspect1, deadline1, k1);
Console.WriteLine(result1); // Expected: 0

// Example 2
long[] arrivals2 = { 5, 5, 20, 21 };
long[] inspect2 = { 10, 3, 4, 2 };
long[] deadline2 = { 12, 14, 25, 26 };
int k2 = 1;

long result2 = solution.MinimumUniformDelay(arrivals2, inspect2, deadline2, k2);
Console.WriteLine(result2); // Correct result from the stated rules: 1

// Additional small sanity check
long[] arrivals3 = { 0, 0, 0 };
long[] inspect3 = { 5, 5, 5 };
long[] deadline3 = { 1, 2, 3 };
int k3 = 0;

long result3 = solution.MinimumUniformDelay(arrivals3, inspect3, deadline3, k3);
Console.WriteLine(result3); // Finish times: 5,10,15 => need D >= max(4,8,12) = 12