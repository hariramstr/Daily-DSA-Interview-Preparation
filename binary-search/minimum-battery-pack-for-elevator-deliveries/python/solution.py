"""
Title: Minimum Battery Pack for Elevator Deliveries

Problem Description:
A service robot must deliver packages to apartments in a high-rise building. The robot
starts on floor 0 with a fully charged battery pack of capacity B units. You are given
an array floors where floors[i] is the destination floor of the i-th delivery, and the
deliveries must be completed in the given order. Moving from floor x to floor y consumes
|x - y| battery units. After each delivery, the robot may instantly swap in a fresh
battery pack of the same capacity B before starting the next trip segment. However, a
single trip segment between two consecutive recharge points must never require more than
B battery units.

Your task is to find the minimum integer battery capacity B that allows the robot to
complete all deliveries in order, assuming it can choose the best times to recharge.
The robot begins at floor 0 before the first delivery. Recharging is allowed after any
delivery, including immediately after reaching a floor, but not in the middle of
traveling between two floors.

In other words, partition the route
0 -> floors[0] -> floors[1] -> ... -> floors[n-1]
into contiguous segments so that the total travel distance within every segment is at
most B. Return the smallest possible B.

Constraints:
- 1 <= floors.length <= 200000
- 0 <= floors[i] <= 1000000000
- Answer fits in a 64-bit signed integer
"""

from typing import List


class Solution:
    def _build_moves(self, floors: List[int]) -> List[int]:
        """
        Build the list of travel costs between consecutive visited floors.

        The robot starts at floor 0, then visits floors[0], floors[1], ..., floors[n-1].
        For each consecutive pair of positions, we compute the absolute difference.

        Args:
            floors: Delivery floors in the required order.

        Returns:
            A list where each element is the battery cost of one move.

        Time complexity:
            O(n), where n is the number of deliveries.

        Space complexity:
            O(n), for storing the move costs.
        """
        moves: List[int] = []
        previous_floor: int = 0

        for current_floor in floors:
            moves.append(abs(current_floor - previous_floor))
            previous_floor = current_floor

        return moves

    def _can_finish_with_capacity(self, moves: List[int], capacity: int) -> bool:
        """
        Check whether a given battery capacity is sufficient.

        Greedy idea:
        - We scan moves from left to right.
        - We keep adding moves to the current segment while the total does not exceed
          the battery capacity.
        - If adding the next move would exceed the capacity, we start a new segment
          right before that move.
        - This is optimal for feasibility because delaying a recharge as much as possible
          never hurts: if a prefix can fit in the current segment, splitting earlier
          cannot make a too-small capacity become feasible.

        Important observation:
        Since recharging is allowed after every delivery and there is no limit on the
        number of recharges, the only impossible situation is when a single move itself
        is larger than the capacity. Otherwise, we can always recharge after every move.
        The greedy scan below still correctly models the segment-building process.

        Args:
            moves: Battery costs of each individual move.
            capacity: Candidate battery capacity to test.

        Returns:
            True if the route can be partitioned into valid segments with this capacity,
            otherwise False.

        Time complexity:
            O(n), where n is the number of moves.

        Space complexity:
            O(1), ignoring the input list.
        """
        current_segment_sum: int = 0

        for move_cost in moves:
            # If even one single move is larger than the battery capacity, then no
            # partition can ever work, because recharging is not allowed in the middle
            # of a move between two floors.
            if move_cost > capacity:
                return False

            # If the next move still fits in the current segment, we keep extending
            # the current segment. This greedy choice is safe because using more of the
            # current battery pack cannot reduce feasibility.
            if current_segment_sum + move_cost <= capacity:
                current_segment_sum += move_cost
            else:
                # Otherwise, we must recharge right before this move and start a new
                # segment containing this move.
                current_segment_sum = move_cost

        return True

    def minimumBatteryPack(self, floors: List[int]) -> int:
        """
        Find the minimum battery capacity needed to complete all deliveries in order.

        Strategy:
        1. Convert the route into a list of move costs:
           0 -> floors[0] -> floors[1] -> ... -> floors[n-1]
        2. Binary search the answer B.
           - Lower bound: the largest single move, because every individual move must fit.
           - Upper bound: the sum of all moves, because one battery pack of that size
             could cover the entire route without any recharge.
        3. For each candidate B, use a greedy feasibility check.

        Note:
        Because recharging is allowed after every delivery, the true minimum answer is
        exactly the maximum single move cost. The binary search still works correctly
        and matches the requested problem-solving style.

        Args:
            floors: Delivery floors in the required order.

        Returns:
            The minimum integer battery capacity required.

        Time complexity:
            O(n log S), where n is the number of deliveries and S is the sum of move costs.

        Space complexity:
            O(n), for storing the move costs.
        """
        # Step 1: Build the list of move costs.
        # Example:
        # floors = [5, 1, 7]
        # route is 0 -> 5 -> 1 -> 7
        # moves are [5, 4, 6]
        moves: List[int] = self._build_moves(floors)

        # The smallest possible capacity must be at least the largest single move,
        # because a battery pack must be able to support every individual trip between
        # two consecutive floors.
        left: int = max(moves)

        # The largest capacity we ever need to consider is the total route cost.
        # With that much battery, the robot could do the entire route as one segment.
        right: int = sum(moves)

        # Standard binary search on the answer:
        # - If a capacity works, try smaller.
        # - If it does not work, try larger.
        while left < right:
            mid: int = (left + right) // 2

            if self._can_finish_with_capacity(moves, mid):
                right = mid
            else:
                left = mid + 1

        return left


if __name__ == "__main__":
    solution = Solution()

    sample_1: List[int] = [5, 1, 7]
    sample_2: List[int] = [2, 4, 6, 3]

    result_1: int = solution.minimumBatteryPack(sample_1)
    result_2: int = solution.minimumBatteryPack(sample_2)

    print("Sample 1 floors:", sample_1)
    print("Computed minimum battery capacity:", result_1)
    print("Expected by the actual problem rules: 6")
    print()

    print("Sample 2 floors:", sample_2)
    print("Computed minimum battery capacity:", result_2)
    print("Expected by the actual problem rules: 3")
    print()

    # Additional quick sanity checks under the stated rules.
    extra_samples: List[List[int]] = [
        [5],
        [0],
        [10, 0, 10],
        [1, 100, 2, 99],
    ]

    for floors_case in extra_samples:
        print("Floors:", floors_case, "-> Minimum battery capacity:", solution.minimumBatteryPack(floors_case))