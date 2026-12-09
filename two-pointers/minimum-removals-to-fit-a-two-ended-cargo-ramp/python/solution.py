"""
Title: Minimum Removals to Fit a Two-Ended Cargo Ramp

Problem Description:
A shipping company loads containers onto a temporary ramp from either the left end or
the right end of a line of containers. The containers are arranged in an array
`weights`, where `weights[i]` is the weight of the `i`-th container.

Before loading begins, the company may discard some containers, but only by repeatedly
removing a container from the far left end or the far right end of the current line.
After all removals, the remaining contiguous block of containers must satisfy a safety
rule: the difference between the heaviest and lightest remaining container must be at
most `limit`.

Return the minimum number of containers that must be removed so that the remaining
contiguous subarray satisfies:

    max(remaining) - min(remaining) <= limit

Key observation:
Because removals are allowed only from the two ends, the final remaining containers
must form one contiguous subarray of the original array. Therefore, minimizing the
number of removals is exactly the same as finding the longest contiguous subarray whose
maximum minus minimum is at most `limit`.

If the longest valid subarray has length L, and the full array has length n, then the
minimum number of removals is:

    n - L
"""

from collections import deque
from typing import Deque, List


class Solution:
    def min_removals_to_fit_ramp(self, weights: List[int], limit: int) -> int:
        """
        Compute the minimum number of end removals needed so that the remaining
        contiguous subarray satisfies max - min <= limit.

        Args:
            weights: List of container weights.
            limit: Maximum allowed difference between the heaviest and lightest
                container in the remaining subarray.

        Returns:
            The minimum number of containers that must be removed from the ends.

        Time complexity:
            O(n), where n is the length of weights.
            Each index is added to and removed from each deque at most once.

        Space complexity:
            O(n) in the worst case for the deques.
        """
        n: int = len(weights)

        # These two deques are the core of the efficient sliding-window solution.
        #
        # max_deque:
        #   - Stores indices of elements in decreasing order of their values.
        #   - The front always points to the maximum value inside the current window.
        #
        # min_deque:
        #   - Stores indices of elements in increasing order of their values.
        #   - The front always points to the minimum value inside the current window.
        #
        # Why indices instead of values?
        #   Because when the left side of the window moves forward, we need to know
        #   whether the element leaving the window is currently sitting at the front
        #   of one of the deques. Indices let us remove outdated elements precisely.
        max_deque: Deque[int] = deque()
        min_deque: Deque[int] = deque()

        # left is the starting index of the current sliding window.
        left: int = 0

        # best_length stores the length of the longest valid window found so far.
        best_length: int = 0

        # We expand the window one element at a time using right.
        for right, value in enumerate(weights):
            # ---------------------------------------------------------------
            # Step 1: Insert the new element into max_deque.
            # ---------------------------------------------------------------
            # We want max_deque to remain in decreasing order by value.
            # If the new value is larger than elements at the back, those smaller
            # elements can never become the maximum for this window or any future
            # window that includes the new element, so we remove them.
            while max_deque and weights[max_deque[-1]] < value:
                max_deque.pop()
            max_deque.append(right)

            # ---------------------------------------------------------------
            # Step 2: Insert the new element into min_deque.
            # ---------------------------------------------------------------
            # We want min_deque to remain in increasing order by value.
            # If the new value is smaller than elements at the back, those larger
            # elements can never become the minimum for this window or any future
            # window that includes the new element, so we remove them.
            while min_deque and weights[min_deque[-1]] > value:
                min_deque.pop()
            min_deque.append(right)

            # ---------------------------------------------------------------
            # Step 3: Shrink the window from the left while it is invalid.
            # ---------------------------------------------------------------
            # The current window is weights[left:right+1].
            # It is valid only if:
            #   current_max - current_min <= limit
            #
            # current_max is at weights[max_deque[0]]
            # current_min is at weights[min_deque[0]]
            #
            # If the window is invalid, we move left forward until it becomes valid.
            while weights[max_deque[0]] - weights[min_deque[0]] > limit:
                # If the outgoing left index is currently the maximum index at the
                # front of max_deque, remove it because it is leaving the window.
                if max_deque[0] == left:
                    max_deque.popleft()

                # If the outgoing left index is currently the minimum index at the
                # front of min_deque, remove it because it is leaving the window.
                if min_deque[0] == left:
                    min_deque.popleft()

                # Move the left boundary rightward by one position.
                left += 1

            # ---------------------------------------------------------------
            # Step 4: Update the best valid window length.
            # ---------------------------------------------------------------
            # At this point, the window [left, right] is guaranteed valid.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        # The longest valid subarray has length best_length.
        # Since we keep that subarray and remove everything else from the ends,
        # the minimum number of removals is total length minus kept length.
        return n - best_length

    def longest_valid_subarray_length(self, weights: List[int], limit: int) -> int:
        """
        Compute the length of the longest contiguous subarray such that
        max(subarray) - min(subarray) <= limit.

        This helper method is not required by the problem, but it makes the
        relationship between "longest valid kept segment" and "minimum removals"
        very clear for learning purposes.

        Args:
            weights: List of container weights.
            limit: Maximum allowed difference between the maximum and minimum
                values in a valid subarray.

        Returns:
            The maximum valid subarray length.

        Time complexity:
            O(n), where n is the length of weights.

        Space complexity:
            O(n) in the worst case.
        """
        return len(weights) - self.min_removals_to_fit_ramp(weights, limit)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    weights1: List[int] = [8, 2, 4, 7]
    limit1: int = 4
    result1: int = solution.min_removals_to_fit_ramp(weights1, limit1)
    print("Example 1:")
    print("weights =", weights1)
    print("limit =", limit1)
    print("Minimum removals =", result1)
    print()

    # Expected reasoning:
    # Longest valid subarray is [2, 4], length 2.
    # Total length is 4, so removals = 4 - 2 = 2.
    #
    # Let's verify:
    # result1 should be 2.

    # Example 2
    weights2: List[int] = [10, 1, 2, 4, 7, 2]
    limit2: int = 5
    result2: int = solution.min_removals_to_fit_ramp(weights2, limit2)
    print("Example 2:")
    print("weights =", weights2)
    print("limit =", limit2)
    print("Minimum removals =", result2)
    print()

    # Expected reasoning:
    # Longest valid subarray is [2, 4, 7, 2], length 4.
    # Total length is 6, so removals = 6 - 4 = 2.
    #
    # Let's verify:
    # result2 should be 2.

    # Additional quick sanity checks
    extra_tests: List[tuple[List[int], int]] = [
        ([1], 0),                 # Already valid, answer 0
        ([1, 1, 1], 0),           # Entire array valid, answer 0
        ([1, 10], 0),             # Keep one element, answer 1
        ([4, 2, 2, 2, 4, 4, 2, 2], 0),
    ]

    print("Additional tests:")
    for arr, lim in extra_tests:
        print(
            f"weights = {arr}, limit = {lim}, "
            f"minimum removals = {solution.min_removals_to_fit_ramp(arr, lim)}"
        )