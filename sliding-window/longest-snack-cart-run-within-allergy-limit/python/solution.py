"""
Title: Longest Snack Cart Run Within Allergy Limit

Problem Description:
A food delivery app records the allergy risk score of each snack added to a cart
in the order the snacks were chosen. You are given an integer array risk where
risk[i] is the allergy risk score of the i-th snack, and an integer limit.
A cart segment is considered safe if the sum of risk scores in that contiguous
segment is less than or equal to limit.

Return the length of the longest safe contiguous segment of snacks.

This problem models a common interview pattern: finding the longest subarray
that satisfies a running constraint. Because all risk scores are non-negative,
you can use a sliding window approach with two pointers. Expand the right pointer
to include more snacks, and whenever the total risk becomes greater than limit,
move the left pointer forward until the segment becomes safe again. Track the
maximum window length seen during the process.

Constraints:
- 1 <= risk.length <= 100000
- 0 <= risk[i] <= 10000
- 0 <= limit <= 1000000000

Example 1:
Input: risk = [2, 1, 3, 2, 1], limit = 5
Output: 2

Example 2:
Input: risk = [0, 1, 1, 0, 2], limit = 2
Output: 4
"""

from typing import List


class Solution:
    def longest_safe_segment(self, risk: List[int], limit: int) -> int:
        """
        Find the length of the longest contiguous segment whose sum is <= limit.

        Args:
            risk: A list of non-negative integers representing allergy risk scores.
            limit: The maximum allowed sum for a safe contiguous segment.

        Returns:
            The maximum length of a contiguous segment with sum <= limit.

        Time complexity:
            O(n), where n is the length of risk.
            Each element is added to the window once and removed at most once.

        Space complexity:
            O(1), because only a few extra variables are used.
        """
        # `left` marks the beginning of the current sliding window.
        # We will move it to the right whenever the current window becomes invalid.
        left: int = 0

        # `current_sum` stores the sum of values inside the current window
        # from index `left` to index `right`.
        current_sum: int = 0

        # `max_length` stores the best answer found so far.
        max_length: int = 0

        # We expand the window by moving `right` from left to right across the array.
        for right in range(len(risk)):
            # Step 1: Include the new element at position `right` into the window.
            # This means our current window is now risk[left:right+1].
            current_sum += risk[right]

            # Step 2: If the window sum is too large, it is no longer safe.
            # Because all numbers are non-negative, the only way to reduce the sum
            # is to move `left` forward and remove elements from the start.
            #
            # We keep shrinking until the window becomes valid again
            # (that is, until current_sum <= limit).
            while current_sum > limit and left <= right:
                # Remove the element at the current `left` position
                # because it is leaving the window.
                current_sum -= risk[left]

                # Move the left boundary one step to the right.
                left += 1

            # Step 3: At this point, the window is guaranteed to be valid
            # because its sum is <= limit.
            #
            # The current window length is:
            #   right - left + 1
            #
            # We compare it with the best answer seen so far.
            current_length: int = right - left + 1
            if current_length > max_length:
                max_length = current_length

        # After processing all positions, `max_length` is the answer.
        return max_length


if __name__ == "__main__":
    solution = Solution()

    # Example 1:
    # risk = [2, 1, 3, 2, 1], limit = 5
    # Valid longest safe segments have length 2, such as [2,1] or [3,2].
    risk1: List[int] = [2, 1, 3, 2, 1]
    limit1: int = 5
    result1: int = solution.longest_safe_segment(risk1, limit1)
    print(f"Input: risk = {risk1}, limit = {limit1}")
    print(f"Output: {result1}")
    print("Expected: 2")
    print()

    # Example 2:
    # risk = [0, 1, 1, 0, 2], limit = 2
    # The segment [0,1,1,0] has sum 2 and length 4.
    risk2: List[int] = [0, 1, 1, 0, 2]
    limit2: int = 2
    result2: int = solution.longest_safe_segment(risk2, limit2)
    print(f"Input: risk = {risk2}, limit = {limit2}")
    print(f"Output: {result2}")
    print("Expected: 4")
    print()

    # Additional quick sanity checks for beginner-friendly demonstration.
    extra_risk1: List[int] = [1, 2, 3]
    extra_limit1: int = 3
    print(f"Input: risk = {extra_risk1}, limit = {extra_limit1}")
    print(f"Output: {solution.longest_safe_segment(extra_risk1, extra_limit1)}")
    print("Expected: 2")
    print()

    extra_risk2: List[int] = [5, 5, 5]
    extra_limit2: int = 4
    print(f"Input: risk = {extra_risk2}, limit = {extra_limit2}")
    print(f"Output: {solution.longest_safe_segment(extra_risk2, extra_limit2)}")
    print("Expected: 0")