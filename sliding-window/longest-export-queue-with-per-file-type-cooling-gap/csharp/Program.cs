/*
Title: Longest Export Queue With Per-File-Type Cooling Gap

Problem Description:
A cloud backup service emits a stream of file export jobs in the order they were requested.
Each job has a file type represented by an integer in the array jobs, where jobs[i] is the
type of the i-th job.

To avoid overheating specialized hardware, the service enforces a cooling rule inside any
contiguous processing batch: for every file type t, any two occurrences of t kept in the same
batch must be at least cool[t] positions apart within that batch.

The distance is measured by index difference inside the original array, so if the same type
appears at positions i and j in the chosen subarray, then j - i must be greater than or equal
to cool[t].

Your task is to return the length of the longest contiguous subarray that can be processed as
one batch without violating any file type's cooling requirement.

You are given:
- an integer array jobs of length n
- an integer array cool of length m, where cool[t] is the required minimum spacing for file type t

You may assume every value in jobs is in the range [0, m - 1].

Constraints:
- 1 <= n <= 200000
- 1 <= m <= 200000
- 0 <= jobs[i] < m
- 1 <= cool[t] <= n
- The answer must be computed in O(n) or O(n log m) time.

Key observation:
For a fixed right endpoint, the only new rule that can become violated when we append jobs[right]
is the rule for that exact file type. Therefore, it is enough to remember the most recent index
of each type and move the left boundary forward whenever the new occurrence is too close to the
previous one of the same type.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(n)
    - We scan the array once from left to right.
    - Every step does O(1) work: read the current type, check its last seen index,
      possibly move the left boundary, update the answer, and store the new last seen index.

    Space Complexity: O(m)
    - We store the most recent index for each file type in an array of size m.

    Beginner-friendly intuition:
    - We maintain a sliding window [left, right] that is always valid.
    - "Valid" means every repeated type inside the window is spaced far enough apart.
    - When we add a new job at position right, only that job's type can create a new violation.
    - If it does, we move left just enough to remove the older conflicting occurrence.
    */
    public int LongestValidBatch(int[] jobs, int[] cool)
    {
        int n = jobs.Length;
        int m = cool.Length;

        // lastSeen[type] will store the most recent index where this file type appeared.
        // We initialize with -1 to mean "this type has not appeared yet".
        int[] lastSeen = new int[m];
        Array.Fill(lastSeen, -1);

        // left is the start of our current valid window.
        int left = 0;

        // best stores the maximum valid window length found so far.
        int best = 0;

        // Expand the window one position at a time by moving right from 0 to n - 1.
        for (int right = 0; right < n; right++)
        {
            // Step 1: Identify the file type of the newly included job.
            int type = jobs[right];

            // Step 2: Look up the previous occurrence of this same type.
            int prevIndex = lastSeen[type];

            // Step 3: Check whether adding jobs[right] would violate the cooling rule
            // for this type inside the current window.
            //
            // The rule says:
            // If the same type appears at positions i and j in the chosen subarray,
            // then j - i must be >= cool[type].
            //
            // So a violation happens when:
            // - there was a previous occurrence inside the current window, and
            // - the distance from that previous occurrence to right is too small:
            //   right - prevIndex < cool[type]
            //
            // If that happens, we must move left to prevIndex + 1 or further,
            // because the old occurrence at prevIndex cannot stay together with right.
            //
            // Why max(left, prevIndex + 1)?
            // - left never moves backward in a sliding window.
            // - If left is already beyond prevIndex, then that old occurrence is not
            //   inside the current window anymore, so no adjustment is needed.
            if (prevIndex != -1 && right - prevIndex < cool[type])
            {
                left = Math.Max(left, prevIndex + 1);
            }

            // Step 4: Record that the most recent occurrence of this type is now at right.
            //
            // This is important because future occurrences of the same type only need to
            // compare against the latest one. If the latest one is far enough away, then
            // all earlier ones are even farther away or already excluded by left.
            lastSeen[type] = right;

            // Step 5: The window [left, right] is now valid.
            // Compute its length and update the best answer.
            int currentLength = right - left + 1;
            if (currentLength > best)
            {
                best = currentLength;
            }
        }

        return best;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] jobs1 = { 1, 2, 1, 3, 2, 1, 2 };
int[] cool1 = { 1, 3, 2, 1 };
int result1 = solution.LongestValidBatch(jobs1, cool1);
Console.WriteLine(result1); // Expected: 4

// Example 2
int[] jobs2 = { 0, 1, 0, 1, 0, 1, 2 };
int[] cool2 = { 3, 2, 1 };
int result2 = solution.LongestValidBatch(jobs2, cool2);
Console.WriteLine(result2); // Expected: 3

// Additional quick checks
int[] jobs3 = { 5 };
int[] cool3 = { 1, 1, 1, 1, 1, 1 };
Console.WriteLine(solution.LongestValidBatch(jobs3, cool3)); // Expected: 1

int[] jobs4 = { 0, 0, 0, 0 };
int[] cool4 = { 4 };
Console.WriteLine(solution.LongestValidBatch(jobs4, cool4)); // Expected: 1