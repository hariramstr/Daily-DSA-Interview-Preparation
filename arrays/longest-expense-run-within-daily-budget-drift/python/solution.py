"""
Title: Longest Expense Run Within Daily Budget Drift

Problem Description:
A finance team tracks daily operating expenses in an integer array expenses, where
expenses[i] is the cost recorded on day i. The team wants to identify the longest
contiguous run of days that looks financially stable. A run is considered stable if
the difference between the highest expense and the lowest expense inside that run is
at most limit.

Your task is to return the length of the longest contiguous subarray of expenses such
that max(expenses[l..r]) - min(expenses[l..r]) <= limit.

This models a realistic monitoring rule: even if expenses fluctuate, the entire window
is acceptable as long as the spread between the largest and smallest values stays
within the allowed budget drift.

You should design an algorithm that works efficiently for large inputs. A brute-force
check of every subarray will be too slow.

Constraints:
- 1 <= expenses.length <= 200000
- 0 <= expenses[i] <= 1000000000
- 0 <= limit <= 1000000000

Example 1:
Input: expenses = [18, 21, 20, 19, 24, 22], limit = 3
Output: 4
Explanation: The longest valid run is [18, 21, 20, 19]. Its maximum is 21 and
minimum is 18, so the difference is 3. Any longer window exceeds the allowed drift.

Example 2:
Input: expenses = [7, 7, 7, 10, 8, 9, 6], limit = 2
Output: 4
Explanation: One longest valid run is [7, 7, 7, 8], with maximum 8 and minimum 7,
so the difference is 1. Therefore the answer is 4.
"""

from collections import deque
from typing import Deque, List


class Solution:
    def longestSubarray(self, expenses: List[int], limit: int) -> int:
        """
        Find the length of the longest contiguous subarray where the difference
        between the maximum and minimum values is at most limit.

        Args:
            expenses: List of daily expenses.
            limit: Maximum allowed difference between highest and lowest expense
                inside a valid window.

        Returns:
            The maximum length of a stable contiguous run.

        Time complexity:
            O(n), where n is the length of expenses.
            Each element is added to and removed from each deque at most once.

        Space complexity:
            O(n) in the worst case for the deques.
        """
        # We use the classic "sliding window" technique:
        #
        # - Maintain a window [left, right] that always tries to stay valid.
        # - Expand the window by moving "right" one step at a time.
        # - If the window becomes invalid, shrink it from the left until it is valid again.
        #
        # The challenge is checking the current window's minimum and maximum quickly.
        # A naive approach would scan the whole window every time, which would be too slow.
        #
        # To solve that efficiently, we use two monotonic deques:
        #
        # 1) max_deque:
        #    - Stores values in decreasing order.
        #    - The front always holds the maximum value in the current window.
        #
        # 2) min_deque:
        #    - Stores values in increasing order.
        #    - The front always holds the minimum value in the current window.
        #
        # Why deques?
        # - We need fast insertion at the back.
        # - We need fast removal from the front when elements leave the window.
        # - We also need to discard "worse" candidates from the back to preserve monotonic order.
        #
        # This gives us O(1) amortized work per element.

        max_deque: Deque[int] = deque()
        min_deque: Deque[int] = deque()

        # "left" marks the start of the current sliding window.
        left: int = 0

        # This will store the best (largest) valid window length seen so far.
        best_length: int = 0

        # Move "right" across the array, expanding the window one element at a time.
        for right, value in enumerate(expenses):
            # ------------------------------------------------------------
            # Step 1: Insert the new value into max_deque
            # ------------------------------------------------------------
            # max_deque must stay in decreasing order.
            #
            # If the new value is larger than elements at the back,
            # those smaller elements can never become the maximum of this
            # window or any future window that also includes the new value.
            #
            # So we remove them from the back.
            while max_deque and max_deque[-1] < value:
                max_deque.pop()

            # After removing smaller trailing values, append the new value.
            max_deque.append(value)

            # ------------------------------------------------------------
            # Step 2: Insert the new value into min_deque
            # ------------------------------------------------------------
            # min_deque must stay in increasing order.
            #
            # If the new value is smaller than elements at the back,
            # those larger elements can never become the minimum of this
            # window or any future window that also includes the new value.
            #
            # So we remove them from the back.
            while min_deque and min_deque[-1] > value:
                min_deque.pop()

            # After removing larger trailing values, append the new value.
            min_deque.append(value)

            # ------------------------------------------------------------
            # Step 3: Shrink the window while it is invalid
            # ------------------------------------------------------------
            # The window is invalid if:
            # current_max - current_min > limit
            #
            # Since the fronts of the deques always hold the current max and min,
            # we can check validity in O(1) time.
            while max_deque[0] - min_deque[0] > limit:
                # The element leaving the window is expenses[left].
                outgoing_value: int = expenses[left]

                # If the outgoing value is exactly the current maximum,
                # it will be sitting at the front of max_deque and must be removed.
                if max_deque[0] == outgoing_value:
                    max_deque.popleft()

                # If the outgoing value is exactly the current minimum,
                # it will be sitting at the front of min_deque and must be removed.
                if min_deque[0] == outgoing_value:
                    min_deque.popleft()

                # Move the left boundary rightward to shrink the window.
                left += 1

            # ------------------------------------------------------------
            # Step 4: Update the best answer
            # ------------------------------------------------------------
            # At this point, the window [left, right] is guaranteed valid.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        return best_length


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    expenses_1: List[int] = [18, 21, 20, 19, 24, 22]
    limit_1: int = 3
    result_1: int = solution.longestSubarray(expenses_1, limit_1)
    print("Example 1 Result:", result_1)  # Expected: 4

    # Example 2
    expenses_2: List[int] = [7, 7, 7, 10, 8, 9, 6]
    limit_2: int = 2
    result_2: int = solution.longestSubarray(expenses_2, limit_2)
    print("Example 2 Result:", result_2)  # Expected: 4

    # Additional quick checks
    expenses_3: List[int] = [1]
    limit_3: int = 0
    result_3: int = solution.longestSubarray(expenses_3, limit_3)
    print("Additional Check 1:", result_3)  # Expected: 1

    expenses_4: List[int] = [8, 2, 4, 7]
    limit_4: int = 4
    result_4: int = solution.longestSubarray(expenses_4, limit_4)
    print("Additional Check 2:", result_4)  # Expected: 2