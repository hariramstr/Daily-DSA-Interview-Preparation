/*
Title: Minimum Lane Changes to Follow Toll Segments

Problem Description:
You are driving on a highway with exactly 3 lanes, numbered 1 through 3. The highway is divided into n consecutive segments. For each segment i, you are given an integer tolls[i] in the range [0, 3]. A value of 0 means that segment has no toll restriction and can be driven through in any lane. A value of 1, 2, or 3 means that on segment i, only that lane is toll-enabled for your route; if you are in any other lane when entering that segment, you must change lanes before driving through it.

You start before segment 0 in lane 2. Moving forward to the next segment does not cost anything. However, each lane change costs 1, and you may change from any lane to any other lane at the boundary between segments. Your goal is to reach the end of the highway after segment n - 1 using the minimum possible number of lane changes.

Return the minimum number of lane changes required.

This is an array problem focused on dynamic state transitions over the segments. A greedy choice may fail because a lane that works now may force extra switches later.

Constraints:
- 1 <= n <= 200000
- tolls[i] is an integer in [0, 3]
- You start in lane 2 before the first segment

Example 1:
Input: tolls = [0,1,2,0,3]
Output: 2

Example 2:
Input: tolls = [2,0,2,2,0]
Output: 0
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    Space Complexity: O(1)

    Idea:
    We use dynamic programming with only 3 states, one for each lane.

    dp[1], dp[2], dp[3] conceptually mean:
    "After processing the current segment, what is the minimum number of lane changes
    needed if we finish this segment in lane 1 / lane 2 / lane 3?"

    Because there are only 3 lanes, we do not need a full DP table of size n x 3.
    We can keep only the current best values and update them segment by segment.

    Important observation:
    - If tolls[i] == 0, every lane is allowed on this segment.
    - If tolls[i] == k, then only lane k is allowed on this segment.
      So after processing this segment, all other lanes are impossible.

    Transition:
    For each segment, for each lane that is allowed on this segment:
    - We can stay in the same lane with no extra cost.
    - Or we can come from either of the other two lanes with +1 lane change.

    Since there are only 3 lanes, we can compute this directly in constant time.
    */
    public int MinLaneChanges(int[] tolls)
    {
        const int INF = 1_000_000_000;

        // We are before segment 0.
        // Starting lane is lane 2, so:
        // - Cost to be in lane 2 initially is 0
        // - Cost to be in lane 1 or lane 3 initially would require one immediate lane change
        //   before entering the first segment, so those costs are 1.
        //
        // We use variables instead of an array to keep the solution very explicit and constant-space.
        int dp1 = 1;
        int dp2 = 0;
        int dp3 = 1;

        // Process each segment from left to right.
        // At each step, we compute the new minimum costs after driving through this segment.
        foreach (int requiredLane in tolls)
        {
            // These will store the updated costs for this segment.
            // Start by assuming each lane is impossible until proven otherwise.
            int next1 = INF;
            int next2 = INF;
            int next3 = INF;

            // -----------------------------
            // Try to finish this segment in lane 1
            // -----------------------------
            // This is only possible if:
            // - the segment has no restriction (requiredLane == 0), or
            // - the segment specifically requires lane 1.
            //
            // If lane 1 is allowed, then the best way to end in lane 1 is:
            // - stay in lane 1 from previous state: dp1
            // - switch from lane 2 to lane 1: dp2 + 1
            // - switch from lane 3 to lane 1: dp3 + 1
            //
            // We take the minimum of these three possibilities.
            if (requiredLane == 0 || requiredLane == 1)
            {
                next1 = Math.Min(dp1, Math.Min(dp2 + 1, dp3 + 1));
            }

            // -----------------------------
            // Try to finish this segment in lane 2
            // -----------------------------
            // Same logic as above, but for lane 2.
            if (requiredLane == 0 || requiredLane == 2)
            {
                next2 = Math.Min(dp2, Math.Min(dp1 + 1, dp3 + 1));
            }

            // -----------------------------
            // Try to finish this segment in lane 3
            // -----------------------------
            // Same logic as above, but for lane 3.
            if (requiredLane == 0 || requiredLane == 3)
            {
                next3 = Math.Min(dp3, Math.Min(dp1 + 1, dp2 + 1));
            }

            // Move the DP window forward.
            // After this assignment, dp1/dp2/dp3 represent the minimum costs
            // after processing the current segment.
            dp1 = next1;
            dp2 = next2;
            dp3 = next3;
        }

        // At the end of the highway, we do not care which lane we are in.
        // We only need the minimum cost among the 3 possible ending lanes.
        return Math.Min(dp1, Math.Min(dp2, dp3));
    }
}

// Demo code
var solution = new Solution();

// Example 1
int[] tolls1 = { 0, 1, 2, 0, 3 };
int result1 = solution.MinLaneChanges(tolls1);
Console.WriteLine($"Input: [{string.Join(",", tolls1)}]");
Console.WriteLine($"Minimum lane changes: {result1}");
Console.WriteLine("Expected: 2");
Console.WriteLine();

// Example 2
int[] tolls2 = { 2, 0, 2, 2, 0 };
int result2 = solution.MinLaneChanges(tolls2);
Console.WriteLine($"Input: [{string.Join(",", tolls2)}]");
Console.WriteLine($"Minimum lane changes: {result2}");
Console.WriteLine("Expected: 0");
Console.WriteLine();

// Additional demo cases for learning
int[] tolls3 = { 0 };
int result3 = solution.MinLaneChanges(tolls3);
Console.WriteLine($"Input: [{string.Join(",", tolls3)}]");
Console.WriteLine($"Minimum lane changes: {result3}");
Console.WriteLine("Expected: 0");
Console.WriteLine();

int[] tolls4 = { 1 };
int result4 = solution.MinLaneChanges(tolls4);
Console.WriteLine($"Input: [{string.Join(",", tolls4)}]");
Console.WriteLine($"Minimum lane changes: {result4}");
Console.WriteLine("Expected: 1");
Console.WriteLine();

int[] tolls5 = { 3, 3, 3 };
int result5 = solution.MinLaneChanges(tolls5);
Console.WriteLine($"Input: [{string.Join(",", tolls5)}]");
Console.WriteLine($"Minimum lane changes: {result5}");
Console.WriteLine("Expected: 1");