"""
Title: Maximize Docked Boats Before Tide Crossing

Problem Description:
A marina has a narrow docking channel that can safely handle at most two boats
entering side-by-side during the same tide window. You are given an array
`boats` where `boats[i]` is the width of the `i`th boat, and an integer
`channelWidth` representing the maximum combined width that can pass together
in one window.

Each tide window can be used in one of two ways:
1. One boat enters alone, or
2. Two different boats enter together if their total width is less than or
   equal to `channelWidth`.

Your task is to determine the minimum number of tide windows required to dock
all boats.

The marina manager may reorder the boats in any way before scheduling windows.
This means we are free to sort and pair boats optimally.

Key idea:
- Sort the boat widths.
- Use two pointers:
  - One pointer at the lightest remaining boat.
  - One pointer at the widest remaining boat.
- Always try to pair the widest remaining boat with the lightest remaining boat.
  If they fit together, use one window for both.
  If they do not fit, the widest boat must go alone.

This greedy strategy is optimal and runs efficiently.
"""

from typing import List


class Solution:
    def numRescueBoats(self, boats: List[int], channelWidth: int) -> int:
        """
        Compute the minimum number of tide windows needed to dock all boats.

        The algorithm sorts the boat widths and then uses a two-pointer greedy
        strategy:
        - Try to pair the smallest remaining boat with the largest remaining boat.
        - If they fit within the channel width, dock them together.
        - Otherwise, the largest boat must dock alone.

        Args:
            boats: A list of boat widths.
            channelWidth: The maximum total width allowed in one tide window.

        Returns:
            The minimum number of tide windows required.

        Time complexity:
            O(n log n), due to sorting.

        Space complexity:
            O(1) extra space beyond the sort (ignoring Python's internal sorting
            implementation details).
        """
        # Step 1: Sort the boats so we can make smart pairing decisions.
        #
        # Why sorting helps:
        # - After sorting, the smallest boat is at the left side.
        # - The largest boat is at the right side.
        # - The largest boat is the hardest one to pair, so we should decide its
        #   fate first.
        # - If the smallest boat cannot fit with the largest boat, then no other
        #   boat can fit with the largest boat either, because every other boat
        #   is at least as large as the smallest one.
        boats.sort()

        # `left` points to the lightest remaining boat.
        left: int = 0

        # `right` points to the heaviest/widest remaining boat.
        right: int = len(boats) - 1

        # This will count how many tide windows we use.
        windows: int = 0

        # Step 2: Process boats until all have been assigned to a window.
        #
        # We continue while there are still unassigned boats between `left` and `right`.
        while left <= right:
            # Every iteration will use exactly one tide window.
            #
            # Why?
            # - At minimum, the largest remaining boat at index `right` must be
            #   assigned now.
            # - It either goes alone, or it goes together with the smallest
            #   remaining boat.
            windows += 1

            # Case A: Only one boat remains.
            #
            # If `left == right`, there is exactly one unassigned boat left.
            # It must use one final window by itself.
            if left == right:
                break

            # Step 3: Check whether the smallest and largest remaining boats can pair.
            #
            # This is the greedy choice:
            # - We always try to save space by pairing the largest boat with the
            #   smallest possible partner.
            # - If this works, it is safe and optimal.
            # - If it does not work, the largest boat cannot pair with anyone.
            if boats[left] + boats[right] <= channelWidth:
                # They fit together, so both boats are assigned in this window.
                left += 1
                right -= 1
            else:
                # They do not fit together.
                #
                # Important reasoning:
                # Since `boats[left]` is the smallest remaining boat, any other
                # candidate partner would be larger or equal. Therefore, the
                # largest boat cannot pair with any remaining boat.
                #
                # So the largest boat must go alone in this window.
                right -= 1

        return windows


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    boats_1: List[int] = [3, 5, 3, 4]
    channel_width_1: int = 5
    result_1: int = solution.numRescueBoats(boats_1, channel_width_1)
    print("Example 1 result:", result_1)  # Expected: 4

    # Example 2
    # The problem statement contains a correction in the explanation.
    # For input [2, 2, 3, 4] with limit 5:
    # - Pair 2 and 3 => one window
    # - 2 alone => one window
    # - 4 alone => one window
    # Total = 3
    boats_2: List[int] = [2, 2, 3, 4]
    channel_width_2: int = 5
    result_2: int = solution.numRescueBoats(boats_2, channel_width_2)
    print("Example 2 result:", result_2)  # Expected: 3

    # Example 3
    # The problem statement also contains a correction here.
    # For input [1, 2, 2, 3] with limit 3:
    # - Pair 1 and 2 => one window
    # - 2 alone => one window
    # - 3 alone => one window
    # Total = 3
    boats_3: List[int] = [1, 2, 2, 3]
    channel_width_3: int = 3
    result_3: int = solution.numRescueBoats(boats_3, channel_width_3)
    print("Example 3 result:", result_3)  # Expected: 3

    # Additional check mentioned in the statement:
    boats_4: List[int] = [1, 1, 2, 2]
    channel_width_4: int = 3
    result_4: int = solution.numRescueBoats(boats_4, channel_width_4)
    print("Additional example result:", result_4)  # Expected: 2