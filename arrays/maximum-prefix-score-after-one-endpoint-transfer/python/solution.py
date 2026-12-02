"""
Title: Maximum Prefix Score After One Endpoint Transfer

Problem Description:
You are given an integer array nums of length n. Define the prefix score of an array
as the number of indices i (0 <= i < n) such that the sum of the first i + 1 elements
is strictly positive.

Formally, if:
    prefix_sum[i] = nums[0] + nums[1] + ... + nums[i]
then index i contributes to the score if prefix_sum[i] > 0.

You may perform at most one operation. In one operation, choose exactly one element
from either endpoint of the array (the first element or the last element), remove it
from its current position, and insert it at the opposite endpoint. That means you may
either:
    1. Move nums[0] to the end, or
    2. Move nums[n - 1] to the beginning,
or you may choose to do nothing.

Return the maximum possible prefix score after applying at most one such operation.

Constraints:
- 1 <= n <= 200000
- -10^9 <= nums[i] <= 10^9

Key insight:
A single endpoint transfer changes many prefix sums at once, so we must reason about
the entire prefix-sum sequence efficiently rather than simulate all prefixes naively
for each option.
"""

from bisect import bisect_right
from typing import List


class Solution:
    def max_prefix_score_after_one_endpoint_transfer(self, nums: List[int]) -> int:
        """
        Compute the maximum prefix score after performing at most one endpoint transfer.

        We evaluate exactly three possibilities:
        1. Do nothing
        2. Move the first element to the end
        3. Move the last element to the front

        The challenge is to count how many resulting prefix sums are > 0 efficiently.

        Args:
            nums: The input integer array.

        Returns:
            The maximum possible prefix score.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        n: int = len(nums)

        # Special case:
        # If there is only one element, moving the first to the end or the last to the
        # front does not change the array at all. So the answer is simply whether that
        # single prefix sum is positive.
        if n == 1:
            return 1 if nums[0] > 0 else 0

        # ---------------------------------------------------------------------
        # Step 1: Build the original prefix sums.
        #
        # prefix[i] = nums[0] + nums[1] + ... + nums[i]
        #
        # We will use these original prefix sums to derive the prefix sums after
        # each allowed operation without rebuilding arrays explicitly.
        # ---------------------------------------------------------------------
        prefix: List[int] = [0] * n
        running_sum: int = 0
        for i, value in enumerate(nums):
            running_sum += value
            prefix[i] = running_sum

        total_sum: int = prefix[-1]

        # ---------------------------------------------------------------------
        # Step 2: Score for "do nothing".
        #
        # This is the simplest case: count how many original prefix sums are > 0.
        # ---------------------------------------------------------------------
        score_no_move: int = 0
        for value in prefix:
            if value > 0:
                score_no_move += 1

        # ---------------------------------------------------------------------
        # Step 3: Score for moving the first element to the end.
        #
        # Original array:
        #   [a0, a1, a2, ..., a(n-1)]
        #
        # After moving first to end:
        #   [a1, a2, ..., a(n-1), a0]
        #
        # Let x = nums[0].
        #
        # New prefix sums become:
        #   new_prefix[0]     = a1                  = prefix[1] - x
        #   new_prefix[1]     = a1 + a2             = prefix[2] - x
        #   ...
        #   new_prefix[n - 2] = a1 + ... + a(n-1)   = prefix[n - 1] - x = total_sum - x
        #   new_prefix[n - 1] = total_sum
        #
        # So for indices 0..n-2, positivity is equivalent to:
        #   prefix[i + 1] - x > 0
        #   prefix[i + 1] > x
        #
        # Therefore:
        #   score_move_first =
        #       count of prefix[1..n-1] values > nums[0]
        #       + (1 if total_sum > 0 else 0)
        #
        # Note:
        # total_sum is already included among prefix[1..n-1] as prefix[n-1].
        # It corresponds to new_prefix[n-2], while the final new_prefix[n-1] is also
        # total_sum. So total_sum may contribute twice if both positions are positive,
        # which is correct because they are two different prefix indices.
        #
        # To count "how many values in prefix[1..n-1] are > nums[0]" efficiently,
        # we sort that suffix of prefix sums and use binary search.
        # ---------------------------------------------------------------------
        first_value: int = nums[0]
        sorted_prefix_excluding_first_position: List[int] = sorted(prefix[1:])
        first_strictly_greater_index: int = bisect_right(
            sorted_prefix_excluding_first_position, first_value
        )
        count_greater_than_first_value: int = (
            len(sorted_prefix_excluding_first_position) - first_strictly_greater_index
        )
        score_move_first_to_end: int = count_greater_than_first_value
        if total_sum > 0:
            score_move_first_to_end += 1

        # ---------------------------------------------------------------------
        # Step 4: Score for moving the last element to the front.
        #
        # Original array:
        #   [a0, a1, ..., a(n-2), a(n-1)]
        #
        # After moving last to front:
        #   [a(n-1), a0, a1, ..., a(n-2)]
        #
        # Let y = nums[n - 1].
        #
        # New prefix sums become:
        #   new_prefix[0]     = y
        #   new_prefix[1]     = y + a0              = prefix[0] + y
        #   new_prefix[2]     = y + a0 + a1         = prefix[1] + y
        #   ...
        #   new_prefix[n - 1] = total_sum
        #
        # So:
        #   new_prefix[0] is positive iff nums[n - 1] > 0
        #   for j in 1..n-1:
        #       new_prefix[j] = prefix[j - 1] + nums[n - 1]
        #       positive iff prefix[j - 1] > -nums[n - 1]
        #
        # Therefore:
        #   score_move_last =
        #       (1 if nums[n - 1] > 0 else 0)
        #       + count of prefix[0..n-2] values > -nums[n - 1]
        #
        # Again we use sorting + binary search for efficient counting.
        # ---------------------------------------------------------------------
        last_value: int = nums[-1]
        sorted_prefix_excluding_last_position: List[int] = sorted(prefix[:-1])
        first_strictly_greater_index_last: int = bisect_right(
            sorted_prefix_excluding_last_position, -last_value
        )
        count_greater_than_negative_last_value: int = (
            len(sorted_prefix_excluding_last_position) - first_strictly_greater_index_last
        )
        score_move_last_to_front: int = count_greater_than_negative_last_value
        if last_value > 0:
            score_move_last_to_front += 1

        # ---------------------------------------------------------------------
        # Step 5: Return the best among the three valid choices.
        # ---------------------------------------------------------------------
        return max(score_no_move, score_move_first_to_end, score_move_last_to_front)

    def maxPrefixScoreAfterOneEndpointTransfer(self, nums: List[int]) -> int:
        """
        Wrapper method using a camelCase name for convenience.

        Args:
            nums: The input integer array.

        Returns:
            The maximum possible prefix score.

        Time complexity:
            O(n log n)

        Space complexity:
            O(n)
        """
        return self.max_prefix_score_after_one_endpoint_transfer(nums)


if __name__ == "__main__":
    solution = Solution()

    # Example 1 from the prompt.
    # nums = [4, -10, 3, 2]
    #
    # Original prefix sums:
    #   [4, -6, -3, -1] -> score = 1
    #
    # Move first to end:
    #   [-10, 3, 2, 4]
    #   prefix sums = [-10, -7, -5, -1] -> score = 0
    #
    # Move last to front:
    #   [2, 4, -10, 3]
    #   prefix sums = [2, 6, -4, -1] -> score = 2
    #
    # Best = 2
    nums1: List[int] = [4, -10, 3, 2]
    result1: int = solution.maxPrefixScoreAfterOneEndpointTransfer(nums1)
    print(f"Input: {nums1}")
    print(f"Output: {result1}")
    print("Expected: 2")
    print()

    # Example 2 from the prompt.
    # nums = [-5, 7, 1, -2, 3]
    #
    # Original prefix sums:
    #   [-5, 2, 3, 1, 4] -> score = 4
    #
    # Move last to front:
    #   [3, -5, 7, 1, -2]
    #   prefix sums = [3, -2, 5, 6, 4] -> score = 4
    #
    # Move first to end:
    #   [7, 1, -2, 3, -5]
    #   prefix sums = [7, 8, 6, 9, 4] -> score = 5
    #
    # Best = 5
    nums2: List[int] = [-5, 7, 1, -2, 3]
    result2: int = solution.maxPrefixScoreAfterOneEndpointTransfer(nums2)
    print(f"Input: {nums2}")
    print(f"Output: {result2}")
    print("Expected: 5")
    print()

    # A few extra sanity checks.
    extra_tests: List[List[int]] = [
        [5],
        [-5],
        [1, 2, 3],
        [-1, -2, -3],
        [0, 0, 0],
        [10, -20, 15, -1, 2],
    ]

    for test in extra_tests:
        print(f"Input: {test}")
        print(f"Output: {solution.maxPrefixScoreAfterOneEndpointTransfer(test)}")
        print()