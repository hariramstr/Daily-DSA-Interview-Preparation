"""
Title: Longest Workout Segment With Bounded Pace Drift

Problem Description:
You are given an array `pace` where `pace[i]` is the number of seconds per kilometer
recorded for the `i`-th minute of a runner's workout. A coach considers a contiguous
segment of the workout to be consistent if the difference between the slowest pace and
the fastest pace inside that segment is at most `limit` seconds.

For a segment `pace[l..r]`, it is valid if:
    max(pace[l..r]) - min(pace[l..r]) <= limit

Your task is to return the length of the longest contiguous segment that is consistent.

This is a classic sliding window problem where we must efficiently maintain the minimum
and maximum values inside the current window while expanding and shrinking the window.

Constraints:
- 1 <= pace.length <= 100000
- 1 <= pace[i] <= 1000000000
- 0 <= limit <= 1000000000
"""

from collections import deque
from typing import Deque, List


class Solution:
    def longest_consistent_segment(self, pace: List[int], limit: int) -> int:
        """
        Return the maximum length of a contiguous segment where max - min <= limit.

        Args:
            pace: List of pace values, where each value represents seconds per kilometer.
            limit: Maximum allowed difference between the largest and smallest pace
                inside a valid segment.

        Returns:
            The length of the longest valid contiguous segment.

        Time complexity:
            O(n), because each element is added to and removed from each deque at most once.

        Space complexity:
            O(n) in the worst case for the deques.
        """
        # We use two monotonic deques:
        #
        # 1. min_deque:
        #    - Stores values in increasing order.
        #    - The front always contains the minimum value in the current window.
        #
        # 2. max_deque:
        #    - Stores values in decreasing order.
        #    - The front always contains the maximum value in the current window.
        #
        # Why deques?
        # A deque lets us efficiently:
        # - append new elements at the right
        # - remove outdated elements from the left
        # - maintain monotonic order by popping from the right
        #
        # This gives us O(1) amortized work per element, which is necessary for large input.
        min_deque: Deque[int] = deque()
        max_deque: Deque[int] = deque()

        # `left` is the left boundary of our sliding window.
        # We will expand the window by moving `right` from left to right,
        # and shrink from the left whenever the window becomes invalid.
        left: int = 0

        # This will store the best (largest) valid window length found so far.
        best: int = 0

        # Iterate through the array using `right` as the right boundary of the window.
        for right, value in enumerate(pace):
            # ------------------------------------------------------------
            # Step 1: Add the new value into the min_deque.
            # ------------------------------------------------------------
            # We want min_deque to remain increasing.
            # If the last element is larger than the current value,
            # it can never be the minimum for this or any future window
            # that also includes the current value, so we remove it.
            while min_deque and min_deque[-1] > value:
                min_deque.pop()
            min_deque.append(value)

            # ------------------------------------------------------------
            # Step 2: Add the new value into the max_deque.
            # ------------------------------------------------------------
            # We want max_deque to remain decreasing.
            # If the last element is smaller than the current value,
            # it can never be the maximum for this or any future window
            # that also includes the current value, so we remove it.
            while max_deque and max_deque[-1] < value:
                max_deque.pop()
            max_deque.append(value)

            # ------------------------------------------------------------
            # Step 3: Shrink the window while it is invalid.
            # ------------------------------------------------------------
            # The current window is pace[left..right].
            # It is invalid if current_max - current_min > limit.
            #
            # current_min is min_deque[0]
            # current_max is max_deque[0]
            #
            # If invalid, we move `left` forward by one.
            # But before moving left, if the outgoing value equals the front
            # of one of the deques, we must remove it from that deque too,
            # because it is no longer inside the window.
            while max_deque[0] - min_deque[0] > limit:
                outgoing: int = pace[left]

                # If the outgoing value is currently the minimum,
                # remove it from the front of min_deque.
                if outgoing == min_deque[0]:
                    min_deque.popleft()

                # If the outgoing value is currently the maximum,
                # remove it from the front of max_deque.
                if outgoing == max_deque[0]:
                    max_deque.popleft()

                # Move the left boundary rightward to shrink the window.
                left += 1

            # ------------------------------------------------------------
            # Step 4: Update the best answer.
            # ------------------------------------------------------------
            # At this point, the window pace[left..right] is guaranteed valid.
            # Its length is right - left + 1.
            current_length: int = right - left + 1
            if current_length > best:
                best = current_length

        return best


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt:
    # pace = [300, 305, 299, 310, 306, 304], limit = 6
    # Valid longest length is 3.
    pace1: List[int] = [300, 305, 299, 310, 306, 304]
    limit1: int = 6
    result1: int = solution.longest_consistent_segment(pace1, limit1)
    print("Example 1 Result:", result1)  # Expected: 3

    # Example 2 from the prompt:
    # pace = [420, 418, 417, 416, 430, 431, 432], limit = 2
    # The prompt text corrects itself and says the true answer is 3.
    pace2: List[int] = [420, 418, 417, 416, 430, 431, 432]
    limit2: int = 2
    result2: int = solution.longest_consistent_segment(pace2, limit2)
    print("Example 2 Result:", result2)  # Expected: 3

    # Additional quick checks:
    pace3: List[int] = [5]
    limit3: int = 0
    result3: int = solution.longest_consistent_segment(pace3, limit3)
    print("Single Element Result:", result3)  # Expected: 1

    pace4: List[int] = [8, 8, 8, 8]
    limit4: int = 0
    result4: int = solution.longest_consistent_segment(pace4, limit4)
    print("All Equal Result:", result4)  # Expected: 4

    pace5: List[int] = [1, 10, 1, 10, 1]
    limit5: int = 0
    result5: int = solution.longest_consistent_segment(pace5, limit5)
    print("Alternating Result:", result5)  # Expected: 1