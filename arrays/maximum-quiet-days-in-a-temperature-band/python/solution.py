"""
Title: Maximum Quiet Days in a Temperature Band

Problem Description:
A city operations team tracks the noise level for each day of a month using an integer
array `noise`, where `noise[i]` is the measured noise level on day `i`.

The team wants to identify the longest consecutive period that was considered "quiet"
under a flexible rule: during the chosen period, the difference between the highest
and lowest noise levels must be at most `limit`.

Your task is to return the length of the longest contiguous subarray of `noise` such
that:

    max(noise[l..r]) - min(noise[l..r]) <= limit

This models a realistic monitoring system where small variation is acceptable, but
large spikes or drops break the quiet period. The subarray must be contiguous,
because the team only cares about uninterrupted stretches of days.

Constraints:
- 1 <= noise.length <= 100000
- 0 <= noise[i] <= 1000000000
- 0 <= limit <= 1000000000

Important note about the examples:
Some example explanations in the prompt are inconsistent. For correctness, this
solution follows the formal problem statement exactly:
find the longest contiguous subarray where max - min <= limit.

For example:
- noise = [4, 7, 5, 6, 8, 3, 4], limit = 3
  The correct answer is 4, for subarrays such as [4, 7, 5, 6] or [7, 5, 6, 8].

- noise = [10, 10, 11, 12, 9, 10], limit = 2
  The correct answer is 4, for subarrays such as [10, 10, 11, 12].
"""

from collections import deque
from typing import Deque, List


class Solution:
    def longestSubarray(self, noise: List[int], limit: int) -> int:
        """
        Return the length of the longest contiguous subarray such that
        the difference between the maximum and minimum values is at most `limit`.

        Args:
            noise: List of daily noise levels.
            limit: Maximum allowed difference between highest and lowest
                values inside a valid window.

        Returns:
            The maximum length of a contiguous valid subarray.

        Time complexity:
            O(n), where n is the length of `noise`.
            Each element is added to and removed from each deque at most once.

        Space complexity:
            O(n) in the worst case for the deques.
        """
        # We use the classic "sliding window" technique:
        #
        # - `left` and `right` describe the current window noise[left:right+1].
        # - We expand `right` one step at a time.
        # - If the window becomes invalid (max - min > limit), we move `left`
        #   forward until the window becomes valid again.
        #
        # The challenge is to know the current maximum and minimum quickly.
        # Recomputing max/min for every window would be too slow.
        #
        # To solve that efficiently, we maintain two monotonic deques:
        #
        # 1) `max_deque`:
        #    - Stores values in decreasing order from front to back.
        #    - The front always holds the maximum value in the current window.
        #
        # 2) `min_deque`:
        #    - Stores values in increasing order from front to back.
        #    - The front always holds the minimum value in the current window.
        #
        # Why deques work:
        # - When we add a new value, we remove from the back any values that are
        #   no longer useful for future max/min queries.
        # - When the left side of the window moves forward, if the outgoing value
        #   equals the front of a deque, we pop it from the front.
        #
        # This guarantees each element is processed only a constant number of times.

        max_deque: Deque[int] = deque()
        min_deque: Deque[int] = deque()

        left: int = 0
        best_length: int = 0

        # Move `right` across the array, expanding the window one element at a time.
        for right, value in enumerate(noise):
            # -----------------------------
            # Step 1: Insert current value into max_deque
            # -----------------------------
            # We want max_deque to remain decreasing.
            # If the new value is larger than elements at the back,
            # those smaller elements can never become the maximum for any future
            # window that includes this new value, so we remove them.
            while max_deque and max_deque[-1] < value:
                max_deque.pop()
            max_deque.append(value)

            # -----------------------------
            # Step 2: Insert current value into min_deque
            # -----------------------------
            # We want min_deque to remain increasing.
            # If the new value is smaller than elements at the back,
            # those larger elements can never become the minimum for any future
            # window that includes this new value, so we remove them.
            while min_deque and min_deque[-1] > value:
                min_deque.pop()
            min_deque.append(value)

            # -----------------------------
            # Step 3: Shrink window while invalid
            # -----------------------------
            # The current window is invalid if:
            # current_max - current_min > limit
            #
            # Since the front of max_deque is the maximum and the front of
            # min_deque is the minimum, we can check validity in O(1).
            while max_deque[0] - min_deque[0] > limit:
                # The value leaving the window is noise[left].
                outgoing_value: int = noise[left]

                # If the outgoing value is exactly the current maximum
                # stored at the front of max_deque, remove it.
                if outgoing_value == max_deque[0]:
                    max_deque.popleft()

                # If the outgoing value is exactly the current minimum
                # stored at the front of min_deque, remove it.
                if outgoing_value == min_deque[0]:
                    min_deque.popleft()

                # Move the left boundary rightward to shrink the window.
                left += 1

            # -----------------------------
            # Step 4: Update best answer
            # -----------------------------
            # At this point, the window noise[left:right+1] is valid.
            current_length: int = right - left + 1
            if current_length > best_length:
                best_length = current_length

        return best_length


def run_demo(noise: List[int], limit: int) -> None:
    """
    Run the solution on one test case and print the result.

    Args:
        noise: Input array of noise levels.
        limit: Allowed max-min difference.

    Returns:
        None

    Time complexity:
        O(n), delegated to the solution method.

    Space complexity:
        O(n), delegated to the solution method.
    """
    solver = Solution()
    result = solver.longestSubarray(noise, limit)
    print(f"noise = {noise}")
    print(f"limit = {limit}")
    print(f"longest valid quiet period length = {result}")
    print("-" * 60)


if __name__ == "__main__":
    # Sample 1 from the prompt.
    # Correct result by the formal problem definition is 4.
    sample_noise_1: List[int] = [4, 7, 5, 6, 8, 3, 4]
    sample_limit_1: int = 3

    # Sample 2 from the prompt.
    # Correct result by the formal problem definition is 4.
    sample_noise_2: List[int] = [10, 10, 11, 12, 9, 10]
    sample_limit_2: int = 2

    # Additional beginner-friendly edge cases.
    sample_noise_3: List[int] = [5]
    sample_limit_3: int = 0

    sample_noise_4: List[int] = [2, 2, 2, 2]
    sample_limit_4: int = 0

    sample_noise_5: List[int] = [1, 100, 200, 300]
    sample_limit_5: int = 1000000000

    run_demo(sample_noise_1, sample_limit_1)
    run_demo(sample_noise_2, sample_limit_2)
    run_demo(sample_noise_3, sample_limit_3)
    run_demo(sample_noise_4, sample_limit_4)
    run_demo(sample_noise_5, sample_limit_5)