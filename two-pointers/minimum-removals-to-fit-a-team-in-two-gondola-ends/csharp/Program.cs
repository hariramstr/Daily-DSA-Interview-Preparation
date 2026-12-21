/*
Title: Minimum Removals to Fit a Team in Two Gondola Ends

Problem Description:
A mountain resort uses a long gondola cabin with seats only at the two ends. For safety,
the difference between the heaviest and lightest rider remaining in the cabin cannot exceed
a given limit.

You are given an array weights where weights[i] is the weight of the i-th employee.
Before boarding, the resort may ask some employees to skip the ride. After removing any
number of employees, the remaining employees can be arranged in any order, but all of them
must ride together in one cabin.

Your task is to return the minimum number of employees that must be removed so that among
the remaining group, the difference between the maximum and minimum weight is at most limit.

Equivalent view:
- Find the largest subset of employees whose weights all lie within a range of size limit.
- If that largest valid subset has size K, and there are N employees total,
  then the answer is N - K.

Efficient idea:
- Sort the weights.
- Use two pointers to maintain the longest contiguous sorted window where
  weights[right] - weights[left] <= limit.
- Because the array is sorted, every value between left and right is automatically
  between the minimum and maximum of that window.

Example 1:
weights = [72, 81, 75, 90, 77], limit = 8
Sorted: [72, 75, 77, 81, 90]
Best valid window: [72, 75, 77, 81] because 81 - 72 = 9 is NOT valid, so actually
the best valid windows of size 3 include [72, 75, 77] and [75, 77, 81].
Thus maximum keep = 3, answer = 5 - 3 = 2.

Example 2:
weights = [60, 62, 63, 64, 68, 69], limit = 4
Sorted: [60, 62, 63, 64, 68, 69]
Best valid window: [60, 62, 63, 64], because 64 - 60 = 4 is valid.
Maximum keep = 4, answer = 6 - 4 = 2.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Sorting takes O(n log n)
    - The two-pointer scan takes O(n), because each pointer only moves forward
    - Total: O(n log n)

    Space Complexity:
    - If we sort the input array in place, the extra algorithmic space is O(1)
      (ignoring implementation details of the sorting routine)
    */
    public int MinimumRemovals(int[] weights, int limit)
    {
        // Step 1:
        // Handle the smallest possible input safely.
        // If there are 0 or 1 employees, no removals are needed because:
        // - An empty group is trivially valid
        // - A single employee has max - min = 0, which is always <= limit
        if (weights == null || weights.Length <= 1)
        {
            return 0;
        }

        // Step 2:
        // Sort the weights.
        //
        // Why sorting is necessary:
        // The condition we care about is:
        //     max weight - min weight <= limit
        //
        // In an unsorted array, it is hard to track the min and max of many possible subsets efficiently.
        // But after sorting:
        // - The smallest value in a window is at the left end
        // - The largest value in a window is at the right end
        // - Every value inside the window automatically lies between them
        //
        // This means a contiguous segment in the sorted array represents a valid subset
        // exactly when:
        //     weights[right] - weights[left] <= limit
        Array.Sort(weights);

        // Step 3:
        // Prepare the sliding window / two-pointer variables.
        //
        // left:
        //   The start index of the current candidate window.
        //
        // right:
        //   The end index of the current candidate window.
        //
        // maxKeep:
        //   The size of the largest valid window found so far.
        //
        // We will expand right one step at a time.
        // Whenever the window becomes invalid, we move left forward until it becomes valid again.
        int left = 0;
        int maxKeep = 1;

        // Step 4:
        // Iterate right from the beginning to the end of the sorted array.
        //
        // At each step, we are trying to include weights[right] in the current group.
        for (int right = 0; right < weights.Length; right++)
        {
            // Step 4a:
            // Check whether the current window [left..right] is valid.
            //
            // Because the array is sorted:
            // - weights[left] is the minimum in the window
            // - weights[right] is the maximum in the window
            //
            // If their difference is greater than limit, then this window is not allowed.
            //
            // We use a while loop, not an if statement, because moving left once may not be enough.
            // We may need to move left multiple times until the window becomes valid again.
            while (weights[right] - weights[left] > limit)
            {
                // Step 4b:
                // Shrink the window from the left.
                //
                // Why this is correct:
                // If the current min and max differ by too much, then the lightest person
                // at index left cannot stay in this window together with weights[right].
                // Since right is fixed for the moment, the only way to restore validity
                // is to move left forward.
                left++;
            }

            // Step 4c:
            // Now the window [left..right] is guaranteed to be valid.
            //
            // Compute its size:
            // number of elements from left to right inclusive = right - left + 1
            int currentWindowSize = right - left + 1;

            // Step 4d:
            // Update the best answer seen so far.
            //
            // We want the largest valid group we can keep,
            // because minimum removals = total employees - maximum keep.
            if (currentWindowSize > maxKeep)
            {
                maxKeep = currentWindowSize;
            }
        }

        // Step 5:
        // Convert "largest valid group size" into "minimum removals".
        //
        // If we can keep maxKeep employees together safely,
        // then everyone else must be removed.
        return weights.Length - maxKeep;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] weights1 = { 72, 81, 75, 90, 77 };
int limit1 = 8;
int result1 = solution.MinimumRemovals((int[])weights1.Clone(), limit1);
Console.WriteLine($"Example 1 Result: {result1}");
// Expected: 2

// Example 2
int[] weights2 = { 60, 62, 63, 64, 68, 69 };
int limit2 = 4;
int result2 = solution.MinimumRemovals((int[])weights2.Clone(), limit2);
Console.WriteLine($"Example 2 Result: {result2}");
// Expected: 2

// Additional quick checks
int[] weights3 = { 50 };
int limit3 = 0;
int result3 = solution.MinimumRemovals((int[])weights3.Clone(), limit3);
Console.WriteLine($"Single Employee Result: {result3}");
// Expected: 0

int[] weights4 = { 10, 10, 10, 10 };
int limit4 = 0;
int result4 = solution.MinimumRemovals((int[])weights4.Clone(), limit4);
Console.WriteLine($"All Equal Weights Result: {result4}");
// Expected: 0

int[] weights5 = { 1, 100, 200, 300 };
int limit5 = 0;
int result5 = solution.MinimumRemovals((int[])weights5.Clone(), limit5);
Console.WriteLine($"Strict Limit Result: {result5}");
// Expected: 3