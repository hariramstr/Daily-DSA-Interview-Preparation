/*
Title: Minimum Daylight Buffer for Mountain Hike Segments
Difficulty: Medium
Topic: Binary Search

Problem Description:
You are planning a multi-day mountain hike along a fixed trail. The trail is divided into n consecutive segments, and segment i requires segments[i] hours to complete. Hikers must walk the segments in order and cannot split a segment across two days. Each day has the same amount of usable daylight, denoted by D hours. If the next segment does not fit in the remaining daylight for the current day, the hiker must stop for the day and continue from that segment the next morning.

Given an array segments and an integer maxDays, return the minimum integer value D such that the entire trail can be completed in at most maxDays days.

This is a decision-search problem: for any candidate daylight value D, it is possible to simulate how many days are needed if each day has exactly D hours. Your task is to find the smallest feasible D.

Constraints:
- 1 <= n <= 100000
- 1 <= segments[i] <= 1000000000
- 1 <= maxDays <= n
- The answer fits in a 64-bit signed integer.

Example 1:
Input: segments = [7, 2, 5, 10, 8], maxDays = 2
Output: 18

Example 2:
Input: segments = [3, 6, 2, 4, 7], maxDays = 3
Correct Output: 9

Important note about Example 2:
The narrative in the prompt contains a contradiction while discussing D = 8 and D = 11.
If we simulate correctly:
- D = 8  -> needs 4 days
- D = 9  -> can be done in 3 days as [3,6], [2,4], [7]
Therefore the minimum feasible answer is 9.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - O(n * log(S)), where:
      n = number of segments
      S = search range of possible daylight values, from max(segments) to sum(segments)
    - For each binary search guess, we scan the array once to count required days.

    Space Complexity:
    - O(1) extra space
    - We only use a few variables; no additional data structures proportional to input size.
    */
    public long MinimumDaylightBuffer(int[] segments, int maxDays)
    {
        // We will binary search the answer.
        //
        // Why binary search works:
        // - Suppose a daylight value D is enough to finish within maxDays.
        // - Then any larger value than D is also enough, because having more daylight per day
        //   can never make the schedule worse.
        // - This creates a monotonic true/false pattern:
        //     too small -> false
        //     large enough -> true
        // - Binary search is the standard tool for finding the smallest value where a monotonic
        //   condition becomes true.

        // The smallest possible daylight value must be at least the largest single segment.
        // Reason:
        // - A segment cannot be split across days.
        // - So if one segment takes 10 hours, then D must be at least 10.
        long left = 0;

        // The largest possible daylight value we would ever need is the sum of all segments.
        // Reason:
        // - If D equals the total sum, we can finish everything in one day.
        // - That is always feasible when maxDays >= 1, which it is by the constraints.
        long right = 0;

        // We compute both:
        // - left = max segment
        // - right = total sum
        //
        // We use long because:
        // - Each segment can be up to 1,000,000,000
        // - There can be up to 100,000 segments
        // - The total can exceed int range
        foreach (int segment in segments)
        {
            if (segment > left)
            {
                left = segment;
            }

            right += segment;
        }

        // This variable will store the best feasible answer found so far.
        // We initialize it to right because right is always feasible.
        long answer = right;

        // Standard binary search on the answer space [left, right].
        while (left <= right)
        {
            // Compute the middle carefully.
            // Using left + (right - left) / 2 avoids overflow better than (left + right) / 2.
            long mid = left + (right - left) / 2;

            // Check whether this candidate daylight value is enough.
            if (CanFinishWithinDays(segments, maxDays, mid))
            {
                // If mid works, it is a valid answer.
                // But we want the MINIMUM valid answer, so we record it
                // and continue searching on the left half for a smaller feasible value.
                answer = mid;
                right = mid - 1;
            }
            else
            {
                // If mid does not work, then every value smaller than mid also does not work
                // because smaller daylight gives us even less capacity per day.
                // So we must search the right half.
                left = mid + 1;
            }
        }

        return answer;
    }

    private bool CanFinishWithinDays(int[] segments, int maxDays, long daylight)
    {
        // This method simulates the hiking process for a fixed daylight value.
        //
        // Goal:
        // - Determine whether all segments can be completed in at most maxDays days.
        //
        // Greedy strategy:
        // - Put as many consecutive segments as possible into the current day.
        // - When the next segment does not fit, start a new day.
        //
        // Why this greedy simulation is correct:
        // - The order of segments is fixed.
        // - We are not allowed to split a segment.
        // - Therefore, for a fixed daylight value, the best way to minimize the number of days
        //   is always to keep adding segments to the current day until the next one would exceed
        //   the daylight limit.
        //
        // This gives the minimum number of days needed for this daylight value.

        // We start on day 1 because if there is at least one segment, we need at least one day.
        int daysUsed = 1;

        // currentDayHours tracks how many hours of hiking are already assigned to the current day.
        long currentDayHours = 0;

        foreach (int segment in segments)
        {
            // If adding this segment still fits within today's daylight,
            // we keep it on the current day.
            if (currentDayHours + segment <= daylight)
            {
                currentDayHours += segment;
            }
            else
            {
                // Otherwise, this segment does not fit today.
                // So we must start a new day and place this segment there.
                daysUsed++;
                currentDayHours = segment;

                // Small optimization:
                // If we already exceeded maxDays, we can stop early.
                // There is no need to continue simulating because the answer is already "not feasible".
                if (daysUsed > maxDays)
                {
                    return false;
                }
            }
        }

        // If we finished processing all segments without exceeding maxDays,
        // then this daylight value is feasible.
        return true;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] segments1 = { 7, 2, 5, 10, 8 };
int maxDays1 = 2;
long result1 = solution.MinimumDaylightBuffer(segments1, maxDays1);
Console.WriteLine(result1); // Expected: 18

// Example 2
int[] segments2 = { 3, 6, 2, 4, 7 };
int maxDays2 = 3;
long result2 = solution.MinimumDaylightBuffer(segments2, maxDays2);
Console.WriteLine(result2); // Expected: 9

// Additional quick checks
int[] segments3 = { 1, 2, 3, 4, 5 };
int maxDays3 = 5;
long result3 = solution.MinimumDaylightBuffer(segments3, maxDays3);
Console.WriteLine(result3); // Expected: 5

int[] segments4 = { 1, 2, 3, 4, 5 };
int maxDays4 = 1;
long result4 = solution.MinimumDaylightBuffer(segments4, maxDays4);
Console.WriteLine(result4); // Expected: 15