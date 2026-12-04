"""
Title: Maximum Consecutive Free Lockers After One Reassignment

Problem Description:
A school hallway has lockers numbered from 1 to n. Some lockers are currently occupied,
and their occupied positions are given in a strictly increasing integer array occupied.
You are allowed to reassign at most one student from one occupied locker to any currently
free locker. After this optional reassignment, you want to maximize the length of the
longest consecutive block of free lockers.

Return the maximum possible number of consecutive free lockers after performing at most
one reassignment.

A reassignment means choosing exactly one occupied locker, freeing it, and placing that
student into some other locker that is currently free. You may also choose to do nothing.
The moved student must still end up in a valid locker from 1 to n, and no two students
may occupy the same locker.

Your task is to compute the best possible result efficiently.

Constraints:
- 1 <= n <= 10^9
- 1 <= occupied.length <= min(n, 2 * 10^5)
- 1 <= occupied[i] <= n
- occupied is strictly increasing
"""

from typing import List


class Solution:
    def max_consecutive_free_lockers(self, n: int, occupied: List[int]) -> int:
        """
        Compute the maximum possible length of a consecutive free-locker block
        after performing at most one reassignment.

        Args:
            n: Total number of lockers numbered from 1 to n.
            occupied: Sorted list of occupied locker positions.

        Returns:
            The maximum achievable length of a consecutive free block.

        Time complexity:
            O(m), where m = len(occupied)

        Space complexity:
            O(m), for storing gap lengths and prefix/suffix maximum arrays.
        """
        # Number of occupied lockers.
        m: int = len(occupied)

        # If every locker is occupied, there is no free locker at all.
        # Since a reassignment must move a student from one occupied locker to a currently
        # free locker, no move is possible in this case. The answer is therefore 0.
        if m == n:
            return 0

        # ---------------------------------------------------------------------
        # Step 1: Build the list of free-gap lengths.
        #
        # We think of the occupied lockers as separators. The free lockers form
        # exactly m + 1 segments:
        #
        #   gap[0]   = free lockers before occupied[0]
        #   gap[i]   = free lockers between occupied[i-1] and occupied[i], for 1 <= i <= m-1
        #   gap[m]   = free lockers after occupied[m-1]
        #
        # Example:
        #   n = 12, occupied = [3, 8]
        #   gap[0] = lockers [1,2]      => 2
        #   gap[1] = lockers [4,5,6,7]  => 4
        #   gap[2] = lockers [9,10,11,12] => 4
        #
        # These gaps are enough to reason about every possible move efficiently.
        # ---------------------------------------------------------------------
        gaps: List[int] = [0] * (m + 1)

        # Free lockers before the first occupied locker.
        gaps[0] = occupied[0] - 1

        # Free lockers between consecutive occupied lockers.
        for i in range(1, m):
            gaps[i] = occupied[i] - occupied[i - 1] - 1

        # Free lockers after the last occupied locker.
        gaps[m] = n - occupied[-1]

        # The answer is at least the best existing free segment if we choose to do nothing.
        best: int = max(gaps)

        # ---------------------------------------------------------------------
        # Step 2: Precompute prefix and suffix maximums of gap lengths.
        #
        # Why do we need this?
        # If we remove one occupied locker, we must place that student into some
        # currently free locker somewhere else.
        #
        # For a chosen occupied locker, we want to know:
        #   "Is there any free locker outside the newly merged region where we can
        #    place the moved student?"
        #
        # If yes, then we can keep the entire newly merged region free.
        # If no, then the moved student must be placed inside that merged region,
        # reducing its length by 1.
        #
        # Prefix/suffix maximum arrays let us quickly ask:
        #   "What is the largest gap strictly to the left/right of certain indices?"
        # in O(1) time per occupied locker.
        # ---------------------------------------------------------------------
        prefix_max: List[int] = [0] * (m + 1)
        suffix_max: List[int] = [0] * (m + 1)

        prefix_max[0] = gaps[0]
        for i in range(1, m + 1):
            prefix_max[i] = max(prefix_max[i - 1], gaps[i])

        suffix_max[m] = gaps[m]
        for i in range(m - 1, -1, -1):
            suffix_max[i] = max(suffix_max[i + 1], gaps[i])

        # ---------------------------------------------------------------------
        # Step 3: Try removing each occupied locker once.
        #
        # Suppose we remove occupied[i].
        #
        # Let:
        #   left_gap  = gaps[i]
        #   right_gap = gaps[i + 1]
        #
        # Then freeing occupied[i] connects:
        #   [left free segment] + [this locker itself] + [right free segment]
        #
        # So the newly merged free block has length:
        #   merged = left_gap + 1 + right_gap
        #
        # But we still must place the moved student into a free locker.
        #
        # Case A: There exists at least one free locker outside these two adjacent gaps.
        #         Then we place the student there, and the merged block stays fully free.
        #         Candidate answer = merged
        #
        # Case B: No free locker exists outside these adjacent gaps.
        #         Then the student must be placed somewhere inside the merged block,
        #         consuming one position from it.
        #         Candidate answer = merged - 1 = left_gap + right_gap
        #
        # We compute "largest outside gap" using prefix/suffix maximums:
        #   gaps involved in the merge are gaps[i] and gaps[i+1]
        #   so outside gaps are:
        #       gaps[0..i-1] and gaps[i+2..m]
        # ---------------------------------------------------------------------
        for i in range(m):
            left_gap: int = gaps[i]
            right_gap: int = gaps[i + 1]
            merged: int = left_gap + 1 + right_gap

            # Largest gap strictly to the left of gaps[i].
            max_left_outside: int = prefix_max[i - 1] if i - 1 >= 0 else 0

            # Largest gap strictly to the right of gaps[i + 1].
            max_right_outside: int = suffix_max[i + 2] if i + 2 <= m else 0

            # If this value is positive, then there exists at least one free locker
            # outside the merged region where we can relocate the student.
            outside_free_capacity: int = max(max_left_outside, max_right_outside)

            if outside_free_capacity > 0:
                # We can preserve the full merged free block.
                best = max(best, merged)
            else:
                # No outside free locker exists. The moved student must occupy one
                # locker inside the merged region, so the longest free block from
                # this operation loses exactly one position.
                best = max(best, merged - 1)

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    n1 = 12
    occupied1 = [3, 8]
    result1 = solution.max_consecutive_free_lockers(n1, occupied1)
    print(f"n = {n1}, occupied = {occupied1} -> {result1}")  # Expected: 9

    # Example 2
    n2 = 10
    occupied2 = [2, 5, 9]
    result2 = solution.max_consecutive_free_lockers(n2, occupied2)
    print(f"n = {n2}, occupied = {occupied2} -> {result2}")  # Expected: 6

    # Additional sanity checks
    n3 = 5
    occupied3 = [1, 2, 3, 4, 5]
    result3 = solution.max_consecutive_free_lockers(n3, occupied3)
    print(f"n = {n3}, occupied = {occupied3} -> {result3}")  # Expected: 0

    n4 = 7
    occupied4 = [4]
    result4 = solution.max_consecutive_free_lockers(n4, occupied4)
    print(f"n = {n4}, occupied = {occupied4} -> {result4}")  # Expected: 5

    n5 = 8
    occupied5 = [2, 7]
    result5 = solution.max_consecutive_free_lockers(n5, occupied5)
    print(f"n = {n5}, occupied = {occupied5} -> {result5}")  # Expected: 6