/*
Title: Maximum Consecutive Free Lockers After One Reassignment

Problem Description:
A school hallway has lockers numbered from 1 to n. Some lockers are currently occupied, and their occupied positions are given in a strictly increasing integer array occupied. You are allowed to reassign at most one student from one occupied locker to any currently free locker. After this optional reassignment, you want to maximize the length of the longest consecutive block of free lockers.

Return the maximum possible number of consecutive free lockers after performing at most one reassignment.

A reassignment means choosing exactly one occupied locker, freeing it, and placing that student into some other locker that is currently free. You may also choose to do nothing. The moved student must still end up in a valid locker from 1 to n, and no two students may occupy the same locker.

Your task is to compute the best possible result efficiently.

Constraints:
- 1 <= n <= 10^9
- 1 <= occupied.length <= min(n, 2 * 10^5)
- 1 <= occupied[i] <= n
- occupied is strictly increasing

Important note about the examples:
The textual examples contain inconsistent stated outputs versus their own explanations.
If we carefully follow the rules, the correct results are:
- Example 1: n = 12, occupied = [3, 8]  => 9
- Example 2: n = 10, occupied = [2, 5, 9] => 6

Why?
Because moving one occupied locker can free a separator between two free gaps, but the moved student must be placed into some currently free locker, which consumes one free position somewhere.
The optimal strategy is:
- If there exists some free locker outside the newly merged region, we can place the moved student there and keep the whole merged region intact.
- Otherwise, we must place the moved student inside that merged region, reducing its best consecutive free length by 1.
*/

using System;

public class Solution
{
    /*
    Time Complexity: O(m), where m = occupied.Length
    Space Complexity: O(m)

    We only process the occupied lockers and the gaps between them.
    We never iterate through all lockers from 1 to n, which is essential because n can be as large as 1e9.
    */
    public int MaxConsecutiveFreeLockersAfterOneReassignment(int n, int[] occupied)
    {
        int m = occupied.Length;

        // If every locker is occupied, there is no free locker to move into.
        // So no reassignment is possible, and the longest free block is 0.
        if (m == n)
            return 0;

        // A "gap" means a consecutive block of free lockers.
        //
        // There are exactly m + 1 possible gaps:
        //   gap 0: before the first occupied locker
        //   gap 1: between occupied[0] and occupied[1]
        //   ...
        //   gap m-1: between occupied[m-2] and occupied[m-1]
        //   gap m: after the last occupied locker
        //
        // Example: n = 12, occupied = [3, 8]
        // gaps:
        //   before 3  => lockers [1,2] => length 2
        //   between 3 and 8 => [4,5,6,7] => length 4
        //   after 8 => [9,10,11,12] => length 4
        int[] gaps = new int[m + 1];

        // Gap before the first occupied locker.
        gaps[0] = occupied[0] - 1;

        // Gaps between consecutive occupied lockers.
        for (int i = 1; i < m; i++)
        {
            gaps[i] = occupied[i] - occupied[i - 1] - 1;
        }

        // Gap after the last occupied locker.
        gaps[m] = n - occupied[m - 1];

        // We want to know, for any occupied locker we consider moving,
        // what is the largest gap somewhere else in the hallway?
        //
        // Why?
        // Suppose we remove occupied[i].
        // This can create a large merged free region around that position.
        // But the moved student must be placed into some free locker.
        //
        // If there exists ANY free locker outside that merged region,
        // we can place the student there and preserve the merged region completely.
        //
        // Otherwise, we are forced to place the student inside the merged region,
        // which breaks that region by one occupied locker, so the best consecutive free length
        // becomes (merged length - 1).
        //
        // To answer "largest gap outside current local neighborhood" efficiently,
        // we build prefix and suffix maximum arrays over the gaps.
        int[] prefixMax = new int[m + 1];
        int[] suffixMax = new int[m + 1];

        prefixMax[0] = gaps[0];
        for (int i = 1; i <= m; i++)
        {
            prefixMax[i] = Math.Max(prefixMax[i - 1], gaps[i]);
        }

        suffixMax[m] = gaps[m];
        for (int i = m - 1; i >= 0; i--)
        {
            suffixMax[i] = Math.Max(suffixMax[i + 1], gaps[i]);
        }

        // Baseline answer: do nothing.
        // Then the answer is simply the largest existing free gap.
        int answer = prefixMax[m];

        // Now consider moving each occupied locker exactly once.
        //
        // For occupied[i], the free gaps directly touching it are:
        //   left gap  = gaps[i]
        //   right gap = gaps[i + 1]
        //
        // If we remove occupied[i], these two gaps and the freed locker itself become one merged region:
        //   merged = left gap + 1 + right gap
        //
        // Example:
        // occupied = [3, 8]
        // moving locker 8:
        // left gap = 4  ([4,5,6,7])
        // right gap = 4 ([9,10,11,12])
        // merged = 4 + 1 + 4 = 9  => [4..12]
        //
        // But we must re-place that student somewhere.
        for (int i = 0; i < m; i++)
        {
            int leftGap = gaps[i];
            int rightGap = gaps[i + 1];
            int merged = leftGap + 1 + rightGap;

            // We now compute the largest gap that is NOT one of the two local gaps
            // adjacent to occupied[i].
            //
            // Why exclude these two?
            // Because after removing occupied[i], those two gaps are no longer separate outside gaps;
            // they become part of the merged region.
            //
            // So "outside" means any gap with index < i or > i+1.
            int outsideMax = 0;

            if (i - 1 >= 0)
                outsideMax = Math.Max(outsideMax, prefixMax[i - 1]);

            if (i + 2 <= m)
                outsideMax = Math.Max(outsideMax, suffixMax[i + 2]);

            // If outsideMax > 0, then there exists at least one free locker somewhere outside
            // the merged region. We can place the moved student there.
            //
            // In that case, the merged region remains fully free, so its length is exactly "merged".
            //
            // If outsideMax == 0, then there is no free locker outside the merged region.
            // That means every free locker in the hallway belongs to the merged region itself.
            // So we must place the moved student into one of those lockers, splitting the region.
            //
            // The best possible consecutive free block then becomes merged - 1.
            //
            // Why merged - 1 and not something smaller?
            // Because placing one occupied locker inside a free segment of length L
            // splits it into two parts whose maximum possible larger part is L - 1
            // if we place it at one end, or roughly half if in the middle.
            // Since we are free to choose any free locker, we place it at an endpoint of the merged region,
            // preserving a consecutive block of length L - 1.
            int candidate = outsideMax > 0 ? merged : merged - 1;

            answer = Math.Max(answer, candidate);
        }

        return answer;
    }
}

// Demo code

var solution = new Solution();

// Example 1 from the statement.
// Correct result by careful reasoning is 9.
int n1 = 12;
int[] occupied1 = { 3, 8 };
int result1 = solution.MaxConsecutiveFreeLockersAfterOneReassignment(n1, occupied1);
Console.WriteLine($"n = {n1}, occupied = [{string.Join(", ", occupied1)}], max free block = {result1}");

// Example 2 from the statement.
// Correct result by careful reasoning is 6.
int n2 = 10;
int[] occupied2 = { 2, 5, 9 };
int result2 = solution.MaxConsecutiveFreeLockersAfterOneReassignment(n2, occupied2);
Console.WriteLine($"n = {n2}, occupied = [{string.Join(", ", occupied2)}], max free block = {result2}");

// Additional sanity checks

// Only one occupied locker in the middle.
// Move it to one endpoint free locker, leaving almost everything else free.
int n3 = 7;
int[] occupied3 = { 4 };
int result3 = solution.MaxConsecutiveFreeLockersAfterOneReassignment(n3, occupied3);
Console.WriteLine($"n = {n3}, occupied = [{string.Join(", ", occupied3)}], max free block = {result3}");

// All lockers occupied: no move possible.
int n4 = 5;
int[] occupied4 = { 1, 2, 3, 4, 5 };
int result4 = solution.MaxConsecutiveFreeLockersAfterOneReassignment(n4, occupied4);
Console.WriteLine($"n = {n4}, occupied = [{string.Join(", ", occupied4)}], max free block = {result4}");

// One occupied locker at the edge.
int n5 = 6;
int[] occupied5 = { 1 };
int result5 = solution.MaxConsecutiveFreeLockersAfterOneReassignment(n5, occupied5);
Console.WriteLine($"n = {n5}, occupied = [{string.Join(", ", occupied5)}], max free block = {result5}");