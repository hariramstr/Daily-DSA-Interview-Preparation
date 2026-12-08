"""
Title: Maximum Consecutive Days After Ignoring One Outlier Expense

Problem Description:
You are given an integer array expenses where expenses[i] is the amount spent on day i,
and an integer budget. A finance team wants to analyze the longest consecutive period
of days whose total spending stays within the given budget. However, they are allowed
to mark at most one day inside that period as an outlier and ignore that single day's
expense when computing the total.

Formally, for any contiguous subarray expenses[l..r], define its adjusted cost as:
- the sum of all values in that subarray minus the maximum value in that subarray,
  if you choose to ignore one day, or
- just the normal sum, if you choose not to ignore any day.

The goal is to return the maximum length of a contiguous subarray whose adjusted cost
is less than or equal to budget.

Constraints:
- 1 <= expenses.length <= 200000
- 0 <= expenses[i] <= 1000000000
- 0 <= budget <= 100000000000000
- The answer must be computed efficiently for large inputs.

Examples:
1) expenses = [4, 2, 10, 3, 1], budget = 8
   Output: 4

2) expenses = [7, 1, 2, 9, 2], budget = 5
   Output: 3
"""

from collections import deque
from typing import Deque, List


class Solution:
    def max_consecutive_days(self, expenses: List[int], budget: int) -> int:
        """
        Return the maximum length of a contiguous subarray whose adjusted cost
        is at most the given budget.

        The adjusted cost of a window is the minimum possible cost after optionally
        ignoring at most one expense inside the window. Since all expenses are
        non-negative, the best possible ignored day is always the maximum expense
        in the window. Therefore:

            adjusted_cost = window_sum - window_max

        This formula also naturally covers the "ignore nothing" option:
        - For a single-element window, adjusted_cost becomes 0, which is valid because
          ignoring that one day is allowed.
        - For larger windows with non-negative values, removing the maximum gives the
          smallest possible cost, so if that is within budget, the window is valid.

        We use a sliding window with:
        - a running sum of the current window
        - a monotonic decreasing deque storing indices of values, so the front always
          gives the maximum value in the current window

        Args:
            expenses: List of daily expenses.
            budget: Maximum allowed adjusted cost.

        Returns:
            The maximum valid window length.

        Time complexity:
            O(n), where n is the length of expenses.
            Each index is added to and removed from the deque at most once.

        Space complexity:
            O(n) in the worst case for the deque.
        """
        # This deque will store indices of elements in the current window.
        #
        # Important invariant:
        # - The values corresponding to these indices are kept in decreasing order.
        # - Therefore, the front of the deque always points to the maximum value
        #   inside the current sliding window.
        #
        # Why store indices instead of values?
        # - Because when the left side of the window moves forward, we need to know
        #   whether the current maximum has fallen out of the window.
        # - Indices let us efficiently remove outdated elements.
        max_deque: Deque[int] = deque()

        # Left boundary of the sliding window.
        left: int = 0

        # Running sum of the current window expenses[left..right].
        window_sum: int = 0

        # Best answer found so far.
        best_length: int = 0

        # Expand the window one element at a time by moving 'right'.
        for right, value in enumerate(expenses):
            # Add the new value into the running sum because it is now part of the window.
            window_sum += value

            # Maintain the deque in decreasing order of expense values.
            #
            # If the new value is greater than or equal to values at the back,
            # those smaller/equal values can never become the maximum while the new
            # value remains in the window, so we remove them.
            #
            # This is the standard monotonic queue technique for window maximum.
            while max_deque and expenses[max_deque[-1]] <= value:
                max_deque.pop()

            # Add the current index to the deque.
            max_deque.append(right)

            # Now shrink the window from the left while it is invalid.
            #
            # A window is valid if:
            #     window_sum - window_max <= budget
            #
            # where window_max is expenses[max_deque[0]].
            #
            # Because all values are non-negative, removing the maximum gives the
            # smallest possible adjusted cost after ignoring at most one day.
            while max_deque and window_sum - expenses[max_deque[0]] > budget:
                # Before moving left forward, remove expenses[left] from the sum
                # because that element is leaving the window.
                window_sum -= expenses[left]

                # If the outgoing index is exactly the one at the front of the deque,
                # it means the current maximum is leaving the window too, so remove it.
                if max_deque[0] == left:
                    max_deque.popleft()

                # Advance the left boundary to complete the shrink step.
                left += 1

            # At this point, the window [left..right] is valid.
            current_length: int = right - left + 1

            # Update the best answer if this valid window is longer.
            if current_length > best_length:
                best_length = current_length

        return best_length


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    expenses_1: List[int] = [4, 2, 10, 3, 1]
    budget_1: int = 8
    result_1: int = solution.max_consecutive_days(expenses_1, budget_1)
    print("Example 1 result:", result_1)  # Expected: 4

    # Example 2
    expenses_2: List[int] = [7, 1, 2, 9, 2]
    budget_2: int = 5
    result_2: int = solution.max_consecutive_days(expenses_2, budget_2)
    print("Example 2 result:", result_2)  # Expected: 3

    # Additional quick checks
    expenses_3: List[int] = [5]
    budget_3: int = 0
    result_3: int = solution.max_consecutive_days(expenses_3, budget_3)
    print("Single day result:", result_3)  # Expected: 1

    expenses_4: List[int] = [1, 1, 1, 1]
    budget_4: int = 2
    result_4: int = solution.max_consecutive_days(expenses_4, budget_4)
    print("Uniform expenses result:", result_4)  # Expected: 3 or 4? Let's verify:
    # For length 4, sum=4, max=1, adjusted=3 > 2, so invalid.
    # For length 3, sum=3, max=1, adjusted=2, so valid.
    # Therefore expected: 3