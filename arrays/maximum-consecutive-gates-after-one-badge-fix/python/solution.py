"""
Title: Maximum Consecutive Gates After One Badge Fix

Problem Description:
A security hallway has gates numbered from 1 to n. You are given a sorted integer
array blocked containing the gate numbers that are currently blocked due to badge
scanner failures. All other gates are open. You are allowed to repair at most one
blocked gate, which means removing at most one value from blocked. After the repair,
return the maximum number of consecutive open gates anywhere in the hallway.

For example, if gates 4 and 8 are blocked in a hallway of 10 gates, then the open
segments are [1,2,3], [5,6,7], and [9,10]. Repairing gate 4 merges the first two
segments into [1,2,3,4,5,6,7], which has length 7.

Your task is to compute the largest possible length of a consecutive open segment
after repairing at most one blocked gate. If blocked is empty, then all gates are
already open. If all gates are blocked, repairing one gate creates a segment of
length 1.

Constraints:
- 1 <= n <= 10^9
- 0 <= blocked.length <= 2 * 10^5
- 1 <= blocked[i] <= n
- blocked is strictly increasing
"""

from typing import List


class Solution:
    def max_consecutive_open_gates(self, n: int, blocked: List[int]) -> int:
        """
        Compute the maximum length of a consecutive open-gate segment after repairing
        at most one blocked gate.

        The key idea:
        - Without any repair, open gates form segments between blocked gates.
        - Repairing one blocked gate can merge:
            left open segment + repaired gate + right open segment
        - For each blocked gate, compute the size of the open segment immediately
          to its left and immediately to its right, then combine them with +1 for
          the repaired gate itself.

        Args:
            n: Total number of gates numbered from 1 to n.
            blocked: Sorted list of blocked gate numbers.

        Returns:
            The maximum possible length of a consecutive open segment after repairing
            at most one blocked gate.

        Time complexity:
            O(m), where m = len(blocked)

        Space complexity:
            O(1) extra space, ignoring the input list
        """
        # If there are no blocked gates, then every gate from 1 to n is already open.
        # Since we are allowed to repair "at most one" blocked gate, we do not need
        # to do anything. The entire hallway is one open segment of length n.
        if not blocked:
            return n

        # We will track the best answer found so far.
        #
        # We initialize it to 0 and update it in two ways:
        # 1. Consider existing open segments even if we choose not to repair anything.
        # 2. Consider repairing each blocked gate and merging the neighboring open parts.
        best: int = 0

        # ------------------------------------------------------------
        # Step 1: Evaluate all currently open segments without repair.
        # ------------------------------------------------------------
        #
        # Why do this?
        # Because the problem says "repair at most one blocked gate", not "must repair".
        # In some cases, the best segment may already exist without any repair.
        #
        # Open segments are:
        # - Before the first blocked gate
        # - Between consecutive blocked gates
        # - After the last blocked gate
        #
        # Example:
        # n = 10, blocked = [4, 8]
        # Open segments:
        # [1,2,3] length 3
        # [5,6,7] length 3
        # [9,10] length 2

        # Segment before the first blocked gate:
        # Gates 1 through blocked[0] - 1 are open.
        best = max(best, blocked[0] - 1)

        # Segments between blocked gates:
        # If blocked[i-1] and blocked[i] are blocked, then the open gates between them
        # are from blocked[i-1] + 1 to blocked[i] - 1.
        # The count is blocked[i] - blocked[i-1] - 1.
        for i in range(1, len(blocked)):
            best = max(best, blocked[i] - blocked[i - 1] - 1)

        # Segment after the last blocked gate:
        # Gates blocked[-1] + 1 through n are open.
        best = max(best, n - blocked[-1])

        # ------------------------------------------------------------
        # Step 2: Try repairing each blocked gate exactly once.
        # ------------------------------------------------------------
        #
        # If we repair blocked[i], then that gate becomes open.
        # The new merged segment length is:
        #
        #   left_open + 1 + right_open
        #
        # where:
        # - left_open  = number of consecutive open gates immediately before blocked[i]
        # - right_open = number of consecutive open gates immediately after blocked[i]
        #
        # How do we compute left_open?
        # - If i == 0, there is no blocked gate to the left, so the open run extends
        #   from gate 1 to blocked[i] - 1, length = blocked[i] - 1.
        # - Otherwise, the previous blocked gate is blocked[i - 1], so the open run
        #   immediately to the left is from blocked[i - 1] + 1 to blocked[i] - 1,
        #   length = blocked[i] - blocked[i - 1] - 1.
        #
        # How do we compute right_open?
        # - If i == len(blocked) - 1, there is no blocked gate to the right, so the
        #   open run extends from blocked[i] + 1 to n, length = n - blocked[i].
        # - Otherwise, the next blocked gate is blocked[i + 1], so the open run
        #   immediately to the right is from blocked[i] + 1 to blocked[i + 1] - 1,
        #   length = blocked[i + 1] - blocked[i] - 1.
        #
        # Then merged_length = left_open + 1 + right_open
        #
        # This formula is correct because repairing exactly one blocked gate can only
        # connect the open segment on its left and the open segment on its right,
        # with the repaired gate itself sitting between them.

        m: int = len(blocked)

        for i in range(m):
            # Compute the open segment immediately to the left of blocked[i].
            if i == 0:
                left_open: int = blocked[i] - 1
            else:
                left_open = blocked[i] - blocked[i - 1] - 1

            # Compute the open segment immediately to the right of blocked[i].
            if i == m - 1:
                right_open: int = n - blocked[i]
            else:
                right_open = blocked[i + 1] - blocked[i] - 1

            # If we repair blocked[i], we merge:
            # left open run + repaired gate + right open run
            merged_length: int = left_open + 1 + right_open

            # Update the best answer if this repair creates a longer segment.
            best = max(best, merged_length)

        return best


if __name__ == "__main__":
    solution = Solution()

    # Sample 1 from the prompt
    n1 = 10
    blocked1 = [4, 8]
    result1 = solution.max_consecutive_open_gates(n1, blocked1)
    print(f"n = {n1}, blocked = {blocked1} -> {result1}")  # Expected: 7

    # Sample 2 from the prompt
    n2 = 12
    blocked2 = [2, 3, 9]
    result2 = solution.max_consecutive_open_gates(n2, blocked2)
    print(f"n = {n2}, blocked = {blocked2} -> {result2}")  # Expected: 6

    # Additional checks

    # No blocked gates: all gates are already open
    n3 = 5
    blocked3: List[int] = []
    result3 = solution.max_consecutive_open_gates(n3, blocked3)
    print(f"n = {n3}, blocked = {blocked3} -> {result3}")  # Expected: 5

    # All gates blocked: repairing one gate creates a segment of length 1
    n4 = 4
    blocked4 = [1, 2, 3, 4]
    result4 = solution.max_consecutive_open_gates(n4, blocked4)
    print(f"n = {n4}, blocked = {blocked4} -> {result4}")  # Expected: 1

    # Single blocked gate in the middle: repairing it opens the whole hallway
    n5 = 7
    blocked5 = [4]
    result5 = solution.max_consecutive_open_gates(n5, blocked5)
    print(f"n = {n5}, blocked = {blocked5} -> {result5}")  # Expected: 7