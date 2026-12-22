"""
Title: Minimum Lane Changes to Follow Toll Segments

Problem Description:
You are driving on a highway with exactly 3 lanes, numbered 1 through 3.
The highway is divided into n consecutive segments. For each segment i, you
are given an integer tolls[i] in the range [0, 3].

- tolls[i] == 0 means segment i has no toll restriction and can be driven
  through in any lane.
- tolls[i] == 1, 2, or 3 means that on segment i, only that lane is valid
  for your route. If you are in any other lane when entering that segment,
  you must change lanes before driving through it.

You start before segment 0 in lane 2.

Rules:
- Moving forward to the next segment costs 0.
- Each lane change costs 1.
- At the boundary between segments, you may change from any lane to any
  other lane.

Goal:
Return the minimum number of lane changes needed to reach the end of the
highway after segment n - 1.

Constraints:
- 1 <= n <= 200000
- tolls[i] is an integer in [0, 3]
- You start in lane 2 before the first segment

Examples:
1)
Input: tolls = [0, 1, 2, 0, 3]
Output: 2

2)
Input: tolls = [2, 0, 2, 2, 0]
Output: 0
"""

from typing import List


class Solution:
    def min_lane_changes(self, tolls: List[int]) -> int:
        """
        Compute the minimum number of lane changes needed to follow all toll segments.

        We use dynamic programming with constant extra space.
        At every segment, we track the minimum cost to have successfully driven
        through all processed segments and currently be in lane 1, lane 2, or lane 3.

        Args:
            tolls: A list where each value is:
                - 0: any lane is allowed on this segment
                - 1, 2, or 3: only that lane is allowed on this segment

        Returns:
            The minimum number of lane changes required.

        Time complexity:
            O(n), where n is the number of segments

        Space complexity:
            O(1), because we only store costs for the 3 lanes
        """
        # We will maintain a DP array of size 3:
        # dp[0] = minimum lane changes needed so far if we are in lane 1
        # dp[1] = minimum lane changes needed so far if we are in lane 2
        # dp[2] = minimum lane changes needed so far if we are in lane 3
        #
        # Before segment 0:
        # - We start in lane 2, so cost to be in lane 2 is 0.
        # - To be in lane 1 before driving anything, we would need 1 lane change.
        # - To be in lane 3 before driving anything, we would also need 1 lane change.
        #
        # This mirrors the classic "start in lane 2" setup:
        # lane 1 -> 1 change, lane 2 -> 0 changes, lane 3 -> 1 change.
        dp: List[int] = [1, 0, 1]

        # We use a large number to represent an impossible state.
        # This is safer and simpler than removing states entirely.
        inf: int = 10**18

        # Process each segment from left to right.
        for allowed_lane in tolls:
            # STEP 1:
            # Apply the restriction of the current segment.
            #
            # If allowed_lane == 0:
            #   all lanes are valid, so no lane is immediately invalidated.
            #
            # If allowed_lane is 1, 2, or 3:
            #   only that lane may be used for this segment.
            #   Therefore, all other lanes become impossible for this segment.
            #
            # Example:
            #   allowed_lane == 2
            #   then lane 1 and lane 3 cannot be used to drive through this segment,
            #   so we set their costs to inf.
            if allowed_lane != 0:
                for lane_index in range(3):
                    if lane_index != allowed_lane - 1:
                        dp[lane_index] = inf

            # STEP 2:
            # After invalidating impossible lanes, we may still choose to switch lanes
            # at the boundary before this segment in order to enter a valid lane.
            #
            # Since changing from any lane to any other lane costs exactly 1,
            # the best way to end up in a lane is either:
            # - stay in that lane if it is already reachable with low cost, or
            # - come from the cheapest other reachable lane and add 1.
            #
            # Because there are only 3 lanes, we can do this very simply:
            # find the minimum reachable cost among the 3 lanes, then for each valid lane,
            # compare its current cost with (minimum reachable cost + 1).
            #
            # Why does this work?
            # - If a lane is already the cheapest valid option, staying is best.
            # - If another lane is cheaper, switching once from that lane may improve it.
            #
            # Important:
            # We only update lanes that are currently valid (dp[lane] != inf).
            # Invalid lanes must remain impossible for this segment.
            min_cost_so_far: int = min(dp)

            for lane_index in range(3):
                if dp[lane_index] != inf:
                    dp[lane_index] = min(dp[lane_index], min_cost_so_far + 1)

        # After processing all segments, the answer is the cheapest reachable lane.
        return min(dp)


if __name__ == "__main__":
    solution = Solution()

    sample_inputs: List[List[int]] = [
        [0, 1, 2, 0, 3],
        [2, 0, 2, 2, 0],
    ]

    for tolls in sample_inputs:
        result = solution.min_lane_changes(tolls)
        print(f"tolls = {tolls}")
        print(f"Minimum lane changes = {result}")
        print()