/*
Title: Minimum Warmup Time for Shared Kitchen Stations
Difficulty: Medium
Topic: Binary Search

Problem Description:
A food delivery company operates several kitchen stations along a straight hallway. The positions of the stations are given in a sorted integer array `stations`, where `stations[i]` is the location of the `i`-th station. Before the lunch rush begins, portable heaters can be placed only at the given integer positions in array `heaters`, which is also sorted. Every station must be within the warmup range of at least one heater. If a heater is configured with warmup time `t`, it can warm every station whose distance from that heater is at most `t`.

Your task is to return the minimum integer warmup time `t` such that all kitchen stations are covered by the available heaters.

This is a decision-search problem: for a candidate warmup time `t`, determine whether every station can be covered, then use binary search over the answer space to find the smallest feasible `t`.

Constraints:
- `1 <= stations.length, heaters.length <= 2 * 10^5`
- `-10^9 <= stations[i], heaters[i] <= 10^9`
- `stations` is sorted in non-decreasing order
- `heaters` is sorted in non-decreasing order
- Duplicate positions may appear in either array
- Your solution should run in `O((n + m) log R)` time or better, where `R` is the search range

Example 1:
Input: stations = [1, 5, 9], heaters = [2, 8]
Output: 3
Explanation: With warmup time 3, heater 2 covers station 1 and 5, and heater 8 covers station 9. A warmup time of 2 is not enough because station 5 would be uncovered.

Example 2:
Input: stations = [-4, 0, 6, 14], heaters = [-1, 10]
Output: 4
Explanation: Heater -1 covers stations -4 and 0 with warmup time 4. Heater 10 covers stations 6 and 14 with warmup time 4. No smaller integer warmup time can cover both ends.
*/

using System;

public class Solution
{
    /*
    Time Complexity:
    - Binary search over the answer space takes O(log R), where R is the numeric search range.
    - Each feasibility check scans through both sorted arrays once using two pointers, which costs O(n + m).
    - Total: O((n + m) * log R)

    Space Complexity:
    - O(1) extra space, not counting the input arrays.
    */
    public int FindMinimumWarmupTime(int[] stations, int[] heaters)
    {
        // We are searching for the smallest integer warmup time t that makes coverage possible.
        //
        // This is a classic "binary search on answer" pattern:
        // 1. Guess a candidate warmup time t.
        // 2. Check whether all stations can be covered with that t.
        // 3. If yes, try smaller t.
        // 4. If no, try larger t.
        //
        // Because:
        // - If a certain t works, then any larger warmup time also works.
        // - If a certain t does not work, then any smaller warmup time also does not work.
        //
        // That monotonic behavior is exactly what binary search needs.

        // We use long for the binary search boundaries and arithmetic.
        // Why?
        // Positions can be as small as -1e9 and as large as 1e9.
        // Distances can therefore be up to 2e9.
        // int would still barely fit, but using long makes the arithmetic safer and clearer.
        long left = 0;
        long right = 2_000_000_000L;

        // Standard binary search for the minimum feasible value.
        while (left < right)
        {
            // Compute the middle candidate carefully.
            // This avoids overflow and is the standard safe midpoint formula.
            long mid = left + (right - left) / 2;

            // Ask: "Can every station be covered if each heater warms distance mid?"
            if (CanCoverAllStations(stations, heaters, mid))
            {
                // If yes, mid is a valid answer.
                // But we want the minimum valid answer, so continue searching left half.
                right = mid;
            }
            else
            {
                // If no, mid is too small.
                // We must search larger values.
                left = mid + 1;
            }
        }

        // At the end of binary search, left == right and points to the smallest feasible warmup time.
        return (int)left;
    }

    private bool CanCoverAllStations(int[] stations, int[] heaters, long warmupTime)
    {
        // This method checks whether the given warmupTime is enough to cover every station.
        //
        // Since both arrays are already sorted, we can use a very efficient two-pointer scan.
        //
        // Main idea:
        // - Each heater covers an interval:
        //     [heaterPosition - warmupTime, heaterPosition + warmupTime]
        // - We walk through stations from left to right.
        // - We also walk through heaters from left to right.
        // - For the current station, we move the heater pointer forward until:
        //   - either we find a heater whose coverage reaches that station,
        //   - or we run out of heaters.
        //
        // Why this works:
        // - Because both arrays are sorted, once a heater is too far left to cover the current station,
        //   it will also be too far left for all later stations.
        // - So we never need to move the heater pointer backward.
        //
        // This gives us O(n + m) time for one feasibility check.

        int stationIndex = 0;
        int heaterIndex = 0;

        // Continue until we either cover all stations or run out of useful heaters.
        while (stationIndex < stations.Length && heaterIndex < heaters.Length)
        {
            // Compute the coverage interval of the current heater.
            // We use long arithmetic to avoid overflow when adding/subtracting warmupTime.
            long heaterPosition = heaters[heaterIndex];
            long leftReach = heaterPosition - warmupTime;
            long rightReach = heaterPosition + warmupTime;

            // Current station position.
            long stationPosition = stations[stationIndex];

            if (stationPosition < leftReach)
            {
                // The current station lies to the LEFT of this heater's coverage interval.
                //
                // Since heaters are sorted and this heater is already the current one,
                // all future heaters will be at the same position or farther right.
                // That means future heaters will have leftReach values that are also
                // the same or farther right.
                //
                // Therefore, if the current station is left of this heater's coverage,
                // no later heater can cover it either.
                //
                // So coverage fails immediately.
                return false;
            }

            if (stationPosition > rightReach)
            {
                // The current station lies to the RIGHT of this heater's coverage interval.
                //
                // That means this heater cannot cover the current station.
                // Since stations are sorted, this heater also cannot help with this station
                // or any later station to its right.
                //
                // So we move to the next heater and try again.
                heaterIndex++;
            }
            else
            {
                // The current station is inside the current heater's coverage interval.
                //
                // Because stations are sorted, this heater may also cover several consecutive
                // stations after the current one.
                //
                // We can advance stationIndex while stations remain inside [leftReach, rightReach].
                // This is more efficient than checking one station at a time with repeated logic.
                while (stationIndex < stations.Length && stations[stationIndex] <= rightReach)
                {
                    // Every station here is covered by the current heater.
                    stationIndex++;
                }

                // After this loop:
                // - either all stations are covered,
                // - or the next uncovered station lies to the right of this heater's reach.
                //
                // In either case, we should move to the next heater for any remaining stations.
                heaterIndex++;
            }
        }

        // If stationIndex reached the end, every station was covered.
        // Otherwise, some stations remain uncovered.
        return stationIndex == stations.Length;
    }
}

// Demo code

var solution = new Solution();

// Example 1
int[] stations1 = { 1, 5, 9 };
int[] heaters1 = { 2, 8 };
int result1 = solution.FindMinimumWarmupTime(stations1, heaters1);
Console.WriteLine(result1); // Expected: 3

// Example 2
int[] stations2 = { -4, 0, 6, 14 };
int[] heaters2 = { -1, 10 };
int result2 = solution.FindMinimumWarmupTime(stations2, heaters2);
Console.WriteLine(result2); // Expected: 4

// Additional quick sanity check
int[] stations3 = { 1, 2, 3, 4 };
int[] heaters3 = { 1, 4 };
int result3 = solution.FindMinimumWarmupTime(stations3, heaters3);
Console.WriteLine(result3); // Expected: 1