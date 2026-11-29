/*
Title: Longest Sensor Window With Required Alert Diversity
Difficulty: Hard
Topic: Sliding Window

Problem Description:
You are given an array alerts of length n, where alerts[i] is the alert type produced by a monitoring system at time i.
You are also given an integer array need of length m, where each need[j] = [type, minCount] means that any valid window
must contain alert type type at least minCount times. In addition, you are given an integer maxDistinct, meaning the
window may contain at most maxDistinct distinct alert types in total, including both required and non-required types.

Your task is to return the length of the longest contiguous subarray of alerts that satisfies both conditions:
1. For every pair [type, minCount] in need, the window contains that type at least minCount times.
2. The number of distinct alert types inside the window is at most maxDistinct.

If no valid window exists, return 0.

This problem is designed for large log streams, so an efficient solution is required. A brute-force check of all
subarrays will time out. Be careful: a window can contain extra occurrences of required types, and it may also contain
unrelated types as long as the distinct-type limit is not exceeded. The challenge is to expand and shrink the window
while simultaneously tracking requirement satisfaction and distinct-count feasibility.

Constraints:
- 1 <= n <= 200000
- 1 <= alerts[i] <= 10^9
- 1 <= need.length <= 100000
- 1 <= type <= 10^9
- 1 <= minCount <= n
- All type values in need are unique
- 1 <= maxDistinct <= 100000

Examples:
1) alerts = [4,1,2,1,3,2,1,4,3,2], need = [[1,2],[2,2],[3,1]], maxDistinct = 4
   Output: 8

2) alerts = [7,5,7,8,5,9,7,5], need = [[7,2],[5,2],[8,1]], maxDistinct = 3
   Output: 5
*/

using System;
using System.Collections.Generic;

public class Solution
{
    /*
    Time Complexity:
    O(n + m), where:
    - n = alerts.Length
    - m = need.Length

    Why:
    - We build the requirement map in O(m).
    - The right pointer moves from left to right across the array once.
    - The left pointer also moves from left to right at most once total.
    - Every alert enters the window once and leaves the window once.

    Space Complexity:
    O(m + d), where:
    - m is the number of required alert types
    - d is the number of distinct alert types currently tracked in the window
    In the worst case, d can be O(n), but practically it is bounded by the number of distinct values encountered.
    */
    public int LongestSensorWindow(int[] alerts, int[][] need, int maxDistinct)
    {
        // If there are fewer allowed distinct types than the number of required types,
        // then it is impossible to ever satisfy the requirements.
        // Example:
        // need requires 3 different types, but maxDistinct is only 2.
        // No window can contain all required types while also staying within the distinct limit.
        if (maxDistinct < need.Length)
        {
            return 0;
        }

        // This dictionary stores the minimum required count for each required alert type.
        // Key   = alert type
        // Value = minimum count that must appear in a valid window
        var requiredMin = new Dictionary<int, int>(need.Length);

        // Build the requirement map from the input.
        for (int i = 0; i < need.Length; i++)
        {
            requiredMin[need[i][0]] = need[i][1];
        }

        // This dictionary stores the current frequency of each alert type inside the sliding window.
        // We need this for two reasons:
        // 1. To know how many distinct types are currently in the window
        // 2. To know whether required types have reached their minimum counts
        var windowCount = new Dictionary<int, int>();

        // Total number of distinct alert types currently in the window.
        int distinctInWindow = 0;

        // Number of required types whose minimum count is currently satisfied.
        // If this equals need.Length, then all requirements are satisfied.
        int satisfiedRequiredTypes = 0;

        // Left boundary of the sliding window.
        int left = 0;

        // Best answer found so far.
        int best = 0;

        // Expand the window by moving the right boundary one step at a time.
        for (int right = 0; right < alerts.Length; right++)
        {
            int addedType = alerts[right];

            // STEP 1: Add alerts[right] into the window frequency map.
            // If this type was not previously in the window, the distinct count increases.
            if (!windowCount.TryGetValue(addedType, out int currentAddedCount))
            {
                windowCount[addedType] = 1;
                distinctInWindow++;
                currentAddedCount = 1;
            }
            else
            {
                currentAddedCount++;
                windowCount[addedType] = currentAddedCount;
            }

            // STEP 2: If the added type is one of the required types,
            // check whether this addition causes that requirement to become satisfied.
            //
            // Important detail:
            // We only increase satisfiedRequiredTypes at the exact moment when
            // the count reaches the required minimum.
            //
            // Example:
            // requiredMin[1] = 2
            // count of 1 goes from 1 -> 2   => requirement becomes satisfied now
            // count of 1 goes from 2 -> 3   => still satisfied, but do NOT increment again
            if (requiredMin.TryGetValue(addedType, out int neededCountForAddedType))
            {
                if (currentAddedCount == neededCountForAddedType)
                {
                    satisfiedRequiredTypes++;
                }
            }

            // STEP 3: If the window has too many distinct types, it is invalid.
            // We must shrink it from the left until the distinct count is back within the limit.
            //
            // This loop only handles the "at most maxDistinct distinct types" condition.
            // After this loop finishes, the window is guaranteed to satisfy the distinct-type constraint.
            while (distinctInWindow > maxDistinct)
            {
                int removedType = alerts[left];
                int countBeforeRemoval = windowCount[removedType];

                // Before actually removing one occurrence, if this type is required,
                // we need to check whether removing it will break a previously satisfied requirement.
                //
                // Example:
                // requiredMin[2] = 2
                // current count of 2 is exactly 2
                // removing one makes it 1, so the requirement becomes unsatisfied
                // and we must decrement satisfiedRequiredTypes.
                if (requiredMin.TryGetValue(removedType, out int neededCountForRemovedType))
                {
                    if (countBeforeRemoval == neededCountForRemovedType)
                    {
                        satisfiedRequiredTypes--;
                    }
                }

                // Now remove one occurrence from the window.
                if (countBeforeRemoval == 1)
                {
                    // This type disappears completely from the window,
                    // so the number of distinct types decreases by one.
                    windowCount.Remove(removedType);
                    distinctInWindow--;
                }
                else
                {
                    windowCount[removedType] = countBeforeRemoval - 1;
                }

                // Move the left boundary rightward because we have removed alerts[left].
                left++;
            }

            // STEP 4: At this point, the window satisfies the distinct-type limit.
            // Now check whether it also satisfies all required minimum counts.
            //
            // If yes, then the current window is fully valid.
            // Since right is fixed here and left is the smallest index after restoring
            // the distinct constraint, this is a valid candidate window.
            if (satisfiedRequiredTypes == need.Length)
            {
                int currentLength = right - left + 1;
                if (currentLength > best)
                {
                    best = currentLength;
                }
            }
        }

        // If no valid window was ever found, best remains 0.
        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] alerts1 = { 4, 1, 2, 1, 3, 2, 1, 4, 3, 2 };
int[][] need1 =
{
    new[] { 1, 2 },
    new[] { 2, 2 },
    new[] { 3, 1 }
};
int maxDistinct1 = 4;
int result1 = solution.LongestSensorWindow(alerts1, need1, maxDistinct1);
Console.WriteLine(result1); // Expected: 8

// Example 2
int[] alerts2 = { 7, 5, 7, 8, 5, 9, 7, 5 };
int[][] need2 =
{
    new[] { 7, 2 },
    new[] { 5, 2 },
    new[] { 8, 1 }
};
int maxDistinct2 = 3;
int result2 = solution.LongestSensorWindow(alerts2, need2, maxDistinct2);
Console.WriteLine(result2); // Expected: 5