import java.util.*;

/*
Problem Title: Minimum Lane Changes to Follow Toll Segments

Problem Description:
You are driving on a highway with exactly 3 lanes, numbered 1 through 3. The highway is divided into n consecutive segments.
For each segment i, you are given an integer tolls[i] in the range [0, 3].

- A value of 0 means that segment has no toll restriction and can be driven through in any lane.
- A value of 1, 2, or 3 means that on segment i, only that lane is toll-enabled for your route; if you are in any other lane
  when entering that segment, you must change lanes before driving through it.

You start before segment 0 in lane 2.
Moving forward to the next segment does not cost anything.
Each lane change costs 1, and you may change from any lane to any other lane at the boundary between segments.

Your goal is to reach the end of the highway after segment n - 1 using the minimum possible number of lane changes.

Return the minimum number of lane changes required.

Constraints:
- 1 <= n <= 200000
- tolls[i] is an integer in [0, 3]
- You start in lane 2 before the first segment

Examples:
1) tolls = [0,1,2,0,3]
   Output: 2

2) tolls = [2,0,2,2,0]
   Output: 0

Approach Summary:
We use dynamic programming with only constant extra space.

For every segment, we track the minimum number of lane changes needed to be in:
- lane 1 after processing this segment
- lane 2 after processing this segment
- lane 3 after processing this segment

Let:
dp1 = minimum lane changes needed so far if we are currently in lane 1
dp2 = minimum lane changes needed so far if we are currently in lane 2
dp3 = minimum lane changes needed so far if we are currently in lane 3

Initial state before segment 0:
- We start in lane 2, so:
  dp1 = 1  (switch from lane 2 to lane 1 before first segment if desired)
  dp2 = 0  (already in lane 2)
  dp3 = 1  (switch from lane 2 to lane 3 before first segment if desired)

For each segment:
- If tolls[i] == 0, all lanes are allowed.
  Then we may stay in the same lane or switch from the best of the other lanes with cost +1.
- If tolls[i] == x in {1,2,3}, then only lane x is allowed on this segment.
  Therefore after processing this segment:
  - the allowed lane x gets the minimum among all previous dp values plus the cost to switch into x if needed
  - all other lanes become impossible for this segment

Because there are only 3 lanes, each transition is O(1), so the whole algorithm is O(n) time and O(1) space.
*/

public class Solution {

    /**
     * Computes the minimum number of lane changes required to drive through all segments.
     *
     * The method uses dynamic programming with constant extra space.
     * At every step, it keeps the best cost for ending the current segment in each of the 3 lanes.
     *
     * @param tolls an array where tolls[i] is:
     *              0 if segment i allows any lane,
     *              1, 2, or 3 if only that lane is allowed on segment i
     * @return the minimum number of lane changes needed to reach the end of the highway
     *
     * Time complexity: O(n), where n is the number of segments
     * Space complexity: O(1)
     */
    public int minimumLaneChanges(int[] tolls) {
        // A very large number used to represent an impossible state.
        // We avoid Integer.MAX_VALUE directly so that adding 1 never overflows.
        final int INF = 1_000_000_000;

        // ---------------------------------------------------------------------
        // INITIALIZATION
        // ---------------------------------------------------------------------
        // Before processing any segment:
        // - We are in lane 2 with cost 0.
        // - To be in lane 1 before the first segment, we would need 1 lane change.
        // - To be in lane 3 before the first segment, we would also need 1 lane change.
        //
        // These values represent the minimum cost to be positioned in each lane
        // right before entering the first segment.
        int dp1 = 1;
        int dp2 = 0;
        int dp3 = 1;

        // ---------------------------------------------------------------------
        // PROCESS EACH SEGMENT FROM LEFT TO RIGHT
        // ---------------------------------------------------------------------
        for (int i = 0; i < tolls.length; i++) {
            int allowed = tolls[i];

            // We compute the next DP values for this segment.
            // next1 = minimum cost to finish segment i in lane 1
            // next2 = minimum cost to finish segment i in lane 2
            // next3 = minimum cost to finish segment i in lane 3
            int next1 = INF;
            int next2 = INF;
            int next3 = INF;

            if (allowed == 0) {
                // -----------------------------------------------------------------
                // CASE 1: This segment allows ALL lanes.
                // -----------------------------------------------------------------
                // To finish this segment in lane 1:
                // - stay in lane 1: cost dp1
                // - switch from lane 2 to lane 1: cost dp2 + 1
                // - switch from lane 3 to lane 1: cost dp3 + 1
                next1 = Math.min(dp1, Math.min(dp2 + 1, dp3 + 1));

                // To finish this segment in lane 2:
                // - stay in lane 2: cost dp2
                // - switch from lane 1 to lane 2: cost dp1 + 1
                // - switch from lane 3 to lane 2: cost dp3 + 1
                next2 = Math.min(dp2, Math.min(dp1 + 1, dp3 + 1));

                // To finish this segment in lane 3:
                // - stay in lane 3: cost dp3
                // - switch from lane 1 to lane 3: cost dp1 + 1
                // - switch from lane 2 to lane 3: cost dp2 + 1
                next3 = Math.min(dp3, Math.min(dp1 + 1, dp2 + 1));
            } else if (allowed == 1) {
                // -----------------------------------------------------------------
                // CASE 2: Only lane 1 is allowed on this segment.
                // -----------------------------------------------------------------
                // Therefore:
                // - finishing in lane 1 is possible
                // - finishing in lane 2 or lane 3 is impossible for this segment
                //
                // To finish in lane 1:
                // - stay in lane 1: dp1
                // - switch from lane 2 to lane 1: dp2 + 1
                // - switch from lane 3 to lane 1: dp3 + 1
                next1 = Math.min(dp1, Math.min(dp2 + 1, dp3 + 1));
                next2 = INF;
                next3 = INF;
            } else if (allowed == 2) {
                // -----------------------------------------------------------------
                // CASE 3: Only lane 2 is allowed on this segment.
                // -----------------------------------------------------------------
                next1 = INF;
                next2 = Math.min(dp2, Math.min(dp1 + 1, dp3 + 1));
                next3 = INF;
            } else {
                // -----------------------------------------------------------------
                // CASE 4: Only lane 3 is allowed on this segment.
                // -----------------------------------------------------------------
                next1 = INF;
                next2 = INF;
                next3 = Math.min(dp3, Math.min(dp1 + 1, dp2 + 1));
            }

            // Move to the next segment by updating the DP states.
            dp1 = next1;
            dp2 = next2;
            dp3 = next3;
        }

        // After processing all segments, the answer is the best among the 3 lanes.
        return Math.min(dp1, Math.min(dp2, dp3));
    }

    /**
     * Helper method that prints a test case and its computed answer.
     *
     * @param tolls the toll restriction array to test
     * @return the computed minimum number of lane changes for the given input
     *
     * Time complexity: O(n), where n is the length of the input array
     * Space complexity: O(1)
     */
    public int demonstrate(int[] tolls) {
        int answer = minimumLaneChanges(tolls);
        System.out.println("tolls = " + Arrays.toString(tolls));
        System.out.println("Minimum lane changes = " + answer);
        System.out.println();
        return answer;
    }

    /**
     * Program entry point.
     * Demonstrates the algorithm on the sample inputs from the problem statement
     * and a few additional examples.
     *
     * @param args command-line arguments (not used)
     * @return nothing
     *
     * Time complexity: O(total number of elements across demonstrated test cases)
     * Space complexity: O(1), excluding input storage
     */
    public static void main(String[] args) {
        Solution solution = new Solution();

        // Sample 1 from the problem statement.
        // Expected output: 2
        solution.demonstrate(new int[]{0, 1, 2, 0, 3});

        // Sample 2 from the problem statement.
        // Expected output: 0
        solution.demonstrate(new int[]{2, 0, 2, 2, 0});

        // Additional beginner-friendly checks.
        solution.demonstrate(new int[]{0});             // Any lane works, starting lane 2 already fine -> 0
        solution.demonstrate(new int[]{1});             // Must switch from lane 2 to lane 1 -> 1
        solution.demonstrate(new int[]{3});             // Must switch from lane 2 to lane 3 -> 1
        solution.demonstrate(new int[]{2, 2, 2});       // Stay in lane 2 throughout -> 0
        solution.demonstrate(new int[]{1, 2, 3});       // Likely 2 changes: 2->1, 1->2, 2->3 but optimized DP confirms minimum
    }
}