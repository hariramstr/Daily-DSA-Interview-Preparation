/*
Title: Minimum Router Radius for Riverside Cafes
Difficulty: Medium
Topic: Binary Search

Problem Description:
A city has opened a line of cafes along a riverside walkway. The walkway is modeled as a 1-dimensional number line.
You are given an integer array cafes, where cafes[i] is the position of the i-th cafe, and an integer array routers,
where routers[j] is the position of a Wi-Fi router already installed somewhere on the same line.

A router with signal radius r covers every cafe whose distance from that router is at most r.

Your task is to return the minimum integer radius r such that every cafe is covered by at least one router.

The arrays are not guaranteed to be sorted. Positions may be negative, and multiple cafes or routers may share the same position.
You should design an algorithm that is efficient for large inputs. A brute-force comparison of every cafe with every router
will be too slow.

A common approach is to sort the router positions and, for each cafe, use binary search to find the closest router on the left
or right. The answer is the maximum of these nearest-router distances across all cafes.

Constraints:
- 1 <= cafes.length, routers.length <= 2 * 10^5
- -10^9 <= cafes[i], routers[j] <= 10^9
- The answer fits in a 32-bit signed integer

Example 1:
Input: cafes = [1, 5, 9], routers = [2, 8]
Output: 3
Explanation:
- Cafe 1 is 1 unit from router 2
- Cafe 5 is 3 units from the nearest router (2 or 8)
- Cafe 9 is 1 unit from router 8
So the smallest radius that covers all cafes is 3.

Example 2:
Input: cafes = [-4, 0, 7, 15], routers = [-2, 10]
Output: 5
Explanation:
Distances to the nearest router are:
- Cafe -4 -> 2
- Cafe 0  -> 2
- Cafe 7  -> 3
- Cafe 15 -> 5
Therefore, the minimum required radius is 5.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting routers takes O(m log m), where m = routers.Length
    - For each cafe, we perform one binary search on the sorted routers array, which takes O(log m)
    - If there are n cafes, total searching cost is O(n log m)
    - Overall: O(m log m + n log m)

    Space Complexity:
    - O(1) extra space beyond the sorting implementation details
    - We sort the routers array in place
    */
    public int FindMinimumRouterRadius(int[] cafes, int[] routers)
    {
        // Step 1:
        // Sort the router positions.
        //
        // Why do we do this?
        // Binary search only works on sorted data.
        // Once routers are sorted, for any cafe position we can quickly find:
        // - the first router that is not smaller than the cafe (router on the right or exactly at the cafe)
        // - the router just before that one (router on the left)
        //
        // These two routers are the only candidates that can be the nearest router.
        // We never need to check every router.
        Array.Sort(routers);

        // This variable will store the final answer.
        //
        // Meaning:
        // For each cafe, we compute the distance to its nearest router.
        // The required radius must be large enough to cover the "worst" cafe,
        // meaning the cafe that is farthest from its nearest router.
        //
        // So the answer is the maximum nearest-router distance among all cafes.
        int requiredRadius = 0;

        // Step 2:
        // Process each cafe one by one.
        //
        // For every cafe:
        // 1. Find where it would be inserted in the sorted routers array
        // 2. Check the nearest router on the right
        // 3. Check the nearest router on the left
        // 4. Take the smaller of those two distances
        // 5. Update the global answer with the maximum such distance
        foreach (int cafe in cafes)
        {
            // Step 2a:
            // Use binary search to find the insertion index.
            //
            // Array.BinarySearch behavior:
            // - If the value exists, it returns its index (>= 0)
            // - If the value does not exist, it returns a negative number
            //   that encodes the insertion position using bitwise complement (~)
            //
            // The insertion position is the index where this cafe would be inserted
            // to keep the routers array sorted.
            int index = Array.BinarySearch(routers, cafe);

            // If the cafe position exactly matches a router position,
            // then the nearest distance is 0 because that cafe is already at a router.
            //
            // In that case, this cafe does not increase the required radius,
            // so we can continue to the next cafe immediately.
            if (index >= 0)
            {
                continue;
            }

            // Convert the negative result into the insertion index.
            //
            // Example:
            // If BinarySearch returns -3, then ~(-3) = 2
            // meaning the cafe should be inserted at index 2.
            index = ~index;

            // We will compute the distance to the nearest router.
            //
            // Start with a very large value so that taking minimums works correctly.
            int nearestDistance = int.MaxValue;

            // Step 2b:
            // Check the router on the right side, if it exists.
            //
            // The insertion index points to the first router that is >= cafe.
            // That router is the nearest candidate on the right.
            if (index < routers.Length)
            {
                // Use long during subtraction to be extra safe with intermediate arithmetic,
                // even though the final answer fits in int.
                long rightDistance = Math.Abs((long)routers[index] - cafe);

                // Update nearestDistance if this right router is closer.
                if (rightDistance < nearestDistance)
                {
                    nearestDistance = (int)rightDistance;
                }
            }

            // Step 2c:
            // Check the router on the left side, if it exists.
            //
            // The router just before the insertion index is the largest router < cafe.
            // That router is the nearest candidate on the left.
            if (index - 1 >= 0)
            {
                long leftDistance = Math.Abs((long)cafe - routers[index - 1]);

                if (leftDistance < nearestDistance)
                {
                    nearestDistance = (int)leftDistance;
                }
            }

            // Step 2d:
            // Update the overall required radius.
            //
            // Why maximum?
            // Suppose one cafe needs radius 1, another needs radius 3, another needs radius 2.
            // To cover ALL cafes, the radius must be at least 3.
            // So we keep the maximum nearest-router distance seen so far.
            if (nearestDistance > requiredRadius)
            {
                requiredRadius = nearestDistance;
            }
        }

        // Step 3:
        // Return the smallest radius that covers every cafe.
        return requiredRadius;
    }
}

// Demo code:
// Create sample inputs, call the solution, and print the results.

var solution = new Solution();

// Example 1:
// cafes = [1, 5, 9], routers = [2, 8]
// Expected output: 3
int[] cafes1 = { 1, 5, 9 };
int[] routers1 = { 2, 8 };
int result1 = solution.FindMinimumRouterRadius(cafes1, routers1);
Console.WriteLine(result1);

// Example 2:
// cafes = [-4, 0, 7, 15], routers = [-2, 10]
// Expected output: 5
int[] cafes2 = { -4, 0, 7, 15 };
int[] routers2 = { -2, 10 };
int result2 = solution.FindMinimumRouterRadius(cafes2, routers2);
Console.WriteLine(result2);