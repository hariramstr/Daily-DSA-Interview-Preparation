"""
Title: Minimum Removals to Fit a Two-Ended Cargo Ramp

Problem Description:
A loading team needs to place a contiguous block of cargo containers onto a special ramp.
The ramp can be adjusted only at its two ends: one support sets the minimum allowed
container height and the other sets the maximum allowed container height. For safety,
the tallest and shortest containers in the chosen block must differ by at most limit.

You are given an integer array heights, where heights[i] is the height of the i-th
container in a fixed loading order. You may remove containers only from the left end
or the right end of the array, one at a time, until the remaining containers form a
contiguous block. Your task is to return the minimum total number of removals needed
so that in the remaining block:

max(remaining) - min(remaining) <= limit

If the original array already satisfies the condition, the answer is 0. If only one
container remains, it is always valid.

This is not the same as choosing any subsequence: the remaining containers must stay
contiguous after trimming from the two ends only. A correct solution is expected to
handle very large inputs efficiently.

Constraints:
- 1 <= heights.length <= 200000
- 0 <= heights[i] <= 1000000000
- 0 <= limit <= 1000000000

Example 1:
Input: heights = [8, 1, 4, 7, 6], limit = 3
Output: 2
Explanation: Remove 8 from the left and 1 from the left. The remaining block is
[4, 7, 6], where max - min = 7 - 4 = 3, so it is valid. No solution with only
1 removal exists.

Example 2:
Input: heights = [10, 3, 5, 6, 12, 8, 9], limit = 4
Output: 3
Explanation: One optimal choice is to remove 10 from the left and 8, 9 from the right,
leaving [3, 5, 6, 12], which is not valid, so that does not work. A valid optimal
trimming is removing 10 from the left, then 3 from the left, then 12 from the right,
leaving [5, 6, 8, 9], where max - min = 9 - 5 = 4. Thus the minimum number of removals
is 3.

Goal:
Compute the minimum removals required.
"""

from collections import deque
from typing import Deque, List


class Solution:
    def minimum_removals(self, heights: List[int], limit: int) -> int:
        """
        Compute the minimum number of removals from the left and/or right ends
        so that the remaining contiguous block satisfies:
        max(block) - min(block) <= limit.

        The key observation is:
        removing items only from the two ends means the final remaining containers
        must form some contiguous subarray of the original array.

        Therefore:
        - We want to find the longest contiguous subarray whose max - min <= limit.
        - If that longest valid subarray has length L, then we can keep those L items
          and remove everything else.
        - Minimum removals = n - L.

        Args:
            heights: List of container heights.
            limit: Maximum allowed difference between the tallest and shortest
                   container in the remaining block.

        Returns:
            The minimum total number of removals.

        Time complexity:
            O(n), where n is the length of heights.
            Each index is added to and removed from each deque at most once.

        Space complexity:
            O(n) in the worst case for the deques.
        """
        n: int = len(heights)

        # These two deques are the heart of the sliding window solution.
        #
        # max_deque:
        #   - Stores indices of elements in decreasing order of values.
        #   - The front always points to the maximum value in the current window.
        #
        # min_deque:
        #   - Stores indices of elements in increasing order of values.
        #   - The front always points to the minimum value in the current window.
        #
        # Why store indices instead of values?
        # Because when the left side of the window moves forward, we need to know
        # whether the element leaving the window is currently sitting at the front
        # of one of the deques. Indices let us check that directly.
        max_deque: Deque[int] = deque()
        min_deque: Deque[int] = deque()

        # left marks the beginning of the current sliding window [left, right].
        left: int = 0

        # best_length stores the length of the longest valid window found so far.
        best_length: int = 0

        # We expand the window one element at a time by moving right from 0 to n - 1.
        for right in range(n):
            current_value: int = heights[right]

            # ---------------------------------------------------------------
            # Step 1: Insert heights[right] into max_deque
            # ---------------------------------------------------------------
            # We want max_deque values to stay in decreasing order.
            # If the new value is greater than or equal to values at the back,
            # those smaller values can never become the maximum while the new
            # value remains in the window, so we remove them.
            while max_deque and heights[max_deque[-1]] <= current_value:
                max_deque.pop()
            max_deque.append(right)

            # ---------------------------------------------------------------
            # Step 2: Insert heights[right] into min_deque
            # ---------------------------------------------------------------
            # We want min_deque values to stay in increasing order.
            # If the new value is smaller than or equal to values at the back,
            # those larger values can never become the minimum while the new
            # value remains in the window, so we remove them.
            while min_deque and heights[min_deque[-1]] >= current_value:
                min_deque.pop()
            min_deque.append(right)

            # ---------------------------------------------------------------
            # Step 3: Shrink the window from the left until it becomes valid
            # ---------------------------------------------------------------
            # The current window is invalid if:
            #   max(window) - min(window) > limit
            #
            # Thanks to the deques:
            #   max(window) is heights[max_deque[0]]
            #   min(window) is heights[min_deque[0]]
            #
            # If invalid, we move left forward by one step at a time.
            # While doing that, if the outgoing index equals the front of one
            # of the deques, we remove it because it is no longer inside the window.
            while heights[max_deque[0]] - heights[min_deque[0]] > limit:
                # If the leftmost index is currently the maximum, remove it.
                if max_deque[0] == left:
                    max_deque.popleft()

                # If the leftmost index is currently the minimum, remove it.
                if min_deque[0] == left:
                    min_deque.popleft()

                # Actually move the left boundary of the window.
                left += 1

            # ---------------------------------------------------------------
            # Step 4: Record the best valid window length
            # ---------------------------------------------------------------
            # At this point, the window [left, right] is guaranteed valid.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        # If we can keep the longest valid contiguous block of size best_length,
        # then all other elements must be removed from the two ends.
        return n - best_length

    def minRemovals(self, heights: List[int], limit: int) -> int:
        """
        Compatibility wrapper using an alternative method name.

        Args:
            heights: List of container heights.
            limit: Maximum allowed difference between max and min in the kept block.

        Returns:
            The minimum total number of removals.

        Time complexity:
            O(n)

        Space complexity:
            O(n)
        """
        return self.minimum_removals(heights, limit)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    heights1: List[int] = [8, 1, 4, 7, 6]
    limit1: int = 3
    result1: int = solution.minimum_removals(heights1, limit1)
    print("Example 1:")
    print("heights =", heights1)
    print("limit =", limit1)
    print("Minimum removals =", result1)
    print("Expected = 2")
    print()

    # Example 2
    heights2: List[int] = [10, 3, 5, 6, 12, 8, 9]
    limit2: int = 4
    result2: int = solution.minimum_removals(heights2, limit2)
    print("Example 2:")
    print("heights =", heights2)
    print("limit =", limit2)
    print("Minimum removals =", result2)
    print("Expected = 3")
    print()

    # Additional simple checks
    heights3: List[int] = [5]
    limit3: int = 0
    result3: int = solution.minimum_removals(heights3, limit3)
    print("Additional Test 1:")
    print("heights =", heights3)
    print("limit =", limit3)
    print("Minimum removals =", result3)
    print("Expected = 0")
    print()

    heights4: List[int] = [1, 2, 3, 4]
    limit4: int = 10
    result4: int = solution.minimum_removals(heights4, limit4)
    print("Additional Test 2:")
    print("heights =", heights4)
    print("limit =", limit4)
    print("Minimum removals =", result4)
    print("Expected = 0")
    print()

    heights5: List[int] = [1, 10, 1, 10, 1]
    limit5: int = 0
    result5: int = solution.minimum_removals(heights5, limit5)
    print("Additional Test 3:")
    print("heights =", heights5)
    print("limit =", limit5)
    print("Minimum removals =", result5)
    print("Expected = 4")