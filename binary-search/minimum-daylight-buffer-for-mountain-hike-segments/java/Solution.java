import java.util.*;

/*
Problem Title: Minimum Daylight Buffer for Mountain Hike Segments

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
Explanation: With D = 18, one valid split is [7, 2, 5] and [10, 8]. Any smaller value fails because the last two segments already require 18 hours together, and D = 17 would force a third day.

Example 2:
Input: segments = [3, 6, 2, 4, 7], maxDays = 3
Correct Output: 9
Explanation:
- D = 8:
  Day 1: [3]
  Day 2: [6, 2]
  Day 3: [4]
  Day 4: [7]
  This uses 4 days, so 8 is not enough.
- D = 9:
  Day 1: [3, 6]
  Day 2: [2, 4]
  Day 3: [7]
  This uses 3 days, so 9 works.
Therefore, the minimum feasible daylight value is 9.

Goal:
Return the minimum feasible daylight value, not the number of days used by that value.
*/

public class Solution {

    /**
     * Finds the minimum daylight hours needed per day so that all trail segments
     * can be completed in at most maxDays days.
     *
     * Core idea:
     * - If we guess a daylight value D, we can simulate the hike and count how many days are needed.
     * - This creates a monotonic property:
     *   - If D is feasible, then any larger value is also feasible.
     *   - If D is not feasible, then any smaller value is also not feasible.
     * - Because of this monotonic behavior, binary search is the perfect tool.
     *
     * Search range:
     * - Lower bound = maximum single segment length
     *   because no day can have less daylight than the longest segment.
     * - Upper bound = sum of all segment lengths
     *   because in the extreme case, all segments could be done in one day.
     *
     * @param segments the array of consecutive trail segment durations
     * @param maxDays the maximum number of days allowed to finish the hike
     * @return the minimum integer daylight value D that allows completion within maxDays days
     * Time complexity: O(n log S), where n is the number of segments and S is the search range size
     * Space complexity: O(1), ignoring input storage
     */
    public long minimumDaylightBuffer(int[] segments, int maxDays) {
        long left = 0L;
        long right = 0L;

        // Build the binary search boundaries.
        // left must be at least the largest segment, because a segment cannot be split.
        // right can be the total sum, meaning everything is done in one day.
        for (int segment : segments) {
            left = Math.max(left, segment);
            right += segment;
        }

        // Standard binary search on the answer space.
        // We are searching for the smallest feasible daylight value.
        while (left < right) {
            // Use this form to avoid overflow:
            // mid = left + (right - left) / 2
            long mid = left + (right - left) / 2;

            // Check whether this candidate daylight value is enough.
            if (canFinishWithinDays(segments, maxDays, mid)) {
                // mid works, so the answer is <= mid.
                // Keep searching on the left half, including mid.
                right = mid;
            } else {
                // mid does not work, so the answer must be > mid.
                left = mid + 1;
            }
        }

        // When the loop ends, left == right and points to the minimum feasible answer.
        return left;
    }

    /**
     * Determines whether all segments can be completed within maxDays days
     * if each day has exactly daylight hours available.
     *
     * Simulation details:
     * - Start on day 1.
     * - Keep adding segments to the current day while they fit.
     * - If the next segment does not fit, start a new day and place that segment there.
     * - If the total number of days exceeds maxDays, return false immediately.
     *
     * Important correctness note:
     * - Because segments must remain in order and cannot be split,
     *   the greedy strategy of filling the current day as much as possible is optimal
     *   for counting the minimum number of days needed for a fixed daylight value.
     *
     * @param segments the array of consecutive trail segment durations
     * @param maxDays the maximum number of days allowed
     * @param daylight the candidate daylight hours per day being tested
     * @return true if the hike can be completed within maxDays days using this daylight value; false otherwise
     * Time complexity: O(n), where n is the number of segments
     * Space complexity: O(1)
     */
    public boolean canFinishWithinDays(int[] segments, int maxDays, long daylight) {
        // We begin using the first day.
        int daysUsed = 1;

        // Tracks how many hours are already used in the current day.
        long currentDayHours = 0L;

        for (int segment : segments) {
            // Safety check:
            // If a single segment is larger than the candidate daylight,
            // then this candidate is impossible immediately.
            if (segment > daylight) {
                return false;
            }

            // If this segment fits in the current day, add it.
            if (currentDayHours + segment <= daylight) {
                currentDayHours += segment;
            } else {
                // Otherwise, we must start a new day for this segment.
                daysUsed++;
                currentDayHours = segment;

                // Early exit:
                // If we already exceeded the allowed number of days,
                // there is no need to continue the simulation.
                if (daysUsed > maxDays) {
                    return false;
                }
            }
        }

        // If we finish processing all segments without exceeding maxDays,
        // then this daylight value is feasible.
        return true;
    }

    /**
     * Helper method to print an array in a beginner-friendly format.
     *
     * @param arr the integer array to print
     * @return a string representation of the array
     * Time complexity: O(n)
     * Space complexity: O(n) due to string construction
     */
    public String arrayToString(int[] arr) {
        return Arrays.toString(arr);
    }

    /**
     * Demonstrates the solution using sample inputs from the problem statement
     * and prints the results.
     *
     * Also includes a small verification message so the output is easy to understand.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     * Time complexity: O(1) for the fixed demo cases, excluding algorithm calls
     * Space complexity: O(1), excluding input arrays
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1
        int[] segments1 = {7, 2, 5, 10, 8};
        int maxDays1 = 2;
        long result1 = solution.minimumDaylightBuffer(segments1, maxDays1);

        System.out.println("Sample 1:");
        System.out.println("segments = " + solution.arrayToString(segments1));
        System.out.println("maxDays = " + maxDays1);
        System.out.println("Minimum daylight buffer = " + result1);
        System.out.println("Expected = 18");
        System.out.println();

        // Sample 2
        // The correct answer is 9 after proper simulation.
        int[] segments2 = {3, 6, 2, 4, 7};
        int maxDays2 = 3;
        long result2 = solution.minimumDaylightBuffer(segments2, maxDays2);

        System.out.println("Sample 2:");
        System.out.println("segments = " + solution.arrayToString(segments2));
        System.out.println("maxDays = " + maxDays2);
        System.out.println("Minimum daylight buffer = " + result2);
        System.out.println("Expected = 9");
        System.out.println();

        // Additional quick sanity checks
        int[] segments3 = {1, 2, 3, 4, 5};
        int maxDays3 = 5;
        long result3 = solution.minimumDaylightBuffer(segments3, maxDays3);

        System.out.println("Sanity Check 1:");
        System.out.println("segments = " + solution.arrayToString(segments3));
        System.out.println("maxDays = " + maxDays3);
        System.out.println("Minimum daylight buffer = " + result3);
        System.out.println("Expected = 5");
        System.out.println();

        int[] segments4 = {1, 2, 3, 4, 5};
        int maxDays4 = 1;
        long result4 = solution.minimumDaylightBuffer(segments4, maxDays4);

        System.out.println("Sanity Check 2:");
        System.out.println("segments = " + solution.arrayToString(segments4));
        System.out.println("maxDays = " + maxDays4);
        System.out.println("Minimum daylight buffer = " + result4);
        System.out.println("Expected = 15");
    }
}