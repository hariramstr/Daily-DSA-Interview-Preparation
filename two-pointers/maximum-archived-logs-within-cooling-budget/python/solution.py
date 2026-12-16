"""
Title: Maximum Archived Logs Within Cooling Budget

Problem Description:
A data center archives logs in chronological order. The i-th log produces heat heat[i]
when compressed. To avoid overheating, the archive system may only process a contiguous
block of logs if the total cooling cost of that block does not exceed a given budget B.

For any chosen contiguous block heat[l..r], define its cooling cost as:

    (r - l + 1) * max(heat[l..r]) + sum(heat[l..r])

In other words, the system pays a baseline cooling charge equal to the block length
multiplied by the maximum heat inside the block, plus the sum of all heat values in
the block.

Your task is to return the maximum number of consecutive logs that can be archived
without exceeding the cooling budget B.

Constraints:
- 1 <= heat.length <= 200000
- 1 <= heat[i] <= 10^9
- 1 <= B <= 10^18
- The answer must be computed in better than O(n^2) time.

Examples:
1)
Input: heat = [3, 1, 4, 2], B = 16
Output: 2

2)
Input: heat = [5, 5, 5], B = 20
Output: 2
"""

from collections import deque
from typing import Deque, List


class Solution:
    def maximum_archived_logs(self, heat: List[int], budget: int) -> int:
        """
        Return the maximum length of a contiguous subarray whose cooling cost
        does not exceed the given budget.

        The cooling cost of a window heat[left..right] is:
            window_length * max(window) + sum(window)

        This method uses a sliding window (two pointers) plus a monotonic deque:
        - The sliding window lets us expand to the right and shrink from the left.
        - The monotonic deque lets us query the maximum value in the current window
          in O(1) amortized time.

        Args:
            heat: List of heat values for each log.
            budget: Maximum allowed cooling cost.

        Returns:
            The maximum valid contiguous window length.

        Time Complexity:
            O(n), where n is len(heat). Each element is added to and removed from
            the deque at most once, and each pointer moves only forward.

        Space Complexity:
            O(n) in the worst case for the deque.
        """
        # This deque will store indices of elements in the current window.
        #
        # Important invariant:
        # - The heat values at these indices are kept in decreasing order.
        # - Therefore, the front of the deque always holds the index of the
        #   maximum element in the current window.
        #
        # Why store indices instead of values?
        # - When the left side of the window moves forward, we need to know
        #   whether the current maximum has fallen out of the window.
        # - Indices make that check easy.
        max_deque: Deque[int] = deque()

        # Left boundary of the sliding window.
        left: int = 0

        # Running sum of the current window.
        # Keeping this updated avoids recomputing sums repeatedly.
        window_sum: int = 0

        # Best answer found so far.
        best: int = 0

        # Expand the window by moving 'right' from left to right across the array.
        for right, value in enumerate(heat):
            # Add the new element into the running sum because it is now part
            # of the current window [left..right].
            window_sum += value

            # Maintain the deque in decreasing order of heat values.
            #
            # If the new value is greater than or equal to values at the back,
            # those smaller/equal values can never become the maximum for any
            # future window that includes this new value, because:
            # - the new value is to the right
            # - the new value is at least as large
            #
            # So we remove them from the back.
            while max_deque and heat[max_deque[-1]] <= value:
                max_deque.pop()

            # Add the current index to the deque.
            max_deque.append(right)

            # Now the window may be invalid (cost > budget), so we shrink it
            # from the left until it becomes valid again.
            #
            # Current cost formula:
            #   length * maximum + sum
            #
            # where:
            #   length = right - left + 1
            #   maximum = heat[max_deque[0]]
            while max_deque:
                window_length: int = right - left + 1
                current_max: int = heat[max_deque[0]]
                current_cost: int = window_length * current_max + window_sum

                # If the current window is within budget, we stop shrinking.
                if current_cost <= budget:
                    break

                # Otherwise, remove heat[left] from the window sum because
                # we are about to move the left boundary forward.
                window_sum -= heat[left]

                # If the outgoing left index is exactly the maximum index stored
                # at the front of the deque, it is no longer inside the window,
                # so we must remove it from the deque as well.
                if max_deque and max_deque[0] == left:
                    max_deque.popleft()

                # Move the left boundary rightward to shrink the window.
                left += 1

            # At this point, the window [left..right] is valid.
            # Update the best answer with its length.
            best = max(best, right - left + 1)

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    heat1: List[int] = [3, 1, 4, 2]
    budget1: int = 16
    result1: int = solution.maximum_archived_logs(heat1, budget1)
    print(f"heat = {heat1}, B = {budget1} -> {result1}")  # Expected: 2

    # Example 2
    heat2: List[int] = [5, 5, 5]
    budget2: int = 20
    result2: int = solution.maximum_archived_logs(heat2, budget2)
    print(f"heat = {heat2}, B = {budget2} -> {result2}")  # Expected: 2

    # Additional quick checks
    heat3: List[int] = [1]
    budget3: int = 2
    result3: int = solution.maximum_archived_logs(heat3, budget3)
    print(f"heat = {heat3}, B = {budget3} -> {result3}")  # Expected: 1

    heat4: List[int] = [10, 1, 1]
    budget4: int = 5
    result4: int = solution.maximum_archived_logs(heat4, budget4)
    print(f"heat = {heat4}, B = {budget4} -> {result4}")  # Expected: 0