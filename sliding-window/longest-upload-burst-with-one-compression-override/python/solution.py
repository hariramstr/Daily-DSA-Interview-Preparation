"""
Title: Longest Upload Burst With One Compression Override

Problem Description:
A media platform records the size of each video chunk uploaded during a session in an integer
array chunks, where chunks[i] is the size of the i-th chunk in MB. The network team wants to
find the longest contiguous burst of uploads that can be transmitted under a bandwidth budget B.

Normally, the cost of a burst is the sum of all chunk sizes in that subarray. However, for
operational reasons, the platform is allowed to apply a special compression override to at most
one chunk inside the chosen burst. If the override is used on a chunk of size x, that chunk
contributes ceil(x / 2) MB instead of x.

Return the maximum length of a contiguous subarray whose effective total cost is at most B after
applying the override to at most one element in that subarray. You may also choose not to use the
override at all.

Key observation:
- Compressing a chunk of size x reduces the total by floor(x / 2).
- Therefore, for any window:
    effective_cost = sum(window) - max(floor(chunks[i] / 2)) over i in window
- We need the longest contiguous subarray such that:
    sum(window) - max_reduction(window) <= B

Constraints:
- 1 <= chunks.length <= 200000
- 1 <= chunks[i] <= 1000000000
- 1 <= B <= 100000000000000
- Required complexity: O(n log n) time or better
"""

from collections import deque
from typing import Deque, List, Tuple


class Solution:
    def longest_upload_burst(self, chunks: List[int], budget: int) -> int:
        """
        Find the maximum length of a contiguous subarray whose effective cost is at most budget,
        where at most one element in the subarray may be compressed.

        The effective cost of a window is:
            sum(window) - max(floor(chunk / 2)) within the window

        We solve this with a sliding window plus a monotonic deque:
        - Sliding window maintains the current contiguous segment.
        - Running sum tracks the plain sum of the window.
        - Monotonic deque tracks the maximum possible reduction in the current window.

        Args:
            chunks: List of chunk sizes.
            budget: Maximum allowed effective total cost.

        Returns:
            The maximum valid window length.

        Time complexity:
            O(n), where n is the number of chunks.
            Each element is added to and removed from the deque at most once.

        Space complexity:
            O(n) in the worst case for the deque.
        """
        # This deque will store pairs: (index, reduction_value)
        #
        # reduction_value for a chunk x is floor(x / 2), because compressing x changes
        # its contribution from x to ceil(x / 2), so the savings are:
        #   x - ceil(x / 2) = floor(x / 2)
        #
        # We maintain the deque in decreasing order of reduction_value.
        # That means:
        # - The front of the deque always contains the maximum reduction available
        #   in the current window.
        # - This lets us compute the effective cost of the current window in O(1).
        max_reduction_deque: Deque[Tuple[int, int]] = deque()

        # Left boundary of the sliding window.
        left: int = 0

        # Running sum of the current window [left, right].
        window_sum: int = 0

        # Best answer found so far.
        best_length: int = 0

        # Expand the window one element at a time using 'right'.
        for right, value in enumerate(chunks):
            # Add the new chunk to the plain window sum.
            window_sum += value

            # Compute how much this chunk could reduce the total if we choose to compress it.
            reduction: int = value // 2

            # Maintain the deque in decreasing order of reduction values.
            #
            # Why do we remove from the back while the last reduction is <= current reduction?
            # Because if the current reduction is greater than or equal to a previous one,
            # then that previous one can never become the maximum for any future window that
            # also contains the current element. The current one is at least as good and
            # appears later, so it stays valid longer as the left boundary moves.
            while max_reduction_deque and max_reduction_deque[-1][1] <= reduction:
                max_reduction_deque.pop()

            # Add the current element as a candidate for maximum reduction.
            max_reduction_deque.append((right, reduction))

            # Now shrink the window from the left while it is invalid.
            #
            # A window is valid if:
            #   window_sum - max_reduction <= budget
            #
            # The best reduction available in the current window is always at the front
            # of the deque.
            while left <= right:
                # Remove deque entries that are no longer inside the window.
                #
                # This cleanup is important because the left boundary may have moved,
                # and any index < left is no longer part of the current subarray.
                while max_reduction_deque and max_reduction_deque[0][0] < left:
                    max_reduction_deque.popleft()

                # If the deque is non-empty, its front is the maximum reduction in the window.
                # In practice it will always be non-empty here because the window is non-empty,
                # but we still write this safely.
                current_max_reduction: int = (
                    max_reduction_deque[0][1] if max_reduction_deque else 0
                )

                # Compute the effective cost after using the best possible single override.
                effective_cost: int = window_sum - current_max_reduction

                # If the window is valid, stop shrinking.
                if effective_cost <= budget:
                    break

                # Otherwise, the window is too expensive even after the best compression.
                # We must move the left boundary rightward and remove that value from the sum.
                window_sum -= chunks[left]
                left += 1

            # At this point, the window [left, right] is valid.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        return best_length

    def solve(self, chunks: List[int], budget: int) -> int:
        """
        Wrapper method for the main algorithm.

        Args:
            chunks: List of chunk sizes.
            budget: Maximum allowed effective total cost.

        Returns:
            The maximum valid contiguous burst length.

        Time complexity:
            O(n), where n is the number of chunks.

        Space complexity:
            O(n) in the worst case.
        """
        return self.longest_upload_burst(chunks, budget)


if __name__ == "__main__":
    solution = Solution()

    # Example 1
    chunks_1: List[int] = [8, 3, 6, 2, 7]
    budget_1: int = 16
    result_1: int = solution.solve(chunks_1, budget_1)
    print("Example 1 Result:", result_1)  # Expected: 4

    # Example 2
    chunks_2: List[int] = [5, 5, 5, 5]
    budget_2: int = 12
    result_2: int = solution.solve(chunks_2, budget_2)
    print("Example 2 Result:", result_2)  # Expected: 2

    # Additional quick checks
    chunks_3: List[int] = [1]
    budget_3: int = 1
    result_3: int = solution.solve(chunks_3, budget_3)
    print("Additional Check 1:", result_3)  # Expected: 1

    chunks_4: List[int] = [10, 1, 1]
    budget_4: int = 7
    result_4: int = solution.solve(chunks_4, budget_4)
    print("Additional Check 2:", result_4)  # Expected: 2