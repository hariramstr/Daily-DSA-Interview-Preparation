"""
Title: Count Quiet Productive Minute Pairs

Problem Description:
You are given a sorted integer array minutes, where minutes[i] represents the number
of tasks completed by an employee during minute i of a work session. Because the array
is sorted in non-decreasing order, nearby values represent similar productivity levels.

Your goal is to count how many pairs of different minutes (i, j) with i < j are
considered quiet productive pairs. A pair is quiet productive if the difference between
the two task counts is less than or equal to a given integer limit.

Return the total number of valid pairs.

This problem is designed to be solved efficiently using the two pointers technique.
A brute-force solution that checks every pair will be too slow for large inputs.
Since the array is already sorted, you can maintain a sliding range of valid right
endpoints for each left endpoint and count many pairs at once.

Constraints:
- 1 <= minutes.length <= 100000
- 0 <= minutes[i] <= 1000000000
- minutes is sorted in non-decreasing order
- 0 <= limit <= 1000000000

Example 1:
Input: minutes = [1, 2, 3, 6], limit = 2
Output: 3

Example 2:
Input: minutes = [4, 4, 5, 7, 8], limit = 0
Output: 1
"""

from typing import List


class Solution:
    def count_quiet_productive_pairs(self, minutes: List[int], limit: int) -> int:
        """
        Count the number of index pairs (i, j) such that i < j and
        minutes[j] - minutes[i] <= limit.

        Args:
            minutes: A sorted list of integers in non-decreasing order.
            limit: The maximum allowed difference between paired values.

        Returns:
            The total number of valid pairs.

        Time complexity:
            O(n), where n is the length of minutes.
            Each pointer moves from left to right at most once.

        Space complexity:
            O(1), ignoring the input storage.
        """
        # We will use the classic two-pointers / sliding window technique.
        #
        # Key observation:
        # Because the array is already sorted, for a fixed left index `i`,
        # if some right index `j` is valid (minutes[j] - minutes[i] <= limit),
        # then every index between i+1 and j is also valid with i.
        #
        # That means once we find the farthest valid right boundary for a given left,
        # we can count all valid pairs starting at left in one step instead of
        # checking each pair individually.
        #
        # This is much faster than brute force:
        # - Brute force would try all O(n^2) pairs.
        # - Two pointers finishes in O(n) time because each pointer only moves forward.

        n: int = len(minutes)

        # This variable will store the final answer.
        total_pairs: int = 0

        # `right` is the moving right boundary of our valid window.
        #
        # Important design choice:
        # We do NOT reset `right` back to `left + 1` for every new left index.
        # Since the array is sorted, as `left` moves forward, the valid `right`
        # boundary can only stay the same or move forward, never backward.
        #
        # This is exactly what gives us linear time.
        right: int = 0

        # We iterate over every possible left endpoint.
        for left in range(n):
            # Make sure `right` is never behind `left`.
            #
            # Why this is needed:
            # At the start, right may equal left, which is fine.
            # As left increases, right might still be smaller than left in theory,
            # so we force it to catch up.
            #
            # In practice, this keeps the window valid and avoids counting invalid
            # self-pairs or backward ranges.
            if right < left:
                right = left

            # Expand the right pointer as far as possible while the pair
            # (left, right) remains valid.
            #
            # We use `right + 1` in the condition because `right` will represent
            # the farthest valid index after expansion.
            #
            # More specifically:
            # - While the next element still satisfies the difference limit,
            #   move right forward.
            # - Stop when moving further would break the rule or we reach the end.
            while right + 1 < n and minutes[right + 1] - minutes[left] <= limit:
                right += 1

            # Now `right` is the farthest index such that:
            # minutes[right] - minutes[left] <= limit
            #
            # Every index from left + 1 through right forms a valid pair with left.
            #
            # Number of such indices:
            # right - left
            #
            # Example:
            # if left = 0 and right = 2, valid pairs are:
            # (0,1), (0,2) -> count = 2 = right - left
            total_pairs += right - left

        return total_pairs


if __name__ == "__main__":
    # Create an instance of the solution class.
    solution = Solution()

    # Example 1 from the problem statement.
    minutes_1: List[int] = [1, 2, 3, 6]
    limit_1: int = 2
    result_1: int = solution.count_quiet_productive_pairs(minutes_1, limit_1)
    print("Example 1:")
    print(f"minutes = {minutes_1}, limit = {limit_1}")
    print(f"Output: {result_1}")
    print("Expected: 3")
    print()

    # Example 2 from the problem statement.
    minutes_2: List[int] = [4, 4, 5, 7, 8]
    limit_2: int = 0
    result_2: int = solution.count_quiet_productive_pairs(minutes_2, limit_2)
    print("Example 2:")
    print(f"minutes = {minutes_2}, limit = {limit_2}")
    print(f"Output: {result_2}")
    print("Expected: 1")
    print()

    # Additional small sanity check.
    minutes_3: List[int] = [5]
    limit_3: int = 10
    result_3: int = solution.count_quiet_productive_pairs(minutes_3, limit_3)
    print("Additional Test:")
    print(f"minutes = {minutes_3}, limit = {limit_3}")
    print(f"Output: {result_3}")
    print("Expected: 0")