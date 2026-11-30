/*
Title: Minimum Platform Width for Passing Robots

Problem Description:
A warehouse has robots moving along a straight corridor. The positions of the robots on the corridor are given in a sorted integer array positions, where positions[i] is the location of the i-th robot. You want to place a temporary maintenance platform somewhere on the corridor so that at least k robots can stand on it at the same time. The platform is a continuous segment, and a robot can stand on it if its position lies inside the segment, including the endpoints.

Return the minimum possible width of such a platform so that there exists some segment covering at least k robots. The width of a segment from x to y is y - x. If k is 1, the answer is 0 because a platform of zero width can cover a single robot.

This problem should be solved efficiently for large inputs. A common interview approach is to use two pointers or a sliding window over the sorted positions. For every possible right endpoint, adjust the left endpoint to maintain a window containing exactly or at least k robots, then minimize the covered distance.

Constraints:
- 1 <= positions.length <= 200000
- -10^9 <= positions[i] <= 10^9
- positions is sorted in nondecreasing order
- 1 <= k <= positions.length

Example 1:
Input: positions = [1, 3, 4, 9, 10], k = 3
Output: 3
Explanation: Cover robots at positions [1, 3, 4] with segment [1, 4]. Its width is 4 - 1 = 3. Any other segment covering 3 robots has width at least 3.

Example 2:
Input: positions = [-5, -2, 0, 7, 8, 12], k = 2
Output: 1
Explanation: The best choice is to cover robots at positions [7, 8] using segment [7, 8], which has width 1. No width 0 segment can cover 2 distinct robot positions.
*/

using System;

public class Solution
{
    /*
        Time Complexity: O(n)
        Space Complexity: O(1)

        Why O(n)?
        - We scan the sorted array once.
        - For each possible window of exactly k robots, we compute its width in O(1).
        - There are n - k + 1 such windows.

        Key idea:
        - Because the positions array is already sorted, the minimum-width segment that covers
          at least k robots will always correspond to some consecutive group of k robots.
        - If a segment covers more than k robots, we can always shrink it down to still cover
          exactly k robots, and that cannot increase the width.
        - So we only need to check every consecutive block of k robots:
              positions[i], positions[i+1], ..., positions[i+k-1]
          The width needed for that block is:
              positions[i+k-1] - positions[i]
        - The answer is the minimum of those widths.
    */
    public int MinimumPlatformWidth(int[] positions, int k)
    {
        // If we only need to cover one robot, a zero-width platform is enough.
        // We can place the platform exactly at that robot's position.
        if (k == 1)
        {
            return 0;
        }

        // We initialize the answer to the largest possible integer value so that
        // any real candidate width we compute will be smaller.
        int minWidth = int.MaxValue;

        // We use a sliding window of size exactly k over the sorted positions array.
        //
        // Why exactly k?
        // - The problem asks for "at least k" robots.
        // - But among all segments covering at least k robots, an optimal one can be reduced
        //   to cover exactly k robots without becoming wider.
        // - Therefore, checking exactly k consecutive robots is sufficient.
        //
        // Window boundaries:
        // - left = start index of the current group
        // - right = left + k - 1 = end index of the current group
        //
        // We iterate left from 0 up to the last valid starting index.
        for (int left = 0; left + k - 1 < positions.Length; left++)
        {
            // Compute the right boundary of the current window of k robots.
            int right = left + k - 1;

            // Since positions is sorted, the smallest segment that covers all robots
            // from index left to index right is simply:
            // [positions[left], positions[right]]
            //
            // Its width is the difference between the farthest right and farthest left positions.
            int currentWidth = positions[right] - positions[left];

            // If this window gives a smaller width than anything we have seen before,
            // update the answer.
            if (currentWidth < minWidth)
            {
                minWidth = currentWidth;
            }
        }

        // After checking all possible consecutive groups of k robots,
        // minWidth stores the smallest platform width that can cover at least k robots.
        return minWidth;
    }
}

// Demo code
var solution = new Solution();

// Example 1:
// positions = [1, 3, 4, 9, 10], k = 3
// Consecutive groups of 3:
// [1, 3, 4]  -> width = 4 - 1 = 3
// [3, 4, 9]  -> width = 9 - 3 = 6
// [4, 9, 10] -> width = 10 - 4 = 6
// Minimum = 3
int[] positions1 = { 1, 3, 4, 9, 10 };
int k1 = 3;
int result1 = solution.MinimumPlatformWidth(positions1, k1);
Console.WriteLine(result1); // Expected: 3

// Example 2:
// positions = [-5, -2, 0, 7, 8, 12], k = 2
// Consecutive groups of 2:
// [-5, -2] -> width = 3
// [-2, 0]  -> width = 2
// [0, 7]   -> width = 7
// [7, 8]   -> width = 1
// [8, 12]  -> width = 4
// Minimum = 1
int[] positions2 = { -5, -2, 0, 7, 8, 12 };
int k2 = 2;
int result2 = solution.MinimumPlatformWidth(positions2, k2);
Console.WriteLine(result2); // Expected: 1

// Additional quick check:
// If k = 1, answer must be 0.
int[] positions3 = { 100, 200, 300 };
int k3 = 1;
int result3 = solution.MinimumPlatformWidth(positions3, k3);
Console.WriteLine(result3); // Expected: 0